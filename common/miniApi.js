const IS_PRODUCTION = process.env.NODE_ENV === 'production';
const DEFAULT_API_BASE_URL = IS_PRODUCTION
  ? 'https://www.xsxxshw.com/mini-admin'
  : 'http://127.0.0.1:8787';
const LOCAL_FREE_TEST_COUNT = 3;
const LOCAL_QUOTA_VERSION = 'free-count-3-v2';

const STORAGE_KEYS = {
  apiBaseUrl: 'mini_api_base_url',
  token: 'mini_auth_token',
  quota: 'mini_quota',
  localQuotaVersion: 'mini_local_quota_version',
  runtimeConfig: 'mini_runtime_config'
};

const DEFAULT_RUNTIME_CONFIG = {
  freeTestCount: 3,
  shareRewardCount: 3,
  shareDailyLimit: 3,
  shareRewardMinSeconds: 3,
  payAmountFen: 500,
  payBuyCount: 3,
  paymentMode: IS_PRODUCTION ? 'wechat' : 'mock'
};

function getApiBaseUrl() {
  const savedUrl = normalizeApiBaseUrl(uni.getStorageSync(STORAGE_KEYS.apiBaseUrl));
  if (savedUrl && isAllowedApiBaseUrl(savedUrl)) {
    return savedUrl;
  }

  if (savedUrl) {
    uni.removeStorageSync(STORAGE_KEYS.apiBaseUrl);
  }

  return DEFAULT_API_BASE_URL;
}

function setApiBaseUrl(url) {
  uni.setStorageSync(STORAGE_KEYS.apiBaseUrl, normalizeApiBaseUrl(url));
}

function getToken() {
  return uni.getStorageSync(STORAGE_KEYS.token) || '';
}

function setToken(token) {
  uni.setStorageSync(STORAGE_KEYS.token, token || '');
}

function getCachedQuota() {
  return Number(uni.getStorageSync(STORAGE_KEYS.quota) || 0);
}

function setCachedQuota(count) {
  const value = Number(count || 0);
  uni.setStorageSync(STORAGE_KEYS.quota, value);
  uni.$emit('quotaChanged', value);
}

function normalizeRuntimeConfig(raw = {}) {
  const source = raw && typeof raw === 'object' ? raw : {};
  return {
    freeTestCount: Number(source.freeTestCount || DEFAULT_RUNTIME_CONFIG.freeTestCount),
    shareRewardCount: Number(source.shareRewardCount || DEFAULT_RUNTIME_CONFIG.shareRewardCount),
    shareDailyLimit: Number(source.shareDailyLimit || DEFAULT_RUNTIME_CONFIG.shareDailyLimit),
    shareRewardMinSeconds: Number(source.shareRewardMinSeconds || DEFAULT_RUNTIME_CONFIG.shareRewardMinSeconds),
    payAmountFen: Number(source.payAmountFen || DEFAULT_RUNTIME_CONFIG.payAmountFen),
    payBuyCount: Number(source.payBuyCount || DEFAULT_RUNTIME_CONFIG.payBuyCount),
    paymentMode: String(source.paymentMode || DEFAULT_RUNTIME_CONFIG.paymentMode)
  };
}

function getCachedRuntimeConfig() {
  const stored = uni.getStorageSync(STORAGE_KEYS.runtimeConfig);
  if (!stored) {
    return Object.assign({}, DEFAULT_RUNTIME_CONFIG);
  }
  if (typeof stored === 'string') {
    try {
      return normalizeRuntimeConfig(JSON.parse(stored));
    } catch (error) {
      return Object.assign({}, DEFAULT_RUNTIME_CONFIG);
    }
  }
  return normalizeRuntimeConfig(stored);
}

function setCachedRuntimeConfig(config = {}) {
  const value = normalizeRuntimeConfig(config);
  uni.setStorageSync(STORAGE_KEYS.runtimeConfig, value);
  uni.$emit('runtimeConfigChanged', value);
  return value;
}

