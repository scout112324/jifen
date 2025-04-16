// API 接口管理
const baseURL = 'https://api.example.com'

// 请求封装
const request = (url, method, data) => {
  return new Promise((resolve, reject) => {
    uni.request({
      url: baseURL + url,
      method,
      data,
      success: (res) => {
        resolve(res.data)
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}

// API 接口
export const api = {
  // 用户相关
  user: {
    login: (data) => request('/user/login', 'POST', data),
    getUserInfo: () => request('/user/info', 'GET')
  },
  
  // 其他接口
  // ...
}

export default api 