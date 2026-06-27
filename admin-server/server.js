const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const https = require('https');

loadEnvFile(path.join(__dirname, '.env'));

const PORT = Number(process.env.PORT || 8787);
const HOST = process.env.HOST || '0.0.0.0';
const IS_PRODUCTION = process.env.NODE_ENV === 'production';
const DATA_FILE = process.env.DATA_FILE
  ? path.resolve(process.env.DATA_FILE)
  : path.join(__dirname, 'data', 'store.json');
const PUBLIC_DIR = path.join(__dirname, 'public');
const APP_CONFIG = {
  freeTestCount: Number(process.env.FREE_TEST_COUNT || 3),
  shareRewardCount: Number(process.env.SHARE_REWARD_COUNT || 3),
  shareDailyLimit: Number(process.env.SHARE_DAILY_LIMIT || 3),
  shareRewardMinSeconds: Number(process.env.SHARE_REWARD_MIN_SECONDS || 3),
  payAmountFen: Number(process.env.PAY_AMOUNT_FEN || 500),
  payBuyCount: Number(process.env.PAY_BUY_COUNT || 3),
  paymentMode: process.env.PAYMENT_MODE || 'mock'
};

const WECHAT_PAY_CONFIG = {
  apiVersion: String(process.env.WECHAT_PAY_API_VERSION || '3'),
  apiOrigin: process.env.WECHAT_PAY_API_ORIGIN || 'https://api.mch.weixin.qq.com',
  appid: process.env.WX_APPID || 'wxc1249a69a977e112',
  mchid: process.env.WECHAT_PAY_MCH_ID || '',
  apiV2Key: process.env.WECHAT_PAY_API_V2_KEY || '',
  apiV2SignType: process.env.WECHAT_PAY_API_V2_SIGN_TYPE || 'HMAC-SHA256',
  serialNo: process.env.WECHAT_PAY_SERIAL_NO || '',
  privateKey: readSecret(process.env.WECHAT_PAY_PRIVATE_KEY, process.env.WECHAT_PAY_PRIVATE_KEY_PATH),
  apiV3Key: process.env.WECHAT_PAY_API_V3_KEY || '',
  notifyUrl: process.env.WECHAT_PAY_NOTIFY_URL || '',
  description: process.env.WECHAT_PAY_DESCRIPTION || '随申测积分测试次数',
  platformKeyId: process.env.WECHAT_PAY_PLATFORM_KEY_ID || '',
  platformVerifyKey: readSecret(
    process.env.WECHAT_PAY_PLATFORM_PUBLIC_KEY,
    process.env.WECHAT_PAY_PLATFORM_PUBLIC_KEY_PATH
  ) || readSecret(process.env.WECHAT_PAY_PLATFORM_CERT, process.env.WECHAT_PAY_PLATFORM_CERT_PATH),
  skipNotifyVerify: process.env.WECHAT_PAY_SKIP_NOTIFY_VERIFY === 'true'
};

const DEFAULT_STORE = {
  users: [],
  sessions: [],
  adminSessions: [],
  testRecords: [],
  leadForms: [],
  shareRecords: [],
  shareIntents: [],
  paymentOrders: [],
  counters: {
    user: 1,
    testRecord: 1,
    leadForm: 1,
    shareRecord: 1,
    shareIntent: 1,
    paymentOrder: 1
  }
};

function now() {
  return new Date().toISOString();
}

function loadEnvFile(filePath) {
  if (!fs.existsSync(filePath)) {
    return;
  }
  const lines = fs.readFileSync(filePath, 'utf8').split(/\r?\n/);
  for (const line of lines) {
    const trimmed = line.trim();
    if (!trimmed || trimmed.startsWith('#')) {
      continue;
    }
    const index = trimmed.indexOf('=');
    if (index === -1) {
      continue;
    }
    const key = trimmed.slice(0, index).trim();
    let value = trimmed.slice(index + 1).trim();
    if ((value.startsWith('"') && value.endsWith('"')) || (value.startsWith("'") && value.endsWith("'"))) {
      value = value.slice(1, -1);
    }
    if (process.env[key] === undefined) {
      process.env[key] = value.replace(/\\n/g, '\n');
    }
  }
}

function readSecret(inlineValue, filePath) {
  if (inlineValue) {
    return inlineValue.replace(/\\n/g, '\n');
  }
  if (filePath && fs.existsSync(filePath)) {
    return fs.readFileSync(filePath, 'utf8');
  }
  return '';
}

function readStore() {
  if (!fs.existsSync(DATA_FILE)) {
    return JSON.parse(JSON.stringify(DEFAULT_STORE));
  }
  const saved = JSON.parse(fs.readFileSync(DATA_FILE, 'utf8'));
  const store = Object.assign(JSON.parse(JSON.stringify(DEFAULT_STORE)), saved);
  const collectionKeys = ['users', 'sessions', 'adminSessions', 'testRecords', 'leadForms', 'shareRecords', 'shareIntents', 'paymentOrders'];
  for (const key of collectionKeys) {
    if (Array.isArray(store[key])) {
      continue;
    }
    if (store[key] && typeof store[key] === 'object') {
      store[key] = Object.entries(store[key]).map(([entryKey, value]) => {
        if (!value || typeof value !== 'object') {
          return value;
        }
        if ((key === 'sessions' || key === 'adminSessions') && !value.token) {
          return Object.assign({ token: entryKey }, value);
        }
        return value;
      }).filter(item => item && typeof item === 'object');
      continue;
    }
    store[key] = [];
  }

  const counterCollections = {
    user: 'users',
    testRecord: 'testRecords',
    leadForm: 'leadForms',
    shareRecord: 'shareRecords',
    shareIntent: 'shareIntents',
    paymentOrder: 'paymentOrders'
  };
  store.counters = store.counters && typeof store.counters === 'object' ? store.counters : {};
  for (const [counterKey, collectionKey] of Object.entries(counterCollections)) {
    const nextFromData = store[collectionKey].reduce((max, item) => Math.max(max, Number(item.id || 0)), 0) + 1;
    store.counters[counterKey] = Math.max(Number(store.counters[counterKey] || 1), nextFromData);
  }
  return store;
}