function updateRuntimeConfig(source) {
  if (!source || typeof source !== 'object') {
    return getCachedRuntimeConfig();
  }
  const candidate = source.config && typeof source.config === 'object'
    ? source.config
    : source;
  const runtimeKeys = Object.keys(DEFAULT_RUNTIME_CONFIG);
  const hasRuntimeConfig = runtimeKeys.some(key => candidate[key] !== undefined);
  if (!hasRuntimeConfig) {
    return getCachedRuntimeConfig();
  }
  return setCachedRuntimeConfig(candidate);
}

function normalizeQuota(data = {}) {
  if (data.remainingCount === undefined && data.quota !== undefined) {
    data.remainingCount = data.quota;
  }
  return data;
}

function formatPriceFen(amountFen) {
  const amount = Math.max(Number(amountFen || 0), 0);
  const yuan = amount / 100;
  if (Number.isInteger(yuan)) {
    return `${yuan}元`;
  }
  return `${yuan.toFixed(2).replace(/0+$/, '').replace(/\.$/, '')}元`;
}

function getOfferSummary(config = getCachedRuntimeConfig()) {
  const runtimeConfig = normalizeRuntimeConfig(config);
  return {
    shareRewardCount: runtimeConfig.shareRewardCount,
    payAmountFen: runtimeConfig.payAmountFen,
    payBuyCount: runtimeConfig.payBuyCount,
    payAmountText: formatPriceFen(runtimeConfig.payAmountFen),
    quotaModalText: `你的免费测试次数已用完。可以分享到群聊或朋友圈获得 ${runtimeConfig.shareRewardCount} 次，也可以 ${formatPriceFen(runtimeConfig.payAmountFen)}购买 ${runtimeConfig.payBuyCount} 次。`,
    shareButtonText: `分享获取 ${runtimeConfig.shareRewardCount} 次`,
    payButtonText: `${formatPriceFen(runtimeConfig.payAmountFen)}购买 ${runtimeConfig.payBuyCount} 次`,
    paySuccessText: `已增加 ${runtimeConfig.payBuyCount} 次`
  };
}

function getPaymentMismatchMessage(order, config = getCachedRuntimeConfig()) {
  const runtimeConfig = normalizeRuntimeConfig(config);
  const actualAmount = Number(order && order.amount);
  const actualBuyCount = Number(order && order.buyCount);
  if (!actualAmount || !actualBuyCount) {
    return '';
  }
  if (actualAmount === runtimeConfig.payAmountFen && actualBuyCount === runtimeConfig.payBuyCount) {
    return '';
  }
  return `支付配置异常：页面显示${formatPriceFen(runtimeConfig.payAmountFen)}购买${runtimeConfig.payBuyCount}次，但服务端实际下单为${formatPriceFen(actualAmount)}购买${actualBuyCount}次。请先更新后台配置后再支付。`;
}

function normalizeApiBaseUrl(url) {
  return String(url || '').trim().replace(/\/+$/, '');
}

function isLocalApiBaseUrl(url) {
  return /^https?:\/\/(127\.0\.0\.1|localhost)(:\d+)?/i.test(url);
}

function isAllowedApiBaseUrl(url) {
  if (/^https:\/\//i.test(url)) {
    return true;
  }
  return !IS_PRODUCTION && isLocalApiBaseUrl(url);
}

function getLocalFallbackQuota() {
  const version = uni.getStorageSync(STORAGE_KEYS.localQuotaVersion);
  const stored = uni.getStorageSync(STORAGE_KEYS.quota);
  const cached = stored === '' || stored === undefined || stored === null
    ? null
    : Number(stored);

  if (version !== LOCAL_QUOTA_VERSION || cached === null || Number.isNaN(cached) || cached > LOCAL_FREE_TEST_COUNT) {
    uni.setStorageSync(STORAGE_KEYS.localQuotaVersion, LOCAL_QUOTA_VERSION);
    setCachedQuota(LOCAL_FREE_TEST_COUNT);
    return LOCAL_FREE_TEST_COUNT;
  }

  return Math.max(cached, 0);
}

