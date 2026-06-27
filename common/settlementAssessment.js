export const DISCLAIMER_TEXT = '本自测仅用于信息参考，不构成法律意见、行政承诺或最终审批结果。政策会动态调整，最终资格、材料清单和办理结果以当前生效政策及主管部门审核为准。请在正式申报前，通过上海市人民政府、一网通办及对应主管部门公开渠道再次核验。';

export const POLICY_SOURCES = [
  '上海市居住证积分管理办法（沪府规〔2022〕21号，2023年1月1日至2027年12月31日施行，上海市居住证积分管理信息系统公开文本）',
  '上海市居住证积分管理办法实施细则及政策解读（上海市人力资源和社会保障局公共服务平台）',
  '留学回国人员、居转户、人才引进落户现行有效办法及一网通办公开办事指南',
  '上海市人民政府、上海市人力资源和社会保障局、上海市人才工作局等主管部门公开渠道'
];

export const ASSESSMENT_TYPES = [
  {
    key: 'residencePoints',
    title: '居住证积分自测',
    desc: '贴近上海官方模拟打分结构，快速核算120分核心项',
    guide: {
      basis: '适用于在上海工作、居住，持有《上海市居住证》，并参加上海职工社会保险的境内来沪人员。积分达到标准分值后，可按规定享受相应公共服务待遇。',
      core: [
        '标准分值为120分。',
        '基础指标包括年龄、教育背景、专业技术职称和技能等级、在沪工作及缴纳职工社保年限。',
        '教育背景和职称技能通常择一取高，不重复计算。',
        '申请当月一般应处于在沪就业和缴纳职工社保状态，过去12个月内累计正常缴纳社保满6个月，不含补缴。'
      ],
      material: [
        '有效期内《上海市居住证》',
        '劳动或聘用合同',
        '学历学位、职称、职业资格或技能等级证书',
        '社保、个税、单位营业执照等可核验材料',
        '无违法犯罪记录承诺及与积分指标对应的证明材料'
      ],
      fastTrack: [
        '如确有子女中高考、入学、医保等紧急公共服务事项，可尝试由单位提交盖章的加急申请书，是否加急以受理部门审核为准。',
        '加急申请书建议写清申请人、居住证号、急需办理事项、截止日期、证明材料和单位联系人。',
        '提交后可通过单位经办人、区人才服务中心公开电话或12345咨询进度，但不能承诺固定天数办结。'
      ],
      timeline: [
        '前期核分与材料准备：通常1-3天，重点确认居住证、120分和材料真实性。',
        '单位一网通办或法人一证通填报：通常1-2天，由公司经办人发起。',
        '网上提交和线下递交材料：通常2-3天，材料齐全可以减少来回补正。',
        '档案核查和材料审核：常见约10-15个工作日，实际以窗口和档案调取进度为准。',
        '通过后可在随申办或系统查询并下载打印积分通知书。'
      ],
      risks: [
        '补缴社保、社保基数和个税不匹配、社保单位和合同单位不一致，可能不作为积分依据。',
        '3年内虚假材料、5年内行政拘留或一般刑事犯罪会扣分。',
        '严重刑事犯罪记录属于一票否决风险。',
        '不要相信或宣传非官方高价承诺、非公开操作方式等说法。'
      ]
    }
  },
  {
    key: 'overseasGraduate',
    title: '留学生落户自测',
    desc: '核验留服认证、回国时间、合同、社保个税和单位条件',
    guide: {
      basis: '适用于获得国（境）外学历学位并来沪工作的留学回国人员，通常由符合条件的上海用人单位发起申请。',
      core: [
        '境外学历学位一般需取得教育部留服认证。',
        '通常要求回国后2年内来上海并持续在上海工作。',
        '劳动或聘用合同一般要求有效期2年及以上，网上受理时剩余期限满足要求，试用期结束后再申报更稳。',
        '根据学历和院校等情况，常见路径为连续6个月1倍社保或连续12个月1.5倍社保，也存在部分激励或直接申办情形。'
      ],
      material: [
        '国外学历学位认证书、成绩单、护照签证和出入境记录',
        '劳动或聘用合同',
        '社保和个税匹配记录',
        '单位营业执照或登记证明、申请表和人事档案核实材料',
        '创业路径还需验资、股权、员工社保、专利或成果材料'
      ],
      risks: [
        '未正常缴纳社保、补缴、第三方代缴、单位不一致通常不被认可。',
        '社保基数与个税不能合理对应，会显著影响申报。',
        '派遣人员原则上不属于常规申办范围。'
      ]
    }
  },
  {
    key: 'residenceToHukou',
    title: '居转户自测',
    desc: '评估7年主通道、职称、高基数和重点区域路径',
    guide: {
      basis: '适用于在上海行政区域内注册的用人单位工作，并持有《上海市居住证》的境内人员。一般由用人单位通过一网通办提交申请。',
      core: [
        '主通道通常要求持有居住证满7年、持证期间按规定参加上海职工社保满7年、依法缴纳个税。',
        '一般还需中级及以上专业技术职务或技师以上职业资格，且专业、工种与岗位对应。',
        '最近4年累计36个月及申报当月达到2倍以上社保基数，常用于评估不受职称条件限制的路径。',
        '5年缩短、重点区域、远郊岗位等属于特殊通道，不能只凭“高基数”直接认定，需按当前主管部门口径核验。'
      ],
      material: [
        '居住证持证和签注记录',
        '社保、个税、劳动合同、岗位和收入证明',
        '中级/高级职称、技师/高级技师证书及聘任材料',
        '单位申报材料、岗位说明和一网通办申请材料',
        '落户地址、婚姻、子女随迁等家庭关系材料'
      ],
      risks: [
        '居住证、社保或个税年限断档会影响累计认定。',
        '职称或职业资格与岗位不对应，可能无法作为关键条件。',
        '补缴、挂靠、第三方代缴、社税不匹配会显著增加审核风险。'
      ]
    }
  },
  {
    key: 'directSettlement',
    title: '人才引进落户自测',
    desc: '判断人才引进、重点机构、高技能和创新创业路径',
    guide: {
      basis: '适用于上海重点产业、重点区域、基础研究领域等需要引进的国内优秀人才，通常由符合条件的用人单位提交人才引进申请。',
      core: [
        '常见方向包括高层次人才、重点机构紧缺急需人才、高技能人才、市场化创新创业人才、专门人才和其他特殊人才。',
        '用人单位应在上海注册、正常经营、依法纳税，并具备提交申请的条件。',
        '申请人工作地点一般应在上海，社保个税应依法缴纳并与劳动关系合理对应。',
        '人才价值需要有可核验材料支撑，例如学历职称、岗位职责、项目业绩、获奖、专利、融资、纳税或市场成果。'
      ],
      material: [
        '上海市引进人才申办本市常住户口申请表',
        '身份证、户口簿、学历学位、职称或职业资格材料',
        '社保和个税材料、劳动合同、岗位说明',
        '与申请条件相对应的成果、奖励、项目、融资、纳税或推荐材料',
        '落户地址、个人承诺和单位审核材料'
      ],
      risks: [
        '单位不具备申报资质或不愿配合，会直接阻断流程。',
        '岗位、证书、收入和成果无法相互解释，会削弱人才引进说服力。',
        '弄虚作假、严重失信或违法犯罪风险会影响申请资格。'
      ]
    }
  }
];

