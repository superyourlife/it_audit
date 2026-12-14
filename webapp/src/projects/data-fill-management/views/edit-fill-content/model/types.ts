export interface OrgBasicInfoDTO {
  /** 机构代码 */
  orgCode: string;
  /** 机构名称 */
  orgFullName: string;
  /** 机构简称 */
  orgShortName: string;
  /** 统一社会信用代码 */
  unifiedSocialCreditCode: string;
  /** 机构类型 */
  orgType: string;
  /** 机构成立日期 */
  establishmentDate: string;
  /** 机构注册资本（万元） */
  registeredCapital: string;
  /** 所属证监局名称 */
  regionName: string;
  /** 是否有科技子公司 */
  haveSub: string;
  /** 科技子公司名称 */
  companyName: string[];
  /** 是否为关基单位 */
  isCiUnit: string;
}

export interface StaffInput {
  /** 公司正式员工总人数 */
  employees: string;
  /** IT人员总人数 */
  itEmployees: string;
  /** IT人员总人数-备注 */
  itEmployeesRemark: string;
  /** 网络安全人员人数 */
  securityEmployees: string;
  /** 网络安全人员人数-备注 */
  securityEmployeesRemark: string;
  /** IT常驻外包人员总数 */
  outsourcingEmployees: string;
  /** 面向公司全体员工的信息安全培训次数 */
  trainingCount: string;
}

export interface CommitteeMeetingInfo {
  /** 委员会会议时间 */
  time: string;
  /** 委员会会议主要议题 */
  mainTopics: string;
}

export interface ItGovCommittee {
  /** 委员会总人数 */
  committeeMembers: string;
  /** 委员会中信息技术相关人员人数 */
  committeeItMembers: string;
  /** 委员会会议次数 */
  committeeMeetingCount: string;
  /** 委员会会议信息 */
  committeeMeetings: CommitteeMeetingInfo[];
}

export interface ItLeaderInfo {
  /** 姓名 */
  name: string;
  /** 职务 */
  position: string;
  /** 工作电话 */
  workPhone: string;
  /** 手机 */
  mobilePhone: string;
  /** 邮箱 */
  email: string;
}

export interface DepartmentDutyInfo {
  /** 部门名称 */
  name: string;
  /** 部门职责类型 */
  type: string[];
  /** 部门职责简要描述 */
  description: string;
  /** 部门责任人姓名 */
  ownerName: string;
  /** 部门责任人职务 */
  ownerPosition: string;
  /** 部门责任人工作电话 */
  ownerWorkPhone: string;
  /** 部门责任人手机 */
  ownerPhone: string;
  /** 部门责任人邮箱 */
  ownerEmail: string;
}

export interface CapitalInvestmentDTO {
  /** 年度信息技术投入总金额（万元） */
  lastYearItInvestmentAmount: string;
  /** 年度信息技术投入总金额（万元）-备注 */
  lastYearItInvestmentAmountRemark: string;
  /** 年度净利润（万元） */
  lastYearNetProfit: string;
  /** 年度营业收入（万元） */
  lastYearOperatingIncome: string;
  /** 年度网络安全投入（万元） */
  lastYearNetworkSecurityInvestment: string;
  /** 年度网络安全投入（万元）-备注 */
  lastYearNetworkSecurityInvestmentRemark: string;
  /** IT资产总值（万元） */
  itAssetTotalValue: string;
}

export interface DictionaryLevel {
  /** 条目名称 */
  itemName: string;
  /** 父级条目名称 */
  parentItemName: string;
}

export interface ComputerRoomDTO {
  /** 机房名称 */
  roomName: string;
  /** 机房等级 */
  roomLevels: DictionaryLevel[];
  /** 机房运营模式 */
  operateMode: string;
  /** 机房地址 */
  address: string;
  /** 机柜数量 */
  cabinetCount: string;
}

