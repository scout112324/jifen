<template>
  <view class="quiz-page" v-if="config">
    <view class="app-nav">
      <view class="back-btn" @click="handleBack"></view>
      <view class="nav-copy">
        <view class="nav-kicker">政策自测</view>
        <view class="nav-title">{{ config.title }}</view>
      </view>
    </view>

    <view class="container" v-if="!result">
      <view class="progress-card">
        <view class="progress-top">
          <view>
            <view class="progress-label">当前进度</view>
            <view class="progress-title">第 {{ currentIndex + 1 }} 题</view>
          </view>
          <view class="progress-badge">
            <view class="progress-count">{{ currentIndex + 1 }}/{{ config.questions.length }}</view>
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
        <view class="btn primary" @click="nextOrSubmit">{{ isLast ? '提交结果' : '下一题' }}</view>
      </view>
    </view>

    <view class="result-wrap" v-else>
      <view class="result-hero">
        <view class="result-kicker">测算完成</view>
        <view class="result-title">{{ resultMood.title }}</view>
        <view class="result-row">
          <view class="result-status" :class="result.statusTag">{{ result.status }}</view>
          <view class="result-score">{{ resultScoreText }}</view>
        </view>
        <view class="result-desc">{{ resultMood.desc }}</view>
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

      <view class="result-grid">
        <view class="result-card">
          <view class="block-title">风险提示</view>
          <view class="line-item" v-for="(item, idx) in result.reasons" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>

        <view class="result-card">
          <view class="block-title">建议动作</view>
          <view class="line-item" v-for="(item, idx) in result.suggestions" :key="idx">
            <view class="line-index">{{ idx + 1 }}</view>
            <view class="line-text">{{ item }}</view>
          </view>
        </view>
      </view>

      <view class="bottom-actions result-actions">
        <view class="btn plain" @click="restart">重新自测</view>
        <view class="btn primary" @click="backToList">返回选择</view>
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
        <view class="modal-text">用于人工联系你核对政策路径，不会公开展示。</view>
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
  </view>

  <view class="invalid-page" v-else>
    <view class="app-nav">
      <view class="back-btn" @click="handleBack"></view>
      <view class="nav-copy">
        <view class="nav-kicker">政策自测</view>
        <view class="nav-title">积分自测</view>
      </view>
    </view>
    <view class="invalid-card">题型不存在，请返回后重新选择。</view>
  </view>
</template>

