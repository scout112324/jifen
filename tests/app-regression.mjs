import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = new URL('..', import.meta.url);
const rootPath = fileURLToPath(root);

function read(path) {
  return readFileSync(new URL(path, root), 'utf8');
}

async function importSource(path) {
  const code = read(path);
  return import(`data:text/javascript;base64,${Buffer.from(code).toString('base64')}`);
}

const pagesJson = JSON.parse(read('pages.json'));
const pagePaths = pagesJson.pages.map(page => page.path);
const requiredPages = [
  'pages/home/index',
  'pages/greenGuide/index',
  'pages/greenGuide/quiz',
  'pages/points/index',
  'pages/points/quiz'
];

for (const page of requiredPages) {
  assert(pagePaths.includes(page), `pages.json should include ${page}`);
  assert(existsSync(join(rootPath, `${page}.vue`)), `${page}.vue should exist`);
}

const settlement = await importSource('common/settlementAssessment.js');
assert.equal(settlement.ASSESSMENT_TYPES.length, 4, 'points module should expose four assessment types');

for (const type of settlement.ASSESSMENT_TYPES) {
  const config = settlement.getAssessmentConfig(type.key);
  assert(config, `${type.key} should have a config`);
  assert(config.questions.length >= 6, `${type.key} should have enough questions`);

  const firstAnswers = {};
  const lastAnswers = {};
  config.questions.forEach((question, index) => {
    assert(question.title, `${type.key} question ${index + 1} should have a title`);
    assert(question.options.length >= 2, `${type.key} question ${index + 1} should have at least two options`);
    firstAnswers[index] = 0;
    lastAnswers[index] = question.options.length - 1;
  });

  for (const answers of [firstAnswers, lastAnswers]) {
    const result = settlement.evaluateAssessment(type.key, answers);
    assert(['success', 'warning', 'danger', 'unknown'].includes(result.statusTag), `${type.key} should return a known status`);
    assert(result.status, `${type.key} should return status text`);
    assert(result.reasons.length > 0, `${type.key} should return reasons`);
    assert(result.suggestions.length > 0, `${type.key} should return suggestions`);
  }
}

const green = await importSource('common/greenPlateGuide.js');
assert.equal(green.GREEN_GUIDE_QUESTIONS.length, 7, 'green guide should stay concise at 7 questions');
assert(existsSync(join(rootPath, 'static/home-shanghai-skyline.jpg')), 'home skyline jpg should exist');

const frontendFiles = [
  'pages/home/index.vue',
  'pages/greenGuide/index.vue',
  'pages/greenGuide/quiz.vue',
  'pages/points/index.vue',
  'pages/points/quiz.vue'
];

for (const file of frontendFiles) {
  const content = read(file);
  const badLetterSpacing = Array.from(content.matchAll(/letter-spacing:\s*([^;]+);/g))
    .map(match => match[1].trim())
    .filter(value => value !== '0');
  assert.equal(badLetterSpacing.length, 0, `${file} should keep letter-spacing at 0`);
}

const shareContentSource = read('common/shareContent.js');
assert(shareContentSource.includes("const SHARE_PATH = '/pages/home/index';"), 'share card should consistently lead back to the home entry');
assert(shareContentSource.includes('const SHARE_IMAGE_URL = \'/static/home-shanghai-skyline.jpg\';'), 'share card should use the configured home cover image');
assert(read('pages/home/index.vue').includes('src="/static/home-shanghai-skyline.jpg"'), 'home page should use compressed jpg skyline');
assert(read('pages/home/index.vue').includes('mode="scaleToFill"'), 'home skyline should use explicit fixed-ratio rendering');
assert(read('pages/home/index.vue').includes('height: 455rpx;'), 'home skyline should keep a fixed aspect-ratio height');
assert(!/height:\s*100vh;[\s\S]{0,160}overflow:\s*hidden;/.test(read('pages/home/index.vue')), 'home page should not lock the whole viewport');

const miniApiSource = read('common/miniApi.js');
assert(miniApiSource.includes('process.env.NODE_ENV'), 'mini API base URL should distinguish dev and production');
assert(miniApiSource.includes('http://127.0.0.1:8787'), 'dev mini API should default to the local backend for front/back testing');
assert(miniApiSource.includes('isAllowedApiBaseUrl'), 'mini API should validate saved override URLs');
assert(miniApiSource.includes('isLocalApiBaseUrl'), 'mini API should allow localhost override for front/back local testing');
assert(miniApiSource.includes('getOfferSummary'), 'mini API should expose shared quota offer copy helpers');
assert(miniApiSource.includes('getPaymentMismatchMessage'), 'mini API should detect backend payment config mismatches before charging');
assert(miniApiSource.includes('legacyClaimMode: true'), 'mini API should fall back to the legacy share-claim flow when old backends do not expose share/start');
assert.equal(JSON.parse(read('manifest.json'))['mp-weixin'].setting.urlCheck, false, 'dev mp-weixin config should disable URL checks for local front/back testing');

const shareRewardSource = read('common/shareReward.js');
assert(shareRewardSource.includes('watch:'), 'share reward mixin should prepare the reward intent before native share opens');
assert(shareRewardSource.includes('showQuotaModal(visible)'), 'share reward intent should be prepared when the no-quota modal appears');
assert(shareRewardSource.includes('legacyClaimMode'), 'share reward mixin should support legacy backends that only expose share/claim');

console.log('小程序全局自检通过：页面、题型、分享路径、基础视觉规则正常');