function request(path, options = {}) {
  const token = getToken();
  const header = Object.assign({
    'content-type': 'application/json'
  }, options.header || {});

  if (token) {
    header.Authorization = `Bearer ${token}`;
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: `${getApiBaseUrl()}${path}`,
      method: options.method || 'GET',
      data: options.data || {},
      header,
      timeout: options.timeout || 2500,
      success: (res) => {
        const body = res.data || {};
        if (res.statusCode >= 200 && res.statusCode < 300 && body.code !== 401 && body.success !== false) {
          resolve(body.data !== undefined ? body.data : body);
          return;
        }
        if (body && typeof body === 'object') {
          body.statusCode = res.statusCode;
        }
        reject(body);
      },
      fail: reject
    });
  });
}

function shouldUseLocalFallback(error) {
  const apiBaseUrl = getApiBaseUrl();
  return !IS_PRODUCTION && isLocalApiBaseUrl(apiBaseUrl);
}

function isLegacyShareStartMissing(error) {
  const statusCode = Number(error && (error.statusCode || error.code));
  const message = String(error && (error.message || error.msg || error.error) || '');
  return statusCode === 404 || /接口不存在|not found/i.test(message);
}

function createLocalToken() {
  const token = getToken() || `local-${Date.now()}`;
  setToken(token);
  getLocalFallbackQuota();
  return token;
}

function wxLoginCode() {
  return new Promise((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: (res) => resolve(res.code || `dev-${Date.now()}`),
      fail: () => resolve(`dev-${Date.now()}`)
    });
  });
}

async function ensureLogin(force = false) {
  if (!force && getToken()) {
    return getToken();
  }

  const code = await wxLoginCode();
  let data;
  try {
    data = await request('/api/mini/auth/login', {
      method: 'POST',
      data: { code }
    });
  } catch (error) {
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    return createLocalToken();
  }

  data = normalizeQuota(data);
  updateRuntimeConfig(data);
  setToken(data.token);
  setCachedQuota(data.remainingCount);
  return data.token;
}

async function authenticatedRequest(path, options = {}) {
  await ensureLogin();
  try {
    return await request(path, options);
  } catch (error) {
    const statusCode = Number(error && (error.code || error.statusCode));
    if (statusCode !== 401) {
      throw error;
    }

    setToken('');
    await ensureLogin(true);
    return request(path, options);
  }
}

async function fetchQuota() {
  let data;
  try {
    data = await authenticatedRequest('/api/mini/quota');
  } catch (error) {
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    data = { remainingCount: getLocalFallbackQuota() };
  }
  data = normalizeQuota(data);
  updateRuntimeConfig(data);
  setCachedQuota(data.remainingCount);
  return data;
}

async function waitForQuotaIncrease(previousCount, expectedIncrease = 1, attempts = 8, delay = 750) {
  const baseline = Number(previousCount || 0);
  const target = baseline + Math.max(Number(expectedIncrease || 1), 1);
  for (let index = 0; index < attempts; index += 1) {
    const data = await fetchQuota();
    if (Number(data.remainingCount || 0) >= target) {
      return data;
    }
    if (index < attempts - 1) {
      await new Promise(resolve => setTimeout(resolve, delay));
    }
  }
  return null;
}

async function completeTest(payload) {
  let data;
  try {
    data = await authenticatedRequest('/api/mini/test/complete', {
      method: 'POST',
      data: payload
    });
  } catch (error) {
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    const remainingCount = getLocalFallbackQuota();
    if (remainingCount <= 0) {
      data = {
        allowed: false,
        remainingCount: 0,
        reason: 'NO_QUOTA'
      };
    } else {
      data = {
        allowed: true,
        testRecordId: `local-test-${Date.now()}`,
        remainingCount: Math.max(remainingCount - 1, 0)
      };
    }
  }
  data = normalizeQuota(data);
  if (data.remainingCount !== undefined) {
    setCachedQuota(data.remainingCount);
  }
  return data;
}

