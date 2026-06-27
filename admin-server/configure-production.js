const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const HOST = '127.0.0.1';
const PORT = Number(process.env.CONFIG_PORT || 18790);
const ENV_FILE = path.join(__dirname, '.env');
const SECRETS_DIR = path.join(__dirname, 'secrets');

function page(message = '', success = false) {
  return `<!doctype html><html lang="zh-CN"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
  <title>微信支付本地配置</title><style>
  *{box-sizing:border-box}body{margin:0;background:#f6f4ef;color:#171714;font-family:-apple-system,BlinkMacSystemFont,"PingFang SC",sans-serif}.wrap{max-width:760px;margin:30px auto;padding:0 18px}.card{background:#fffefa;border:1px solid #e1ddd3;border-radius:12px;padding:24px;box-shadow:0 12px 36px rgba(20,18,15,.06)}h1{margin:0 0 8px;font-size:25px}.sub{color:#746e65;line-height:1.6;margin-bottom:20px}.grid{display:grid;grid-template-columns:1fr 1fr;gap:14px}.full{grid-column:1/-1}label{display:block;font-size:13px;font-weight:700;margin-bottom:6px}input,select{width:100%;height:42px;border:1px solid #cec8bc;border-radius:7px;padding:0 11px;font-size:14px;background:#fff}.hint{font-size:12px;color:#8a8378;margin-top:5px;line-height:1.5}.notice{padding:12px;border-radius:7px;margin-bottom:16px;background:${success?'#eaf7ed':'#fff4db'};color:${success?'#176b2d':'#795400'}}button{width:100%;height:46px;border:0;border-radius:8px;background:#151513;color:#fff;font-size:16px;font-weight:700;cursor:pointer;margin-top:18px}.hidden{display:none}@media(max-width:640px){.grid{grid-template-columns:1fr}.full{grid-column:auto}}</style></head><body><div class="wrap"><div class="card">
  <h1>微信支付生产配置</h1><div class="sub">页面仅运行在你的电脑上。敏感信息写入本地文件，不会提交到 Git，也不会发送到聊天或外网。</div>
  ${message?`<div class="notice">${message}</div>`:''}
  <form id="form"><div class="grid">
    <div><label>小程序 AppID</label><input name="wxAppid" value="wxc1249a69a977e112" required></div>
    <div><label>微信支付商户号</label><input name="mchid" value="1675056844" inputmode="numeric" required></div>
    <div class="full"><label>小程序 AppSecret</label><input name="wxSecret" type="password" autocomplete="off" required><div class="hint">从微信公众平台获取，不要发到聊天中。</div></div>
    <div><label>后台账号</label><input name="adminUser" value="admin" required></div>
    <div><label>后台强密码</label><input name="adminPassword" type="password" minlength="12" autocomplete="new-password" required></div>
    <div class="full"><label>API v3 密钥（32 字节）</label><input name="apiV3Key" type="password" autocomplete="off" required></div>
    <div><label>商户 API 证书</label><input name="merchantCert" type="file" accept=".pem" required><div class="hint">通常名为 apiclient_cert.pem，自动提取证书序列号。</div></div>
    <div><label>商户 API 私钥</label><input name="merchantKey" type="file" accept=".pem" required><div class="hint">通常名为 apiclient_key.pem。</div></div>
    <div class="full"><label>微信支付验签方式</label><select name="verifyMode" id="verifyMode"><option value="certificate" selected>平台证书（当前商户正在使用）</option><option value="publicKey">微信支付公钥</option></select><div class="hint">两种方式只能选一种。当前商户平台截图显示为平台证书模式。</div></div>
    <div class="full" id="certificateFields"><label>微信支付平台证书</label><input name="platformCert" type="file" accept=".pem,.cer,.crt" required><div class="hint">在“平台证书 → 管理证书”中下载，不是上面的商户API证书。</div></div>
    <div id="publicKeyFile" class="hidden"><label>微信支付平台公钥</label><input name="platformKey" type="file" accept=".pem"></div>
    <div id="publicKeyId" class="hidden"><label>平台公钥 ID</label><input name="platformKeyId"><div class="hint">商户平台下载平台公钥时显示的 ID。</div></div>
    <div class="full"><label>支付回调地址</label><input name="notifyUrl" value="https://www.xsxxshw.com/mini-admin/api/mini/pay/notify" required></div>
  </div><button type="submit">保存到本机</button></form>
  <script>
  const form=document.getElementById('form');
  const verifyMode=document.getElementById('verifyMode');
  function syncVerifyMode(){const cert=verifyMode.value==='certificate';document.getElementById('certificateFields').classList.toggle('hidden',!cert);document.getElementById('publicKeyFile').classList.toggle('hidden',cert);document.getElementById('publicKeyId').classList.toggle('hidden',cert);form.elements.platformCert.required=cert;form.elements.platformKey.required=!cert;form.elements.platformKeyId.required=!cert}verifyMode.addEventListener('change',syncVerifyMode);syncVerifyMode();
  const read=file=>new Promise((resolve,reject)=>{const r=new FileReader();r.onload=()=>resolve(r.result);r.onerror=reject;r.readAsText(file)});
  form.addEventListener('submit',async e=>{e.preventDefault();const button=form.querySelector('button');button.disabled=true;button.textContent='正在校验并保存…';try{const fd=new FormData(form);const payload={};for(const key of ['wxAppid','mchid','wxSecret','adminUser','adminPassword','apiV3Key','verifyMode','platformKeyId','notifyUrl'])payload[key]=fd.get(key);payload.merchantCert=await read(fd.get('merchantCert'));payload.merchantKey=await read(fd.get('merchantKey'));if(payload.verifyMode==='certificate')payload.platformCert=await read(fd.get('platformCert'));else payload.platformKey=await read(fd.get('platformKey'));const res=await fetch('/save',{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify(payload)});const data=await res.json();if(!res.ok)throw new Error(data.message||'保存失败');document.body.innerHTML=data.html}catch(err){alert(err.message);button.disabled=false;button.textContent='保存到本机'}});
  </script></div></div></body></html>`;
}

