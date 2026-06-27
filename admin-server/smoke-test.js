const assert = require('assert');

const baseUrl = process.env.SMOKE_BASE_URL || 'http://127.0.0.1:8787';
const adminUser = process.env.ADMIN_USER || 'admin';
const adminPassword = process.env.ADMIN_PASSWORD || 'admin123';

async function request(path, options = {}) {
  const response = await fetch(`${baseUrl}${path}`, {
    ...options,
    headers: {
      'content-type': 'application/json',
      ...(options.headers || {})
    }
  });
  const body = await response.json();
  return { response, body };
}

function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

async function main() {
  const uniqueCode = `smoke-${Date.now()}-${Math.random()}`;
  const login = await request('/api/mini/auth/login', {
    method: 'POST',
    body: JSON.stringify({ code: uniqueCode })
  });
  assert.equal(login.response.status, 200, 'mini login should succeed');
  assert.ok(login.body.data.token, 'mini login should return a token');
  const token = login.body.data.token;
  const authHeaders = { authorization: `Bearer ${token}` };

  const quotaBefore = await request('/api/mini/quota', { headers: authHeaders });
  assert.equal(quotaBefore.response.status, 200, 'quota should be readable');
  assert.ok(quotaBefore.body.data.remainingCount >= 1, 'new user should have quota');

  const complete = await request('/api/mini/test/complete', {
    method: 'POST',
    headers: authHeaders,
    body: JSON.stringify({
      testType: 'smoke',
      testTitle: '上线冒烟测试',
      answers: { ready: true },
      result: { score: 100, statusTag: 'passed', status: '通过' }
    })
  });
  assert.equal(complete.response.status, 200, 'test completion should succeed');
  assert.equal(complete.body.data.remainingCount, quotaBefore.body.data.remainingCount - 1, 'test should consume one quota');

  const shareStart = await request('/api/mini/share/start', {
    method: 'POST',
    headers: authHeaders,
    body: JSON.stringify({ shareScene: 'smoke' })
  });
  assert.equal(shareStart.response.status, 200, 'share intent should be created');
  assert.ok(shareStart.body.data.shareToken, 'share intent should return a token');
  const minClaimSeconds = Number(shareStart.body.data.minClaimSeconds || 0);
  if (minClaimSeconds > 0) {
    await sleep(minClaimSeconds * 1000 + 100);
  }

  const share = await request('/api/mini/share/claim', {
    method: 'POST',
    headers: authHeaders,
    body: JSON.stringify({
      shareScene: 'smoke',
      shareTicket: uniqueCode,
      shareToken: shareStart.body.data.shareToken
    })
  });
  assert.equal(share.response.status, 200, 'share claim should succeed');
  assert.equal(share.body.data.rewarded, true, 'first share should be rewarded');

  const order = await request('/api/mini/pay/create', {
    method: 'POST',
    headers: authHeaders,
    body: '{}'
  });
  assert.equal(order.response.status, 200, 'payment order should be created');
  assert.ok(order.body.data.outTradeNo, 'payment order should have an outTradeNo');
  assert.equal(order.body.data.amount, 500, 'payment amount should be 5 yuan');
  assert.equal(order.body.data.buyCount, 3, 'payment should buy three test credits');
  if (order.body.data.mock) {
    const quotaBeforePay = await request('/api/mini/quota', { headers: authHeaders });
    const paid = await request('/api/mini/pay/mock-success', {
      method: 'POST',
      headers: authHeaders,
      body: JSON.stringify({ outTradeNo: order.body.data.outTradeNo })
    });
    assert.equal(paid.response.status, 200, 'mock payment should complete');
    assert.equal(
      paid.body.data.remainingCount,
      quotaBeforePay.body.data.remainingCount + order.body.data.buyCount,
      'payment should add the exact purchased quota'
    );

    const paidAgain = await request('/api/mini/pay/mock-success', {
      method: 'POST',
      headers: authHeaders,
      body: JSON.stringify({ outTradeNo: order.body.data.outTradeNo })
    });
    assert.equal(paidAgain.response.status, 200, 'replayed payment confirmation should be accepted idempotently');
    assert.equal(
      paidAgain.body.data.remainingCount,
      paid.body.data.remainingCount,
      'replayed payment confirmation must not add quota twice'
    );

    const secondLogin = await request('/api/mini/auth/login', {
      method: 'POST',
      body: JSON.stringify({ code: `${uniqueCode}-other-user` })
    });
    const secondHeaders = { authorization: `Bearer ${secondLogin.body.data.token}` };
    const foreignPay = await request('/api/mini/pay/mock-success', {
      method: 'POST',
      headers: secondHeaders,
      body: JSON.stringify({ outTradeNo: order.body.data.outTradeNo })
    });
    assert.equal(foreignPay.response.status, 404, 'another user must not be able to claim the order');

    const quotaAfterPay = await request('/api/mini/quota', { headers: authHeaders });
    assert.equal(quotaAfterPay.body.data.remainingCount, paid.body.data.remainingCount, 'paid quota should persist');
  }

  const unauthorized = await request('/api/admin/dashboard');
  assert.equal(unauthorized.response.status, 401, 'admin API should reject anonymous access');

  const adminLogin = await request('/api/admin/login', {
    method: 'POST',
    body: JSON.stringify({ username: adminUser, password: adminPassword })
  });
  assert.equal(adminLogin.response.status, 200, 'admin login should succeed');
  const dashboard = await request('/api/admin/dashboard', {
    headers: { authorization: `Bearer ${adminLogin.body.data.token}` }
  });
  assert.equal(dashboard.response.status, 200, 'admin dashboard should be readable');

  console.log(`Smoke test passed: ${baseUrl}`);
}

main().catch(error => {
  console.error(error.stack || error.message || error);
  process.exitCode = 1;
});
