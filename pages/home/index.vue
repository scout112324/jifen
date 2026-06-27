<template>
  <view class="home-page">
    <view class="hero-gradient">
      <view class="app-nav">
        <view class="brand-mark">沪</view>
        <view class="nav-title">随申测积分</view>
      </view>

      <view class="city-illustration" aria-hidden="true">
        <image class="city-image" src="/static/home-shanghai-skyline.jpg" mode="scaleToFill"></image>
      </view>
    </view>

    <view class="action-panel">
      <view class="hero-label">上海政策自测</view>
      <view class="hero-title">先选你要办的事</view>
      <view class="hero-subtitle">快速进入绿牌指引或积分自测，答完即可查看参考结果。</view>
      <view class="quota-pill" hover-class="quota-pill-active" @click="handleQuotaClick">
        剩余测试次数 {{ remainingCount }} 次
      </view>

      <view class="entry-list">
        <view class="entry-button secondary" @click="goGreenGuide">
          <view>
            <view class="entry-kicker">新能源牌照</view>
            <view class="entry-title">我需要绿牌</view>
          </view>
          <view class="entry-arrow">进入</view>
        </view>

        <view class="entry-button primary" @click="goPoints">
          <view>
            <view class="entry-kicker">积分与落户</view>
            <view class="entry-title">我需要测积分</view>
          </view>
          <view class="entry-arrow">进入</view>
        </view>
      </view>

      <view class="feedback-entry" @click="showFeedbackForm = true">
        <view>
          <view class="feedback-title">建议反馈</view>
          <view class="feedback-desc">发现题目、分值或提示不对，告诉我们</view>
        </view>
        <view class="feedback-arrow">反馈</view>
      </view>
    </view>

    <view class="modal-layer" v-if="showQuotaModal">
      <view class="modal-card quota-modal-card">
        <view class="modal-title">当前可测试次数为 0</view>
        <view class="modal-text">{{ offerSummary.quotaModalText }}</view>
        <view class="modal-actions multi">
          <button class="modal-btn primary native-share" open-type="share" @click="prepareShareReward('chat')">{{ offerSummary.shareButtonText }}</button>
          <view class="modal-btn pay" @click="buyThreeTests">{{ paying ? '处理中' : offerSummary.payButtonText }}</view>
          <view class="modal-btn plain" @click="showQuotaModal = false">暂不继续</view>
        </view>
      </view>
    </view>

    <view class="modal-layer" v-if="showFeedbackForm">
      <view class="modal-card feedback-card">
        <view class="modal-title">建议反馈</view>
        <view class="modal-text">如果你发现题目、分值、结果提示或页面体验有问题，可以直接反馈给我们。</view>
        <input
          class="feedback-input"
          v-model="feedbackForm.contact"
          placeholder="联系方式（手机号或微信号）"
        />
        <textarea
          class="feedback-textarea"
          v-model="feedbackForm.remark"
          placeholder="请描述你发现的问题或建议"
        ></textarea>
        <view class="modal-actions">
          <view class="modal-btn plain" @click="closeFeedbackForm">取消</view>
          <view class="modal-btn primary" @click="submitFeedback">发送反馈</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import {
  createPayment,
  fetchQuota,
  getCachedQuota,
  getOfferSummary,
  getPaymentMismatchMessage,
  mockPaySuccess,
  waitForQuotaIncrease,
  submitLeadForm
} from '@/common/miniApi.js';
import {
  getShareAppMessage,
  getShareTimelineMessage
} from '@/common/shareContent.js';
import shareRewardMixin from '@/common/shareReward.js';

