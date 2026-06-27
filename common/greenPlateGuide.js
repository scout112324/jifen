export const GREEN_GUIDE_SOURCES = [
  '上海市鼓励购买和使用新能源汽车实施办法（沪府办规〔2025〕21号，2026年1月1日至2026年12月31日施行）',
  '上海市经济信息化委关于2026年度上海市鼓励购买和使用新能源汽车实施办法相关操作流程的通知（沪经信车〔2025〕908号）',
  '一网通办—新能源汽车专用牌照申领一件事',
  'e起充小程序/网页版，以旧换新预申请入口',
  '机动车注册登记现行规则及上海公安交警车辆管理窗口要求'
];

export const GREEN_GUIDE_POLICY_SCOPE = [
  '上海市',
  '2026年度口径',
  '新能源专用牌照初筛',
  '非最终审批'
];

export const GREEN_GUIDE_QUESTIONS = [
  {
    id: 'applicantProfile',
    title: '申请人或购车主体属于哪一类？',
    tips: '先看主体身份。个人户和公司户是两套条件，家人名义也必须由家人本人满足条件。',
    options: [
      { label: '上海户籍个人、驻沪现役军人或现役武警', value: 'local_or_military' },
      { label: '外地人：有上海居住证，48个月内上海社保或个税累计满36个月', value: 'nonlocal_residence36' },
      { label: '外地人：有上海居住证，积分120分，近6个月连续上海社保或个税', value: 'nonlocal_points6' },
      { label: '港澳台、华侨或外籍人员：近6个月连续上海社保或个税', value: 'hmt_overseas_ok' },
      { label: '条件还不够：无居住证、社保/个税不足、学生、自由职业、退休或无业', value: 'personal_not_ready' },
      { label: '公司/单位名义购买并登记', value: 'company_only' },
      { label: '想用家人名义，或还没确定主体', value: 'family_unknown' }
    ]
  },
  {
    id: 'personalCompliance',
    title: '个人户的驾驶证、交通违法和信用是否正常？',
    tips: '只走公司户时，可选最后一项。',
    options: [
      { label: '正常：有效驾驶证，近1年违法少于5次且累计记分未满12分，信用和材料真实', value: 'ok' },
      { label: '接近限制线，或不确定是否影响', value: 'near_limit' },
      { label: '不正常：无证、超分、暂扣、吊销、停止使用，或近1年违法5次及以上/累计12分', value: 'traffic_bad' },
      { label: '存在严重失信、虚假材料或骗取额度风险', value: 'credit_bad' },
      { label: '只走公司户，个人条件不作为主判断', value: 'company_only' }
    ]
  },
  {
    id: 'currentVehicle',
    title: '名下现在有什么上海车或额度？',
    tips: '普通新增通常要求个人名下没有上海绿牌车、沪牌额度证明和沪牌油车。',
    options: [
      { label: '没有上海绿牌车、沪牌额度证明或沪牌油车', value: 'none' },
      { label: '只有沪C、外牌车或摩托车', value: 'huc_or_outer' },
      { label: '已有上海绿牌车、沪牌油车或额度证明，且不准备处理', value: 'has_relevant_no_dispose' },
      { label: '符合以旧换新：愿意转让或报废名下新能源车后买纯电新车', value: 'trade_in' },
      { label: '不确定名下车辆或额度情况', value: 'unclear' }
    ]
  },
  {
    id: 'vehicleScenario',
    title: '这次买车和用途是哪种情况？',
    options: [
      { label: '个人非营运：纯电动或燃料电池新车', value: 'personal_new_nev' },
      { label: '单位非营运：纯电动或燃料电池新车', value: 'company_new_nev' },
      { label: '二手车或外地车转入：纯电动或燃料电池车', value: 'used_or_transfer_nev' },
      { label: '营运用途：网约车、租赁、货运、客运等', value: 'operating' },
      { label: '插混、增程、油车、普通混动，或车型还不确定', value: 'not_supported_vehicle' },
      { label: '公司买车，但实际长期给个人家庭使用', value: 'company_for_personal' }
    ]
  },
  {
    id: 'companyVehicleSource',
    title: '公司户车辆来源和一手价格稳吗？',
    tips: '只走个人户时，可选第一项。公司户要区分上海车和外地车，外地车通常需先提档转入上海。',
    options: [
      { label: '不走公司户，或还没考虑公司户', value: 'not_company' },
      { label: '上海一手新车，4S店一手价格高于10万元', value: 'sh_new_over10' },
      { label: '上海二手车，原4S店一手价格高于10万元', value: 'sh_used_over10' },
      { label: '外地车，已确认可提档转入上海，原4S店一手价格高于10万元', value: 'outer_transfer_ready_over10' },
      { label: '外地车，还没办理或确认提档转入上海', value: 'outer_transfer_pending' },
      { label: '4S店一手价格不满10万元或说不清', value: 'price_low_or_unclear' }
    ]
  },
  {
    id: 'readiness',
    title: '销售、发票和登记主体确认了吗？',
    tips: '签合同和付款前，最好先确认车型可办、销售能配合、申请人和开票/登记主体一致。',
    options: [
      { label: '已确认：车型可办，销售能配合，合同/发票/登记主体一致', value: 'ready_all' },
      { label: '车型、销售配合或充电补能方案还没确认', value: 'unclear' },
      { label: '合同、发票、额度申请人和车辆登记主体可能不一致', value: 'subject_unclear' },
      { label: '销售方明确不能配合上海车型登记或确认凭证', value: 'no_dealer_support' }
    ]
  },
  {
    id: 'companyBackup',
    title: '如果个人户不满足，有真实公司户备选吗？',
    tips: '公司户必须是真实单位购车、真实单位非营运用途，不建议借壳代持。',
    options: [
      { label: '没有，或不需要公司户备选', value: 'no_company' },
      { label: '有真实上海公司/单位，信用正常，社保人数或连续纳税达标，车辆用于单位', value: 'company_met' },
      { label: '有上海公司，但员工少、纳税不连续或条件不确定', value: 'company_not_met' },
      { label: '亲友公司可能帮忙，但车辆实际给个人家庭使用', value: 'borrow_company' },
      { label: '公司是否能配合还不确定', value: 'unclear' }
    ]
  }
];

