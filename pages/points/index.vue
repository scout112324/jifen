<template>
  <view class="points-page">
    <view class="app-nav">
      <view class="back-btn" @click="handleBack"></view>
      <view class="nav-copy">
        <view class="nav-title">积分自测</view>
      </view>
    </view>

    <view class="page-shell">
      <view class="hero-card">
        <view class="hero-copy">
          <view class="hero-label">快速自测</view>
          <view class="hero-title">选一个方向，马上开始</view>
        </view>
      </view>

      <view class="type-list">
        <view
          class="type-card"
          v-for="(item, index) in assessmentTypes"
          :key="item.key"
          :class="{ featured: index === 0, dark: index === assessmentTypes.length - 1 }"
          @click="startAssessment(item)"
        >
          <view>
            <view class="card-tag">{{ getCardTag(index) }}</view>
            <view class="card-title">{{ item.title }}</view>
          </view>
          <view class="start-pill">开始</view>
        </view>
      </view>
    </view>

    <view class="modal-layer" v-if="showDisclaimer">
      <view class="modal-card">
        <view class="modal-title">开始前确认</view>
        <view class="modal-text">自测结果仅供规划参考，不代表官方审核结论。</view>
        <view class="source-line">来源：上海公开政策、一网通办、随申办及主管部门公开说明。</view>
        <view class="modal-actions">
          <view class="modal-btn plain" @click="showDisclaimer = false">取消</view>
          <view class="modal-btn primary" @click="confirmDisclaimer">同意并开始</view>
        </view>
      </view>
    </view>

    <view class="modal-layer" v-if="showQuotaModal">
      <view class="modal-card">
        <view class="modal-title">当前可测试次数为 0</view>
        <view class="modal-text">{{ offerSummary.quotaModalText }}</view>
        <view class="modal-actions">
          <button class="modal-btn primary native-share" open-type="share" @click="prepareShareReward('chat')">{{ offerSummary.shareButtonText }}</button>
          <view class="modal-btn pay" @click="buyOneTest">{{ paying ? '处理中' : offerSummary.payButtonText }}</view>
          <view class="modal-btn plain" @click="showQuotaModal = false">暂不继续</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import {
  ASSESSMENT_TYPES,
  DISCLAIMER_TEXT,
  POLICY_SOURCES
} from '@/common/settlementAssessment.js';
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
      assessmentTypes: ASSESSMENT_TYPES,
      disclaimerText: DISCLAIMER_TEXT,
      policySources: POLICY_SOURCES,
      showDisclaimer: false,
      showQuotaModal: false,
      selectedType: null,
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
    getCardTag(index) {
      const tags = ['居住证积分', '留学回国', '居转户', '人才引进'];
      return tags[index] || '自测';
    },
    async startAssessment(type) {
      this.selectedType = type;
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
      this.showDisclaimer = true;
    },
    confirmDisclaimer() {
      this.showDisclaimer = false;

      if (!this.selectedType) {
        return;
      }

      const url = `/pages/points/quiz?type=${this.selectedType.key}`;
      uni.navigateTo({
        url,
        fail: () => {
          uni.redirectTo({ url });
        }
      });
    },
    async buyOneTest() {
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
.points-page {
  min-height: 100vh;
  padding-bottom: 54rpx;
  background: #f6f4ef;
  color: #11110f;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
}

.nav-title,
.hero-title,
.card-title,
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
  padding: 8rpx 32rpx 48rpx;
}

.hero-card,
.type-card {
  box-sizing: border-box;
}

.hero-card {
  padding: 12rpx 6rpx 24rpx;
}

.hero-label {
  display: inline-flex;
  align-items: center;
  height: 38rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  background: rgba(1, 103, 255, 0.08);
  color: #0167ff;
  font-size: 22rpx;
  font-weight: 600;
}

.hero-title {
  margin-top: 18rpx;
  font-size: 46rpx;
  line-height: 58rpx;
  font-weight: 500;
  letter-spacing: 0;
}

.hero-illustration {
  position: relative;
  height: 310rpx;
  margin-top: 26rpx;
  border-radius: 32rpx;
  border: 1rpx solid #e7e1d8;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
  overflow: hidden;
}

.hero-illustration::before,
.hero-illustration::after {
  content: "";
  position: absolute;
  border-radius: 50%;
  border: 2rpx solid rgba(17, 17, 15, 0.1);
}

.hero-illustration::before {
  width: 190rpx;
  height: 190rpx;
  left: -68rpx;
  top: 28rpx;
}

.hero-illustration::after {
  width: 230rpx;
  height: 230rpx;
  right: -88rpx;
  bottom: -96rpx;
}

.desk-line {
  position: absolute;
  left: 94rpx;
  right: 94rpx;
  bottom: 38rpx;
  height: 14rpx;
  border-radius: 999rpx;
  background: rgba(17, 17, 15, 0.1);
}

.person-head {
  position: absolute;
  left: 50%;
  top: 40rpx;
  width: 136rpx;
  height: 118rpx;
  margin-left: -68rpx;
  border: 5rpx solid #11110f;
  border-radius: 54% 46% 52% 44%;
  background: #fffefa;
  box-sizing: border-box;
  z-index: 3;
  transform: rotate(3deg);
  box-shadow: 8rpx 9rpx 0 rgba(17, 17, 15, 0.08);
}

