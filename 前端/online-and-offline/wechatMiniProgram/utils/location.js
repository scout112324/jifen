import { getArea } from "@/api/common.js"
import store from '@/store/index.js'

export const requestLocationPermission = () => {
  return new Promise((resolve, reject) => {
    uni.authorize({
      scope: 'scope.userLocation',
      success() {
        uni.getLocation({
          type: 'gcj02',
          success(res) {
            // 保存位置信息
            uni.setStorageSync('latitude', res.latitude)
            uni.setStorageSync('longitude', res.longitude)
            
            // 获取地区信息
            getArea({
              latitude: res.latitude,
              longitude: res.longitude
            }).then(areaRes => {
              if (areaRes.statusCode === 200) {
                const addressComponent = areaRes.data.result.addressComponent
                uni.setStorageSync('province', addressComponent.province)
                uni.setStorageSync('district', addressComponent.district)
                
                // 更新 store
                store.commit('SET_PROVINCE', addressComponent.province)
                store.commit('SET_DISTRICT', addressComponent.district)
                
                const defaultAreas = [
                  {
                    text: addressComponent.province,
                    value: addressComponent.province
                  },
                  {
                    text: addressComponent.district,
                    value: addressComponent.district
                  }
                ]
                store.commit('SET_DEFAULTAREAS', defaultAreas)
                
                resolve({
                  latitude: res.latitude,
                  longitude: res.longitude,
                  province: addressComponent.province,
                  district: addressComponent.district
                })
              } else {
                reject(new Error('获取地区信息失败'))
              }
            }).catch(err => {
              reject(err)
            })
          },
          fail(err) {
            reject(err)
          }
        })
      },
      fail(err) {
        reject(err)
      }
    })
  })
} 