const COMMON_COMPLIANCE_SUGGESTIONS = [
  '先核对社保、个税、劳动合同、学历学位、职称或技能证书是否能被系统或主管部门核验。',
  '将材料按时间线整理：入职、合同、社保、个税、居住证签注、学历或证书取得时间要能相互对应。',
  '正式申报前，让单位经办人用一网通办或主管部门公开系统再次核验最新口径。'
];

const QUESTION_BANK = {
  residencePoints: {
    title: '居住证积分自测',
    scoreMode: 'points',
    passLine: 120,
    warnLine: 95,
    scoreLabel: '预估积分',
    questions: [
      {
        id: 'permitAndEmployment',
        title: '您是否持有有效《上海市居住证》，且当前在上海就业并正常缴纳职工社保？',
        tips: '官方模拟打分前通常先确认居住证、就业和社保基础状态。',
        options: [
          { label: '是，居住证有效，当前社保正常', score: 0, suggestion: '继续按官方积分指标核算分值。' },
          { label: '居住证有效，但当前离职或社保中断', score: 0, blocker: true, reason: '当前就业或社保状态可能不满足积分申请基础条件。', suggestion: '先恢复上海就业和职工社保，再启动积分申请。' },
          { label: '没有居住证，或居住证已失效', score: 0, blocker: true, reason: '未持有效《上海市居住证》通常无法进入积分申请流程。', suggestion: '先办理或续签居住证。' }
        ]
      },
      {
        id: 'socialSixMonths',
        title: '过去12个月内，上海职工社保正常缴纳是否累计满6个月？',
        tips: '不含补缴；这是进入积分申请时经常先核验的基础项。',
        options: [
          { label: '已满6个月，且不是补缴', score: 0, suggestion: '基础社保月数较稳。' },
          { label: '接近6个月，还差一点', score: 0, warning: '社保月数接近但暂不稳。', suggestion: '建议等满足6个月后再提交。' },
          { label: '不足6个月，或主要靠补缴', score: 0, blocker: true, reason: '过去12个月正常社保累计月数不足。', suggestion: '连续正常缴纳到满足要求后再申报。' }
        ]
      },
      {
        id: 'age',
        title: '您的年龄属于哪一档？',
        tips: '按官方规则：56-60周岁积5分，年龄每减少1岁增加2分，最高30分。',
        options: [
          { label: '43周岁及以下', score: 30, suggestion: '年龄项可按30分估算。' },
          { label: '44周岁', score: 29, suggestion: '年龄项可按29分估算。' },
          { label: '45周岁', score: 27, suggestion: '年龄项可按27分估算。' },
          { label: '46周岁', score: 25, suggestion: '年龄项可按25分估算。' },
          { label: '47周岁', score: 23, suggestion: '年龄项可按23分估算。' },
          { label: '48周岁', score: 21, suggestion: '年龄项可按21分估算。' },
          { label: '49周岁', score: 19, suggestion: '年龄项可按19分估算。' },
          { label: '50周岁', score: 17, suggestion: '年龄项可按17分估算。' },
          { label: '51周岁', score: 15, suggestion: '年龄项可按15分估算。' },
          { label: '52周岁', score: 13, suggestion: '年龄项可按13分估算。' },
          { label: '53周岁', score: 11, suggestion: '年龄项可按11分估算。' },
          { label: '54周岁', score: 9, suggestion: '年龄项可按9分估算。' },
          { label: '55周岁', score: 7, suggestion: '年龄项可按7分估算。' },
          { label: '56-60周岁', score: 5, suggestion: '年龄项分值较低，建议先做总分复核。' },
          { label: '60周岁以上', score: 0, warning: '年龄超出常规积分测算区间。', suggestion: '建议先向主管部门窗口确认适用性。' }
        ]
      },
      {
        id: 'education',
        title: '您的最高学历学位是哪一项？',
        tips: '教育背景和职称/技能等级一般择一取高，不重复累计。',
        options: [
          { label: '高中/中专及以下', score: 0, scoreGroup: 'qualification', suggestion: '如总分不足，可考虑证书或社保基数路径。' },
          { label: '大专（高职）', score: 50, scoreGroup: 'qualification', suggestion: '大专可作为基础分。' },
          { label: '本科，无学士学位', score: 60, scoreGroup: 'qualification', suggestion: '本科无学位分值有限。' },
          { label: '本科，并取得学士学位', score: 90, scoreGroup: 'qualification', suggestion: '本科加学位是较常见的主路径。' },
          { label: '硕士研究生学历学位', score: 100, scoreGroup: 'qualification', suggestion: '硕士路径较强。' },
          { label: '博士研究生学历学位', score: 110, scoreGroup: 'qualification', suggestion: '博士路径接近达标，重点核验材料。' },
          { label: '学历真实但认证、档案或前置学历不清楚', score: 0, scoreGroup: 'qualification', warning: '学历材料仍需核验。', suggestion: '先补齐学信网/留服认证、前置学历和档案材料。' }
        ]
      },
      {
        id: 'titleSkill',
        title: '您是否有可用于积分的职称或技能等级？',
        tips: '证书需可核验，并尽量与岗位、专业或工种匹配。',
        options: [
          { label: '没有相关证书', score: 0, scoreGroup: 'qualification', suggestion: '按学历或社保基数路径继续估算。' },
          { label: '技能等级五级', score: 15, scoreGroup: 'qualification', suggestion: '五级可补少量分。' },
          { label: '技能等级四级', score: 30, scoreGroup: 'qualification', suggestion: '四级可补部分分值。' },
          { label: '技能等级三级', score: 60, scoreGroup: 'qualification', suggestion: '三级可作为辅助主项。' },
          { label: '中级职称/技师/技能等级二级', score: 100, scoreGroup: 'qualification', suggestion: '中级或技师路径较强，需核验岗位匹配。' },
          { label: '高级职称/高级技师/技能等级一级', score: 140, scoreGroup: 'qualification', suggestion: '高级证书分值高，材料真实性和岗位匹配是重点。' },
          { label: '有证书，但不确定是否在目录或是否匹配岗位', score: 0, scoreGroup: 'qualification', warning: '证书能否计分不确定。', suggestion: '先让单位经办核验证书目录、聘任和岗位匹配。' }
        ]
      },
      {
        id: 'socialYears',
        title: '您在上海正常缴纳职工社保累计大约多久？',
        tips: '官方指标按年限累计，通常每满1年计3分。',
        options: [
          { label: '不足1年', score: 0, suggestion: '社保年限分暂少。' },
          { label: '满1年', score: 3, suggestion: '社保年限项可按3分估算。' },
          { label: '满2年', score: 6, suggestion: '社保年限项可按6分估算。' },
          { label: '满3年', score: 9, suggestion: '社保年限项可按9分估算。' },
          { label: '满4年', score: 12, suggestion: '社保年限项可按12分估算。' },
          { label: '满5年', score: 15, suggestion: '社保年限项可按15分估算。' },
          { label: '满6年', score: 18, suggestion: '社保年限项可按18分估算。' },
          { label: '满7年', score: 21, suggestion: '社保年限项可按21分估算。' },
          { label: '满8年', score: 24, suggestion: '社保年限项可按24分估算。' },
          { label: '满9年', score: 27, suggestion: '社保年限项可按27分估算。' },
          { label: '满10年', score: 30, suggestion: '社保年限项可按30分估算。' },
          { label: '满11年', score: 33, suggestion: '社保年限项可按33分估算。' },
          { label: '满12年', score: 36, suggestion: '社保年限项可按36分估算。' },
          { label: '满13年', score: 39, suggestion: '社保年限项可按39分估算。' },
          { label: '满14年', score: 42, suggestion: '社保年限项可按42分估算。' },
          { label: '满15年', score: 45, suggestion: '社保年限项可按45分估算。' },
          { label: '满16年', score: 48, suggestion: '社保年限项可按48分估算。' },
          { label: '满17年', score: 51, suggestion: '社保年限项可按51分估算。' },
          { label: '满18年', score: 54, suggestion: '社保年限项可按54分估算。' },
          { label: '满19年', score: 57, suggestion: '社保年限项可按57分估算。' },
          { label: '满20年及以上', score: 60, warning: '本题按20年保守估算；超过20年的可用年限，以官方系统逐年核算为准。', suggestion: '年限较长时建议用官方模拟系统复核准确分值。' }
        ]
      },
      {
        id: 'socialBaseBonus',
        title: '近4年/近3年是否满足社保基数加分？',
        tips: '需要社保、个税和工资收入合理匹配。',
        options: [
          { label: '没有高基数累计', score: 0, suggestion: '如总分不足，可规划提高基数。' },
          { label: '近4年累计36个月达到0.8倍-1倍', score: 25, suggestion: '可估算25分。' },
          { label: '近4年累计36个月达到1倍-2倍', score: 50, suggestion: '可估算50分。' },
          { label: '近4年累计36个月达到2倍-3倍', score: 100, suggestion: '可估算100分。' },
          { label: '近3年累计24个月达到3倍', score: 120, suggestion: '可估算120分，但社税匹配要非常干净。' },
          { label: '不确定基数倍数', score: 0, warning: '基数加分需要复核。', suggestion: '请按年度社平工资核对社保基数。' }
        ]
      },
      {
        id: 'bonusWork',
        title: '是否有紧缺专业、应届生或特定公共服务区域加分？',
        tips: '这些属于加分项，可与基础分共同测算；具体目录、岗位和年限以官方系统为准。',
        options: [
          { label: '没有明确加分项', score: 0, suggestion: '主要依靠基础指标和社保基数。' },
          { label: '紧缺急需专业且岗位匹配', score: 30, suggestion: '核对紧缺专业目录和岗位证明。' },
          { label: '全日制应届高校毕业生', score: 10, suggestion: '注意应届身份有效期。' },
          { label: '特定公共服务领域或远郊重点区域，已满足相应年限', score: 20, suggestion: '核对单位、岗位、区域和实际年限；本题按最高20分估算。' },
          { label: '不确定是否属于目录或区域', score: 0, warning: '目录、岗位或区域不确定，暂不计分。', suggestion: '先让单位经办按官方系统复核。' }
        ]
      },
      {
        id: 'spouseBonus',
        title: '配偶是否为上海户籍，且婚姻关系已满对应年限？',
        tips: '配偶为本市户籍人员，结婚每满1年通常可按4分估算，最高40分。',
        options: [
          { label: '没有该项，或结婚未满1年', score: 0, suggestion: '不计配偶加分。' },
          { label: '满1年', score: 4, suggestion: '配偶项可按4分估算。' },
          { label: '满2年', score: 8, suggestion: '配偶项可按8分估算。' },
          { label: '满3年', score: 12, suggestion: '配偶项可按12分估算。' },
          { label: '满4年', score: 16, suggestion: '配偶项可按16分估算。' },
          { label: '满5年', score: 20, suggestion: '配偶项可按20分估算。' },
          { label: '满6年', score: 24, suggestion: '配偶项可按24分估算。' },
          { label: '满7年', score: 28, suggestion: '配偶项可按28分估算。' },
          { label: '满8年', score: 32, suggestion: '配偶项可按32分估算。' },
          { label: '满9年', score: 36, suggestion: '配偶项可按36分估算。' },
          { label: '满10年及以上', score: 40, suggestion: '配偶项最高可按40分估算。' },
          { label: '配偶是上海户籍，但婚姻年限或材料不确定', score: 0, warning: '婚姻年限和户籍材料需核验。', suggestion: '按结婚证、户口簿等材料核对后再计分。' }
        ]
      },
      {
        id: 'honorInnovationBonus',
        title: '是否有表彰奖励、创业或创新创业服务类高分项？',
        tips: '高分加分项审核严格，必须能提供主管部门认可的证明。',
        options: [
          { label: '没有该类加分项', score: 0, suggestion: '不计表彰、创业或创新创业高分项。' },
          { label: '本市专项性表彰奖励', score: 30, suggestion: '确认表彰主体、证书和可计分目录。' },
          { label: '本市综合性表彰奖励', score: 60, suggestion: '确认是否属于可计分的市级综合性表彰。' },
          { label: '省部级及以上政府表彰奖励', score: 110, suggestion: '高分奖励项需严格核验证书和来源。' },
          { label: '创业人才/创新创业服务人才等高分项', score: 120, suggestion: '需按主管部门认定条件核验。' }
        ]
      },
      {
        id: 'socialTaxConsistency',
        title: '社保单位、劳动合同单位、个税申报单位是否基本一致？',
        options: [
          { label: '一致，且收入与社保基数匹配', score: 0, suggestion: '材料一致性较好。' },
          { label: '有短期换工作或个别月份波动', score: 0, warning: '波动月份需要解释材料。', suggestion: '整理离职入职、调薪和个税明细。' },
          { label: '长期第三方代缴、挂靠或明显不匹配', score: 0, warning: '社保、合同、个税不一致会影响积分申请或加分认定。', suggestion: '先恢复真实劳动关系和社税一致；如高基数加分依赖这段记录，应先按窗口口径复核是否可计分。' }
        ]
      },
      {
        id: 'deduction',
        title: '近年是否存在减分或一票否决风险？',
        options: [
          { label: '没有', score: 0, suggestion: '合规风险较低。' },
          { label: '3年内曾提供虚假材料', score: -150, warning: '3年内曾提供虚假材料，按减分项需扣150分。', suggestion: '扣分后如仍达到120分，也建议先确认限制期和材料风险，不要重复提交有争议材料。' },
          { label: '5年内有行政拘留记录', score: -50, warning: '行政拘留记录会扣分。', suggestion: '扣分后需重新核算是否仍满120分。' },
          { label: '5年内有一般刑事犯罪记录', score: -150, warning: '一般刑事犯罪记录会大幅扣分。', suggestion: '建议先向主管部门确认影响期。' },
          { label: '有严重刑事犯罪记录', score: 0, blocker: true, reason: '严重刑事犯罪记录属于一票否决风险。', suggestion: '该情形通常不建议继续按积分申请推进。' }
        ]
      }
    ]
  },
  overseasGraduate: {
    title: '留学生落户自测',
    scoreMode: 'readiness',
    passLine: 100,
    warnLine: 75,
    scoreLabel: '规划成熟度',
    questions: [
      {
        id: 'certification',
        title: '您的境外学历学位是否已经或预计可以取得教育部留服认证？',
        options: [
          { label: '已取得认证', score: 18, suggestion: '留服认证是核心材料，继续核对学习时长和社保个税。' },
          { label: '正在办理，预计可认证', score: 10, warning: '认证完成前不宜提交正式申报。', suggestion: '先等认证结果，再与单位确认申报节奏。' },
          { label: '不确定能否认证', score: 2, warning: '认证存在不确定性。', suggestion: '优先核验学校、项目、学位和学习形式是否符合认证要求。' },
          { label: '无法认证', score: 0, blocker: true, reason: '境外学历学位无法认证，留学生落户路径通常无法推进。', suggestion: '考虑其他路径，如居住证积分、居转户或人才引进。' }
        ]
      },
      {
        id: 'degreePath',
        title: '您的境外学习经历更接近哪一类？',
        options: [
          { label: '境外博士，累计在外学习时长通常不少于1年', score: 20, suggestion: '博士路径较强，可评估是否符合直接申办或更低等待要求。' },
          { label: '国内双一流本科+境外硕士，或境外本科+硕士', score: 18, suggestion: '该类通常是常见稳妥路径，重点看回国时间和社保。' },
          { label: '国内非双一流本科+境外高水平大学硕士', score: 16, suggestion: '核对境外院校是否属于主管部门认可高水平范围。' },
          { label: '境外高水平大学本科', score: 15, suggestion: '核对高水平院校认定和学习时长。' },
          { label: '其他境外本科/硕士路径', score: 8, warning: '可能需要更高或更长社保基数周期。', suggestion: '确认自己属于6个月1倍还是12个月1.5倍社保路径。' },
          { label: '访问学者、进修或非学位项目', score: 4, warning: '非学位项目适用条件更窄。', suggestion: '先确认是否属于实施细则认可的留学回国人员范围。' }
        ]
      },
      {
        id: 'studyDuration',
        title: '境外学习时长是否满足对应学历和项目要求？',
        options: [
          { label: '明确满足', score: 10, suggestion: '保留出入境记录、成绩单和学制证明。' },
          { label: '接近要求，疫情/联合培养等情况较复杂', score: 5, warning: '学习时长需要补充说明。', suggestion: '准备出入境记录、网课说明、学校证明等材料。' },
          { label: '明显不足', score: 0, blocker: true, reason: '境外学习时长不足会影响留学生落户资格。', suggestion: '先向主管部门或专业窗口核验是否有特殊口径。' }
        ]
      },
      {
        id: 'returnWindow',
        title: '回国后是否在2年内来上海并持续工作？',
        options: [
          { label: '是，回国2年内来沪并持续工作', score: 15, suggestion: '回国时间窗口较稳，继续核对社保个税连续性。' },
          { label: '回国2年内来沪，但期间有短暂离沪或离职', score: 8, warning: '持续工作情况需要解释。', suggestion: '整理离职、再入职和社保中断月份。' },
          { label: '超过2年后才来沪工作', score: 0, blocker: true, reason: '回国后2年内来沪并持续工作是关键条件。', suggestion: '考虑居转户、人才引进或积分路径。' },
          { label: '不确定回国时间如何认定', score: 4, warning: '回国时间节点需核验。', suggestion: '用出入境记录和首次就业时间确认口径。' }
        ]
      },
      {
        id: 'employer',
        title: '当前用人单位是否符合留学生落户申报单位条件？',
        options: [
          { label: '上海注册、正常经营纳税参保，单位愿意申报', score: 14, suggestion: '单位条件较稳，可以让HR确认一网通办经办权限。' },
          { label: '上海分支机构，上级法人条件待确认', score: 8, warning: '分支机构申报需要额外核验授权和上级法人条件。', suggestion: '让单位准备分支机构登记和上级法人授权材料。' },
          { label: '单位不愿配合或没有申报经验', score: 4, warning: '单位配合度会影响落地。', suggestion: '先和HR确认是否可在一网通办发起申请。' },
          { label: '非上海注册或经营纳税参保异常', score: 0, blocker: true, reason: '申请单位条件可能不满足留学生落户申报要求。', suggestion: '更换符合条件的上海用人单位后再规划。' }
        ]
      },
      {
        id: 'contract',
        title: '劳动/聘用合同是否满足期限要求？',
        options: [
          { label: '合同2年及以上，且网上受理时预计剩余3个月以上', score: 12, suggestion: '合同期限条件较稳。' },
          { label: '合同2年及以上，但剩余期限不足3个月', score: 5, warning: '受理时剩余期限可能不足。', suggestion: '建议先续签合同，再提交申请。' },
          { label: '合同不足2年', score: 0, blocker: true, reason: '合同有效期不足通常影响留学生落户申报。', suggestion: '与单位协商签订满足期限的合同。' },
          { label: '仍在试用期', score: 4, warning: '试用期通常不宜申报。', suggestion: '等试用期结束后再提交。' }
        ]
      },
      {
        id: 'dispatch',
        title: '您的用工形式是否为劳务派遣、外包或第三方代缴？',
        options: [
          { label: '不是，劳动合同、社保、个税均为实际用人单位', score: 10, suggestion: '用工关系较清晰。' },
          { label: '外包/派遣但行业特殊，单位认为可解释', score: 3, warning: '派遣或外包存在申报风险。', suggestion: '让单位确认是否属于可报备或可解释情形。' },
          { label: '第三方代缴或挂靠', score: 0, blocker: true, reason: '第三方代缴、挂靠通常不被认可。', suggestion: '先恢复实际用人单位缴纳社保和个税。' }
        ]
      },
      {
        id: 'socialBasePeriod',
        title: '您的社保缴费周期和基数更接近哪种情况？',
        options: [
          { label: '连续6个月同一单位，基数不低于上年度社平工资', score: 16, suggestion: '可能符合常见6个月1倍社保路径。' },
          { label: '连续12个月同一单位，基数不低于1.5倍社平工资', score: 16, suggestion: '可能符合12个月1.5倍社保路径。' },
          { label: '高层次或境外高水平博士，可能可直接申办', score: 18, suggestion: '核对是否属于激励条件或直接申办范围。' },
          { label: '社保刚开始缴，周期不足', score: 5, warning: '社保缴纳周期不足。', suggestion: '按所属路径补足连续缴纳月份。' },
          { label: '基数偏低', score: 2, warning: '社保基数可能不足。', suggestion: '调整工资、社保和个税至合理匹配后再累计。' }
        ]
      },
      {
        id: 'taxMatch',
        title: '个人所得税与社保基数、工资收入是否合理对应？',
        options: [
          { label: '基本对应，单位和月份一致', score: 10, suggestion: '社税匹配度较好。' },
          { label: '有个别月份奖金或调薪导致波动', score: 6, warning: '个别波动需要解释。', suggestion: '准备工资流水、奖金说明和调薪证明。' },
          { label: '长期不对应或个税为零', score: 0, blocker: true, reason: '社保基数与个税不合理对应通常不予认可。', suggestion: '先修正薪税结构，重新累计稳定月份。' }
        ]
      },
      {
        id: 'ageAndRecord',
        title: '是否满足年龄及合规要求？',
        options: [
          { label: '距法定退休年龄5年以上，且不存在已知不宜申办风险', score: 8, suggestion: '年龄窗口和合规基础较稳。' },
          { label: '年龄接近退休前5年', score: 2, warning: '年龄条件可能偏紧。', suggestion: '尽快确认是否还能在窗口期内提交。' },
          { label: '存在严重失信、材料争议或其他不宜申办风险', score: 0, blocker: true, reason: '存在不宜申办上海常住户口的合规风险。', suggestion: '先向主管部门公开渠道确认影响范围，不要提交无法核验或有争议的材料。' }
        ]
      },
      {
        id: 'startup',
        title: '您是否属于留学生创业落户情形？',
        options: [
          { label: '否，不走创业路径', score: 0, suggestion: '按就业申报路径继续准备。' },
          { label: '是，企业正常运营、实缴注册资金和持股比例较清晰', score: 10, suggestion: '准备验资、股权、员工社保、专利或成果材料。' },
          { label: '有公司但注册资金、持股或员工社保不稳', score: 3, warning: '创业路径材料可能不足。', suggestion: '先补齐实缴、员工社保和经营证明。' }
        ]
      }
    ]
  },
  residenceToHukou: {
    title: '居转户自测',
    scoreMode: 'readiness',
    passLine: 100,
    warnLine: 75,
    scoreLabel: '通道成熟度',
    questions: [
      {
        id: 'permitYears',
        title: '您持有《上海市居住证》的累计年限？',
        options: [
          { label: '已满7年', score: 18, suggestion: '满足主通道年限基础，继续核对社保个税和职称/高基数。' },
          { label: '5-7年，且可能属于远郊教育卫生、重点区域等缩短路径', score: 12, warning: '可能走缩短年限路径。', suggestion: '确认是否符合5年或重点区域通道的具体条件；不要只按高基数直接认定。' },
          { label: '5-7年，但没有缩短路径依据', score: 6, warning: '主通道年限还不足。', suggestion: '继续累计到7年，同时规划职称或高基数。' },
          { label: '不足5年', score: 0, blocker: true, reason: '居住证年限明显不足，居转户通常暂不能申报。', suggestion: '先长期规划居住证签注、社保和个税连续性。' }
        ]
      },
      {
        id: 'socialYears',
        title: '持证期间按规定参加上海职工社保的累计年限？',
        options: [
          { label: '满7年', score: 18, suggestion: '社保年限满足主通道基础。' },
          { label: '满5年且有缩短通道依据', score: 12, warning: '需证明缩短通道条件。', suggestion: '确认远郊岗位、重点区域、单位资质和授权口径等证明材料。' },
          { label: '5-7年但无缩短依据', score: 6, warning: '社保年限暂不足。', suggestion: '继续正常缴纳，避免补缴和断缴。' },
          { label: '不足5年', score: 0, blocker: true, reason: '社保累计年限不足，居转户成熟度较低。', suggestion: '先保持真实就业和连续社保。' }
        ]
      },
      {
        id: 'taxYears',
        title: '持证期间是否依法在上海缴纳个人所得税？',
        options: [
          { label: '长期正常申报，和社保收入对应', score: 12, suggestion: '个税条件较稳。' },
          { label: '有少量低税、零税或换工作波动', score: 6, warning: '个税连续性需要解释。', suggestion: '整理工资、奖金、个税和换工作证明。' },
          { label: '长期无个税或与社保明显不匹配', score: 0, blocker: true, reason: '依法纳税和社税匹配是居转户核心审核点。', suggestion: '先修正工资个税申报，再累计稳定记录。' }
        ]
      },
      {
        id: 'titleOrSkill',
        title: '您是否有中级及以上职称或技师以上职业资格，且专业/工种与岗位对应？',
        options: [
          { label: '有中级职称或技师，且岗位对应', score: 16, suggestion: '可走职称/技师主通道，准备聘任、证书和岗位说明。' },
          { label: '有高级职称或高级技师，且岗位对应', score: 22, suggestion: '高级职称/高级技师可能形成优先路径。' },
          { label: '有证书但岗位或专业不对应', score: 5, warning: '证书与岗位不对应风险较高。', suggestion: '核对劳动合同岗位、任职证明和证书专业是否一致。' },
          { label: '没有证书，计划走高基数替代路径', score: 8, suggestion: '重点核对最近4年36个月2倍或3倍基数情况。' },
          { label: '没有证书也没有高基数计划', score: 0, warning: '缺少关键路径条件。', suggestion: '尽快规划中级职称/技师或高基数替代路径。' }
        ]
      },
      {
        id: 'highBase',
        title: '最近4年社保基数是否满足2倍或3倍相关路径？',
        options: [
          { label: '最近4年累计36个月及申报当月达到2倍', score: 18, suggestion: '可能不受职称/职业资格限制，继续核对个税匹配。' },
          { label: '最近4年累计36个月及申报当月达到3倍，且社税匹配', score: 22, suggestion: '属于强高基数材料，但不等同于自动缩短至5年；仍需核验具体通道和单位/区域条件。' },
          { label: '接近2倍或累计月份不足', score: 8, warning: '高基数路径尚未成熟。', suggestion: '继续累计高基数月份，并确保个税应纳税所得额对应。' },
          { label: '没有高基数', score: 0, suggestion: '可继续走职称/技师主通道。' }
        ]
      },
      {
        id: 'specialArea',
        title: '是否属于可缩短或重点支持区域/岗位？',
        options: [
          { label: '不属于', score: 0, suggestion: '按7年主通道规划。' },
          { label: '远郊教育、卫生等岗位工作满5年', score: 10, suggestion: '可能持证及参保年限缩短至5年，需准备岗位和区域证明。' },
          { label: '临港、张江、五个新城、南北转型地区等重点区域', score: 8, suggestion: '关注所在区域的授权审批或支持政策。' },
          { label: '不确定是否属于重点区域', score: 3, warning: '区域口径需要核验。', suggestion: '让单位按注册地址和工作地确认主管部门口径。' }
        ]
      },
      {
        id: 'continuity',
        title: '居住证签注、社保、个税期间是否有明显断档或补缴？',
        options: [
          { label: '整体连续，少有异常', score: 10, suggestion: '连续性较好。' },
          { label: '有短期断档但可解释', score: 5, warning: '断档可能影响累计年限。', suggestion: '逐月拉清单，标记离职、疫情、换单位等原因。' },
          { label: '多次补缴、挂靠或长期断档', score: 0, blocker: true, reason: '补缴、挂靠或长期断档会显著影响居转户年限认定。', suggestion: '先恢复稳定真实缴纳，再重新计算可用年限。' }
        ]
      },
      {
        id: 'employerSupport',
        title: '当前用人单位是否愿意并能够通过一网通办提交居转户申请？',
        options: [
          { label: '愿意，且有经办经验', score: 8, suggestion: '单位配合度较高，可以提前做材料预审。' },
          { label: '愿意，但没有经验', score: 5, warning: '经办经验不足可能拖慢进度。', suggestion: '让HR提前熟悉材料清单和网上申报流程。' },
          { label: '不愿意或无法配合', score: 0, blocker: true, reason: '居转户通常由用人单位提交申请，单位不配合会阻断流程。', suggestion: '先沟通单位经办责任，必要时评估换单位后的时间影响。' }
        ]
      },
      {
        id: 'jobMatch',
        title: '您的劳动合同岗位、实际岗位、职称专业或高基数收入是否能相互解释？',
        options: [
          { label: '能，岗位和收入逻辑清楚', score: 8, suggestion: '岗位匹配度较好。' },
          { label: '岗位描述过于笼统', score: 4, warning: '岗位证明可能需要补强。', suggestion: '准备岗位说明、任职文件、项目职责和组织架构证明。' },
          { label: '证书专业、岗位和收入逻辑明显不匹配', score: 0, warning: '岗位匹配风险较大。', suggestion: '先修正岗位材料或改走更适配的申报路径。' }
        ]
      },
      {
        id: 'family',
        title: '是否计划配偶或未成年子女随迁？',
        options: [
          { label: '暂不随迁', score: 0, suggestion: '可先聚焦主申请人材料。' },
          { label: '未成年子女随迁', score: 2, suggestion: '提前准备出生医学证明、户口簿、抚养权等材料。' },
          { label: '配偶也想同步办理', score: 2, warning: '配偶随迁需单独核对条件。', suggestion: '同步核验配偶户籍、婚姻、工作和社保情况。' },
          { label: '婚姻或子女抚养关系复杂', score: 0, warning: '家庭关系材料需要额外核验。', suggestion: '提前准备离婚协议、法院文书或抚养权证明。' }
        ]
      },
      {
        id: 'compliance',
        title: '是否存在虚假材料、严重失信、违法犯罪等不利记录？',
        options: [
          { label: '无', score: 10, suggestion: '合规风险较低。' },
          { label: '有历史瑕疵但已处理，不确定影响', score: 2, warning: '历史记录需要核验影响期。', suggestion: '先咨询主管部门窗口，不要隐瞒或使用不实材料。' },
          { label: '存在仍在影响期的问题', score: 0, blocker: true, reason: '合规问题可能直接影响居转户资格。', suggestion: '先确认限制期和修复方式。' }
        ]
      }
    ]
  },
  directSettlement: {
    title: '人才引进落户自测',
    scoreMode: 'readiness',
    passLine: 100,
    warnLine: 75,
    scoreLabel: '人才引进匹配度',
    questions: [
      {
        id: 'talentRoute',
        title: '您最接近哪类人才引进条件？',
        options: [
          { label: '博士研究生学历学位或高级职称', score: 24, suggestion: '可优先评估高层次人才路径。' },
          { label: '省部级及以上表彰、人才计划或重大项目核心成员', score: 24, suggestion: '重点准备获奖、人才计划或项目任命证明。' },
          { label: '重点产业/重点区域推荐机构核心骨干，硕士或本科以上', score: 20, suggestion: '确认单位是否在推荐机构名单或主管部门推荐范围内。' },
          { label: '高级技师/技师及技能竞赛奖励等高技能人才', score: 18, suggestion: '核验证书是否可查询、工种是否匹配岗位。' },
          { label: '创业、风投、技术经理人、企业家或市场价值人才', score: 16, suggestion: '准备投资、营收、纳税、融资、股权和业绩材料。' },
          { label: '特殊行业、重点区域自主审批或其他特殊才能', score: 12, warning: '特殊路径依赖主管部门认定。', suggestion: '先让单位对接行业或区域主管部门确认口径。' },
          { label: '暂不明确', score: 2, warning: '尚未匹配明确人才引进路径。', suggestion: '先根据学历、单位属性、岗位和成果选择一条主路径。' }
        ]
      },
      {
        id: 'employerQualification',
        title: '用人单位是否在上海注册、正常经营、依法纳税并愿意申报？',
        options: [
          { label: '是，且有独立法人或符合条件的分支机构资质', score: 16, suggestion: '单位资质较稳，可以进入路径匹配和材料预审。' },
          { label: '是，但是否属于推荐机构/重点区域待确认', score: 10, warning: '单位推荐属性需要核验。', suggestion: '让单位确认是否在重点产业、重点区域或基础研究领域推荐范围。' },
          { label: '单位不愿意申报', score: 0, blocker: true, reason: '人才引进由用人单位提交申请，单位不配合会阻断流程。', suggestion: '先推动单位申报流程确认，或评估换到可申报单位。' },
          { label: '单位经营纳税或社保状态异常', score: 0, blocker: true, reason: '单位资质异常会影响人才引进申请。', suggestion: '先修复单位经营、纳税和社保状态。' }
        ]
      },
      {
        id: 'workStability',
        title: '您在上海工作是否稳定，并依法缴纳社保和个税？',
        options: [
          { label: '稳定，社保个税由当前单位正常缴纳', score: 14, suggestion: '就业稳定性较好。' },
          { label: '刚入职不久，但单位愿意规划', score: 8, warning: '工作稳定性需要时间支撑。', suggestion: '建议累计一段稳定社保个税后再申报。' },
          { label: '存在第三方代缴、挂靠或社税不匹配', score: 0, blocker: true, reason: '社保个税与实际用工不一致会显著影响人才引进。', suggestion: '先恢复真实劳动关系和社税匹配。' }
        ]
      },
      {
        id: 'educationAndCertificate',
        title: '学历、学位、职称或技能证书是否可以核验？',
        options: [
          { label: '均可核验，材料齐全', score: 12, suggestion: '核心身份材料较稳。' },
          { label: '真实但部分材料缺失', score: 6, warning: '材料缺口需要补齐。', suggestion: '补齐学历认证、职称评审表、聘任文件或技能证书查询记录。' },
          { label: '证书或学历无法核验', score: 0, blocker: true, reason: '核心资格材料无法核验会影响人才引进路径。', suggestion: '不要贸然申报，先确认可替代证明或其他路径。' }
        ]
      },
      {
        id: 'industryArea',
        title: '您的单位或岗位是否属于上海重点产业、重点区域或基础研究领域？',
        options: [
          { label: '明确属于，且单位可出具证明', score: 12, suggestion: '重点领域匹配有助于推荐机构紧缺急需路径。' },
          { label: '可能属于，但缺少主管部门证明', score: 6, warning: '领域匹配需要证明。', suggestion: '让单位按主管部门要求准备推荐或认定材料。' },
          { label: '不属于重点产业区域', score: 0, suggestion: '可更多依赖高层次人才、高技能或市场化成果路径。' }
        ]
      },
      {
        id: 'role',
        title: '您在单位中的岗位价值和不可替代性如何？',
        options: [
          { label: '核心管理/技术/科研/业务骨干，有项目或团队证明', score: 12, suggestion: '准备岗位说明、项目材料、任命文件和业绩证明。' },
          { label: '专业岗位但核心性证明一般', score: 6, warning: '岗位核心性需要补强。', suggestion: '用项目贡献、收入水平、专利论文或客户成果补充说明。' },
          { label: '普通岗位，缺少核心贡献证明', score: 0, warning: '人才引进说服力不足。', suggestion: '先积累可量化成果，或考虑居转户/积分路径。' }
        ]
      },
      {
        id: 'marketAchievement',
        title: '是否有可量化成果支撑（专利、项目、融资、营收、纳税、奖项等）？',
        options: [
          { label: '成果强，且能提供主管部门或第三方证明', score: 14, suggestion: '成果材料可作为申报亮点，建议形成清单。' },
          { label: '有部分项目或业绩证明', score: 8, warning: '成果力度中等。', suggestion: '补充合同、验收、收入、纳税、专利或获奖证明。' },
          { label: '成果主要是单位口头评价', score: 3, warning: '证明力不足。', suggestion: '把贡献转化为可核验的书面材料。' },
          { label: '暂无成果', score: 0, suggestion: '人才引进落户匹配度较低，可先规划长期路径。' }
        ]
      },
      {
        id: 'salaryTax',
        title: '个人收入、社保基数和个税是否能体现人才价值？',
        options: [
          { label: '收入较高，社保个税匹配', score: 10, suggestion: '薪酬评价较有支撑。' },
          { label: '收入一般但岗位或成果较强', score: 5, warning: '薪酬支撑一般。', suggestion: '用岗位稀缺性、证书和成果补强。' },
          { label: '社保基数偏低或个税不匹配', score: 0, warning: '薪税材料说服力不足。', suggestion: '先调整薪税结构并保持稳定。' }
        ]
      },
      {
        id: 'applicationMaterial',
        title: '是否已经准备好申办材料和落户地址材料？',
        options: [
          { label: '个人、单位、社税、落户地址材料基本齐全', score: 8, suggestion: '可以进入材料预审。' },
          { label: '个人材料齐，单位或落户地址待补', score: 4, warning: '材料仍需补齐。', suggestion: '提前确认单位、亲属房屋、集体户或社区公共户方案。' },
          { label: '材料尚未系统整理', score: 1, warning: '材料准备度较低。', suggestion: '先按申请表、证件、学历证书、社税、承诺、落户地址逐项建档。' }
        ]
      },
      {
        id: 'familyMove',
        title: '是否涉及配偶、未成年子女同时随迁？',
        options: [
          { label: '不涉及', score: 0, suggestion: '先聚焦主申请人材料。' },
          { label: '涉及未成年子女', score: 2, suggestion: '准备出生、户口、抚养权等材料。' },
          { label: '涉及配偶和子女', score: 2, warning: '随迁材料会增加审核点。', suggestion: '同步核验婚姻、配偶身份、子女关系和落户地址承载情况。' }
        ]
      },
      {
        id: 'integrity',
        title: '申请人和单位是否存在虚假材料、严重失信或违法犯罪风险？',
        options: [
          { label: '无，材料真实可承诺', score: 10, suggestion: '合规基础较稳。' },
          { label: '有历史争议但已处理', score: 3, warning: '历史争议需提前核验。', suggestion: '正式申报前先确认是否影响承诺和信用记录。' },
          { label: '存在仍在影响期的问题', score: 0, blocker: true, reason: '虚假材料、严重失信或违法犯罪风险会影响人才引进申请。', suggestion: '不要提交有争议材料，先确认修复和限制期。' }
        ]
      }
    ]
  }
};

