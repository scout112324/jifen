# 政策自测新后台服务

这是给小程序新功能使用的轻量后台，和旧后台无关。

## 启动

```bash
cd admin-server
npm start
```

启动后可执行上线冒烟测试：

```bash
SMOKE_BASE_URL=http://127.0.0.1:8787 ADMIN_USER=admin ADMIN_PASSWORD=你的后台密码 npm run smoke-test
```

默认地址：

- 后台页面：http://127.0.0.1:8787
- 小程序接口：http://127.0.0.1:8787/api/mini

当前腾讯云测试地址：

- 后台页面：http://118.89.174.163:8787
- 小程序接口：http://118.89.174.163:8787/api/mini

默认后台账号：

- 账号：`admin`
- 密码：`admin123`

当前腾讯云后台账号：

- 账号：`admin`
- 密码：部署时设置的后台密码

可以用环境变量修改：

```bash
ADMIN_USER=你的账号 ADMIN_PASSWORD=你的密码 PORT=8787 npm start
```

也可以参考：

```text
admin-server/.env.example
```

## 数据存储

默认保存到：

```text
admin-server/data/store.json
```

当前实现适合开发和小规模测试。正式上线建议把 `store.json` 换成 MySQL，并沿用当前 API。

## 可调规则

这些规则不需要改代码，启动时用环境变量控制：

```bash
FREE_TEST_COUNT=3 SHARE_REWARD_COUNT=3 SHARE_DAILY_LIMIT=3 PAY_AMOUNT_FEN=500 PAY_BUY_COUNT=3 npm start
```

- `FREE_TEST_COUNT`：新用户默认测试次数
- `SHARE_REWARD_COUNT`：每次有效分享奖励次数
- `SHARE_DAILY_LIMIT`：每天最多领取几次分享奖励
- `PAY_AMOUNT_FEN`：购买价格，单位分
- `PAY_BUY_COUNT`：一次购买增加几次

## 小程序接口地址

小程序默认请求：

```text
http://118.89.174.163:8787
```

如果上线后换服务器域名，可以在小程序里调用：

```js
uni.setStorageSync('mini_api_base_url', 'https://你的域名')
```

或直接修改：

```text
common/miniApi.js
```

## 支付说明

后台支持两种支付模式：

- `PAYMENT_MODE=mock`：开发测试模式。创建支付记录后，通过 `mock-success` 立即给用户增加次数，不真实收款。
- `PAYMENT_MODE=wechat`：真实微信支付 JSAPI 模式。后端创建微信支付预支付订单，前端调用 `uni.requestPayment`，微信支付回调成功后给用户增加次数。

真实支付需要在 `admin-server/.env` 配置：

```bash
PAYMENT_MODE=wechat
WX_APPID=小程序appid
WECHAT_PAY_MCH_ID=微信支付商户号
WECHAT_PAY_SERIAL_NO=商户API证书序列号
WECHAT_PAY_PRIVATE_KEY_PATH=/absolute/path/to/apiclient_key.pem
WECHAT_PAY_API_V3_KEY=32位APIv3密钥
WECHAT_PAY_NOTIFY_URL=https://你的后端域名/api/mini/pay/notify
WECHAT_PAY_PLATFORM_KEY_ID=微信支付平台公钥ID
WECHAT_PAY_PLATFORM_PUBLIC_KEY_PATH=/absolute/path/to/wechatpay_public_key.pem
WECHAT_PAY_DESCRIPTION=随申测积分测试次数
```

注意：

- `WECHAT_PAY_NOTIFY_URL` 必须是公网 HTTPS 地址，并且能被微信支付服务器访问。
- 推荐使用微信支付平台公钥验签回调；已有平台证书的旧商户也可继续配置 `WECHAT_PAY_PLATFORM_CERT_PATH`。
- `WECHAT_PAY_SKIP_NOTIFY_VERIFY=true` 只允许临时联调使用，正式环境不要开启。
- 小程序前端支付成功后会刷新次数；如果微信支付回调稍慢，会提示“支付成功，次数到账稍有延迟”。

## 上线说明

正式环境请设置 `NODE_ENV=production`。服务启动时会自动检查：

- 后台密码已更换，不是默认值
- 小程序 `WX_APPID` 和 `WX_SECRET` 完整
- `PAYMENT_MODE=wechat`
- 微信支付商户、证书、APIv3 密钥配置完整
- 支付回调使用 HTTPS，且未跳过验签

检查不通过时服务会拒绝启动，防止误用模拟支付或弱密码上线。

完整清单见项目根目录：

```text
上线部署清单.md
```