function safeLine(name, value) {
  const text = String(value || '').trim();
  if (!text || /[\r\n]/.test(text)) throw new Error(`${name} 不能为空或包含换行`);
  return text;
}

function writeSecure(filePath, content) {
  const temp = `${filePath}.${process.pid}.tmp`;
  fs.writeFileSync(temp, content, { mode: 0o600 });
  fs.renameSync(temp, filePath);
  fs.chmodSync(filePath, 0o600);
}

function saveConfig(body) {
  const wxAppid = safeLine('AppID', body.wxAppid);
  const mchid = safeLine('商户号', body.mchid);
  const wxSecret = safeLine('AppSecret', body.wxSecret);
  const adminUser = safeLine('后台账号', body.adminUser);
  const adminPassword = safeLine('后台密码', body.adminPassword);
  const apiV3Key = safeLine('API v3 密钥', body.apiV3Key);
  const verifyMode = body.verifyMode === 'publicKey' ? 'publicKey' : 'certificate';
  const platformKeyId = verifyMode === 'publicKey' ? safeLine('平台公钥 ID', body.platformKeyId) : '';
  const notifyUrl = safeLine('回调地址', body.notifyUrl);
  if (wxAppid !== 'wxc1249a69a977e112') throw new Error('AppID 与当前小程序不一致');
  if (!/^\d{6,20}$/.test(mchid)) throw new Error('商户号格式不正确');
  if (adminPassword.length < 12) throw new Error('后台密码至少 12 位');
  if (Buffer.byteLength(apiV3Key, 'utf8') !== 32) throw new Error('API v3 密钥必须正好 32 字节');
  if (!notifyUrl.startsWith('https://')) throw new Error('支付回调必须使用 HTTPS');
  if (!/BEGIN (RSA )?PRIVATE KEY/.test(body.merchantKey || '')) throw new Error('商户私钥文件格式不正确');
  if (verifyMode === 'publicKey' && !/BEGIN PUBLIC KEY/.test(body.platformKey || '')) throw new Error('平台公钥文件格式不正确');
  if (verifyMode === 'certificate') {
    try { new crypto.X509Certificate(body.platformCert); } catch (error) { throw new Error('微信支付平台证书无法读取，请选择 PEM 格式的平台证书'); }
  }

  let merchantSerial;
  try {
    merchantSerial = new crypto.X509Certificate(body.merchantCert).serialNumber.replace(/:/g, '').toUpperCase();
  } catch (error) {
    throw new Error('商户 API 证书无法读取，请选择 PEM 格式的 apiclient_cert.pem');
  }

  fs.mkdirSync(SECRETS_DIR, { recursive: true, mode: 0o700 });
  fs.chmodSync(SECRETS_DIR, 0o700);
  const merchantKeyPath = path.join(SECRETS_DIR, 'apiclient_key.pem');
  const merchantCertPath = path.join(SECRETS_DIR, 'apiclient_cert.pem');
  const platformVerifyPath = path.join(SECRETS_DIR, verifyMode === 'publicKey' ? 'wechatpay_public_key.pem' : 'wechatpay_platform_cert.pem');
  writeSecure(merchantKeyPath, body.merchantKey);
  writeSecure(merchantCertPath, body.merchantCert);
  writeSecure(platformVerifyPath, verifyMode === 'publicKey' ? body.platformKey : body.platformCert);

  const env = [
    'NODE_ENV=production', `HOST=127.0.0.1`, 'PORT=8787',
    `ADMIN_USER=${adminUser}`, `ADMIN_PASSWORD=${adminPassword}`,
    `WX_APPID=${wxAppid}`, `WX_SECRET=${wxSecret}`,
    'FREE_TEST_COUNT=3', 'SHARE_REWARD_COUNT=3', 'SHARE_DAILY_LIMIT=3',
    'PAY_AMOUNT_FEN=500', 'PAY_BUY_COUNT=3', 'PAYMENT_MODE=wechat',
    `WECHAT_PAY_MCH_ID=${mchid}`, `WECHAT_PAY_SERIAL_NO=${merchantSerial}`,
    `WECHAT_PAY_PRIVATE_KEY_PATH=${merchantKeyPath}`, `WECHAT_PAY_API_V3_KEY=${apiV3Key}`,
    `WECHAT_PAY_NOTIFY_URL=${notifyUrl}`, 'WECHAT_PAY_DESCRIPTION=随申测积分测试次数',
    ...(verifyMode === 'publicKey'
      ? [`WECHAT_PAY_PLATFORM_KEY_ID=${platformKeyId}`, `WECHAT_PAY_PLATFORM_PUBLIC_KEY_PATH=${platformVerifyPath}`]
      : [`WECHAT_PAY_PLATFORM_CERT_PATH=${platformVerifyPath}`]),
    'WECHAT_PAY_SKIP_NOTIFY_VERIFY=false', ''
  ].join('\n');
  writeSecure(ENV_FILE, env);
  return { merchantSerial };
}

const server = http.createServer((req, res) => {
  if (req.method === 'GET' && req.url === '/') {
    res.writeHead(200, { 'content-type': 'text/html; charset=utf-8', 'cache-control': 'no-store' });
    res.end(page());
    return;
  }
  if (req.method === 'POST' && req.url === '/save') {
    let raw = '';
    req.on('data', chunk => {
      raw += chunk;
      if (raw.length > 2 * 1024 * 1024) req.destroy();
    });
    req.on('end', () => {
      try {
        const result = saveConfig(JSON.parse(raw));
        const html = page(`配置已安全保存。商户证书序列号：${result.merchantSerial}。现在可以关闭此页面并回到 Codex。`, true);
        res.writeHead(200, { 'content-type': 'application/json; charset=utf-8', 'cache-control': 'no-store' });
        res.end(JSON.stringify({ html }));
      } catch (error) {
        res.writeHead(400, { 'content-type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({ message: error.message || '保存失败' }));
      }
    });
    return;
  }
  res.writeHead(404).end();
});

server.listen(PORT, HOST, () => {
  console.log(`Local payment configuration: http://${HOST}:${PORT}`);
});
