const assert = require('assert');
const crypto = require('crypto');
const fs = require('fs');
const http = require('http');
const os = require('os');
const path = require('path');
const { spawn } = require('child_process');

const appid = 'wx-payment-notify-test';
const mchid = '1900000001';
const apiV3Key = '0123456789abcdef0123456789abcdef';

function getFreePort() {
  return new Promise((resolve, reject) => {
    const server = http.createServer();
    server.once('error', reject);
    server.listen(0, '127.0.0.1', () => {
      const { port } = server.address();
      server.close(() => resolve(port));
    });
  });
}

function encryptResource(transaction) {
  const nonce = crypto.randomBytes(12).toString('base64').slice(0, 12);
  const associatedData = 'transaction';
  const cipher = crypto.createCipheriv('aes-256-gcm', Buffer.from(apiV3Key), Buffer.from(nonce));
  cipher.setAAD(Buffer.from(associatedData));
  const encrypted = Buffer.concat([
    cipher.update(JSON.stringify(transaction), 'utf8'),
    cipher.final(),
    cipher.getAuthTag()
  ]);
  return {
    algorithm: 'AEAD_AES_256_GCM',
    ciphertext: encrypted.toString('base64'),
    associated_data: associatedData,
    nonce
  };
}

function signedNotify(privateKey, transaction) {
  const body = JSON.stringify({
    id: crypto.randomUUID(),
    create_time: new Date().toISOString(),
    event_type: 'TRANSACTION.SUCCESS',
    resource_type: 'encrypt-resource',
    resource: encryptResource(transaction),
    summary: '支付成功'
  });
  const timestamp = String(Math.floor(Date.now() / 1000));
  const nonce = crypto.randomBytes(12).toString('hex');
  const signature = crypto
    .createSign('RSA-SHA256')
    .update(`${timestamp}\n${nonce}\n${body}\n`, 'utf8')
    .sign(privateKey, 'base64');
  return { body, timestamp, nonce, signature };
}

async function sendNotify(baseUrl, signed) {
  const response = await fetch(`${baseUrl}/api/mini/pay/notify`, {
    method: 'POST',
    headers: {
      'content-type': 'application/json',
      'wechatpay-timestamp': signed.timestamp,
      'wechatpay-nonce': signed.nonce,
      'wechatpay-signature': signed.signature,
      'wechatpay-serial': 'TEST_PLATFORM_SERIAL'
    },
    body: signed.body
  });
  return { response, body: await response.json() };
}

async function waitForServer(baseUrl, child) {
  for (let index = 0; index < 50; index += 1) {
    if (child.exitCode !== null) {
      throw new Error(`test server exited early with code ${child.exitCode}`);
    }
    try {
      const response = await fetch(baseUrl);
      if (response.ok) return;
    } catch (error) {
      // The server may still be starting.
    }
    await new Promise(resolve => setTimeout(resolve, 50));
  }
  throw new Error('test server did not start in time');
}