<script>
import {
  evaluateAssessment,
  getAssessmentConfig
} from '@/common/settlementAssessment.js';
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
      typeKey: '',
      config: null,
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
      }
    };
  },
  computed: {
    currentQuestion() {
      if (!this.config) {
        return null;
      }
      return this.config.questions[this.currentIndex];
    },
    isLast() {
      if (!this.config) {
        return false;
      }
      return this.currentIndex >= this.config.questions.length - 1;
    },
    progress() {
      if (!this.config || !this.config.questions.length) {
        return 0;
      }
      return Math.round(((this.currentIndex + 1) / this.config.questions.length) * 100);
    },
    resultMood() {
      if (!this.result) {
        return {
          type: 'unknown',
          title: '自测结果',
          desc: '结果仅作规划参考，请以主管部门审核为准。',
          symbol: '?'
        };
      }

      const scoreText = this.result.scoreMode === 'points'
        ? `${this.result.scoreLabel} ${this.result.score} 分`
        : `${this.result.scoreLabel} ${this.result.score}/100`;
      const lineText = this.result.scoreMode === 'points'
        ? `${this.result.passLine} 分参考线`
        : '材料预审参考线';

      if (this.result.statusTag === 'success') {
        return {
          type: 'success',
          title: this.result.scoreMode === 'points' ? '看起来够了' : '路径较成熟',
          desc: this.result.scoreMode === 'points'
            ? `${scoreText}，已达到 ${lineText}。下一步重点核验材料。`
            : `${scoreText}，路径成熟度较高。下一步不要直接申报，先让单位或窗口做材料预审。`,
          symbol: '✓'
        };
      }

      if (this.result.statusTag === 'warning') {
        return {
          type: 'warning',
          title: this.result.scoreMode === 'points' ? '差一点点' : '还要补强',
          desc: this.result.scoreMode === 'points'
            ? `${scoreText}，距离 ${lineText}还有空间，先补关键项。`
            : `${scoreText}，关键条件还需要补齐或核验，先按下方短板处理。`,
          symbol: '!'
        };
      }

      return {
        type: 'danger',
        title: this.result.scoreMode === 'points' ? '暂时不够' : '暂不建议推进',
        desc: this.result.scoreMode === 'points'
          ? `${scoreText}，或存在硬性风险。建议先看下方风险提示。`
          : `${scoreText}，或存在硬性风险。建议先看下方风险提示，不要直接进入申报。`,
        symbol: '…'
      };
    },
    resultScoreText() {
      if (!this.result) {
        return '';
      }
      return this.result.scoreMode === 'points'
        ? `${this.result.score} 分`
        : `${this.result.score}/100`;
    },
    canUseWorkWechatCustomerService() {
      return canOpenWorkWechatCustomerService();
    }
  },
  onLoad(options) {
    this.typeKey = options.type || '';
    this.config = getAssessmentConfig(this.typeKey);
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
        this.backToList();
        return;
      }
      uni.navigateBack({
        fail: () => {
          uni.redirectTo({ url: '/pages/points/index' });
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

      this.submitAssessment();
    },
    async submitAssessment() {
      if (!this.config) {
        return;
      }

      const missing = this.config.questions.findIndex((_, index) => this.answers[index] === undefined);
      if (missing !== -1) {
        this.currentIndex = missing;
        uni.showToast({
          title: '还有题目未完成',
          icon: 'none'
        });
        return;
      }

      const result = evaluateAssessment(this.typeKey, this.answers);
      uni.showLoading({ title: '生成结果' });
      try {
        const response = await completeTest({
          testType: this.typeKey,
          testTitle: this.config.title,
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
          testType: this.typeKey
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
    backToList() {
      uni.redirectTo({
        url: '/pages/points/index'
      });
    },
    recordConsult(action = {}) {
      return recordConsultClick({
        testRecordId: this.currentTestRecordId,
        testType: this.typeKey,
        consultType: action.type || 'general',
        consultTitle: action.title || '咨询合作',
        sourcePage: 'pointsResult',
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
.quiz-page,
.invalid-page {
  min-height: 100vh;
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
  padding: calc(var(--status-bar-height) + 16rpx) 32rpx 20rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: rgba(246, 244, 239, 0.94);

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

  .nav-kicker {
    font-size: 21rpx;
    line-height: 28rpx;
    color: #918b84;
  }

  .nav-title {
    margin-top: 4rpx;
    font-size: 32rpx;
    line-height: 40rpx;
    font-weight: 700;
    color: #11110f;
    letter-spacing: 0;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
}

.container,
.result-wrap {
  padding: 16rpx 32rpx 50rpx;
}

.container {
  padding-bottom: calc(170rpx + env(safe-area-inset-bottom));
}

.progress-card {
  position: relative;
  overflow: hidden;
  padding: 30rpx;
  border-radius: 34rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;

  .progress-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 20rpx;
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

  .progress-badge {
    display: flex;
    align-items: center;
    gap: 12rpx;
    flex-shrink: 0;
  }



  .progress-track {
    height: 10rpx;
    margin-top: 26rpx;
    border-radius: 999rpx;
    background: #ebe6dc;
    overflow: hidden;
  }

  .progress-inner {
    height: 100%;
    border-radius: 999rpx;
    background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
    transition: width 0.2s ease;
  }
}

.question-card {
  position: relative;
  overflow: hidden;
  margin-top: 22rpx;
  padding: 38rpx 34rpx 34rpx;
  border-radius: 38rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;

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
    border-color: #0167FF;
    background: rgba(1, 103, 255, 0.08);

    .option-marker {
      background: #0167FF;
      color: #fffefa;
      border-color: #0167FF;
    }

    .option-text {
      color: #11110f;
      font-weight: 700;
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
    border: 1rpx solid rgba(1, 103, 255, 0.42);
    background: rgba(1, 103, 255, 0.07);
    color: #0167FF;
  }

  .primary {
    background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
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
  border-radius: 42rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  box-shadow: 0 24rpx 64rpx rgba(28, 25, 20, 0.045);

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

  .result-row {
    margin-top: 28rpx;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12rpx;
  }

  .result-score {
    font-size: 34rpx;
    line-height: 44rpx;
    font-weight: 800;
    color: #11110f;
  }

  .result-desc {
    margin-top: 22rpx;
    font-size: 24rpx;
    line-height: 39rpx;
    color: #746e66;
  }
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

.mood-card {
  position: absolute;
  right: 96rpx;
  top: 104rpx;
  width: 108rpx;
  height: 78rpx;
  border-radius: 24rpx 18rpx 26rpx 20rpx;
  border: 4rpx solid #11110f;
  background: #fffefa;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: rotate(8deg);
  z-index: 4;
  box-shadow: 7rpx 8rpx 0 rgba(17, 17, 15, 0.12);
}

.mood-symbol {
  font-size: 44rpx;
  line-height: 52rpx;
  font-weight: 800;
  color: #11110f;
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

.mood-illustration.warning .mood-card {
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

.mood-illustration.success .mood-card {
  background: #edf6ef;
}

.mood-illustration.warning .mood-card {
  background: #fbf2dd;
}

.mood-illustration.danger .mood-card {
  background: #f8e7e4;
}


.consult-button {
  margin-top: 22rpx;
  height: 92rpx;
  border-radius: 999rpx;
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #93C2FD 0%, #0167FF 100%);
  color: #fffefa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 29rpx;
  font-weight: 800;
  letter-spacing: 0;
  box-shadow: 0 18rpx 42rpx rgba(1, 103, 255, 0.18);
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

.modal-layer {
  position: fixed;
  inset: 0;
  z-index: 50;
  padding: 32rpx;
  background: rgba(17, 17, 15, 0.48);
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-card {
  width: 100%;
  max-height: 88vh;
  padding: 36rpx;
  border-radius: 34rpx;
  background: #fffefa;
  box-sizing: border-box;
  overflow-y: auto;
}

.modal-title {
  font-size: 38rpx;
  line-height: 48rpx;
  font-weight: 800;
  color: #11110f;
}

.modal-text {
  margin-top: 14rpx;
  font-size: 26rpx;
  line-height: 40rpx;
  color: #746e66;
}

.modal-actions {
  margin-top: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.modal-btn {
  height: 82rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 27rpx;
  font-weight: 800;
}

.modal-btn.primary,
.modal-btn.pay {
  background: #11110f;
  color: #fffefa;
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
  line-height: 82rpx;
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
  background: #f8f5ef;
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

.result-status {
  display: inline-flex;
  align-items: center;
  min-height: 48rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 23rpx;
  font-weight: 700;
  border: 1rpx solid transparent;
}

.success {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #73F2A1 0%, #11B14B 100%);
  color: #fffefa;
  border-color: #11B14B;
}

.warning {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #FCB182 0%, #FA7522 100%);
  color: #fffefa;
  border-color: #FA7522;
}

.danger {
  background: radial-gradient(106.59% 153.23% at 66.62% 0%, #F2897D 0%, #E52B16 100%);
  color: #fffefa;
  border-color: #E52B16;
}

.unknown {
  background: #f2f0ea;
  color: #746e66;
  border-color: #e4dfd6;
}

.result-grid {
  margin-top: 22rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.result-card {
  padding: 32rpx;
  border-radius: 34rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;

  .block-title {
    font-size: 31rpx;
    line-height: 40rpx;
    font-weight: 700;
    color: #11110f;
    letter-spacing: 0;
    margin-bottom: 18rpx;
  }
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

.result-actions {
  padding-bottom: 20rpx;
}

.invalid-card {
  margin: 120rpx 32rpx 0;
  padding: 38rpx;
  border-radius: 34rpx;
  border: 1rpx solid #e4dfd6;
  background: #fffefa;
  text-align: center;
  color: #746e66;
  font-size: 28rpx;
  line-height: 42rpx;
}
</style>