function writeStore(store) {
  fs.mkdirSync(path.dirname(DATA_FILE), { recursive: true });
  const tempFile = `${DATA_FILE}.${process.pid}.tmp`;
  fs.writeFileSync(tempFile, JSON.stringify(store, null, 2));
  fs.renameSync(tempFile, DATA_FILE);
}

function token(prefix = 'tok') {
  return `${prefix}_${crypto.randomBytes(24).toString('hex')}`;
}

function nonceString(size = 32) {
  return crypto.randomBytes(size).toString('hex').slice(0, size);
}

function json(res, statusCode, data) {
  res.writeHead(statusCode, {
    'content-type': 'application/json; charset=utf-8',
    'access-control-allow-origin': '*',
    'access-control-allow-methods': 'GET,POST,PATCH,OPTIONS',
    'access-control-allow-headers': 'content-type,authorization'
  });
  res.end(JSON.stringify(data));
}

function ok(res, data = {}) {
  json(res, 200, { code: 200, data });
}

function fail(res, statusCode, message, extra = {}) {
  json(res, statusCode, Object.assign({ code: statusCode, success: false, message }, extra));
}

function parseBody(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', chunk => {
      body += chunk;
      if (body.length > 1024 * 1024 * 2) {
        reject(new Error('body too large'));
      }
    });
    req.on('end', () => {
      if (!body) {
        resolve({ parsed: {}, raw: '' });
        return;
      }
      try {
        resolve({ parsed: JSON.parse(body), raw: body });
      } catch (error) {
        if (/^\s*<xml[>\s]/i.test(body)) {
          resolve({ parsed: parseWechatXml(body), raw: body });
          return;
        }
        reject(error);
      }
    });
  });
}

function authHeader(req) {
  const value = req.headers.authorization || '';
  return value.replace(/^Bearer\s+/i, '');
}

function getMiniUser(req, store) {
  const sessionToken = authHeader(req);
  const session = store.sessions.find(item => item.token === sessionToken);
  if (!session) {
    return null;
  }
  return store.users.find(item => item.id === session.userId) || null;
}

function requireMiniUser(req, res, store) {
  const user = getMiniUser(req, store);
  if (!user) {
    fail(res, 401, '请先登录');
    return null;
  }
  return user;
}

function requireAdmin(req, res, store) {
  const sessionToken = authHeader(req);
  const session = store.adminSessions.find(item => item.token === sessionToken);
  if (!session) {
    fail(res, 401, '后台登录已过期');
    return false;
  }
  return true;
}

function todayKey(dateText = now()) {
  return dateText.slice(0, 10);
}

function toTime(dateText) {
  const value = Date.parse(dateText || '');
  return Number.isNaN(value) ? 0 : value;
}

function cleanupShareIntents(store) {
  const cutoff = Date.now() - 24 * 60 * 60 * 1000;
  store.shareIntents = store.shareIntents.filter(item => {
    const expiresAt = toTime(item.expiresAt);
    return !expiresAt || expiresAt >= cutoff;
  });
}

function normalizeOpenid(code) {
  return `dev_${crypto.createHash('sha1').update(String(code || Date.now())).digest('hex').slice(0, 24)}`;
}

function getWechatOpenid(code) {
  const appid = process.env.WX_APPID;
  const secret = process.env.WX_SECRET;
  if (!appid || !secret || !code) {
    if (IS_PRODUCTION) {
      return Promise.reject(new Error('微信登录配置缺失'));
    }
    return Promise.resolve(normalizeOpenid(code));
  }

  const url = `https://api.weixin.qq.com/sns/jscode2session?appid=${encodeURIComponent(appid)}&secret=${encodeURIComponent(secret)}&js_code=${encodeURIComponent(code)}&grant_type=authorization_code`;
  return new Promise((resolve, reject) => {
    https.get(url, response => {
      let raw = '';
      response.on('data', chunk => raw += chunk);
      response.on('end', () => {
        try {
          const data = JSON.parse(raw);
          if (data.openid) {
            resolve(data.openid);
            return;
          }
          if (IS_PRODUCTION) {
            reject(new Error(data.errmsg || '微信登录失败'));
            return;
          }
          resolve(normalizeOpenid(code));
        } catch (error) {
          if (IS_PRODUCTION) {
            reject(new Error('微信登录响应解析失败'));
            return;
          }
          resolve(normalizeOpenid(code));
        }
      });
    }).on('error', error => {
      if (IS_PRODUCTION) {
        reject(error);
        return;
      }
      resolve(normalizeOpenid(code));
    });
  });
}

function userQuota(user) {
  return {
    remainingCount: user.remainingCount,
    usedCount: user.usedCount,
    shareCount: user.shareCount,
    paidCount: user.paidCount
  };
}

function publicMiniConfig() {
  return {
    freeTestCount: APP_CONFIG.freeTestCount,
    shareRewardCount: APP_CONFIG.shareRewardCount,
    shareDailyLimit: APP_CONFIG.shareDailyLimit,
    shareRewardMinSeconds: APP_CONFIG.shareRewardMinSeconds,
    payAmountFen: APP_CONFIG.payAmountFen,
    payBuyCount: APP_CONFIG.payBuyCount,
    paymentMode: APP_CONFIG.paymentMode
  };
}

function publicUser(user) {
  return Object.assign({
    id: user.id,
    openid: user.openid,
    createdAt: user.createdAt,
    updatedAt: user.updatedAt,
    lastLoginAt: user.lastLoginAt
  }, userQuota(user));
}

function matchQuery(item, query) {
  const text = JSON.stringify(item).toLowerCase();
  return !query.keyword || text.includes(String(query.keyword).toLowerCase());
}

function parseQuery(url) {
  const result = {};
  for (const [key, value] of url.searchParams.entries()) {
    result[key] = value;
  }
  return result;
}

