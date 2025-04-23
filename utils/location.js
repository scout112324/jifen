export const requestLocationPermission = (callback) => {
  uni.getSetting({
    success: (res) => {
      if (!res.authSetting['scope.userLocation']) {
        uni.authorize({
          scope: 'scope.userLocation',
          success() {
            getLocationInfo(callback);
          },
          fail() {
            uni.showModal({
              title: '提示',
              content: '需要您的位置权限才能使用此功能',
              confirmText: '去设置',
              success(res) {
                if (res.confirm) {
                  uni.openSetting();
                }
              }
            });
          }
        });
      } else {
        getLocationInfo(callback);
      }
    }
  });
};

const getLocationInfo = (callback) => {
  uni.getLocation({
    type: 'gcj02',
    success(res) {
      uni.setStorageSync('latitude', res.latitude);
      uni.setStorageSync('longitude', res.longitude);
      if (typeof callback === 'function') {
        callback(res);
      }
    },
    fail() {
      uni.showToast({
        title: '获取位置信息失败',
        icon: 'none'
      });
    }
  });
};