async function startShareReward(payload = {}) {
  try {
    const data = await authenticatedRequest('/api/mini/share/start', {
      method: 'POST',
      data: payload
    });
    updateRuntimeConfig(data);
    return data;
  } catch (error) {
    if (isLegacyShareStartMissing(error)) {
      return {
        legacyClaimMode: true,
        shareScene: payload.shareScene || 'chat',
        minClaimSeconds: getCachedRuntimeConfig().shareRewardMinSeconds || DEFAULT_RUNTIME_CONFIG.shareRewardMinSeconds
      };
    }
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    return {
      shareToken: `local-share-${Date.now()}`,
      shareScene: payload.shareScene || 'chat',
      minClaimSeconds: 3
    };
  }
}

async function claimShareReward(payload = {}) {
  let data;
  try {
    data = await authenticatedRequest('/api/mini/share/claim', {
      method: 'POST',
      data: payload
    });
  } catch (error) {
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    const remainingCount = getLocalFallbackQuota() + LOCAL_FREE_TEST_COUNT;
    data = {
      rewarded: true,
      rewardCount: LOCAL_FREE_TEST_COUNT,
      remainingCount
    };
  }
  normalizeQuota(data);
  updateRuntimeConfig(data);
  if (data.remainingCount !== undefined) {
    setCachedQuota(data.remainingCount);
  }
  return data;
}

async function createPayment() {
  const data = await authenticatedRequest('/api/mini/pay/create', {
    method: 'POST',
    data: { buyCount: 1 }
  });
  updateRuntimeConfig(data);
  const order = Object.assign({}, data.order || data);
  if (order && !order.outTradeNo && order.id) {
    order.outTradeNo = order.id;
  }
  if (data.payment || data.paymentParams) {
    order.payment = data.payment || data.paymentParams;
  }
  if (data.mock !== undefined) {
    order.mock = data.mock;
  }
  if (data.paymentMode === 'mock') {
    order.mock = true;
  }
  return order;
}

async function mockPaySuccess(outTradeNo) {
  const data = await authenticatedRequest('/api/mini/pay/mock-success', {
    method: 'POST',
    data: { outTradeNo, orderId: outTradeNo }
  });
  normalizeQuota(data);
  updateRuntimeConfig(data);
  if (data.remainingCount !== undefined) {
    setCachedQuota(data.remainingCount);
  }
  return data;
}

async function submitLeadForm(payload) {
  try {
    return await authenticatedRequest('/api/mini/forms', {
      method: 'POST',
      data: payload
    });
  } catch (error) {
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    return { id: `local-form-${Date.now()}`, saved: false };
  }
}

async function recordConsultClick(payload = {}) {
  const data = Object.assign({
    name: '',
    phone: '',
    wechatId: '',
    city: ''
  }, payload, {
    remark: payload.remark || `点击咨询入口：${payload.consultTitle || payload.consultType || '咨询合作'}`
  });
  try {
    return await authenticatedRequest('/api/mini/forms', {
      method: 'POST',
      data
    });
  } catch (error) {
    if (!shouldUseLocalFallback(error)) {
      throw error;
    }
    return { id: `local-consult-${Date.now()}`, saved: false, data };
  }
}

export {
  getApiBaseUrl,
  setApiBaseUrl,
  getToken,
  getCachedQuota,
  setCachedQuota,
  getCachedRuntimeConfig,
  getOfferSummary,
  getPaymentMismatchMessage,
  ensureLogin,
  fetchQuota,
  waitForQuotaIncrease,
  completeTest,
  startShareReward,
  claimShareReward,
  createPayment,
  mockPaySuccess,
  submitLeadForm,
  recordConsultClick
};