export function evaluateGreenPlateGuide(answers) {
  const selected = getSelected(answers);
  const common = evaluateCommon(selected);
  const personal = evaluatePersonal(selected);
  const company = evaluateCompany(selected, personal.ok);

  let statusTag = 'danger';
  let status = '暂不建议直接办理';
  let recommendedPath = '先补齐硬性条件';

  if (selected.vehicleScenario === 'operating') {
    statusTag = 'warning';
    status = '营运用途需走专用营运规则';
    recommendedPath = '先核验营运资质和专用营运额度';
  } else if (common.blockers.length) {
    status = '暂不符合普通绿牌路径';
    recommendedPath = '先处理车辆、用途或主体一致性问题';
  } else if (personal.ok && selected.vehicleScenario === 'used_or_transfer_nev') {
    statusTag = 'warning';
    status = '个人条件初步可用，车辆需单独预审';
    recommendedPath = '二手车/外地车转入预审路径';
  } else if (personal.ok || company.ok) {
    statusTag = 'success';
    status = personal.ok ? '个人户可优先推进' : '公司户可优先预审';
    recommendedPath = personal.ok ? personal.path : '真实公司/单位户非营运路径';
  } else if (personal.near || company.near) {
    statusTag = 'warning';
    status = '接近条件，需要先核验短板';
    recommendedPath = personal.near ? '先核验个人户短板' : '公司户预审路径';
  }

  const blockers = unique(common.blockers.concat(personal.blockers, company.blockers)).slice(0, 5);
  const warnings = unique(common.warnings.concat(personal.warnings, company.warnings)).slice(0, 5);

  return {
    status,
    statusTag,
    recommendedPath,
    policyScope: GREEN_GUIDE_POLICY_SCOPE,
    consultActions: buildConsultActions(selected, company),
    scenario: buildScenario(selected),
    blockers,
    warnings,
    nextSteps: buildNextSteps(selected, common, personal, company, statusTag),
    sourceTips: [
      '正式办理前，以一网通办/随申办、上海市经济信息化委、上海市交通委和公安车管部门审核为准。',
      '不要用借名、代持、挂靠公司或虚假材料规避条件。'
    ]
  };
}

function buildConsultActions(selected, company) {
  const actions = [];

  if (selected.vehicleScenario === 'used_or_transfer_nev') {
    actions.push({
      type: 'outerTransfer',
      title: '咨询二手/转入'
    });
  }

  const hasCompanyNeed = selected.applicantProfile === 'company_only'
    || selected.vehicleScenario === 'company_new_nev'
    || ['company_met', 'company_not_met', 'unclear'].includes(selected.companyBackup)
    || company.ok
    || company.near;

  if (hasCompanyNeed) {
    actions.push({
      type: 'companyPlate',
      title: '咨询公司户'
    });
  }

  return uniqueByType(actions);
}

function getSelected(answers) {
  return GREEN_GUIDE_QUESTIONS.reduce((result, question, index) => {
    const option = question.options[answers[index]];
    result[question.id] = option ? option.value : '';
    result[`${question.id}Label`] = option ? option.label : '';
    return result;
  }, {});
}