export function getAssessmentConfig(typeKey) {
  return QUESTION_BANK[typeKey] || null;
}

export function getAssessmentType(typeKey) {
  return ASSESSMENT_TYPES.find((item) => item.key === typeKey) || null;
}

export function evaluateAssessment(typeKey, answers) {
  const config = QUESTION_BANK[typeKey];
  if (!config) {
    return {
      status: '无法评估',
      statusTag: 'unknown',
      score: 0,
      passLine: 0,
      scoreLabel: '评分',
      reasons: ['题型不存在，请返回重试。'],
      suggestions: []
    };
  }


  let score = 0;
  const groupScores = {};
  const blockers = [];
  const warnings = [];
  const suggestions = [];

  config.questions.forEach((question, index) => {
    const optionIndex = answers[index];
    const option = question.options[optionIndex];
    if (!option) {
      return;
    }

    const optionScore = option.score || 0;

    if (option.scoreGroup) {
      groupScores[option.scoreGroup] = Math.max(groupScores[option.scoreGroup] || 0, optionScore);
    } else {
      score += optionScore;
    }

    if (option.blocker) {
      const blockerReason = typeof option.blocker === 'string' ? option.blocker : option.reason;
      blockers.push(blockerReason || `${question.title}存在硬性风险`);
    } else if (option.warning || option.reason) {
      const warningReason = typeof option.warning === 'string' ? option.warning : option.reason;
      warnings.push(warningReason || `${question.title}需要进一步核验`);
    }

    if (option.suggestion) {
      suggestions.push(option.suggestion);
    }
  });

  Object.keys(groupScores).forEach((key) => {
    score += groupScores[key];
  });

  const isPointsMode = (config.scoreMode || 'readiness') === 'points';
  score = isPointsMode ? Math.max(0, score) : Math.min(100, Math.max(0, score));
  let status = isPointsMode ? '暂不符合' : '暂不建议推进';
  let statusTag = 'danger';

  if (blockers.length > 0) {
    status = isPointsMode
      ? (score >= config.passLine ? '分数已达标，但硬性条件未满足' : '暂不符合，存在硬性风险')
      : (score >= config.passLine ? '成熟度较高，但硬性条件未满足' : '暂不建议推进，存在硬性风险');
    statusTag = 'danger';
  } else if (score >= config.passLine) {
    status = isPointsMode ? '初步符合，建议进入材料预审' : '初步匹配，建议进入材料预审';
    statusTag = 'success';
  } else if (score >= config.warnLine) {
    status = isPointsMode ? '接近条件，建议补齐短板' : '路径接近，建议补齐短板';
    statusTag = 'warning';
  }

  const reasons = blockers.length > 0
    ? blockers
    : warnings.length > 0
      ? warnings
      : ['当前未识别出明显硬性风险，建议继续按主管部门材料清单逐项核验。'];

  return {
    status,
    statusTag,
    score,
    passLine: config.passLine,
    scoreMode: config.scoreMode || 'readiness',
    scoreLabel: config.scoreLabel || '综合评分',
    reasons: uniqueList(reasons).slice(0, 6),
    suggestions: uniqueList(suggestions.concat(getSuggestions(typeKey, statusTag))).slice(0, 8)
  };
}

