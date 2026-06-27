import {
  claimShareReward,
  startShareReward
} from '@/common/miniApi.js';

const DEFAULT_MIN_CLAIM_SECONDS = 3;

export default {
  data() {
    return {
      shareRewardIntent: null,
      shareRewardStartedAt: 0,
      shareRewardHiddenAt: 0,
      shareRewardReturned: false,
      shareRewardPreparing: false,
      claimingShareReward: false,
      shareRewardTimer: null
    };
  },
  onUnload() {
    this.clearShareRewardTimer();
  },
  watch: {
    showQuotaModal(visible) {
      if (visible && !this.shareRewardIntent && !this.shareRewardPreparing) {
        this.prepareShareReward('chat');
      }
    }
  },
  methods: {
    clearShareRewardTimer() {
      if (this.shareRewardTimer) {
        clearTimeout(this.shareRewardTimer);
        this.shareRewardTimer = null;
      }
    },
    resetShareRewardIntent() {
      this.clearShareRewardTimer();
      this.shareRewardIntent = null;
      this.shareRewardStartedAt = 0;
      this.shareRewardHiddenAt = 0;
      this.shareRewardReturned = false;
      this.shareRewardPreparing = false;
      this.claimingShareReward = false;
    },
    async prepareShareReward(scene = 'chat') {
      const shareScene = typeof scene === 'string' ? scene : 'chat';
      const recentStart = this.shareRewardStartedAt && Date.now() - this.shareRewardStartedAt < 3000;
      if (this.shareRewardPreparing || (recentStart && this.shareRewardIntent)) {
        return;
      }
      if (this.shareRewardPreparing || recentStart) {
        return;
      }

      this.shareRewardPreparing = true;
      this.shareRewardStartedAt = Date.now();
      this.shareRewardHiddenAt = 0;
      this.shareRewardReturned = false;

      try {
        const intent = await startShareReward({ shareScene });
        this.shareRewardIntent = {
          shareToken: intent.shareToken,
          legacyClaimMode: Boolean(intent.legacyClaimMode),
          shareScene: intent.shareScene || shareScene,
          minClaimSeconds: Number(intent.minClaimSeconds || DEFAULT_MIN_CLAIM_SECONDS),
          createdAt: Date.now()
        };

        if (this.shareRewardReturned) {
          this.tryClaimShareReward();
        }
      } catch (error) {
        const message = String(error && (error.message || error.msg || error.error) || '');
        uni.showToast({
          title: message || '分享准备失败',
          icon: 'none'
        });
      } finally {
        this.shareRewardPreparing = false;
      }
    },
    markShareRewardHidden() {
      if (!this.shareRewardStartedAt && !this.shareRewardIntent) {
        return;
      }
      this.shareRewardHiddenAt = Date.now();
    },
    handleShareRewardReturn() {
      if (!this.shareRewardStartedAt && !this.shareRewardIntent) {
        return;
      }
      this.shareRewardReturned = true;
      this.tryClaimShareReward();
    },
    tryClaimShareReward() {
      if (this.claimingShareReward || !this.shareRewardStartedAt) {
        return;
      }

      if (!this.shareRewardHiddenAt) {
        return;
      }

      if (!this.shareRewardIntent) {
        this.clearShareRewardTimer();
        this.shareRewardTimer = setTimeout(() => this.tryClaimShareReward(), 500);
        return;
      }

      if (!this.shareRewardIntent.legacyClaimMode && !this.shareRewardIntent.shareToken) {
        this.clearShareRewardTimer();
        this.shareRewardTimer = setTimeout(() => this.tryClaimShareReward(), 500);
        return;
      }

      const minClaimMs = Math.max(
        Number(this.shareRewardIntent.minClaimSeconds || DEFAULT_MIN_CLAIM_SECONDS),
        0
      ) * 1000;
      const waitMs = this.shareRewardIntent.createdAt + minClaimMs - Date.now();
      if (waitMs > 0) {
        this.clearShareRewardTimer();
        this.shareRewardTimer = setTimeout(() => this.tryClaimShareReward(), waitMs + 100);
        return;
      }

      this.claimingShareReward = true;
      claimShareReward({
        shareToken: this.shareRewardIntent.shareToken,
        shareScene: this.shareRewardIntent.shareScene,
        legacyClaimMode: this.shareRewardIntent.legacyClaimMode
      }).then((res) => {
        if (res.rewarded) {
          uni.showToast({ title: `已获得 ${res.rewardCount || 3} 次`, icon: 'none' });
          this.showQuotaModal = false;
          this.resetShareRewardIntent();
          return;
        }

        const retryAfterSeconds = Number(res.retryAfterSeconds || 0);
        if (retryAfterSeconds > 0) {
          this.claimingShareReward = false;
          this.clearShareRewardTimer();
          this.shareRewardTimer = setTimeout(() => this.tryClaimShareReward(), retryAfterSeconds * 1000 + 100);
          return;
        }

        uni.showToast({
          title: res.rejectReason || '本次分享未获得奖励',
          icon: 'none'
        });
        this.resetShareRewardIntent();
      }).catch((error) => {
        uni.showToast({
          title: error.message || '分享奖励领取失败',
          icon: 'none'
        });
        this.resetShareRewardIntent();
      }).finally(() => {
        this.claimingShareReward = false;
      });
    }
  }
};