function evaluateCommon(selected) {
  const blockers = [];
  const warnings = [];

  if (selected.vehicleScenario === 'not_supported_vehicle') {
    blockers.push('2026年度普通免费专用牌照额度主要适用于纯电动汽车和燃料电池汽车，插混、增程、油车或普通混动通常不能走该路径。');
  }

  if (selected.vehicleScenario === 'company_for_personal') {
    blockers.push('公司名义购车但个人家庭长期使用，容易被认定为代持或用途不实。');
  }

  if (selected.readiness === 'subject_unclear') {
    blockers.push('合同、发票、额度申请人和车辆登记主体不一致，会导致办理风险。');
  }

  if (selected.readiness === 'no_dealer_support') {
    blockers.push('销售方不能配合上海车型登记或确认凭证，后续流程无法推进。');
  }

  if (selected.readiness === 'unclear') {
    warnings.push('车型登记、销售配合、主体一致或充电补能方案尚未完全确认，签约前要先核实。');
  }

  if (selected.vehicleScenario === 'used_or_transfer_nev') {
    warnings.push('二手车或外地车转入需额外核验交易、权属转移、动力电池溯源和车辆转入条件。');
  }

  if (selected.vehicleScenario === 'operating') {
    warnings.push('营运车辆不按普通个人/单位非营运绿牌流程直接办理。');
  }

  return { blockers, warnings };
}

function evaluatePersonal(selected) {
  const blockers = [];
  const warnings = [];
  const profileOk = ['local_or_military', 'nonlocal_residence36', 'nonlocal_points6', 'hmt_overseas_ok'].includes(selected.applicantProfile);
  const profileNear = ['personal_not_ready', 'family_unknown'].includes(selected.applicantProfile);
  const noPersonal = selected.applicantProfile === 'company_only' || selected.vehicleScenario === 'company_new_nev';
  const personalScenario = ['personal_new_nev', 'used_or_transfer_nev'].includes(selected.vehicleScenario);

  if (!noPersonal && selected.applicantProfile === 'personal_not_ready') {
    blockers.push('个人户身份或社保/个税条件暂不满足。');
  }

  if (!noPersonal && selected.applicantProfile === 'family_unknown') {
    warnings.push('家人名义只有在家人本人满足条件，且合同、发票、额度申请和车辆登记均为家人本人时才稳。');
  }

  if (!noPersonal && selected.personalCompliance === 'traffic_bad') {
    blockers.push('个人驾驶证状态或近1年交通违法/记分触发限制。');
  }

  if (!noPersonal && selected.personalCompliance === 'credit_bad') {
    blockers.push('个人信用、材料真实性或骗取额度风险会影响个人户申请。');
  }

  if (!noPersonal && selected.personalCompliance === 'near_limit') {
    warnings.push('交通违法或记分接近限制线，申请前要先通过交管渠道核验。');
  }

  const quota = noPersonal
    ? { ok: false, near: false, tradeIn: false, blockers: [], warnings: [] }
    : evaluateVehicleQuota(selected);

  blockers.push(...quota.blockers);
  warnings.push(...quota.warnings);

  const ok = personalScenario
    && !noPersonal
    && profileOk
    && selected.personalCompliance === 'ok'
    && quota.ok
    && !blockers.length;
  const near = !ok && !blockers.length && (profileNear || quota.near);

  return {
    ok,
    near,
    path: quota.tradeIn ? '个人户以旧换新路径' : '个人户普通新增路径',
    blockers,
    warnings
  };
}

function evaluateVehicleQuota(selected) {
  const blockers = [];
  const warnings = [];
  let ok = false;
  let near = false;
  let tradeIn = false;

  if (['none', 'huc_or_outer'].includes(selected.currentVehicle)) {
    ok = true;
  }

  if (selected.currentVehicle === 'huc_or_outer') {
    warnings.push('沪C、外牌或摩托车一般不等同于上海非营业性客车额度，但仍建议核验名下车辆和额度。');
  }

  if (selected.currentVehicle === 'has_relevant_no_dispose') {
    blockers.push('名下已有上海新能源车、沪牌车或额度证明且不处理，普通新增个人绿牌通常不符合。');
  }

  if (selected.currentVehicle === 'trade_in') {
    ok = true;
    tradeIn = true;
    warnings.push('以旧换新通常需先转让或报废名下新能源车，再购买纯电新车。');
  }

  if (selected.currentVehicle === 'unclear') {
    near = true;
    warnings.push('名下上海车辆和额度情况不清楚，需要先通过官方入口核验。');
  }

  return { ok, near, tradeIn, blockers, warnings };
}

