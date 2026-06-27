import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';

const source = readFileSync(new URL('../common/greenPlateGuide.js', import.meta.url), 'utf8');
const moduleUrl = `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`;
const { GREEN_GUIDE_QUESTIONS, evaluateGreenPlateGuide } = await import(moduleUrl);

const defaults = {
  applicantProfile: 'local_or_military',
  personalCompliance: 'ok',
  currentVehicle: 'none',
  vehicleScenario: 'personal_new_nev',
  companyVehicleSource: 'not_company',
  readiness: 'ready_all',
  companyBackup: 'no_company'
};

function answers(overrides = {}) {
  const values = { ...defaults, ...overrides };
  return GREEN_GUIDE_QUESTIONS.reduce((result, question, index) => {
    const value = values[question.id];
    const optionIndex = question.options.findIndex(option => option.value === value);
    assert.notEqual(optionIndex, -1, `missing option ${question.id}=${value}`);
    result[index] = optionIndex;
    return result;
  }, {});
}

function expectText(list, text, name) {
  assert(
    list.some(item => item.includes(text)),
    `${name} should include "${text}", actual: ${JSON.stringify(list)}`
  );
}

const cases = [
  {
    name: '上海户籍个人纯电新增',
    answers: answers(),
    statusTag: 'success',
    path: '个人户普通新增路径'
  },
  {
    name: '个人条件不足',
    answers: answers({ applicantProfile: 'personal_not_ready' }),
    statusTag: 'danger',
    blocker: '个人户身份或社保/个税条件暂不满足'
  },
  {
    name: '交通违法或记分触发限制',
    answers: answers({ personalCompliance: 'traffic_bad' }),
    statusTag: 'danger',
    blocker: '交通违法/记分触发限制'
  },
  {
    name: '名下已有上海额度且不处理',
    answers: answers({ currentVehicle: 'has_relevant_no_dispose' }),
    statusTag: 'danger',
    blocker: '普通新增个人绿牌通常不符合'
  },
  {
    name: '个人以旧换新',
    answers: answers({ currentVehicle: 'trade_in' }),
    statusTag: 'success',
    path: '个人户以旧换新路径',
    warning: '以旧换新'
  },
  {
    name: '公司户上海一手新车',
    answers: answers({
      applicantProfile: 'company_only',
      personalCompliance: 'company_only',
      vehicleScenario: 'company_new_nev',
      companyVehicleSource: 'sh_new_over10',
      companyBackup: 'company_met'
    }),
    statusTag: 'success',
    path: '真实公司/单位户非营运路径'
  },
  {
    name: '公司户外地车未提档',
    answers: answers({
      applicantProfile: 'company_only',
      personalCompliance: 'company_only',
      vehicleScenario: 'company_new_nev',
      companyVehicleSource: 'outer_transfer_pending',
      companyBackup: 'company_met'
    }),
    statusTag: 'danger',
    blocker: '提档并转入上海'
  },
  {
    name: '公司户外地车已确认转入',
    answers: answers({
      applicantProfile: 'company_only',
      personalCompliance: 'company_only',
      vehicleScenario: 'company_new_nev',
      companyVehicleSource: 'outer_transfer_ready_over10',
      companyBackup: 'company_met'
    }),
    statusTag: 'success',
    warning: '提档转入上海'
  },
  {
    name: '公司户一手价格不清楚',
    answers: answers({
      applicantProfile: 'company_only',
      personalCompliance: 'company_only',
      vehicleScenario: 'company_new_nev',
      companyVehicleSource: 'price_low_or_unclear',
      companyBackup: 'company_met'
    }),
    statusTag: 'warning',
    warning: '最好高于10万元'
  },
  {
    name: '公司名义个人长期使用',
    answers: answers({
      vehicleScenario: 'company_for_personal',
      companyVehicleSource: 'sh_new_over10',
      companyBackup: 'borrow_company'
    }),
    statusTag: 'danger',
    blocker: '代持'
  },
  {
    name: '插混增程不能走普通免费专用牌照',
    answers: answers({ vehicleScenario: 'not_supported_vehicle' }),
    statusTag: 'danger',
    blocker: '插混'
  },
  {
    name: '二手车或外地车转入个人预审',
    answers: answers({ vehicleScenario: 'used_or_transfer_nev' }),
    statusTag: 'warning',
    path: '二手车/外地车转入预审路径',
    warning: '二手车或外地车转入'
  }
];

assert.equal(GREEN_GUIDE_QUESTIONS.length, 7, 'green guide should stay concise at 7 questions');

for (const item of cases) {
  const result = evaluateGreenPlateGuide(item.answers);
  assert.equal(result.statusTag, item.statusTag, item.name);
  if (item.path) {
    assert.equal(result.recommendedPath, item.path, item.name);
  }
  if (item.blocker) {
    expectText(result.blockers, item.blocker, item.name);
  }
  if (item.warning) {
    expectText(result.warnings, item.warning, item.name);
  }
  assert(Array.isArray(result.policyScope) && result.policyScope.length >= 3, `${item.name} should show policy scope`);
  assert(result.nextSteps.length <= 6, `${item.name} should keep next steps concise`);
}

console.log(`绿牌指引自检通过：${cases.length} 个典型场景`);
