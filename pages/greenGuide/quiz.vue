<template>
  <view class="guide-page">
    <view class="app-nav">
      <view class="back-btn" @click="handleBack"></view>
      <view class="nav-copy">
        <view class="nav-title">绿牌答题</view>
        <view class="nav-subtitle">上海新能源牌照路径规划</view>
      </view>
    </view>

    <view class="page-shell">
      <view class="question-wrap" v-if="!result">
        <view class="progress-card">
          <view class="progress-top">
            <view>
              <view class="progress-label">当前进度</view>
              <view class="progress-title">第 {{ currentIndex + 1 }} 题</view>
            </view>
            <view class="progress-badge">
              <view class="progress-count">{{ currentIndex + 1 }}/{{ questions.length }}</view>
            </view>
          </view>
          <view class="progress-track">
            <view class="progress-inner" :style="{ width: `${progress}%` }"></view>
          </view>
        </view>

        <view class="question-card">
          <view class="question-kicker">单选题</view>
          <view class="question-title">{{ currentQuestion.title }}</view>
          <view class="question-tips" v-if="currentQuestion.tips">{{ currentQuestion.tips }}</view>

          <view class="option-list">
            <view
              class="option-item"
              v-for="(option, idx) in currentQuestion.options"
              :key="idx"
              :class="{ active: answers[currentIndex] === idx }"
              @click="selectOption(idx)"
            >
              <view class="option-marker">{{ idx + 1 }}</view>
              <view class="option-text">{{ option.label }}</view>
            </view>
          </view>
        </view>

        <view class="bottom-actions fixed-actions">
          <view class="btn plain" @click="prevQuestion" v-if="currentIndex > 0">上一题</view>
          <view class="btn primary" @click="nextOrSubmit">{{ isLast ? '生成指引' : '下一题' }}</view>
        </view>
      </view>

      <view class="result-wrap" v-else>
        <view class="result-hero">
          <view class="result-kicker">指引结果</view>
          <view class="result-title">{{ resultMood.title }}</view>
          <view class="status-pill" :class="result.statusTag">{{ result.status }}</view>
          <view class="scope-row" v-if="result.policyScope && result.policyScope.length">
            <view class="scope-chip" v-for="(item, idx) in result.policyScope" :key="idx">{{ item }}</view>
          </view>
          <view class="path-title">推荐路径</view>
          <view class="path-text">{{ result.recommendedPath }}</view>
          <view class="result-quota">剩余测试次数 {{ remainingCount }} 次</view>
        </view>

        <view
          v-if="canUseWorkWechatCustomerService"
          class="consult-button"
          @click="openCustomerService()"
        >咨询合作</view>
        <button
          v-else
          class="consult-button native-contact"
          open-type="contact"
          @click="recordConsult()"
        >咨询合作</button>
        <view class="lead-button" @click="showLeadForm = true">留下联系方式，获取人工建议</view>

        <view class="section-card">
          <view class="section-title">你的情况</view>
          <view class="line-item" v-for="(item, idx) in result.scenario" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>

        <view class="section-card" v-if="result.blockers.length">
          <view class="section-title danger-text">暂不能直接办理的原因</view>
          <view class="line-item" v-for="(item, idx) in result.blockers" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>

        <view class="section-card" v-if="result.warnings.length">
          <view class="section-title warn-text">需要重点核验</view>
          <view class="line-item" v-for="(item, idx) in result.warnings" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>

        <view class="section-card">
          <view class="section-title">下一步</view>
          <view class="line-item" v-for="(item, idx) in result.nextSteps" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>

        <view class="section-card">
          <view class="section-title">提醒</view>
          <view class="line-item" v-for="(item, idx) in result.sourceTips" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>

        <view class="bottom-actions">
          <view class="btn plain" @click="restart">重新指引</view>
          <view class="btn primary" @click="showSources = true">查看依据</view>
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

    <view class="modal-layer" v-if="showLeadForm">
      <view class="modal-card lead-card">
        <view class="modal-title">留下联系方式</view>
        <view class="modal-text">用于人工联系你核对绿牌路径，不会公开展示。</view>
        <input class="lead-input" v-model="leadForm.name" placeholder="姓名" />
        <input class="lead-input" v-model="leadForm.phone" placeholder="手机号" type="number" />
        <input class="lead-input" v-model="leadForm.wechatId" placeholder="微信号" />
        <input class="lead-input" v-model="leadForm.city" placeholder="所在城市/区域" />
        <textarea class="lead-textarea" v-model="leadForm.remark" placeholder="想咨询的问题"></textarea>
        <view class="modal-actions">
          <view class="modal-btn plain" @click="showLeadForm = false">取消</view>
          <view class="modal-btn primary" @click="submitLead">提交</view>
        </view>
      </view>
    </view>

    <view class="modal-layer" v-if="showSources">
      <view class="modal-card">
        <view class="modal-title">政策来源与说明</view>
        <scroll-view scroll-y class="modal-scroll">
          <view class="modal-text">本功能仅用于上海新能源专用牌照路径初步指引，不构成行政承诺、法律意见或最终审批结论。正式办理前，请以一网通办、随申办、上海市经济信息化委、上海市交通委、上海公安交警车辆管理部门的最新审核为准。</view>
          <view class="modal-heading">适用范围</view>
          <view class="source-item" v-for="(item, idx) in result.policyScope" :key="`scope-${idx}`">{{ idx + 1 }}. {{ item }}</view>
          <view class="modal-heading">主要来源</view>
          <view class="source-item" v-for="(item, idx) in sources" :key="idx">{{ idx + 1 }}. {{ item }}</view>
        </scroll-view>
        <view class="modal-actions single">
          <view class="modal-btn primary" @click="showSources = false">我知道了</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import {
  GREEN_GUIDE_QUESTIONS,
  GREEN_GUIDE_SOURCES,
  evaluateGreenPlateGuide
} from '@/common/greenPlateGuide.js';
import {
  completeTest,
  createPayment,
  fetchQuota,
  getCachedQuota,
  getOfferSummary,
  getPaymentMismatchMessage,
  mockPaySuccess,
  recordConsultClick,
  submitLeadForm,
  waitForQuotaIncrease
} from '@/common/miniApi.js';
import {
  getShareAppMessage,
  getShareTimelineMessage
} from '@/common/shareContent.js';
import shareRewardMixin from '@/common/shareReward.js';
import {
  canOpenWorkWechatCustomerService,
  openWorkWechatCustomerService
} from '@/common/customerService.js';