function getSuggestions(typeKey, statusTag) {
  const suggestionsMap = {
    residencePoints: {
      success: [
        '下一步用上海居住证积分模拟系统复核120分，并让单位确认注册地人才服务中心受理要求。',
        '重点准备居住证、劳动合同、学历/职称、社保个税、无违法犯罪承诺和单位营业执照等材料。'
      ],
      warning: [
        '优先补最有效的短板：本科加学位、中级职称/技师、2倍以上社保基数或明确加分项。',
        '如果学历和职称都具备，按主管部门规则选择更高的一项，不要重复计算。'
      ],
      danger: [
        '先处理居住证、社保6个月、社税一致、学历认证或合规记录等硬性问题。',
        '硬性风险未解决前，不建议让单位正式提交积分申请。'
      ]
    },
    overseasGraduate: {
      success: [
        '下一步让单位HR按留学生落户材料清单做预审，确认6个月1倍、12个月1.5倍或直接申办路径。',
        '提交前再次核对合同剩余期限、试用期状态、社保个税单位一致性。'
      ],
      warning: [
        '优先补齐留服认证、学习时长、回国2年内来沪、合同期限和社保个税匹配。',
        '社保基数不足时，不要急于提交，先按所属路径重新累计稳定月份。'
      ],
      danger: [
        '先解决认证、回国时间、单位资质、第三方代缴或合同期限等硬性问题。',
        '留学生路径受阻时，可同步评估人才引进、居转户或积分路径。'
      ]
    },
    residenceToHukou: {
      success: [
        '下一步按居转户材料清单做预审：居住证年限、社保个税、职称/高基数、岗位匹配和单位申报。',
        '逐月核对近4年社保基数和个税，提前解释换工作、断缴或调薪月份。'
      ],
      warning: [
        '优先补齐主路径：7年持证社保、职称/技师，或最近4年36个月2倍以上基数。',
        '如果准备走5年或重点区域缩短路径，先确认远郊岗位、重点区域、单位资质和主管部门当前口径。'
      ],
      danger: [
        '先解决年限、社保个税、单位申报、合规记录等硬性问题，再进入正式申请。',
        '居转户周期长，建议现在就按月份建档，避免临近申报才发现断档。'
      ]
    },
    directSettlement: {
      success: [
        '下一步让单位确认人才引进具体条款、主管部门口径和一网通办申报材料。',
        '把人才价值证据做成清单：学历职称、岗位职责、项目成果、薪税水平、获奖或融资材料。'
      ],
      warning: [
        '先明确一条主路径：高层次人才、重点机构紧缺人才、高技能人才、创新创业或特殊人才。',
        '单位资质和配合度决定落地效率，应优先找HR或主管部门确认。'
      ],
      danger: [
        '先解决单位资质、社税真实性、资格证书核验或合规记录等硬性问题。',
        '人才引进落户匹配度不足时，可把积分、留学生或居转户作为备选规划。'
      ]
    }
  };

  const typeSuggestions = suggestionsMap[typeKey] || {};
  return (typeSuggestions[statusTag] || []).concat(COMMON_COMPLIANCE_SUGGESTIONS);
}

function uniqueList(list) {
  return list.filter((item, index) => item && list.indexOf(item) === index);
}
