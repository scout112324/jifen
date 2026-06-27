export const CUSTOMER_SERVICE_URL = 'https://work.weixin.qq.com/kfid/kfc6854e04c2f3c8f32';

// 企业微信客服必须配置 corpId 才能稳定直跳。拿到企业微信后台的企业 ID 后填这里。
export const CUSTOMER_SERVICE_CORP_ID = '';

export function canOpenWorkWechatCustomerService() {
  return Boolean(CUSTOMER_SERVICE_CORP_ID);
}

export function openWorkWechatCustomerService(options = {}) {
  // #ifdef MP-WEIXIN
  const opener = typeof wx !== 'undefined' && wx.openCustomerServiceChat
    ? wx.openCustomerServiceChat
    : null;

  if (opener && CUSTOMER_SERVICE_CORP_ID) {
    opener({
      corpId: CUSTOMER_SERVICE_CORP_ID,
      extInfo: {
        url: CUSTOMER_SERVICE_URL
      },
      success: options.success,
      fail: options.fail
    });
    return true;
  }
  // #endif

  if (options.fail) {
    options.fail({ errMsg: 'corpId is empty or customer service api unavailable' });
  }
  return false;
}