export default {
  mixins: [shareRewardMixin],
  data() {
    return {
      questions: GREEN_GUIDE_QUESTIONS,
      sources: GREEN_GUIDE_SOURCES,
      currentIndex: 0,
      answers: {},
      result: null,
      remainingCount: getCachedQuota(),
      offerSummary: getOfferSummary(),
      currentTestRecordId: null,
      showQuotaModal: false,
      showLeadForm: false,
      paying: false,
      leadForm: {
        name: '',
        phone: '',
        wechatId: '',
        city: '',
        remark: ''
      },
      showSources: false
    };
  },
  computed: {
    currentQuestion() {
      return this.questions[this.currentIndex];
    },
    isLast() {
      return this.currentIndex >= this.questions.length - 1;
    },
    progress() {
      return Math.round(((this.currentIndex + 1) / this.questions.length) * 100);
    },
    resultMood() {
      if (!this.result) {
        return {
          type: 'unknown',
          title: '绿牌路径建议'
        };
      }

      if (this.result.statusTag === 'success') {
        return {
          type: 'success',
          title: '可以重点推进'
        };
      }

      if (this.result.statusTag === 'warning') {
        return {
          type: 'warning',
          title: '可能有替代路径'
        };
      }

      return {
        type: 'danger',
        title: '暂时不太稳'
      };
    },
    canUseWorkWechatCustomerService() {
      return canOpenWorkWechatCustomerService();
    }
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
      if (this.result) {
        this.restart();
        return;
      }
      uni.navigateBack({
        fail: () => {
          uni.redirectTo({ url: '/pages/greenGuide/index' });
        }
      });
    },
    selectOption(idx) {
      this.$set(this.answers, this.currentIndex, idx);
    },
    prevQuestion() {
      if (this.currentIndex > 0) {
        this.currentIndex -= 1;
      }
    },
    nextOrSubmit() {
      if (this.answers[this.currentIndex] === undefined) {
        uni.showToast({
          title: '请选择一个答案',
          icon: 'none'
        });
        return;
      }

      if (!this.isLast) {
        this.currentIndex += 1;
        return;
      }

      this.submitGuide();
    },
    async submitGuide() {
      const missing = this.questions.findIndex((_, index) => this.answers[index] === undefined);
      if (missing !== -1) {
        this.currentIndex = missing;
        uni.showToast({
          title: '还有题目未完成',
          icon: 'none'
        });
        return;
      }

      const result = evaluateGreenPlateGuide(this.answers);
      uni.showLoading({ title: '生成结果' });
      try {
        const response = await completeTest({
          testType: 'greenGuide',
          testTitle: '绿牌指引',
          answers: this.answers,
          result
        });
        if (!response.allowed) {
          this.showQuotaModal = true;
          return;
        }
        this.currentTestRecordId = response.testRecordId;
        this.result = result;
      } catch (error) {
        uni.showToast({
          title: error.message || '次数服务暂不可用',
          icon: 'none'
        });
      } finally {
        uni.hideLoading();
      }
    },
    restart() {
      this.currentIndex = 0;
      this.answers = {};
      this.result = null;
      this.currentTestRecordId = null;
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
    },
    async submitLead() {
      if (!this.leadForm.phone && !this.leadForm.wechatId) {
        uni.showToast({
          title: '请填写手机号或微信号',
          icon: 'none'
        });
        return;
      }
      try {
        await submitLeadForm(Object.assign({}, this.leadForm, {
          testRecordId: this.currentTestRecordId,
          testType: 'greenGuide'
        }));
        this.showLeadForm = false;
        this.leadForm = { name: '', phone: '', wechatId: '', city: '', remark: '' };
        uni.showToast({ title: '已提交', icon: 'success' });
      } catch (error) {
        uni.showToast({
          title: error.message || '提交失败',
          icon: 'none'
        });
      }
    },
    recordConsult(action = {}) {
      return recordConsultClick({
        testRecordId: this.currentTestRecordId,
        testType: 'greenGuide',
        consultType: action.type || 'general',
        consultTitle: action.title || '咨询合作',
        sourcePage: 'greenGuideResult',
        resultStatus: this.result ? this.result.status : '',
        remark: `点击咨询入口：${action.title || '咨询合作'}`
      }).catch(() => {});
    },
    async openCustomerService(action = {}) {
      await this.recordConsult(action);
      const opened = openWorkWechatCustomerService({
        fail: (err) => {
          console.warn('openCustomerServiceChat failed', err);
          uni.showToast({
            title: '请配置企业微信corpId',
            icon: 'none'
          });
        }
      });

      if (!opened) {
        uni.showToast({
          title: '已记录，请用原生客服入口',
          icon: 'none'
        });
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
.guide-page {
  min-height: 100vh;
  padding-bottom: 54rpx;
  background: #f6f4ef;
  color: #11110f;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", sans-serif;
}

.nav-title,
.hero-title,
.section-title,
.card-title,
.source-title,
.notice-title,
.modal-title,
.basis-title,
.path-title,
.choice-title,
.question-title,
.result-title {
  font-family: "Source Han Serif SC", "Noto Serif CJK SC", "Noto Serif SC", "思源宋体", "Songti SC", "STSong", serif;
}

.app-nav {
  padding: calc(var(--status-bar-height) + 20rpx) 36rpx 22rpx;
  background: rgba(246, 244, 239, 0.94);
  display: flex;
  align-items: center;
  gap: 12rpx;

  .back-btn {
    width: 56rpx;
  height: 56rpx;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  flex-shrink: 0;

    &::before {
      content: "";
      width: 18rpx;
      height: 18rpx;
      border-left: 5rpx solid #11110f;
      border-bottom: 5rpx solid #11110f;
      border-radius: 2rpx;
      transform: rotate(45deg);
    }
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
    letter-spacing: 0;
  }

  .nav-subtitle {
    margin-top: 6rpx;
    font-size: 23rpx;
    line-height: 32rpx;
    color: #8c8780;
  }
}

.page-shell {
  padding: 14rpx 32rpx 48rpx;
}

.question-wrap {
  padding-bottom: calc(170rpx + env(safe-area-inset-bottom));
}

.hero-card {
  position: relative;
  overflow: hidden;
  padding: 44rpx 38rpx 38rpx;
  border-radius: 42rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  box-shadow: 0 24rpx 64rpx rgba(28, 25, 20, 0.045);

  .hero-label {
    display: inline-flex;
    align-items: center;
    height: 44rpx;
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
    margin-top: 46rpx;
    max-width: 430rpx;
    font-size: 54rpx;
    line-height: 68rpx;
    font-weight: 500;
    color: #11110f;
    letter-spacing: 0;
  }

  .hero-desc {
    margin-top: 22rpx;
    max-width: 590rpx;
    font-size: 26rpx;
    line-height: 42rpx;
    color: #817b73;
  }
}



.source-card,
.progress-card,
.question-card,
.result-hero,
.section-card {
  margin-top: 22rpx;
  padding: 32rpx;
  border-radius: 34rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  box-sizing: border-box;
}

.source-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;

  .source-title {
    font-size: 29rpx;
    line-height: 38rpx;
    font-weight: 700;
    color: #11110f;
  }

  .source-desc {
    margin-top: 8rpx;
    font-size: 24rpx;
    line-height: 36rpx;
    color: #817b73;
  }

  .source-arrow {
    width: 52rpx;
    height: 52rpx;
    border-radius: 50%;
    background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
    color: #fffefa;
    font-size: 42rpx;
    line-height: 46rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }
}

.progress-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}

.progress-card {
  overflow: hidden;
}

.progress-badge {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex-shrink: 0;
}



.progress-label {
  font-size: 22rpx;
  line-height: 30rpx;
  color: #918b84;
}

.progress-title {
  margin-top: 4rpx;
  font-size: 32rpx;
  line-height: 40rpx;
  font-weight: 700;
  color: #11110f;
}

.progress-count {
  padding: 10rpx 16rpx;
  border-radius: 999rpx;
  background: #f2f0ea;
  color: #746e66;
  font-size: 22rpx;
}

.progress-track {
  margin-top: 26rpx;
  height: 10rpx;
  border-radius: 999rpx;
  background: #ebe6dc;
  overflow: hidden;
}

.progress-inner {
  height: 100%;
  border-radius: 999rpx;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
}

.question-card {
  position: relative;
  overflow: hidden;
  padding: 38rpx 34rpx 34rpx;
}

.question-kicker {
  font-size: 22rpx;
  line-height: 30rpx;
  color: #918b84;
}

.question-title {
  margin-top: 18rpx;
  max-width: 520rpx;
  font-size: 38rpx;
  line-height: 54rpx;
  font-weight: 700;
  color: #11110f;
  letter-spacing: 0;
}

.question-tips {
  margin-top: 22rpx;
  padding: 20rpx 22rpx;
  border-radius: 24rpx;
  border: 1rpx solid #e8e3da;
  background: #f7f5f0;
  color: #746e66;
  font-size: 24rpx;
  line-height: 38rpx;
}

.option-list {
  margin-top: 32rpx;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-height: 90rpx;
  padding: 20rpx 22rpx;
  margin-bottom: 16rpx;
  border-radius: 26rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  box-sizing: border-box;

  &.active {
    border-color: #11110f;
    background: rgba(17, 17, 15, 0.07);

    .option-marker {
      background: #11110f;
      color: #fffefa;
      border-color: #11110f;
    }

    .option-text {
      color: #11110f;
      font-weight: 700;
    }
  }
}

.option-marker {
  width: 46rpx;
  height: 46rpx;
  border-radius: 50%;
  border: 1rpx solid #d7d0c5;
  background: #fffefa;
  color: #817b73;
  font-size: 22rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-sizing: border-box;
}

.option-text {
  flex: 1;
  min-width: 0;
  font-size: 27rpx;
  line-height: 40rpx;
  color: #403c37;
}

.bottom-actions {
  margin-top: 30rpx;
  display: flex;
  gap: 16rpx;

  .btn {
    flex: 1;
    height: 92rpx;
    border-radius: 999rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28rpx;
    font-weight: 700;
    box-sizing: border-box;
  }

  .plain {
    border: 1rpx solid rgba(17, 17, 15, 0.42);
    background: rgba(17, 17, 15, 0.05);
    color: #11110f;
  }

  .primary {
    background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
    color: #fffefa;
  }
}

.fixed-actions {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 20;
  margin-top: 0;
  padding: 18rpx 32rpx calc(18rpx + env(safe-area-inset-bottom));
  background: rgba(246, 244, 239, 0.94);
  box-shadow: 0 -20rpx 58rpx rgba(17, 17, 15, 0.08);
  box-sizing: border-box;
}

.result-hero {
  position: relative;
  overflow: hidden;
  padding: 42rpx 38rpx;
  box-shadow: 0 24rpx 64rpx rgba(28, 25, 20, 0.045);
}

.mood-illustration {
  position: relative;
  height: 270rpx;
  margin-bottom: 30rpx;
  border-radius: 32rpx;
  border: 1rpx solid #e7e1d8;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
  overflow: hidden;
}

.mood-illustration::before,
.mood-illustration::after {
  content: "";
  position: absolute;
  border-radius: 50%;
  border: 2rpx solid rgba(17, 17, 15, 0.1);
}

.mood-illustration::before {
  width: 180rpx;
  height: 180rpx;
  left: -64rpx;
  top: 34rpx;
}

.mood-illustration::after {
  width: 220rpx;
  height: 220rpx;
  right: -82rpx;
  bottom: -92rpx;
}

.mood-head {
  position: absolute;
  left: 50%;
  top: 28rpx;
  width: 122rpx;
  height: 106rpx;
  margin-left: -61rpx;
  border: 5rpx solid #11110f;
  border-radius: 54% 46% 52% 44%;
  background: #fffefa;
  box-sizing: border-box;
  z-index: 3;
  transform: rotate(-3deg);
  box-shadow: 7rpx 8rpx 0 rgba(17, 17, 15, 0.08);
}

.mood-head::before,
.mood-head::after {
  content: "";
  position: absolute;
  top: -20rpx;
  width: 26rpx;
  height: 32rpx;
  border-top: 5rpx solid #11110f;
  border-left: 5rpx solid #11110f;
  border-radius: 22rpx 0 0 0;
}

.mood-head::before {
  left: 24rpx;
  transform: rotate(-18deg);
}

.mood-head::after {
  right: 24rpx;
  transform: scaleX(-1) rotate(-18deg);
}

.mood-eye {
  position: absolute;
  top: 38rpx;
  width: 11rpx;
  height: 11rpx;
  border-radius: 50%;
  background: #101010;
}

.mood-eye.left {
  left: 34rpx;
}

.mood-eye.right {
  right: 34rpx;
}

.mood-mouth {
  position: absolute;
  left: 44rpx;
  top: 64rpx;
  width: 30rpx;
  height: 14rpx;
  border-bottom: 5rpx solid #11110f;
  border-radius: 0 0 999rpx 999rpx;
}

.mood-body {
  position: absolute;
  left: 50%;
  top: 126rpx;
  width: 154rpx;
  height: 86rpx;
  margin-left: -77rpx;
  border-radius: 48rpx 42rpx 28rpx 34rpx;
  background: #101010;
  z-index: 2;
  box-shadow: 8rpx 9rpx 0 rgba(17, 17, 15, 0.12);
}

.mood-plate {
  position: absolute;
  right: 88rpx;
  top: 108rpx;
  width: 128rpx;
  height: 58rpx;
  border-radius: 18rpx 14rpx 20rpx 16rpx;
  border: 4rpx solid #11110f;
  background: #11110f;
  transform: rotate(8deg);
  z-index: 4;
  box-shadow: 7rpx 8rpx 0 rgba(17, 17, 15, 0.12);
}

.plate-dot {
  position: absolute;
  left: 16rpx;
  top: 18rpx;
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #fffefa;
}

.plate-line {
  position: absolute;
  right: 16rpx;
  top: 21rpx;
  width: 58rpx;
  height: 8rpx;
  border-radius: 999rpx;
  background: rgba(255, 254, 250, 0.76);
}

.mood-ground {
  position: absolute;
  left: 110rpx;
  right: 110rpx;
  bottom: 38rpx;
  height: 12rpx;
  border-radius: 999rpx;
  background: rgba(17, 17, 15, 0.1);
}

.mood-illustration.warning .mood-mouth {
  left: 42rpx;
  top: 70rpx;
  width: 34rpx;
  height: 0;
  border-bottom-width: 5rpx;
  border-radius: 999rpx;
}

.mood-illustration.danger .mood-mouth,
.mood-illustration.unknown .mood-mouth {
  top: 72rpx;
  transform: rotate(180deg);
}

.mood-illustration.success .mood-head {
  transform: rotate(2deg);
}

.mood-illustration.success .mood-body {
  transform: translateY(-4rpx);
}

.mood-illustration.warning .mood-head {
  transform: rotate(-8deg);
}

.mood-illustration.warning .mood-plate {
  transform: rotate(13deg) translateY(4rpx);
}

.mood-illustration.danger .mood-head,
.mood-illustration.unknown .mood-head {
  transform: rotate(8deg) translateY(8rpx);
}

.mood-illustration.danger .mood-body,
.mood-illustration.unknown .mood-body {
  transform: translateY(10rpx) scaleX(0.92);
}

.mood-illustration.success .mood-plate {
  box-shadow: 0 16rpx 34rpx rgba(1, 103, 255, 0.18);
}


.result-kicker {
  font-size: 22rpx;
  line-height: 30rpx;
  color: #918b84;
}

.result-title {
  margin-top: 12rpx;
  max-width: 420rpx;
  font-size: 48rpx;
  line-height: 60rpx;
  font-weight: 700;
  color: #11110f;
  letter-spacing: 0;
}

.status-pill {
  margin-top: 24rpx;
  display: inline-flex;
  align-items: center;
  min-height: 48rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 23rpx;
  font-weight: 700;
  border: 1rpx solid transparent;
}

.scope-row {
  margin-top: 18rpx;
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.scope-chip {
  min-height: 42rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  border: 1rpx solid #e4dfd6;
  background: #f7f5f0;
  color: #746e66;
  font-size: 21rpx;
  line-height: 42rpx;
  font-weight: 700;
}

.success {
  color: #fffefa;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #73F2A1 0%, #11B14B 100%);
  border-color: #11B14B;
}

.warning {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #FCB182 0%, #FA7522 100%);
  color: #fffefa;
  border-color: #FA7522;
}

.danger {
  color: #fffefa;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #F2897D 0%, #E52B16 100%);
  border-color: #E52B16;
}

.path-title,
.section-title {
  margin-top: 26rpx;
  font-size: 30rpx;
  line-height: 40rpx;
  font-weight: 700;
  color: #11110f;
}

.path-text {
  margin-top: 14rpx;
  font-size: 26rpx;
  line-height: 42rpx;
  color: #403c37;
}

.consult-button {
  margin-top: 22rpx;
  height: 92rpx;
  border-radius: 999rpx;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #4D4D4D 0%, #101010 100%);
  color: #fffefa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 29rpx;
  font-weight: 800;
  letter-spacing: 0;
  box-shadow: 0 18rpx 42rpx rgba(17, 17, 15, 0.16);
}

.native-contact {
  width: 100%;
  border: 0;
  padding: 0;
  margin-left: 0;
  margin-right: 0;
  line-height: 92rpx;
}

.native-contact::after {
  border: 0;
}

.lead-button {
  margin-top: 14rpx;
  height: 84rpx;
  border-radius: 999rpx;
  border: 1rpx solid #d9d2c8;
  background: #fffefa;
  color: #11110f;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 27rpx;
  font-weight: 700;
}

.result-quota {
  display: inline-flex;
  align-items: center;
  height: 44rpx;
  margin-top: 18rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  background: #11110f;
  color: #fffefa;
  font-size: 22rpx;
  font-weight: 700;
}

.line-item {
  display: flex;
  align-items: flex-start;
  gap: 14rpx;
  padding: 18rpx 0;
  border-top: 1rpx solid #eee9df;

  .line-index {
    width: 36rpx;
    height: 36rpx;
    border-radius: 50%;
    background: #f2f0ea;
    color: #817b73;
    font-size: 20rpx;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .line-text {
    flex: 1;
    min-width: 0;
    font-size: 24rpx;
    line-height: 38rpx;
    color: #746e66;
  }
}

.danger-text {
  color: #9a352e;
}

.warn-text {
  color: #875f1c;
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
  background: #f9f7f2;
  box-shadow: 0 30rpx 90rpx rgba(17, 17, 15, 0.18);
  box-sizing: border-box;
  overflow-y: auto;
}

.modal-title {
  font-size: 34rpx;
  line-height: 44rpx;
  font-weight: 700;
  color: #11110f;
  text-align: center;
}

.modal-scroll {
  max-height: 620rpx;
  margin-top: 28rpx;
}

.modal-text,
.source-item {
  font-size: 24rpx;
  line-height: 40rpx;
  color: #746e66;
}

.modal-heading {
  margin-top: 24rpx;
  margin-bottom: 8rpx;
  font-size: 25rpx;
  line-height: 36rpx;
  color: #11110f;
  font-weight: 700;
}

.source-item {
  margin-top: 10rpx;
}

.modal-actions {
  margin-top: 30rpx;
  display: flex;
  flex-direction: column;
  gap: 14rpx;

  &.single {
    .modal-btn {
      width: 100%;
    }
  }
}

.modal-btn {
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

.lead-input,
.lead-textarea {
  width: 100%;
  margin-top: 16rpx;
  padding: 0 22rpx;
  border: 1rpx solid #ded7ce;
  border-radius: 18rpx;
  background: #fffefa;
  color: #11110f;
  font-size: 27rpx;
  box-sizing: border-box;
}

.lead-input {
  height: 78rpx;
}

.lead-textarea {
  height: 150rpx;
  padding-top: 18rpx;
}
</style>