async function main() {
  const tempDir = fs.mkdtempSync(path.join(os.tmpdir(), 'policy-payment-notify-'));
  const dataFile = path.join(tempDir, 'store.json');
  const { privateKey, publicKey } = crypto.generateKeyPairSync('rsa', {
    modulusLength: 2048,
    privateKeyEncoding: { type: 'pkcs8', format: 'pem' },
    publicKeyEncoding: { type: 'spki', format: 'pem' }
  });
  const store = {
    users: [{
      id: 1,
      openid: 'openid-payment-test',
      remainingCount: 0,
      freeCount: 0,
      shareCount: 0,
      paidCount: 0,
      usedCount: 0,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      lastLoginAt: new Date().toISOString()
    }],
    sessions: {},
    adminSessions: null,
    testRecords: [],
    leadForms: [],
    shareRecords: [],
    paymentOrders: [
      { id: 1, userId: 1, openid: 'openid-payment-test', outTradeNo: 'TEST_ORDER_OK', transactionId: '', amount: 500, buyCount: 3, payStatus: 'pending', paymentMode: 'wechat', prepayId: 'prepay-ok', createdAt: new Date().toISOString(), paidAt: '' },
      { id: 2, userId: 1, openid: 'openid-payment-test', outTradeNo: 'TEST_ORDER_WRONG_AMOUNT', transactionId: '', amount: 500, buyCount: 3, payStatus: 'pending', paymentMode: 'wechat', prepayId: 'prepay-bad', createdAt: new Date().toISOString(), paidAt: '' }
    ],
    counters: { user: 2, testRecord: 1, leadForm: 1, shareRecord: 1, paymentOrder: 3 }
  };
  fs.writeFileSync(dataFile, JSON.stringify(store, null, 2));

  const port = await getFreePort();
  const baseUrl = `http://127.0.0.1:${port}`;
  const child = spawn(process.execPath, [path.join(__dirname, 'server.js')], {
    cwd: __dirname,
    env: {
      ...process.env,
      NODE_ENV: 'development',
      HOST: '127.0.0.1',
      PORT: String(port),
      DATA_FILE: dataFile,
      PAYMENT_MODE: 'wechat',
      WECHAT_PAY_API_VERSION: '3',
      WX_APPID: appid,
      WX_SECRET: '',
      WECHAT_PAY_MCH_ID: mchid,
      WECHAT_PAY_API_V3_KEY: apiV3Key,
      WECHAT_PAY_PLATFORM_CERT: publicKey
    },
    stdio: ['ignore', 'pipe', 'pipe']
  });

  try {
    await waitForServer(baseUrl, child);
    const migrationLogin = await fetch(`${baseUrl}/api/mini/auth/login`, {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ code: 'legacy-store-login-check' })
    });
    assert.equal(migrationLogin.status, 200, 'legacy session storage should migrate during login');
    const transaction = {
      appid,
      mchid,
      out_trade_no: 'TEST_ORDER_OK',
      transaction_id: '4200000000000000001',
      trade_state: 'SUCCESS',
      amount: { total: 500, payer_total: 500, currency: 'CNY' },
      payer: { openid: 'openid-payment-test' }
    };
    const first = await sendNotify(baseUrl, signedNotify(privateKey, transaction));
    assert.equal(first.response.status, 200, 'valid callback should succeed');
    assert.equal(first.body.code, 'SUCCESS', 'valid callback should return WeChat SUCCESS');

    let saved = JSON.parse(fs.readFileSync(dataFile, 'utf8'));
    assert.equal(saved.users[0].remainingCount, 3, 'valid callback should add purchased quota');
    assert.equal(saved.users[0].paidCount, 3, 'valid callback should update paid count');
    assert.equal(saved.paymentOrders[0].payStatus, 'paid', 'valid callback should mark order paid');
    assert.equal(saved.paymentOrders[0].transactionId, transaction.transaction_id, 'transaction id should persist');

    const replay = await sendNotify(baseUrl, signedNotify(privateKey, transaction));
    assert.equal(replay.response.status, 200, 'replayed callback should still return success');
    saved = JSON.parse(fs.readFileSync(dataFile, 'utf8'));
    assert.equal(saved.users[0].remainingCount, 3, 'replayed callback must not add quota twice');

    const wrongAmount = {
      ...transaction,
      out_trade_no: 'TEST_ORDER_WRONG_AMOUNT',
      transaction_id: '4200000000000000002',
      amount: { total: 1, payer_total: 1, currency: 'CNY' }
    };
    const rejected = await sendNotify(baseUrl, signedNotify(privateKey, wrongAmount));
    assert.equal(rejected.response.status, 500, 'wrong amount callback should be rejected');
    saved = JSON.parse(fs.readFileSync(dataFile, 'utf8'));
    assert.equal(saved.users[0].remainingCount, 3, 'rejected callback must not add quota');
    assert.equal(saved.paymentOrders[1].payStatus, 'pending', 'rejected callback must leave order pending');

    const tampered = signedNotify(privateKey, transaction);
    tampered.signature = Buffer.from('invalid-signature').toString('base64');
    const invalidSignature = await sendNotify(baseUrl, tampered);
    assert.equal(invalidSignature.response.status, 401, 'invalid callback signature should be rejected');

    console.log('Payment notify test passed: signature, decrypt, amount, credit, idempotency');
  } finally {
    child.kill('SIGTERM');
    fs.rmSync(tempDir, { recursive: true, force: true });
  }
}

main().catch(error => {
  console.error(error.stack || error.message || error);
  process.exitCode = 1;
});