export interface CloudPlatformInfo {
  /** 云名称 */
  cloudName: string;
  /** 云类型 */
  cloudType: string;
  /** 云平台信息技术服务商名称 */
  brand: string;
  /** 云平台信息技术服务商名称自定义值 */
  brandValue: string;
  /** 云平台信息技术服务商统一社会信用代码 */
  creditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface InternetExitAddress {
  /** 互联网出口地址 */
  addressSegment: string;
  /** 地址备注 */
  addressRemark?: string;
}

export interface InternetResourceInfoDTO {
  /** 互联网出口地址明细 */
  exitAddresses: InternetExitAddress[];
  /** 互联网主域名 */
  mainDomain: string[];
}

export interface NetDeviceInfo {
  /** 网络设备类型 */
  type: string;
  /** 网络设备类型自定义的值 */
  typeValue: string;
  /** 网络设备供应商名称 */
  vendor: string;
  /** 网络设备供应商名称自定义值 */
  vendorValue: string;
  /** 网络设备供应商统一社会信用代码 */
  creditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface NetworkSecurityProductInfo {
  /** 网络安全产品类型 */
  networkSecurityType: string;
  networkSecurityTypeValue?: string;
  /** 网络安全产品供应商名称 */
  networkSecurityVendor: string;
  /** 网络安全产品供应商名称自定义值 */
  networkSecurityVendorValue: string;
  /** 网络安全产品供应商统一社会信用代码 */
  networkSecurityCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface EndpointSecurityProductInfo {
  /** 主机/终端安全产品类型 */
  endpointSecurityType: string;
  endpointSecurityTypeValue?: string;
  /** 主机/终端安全产品供应商名称 */
  endpointSecurityVendor: string;
  /** 主机/终端安全产品供应商名称自定义值 */
  endpointSecurityVendorValue: string;
  /** 主机/终端安全产品供应商统一社会信用代码 */
  endpointSecurityCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface DataSecurityProductInfo {
  /** 数据安全产品类型 */
  dataSecurityType: string;
  dataSecurityTypeValue?: string;
  /** 数据安全产品供应商名称 */
  dataSecurityVendor: string;
  /** 数据安全产品供应商名称自定义值 */
  dataSecurityVendorValue: string;
  /** 数据安全产品供应商统一社会信用代码 */
  dataSecurityCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface DevelopmentSecurityProductInfo {
  /** 开发安全产品类型 */
  developmentSecurityType: string;
  developmentSecurityTypeValue?: string;
  /** 开发安全产品供应商名称 */
  developmentSecurityVendor: string;
  /** 开发安全产品供应商名称自定义值 */
  developmentSecurityVendorValue: string;
  /** 开发安全产品供应商统一社会信用代码 */
  developmentSecurityCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface CloudSecurityProductInfo {
  /** 云安全产品类型 */
  cloudSecurityType: string;
  cloudSecurityTypeValue?: string;
  /** 云安全产品供应商名称 */
  cloudSecurityVendor: string;
  /** 云安全产品供应商名称自定义值 */
  cloudSecurityVendorValue: string;
  /** 云安全产品供应商统一社会信用代码 */
  cloudSecurityCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface ApplicationSecurityProductInfo {
  /** 应用安全产品类型 */
  applicationSecurityType: string;
  applicationSecurityTypeValue?: string;
  /** 应用安全产品供应商名称 */
  applicationSecurityVendor: string;
  /** 应用安全产品供应商名称自定义值 */
  applicationSecurityVendorValue: string;
  /** 应用安全产品供应商统一社会信用代码 */
  applicationSecurityCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface SecurityManagementOperationProductInfo {
  /** 安全管理和运营产品类型 */
  securityManagementOperationType: string;
  securityManagementOperationTypeValue?: string;
  /** 安全管理和运营产品供应商名称 */
  securityManagementOperationVendor: string;
  /** 安全管理和运营产品供应商名称自定义值 */
  securityManagementOperationVendorValue: string;
  /** 安全管理和运营产品供应商统一社会信用代码 */
  securityManagementOperationCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface SecurityServiceInfo {
  /** 安全服务类型 */
  securityServiceType: string;
  securityServiceTypeValue?: string;
  /** 安全服务供应商名称 */
  securityServiceVendor: string;
  /** 安全服务供应商名称自定义值 */
  securityServiceVendorValue: string;
  /** 安全服务供应商统一社会信用代码 */
  securityServiceCreditCode: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface NetworkSecurityProtectionInfo {
  /** 网络安全产品 */
  networkSecurityProducts: NetworkSecurityProductInfo[];
  /** 主机/终端安全产品 */
  endpointSecurityProducts: EndpointSecurityProductInfo[];
  /** 数据安全产品 */
  dataSecurityProducts: DataSecurityProductInfo[];
  /** 开发安全产品 */
  developmentSecurityProducts: DevelopmentSecurityProductInfo[];
  /** 云安全产品 */
  cloudSecurityProducts: CloudSecurityProductInfo[];
  /** 应用安全产品 */
  applicationSecurityProducts: ApplicationSecurityProductInfo[];
  /** 安全管理和运营产品 */
  securityManagementOperationProducts: SecurityManagementOperationProductInfo[];
  /** 安全服务 */
  securityServices: SecurityServiceInfo[];
}

export interface ProductNameVersion {
  /** 字典值 */
  dictValue: string;
  /** 实际值 */
  actualValue: string;
  /** 版本号 */
  version: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface ProductName {
  /** 字典值 */
  dictValue: string;
  /** 实际值 */
  actualValue: string;
  /** 是否国产 */
  isDomestic: string;
}

export interface EmergencyDrillInfo {
  /** 应急演练时间 */
  drillDate: string;
  /** 应急演练场景范围 */
  drillScope: string;
  /** 应急演练的场景范围自定义的值 */
  drillScopeValue: string;
}

export interface ImportantSystemInfo {
  /** 系统名称 */
  name: string;
  /** 重要信息系统系统类别 */
  category: string;
  /** 重要信息系统的业务类别 */
  businessType: string;
  businessTypeValue?: string;
  /** 是否是关基 */
  critical: string;
  /** 是否是实时信息系统 */
  realTimeSystem: string;
  /** 等级保护级别 */
  protectionLevel: string;
  /** 关联的等级保护备案证书编号 */
  certificateNo: string;
  /** 系统上线日期 */
  onlineDate: string;
  /** 开发模式 */
  devMode: string;
  /** 信息技术服务商名称 */
  vendorName: string;
  /** 信息技术服务商统一社会信用代码 */
  vendorCode: string;
  /** 重要信息系统重大变更次数 */
  majorChangeCount: string;
  /** 重要信息系统变更总数 */
  changeCount: string;
  /** 重要信息系统紧急变更总数 */
  emergencyChangeCount: string;
  /** 重要信息系统生产环境变更成功次数 */
  productionChangeSuccessCount: string;
  /** 主机房名称 */
  mainRoom: string;
  /** 同城灾备机房名称 */
  localDrRoom: string;
  /** 同城灾备处理能力 */
  localDrCapacity: string;
  /** 异地灾备机房名称 */
  remoteDrRoom: string;
  /** 异地灾备处理能力 */
  remoteDrCapacity: string;
  /** 数据备份类型 */
  backupType: string;
  /** 数据备份类型自定义的值 */
  backupTypeValue: string;
  /** 数据备份频率 */
  backupFrequency: string;
  /** 备份验证频率 */
  backupVerifyFrequency: string;
  /** 系统备份能力等级 */
  backupLevel: string;
  /** 故障应对能力分级 */
  faultResponseLevel: string;
  /** 故障应对RTO */
  faultRto: string;
  /** 故障应对RPO */
  faultRpo: string;
  /** 灾难应对能力分级 */
  disasterResponseLevel: string;
  /** 灾难应对RTO */
  disasterRto: string;
  /** 灾难应对RPO */
  disasterRpo: string;
  /** 重大灾难应对能力分级 */
  majorDisasterResponseLevel: string;
  /** 重大灾难应对RTO */
  majorDisasterRto: string;
  /** 重大灾难应对RPO */
  majorDisasterRpo: string;
  /** 操作系统 */
  os: ProductNameVersion[];
  /** 数据库 */
  db: ProductNameVersion[];
  /** 中间件 */
  middleware: ProductNameVersion[];
  /** 中央处理器 */
  cpu: ProductNameVersion[];
  /** 云平台名称 */
  cloudVendor: string;
  /** 服务器厂商 */
  serverVendor: ProductName[];
  /** 业务日志留存时间 */
  businessLogRetention: string;
  /** 系统日志留存时间 */
  systemLogRetention: string;
  /** 是否属于交易结算类系统 */
  tradingSettlement: string;
  /** 系统类别 */
  systemCategories: string[];
  /** 年度压力测试次数 */
  stressTestCount: string;
  /** 最近一次测试时间 */
  lastTestDate: string;
  /** 峰值订单速率历史最大值-（证券交易所-交易系统） */
  peakOrderRateMax: string;
  /** 峰值订单速率历史最大值压力测试结果-（证券交易所-交易系统） */
  peakOrderRateMaxStressTestResult: string;
  /** 总订单笔数历史最大值-（证券交易所-交易系统） */
  totalOrderMax: string;
  /** 总订单笔数历史最大值压力测试结果-（证券交易所-交易系统） */
  totalOrderMaxStressTestResult: string;
  /** 总成交笔数历史最大值-（证券交易所-交易系统） */
  totalTradeMax: string;
  /** 总成交笔数历史最大值压力测试结果-（证券交易所-交易系统） */
  totalTradeMaxStressTestResult: string;
  /** 日结算量历史最大值-（中国结算/中国结算分公司-结算系统） */
  dailySettlementMax: string;
  /** 日结算量历史最大值压力测试结果-（中国结算/中国结算分公司-结算系统） */
  dailySettlementMaxStressTestResult: string;
  /** 日开户处理量历史最大值-（中国结算/中国结算分公司-开户系统） */
  dailyAccountOpenMax: string;
  /** 日开户处理量历史最大值压力测试结果-（中国结算/中国结算分公司-开户系统） */
  dailyAccountOpenMaxStressTestResult: string;
  /** 峰值订单速率历史最大值-（期货交易所-交易系统） */
  peakOrderRateMax2: string;
  /** 峰值订单速率历史最大值压力测试结果-（期货交易所-交易系统） */
  peakOrderRateMax2StressTestResult: string;
  /** 总订单笔数历史最大值-（期货交易所-交易系统） */
  totalOrderMax2: string;
  /** 总订单笔数历史最大值压力测试结果-（期货交易所-交易系统） */
  totalOrderMax2StressTestResult: string;
  /** 总成交笔数历史最大值-（期货交易所-交易系统） */
  totalTradeMax2: string;
  /** 总成交笔数历史最大值压力测试结果-（期货交易所-交易系统） */
  totalTradeMax2StressTestResult: string;
  /** 总成交笔数历史最大值-（期货交易所-结算系统） */
  totalTradeMax3: string;
  /** 总成交笔数历史最大值压力测试结果-（期货交易所-结算系统） */
  totalTradeMax3StressTestResult: string;
  /** 总持仓条数历史最大值-（期货交易所） */
  totalPositionMax: string;
  /** 日结算处理容量压力测试结果-（期货交易所） */
  dailySettlementCapacityStressTestResult: string;
  /** 日开户处理量历史最大值-（期货市场监控中心-开户系统） */
  dailyAccountOpenMax2: string;
  /** 日开户处理量历史最大值压力测试结果-（期货市场监控中心-开户系统） */
  dailyAccountOpenMax2StressTestResult: string;
  /** 漏洞扫描频率 */
  vulnScanFrequency: string;
  /** 漏洞扫描频率自定义的值 */
  vulnScanFrequencyValue: string;
  /** 渗透测试频率 */
  pentestFrequency: string;
  /** 渗透测试频率自定义的值 */
  pentestFrequencyValue: string;
  /** 重要信息系统应急演练 */
  emergencyDrill: EmergencyDrillInfo[];
}

export interface WebsiteDTO {
  /** 门户网站网址 */
  url: string;
  /** 开发模式 */
  devMode: string;
  /** 信息技术服务商名称 */
  vendorName: string;
  /** 信息技术服务商统一社会信用代码 */
  vendorCode: string;
  /** 防篡改系统供应商名称 */
  tamperProofVendorName: string;
  /** 防篡改系统供应商统一社会信用代码 */
  tamperProofVendorCode: string;
}

export interface AiModelInfo {
  /** 应用名称 */
  appName: string;
  /** 模型名称 */
  name: string;
  /** 建设模式 */
  buildMode: string;
  /** 是否国产 */
  isDomestic: string;
  /** 服务商名称 */
  vendorName: string;
  /** 信息技术服务商统一社会信用代码 */
  vendorCode: string;
  /** 主要功能 */
  mainFunction: string[];
  /** 主要功能自定义的值 */
  mainFunctionValue: string;
  /** 应用场景 */
  scenario: string[];
  /** 应用场景自定义的值 */
  scenarioValue: string;
  /** 应用服务模式（多选） */
  appMode: string[];
  /** 服务对象数量级 */
  serviceScale: string;
  /** 是否涉及交易执行 */
  tradingExecution: string;
  /** 如涉及交易，服务的客户量 */
  customerCount: string;
  /** 上线时间 */
  onlineDate: string;
  /** 是否开展安全评估 */
  securityAssessmentDone: string;
  /** 评估机构名称 */
  evaluationOrg: string;
  /** 评估机构统一社会信用代码，选填 */
  evaluationOrgCode: string;
  /** 评估时间 */
  evaluationDate: string;
  /** 评估结论 */
  evaluationResult: string;
  /** 是否已向监管部门备案 */
  filed: string;
  /** 备案编号 */
  filingNo: string;
  /** 备案日期 */
  filingDate: string;
}

export interface DataStorageSystemInfo {
  /** 数据主要存储的应用系统名称 */
  systemName: string;
  /** 该系统的等保定级 */
  protectionLevel: string;
}

export interface DataInteractionInfo {
  /** 与其他数据处理者的交互情况 */
  interaction: string;
  /** 其他数据处理者 */
  otherDataProcessor: string;
}

export interface ImportantDataInfo {
  /** 数据名称 */
  name: string;
  nameValue?: string;
  /** 数据分类 */
  category: string;
  /** 数据总量（GB） */
  totalGb: string;
  /** 个人信息总量（万条） */
  personalInfoTotal: string;
  /** 数据存储系统信息 */
  storageSystems: DataStorageSystemInfo[];
  /** 数据存储的云平台 */
  cloudPlatform: string;
  /** 数据存储的位置 */
  storageLocation: string;
  /** 与其他数据处理者的交互明细 */
  interactionDetails: DataInteractionInfo[];
  /** 是否涉及数据出境 */
  exportSecurityAssessmentFiled: string;
  /** 数据出境安全评估时间 */
  exportSecurityAssessmentDate: string;
  /** 是否开展数据安全风险评估 */
  riskAssessmentDone: string;
  /** 数据安全风险评估的时间 */
  riskAssessmentDate: string;
  /** 数据安全风险评估的机构名称 */
  riskAssessmentOrg: string;
  /** 数据安全风险评估的机构统一社会信用代码 */
  riskAssessmentOrgCode: string;
  /** 数据安全风险评估的结论 */
  riskAssessmentResult: string;
}

export interface LevelProtectionSystemInfo {
  /** 等级保护备案系统名称 */
  filedSystemName: string;
  /** 等级保护备案证书编号 */
  filingCertificateNo: string;
  /** 等级保护定级级别 */
  classificationLevel: string;
  /** 等级保护定级日期 */
  classificationDate: string;
  /** 等级保护测评报告日期 */
  assessmentReportDate: string;
}

export interface LevelProtectionDTO {
  /** 是否覆盖公司所有信息系统 */
  coversAllInformationSystems: string;
  /** 未定级系统名称 */
  systemNameLv0: string;
  /** 等保系统明细 */
  levelProtectionSystems: LevelProtectionSystemInfo[];
}

export interface CryptoAssessmentDTO {
  /** 等保三级及以上系统名称 */
  systemName: string;
  /** 开展商用密码应用安全评估情况 */
  assessmentDone: string;
  /** 商用密码应用安全评估机构 */
  assessmentOrg: string;
  /** 商用密码应用安全评估结果 */
  assessmentResult: string;
  /** 商用密码应用安全评估时间 */
  assessmentDate: string;
}

export interface CriticalAssessmentDTO {
  /** 关基保护评估机构 */
  assessmentOrg: string;
  /** 关基保护评估结果 */
  assessmentResult: string;
  /** 关基保护评估时间 */
  assessmentDate: string;
}

export interface CyberDrillDTO {
  /** 是否参加攻防演习 */
  participated: string;
  /** 攻防演习明细 */
  drillDetails: CyberDrillDetailDTO[];
}

export interface CyberDrillDetailDTO {
  /** 参加的攻防演习活动级别 */
  drillLevel: string;
  /** 攻防演习活动的起止时间 */
  drillPeriod: string;
  /** 攻防演习活动的成绩 */
  drillResult: string;
  /** 攻防演习活动的问题事项 */
  issues: string;
  /** 攻防演习活动的整改情况 */
  rectification: string;
  /** 整改情况填写方式 */
  rectificationType: "txt" | "file";
  /** 单个整改情况附件 */
  rectificationAttachment: WarnNoticeAttachmentDto | null;
}

export interface RiskAuditDTO {
  /** 信息技术审计类型 */
  type: string;
  /** 信息技术审计范围 */
  scope: string;
  /** 信息技术审计范围自定义值 */
  scopeValue: string;
  /** 信息技术审计覆盖时间范围 */
  period: string;
}

export interface ChangePlanDTO {
  /** 系统名称 */
  name: string;
  /** 是否为关键信息基础设施 */
  critical: string;
  /** 变更类型 */
  type: string;
  typeValue?: string;
  /** 变更内容 */
  content: string;
  /** 计划变更时间 */
  period: string;
}

export interface ChangeRecordDTO {
  /** 是否是年初计划变更事项 */
  yearStartPlannedChange: string;
  /** 重大变更类型 */
  type: string;
  typeValue?: string;
  /** 变更信息系统名称 */
  name: string;
  /** 重大变更原因及情况概述 */
  summary: string;
  /** 重大变更结果 */
  result: string;
  /** 是否紧急变更 */
  emergency: string;
  /** 实际变更时间 */
  actualPeriod: string;
}

export interface WarnNoticeAttachmentDto {
  /** 附件关联ID */
  attachmentId?: string;
  /** 文件ID */
  fileId: string;
  /** 文件名称 */
  fileName: string;
  /** 文件类型 */
  fileType: string;
  /** 文件大小 */
  fileSize: number;
  /** 文件访问地址 */
  fileUrl: string;
}

/** 保存与查询使用相同的数据形状。字段是否必填由保存/提交阶段分别决定。 */
export interface CategoryDataMap {
  "1010000": OrgBasicInfoDTO;
  "1020100": StaffInput;
  "1020200": ItGovCommittee;
  "1020300": ItLeaderInfo;
  "1020400": DepartmentDutyInfo[];
  "1030000": CapitalInvestmentDTO;
  "1120100": ComputerRoomDTO[];
  "1120200": CloudPlatformInfo[];
  "1120300": InternetResourceInfoDTO;
  "1120400": NetDeviceInfo[];
  "1120500": NetworkSecurityProtectionInfo;
  "1060000": ImportantSystemInfo[];
  "1080000": WebsiteDTO[];
  "1090000": AiModelInfo[];
  "1100000": ImportantDataInfo[];
  "2010100": LevelProtectionDTO;
  "2010200": CryptoAssessmentDTO[];
  "2010300": CriticalAssessmentDTO[];
  "2010400": CyberDrillDTO;
  "2010500": RiskAuditDTO[];
  "2020100": ChangePlanDTO[];
  "2020200": ChangeRecordDTO[];
  "3010000": WarnNoticeAttachmentDto[];
}

export type CategoryCode = keyof CategoryDataMap;
export type CategoryData = CategoryDataMap[CategoryCode];