export default {
  mixins: [shareRewardMixin],
  data() {
    return {
      remainingCount: getCachedQuota(),
      offerSummary: getOfferSummary(),
      showQuotaModal: false,
      paying: false,
      showFeedbackForm: false,
      feedbackForm: {
        contact: '',
        remark: ''
      },
      submittingFeedback: false
    };
  },
  onShow() {
    uni.$on('quotaChanged', this.updateQuota);
    uni.$on('runtimeConfigChanged', this.handleRuntimeConfigChanged);
    this.refreshOfferSummary();
    fetchQuota().catch(() => {}).then(() => {
      this.refreshOfferSummary();
    });
    this.handleShareRewardReturn();
  },
  onHide() {
    this.markShareRewardHidden();
    uni.$off('quotaChanged', this.updateQuota);
    uni.$off('runtimeConfigChanged', this.handleRuntimeConfigChanged);
  },
  methods: {
    updateQuota(count) {
      this.remainingCount = Number(count || 0);
    },
    handleRuntimeConfigChanged(config) {
      this.offerSummary = getOfferSummary(config);
    },
    refreshOfferSummary() {
      this.offerSummary = getOfferSummary();
    },
    async handleQuotaClick() {
      let count = Number(this.remainingCount || 0);
      try {
        const quota = await fetchQuota();
        count = Number(quota.remainingCount || 0);
      } catch (error) {
        // 使用已缓存次数判断，避免网络波动时点击无响应。
      }
      if (count <= 0) {
        this.showQuotaModal = true;
      }
    },
    async buyThreeTests() {
      if (this.paying) {
        return;
      }
      this.paying = true;
      try {
        const beforeQuota = await fetchQuota();
        const beforeCount = Number(beforeQuota.remainingCount || 0);
        const order = await createPayment();
        this.refreshOfferSummary();
        const mismatchMessage = getPaymentMismatchMessage(order);
        if (mismatchMessage) {
          uni.showModal({
            title: '支付配置异常',
            content: mismatchMessage,
            showCancel: false,
            confirmText: '知道了'
          });
          return;
        }
        if (order.mock) {
          await mockPaySuccess(order.outTradeNo);
          uni.showToast({ title: `已增加 ${order.buyCount || 3} 次`, icon: 'none' });
          this.showQuotaModal = false;
          return;
        }
        await new Promise((resolve, reject) => {
          uni.requestPayment(Object.assign({}, order.payment, { success: resolve, fail: reject }));
        });
        const quota = await waitForQuotaIncrease(beforeCount, order.buyCount);
        uni.showToast({
          title: quota ? `已增加 ${order.buyCount || 3} 次` : '支付成功，次数到账稍有延迟',
          icon: 'none'
        });
        this.showQuotaModal = false;
      } catch (error) {
        if (this.isPaymentTemporarilyUnavailable(error)) {
          uni.showModal({
            title: '支付暂不可用',
            content: '当前商户收款功能受限，请先分享获取测试次数。',
            showCancel: false,
            confirmText: '知道了'
          });
          return;
        }
        uni.showToast({
          title: this.getPaymentErrorMessage(error),
          icon: 'none'
        });
      } finally {
        this.paying = false;
      }
    },
    getPaymentErrorMessage(error) {
      return String(
        (error && (error.message || error.msg || error.errMsg || error.error)) ||
        '支付未完成'
      ).slice(0, 26);
    },
    isPaymentTemporarilyUnavailable(error) {
      const text = [
        error && error.message,
        error && error.msg,
        error && error.errMsg,
        error && error.error,
        error && error.statusCode
      ].filter(Boolean).join(' ');

      return /收款功能已被限制|暂无法支付|商户.*限制|支付.*限制|500/.test(text);
    },
    goGreenGuide() {
      uni.navigateTo({
        url: '/pages/greenGuide/index'
      });
    },
    goPoints() {
      uni.navigateTo({
        url: '/pages/points/index'
      });
    },
    closeFeedbackForm() {
      this.showFeedbackForm = false;
      this.feedbackForm = {
        contact: '',
        remark: ''
      };
    },
    async submitFeedback() {
      const contact = String(this.feedbackForm.contact || '').trim();
      const remark = String(this.feedbackForm.remark || '').trim();

      if (!contact) {
        uni.showToast({
          title: '请填写联系方式',
          icon: 'none'
        });
        return;
      }

      if (!remark) {
        uni.showToast({
          title: '请填写反馈内容',
          icon: 'none'
        });
        return;
      }

      if (this.submittingFeedback) {
        return;
      }

      this.submittingFeedback = true;
      try {
        const isPhone = /^1\d{10}$/.test(contact);
        await submitLeadForm({
          testType: 'feedback',
          consultType: 'feedback',
          consultTitle: '首页建议反馈',
          sourcePage: 'home',
          resultStatus: '',
          phone: isPhone ? contact : '',
          wechatId: isPhone ? '' : contact,
          remark
        });
        uni.showToast({
          title: '已收到反馈',
          icon: 'success'
        });
        this.closeFeedbackForm();
      } catch (error) {
        uni.showToast({
          title: error.message || '提交失败',
          icon: 'none'
        });
      } finally {
        this.submittingFeedback = false;
      }
    }
  },
  onShareAppMessage() {
    if (this.showQuotaModal) {
      this.prepareShareReward('chat');
    }
    return getShareAppMessage();
  },
  onShareTimeline() {
    if (this.showQuotaModal) {
      this.prepareShareReward('timeline');
    }
    return getShareTimelineMessage();
  }
};
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  background: #fffefa;
  color: #11110f;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
  overflow-x: hidden;
}

