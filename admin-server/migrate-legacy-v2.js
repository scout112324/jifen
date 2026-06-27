const crypto = require('crypto');
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const LEGACY_REVISION = '1ce153fff6ae2dea5894f1b7735b28ab183aea6f';
const LEGACY_CONFIG = '后端/lion/lion-admin/src/main/resources/application.yml';
const EXPECTED_APPID = 'wxc1249a69a977e112';
const EXPECTED_MCHID = '1675056844';
const ENV_FILE = path.join(__dirname, '.env');
const SECRETS_DIR = path.join(__dirname, 'secrets');
const ADMIN_PASSWORD_FILE = path.join(SECRETS_DIR, 'admin-password.txt');

function parseSimpleYaml(source) {
  const sections = {};
  let current = '';
  for (const line of source.split(/\r?\n/)) {
    const section = line.match(/^([A-Za-z0-9_-]+):\s*$/);
    if (section) {
      current = section[1];
      sections[current] ||= {};
      continue;
    }
    const entry = line.match(/^\s{2}([A-Za-z0-9_-]+):\s*(.*?)\s*$/);
    if (!current || !entry || entry[2] === '') continue;
    sections[current][entry[1]] = entry[2].replace(/^(['"])(.*)\1$/, '$2');
  }
  return sections;
}

function writeSecure(filePath, content) {
  const temp = `${filePath}.${process.pid}.tmp`;
  fs.writeFileSync(temp, content, { mode: 0o600 });
  fs.renameSync(temp, filePath);
  fs.chmodSync(filePath, 0o600);
}

function updateExistingEnvironment() {
  let content = fs.readFileSync(ENV_FILE, 'utf8');
  if (!/^WECHAT_PAY_API_VERSION=2$/m.test(content)) throw new Error('现有 .env 不是 API v2 配置，拒绝修改');
  if (!new RegExp(`^WX_APPID=${EXPECTED_APPID}$`, 'm').test(content)) throw new Error('现有 .env AppID 不匹配');
  if (!new RegExp(`^WECHAT_PAY_MCH_ID=${EXPECTED_MCHID}$`, 'm').test(content)) throw new Error('现有 .env 商户号不匹配');
  for (const [key, value] of [
    ['WECHAT_PAY_API_V2_SIGN_TYPE', 'HMAC-SHA256'],
    ['WECHAT_PAY_CLIENT_IP', '118.89.174.163']
  ]) {
    const pattern = new RegExp(`^${key}=.*$`, 'm');
    content = pattern.test(content) ? content.replace(pattern, `${key}=${value}`) : `${content.trimEnd()}\n${key}=${value}\n`;
  }
  writeSecure(ENV_FILE, content);
  console.log('Existing local API v2 environment updated without displaying secrets.');
}

function main() {
  if (fs.existsSync(ENV_FILE)) {
    if (process.argv.includes('--update')) return updateExistingEnvironment();
    throw new Error('admin-server/.env 已存在，拒绝覆盖；如需补齐非敏感项请使用 --update');
  }
  const source = execFileSync('git', ['show', `${LEGACY_REVISION}:${LEGACY_CONFIG}`], {
    cwd: path.resolve(__dirname, '..'), encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore']
  });
  const config = parseSimpleYaml(source);
  const appid = config.wxpay && config.wxpay.appId;
  const mchid = config.wxpay && config.wxpay.mchId;
  const apiV2Key = config.wxpay && config.wxpay.mchKey;
  const appSecret = config.wx && config.wx.appSecret;
  if (appid !== EXPECTED_APPID) throw new Error('旧配置 AppID 与当前小程序不一致');
  if (mchid !== EXPECTED_MCHID) throw new Error('旧配置商户号与已确认商户号不一致');
  if (!appSecret || appSecret.length < 16) throw new Error('旧配置缺少有效 AppSecret');
  if (!apiV2Key || apiV2Key.length !== 32) throw new Error('旧配置 API v2 密钥不是 32 位');

  fs.mkdirSync(SECRETS_DIR, { recursive: true, mode: 0o700 });
  fs.chmodSync(SECRETS_DIR, 0o700);
  const adminPassword = crypto.randomBytes(24).toString('base64url');
  writeSecure(ADMIN_PASSWORD_FILE, `${adminPassword}\n`);
  const env = [
    'NODE_ENV=production', 'HOST=127.0.0.1', 'PORT=8787',
    'ADMIN_USER=admin', `ADMIN_PASSWORD=${adminPassword}`,
    `WX_APPID=${appid}`, `WX_SECRET=${appSecret}`,
    'FREE_TEST_COUNT=3', 'SHARE_REWARD_COUNT=3', 'SHARE_DAILY_LIMIT=3',
    'PAY_AMOUNT_FEN=500', 'PAY_BUY_COUNT=3', 'PAYMENT_MODE=wechat',
    'WECHAT_PAY_API_VERSION=2', `WECHAT_PAY_MCH_ID=${mchid}`,
    `WECHAT_PAY_API_V2_KEY=${apiV2Key}`,
    'WECHAT_PAY_API_V2_SIGN_TYPE=HMAC-SHA256',
    'WECHAT_PAY_CLIENT_IP=118.89.174.163',
    'WECHAT_PAY_NOTIFY_URL=https://www.xsxxshw.com/mini-admin/api/mini/pay/notify',
    'WECHAT_PAY_DESCRIPTION=随申测积分测试次数', ''
  ].join('\n');
  writeSecure(ENV_FILE, env);
  console.log('Legacy API v2 configuration migrated locally.');
  console.log(`Environment: ${ENV_FILE}`);
  console.log(`Admin password: ${ADMIN_PASSWORD_FILE}`);
  console.log('No secret values were printed. Rotate the API v2 key after the first verified release.');
}

try {
  main();
} catch (error) {
  console.error(error.message || error);
  process.exitCode = 1;
}
