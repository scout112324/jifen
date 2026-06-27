const assert = require('assert');
const fs = require('fs');
const http = require('http');
const os = require('os');
const path = require('path');
const { spawn } = require('child_process');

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

async function request(baseUrl, route, options = {}) {
  const response = await fetch(`${baseUrl}${route}`, {
    ...options,
    headers: {
      'content-type': 'application/json',
      ...(options.headers || {})
    }
  });
  const body = await response.json();
  return { response, body };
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
  const tempDir = fs.mkdtempSync(path.join(os.tmpdir(), 'policy-quota-flow-'));
  const dataFile = path.join(tempDir, 'store.json');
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
      PAYMENT_MODE: 'mock',
      WX_APPID: '',
      WX_SECRET: '',
      FREE_TEST_COUNT: '3',
      SHARE_REWARD_COUNT: '3',
      SHARE_DAILY_LIMIT: '3',
      SHARE_REWARD_MIN_SECONDS: '1',
      PAY_AMOUNT_FEN: '500',
      PAY_BUY_COUNT: '3'
    },
    stdio: ['ignore', 'pipe', 'pipe']
  });

  try {
    await waitForServer(baseUrl, child);
    const login = await request(baseUrl, '/api/mini/auth/login', {
      method: 'POST',
      body: JSON.stringify({ code: `quota-flow-${Date.now()}` })
    });
    assert.equal(login.response.status, 200, 'login should succeed');
    assert.equal(login.body.data.remainingCount, 3, 'new user should receive exactly three free tests');
    const headers = { authorization: `Bearer ${login.body.data.token}` };

    for (const expectedRemaining of [2, 1, 0]) {
      const complete = await request(baseUrl, '/api/mini/test/complete', {
        method: 'POST',
        headers,
        body: JSON.stringify({
          testType: 'quota-flow',
          testTitle: '完整次数流程测试',
          answers: { expectedRemaining },
          result: { score: 100, statusTag: 'passed', status: '通过' }
        })
      });
      assert.equal(complete.response.status, 200, 'each free test should complete');
      assert.equal(complete.body.data.allowed, true, 'first three tests should be allowed');
      assert.equal(complete.body.data.remainingCount, expectedRemaining, 'free quota should decrease by one');
    }

    const blocked = await request(baseUrl, '/api/mini/test/complete', {
      method: 'POST',
      headers,
      body: JSON.stringify({ testType: 'quota-flow', result: { score: 100 } })
    });
    assert.equal(blocked.response.status, 200, 'quota exhaustion is a business response');
    assert.equal(blocked.body.data.allowed, false, 'fourth test should be blocked');
    assert.equal(blocked.body.data.reason, 'NO_QUOTA', 'fourth test should explain quota exhaustion');

    const shareTicket = `share-${Date.now()}`;
    const shareStart = await request(baseUrl, '/api/mini/share/start', {
      method: 'POST',
      headers,
      body: JSON.stringify({ shareScene: 'chat' })
    });
    assert.equal(shareStart.response.status, 200, 'share intent should be created before reward claim');
    assert.ok(shareStart.body.data.shareToken, 'share intent should return a reward token');

    const earlyShare = await request(baseUrl, '/api/mini/share/claim', {
      method: 'POST',
      headers,
      body: JSON.stringify({
        shareScene: 'chat',
        shareTicket,
        shareToken: shareStart.body.data.shareToken
      })
    });
    assert.equal(earlyShare.body.data.rewarded, false, 'share should not reward immediately after button click');
    assert.equal(earlyShare.body.data.remainingCount, 0, 'early share claim must not change quota');

    await new Promise(resolve => setTimeout(resolve, 1100));
    const shared = await request(baseUrl, '/api/mini/share/claim', {
      method: 'POST',
      headers,
      body: JSON.stringify({
        shareScene: 'chat',
        shareTicket,
        shareToken: shareStart.body.data.shareToken
      })
    });
    assert.equal(shared.body.data.rewarded, true, 'first valid share should be rewarded');
    assert.equal(shared.body.data.rewardCount, 3, 'share should add three tests');
    assert.equal(shared.body.data.remainingCount, 3, 'share should restore quota from zero to three');

    const duplicateShare = await request(baseUrl, '/api/mini/share/claim', {
      method: 'POST',
      headers,
      body: JSON.stringify({
        shareScene: 'chat',
        shareTicket,
        shareToken: shareStart.body.data.shareToken
      })
    });
    assert.equal(duplicateShare.body.data.rewarded, false, 'same share ticket must not reward twice');
    assert.equal(duplicateShare.body.data.remainingCount, 3, 'duplicate share must not change quota');

    const afterShareUse = await request(baseUrl, '/api/mini/test/complete', {
      method: 'POST',
      headers,
      body: JSON.stringify({ testType: 'quota-flow', result: { score: 88, status: '完成' } })
    });
    assert.equal(afterShareUse.body.data.remainingCount, 2, 'shared quota should be consumable');

    const order = await request(baseUrl, '/api/mini/pay/create', {
      method: 'POST',
      headers,
      body: '{}'
    });
    assert.equal(order.response.status, 200, 'five-yuan order should be created');
    assert.equal(order.body.data.amount, 500, 'order amount should be five yuan');
    assert.equal(order.body.data.buyCount, 3, 'five-yuan order should buy three tests');

    const paid = await request(baseUrl, '/api/mini/pay/mock-success', {
      method: 'POST',
      headers,
      body: JSON.stringify({ outTradeNo: order.body.data.outTradeNo })
    });
    assert.equal(paid.response.status, 200, 'test payment should complete');
    assert.equal(paid.body.data.remainingCount, 5, 'payment should add three to the remaining two tests');

    const replay = await request(baseUrl, '/api/mini/pay/mock-success', {
      method: 'POST',
      headers,
      body: JSON.stringify({ outTradeNo: order.body.data.outTradeNo })
    });
    assert.equal(replay.body.data.remainingCount, 5, 'replayed payment must not add quota twice');

    const saved = JSON.parse(fs.readFileSync(dataFile, 'utf8'));
    assert.equal(saved.testRecords.length, 4, 'blocked test must not create a test record');
    assert.equal(saved.paymentOrders[0].payStatus, 'paid', 'paid order should persist');
    assert.equal(saved.users[0].paidCount, 3, 'paid quota accounting should persist');

    console.log('Quota flow test passed: 3 free -> blocked -> share +3 -> pay 5 yuan +3');
  } finally {
    child.kill('SIGTERM');
    fs.rmSync(tempDir, { recursive: true, force: true });
  }
}

main().catch(error => {
  console.error(error.stack || error.message || error);
  process.exitCode = 1;
});