.nav-title,
.hero-title,
.entry-title {
  font-family: "Source Han Serif SC", "Noto Serif CJK SC", "Noto Serif SC", "思源宋体", "Songti SC", "STSong", serif;
}

.app-nav {
  position: relative;
  z-index: 2;
  padding: calc(var(--status-bar-height) + 22rpx) 42rpx 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;

  .nav-title {
    font-size: 30rpx;
    line-height: 38rpx;
    font-weight: 700;
    color: #fffefa;
    letter-spacing: 0;
  }
}

.brand-mark {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 2rpx solid rgba(255, 254, 250, 0.82);
  color: #fffefa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 21rpx;
  font-weight: 800;
  box-sizing: border-box;
}

.hero-gradient {
  position: relative;
  height: 730rpx;
  background: linear-gradient(180deg, #0047b8 0%, #0167ff 48%, #83baff 75%, #fffefa 100%);
  overflow: hidden;
}

.city-illustration {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 560rpx;
  overflow: hidden;
}

.city-image {
  position: absolute;
  left: 0;
  bottom: 0;
  z-index: 2;
  width: 100%;
  height: 455rpx;
  display: block;
  opacity: 0.98;
}

.action-panel {
  position: relative;
  min-height: calc(100vh - 730rpx);
  margin-top: 0;
  padding: 28rpx 40rpx calc(28rpx + env(safe-area-inset-bottom));
  border-radius: 44rpx 44rpx 0 0;
  background: #fffefa;
  box-shadow: 0 -26rpx 70rpx rgba(0, 45, 120, 0.08);
  z-index: 2;
  box-sizing: border-box;
}

.hero-label {
  display: inline-flex;
  align-items: center;
  height: 42rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  border: 1rpx solid #e4dfd6;
  background: #f2f0ea;
  color: #6f6961;
  font-size: 22rpx;
  line-height: 30rpx;
  font-weight: 600;
}

.hero-title {
  margin-top: 18rpx;
  font-size: 58rpx;
  line-height: 68rpx;
  font-weight: 500;
  color: #11110f;
  letter-spacing: 0;
}

.hero-subtitle {
  margin-top: 12rpx;
  font-size: 26rpx;
  line-height: 38rpx;
  color: #746e66;
}

.quota-pill {
  display: inline-flex;
  align-items: center;
  height: 48rpx;
  margin-top: 16rpx;
  padding: 0 20rpx;
  border-radius: 999rpx;
  background: #11110f;
  color: #fffefa;
  font-size: 23rpx;
  font-weight: 700;
}

.quota-pill-active {
  opacity: 0.78;
}

.entry-list {
  margin-top: 22rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.entry-button {
  min-height: 92rpx;
  padding: 20rpx 22rpx 20rpx 28rpx;
  border-radius: 28rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  box-sizing: border-box;
}

.entry-button.primary {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
  color: #fffefa;

  .entry-kicker {
    color: rgba(255, 254, 250, 0.58);
  }

  .entry-title {
    color: #fffefa;
  }

  .entry-arrow {
    background: #fffefa;
    color: #11110f;
  }
}

.entry-button.secondary {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
  color: #fffefa;
  border: none;

  .entry-kicker {
    color: rgba(255, 254, 250, 0.58);
  }

  .entry-title {
    color: #fffefa;
  }

  .entry-arrow {
    background: #fffefa;
    color: #11110f;
  }
}

.entry-kicker {
  font-size: 23rpx;
  line-height: 30rpx;
  color: #918b84;
  font-weight: 600;
}

.entry-title {
  margin-top: 4rpx;
  font-size: 32rpx;
  line-height: 42rpx;
  font-weight: 700;
  color: #11110f;
  letter-spacing: 0;
}

.entry-arrow {
  min-width: 92rpx;
  height: 52rpx;
  padding: 0 20rpx;
  border-radius: 999rpx;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
  color: #fffefa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 23rpx;
  font-weight: 700;
  flex-shrink: 0;
}

.feedback-entry {
  margin-top: 18rpx;
  padding: 22rpx 24rpx;
  border-radius: 26rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  box-sizing: border-box;
}

.feedback-title {
  font-size: 27rpx;
  line-height: 36rpx;
  font-weight: 700;
  color: #11110f;
}

.feedback-desc {
  margin-top: 4rpx;
  font-size: 23rpx;
  line-height: 32rpx;
  color: #817b73;
}

.feedback-arrow {
  min-width: 80rpx;
  height: 46rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  background: #f2f0ea;
  color: #403c37;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 700;
  flex-shrink: 0;
}

.modal-layer {
  position: fixed;
  inset: 0;
  z-index: 99;
  padding: 40rpx;
  background: rgba(17, 17, 15, 0.42);
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}

.modal-card {
  width: 100%;
  max-height: 82vh;
  padding: 42rpx 34rpx 34rpx;
  border-radius: 38rpx;
  background: #fffefa;
  box-sizing: border-box;
  box-shadow: 0 30rpx 90rpx rgba(17, 17, 15, 0.2);
}

.modal-title {
  font-family: "Source Han Serif SC", "Noto Serif CJK SC", "Noto Serif SC", "思源宋体", "Songti SC", "STSong", serif;
  font-size: 42rpx;
  line-height: 54rpx;
  font-weight: 700;
  color: #11110f;
}

.modal-text {
  margin-top: 14rpx;
  font-size: 25rpx;
  line-height: 40rpx;
  color: #746e66;
}

.feedback-input,
.feedback-textarea {
  width: 100%;
  margin-top: 22rpx;
  padding: 0 24rpx;
  border-radius: 24rpx;
  border: 1rpx solid #e4dfd6;
  background: #f7f5f0;
  color: #11110f;
  font-size: 27rpx;
  box-sizing: border-box;
}

.feedback-input {
  height: 88rpx;
}

.feedback-textarea {
  height: 190rpx;
  padding-top: 22rpx;
  line-height: 40rpx;
}

.modal-actions {
  margin-top: 28rpx;
  display: flex;
  gap: 16rpx;
}

.modal-btn {
  flex: 1;
  height: 86rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 27rpx;
  font-weight: 700;
  box-sizing: border-box;
}

.modal-btn.plain {
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  color: #746e66;
}

.modal-btn.primary {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
  color: #fffefa;
}

.modal-btn.pay {
  background: #11110f;
  color: #fffefa;
}

.native-share {
  width: 100%;
  flex: 1 1 0;
  padding: 0;
  border: none;
  line-height: 86rpx;
}

.native-share::after {
  border: none;
}

@media screen and (max-height: 700px) {
  .hero-gradient {
    height: 660rpx;
  }

  .city-illustration {
    height: 510rpx;
  }

  .action-panel {
    min-height: calc(100vh - 660rpx);
    padding-top: 22rpx;
  }

  .hero-label {
    height: 38rpx;
    font-size: 21rpx;
  }

  .hero-title {
    margin-top: 14rpx;
    font-size: 50rpx;
    line-height: 60rpx;
  }

  .hero-subtitle {
    margin-top: 8rpx;
    font-size: 24rpx;
    line-height: 34rpx;
  }

  .quota-pill {
    height: 44rpx;
    margin-top: 12rpx;
  }

  .entry-list {
    margin-top: 16rpx;
    gap: 12rpx;
  }

  .entry-button {
    min-height: 82rpx;
    padding: 16rpx 20rpx 16rpx 24rpx;
    border-radius: 24rpx;
  }

  .entry-title {
    font-size: 30rpx;
    line-height: 38rpx;
  }

  .entry-arrow {
    height: 48rpx;
    min-width: 84rpx;
  }

  .feedback-entry {
    margin-top: 14rpx;
    padding: 18rpx 22rpx;
  }
}

@media screen and (min-height: 850px) {
  .hero-gradient {
    height: 730rpx;
  }

  .city-illustration {
    height: 560rpx;
  }

  .action-panel {
    padding-top: 30rpx;
  }
}
</style>