function evaluateCompany(selected, personalOk) {
  const blockers = [];
  const warnings = [];
  const companyScenario = selected.applicantProfile === 'company_only' || selected.vehicleScenario === 'company_new_nev';
  const companyBackupSelected = ['company_met', 'company_not_met', 'borrow_company', 'unclear'].includes(selected.companyBackup);
  const companyNeeded = companyScenario || companyBackupSelected;
  const companyUseOk = selected.vehicleScenario === 'company_new_nev';
  const companyVehicleOk = ['sh_new_over10', 'sh_used_over10', 'outer_transfer_ready_over10'].includes(selected.companyVehicleSource);

  if (selected.companyBackup === 'borrow_company') {
    blockers.push('亲友公司帮忙但车辆实际给个人家庭使用，属于高风险代持。');
  }

  if (companyNeeded && companyScenario && selected.companyVehicleSource === 'not_company') {
    warnings.push('走公司户时，需要补充确认车辆是上海车还是外地车，以及该车4S店首次销售价格。');
  }

  if (companyNeeded && selected.companyVehicleSource === 'outer_transfer_pending') {
    blockers.push('公司户使用外地车时，需要先确认提档并转入上海，完成转入后再按上海车辆上牌流程推进。');
  }

  if (companyNeeded && selected.companyVehicleSource === 'outer_transfer_ready_over10') {
    warnings.push('外地车即使公司户条件满足，也要先完成提档转入上海，再进入上海上牌流程。');
  }

  if (companyNeeded && selected.companyVehicleSource === 'price_low_or_unclear') {
    warnings.push('公司户无论一手车或二手车，都建议核验该车从4S店首次销售的一手价格，实务上最好高于10万元。');
  }

  if (companyNeeded && selected.companyBackup === 'company_met' && !companyUseOk) {
    blockers.push('公司户要求车辆真实用于单位非营运用途，当前用途不是单位非营运时不稳。');
  }

  if (selected.companyBackup === 'company_not_met') {
    warnings.push('公司户需要上海登记、信用正常，并满足社保人数或连续纳税等条件。');
  }

  if (selected.companyBackup === 'unclear') {
    warnings.push('公司是否愿意作为购车人、发票抬头和车辆登记主体尚未确认。');
  }

  if (companyNeeded && selected.companyBackup === 'no_company' && !personalOk) {
    blockers.push('个人户不满足时，如果没有真实可用的上海公司或单位，短期没有公司户备选。');
  }

  return {
    ok: companyScenario && selected.companyBackup === 'company_met' && companyUseOk && companyVehicleOk && !blockers.length,
    near: (
      ['company_not_met', 'unclear'].includes(selected.companyBackup)
      || (companyScenario && !companyVehicleOk)
    ) && !blockers.length,
    blockers,
    warnings
  };
}

function buildScenario(selected) {
  return [
    `主体：${selected.applicantProfileLabel || '未选择'}`,
    `车辆/用途：${selected.vehicleScenarioLabel || '未选择'}`,
    `名下车辆额度：${selected.currentVehicleLabel || '未选择'}`,
    `公司户车辆：${selected.companyVehicleSourceLabel || '未选择'}`,
    `销售与登记：${selected.readinessLabel || '未选择'}`
  ];
}

function buildNextSteps(selected, common, personal, company, statusTag) {
  if (selected.vehicleScenario === 'operating') {
    return [
      '先确认营运资质和行业准入要求。',
      '按交通运输管理部门的专用营运额度规则办理。',
      '不要按普通个人/单位非营运流程直接提交。'
    ];
  }

  if (statusTag === 'success') {
    const steps = [
      '先在一网通办/随申办做购车资格查询。',
      '让销售方确认车型登记和确认凭证申请流程。',
      '开票、额度申请和车辆登记主体保持一致。'
    ];

    if (personal.path === '个人户以旧换新路径') {
      steps.splice(1, 0, '先通过 e起充 小程序或网页版提交以旧换新预申请。');
    }

    if (company.ok) {
      steps.splice(1, 0, '公司户先准备单位登记、信用、社保人数或连续纳税材料。');
      steps.splice(2, 0, '核验车辆来源，并保留4S店首次销售价格凭证，建议高于10万元。');
    }

    if (company.ok && selected.companyVehicleSource === 'outer_transfer_ready_over10') {
      steps.splice(2, 0, '外地车先完成提档转入上海，再按公司户上牌登记推进。');
    }

    return steps;
  }

  if (common.blockers.length || personal.blockers.length || company.blockers.length) {
    return [
      '先处理上方硬性问题，再签不可退合同或支付大额定金。',
      '个人户不满足时，只考虑真实公司户、家人本人名义或以旧换新等合规路径。',
      '无法确认时，先做官方资格查询或窗口预审。'
    ];
  }

  return [
    '先把不确定项查清：身份、驾驶证/交通、名下车辆额度、车型登记和主体一致性。',
    '条件接近时，不建议先付款后补材料。',
    '确认路径后再进入合同、开票和上牌流程。'
  ];
}

function unique(list) {
  return list.filter((item, index) => item && list.indexOf(item) === index);
}

function uniqueByType(list) {
  return list.filter((item, index) => item && list.findIndex(action => action.type === item.type) === index);
}