function filterByQuery(list, query) {
  return list.filter(item => {
    if (!matchQuery(item, query)) {
      return false;
    }
    if (query.testType && item.testType !== query.testType) {
      return false;
    }
    if (query.followStatus && item.followStatus !== query.followStatus) {
      return false;
    }
    if (query.payStatus && item.payStatus !== query.payStatus) {
      return false;
    }
    return true;
  }).sort((a, b) => String(b.createdAt || '').localeCompare(String(a.createdAt || '')));
}

function csvEscape(value) {
  const text = value === undefined || value === null ? '' : String(value);
  return `"${text.replace(/"/g, '""')}"`;
}

function sendCsv(res, filename, rows) {
  const content = rows.map(row => row.map(csvEscape).join(',')).join('\n');
  res.writeHead(200, {
    'content-type': 'text/csv; charset=utf-8',
    'content-disposition': `attachment; filename="${filename}"`,
    'access-control-allow-origin': '*'
  });
  res.end(`\uFEFF${content}`);
}

function ensureWechatPayConfig() {
  const shared = [
    ['WX_APPID', WECHAT_PAY_CONFIG.appid],
    ['WECHAT_PAY_MCH_ID', WECHAT_PAY_CONFIG.mchid],
    ['WECHAT_PAY_NOTIFY_URL', WECHAT_PAY_CONFIG.notifyUrl]
  ];
  const versionSpecific = WECHAT_PAY_CONFIG.apiVersion === '2'
    ? [['WECHAT_PAY_API_V2_KEY', WECHAT_PAY_CONFIG.apiV2Key]]
    : [
      ['WECHAT_PAY_SERIAL_NO', WECHAT_PAY_CONFIG.serialNo],
      ['WECHAT_PAY_PRIVATE_KEY 或 WECHAT_PAY_PRIVATE_KEY_PATH', WECHAT_PAY_CONFIG.privateKey],
      ['WECHAT_PAY_API_V3_KEY', WECHAT_PAY_CONFIG.apiV3Key]
    ];
  const missing = [];
  for (const [key, value] of shared.concat(versionSpecific)) {
    if (!value) {
      missing.push(key);
    }
  }

  if (missing.length) {
    throw new Error(`微信支付配置缺失：${missing.join('、')}`);
  }
}

function validateProductionConfig() {
  if (!IS_PRODUCTION) {
    return;
  }
  const adminPassword = process.env.ADMIN_PASSWORD || '';
  if (!adminPassword || adminPassword === 'admin123' || adminPassword === 'change-this-password') {
    throw new Error('生产环境必须设置非默认 ADMIN_PASSWORD');
  }
  if (!process.env.WX_APPID || !process.env.WX_SECRET) {
    throw new Error('生产环境必须设置 WX_APPID 和 WX_SECRET');
  }
  if (APP_CONFIG.paymentMode !== 'wechat') {
    throw new Error('生产环境 PAYMENT_MODE 必须为 wechat');
  }
  ensureWechatPayConfig();
  if (WECHAT_PAY_CONFIG.apiVersion !== '2' && !WECHAT_PAY_CONFIG.platformVerifyKey) {
    throw new Error('生产环境必须配置微信支付平台公钥或平台证书');
  }
  if (WECHAT_PAY_CONFIG.skipNotifyVerify) {
    throw new Error('生产环境禁止跳过微信支付回调验签');
  }
  if (!WECHAT_PAY_CONFIG.notifyUrl.startsWith('https://')) {
    throw new Error('生产环境微信支付回调必须使用 HTTPS');
  }
  if (!WECHAT_PAY_CONFIG.apiOrigin.startsWith('https://')) {
    throw new Error('生产环境微信支付 API 必须使用 HTTPS');
  }
}

function rsaSign(message) {
  return crypto
    .createSign('RSA-SHA256')
    .update(message, 'utf8')
    .sign(WECHAT_PAY_CONFIG.privateKey, 'base64');
}

function buildWechatPayAuthorization(method, urlPathWithQuery, body = '') {
  const timestamp = String(Math.floor(Date.now() / 1000));
  const nonce = nonceString();
  const message = `${method}\n${urlPathWithQuery}\n${timestamp}\n${nonce}\n${body}\n`;
  const signature = rsaSign(message);
  return `WECHATPAY2-SHA256-RSA2048 mchid="${WECHAT_PAY_CONFIG.mchid}",nonce_str="${nonce}",timestamp="${timestamp}",serial_no="${WECHAT_PAY_CONFIG.serialNo}",signature="${signature}"`;
}

function requestWechatPay(method, pathWithQuery, data) {
  const body = data ? JSON.stringify(data) : '';
  const authorization = buildWechatPayAuthorization(method, pathWithQuery, body);
  const apiUrl = new URL(WECHAT_PAY_CONFIG.apiOrigin);
  const transport = apiUrl.protocol === 'http:' ? http : https;

  return new Promise((resolve, reject) => {
    const req = transport.request({
      hostname: apiUrl.hostname,
      port: apiUrl.port || undefined,
      path: pathWithQuery,
      method,
      headers: {
        Authorization: authorization,
        Accept: 'application/json',
        'Content-Type': 'application/json',
        'Content-Length': Buffer.byteLength(body)
      }
    }, response => {
      let raw = '';
      response.on('data', chunk => raw += chunk);
      response.on('end', () => {
        let parsed = {};
        try {
          parsed = raw ? JSON.parse(raw) : {};
        } catch (error) {
          parsed = { raw };
        }
        if (response.statusCode >= 200 && response.statusCode < 300) {
          resolve(parsed);
          return;
        }
        reject(new Error(parsed.message || parsed.code || `微信支付请求失败：${response.statusCode}`));
      });
    });

    req.on('error', reject);
    req.write(body);
    req.end();
  });
}

