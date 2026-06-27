<template>
  <view class="guide-home-page">
    <view class="app-nav">
      <view class="back-btn" @click="handleBack"></view>
      <view class="nav-copy">
        <view class="nav-title">绿牌指引</view>
      </view>
    </view>

    <view class="page-shell">
      <view class="hero-card">
        <view class="hero-label">上海新能源牌照</view>
        <view class="hero-title">7 题看清能不能办</view>
        <view class="hero-actions">
          <view class="hero-btn primary" @click="startGuide">开始答题</view>
          <view class="hero-btn plain" @click="showSources = true">政策来源</view>
        </view>
      </view>
    </view>

    <view class="modal-layer" v-if="showSources">
      <view class="modal-card">
        <view class="modal-title">政策来源与说明</view>
        <view class="modal-text">结果仅供参考，正式办理以主管部门审核为准。</view>
        <view class="source-item" v-for="(item, idx) in sources" :key="idx">{{ idx + 1 }}. {{ item }}</view>
        <view class="modal-actions single">
          <view class="modal-btn primary" @click="showSources = false">我知道了</view>
        </view>
      </view>
    </view>

    <view class="modal-layer" v-if="showQuotaModal">
      <view class="modal-card">
        <view class="modal-title">当前可测试次数为 0</view>
        <view class="modal-text">{{ offerSummary.quotaModalText }}</view>
        <view class="modal-actions multi">
          <button class="modal-btn primary native-share" open-type="share" @click="prepareShareReward('chat')">{{ offerSummary.shareButtonText }}</button>
          <view class="modal-btn pay" @click="buyThreeTests">{{ paying ? '处理中' : offerSummary.payButtonText }}</view>
          <view class="modal-btn plain" @click="showQuotaModal = false">暂不继续</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import {
  GREEN_GUIDE_SOURCES
} from '@/common/greenPlateGuide.js';
import {
  createPayment,
  fetchQuota,
  getCachedQuota,
  getOfferSummary,
  getPaymentMismatchMessage,
  mockPaySuccess,
  waitForQuotaIncrease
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
      sources: GREEN_GUIDE_SOURCES,
      showSources: false,
      showQuotaModal: false,
      remainingCount: getCachedQuota(),
      offerSummary: getOfferSummary(),
      paying: false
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
    handleBack() {
      uni.navigateBack({
        fail: () => {
          uni.redirectTo({ url: '/pages/home/index' });
        }
      });
    },
    async startGuide() {
      try {
        const quota = await fetchQuota();
        if (Number(quota.remainingCount || 0) <= 0) {
          this.showQuotaModal = true;
          return;
        }
      } catch (error) {
        uni.showToast({
          title: error.message || '次数服务暂不可用',
          icon: 'none'
        });
        return;
      }

      const url = '/pages/greenGuide/quiz';
      uni.navigateTo({
        url,
        fail: () => {
          uni.redirectTo({ url });
        }
      });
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
        uni.showToast({
          title: error.message || '支付未完成',
          icon: 'none'
        });
      } finally {
        this.paying = false;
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
.guide-home-page {
  min-height: 100vh;
  padding-bottom: 54rpx;
  background: #f6f4ef;
  color: #11110f;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
}

.nav-title,
.hero-title,
.modal-title {
  font-family: "Source Han Serif SC", "Noto Serif CJK SC", "Noto Serif SC", "思源宋体", "Songti SC", "STSong", serif;
}

.app-nav {
  padding: calc(var(--status-bar-height) + 18rpx) 32rpx 18rpx;
  background: rgba(246, 244, 239, 0.94);
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.back-btn {
  width: 56rpx;
  height: 56rpx;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  flex-shrink: 0;
}

.back-btn::before {
  content: "";
  width: 18rpx;
  height: 18rpx;
  border-left: 5rpx solid #11110f;
  border-bottom: 5rpx solid #11110f;
  border-radius: 2rpx;
  transform: rotate(45deg);
}

.nav-copy {
  flex: 1;
  min-width: 0;
}

.nav-title {
  font-size: 34rpx;
  line-height: 42rpx;
  font-weight: 700;
  color: #11110f;
}

.page-shell {
  padding: 16rpx 32rpx 48rpx;
}

.hero-card {
  padding: 36rpx 34rpx 34rpx;
  border-radius: 38rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  box-shadow: 0 24rpx 64rpx rgba(28, 25, 20, 0.045);
  box-sizing: border-box;
}

.hero-label {
  display: inline-flex;
  align-items: center;
  height: 42rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  background: #f2f0ea;
  color: #6f6961;
  font-size: 22rpx;
  font-weight: 600;
}

.hero-title {
  margin-top: 28rpx;
  font-size: 56rpx;
  line-height: 70rpx;
  font-weight: 500;
  color: #11110f;
  letter-spacing: 0;
}

.plate-illustration {
  position: relative;
  height: 390rpx;
  margin-top: 26rpx;
  border-radius: 34rpx;
  border: 1rpx solid #e7e1d8;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
  overflow: hidden;
}

.plate-illustration::before,
.plate-illustration::after {
  content: "";
  position: absolute;
  border-radius: 50%;
  border: 2rpx solid rgba(17, 17, 15, 0.1);
}

.plate-illustration::before {
  width: 238rpx;
  height: 238rpx;
  left: -86rpx;
  top: 34rpx;
}

.plate-illustration::after {
  width: 286rpx;
  height: 286rpx;
  right: -108rpx;
  bottom: -108rpx;
}

.car-window {
  position: absolute;
  left: 212rpx;
  top: 100rpx;
  width: 144rpx;
  height: 76rpx;
  border: 5rpx solid #11110f;
  border-bottom: none;
  border-radius: 62rpx 54rpx 10rpx 10rpx;
  background: #fffefa;
  box-sizing: border-box;
  transform: rotate(-2deg);
  z-index: 2;
}

.car-window::before,
.car-window::after {
  content: "";
  position: absolute;
  top: 26rpx;
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #101010;
}

.car-window::before {
  left: 40rpx;
}

.car-window::after {
  right: 40rpx;
}

.car-body {
  position: absolute;
  left: 106rpx;
  top: 164rpx;
  width: 382rpx;
  height: 118rpx;
  border: 5rpx solid #11110f;
  border-radius: 82rpx 96rpx 48rpx 42rpx;
  background: #101010;
  box-sizing: border-box;
  z-index: 2;
  box-shadow: 10rpx 12rpx 0 rgba(17, 17, 15, 0.12);
}

.car-body::before {
  content: "";
  position: absolute;
  left: 74rpx;
  top: -18rpx;
  width: 74rpx;
  height: 20rpx;
  border-radius: 999rpx;
  background: #fffefa;
  transform: rotate(-4deg);
}

.wheel {
  position: absolute;
  top: 254rpx;
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  border: 12rpx solid #11110f;
  background: #fffefa;
  box-sizing: border-box;
  z-index: 4;
}

.wheel.left {
  left: 168rpx;
}

.wheel.right {
  right: 136rpx;
}

.plate-card {
  position: absolute;
  left: 218rpx;
  top: 204rpx;
  width: 152rpx;
  height: 58rpx;
  border: 4rpx solid #11110f;
  border-radius: 18rpx 14rpx 20rpx 16rpx;
  background: #0167FF;
  transform: rotate(-2deg);
  z-index: 5;
  box-shadow: 6rpx 7rpx 0 rgba(17, 17, 15, 0.14);
}

.plate-dot {
  position: absolute;
  left: 18rpx;
  top: 20rpx;
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #fffefa;
}

.plate-line {
  position: absolute;
  right: 18rpx;
  top: 23rpx;
  width: 76rpx;
  height: 8rpx;
  border-radius: 999rpx;
  background: rgba(255, 254, 250, 0.76);
}

.road {
  position: absolute;
  left: 70rpx;
  right: 70rpx;
  bottom: 52rpx;
  height: 14rpx;
  border-radius: 999rpx;
  background: rgba(17, 17, 15, 0.1);
}

.hero-actions {
  margin-top: 30rpx;
  display: flex;
  gap: 14rpx;
}

.hero-btn {
  flex: 1;
  height: 90rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 700;
  box-sizing: border-box;
}

.primary {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
  color: #fffefa;
}

.plain {
  border: 1rpx solid #11110f;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
  color: #fffefa;
}

.modal-layer {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  z-index: 99;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx 34rpx;
  box-sizing: border-box;
  background: rgba(17, 17, 15, 0.32);
}

.modal-card {
  width: 100%;
  max-height: 84vh;
  padding: 38rpx 34rpx 34rpx;
  border-radius: 38rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  box-sizing: border-box;
}

.modal-title {
  font-size: 36rpx;
  line-height: 46rpx;
  font-weight: 700;
}

.modal-text,
.source-item {
  margin-top: 16rpx;
  font-size: 24rpx;
  line-height: 38rpx;
  color: #746e66;
}

.modal-actions {
  margin-top: 30rpx;
  display: flex;
  gap: 14rpx;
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

.modal-btn.primary {
  color: #fffefa;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
}

.modal-btn.pay {
  color: #fffefa;
  background: #11110f;
}

.modal-btn.plain {
  border: 1rpx solid #d9d2c8;
  color: #11110f;
  background: #fffefa;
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
  .guide-home-page {
    padding-bottom: 28rpx;
  }

  .app-nav {
    padding-bottom: 12rpx;
  }

  .page-shell {
    padding: 0 28rpx 28rpx;
  }

  .hero-card {
    padding: 28rpx 28rpx 30rpx;
    border-radius: 30rpx;
  }

  .hero-title {
    margin-top: 18rpx;
    font-size: 48rpx;
    line-height: 58rpx;
  }

  .hero-actions {
    margin-top: 22rpx;
  }

  .hero-btn {
    height: 78rpx;
    font-size: 26rpx;
  }
}
</style>
