const assert = require('assert');
const crypto = require('crypto');
const fs = require('fs');
const http = require('http');
const os = require('os');
const path = require('path');
const { spawn } = require('child_process');

const appid = 'wx-v2-payment-test';
const mchid = '1675056844';
const apiV2Key = 'v2-test-key-0123456789abcdefghi';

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

function parseXml(xml) {
  const result = {};
  const content = String(xml).replace(/^\s*<xml[^>]*>/i, '').replace(/<\/xml>\s*$/i, '');
  const pattern = /<([A-Za-z0-9_]+)>(?:<!\[CDATA\[([\s\S]*?)\]\]>|([\s\S]*?))<\/\1>/g;
  let match;
  while ((match = pattern.exec(content))) result[match[1]] = (match[2] !== undefined ? match[2] : match[3]).trim();
  return result;
}

function xml(values) {
  return `<xml>${Object.entries(values).map(([key, value]) => `<${key}><![CDATA[${value}]]></${key}>`).join('')}</xml>`;
}

function sign(values) {
  const canonical = Object.keys(values)
    .filter(key => key !== 'sign' && values[key] !== undefined && values[key] !== null && values[key] !== '')
    .sort()
    .map(key => `${key}=${values[key]}`)
    .join('&');
  const message = `${canonical}&key=${apiV2Key}`;
  if ((values.sign_type || values.signType || 'HMAC-SHA256').toUpperCase() === 'HMAC-SHA256') {
    return crypto.createHmac('sha256', apiV2Key).update(message).digest('hex').toUpperCase();
  }
  return crypto.createHash('md5').update(message).digest('hex').toUpperCase();
}

async function waitForServer(baseUrl, child) {
  for (let index = 0; index < 60; index += 1) {
    if (child.exitCode !== null) throw new Error(`test server exited early with code ${child.exitCode}`);
    try {
      const response = await fetch(baseUrl);
      if (response.ok) return;
    } catch (error) {
      // Server may still be starting.
    }
    await new Promise(resolve => setTimeout(resolve, 50));
  }
  throw new Error('test server did not start in time');
}

async function main() {
  const tempDir = fs.mkdtempSync(path.join(os.tmpdir(), 'policy-payment-v2-'));
  const dataFile = path.join(tempDir, 'store.json');
  const mockPort = await getFreePort();
  const apiServer = http.createServer((req, res) => {
    let raw = '';
    req.on('data', chunk => raw += chunk);
    req.on('end', () => {
      try {
        assert.equal(req.url, '/pay/unifiedorder');
        const request = parseXml(raw);
        assert.equal(request.sign, sign(request), 'unified order request signature should be valid');
        assert.equal(request.appid, appid);
        assert.equal(request.mch_id, mchid);
        assert.equal(request.total_fee, '500');
        assert.equal(request.trade_type, 'JSAPI');
        assert.ok(request.openid, 'openid should be sent');
        const response = {
          return_code: 'SUCCESS', result_code: 'SUCCESS', appid, mch_id: mchid,
          nonce_str: 'mock-api-nonce', sign_type: 'HMAC-SHA256',
          trade_type: 'JSAPI', prepay_id: `wx-prepay-${request.out_trade_no}`
        };
        response.sign = sign(response);
        res.writeHead(200, { 'content-type': 'text/xml' });
        res.end(xml(response));
      } catch (error) {
        res.writeHead(500).end(error.message);
      }
    });
  });
  await new Promise((resolve, reject) => apiServer.listen(mockPort, '127.0.0.1', resolve).once('error', reject));

  const port = await getFreePort();
  const baseUrl = `http://127.0.0.1:${port}`;
  const child = spawn(process.execPath, [path.join(__dirname, 'server.js')], {
    cwd: __dirname,
    env: {
      ...process.env,
      NODE_ENV: 'development',
      HOST: '127.0.0.1', PORT: String(port), DATA_FILE: dataFile,
      PAYMENT_MODE: 'wechat', WECHAT_PAY_API_VERSION: '2',
      WECHAT_PAY_API_ORIGIN: `http://127.0.0.1:${mockPort}`,
      WX_APPID: appid, WX_SECRET: '', WECHAT_PAY_MCH_ID: mchid,
      WECHAT_PAY_API_V2_KEY: apiV2Key,
      WECHAT_PAY_NOTIFY_URL: `${baseUrl}/api/mini/pay/notify`
    },
    stdio: ['ignore', 'pipe', 'pipe']
  });

  try {
    await waitForServer(baseUrl, child);
    const loginResponse = await fetch(`${baseUrl}/api/mini/auth/login`, {
      method: 'POST', headers: { 'content-type': 'application/json' }, body: JSON.stringify({ code: 'v2-payment-login' })
    });
    const login = await loginResponse.json();
    assert.equal(loginResponse.status, 200);
    const auth = { authorization: `Bearer ${login.data.token}`, 'content-type': 'application/json' };

    const orderResponse = await fetch(`${baseUrl}/api/mini/pay/create`, { method: 'POST', headers: auth, body: '{}' });
    const created = await orderResponse.json();
    assert.equal(orderResponse.status, 200, created.message);
    assert.equal(created.data.amount, 500);
    assert.equal(created.data.buyCount, 3);
    assert.equal(created.data.payment.signType, 'HMAC-SHA256');
    assert.ok(created.data.payment.package.startsWith('prepay_id='));
    const paymentForSign = { appId: appid, ...created.data.payment };
    const paySign = paymentForSign.paySign;
    delete paymentForSign.paySign;
    assert.equal(paySign, sign(paymentForSign), 'mini program payment signature should be valid');

    const notify = {
      return_code: 'SUCCESS', result_code: 'SUCCESS', appid, mch_id: mchid,
      nonce_str: 'notify-nonce', sign_type: 'HMAC-SHA256',
      out_trade_no: created.data.outTradeNo, transaction_id: '4200000000000000002', total_fee: '500'
    };
    notify.sign = sign(notify);
    const paidResponse = await fetch(`${baseUrl}/api/mini/pay/notify`, {
      method: 'POST', headers: { 'content-type': 'text/xml' }, body: xml(notify)
    });
    const paidResult = parseXml(await paidResponse.text());
    assert.equal(paidResult.return_code, 'SUCCESS');

    const replayResponse = await fetch(`${baseUrl}/api/mini/pay/notify`, {
      method: 'POST', headers: { 'content-type': 'text/xml' }, body: xml(notify)
    });
    assert.equal(parseXml(await replayResponse.text()).return_code, 'SUCCESS');

    const invalid = { ...notify, transaction_id: 'tampered', sign: 'INVALID' };
    const invalidResponse = await fetch(`${baseUrl}/api/mini/pay/notify`, {
      method: 'POST', headers: { 'content-type': 'text/xml' }, body: xml(invalid)
    });
    assert.equal(parseXml(await invalidResponse.text()).return_code, 'FAIL');

    const saved = JSON.parse(fs.readFileSync(dataFile, 'utf8'));
    assert.equal(saved.users[0].remainingCount, 6, 'payment should add three tests once');
    assert.equal(saved.users[0].paidCount, 3, 'paid quota should be recorded once');
    assert.equal(saved.paymentOrders[0].payStatus, 'paid');
    console.log('Payment API v2 test passed: unified order, signatures, callback, credit, idempotency');
  } finally {
    child.kill('SIGTERM');
    await new Promise(resolve => apiServer.close(resolve));
    fs.rmSync(tempDir, { recursive: true, force: true });
  }
}

main().catch(error => {
  console.error(error.stack || error.message || error);
  process.exitCode = 1;
});