function xmlEscape(value) {
  return String(value === undefined || value === null ? '' : value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

function buildWechatXml(values) {
  const fields = Object.entries(values).map(([key, value]) => `<${key}>${xmlEscape(value)}</${key}>`).join('');
  return `<xml>${fields}</xml>`;
}

function parseWechatXml(xml) {
  const result = {};
  const content = String(xml || '').replace(/^\s*<xml[^>]*>/i, '').replace(/<\/xml>\s*$/i, '');
  const pattern = /<([A-Za-z0-9_]+)>(?:<!\[CDATA\[([\s\S]*?)\]\]>|([\s\S]*?))<\/\1>/g;
  let match;
  while ((match = pattern.exec(content))) {
    result[match[1]] = (match[2] !== undefined ? match[2] : match[3]).trim()
      .replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&quot;/g, '"')
      .replace(/&apos;/g, "'").replace(/&amp;/g, '&');
  }
  return result;
}

function wechatPayV2Sign(values) {
  const canonical = Object.keys(values)
    .filter(key => key !== 'sign' && values[key] !== undefined && values[key] !== null && values[key] !== '')
    .sort()
    .map(key => `${key}=${values[key]}`)
    .join('&');
  const message = `${canonical}&key=${WECHAT_PAY_CONFIG.apiV2Key}`;
  if ((values.sign_type || WECHAT_PAY_CONFIG.apiV2SignType).toUpperCase() === 'HMAC-SHA256') {
    return crypto.createHmac('sha256', WECHAT_PAY_CONFIG.apiV2Key).update(message, 'utf8').digest('hex').toUpperCase();
  }
  return crypto.createHash('md5').update(message, 'utf8').digest('hex').toUpperCase();
}

function secureTextEqual(left, right) {
  const a = Buffer.from(String(left || ''), 'utf8');
  const b = Buffer.from(String(right || ''), 'utf8');
  return a.length === b.length && crypto.timingSafeEqual(a, b);
}

function requestWechatPayV2(values) {
  const signed = Object.assign({}, values, { sign: wechatPayV2Sign(values) });
  const body = buildWechatXml(signed);
  const apiUrl = new URL(WECHAT_PAY_CONFIG.apiOrigin);
  const transport = apiUrl.protocol === 'http:' ? http : https;
  return new Promise((resolve, reject) => {
    const req = transport.request({
      hostname: apiUrl.hostname,
      port: apiUrl.port || undefined,
      path: '/pay/unifiedorder',
      method: 'POST',
      headers: { 'Content-Type': 'text/xml; charset=utf-8', 'Content-Length': Buffer.byteLength(body) }
    }, response => {
      let raw = '';
      response.on('data', chunk => raw += chunk);
      response.on('end', () => {
        const parsed = parseWechatXml(raw);
        const expectedSign = wechatPayV2Sign(parsed);
        if (parsed.sign && !secureTextEqual(parsed.sign, expectedSign)) {
          reject(new Error('微信支付 API v2 响应验签失败'));
          return;
        }
        if (parsed.return_code !== 'SUCCESS' || parsed.result_code !== 'SUCCESS') {
          reject(new Error(parsed.err_code_des || parsed.return_msg || parsed.err_code || '微信支付 API v2 下单失败'));
          return;
        }
        resolve(parsed);
      });
    });
    req.on('error', reject);
    req.end(body);
  });
}

async function createWechatJsapiPaymentV3(order, user) {
  ensureWechatPayConfig();
  const payload = {
    appid: WECHAT_PAY_CONFIG.appid,
    mchid: WECHAT_PAY_CONFIG.mchid,
    description: WECHAT_PAY_CONFIG.description,
    out_trade_no: order.outTradeNo,
    notify_url: WECHAT_PAY_CONFIG.notifyUrl,
    amount: {
      total: order.amount,
      currency: 'CNY'
    },
    payer: {
      openid: user.openid
    }
  };
  const prepay = await requestWechatPay('POST', '/v3/pay/transactions/jsapi', payload);
  if (!prepay.prepay_id) {
    throw new Error('微信支付下单失败：未返回 prepay_id');
  }

  const timeStamp = String(Math.floor(Date.now() / 1000));
  const nonceStr = nonceString();
  const payPackage = `prepay_id=${prepay.prepay_id}`;
  const paySign = rsaSign(`${WECHAT_PAY_CONFIG.appid}\n${timeStamp}\n${nonceStr}\n${payPackage}\n`);

  return {
    prepayId: prepay.prepay_id,
    payment: {
      timeStamp,
      nonceStr,
      package: payPackage,
      signType: 'RSA',
      paySign
    }
  };
}

async function createWechatJsapiPaymentV2(order, user) {
  ensureWechatPayConfig();
  const nonceStr = nonceString();
  const prepay = await requestWechatPayV2({
    appid: WECHAT_PAY_CONFIG.appid,
    mch_id: WECHAT_PAY_CONFIG.mchid,
    nonce_str: nonceStr,
    sign_type: WECHAT_PAY_CONFIG.apiV2SignType,
    body: WECHAT_PAY_CONFIG.description,
    out_trade_no: order.outTradeNo,
    total_fee: order.amount,
    spbill_create_ip: process.env.WECHAT_PAY_CLIENT_IP || '127.0.0.1',
    notify_url: WECHAT_PAY_CONFIG.notifyUrl,
    trade_type: 'JSAPI',
    openid: user.openid
  });
  if (!prepay.prepay_id) throw new Error('微信支付 API v2 下单失败：未返回 prepay_id');
  const timeStamp = String(Math.floor(Date.now() / 1000));
  const payment = {
    appId: WECHAT_PAY_CONFIG.appid,
    timeStamp,
    nonceStr: nonceString(),
    package: `prepay_id=${prepay.prepay_id}`,
    signType: WECHAT_PAY_CONFIG.apiV2SignType
  };
  payment.paySign = wechatPayV2Sign(payment);
  delete payment.appId;
  return { prepayId: prepay.prepay_id, payment };
}

function createWechatJsapiPayment(order, user) {
  return WECHAT_PAY_CONFIG.apiVersion === '2'
    ? createWechatJsapiPaymentV2(order, user)
    : createWechatJsapiPaymentV3(order, user);
}

function verifyWechatPayNotify(headers, rawBody) {
  if (WECHAT_PAY_CONFIG.skipNotifyVerify) {
    return true;
  }
  if (!WECHAT_PAY_CONFIG.platformVerifyKey) {
    return false;
  }
  const timestamp = headers['wechatpay-timestamp'];
  const nonce = headers['wechatpay-nonce'];
  const signature = headers['wechatpay-signature'];
  const serial = headers['wechatpay-serial'];
  if (!timestamp || !nonce || !signature) {
    return false;
  }
  if (WECHAT_PAY_CONFIG.platformKeyId && serial !== WECHAT_PAY_CONFIG.platformKeyId) {
    return false;
  }
  const message = `${timestamp}\n${nonce}\n${rawBody}\n`;
  return crypto
    .createVerify('RSA-SHA256')
    .update(message, 'utf8')
    .verify(WECHAT_PAY_CONFIG.platformVerifyKey, signature, 'base64');
}

function decryptWechatPayResource(resource) {
  if (!WECHAT_PAY_CONFIG.apiV3Key || Buffer.byteLength(WECHAT_PAY_CONFIG.apiV3Key) !== 32) {
    throw new Error('WECHAT_PAY_API_V3_KEY 必须是 32 字节');
  }
  if (!resource || resource.algorithm !== 'AEAD_AES_256_GCM') {
    throw new Error('不支持的微信支付通知加密算法');
  }
  const encrypted = Buffer.from(resource.ciphertext, 'base64');
  const authTag = encrypted.slice(encrypted.length - 16);
  const ciphertext = encrypted.slice(0, encrypted.length - 16);
  const decipher = crypto.createDecipheriv(
    'aes-256-gcm',
    Buffer.from(WECHAT_PAY_CONFIG.apiV3Key, 'utf8'),
    Buffer.from(resource.nonce, 'utf8')
  );
  decipher.setAuthTag(authTag);
  if (resource.associated_data) {
    decipher.setAAD(Buffer.from(resource.associated_data, 'utf8'));
  }
  const decrypted = Buffer.concat([decipher.update(ciphertext), decipher.final()]).toString('utf8');
  return JSON.parse(decrypted);
}

function markOrderPaid(store, outTradeNo, transactionId = '') {
  const order = store.paymentOrders.find(item => item.outTradeNo === outTradeNo);
  if (!order) {
    return { ok: false, reason: 'ORDER_NOT_FOUND' };
  }
  const user = store.users.find(item => item.id === order.userId);
  if (!user) {
    return { ok: false, reason: 'USER_NOT_FOUND' };
  }
  if (order.payStatus !== 'paid') {
    order.payStatus = 'paid';
    order.paidAt = now();
    order.transactionId = transactionId || order.transactionId || '';
    user.remainingCount += order.buyCount;
    user.paidCount += order.buyCount;
    user.updatedAt = now();
  }
  return { ok: true, order, user };
}

function validateWechatTransaction(order, transaction) {
  if (transaction.mchid && transaction.mchid !== WECHAT_PAY_CONFIG.mchid) {
    throw new Error('支付通知商户号不匹配');
  }
  if (transaction.appid && transaction.appid !== WECHAT_PAY_CONFIG.appid) {
    throw new Error('支付通知 AppID 不匹配');
  }
  if (!transaction.amount || Number(transaction.amount.total) !== Number(order.amount)) {
    throw new Error('支付通知金额不匹配');
  }
  if (transaction.amount.currency && transaction.amount.currency !== 'CNY') {
    throw new Error('支付通知币种不匹配');
  }
}

function wechatNotifyResponse(res, statusCode, code, message) {
  json(res, statusCode, { code, message });
}

function wechatV2NotifyResponse(res, success, message) {
  const body = buildWechatXml({
    return_code: success ? 'SUCCESS' : 'FAIL',
    return_msg: message || (success ? 'OK' : 'FAIL')
  });
  res.writeHead(200, { 'content-type': 'text/xml; charset=utf-8' });
  res.end(body);
}

async function handleApi(req, res, url) {
  const store = readStore();
  const bodyPayload = ['POST', 'PATCH'].includes(req.method) ? await parseBody(req) : { parsed: {}, raw: '' };
  const body = bodyPayload.parsed;
  const rawBody = bodyPayload.raw;
  const query = parseQuery(url);
  const route = `${req.method} ${url.pathname}`;

  if (route === 'POST /api/mini/pay/notify') {
    if (APP_CONFIG.paymentMode !== 'wechat') {
      wechatNotifyResponse(res, 200, 'SUCCESS', '成功');
      return;
    }
    if (WECHAT_PAY_CONFIG.apiVersion === '2') {
      try {
        if (!body.sign || !secureTextEqual(body.sign, wechatPayV2Sign(body))) throw new Error('微信支付通知验签失败');
        if (body.return_code !== 'SUCCESS' || body.result_code !== 'SUCCESS') {
          wechatV2NotifyResponse(res, true, '非成功支付通知已忽略');
          return;
        }
        const order = store.paymentOrders.find(item => item.outTradeNo === body.out_trade_no);
        if (!order) throw new Error('ORDER_NOT_FOUND');
        if (body.mch_id !== WECHAT_PAY_CONFIG.mchid) throw new Error('支付通知商户号不匹配');
        if (body.appid !== WECHAT_PAY_CONFIG.appid) throw new Error('支付通知 AppID 不匹配');
        if (Number(body.total_fee) !== Number(order.amount)) throw new Error('支付通知金额不匹配');
        const result = markOrderPaid(store, body.out_trade_no, body.transaction_id);
        if (!result.ok) throw new Error(result.reason);
        writeStore(store);
        wechatV2NotifyResponse(res, true, 'OK');
      } catch (error) {
        wechatV2NotifyResponse(res, false, error.message || '支付通知处理失败');
      }
      return;
    }
    if (!verifyWechatPayNotify(req.headers, rawBody)) {
      wechatNotifyResponse(res, 401, 'FAIL', '微信支付通知验签失败');
      return;
    }
    try {
      const transaction = decryptWechatPayResource(body.resource);
      if (transaction.trade_state !== 'SUCCESS') {
        wechatNotifyResponse(res, 200, 'SUCCESS', '非成功支付通知已忽略');
        return;
      }
      const order = store.paymentOrders.find(item => item.outTradeNo === transaction.out_trade_no);
      if (!order) {
        wechatNotifyResponse(res, 404, 'FAIL', 'ORDER_NOT_FOUND');
        return;
      }
      validateWechatTransaction(order, transaction);
      const result = markOrderPaid(store, transaction.out_trade_no, transaction.transaction_id);
      if (!result.ok) {
        wechatNotifyResponse(res, 404, 'FAIL', result.reason);
        return;
      }
      writeStore(store);
      wechatNotifyResponse(res, 200, 'SUCCESS', '成功');
    } catch (error) {
      wechatNotifyResponse(res, 500, 'FAIL', error.message || '支付通知处理失败');
    }
    return;
  }

  if (route === 'POST /api/mini/auth/login') {
    let openid;
    try {
      openid = await getWechatOpenid(body.code);
    } catch (error) {
      fail(res, 502, error.message || '微信登录失败');
      return;
    }
    let user = store.users.find(item => item.openid === openid);
    if (!user) {
      user = {
        id: store.counters.user++,
        openid,
        remainingCount: APP_CONFIG.freeTestCount,
        freeCount: APP_CONFIG.freeTestCount,
        shareCount: 0,
        paidCount: 0,
        usedCount: 0,
        createdAt: now(),
        updatedAt: now(),
        lastLoginAt: now()
      };
      store.users.push(user);
    } else {
      user.lastLoginAt = now();
      user.updatedAt = now();
    }
    const sessionToken = token('mini');
    store.sessions.push({ token: sessionToken, userId: user.id, createdAt: now() });
    writeStore(store);
    ok(res, { token: sessionToken, remainingCount: user.remainingCount, user: publicUser(user), config: publicMiniConfig() });
    return;
  }

  if (route === 'GET /api/mini/quota') {
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    ok(res, Object.assign({ config: publicMiniConfig() }, userQuota(user)));
    return;
  }

  if (route === 'POST /api/mini/test/complete') {
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    if (user.remainingCount <= 0) {
      ok(res, { allowed: false, remainingCount: 0, reason: 'NO_QUOTA' });
      return;
    }
    const beforeCount = user.remainingCount;
    user.remainingCount -= 1;
    user.usedCount += 1;
    user.updatedAt = now();
    const result = body.result || {};
    const record = {
      id: store.counters.testRecord++,
      userId: user.id,
      openid: user.openid,
      testType: body.testType || 'unknown',
      testTitle: body.testTitle || '政策自测',
      score: result.score === undefined ? null : result.score,
      statusTag: result.statusTag || '',
      statusText: result.status || result.recommendedPath || '',
      answers: body.answers || {},
      result,
      beforeCount,
      afterCount: user.remainingCount,
      createdAt: now()
    };
    store.testRecords.push(record);
    writeStore(store);
    ok(res, { allowed: true, remainingCount: user.remainingCount, testRecordId: record.id });
    return;
  }

  if (route === 'POST /api/mini/share/start') {
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    cleanupShareIntents(store);
    const createdAt = now();
    const expiresAt = new Date(Date.now() + 30 * 60 * 1000).toISOString();
    const intent = {
      id: store.counters.shareIntent++,
      userId: user.id,
      openid: user.openid,
      token: token('share'),
      shareScene: body.shareScene || 'chat',
      createdAt,
      expiresAt,
      claimed: false,
      claimedAt: ''
    };
    store.shareIntents.push(intent);
    writeStore(store);
    ok(res, {
      shareToken: intent.token,
      shareScene: intent.shareScene,
      minClaimSeconds: APP_CONFIG.shareRewardMinSeconds,
      expiresAt,
      config: publicMiniConfig()
    });
    return;
  }

  if (route === 'POST /api/mini/share/claim') {
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    cleanupShareIntents(store);
    const shareToken = String(body.shareToken || '');
    if (!shareToken) {
      fail(res, 400, '请先完成分享后再领取奖励');
      return;
    }
    const intent = store.shareIntents.find(item => item.token === shareToken && item.openid === user.openid);
    if (!intent) {
      fail(res, 400, '分享凭证无效，请重新分享');
      return;
    }
    if (intent.claimed) {
      ok(res, {
        rewarded: false,
        rewardCount: 0,
        remainingCount: user.remainingCount,
        rejectReason: '这次分享奖励已领取',
        config: publicMiniConfig()
      });
      return;
    }
    if (toTime(intent.expiresAt) && toTime(intent.expiresAt) < Date.now()) {
      intent.claimed = true;
      intent.claimedAt = now();
      writeStore(store);
      ok(res, {
        rewarded: false,
        rewardCount: 0,
        remainingCount: user.remainingCount,
        rejectReason: '分享已超时，请重新分享',
        config: publicMiniConfig()
      });
      return;
    }
    const elapsedMs = Date.now() - toTime(intent.createdAt);
    const minClaimMs = Math.max(APP_CONFIG.shareRewardMinSeconds, 0) * 1000;
    if (elapsedMs < minClaimMs) {
      ok(res, {
        rewarded: false,
        rewardCount: 0,
        remainingCount: user.remainingCount,
        rejectReason: '分享还未完成，请返回小程序后稍等一下',
        retryAfterSeconds: Math.ceil((minClaimMs - elapsedMs) / 1000),
        config: publicMiniConfig()
      });
      return;
    }
    const today = todayKey();
    const rewardedToday = store.shareRecords.filter(item => item.openid === user.openid && item.rewarded && todayKey(item.createdAt) === today).length;
    const dailyLimit = APP_CONFIG.shareDailyLimit;
    const duplicateTicket = body.shareTicket && store.shareRecords.some(item => item.shareTicket === body.shareTicket && item.rewarded);
    let rewarded = false;
    let rejectReason = '';
    if (duplicateTicket) {
      rejectReason = '该分享已领取过奖励';
    } else if (rewardedToday >= dailyLimit) {
      rejectReason = '今日分享奖励已达上限';
    } else {
      rewarded = true;
      user.remainingCount += APP_CONFIG.shareRewardCount;
      user.shareCount += APP_CONFIG.shareRewardCount;
      user.updatedAt = now();
    }
    intent.claimed = true;
    intent.claimedAt = now();
    const record = {
      id: store.counters.shareRecord++,
      userId: user.id,
      openid: user.openid,
      shareIntentId: intent.id,
      shareToken,
      shareScene: body.shareScene || 'unknown',
      shareTicket: body.shareTicket || '',
      rewardCount: rewarded ? APP_CONFIG.shareRewardCount : 0,
      rewarded,
      rejectReason,
      createdAt: now()
    };
    store.shareRecords.push(record);
    writeStore(store);
    ok(res, { rewarded, rewardCount: record.rewardCount, remainingCount: user.remainingCount, rejectReason, config: publicMiniConfig() });
    return;
  }

  if (route === 'POST /api/mini/pay/create') {
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    if (!['mock', 'wechat'].includes(APP_CONFIG.paymentMode)) {
      fail(res, 400, 'PAYMENT_MODE 只能是 mock 或 wechat');
      return;
    }
    const outTradeNo = `T${Date.now()}${Math.floor(Math.random() * 1000)}`;
    const order = {
      id: null,
      userId: user.id,
      openid: user.openid,
      outTradeNo,
      transactionId: '',
      amount: APP_CONFIG.payAmountFen,
      buyCount: APP_CONFIG.payBuyCount,
      payStatus: 'pending',
      paymentMode: APP_CONFIG.paymentMode,
      prepayId: '',
      createdAt: now(),
      paidAt: ''
    };
    try {
      if (APP_CONFIG.paymentMode === 'wechat') {
        const jsapi = await createWechatJsapiPayment(order, user);
        order.prepayId = jsapi.prepayId;
        const latestStore = readStore();
        order.id = latestStore.counters.paymentOrder++;
        latestStore.paymentOrders.push(order);
        writeStore(latestStore);
        ok(res, {
          outTradeNo,
          mock: false,
          amount: order.amount,
          buyCount: order.buyCount,
          payment: jsapi.payment,
          config: publicMiniConfig()
        });
        return;
      }

      order.id = store.counters.paymentOrder++;
      store.paymentOrders.push(order);
      writeStore(store);
      ok(res, {
        outTradeNo,
        mock: true,
        amount: order.amount,
        buyCount: order.buyCount,
        config: publicMiniConfig(),
        payment: {
          timeStamp: String(Math.floor(Date.now() / 1000)),
          nonceStr: token('nonce'),
          package: `prepay_id=${outTradeNo}`,
          signType: 'RSA',
          paySign: 'MOCK_PAY_SIGN'
        }
      });
    } catch (error) {
      fail(res, 500, error.message || '创建支付订单失败');
    }
    return;
  }

  if (route === 'POST /api/mini/pay/mock-success') {
    if (APP_CONFIG.paymentMode !== 'mock') {
      fail(res, 403, '正式支付模式禁止模拟入账');
      return;
    }
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    const order = store.paymentOrders.find(item => item.outTradeNo === body.outTradeNo && item.openid === user.openid);
    if (!order) {
      fail(res, 404, '订单不存在');
      return;
    }
    markOrderPaid(store, order.outTradeNo, `mock_${order.outTradeNo}`);
    writeStore(store);
    ok(res, { remainingCount: user.remainingCount, order, config: publicMiniConfig() });
    return;
  }

  if (route === 'POST /api/mini/forms') {
    const user = requireMiniUser(req, res, store);
    if (!user) return;
    const form = {
      id: store.counters.leadForm++,
      userId: user.id,
      openid: user.openid,
      testRecordId: body.testRecordId || null,
      testType: body.testType || '',
      name: body.name || '',
      phone: body.phone || '',
      wechatId: body.wechatId || '',
      city: body.city || '',
      consultType: body.consultType || '',
      consultTitle: body.consultTitle || '',
      sourcePage: body.sourcePage || '',
      resultStatus: body.resultStatus || '',
      remark: body.remark || '',
      followStatus: 'new',
      salesOwner: body.salesOwner || '',
      intentionLevel: body.intentionLevel || 'normal',
      latestContactAt: body.latestContactAt || '',
      nextFollowUpAt: body.nextFollowUpAt || '',
      followRemark: body.followRemark || '',
      createdAt: now(),
      updatedAt: now()
    };
    store.leadForms.push(form);
    writeStore(store);
    ok(res, { success: true, formId: form.id });
    return;
  }

  if (route === 'POST /api/admin/login') {
    const username = process.env.ADMIN_USER || 'admin';
    const password = process.env.ADMIN_PASSWORD || 'admin123';
    if (body.username !== username || body.password !== password) {
      fail(res, 401, '账号或密码错误');
      return;
    }
    const adminToken = token('admin');
    store.adminSessions.push({ token: adminToken, createdAt: now() });
    writeStore(store);
    ok(res, { token: adminToken });
    return;
  }

  if (url.pathname.startsWith('/api/admin/')) {
    if (!requireAdmin(req, res, store)) return;
  }

  if (route === 'GET /api/admin/dashboard') {
    const today = todayKey();
    ok(res, {
      users: store.users.length,
      testsToday: store.testRecords.filter(item => todayKey(item.createdAt) === today).length,
      formsToday: store.leadForms.filter(item => todayKey(item.createdAt) === today).length,
      sharesToday: store.shareRecords.filter(item => todayKey(item.createdAt) === today).length,
      paidToday: store.paymentOrders.filter(item => item.payStatus === 'paid' && todayKey(item.paidAt) === today).length,
      config: {
        freeTestCount: APP_CONFIG.freeTestCount,
        shareRewardCount: APP_CONFIG.shareRewardCount,
        shareDailyLimit: APP_CONFIG.shareDailyLimit,
        shareRewardMinSeconds: APP_CONFIG.shareRewardMinSeconds,
        payAmountFen: APP_CONFIG.payAmountFen,
        payBuyCount: APP_CONFIG.payBuyCount,
        paymentMode: APP_CONFIG.paymentMode
      }
    });
    return;
  }

  if (route === 'GET /api/admin/forms') {
    ok(res, filterByQuery(store.leadForms, query).map(item => Object.assign({
      salesOwner: '',
      intentionLevel: 'normal',
      latestContactAt: '',
      nextFollowUpAt: '',
      followRemark: ''
    }, item)));
    return;
  }

  if (route === 'GET /api/admin/forms/export') {
    const rows = [[
      '提交时间',
      '咨询入口',
      '咨询类型',
      '来源页面',
      '测试类型',
      '结果',
      '姓名',
      '手机号',
      '微信号',
      '城市',
      '销售归属',
      '意向等级',
      '最近联系时间',
      '下次跟进时间',
      '备注',
      '跟进备注',
      '跟进状态',
      'openid'
    ]]
      .concat(filterByQuery(store.leadForms, query).map(item => [
        item.createdAt,
        item.consultTitle,
        item.consultType,
        item.sourcePage,
        item.testType,
        item.resultStatus,
        item.name,
        item.phone,
        item.wechatId,
        item.city,
        item.salesOwner || '',
        item.intentionLevel || 'normal',
        item.latestContactAt || '',
        item.nextFollowUpAt || '',
        item.remark,
        item.followRemark || '',
        item.followStatus,
        item.openid
      ]));
    sendCsv(res, 'lead-forms.csv', rows);
    return;
  }

  if (req.method === 'PATCH' && /^\/api\/admin\/forms\/\d+\/follow-status$/.test(url.pathname)) {
    const id = Number(url.pathname.split('/')[4]);
    const form = store.leadForms.find(item => item.id === id);
    if (!form) {
      fail(res, 404, '表单不存在');
      return;
    }
    form.followStatus = body.followStatus || form.followStatus;
    form.updatedAt = now();
    writeStore(store);
    ok(res, form);
    return;
  }

  if (req.method === 'PATCH' && /^\/api\/admin\/forms\/\d+$/.test(url.pathname)) {
    const id = Number(url.pathname.split('/')[4]);
    const form = store.leadForms.find(item => item.id === id);
    if (!form) {
      fail(res, 404, '表单不存在');
      return;
    }
    form.followStatus = body.followStatus || form.followStatus || 'new';
    form.salesOwner = body.salesOwner === undefined ? (form.salesOwner || '') : String(body.salesOwner || '').trim();
    form.intentionLevel = body.intentionLevel || form.intentionLevel || 'normal';
    form.latestContactAt = body.latestContactAt || '';
    form.nextFollowUpAt = body.nextFollowUpAt || '';
    form.followRemark = body.followRemark === undefined ? (form.followRemark || '') : String(body.followRemark || '').trim();
    form.updatedAt = now();
    writeStore(store);
    ok(res, form);
    return;
  }

  if (route === 'GET /api/admin/test-records') {
    ok(res, filterByQuery(store.testRecords, query));
    return;
  }

  if (route === 'GET /api/admin/share-records') {
    ok(res, filterByQuery(store.shareRecords, query));
    return;
  }

  if (route === 'GET /api/admin/payment-orders') {
    ok(res, filterByQuery(store.paymentOrders, query));
    return;
  }

  if (route === 'GET /api/admin/users') {
    ok(res, store.users.map(publicUser).sort((a, b) => String(b.updatedAt).localeCompare(String(a.updatedAt))));
    return;
  }

  if (req.method === 'PATCH' && /^\/api\/admin\/users\/\d+\/quota$/.test(url.pathname)) {
    const id = Number(url.pathname.split('/')[4]);
    const user = store.users.find(item => item.id === id);
    if (!user) {
      fail(res, 404, '用户不存在');
      return;
    }
    user.remainingCount = Math.max(0, Number(body.remainingCount || 0));
    user.updatedAt = now();
    writeStore(store);
    ok(res, publicUser(user));
    return;
  }

  fail(res, 404, '接口不存在');
}

function serveStatic(req, res, url) {
  const filePath = url.pathname === '/' ? path.join(PUBLIC_DIR, 'index.html') : path.join(PUBLIC_DIR, url.pathname);
  if (!filePath.startsWith(PUBLIC_DIR) || !fs.existsSync(filePath)) {
    res.writeHead(404);
    res.end('Not found');
    return;
  }
  const ext = path.extname(filePath);
  const typeMap = {
    '.html': 'text/html; charset=utf-8',
    '.css': 'text/css; charset=utf-8',
    '.js': 'application/javascript; charset=utf-8'
  };
  res.writeHead(200, { 'content-type': typeMap[ext] || 'application/octet-stream' });
  fs.createReadStream(filePath).pipe(res);
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, `http://${req.headers.host}`);
  if (req.method === 'OPTIONS') {
    json(res, 200, {});
    return;
  }
  try {
    if (url.pathname.startsWith('/api/')) {
      await handleApi(req, res, url);
      return;
    }
    serveStatic(req, res, url);
  } catch (error) {
    console.error(error);
    fail(res, 500, error.message || '服务异常');
  }
});

validateProductionConfig();

if (process.env.VALIDATE_ONLY === 'true') {
  console.log(`Production configuration valid for WeChat Pay API v${WECHAT_PAY_CONFIG.apiVersion}.`);
} else {
  server.listen(PORT, HOST, () => {
    console.log(`Mini admin server: http://${HOST}:${PORT}`);
    console.log(`Admin user: ${process.env.ADMIN_USER || 'admin'}`);
  });
}