.person-head::before,
.person-head::after {
  content: "";
  position: absolute;
  top: -22rpx;
  width: 28rpx;
  height: 34rpx;
  border-top: 5rpx solid #11110f;
  border-left: 5rpx solid #11110f;
  border-radius: 24rpx 0 0 0;
}

.person-head::before {
  left: 26rpx;
  transform: rotate(-18deg);
}

.person-head::after {
  right: 26rpx;
  transform: scaleX(-1) rotate(-18deg);
}

.eye {
  position: absolute;
  top: 42rpx;
  width: 11rpx;
  height: 11rpx;
  border-radius: 50%;
  background: #101010;
}

.eye.left {
  left: 36rpx;
}

.eye.right {
  right: 36rpx;
}

.smile {
  position: absolute;
  left: 50rpx;
  top: 70rpx;
  width: 30rpx;
  height: 14rpx;
  border-bottom: 5rpx solid #11110f;
  border-radius: 0 0 999rpx 999rpx;
}

.person-body {
  position: absolute;
  left: 50%;
  top: 144rpx;
  width: 188rpx;
  height: 110rpx;
  margin-left: -94rpx;
  border-radius: 56rpx 50rpx 34rpx 42rpx;
  background: #101010;
  z-index: 2;
  box-shadow: 9rpx 10rpx 0 rgba(17, 17, 15, 0.12);
}

.paper-card {
  position: absolute;
  top: 160rpx;
  width: 140rpx;
  height: 90rpx;
  border: 4rpx solid #11110f;
  border-radius: 26rpx 20rpx 28rpx 22rpx;
  background: #fffefa;
  z-index: 4;
  box-shadow: 7rpx 9rpx 0 rgba(17, 17, 15, 0.12);
}

.left-card {
  left: 46rpx;
  transform: rotate(-8deg);
}

.right-card {
  right: 46rpx;
  top: 146rpx;
  transform: rotate(7deg);
}

.paper-line {
  width: 72rpx;
  height: 8rpx;
  margin: 14rpx 0 0 24rpx;
  border-radius: 999rpx;
  background: #101010;
}

.paper-line.short {
  width: 48rpx;
  margin-top: 24rpx;
}

.paper-check {
  font-size: 52rpx;
  line-height: 90rpx;
  font-weight: 800;
  text-align: center;
  color: #11110f;
}

.type-list {
  margin-top: 14rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.type-card {
  min-height: 136rpx;
  padding: 26rpx 28rpx;
  border-radius: 32rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  box-shadow: 0 16rpx 44rpx rgba(28, 25, 20, 0.035);
}

.type-card.featured {
  border-color: rgba(1, 103, 255, 0.38);
  background: linear-gradient(180deg, rgba(147, 194, 253, 0.14) 0%, #fffefa 72%);

  .card-tag {
    color: #0167ff;
  }

  .card-title {
    color: #11110f;
  }

  .start-pill {
    background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
    color: #fffefa;
  }
}

.type-card.dark {
  background: #fffefa;
  border-color: #e4dfd6;

  .card-tag {
    color: #918b84;
  }

  .card-title {
    color: #11110f;
  }

  .start-pill {
    background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
    color: #fffefa;
  }
}

.card-tag {
  font-size: 22rpx;
  line-height: 30rpx;
  color: #918b84;
  font-weight: 600;
}

.card-title {
  margin-top: 8rpx;
  font-size: 36rpx;
  line-height: 46rpx;
  font-weight: 700;
  color: #11110f;
}

.start-pill {
  min-width: 104rpx;
  height: 64rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
  color: #fffefa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 25rpx;
  font-weight: 700;
  flex-shrink: 0;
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
  padding: 38rpx 34rpx 34rpx;
  border-radius: 38rpx;
  border: 1rpx solid #e4dfd6;
  background: #f9f7f2;
  box-shadow: 0 30rpx 90rpx rgba(17, 17, 15, 0.18);
  box-sizing: border-box;
}

.modal-title {
  font-size: 36rpx;
  line-height: 46rpx;
  font-weight: 700;
  color: #11110f;
}

.modal-text,
.source-line {
  margin-top: 18rpx;
  font-size: 25rpx;
  line-height: 40rpx;
  color: #746e66;
}

.source-line {
  color: #918b84;
}

.modal-actions {
  margin-top: 30rpx;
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
  border: 1rpx solid rgba(1, 103, 255, 0.42);
  color: #0167FF;
  background: rgba(1, 103, 255, 0.07);
}

.modal-btn.primary {
  color: #fffefa;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
}

.modal-btn.pay {
  color: #fffefa;
  background: #11110f;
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
  .points-page {
    padding-bottom: 28rpx;
  }

  .app-nav {
    padding-bottom: 12rpx;
  }

  .page-shell {
    padding: 0 28rpx 28rpx;
  }

  .hero-card {
    padding-bottom: 18rpx;
  }

  .hero-title {
    margin-top: 12rpx;
    font-size: 40rpx;
    line-height: 50rpx;
  }

  .type-list {
    margin-top: 8rpx;
    gap: 12rpx;
  }

  .type-card {
    min-height: 112rpx;
    padding: 20rpx 24rpx;
    border-radius: 26rpx;
  }

  .card-title {
    font-size: 32rpx;
    line-height: 40rpx;
  }

  .start-pill {
    height: 56rpx;
    min-width: 92rpx;
  }
}
</style>
