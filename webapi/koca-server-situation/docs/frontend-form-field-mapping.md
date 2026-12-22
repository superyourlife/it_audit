# 填报表单编码与字段映射

更新日期为 2026-12-21。本文以基金公司为主要填报场景，并注明其他机构专属字段的适用范围。

本文件用于前端表单开发、保存参数组装和查询结果回显。
以当前后端 `SaveVo`、`DataReportCategoryConstants`、表单 DTO 为字段依据，
以 `IndicatorReportExportConfigUtil` 和保存校验分支交叉核对表单结构；
后端字典代码依据当前前端表单配置 `formFields` 核对，旧页面映射供排查历史适配差异。

## 1. 阅读约定

| 名称 | 含义 | 示例 |
| --- | --- | --- |
| 表单编码 | 请求顶层 `categoryCode`，决定 `data` 的对象或列表类型 | `1020100` |
| 表单字段 | `data` 内真正使用的英文 JSON 属性，区分大小写 | `itEmployees` |
| 字段名称 | 通常取 DTO 的 `@Schema(description)`。压力测试指标按前端 `formFields` 的标签展示单位及适用范围 | IT人员总人数 |
| 指标编码 | DTO 字段的 `@IndicatorCode`，不是 JSON 属性名 | `1020102` |
| 字典代码 | 填写字段使用的后端字典代码。`-` 表示无后端字典，包含前端配置为七位纯数字或使用固定“是”“否”选项的字段 | `ROOM_OPERATE_MODE` |
| 字典代码有无父级 | `有` 表示前端按父子层级处理该字典。平铺字典标 `无`，无后端字典时标 `-` | `COMPUTER_ROOM_LEVEL` 为 `有` |
| 字段路径 | 用 `[]` 表示数组元素，仅为文档记法，不是应提交的属性名 | `data[].storageSystems[].systemName` |
| 记录属性 | 后端年度/实时记录模型存储该表单的属性，仅供定位 | `staffInput` |

- 仅对象表单使用 `data: { ... }`；列表表单使用 `data: [{ ... }]`，只有一条也保留数组。
- 指标编码展示注解原值；`-` 表示字段没有直接注解，不表示可以删除该字段。
- `os`、`db` 等字符串指标标记按源码原样展示，不能猜测或补造数值型指标编码。
- TypeScript 类型描述数据形状，不代表所有字段都必填；提交要求和联动条件见每节说明。
- 前端数值输入框最终应按 DTO 类型组装参数：人数、次数、金额等绝大多数为 `string`。
- 字符串无值常用 `""`，数组无值常用 `[]`；能否留空仍以对应表单校验和实际填报场景为准。
- 本文件说明代码现状，不代表所有兼容入口、数据库字典或前端页面已完成迁移。

## 2. 统一保存参数

后端接口：`POST /api/data-report/data/save`。
现有前端 `url.config.ts` 还叠加了 `it-situation/` 模块前缀，继续复用现有请求封装，不在组件中另写完整地址。

```ts
interface SaveFormRequest<T> {
  categoryCode: string;
  categoryName: string;
  data: T;
  noticeId?: string | null;
  title?: string;
  reportYear?: string;
}
```

| 字段 | 名称 | 类型 | 说明 |
| --- | --- | --- | --- |
| `categoryCode` | 表单代码 | `string` | 后端 `@NotBlank`；取下方当前表单编码 |
| `categoryName` | 一级分类名称 | `string` | 与当前表单对应；Schema 标记必填，但未加 `@NotBlank` |
| `data` | 当前表单的指标数据 | 对象或数组 | 按表单映射组装原生 JSON，不要 `JSON.stringify(data)` |
| `noticeId` | 通知ID | `string \| null` | 主动报送时可省略或传空值，年度报送时必须传非空的通知ID |
| `title` | 标题 | `string` | 首次主动报送必传，最长 64 个字符 |
| `reportYear` | 报送年度 | `string` | 首次主动报送必传，格式为 `yyyy`，例如 `"2026"` |

主动报送保存时，如果 `noticeId` 为空，前端调用 `GET /api/data-report/data/needCreateRealtimeTask` 判断是否需要新建任务。

| 保存场景 | 前端传参 | 后端处理 |
| --- | --- | --- |
| 首次主动报送（接口返回 `true`） | 省略 `noticeId` 或传空值，必须传 `title` 和 `reportYear` | 生成新的 `noticeId` |
| 非首次主动报送 | 可传已有的 `noticeId`，可省略 `title` 和 `reportYear` | `noticeId` 为空时查询已有主动报送任务的 `noticeId` |
| 年度报送 | 必须传当前任务的非空 `noticeId`，可省略 `title` 和 `reportYear` | 按传入的 `noticeId` 保存 |

当前前端保存封装会将省略或为 `null` 的 `noticeId` 转成 `""`。

以下是年度报送中的人员投入保存示例。

```json
{
  "categoryCode": "1020100",
  "categoryName": "人员投入",
  "noticeId": "12345",
  "data": {
    "employees": "500",
    "itEmployees": "65",
    "itEmployeesRemark": "",
    "securityEmployees": "12",
    "securityEmployeesRemark": "",
    "outsourcingEmployees": "20",
    "trainingCount": "6"
  }
}
```

注意：

- 保存接口的请求类型为 `SaveVo`。
- `orgType = "基金公司"` 是后端校验使用的机构上下文，不需要给每个业务 DTO 添加 `orgType`。
  机构基本信息 DTO 自身的 `orgType` 字段除外。
- “保存”与“提交审核”不同：保存执行格式、长度和部分联动校验，提交进一步检查必填。
  前端不应以一次保存成功推断可以提交全部表单。
- `getReportFormList` 返回的 `onlyRead` 为 `Y` 时只读、`N` 时可编辑；组件应沿用页面的权限控制。

## 3. 当前表单索引

以下“定期/变更”直接依据后端年度、实时分类配置，不代表前端定时器行为。
记录属性用于定位后端记录，不应包成 `data.staffInput` 等额外层级。

<!-- FORM_INDEX_START -->
| 表单编码 | 表单名称 | data 对应类型 | 填报频率 | 记录属性 |
| --- | --- | --- | --- | --- |
| [1010000](#form-1010000) | 机构基本信息 | `OrgBasicInfoDTO` | 变更 | `orgInfo` |
| [1020100](#form-1020100) | 人员投入 | `StaffInput` | 定期 | `staffInput` |
| [1020200](#form-1020200) | 信息技术治理委员会或类似机构 | `ItGovCommittee` | 定期 | `itGovCommittee` |
| [1020300](#form-1020300) | 分管信息技术的公司领导 | `ItLeaderInfo` | 变更 | `itExecutive` |
| [1020400](#form-1020400) | 信息科技部门信息 | `List<DepartmentDutyInfo>` | 变更 | `itDeptInfo` |
| [1030000](#form-1030000) | 资金投入 | `CapitalInvestmentDTO` | 定期 | `fundInvest` |
| [1120100](#form-1120100) | 机房 | `List<ComputerRoomDTO>` | 变更 | `machineRoom` |
| [1120200](#form-1120200) | 云平台 | `List<CloudPlatformInfo>` | 变更 | `cloudPlatform` |
| [1120300](#form-1120300) | 互联网资源信息 | `InternetResourceInfoDTO` | 变更 | `internetRes` |
| [1120400](#form-1120400) | 网络设备 | `List<NetDeviceInfo>` | 变更 | `networkDevice` |
| [1120500](#form-1120500) | 网络安全防护 | `NetworkSecurityProtectionInfo` | 变更 | `networkSecurity` |
| [1060000](#form-1060000) | 重要信息系统 | `List<ImportantSystemInfo>` | 定期 | `importantSystem` |
| [1080000](#form-1080000) | 门户网站 | `List<WebsiteDTO>` | 变更 | `website` |
| [1090000](#form-1090000) | 生成式人工智能（大语言模型） | `List<AiModelInfo>` | 变更 | `aiModel` |
| [1100000](#form-1100000) | 重要及核心数据 | `List<ImportantDataInfo>` | 定期 | `importantData` |
| [2010100](#form-2010100) | 网络安全等级保护 | `LevelProtectionDTO` | 变更 | `levelProtect` |
| [2010200](#form-2010200) | 商用密码应用安全评估 | `List<CryptoAssessmentDTO>` | 变更 | `cryptoAssess` |
| [2010300](#form-2010300) | 关基保护评估情况 | `List<CriticalAssessmentDTO>` | 变更 | `ciiProtect` |
| [2010400](#form-2010400) | 攻防演习情况 | `CyberDrillDTO` | 变更 | `attackDefense` |
| [2010500](#form-2010500) | 信息技术审计 | `List<RiskAuditDTO>` | 定期 | `riskAudit` |
| [2020100](#form-2020100) | 年度重大变更计划 | `List<ChangePlanDTO>` | 定期 | `systemChangePlan` |
| [2020200](#form-2020200) | 重大变更记录 | `List<ChangeRecordDTO>` | 变更 | `systemChange` |
| [3010000](#form-3010000) | 其他 | `List<WarnNoticeAttachmentDto>` | 定期 | `other` |

<!-- FORM_INDEX_END -->

## 4. 表单字段明细

字段、名称、类型和指标码依据后端 DTO，涵盖容器和嵌套明细。后端字典代码按表单编码和字段路径匹配前端配置。
`COMPUTER_ROOM_LEVEL`、`SYS_BUSINESS_TYPE`、`IT_AUDIT_SCOPE` 在前端配置中按父子层级展示。

各节“样例数据”只展示统一保存参数中的 data 值，不包含 categoryCode、categoryName、noticeId 等请求外层字段。样例采用虚构的基金公司数据，字典字段仍须以字典接口返回的实际条目为准。

<!-- FORM_DETAILS_START -->
<a id="form-1010000"></a>

### 1010000 机构基本信息

data：`OrgBasicInfoDTO`；单对象；DTO：[OrgBasicInfoDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/OrgBasicInfoDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.orgCode` | 机构代码 | `string` | - | - | - |
| `data.orgFullName` | 机构名称 | `string` | `1010101` | - | - |
| `data.orgShortName` | 机构简称 | `string` | `1010102` | - | - |
| `data.unifiedSocialCreditCode` | 统一社会信用代码 | `string` | `1010103` | - | - |
| `data.orgType` | 机构类型 | `string` | `1010104` | - | - |
| `data.establishmentDate` | 机构成立日期 | `string` | `1010105` | - | - |
| `data.registeredCapital` | 机构注册资本（万元） | `string` | `1010106` | - | - |
| `data.regionName` | 所属证监局名称 | `string` | `1010107` | - | - |
| `data.haveSub` | 是否有科技子公司 | `string`（前端固定“是”或“否”） | `1010108` | - | - |
| `data.companyName` | 科技子公司名称 | `string[]` | `1010109` | - | - |
| `data.isCiUnit` | 是否为关基单位 | `string` | - | - | - |

**提交与格式要点**

- 提交要求机构名称、简称、信用代码、机构类型上下文、成立日期、注册资本、证监局名称、是否有科技子公司。
- 成立日期为 `yyyy-MM-dd`，注册资本为大于0的数字字符串；此 DTO 未按 USCC 格式校验信用代码。
- `haveSub = "是"` 时 `companyName` 非空且每项非空；为“否”时列表必须为空。
- `orgCode`、`isCiUnit` 在当前 DTO 的提交逻辑中未设置必填；`orgType` 同名参数问题见待确认项。

<a id="sample-1010000"></a>

**样例数据**

```json
{
  "orgCode": "FUND-SAMPLE-001",
  "orgFullName": "深圳示例基金管理有限公司",
  "orgShortName": "示例基金",
  "unifiedSocialCreditCode": "91440300MA5ABCDE01",
  "orgType": "基金公司",
  "establishmentDate": "2010-05-18",
  "registeredCapital": "10000.00",
  "regionName": "深圳证监局",
  "haveSub": "否",
  "companyName": [],
  "isCiUnit": "否"
}
```

<a id="form-1020100"></a>

### 1020100 人员投入

data：`StaffInput`；单对象；DTO：[StaffInput.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/StaffInput.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.employees` | 公司正式员工总人数 | `string` | `1020101` | - | - |
| `data.itEmployees` | IT人员总人数 | `string` | `1020102` | - | - |
| `data.itEmployeesRemark` | IT人员总人数-备注 | `string` | - | - | - |
| `data.securityEmployees` | 网络安全人员人数 | `string` | `1020103` | - | - |
| `data.securityEmployeesRemark` | 网络安全人员人数-备注 | `string` | - | - | - |
| `data.outsourcingEmployees` | IT常驻外包人员总数 | `string` | `1020106` | - | - |
| `data.trainingCount` | 面向公司全体员工的信息安全培训次数 | `string` | `1020107` | - | - |

**提交与格式要点**

- `employees` 提交必填且为正整数字符串；`itEmployees`、`securityEmployees`、`outsourcingEmployees`、`trainingCount` 提交必填且为非负整数字符串。
- `itEmployees = "0"` 时 `itEmployeesRemark` 必填；`securityEmployees = "0"` 时 `securityEmployeesRemark` 必填，保存时也会校验。
- 备注字段是独立 JSON 属性。对应人数为 `"0"` 时，指标转换写入原指标 `1020102` 或 `1020103` 的 `remark`，Excel 在人数列后展示备注。

<a id="sample-1020100"></a>

**样例数据**

```json
{
  "employees": "500",
  "itEmployees": "65",
  "itEmployeesRemark": "",
  "securityEmployees": "12",
  "securityEmployeesRemark": "",
  "outsourcingEmployees": "20",
  "trainingCount": "6"
}
```

<a id="form-1020200"></a>

### 1020200 信息技术治理委员会或类似机构

data：`ItGovCommittee`；单对象；DTO：[ItGovCommittee.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ItGovCommittee.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.committeeMembers` | 委员会总人数 | `string` | `1020201` | - | - |
| `data.committeeItMembers` | 委员会中信息技术相关人员人数 | `string` | `1020202` | - | - |
| `data.committeeMeetingCount` | 委员会会议次数 | `string` | `1020203` | - | - |
| `data.committeeMeetings` | 委员会会议信息 | `CommitteeMeetingInfo[]` | - | - | - |
| `data.committeeMeetings[].time` | 委员会会议时间 | `string` | `1020204` | - | - |
| `data.committeeMeetings[].mainTopics` | 委员会会议主要议题 | `string` | `1020205` | - | - |

**提交与格式要点**

- 三个统计字段提交必填，当前规则均要求正整数字符串，不能填0。
- `committeeMeetings` 在 DTO 中未强制列表非空；但提供明细时，每条的 `time`、`mainTopics` 提交必填。
- `time` 为 `yyyy-MM-dd`；`mainTopics` 最多50字符。建议会议次数与列表条数一致，这不是当前 DTO 的显式相等校验。

<a id="sample-1020200"></a>

**样例数据**

```json
{
  "committeeMembers": "9",
  "committeeItMembers": "4",
  "committeeMeetingCount": "3",
  "committeeMeetings": [
    {
      "time": "2026-03-20",
      "mainTopics": "审议年度信息技术预算与核心系统升级计划"
    },
    {
      "time": "2026-06-19",
      "mainTopics": "审议信息安全风险评估与灾备演练方案"
    },
    {
      "time": "2026-09-18",
      "mainTopics": "审议基金交易系统容量与年度审计整改情况"
    }
  ]
}
```

<a id="form-1020300"></a>

### 1020300 分管信息技术的公司领导

data：`ItLeaderInfo`；单对象；DTO：[ItLeaderInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ItLeaderInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.name` | 姓名 | `string` | `1020301` | - | - |
| `data.position` | 职务 | `string` | `1020302` | - | - |
| `data.workPhone` | 工作电话 | `string` | `1020303` | - | - |
| `data.mobilePhone` | 手机 | `string` | `1020304` | - | - |
| `data.email` | 邮箱 | `string` | `1020305` | - | - |

**提交与格式要点**

- 当前五个字段提交全部必填；`workPhone` 按 PHONE，`mobilePhone` 按中国大陆手机号，`email` 按邮箱格式校验。
- 该表单是单对象，不携带部门列表；没有旧版两个任职年限字段。

<a id="sample-1020300"></a>

**样例数据**

```json
{
  "name": "测试负责人甲",
  "position": "副总经理兼首席信息官",
  "workPhone": "0755-00000001",
  "mobilePhone": "13800000001",
  "email": "it-leader@example.com"
}
```

<a id="form-1020400"></a>

### 1020400 信息科技部门信息

data：`List<DepartmentDutyInfo>`；数组；DTO：[DepartmentDutyInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/DepartmentDutyInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].name` | 部门名称 | `string` | `1020401` | - | - |
| `data[].type` | 部门职责类型 | `string[]` | `1020402` | `DEPT_DUTY_TYPE` | 无 |
| `data[].description` | 部门职责简要描述 | `string` | `1020403` | - | - |
| `data[].ownerName` | 部门责任人姓名 | `string` | `1020404` | - | - |
| `data[].ownerPosition` | 部门责任人职务 | `string` | `1020405` | - | - |
| `data[].ownerWorkPhone` | 部门责任人工作电话 | `string` | `1020406` | - | - |
| `data[].ownerPhone` | 部门责任人手机 | `string` | `1020407` | - | - |
| `data[].ownerEmail` | 部门责任人邮箱 | `string` | `1020408` | - | - |

**提交与格式要点**

- 除 `description` 外，当前条目的其他字段提交必填；`type` 为非空字符串数组。
- `description` 最多100字符；负责人工作电话、手机、邮箱分别做格式校验。
- `type` 取部门职责字典项名称，不是把多选结果拼成逗号字符串。

<a id="sample-1020400"></a>

**样例数据**

```json
[
  {
    "name": "信息技术部",
    "type": [
      "开发",
      "运维",
      "测试"
    ],
    "description": "负责基金投资交易、份额登记与估值核算系统的研发测试、生产运维和灾备管理。",
    "ownerName": "测试负责人乙",
    "ownerPosition": "信息技术部总经理",
    "ownerWorkPhone": "0755-00000002",
    "ownerPhone": "13800000002",
    "ownerEmail": "it-department@example.com"
  },
  {
    "name": "信息安全部",
    "type": [
      "网络和信息安全"
    ],
    "description": "负责网络安全防护、数据安全、漏洞管理、安全监测与应急响应。",
    "ownerName": "测试负责人丙",
    "ownerPosition": "信息安全部总经理",
    "ownerWorkPhone": "0755-00000003",
    "ownerPhone": "13800000003",
    "ownerEmail": "security-department@example.com"
  }
]
```

<a id="form-1030000"></a>

### 1030000 资金投入

data：`CapitalInvestmentDTO`；单对象；DTO：[CapitalInvestmentDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/CapitalInvestmentDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.lastYearItInvestmentAmount` | 年度信息技术投入总金额（万元） | `string` | `1030101` | - | - |
| `data.lastYearItInvestmentAmountRemark` | 年度信息技术投入总金额（万元）-备注 | `string` | - | - | - |
| `data.lastYearNetProfit` | 年度净利润（万元） | `string` | `1030102` | - | - |
| `data.lastYearOperatingIncome` | 年度营业收入（万元） | `string` | `1030103` | - | - |
| `data.lastYearNetworkSecurityInvestment` | 年度网络安全投入（万元） | `string` | `1030104` | - | - |
| `data.lastYearNetworkSecurityInvestmentRemark` | 年度网络安全投入（万元）-备注 | `string` | - | - | - |
| `data.itAssetTotalValue` | IT资产总值（万元） | `string` | `1030105` | - | - |

**提交与格式要点**

- 五个金额字段提交必填；金额均为恰好两位小数的字符串，净利润允许负数，其他金额不允许负数。
- 两个备注字段只有对应金额为 `"0.00"` 时才能有值；非零金额时必须为空。
- 资金单位为万元。对应金额为 `"0.00"` 时，指标转换写入原指标 `1030101` 或 `1030104` 的 `remark`，Excel 在金额列后展示备注。

<a id="sample-1030000"></a>

**样例数据**

```json
{
  "lastYearItInvestmentAmount": "3600.00",
  "lastYearItInvestmentAmountRemark": "",
  "lastYearNetProfit": "28000.00",
  "lastYearOperatingIncome": "95000.00",
  "lastYearNetworkSecurityInvestment": "650.00",
  "lastYearNetworkSecurityInvestmentRemark": "",
  "itAssetTotalValue": "8200.00"
}
```

<a id="form-1120100"></a>

### 1120100 机房

data：`List<ComputerRoomDTO>`；数组；DTO：[ComputerRoomDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ComputerRoomDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].roomName` | 机房名称 | `string` | `1120101` | - | - |
| `data[].roomLevels` | 机房等级 | `DictionaryLevel[]` | `1120102` | `COMPUTER_ROOM_LEVEL` | 有 |
| `data[].roomLevels[].itemName` | 条目名称 | `string` | - | - | - |
| `data[].roomLevels[].parentItemName` | 父级条目名称 | `string` | - | - | - |
| `data[].operateMode` | 机房运营模式 | `string` | `1120103` | `ROOM_OPERATE_MODE` | 无 |
| `data[].address` | 机房地址 | `string` | `1120104` | - | - |
| `data[].cabinetCount` | 机柜数量 | `string` | `1120105` | - | - |

**提交与格式要点**

- `roomName`、`roomLevels`、`operateMode`、`address` 提交必填；等级列表每项 `itemName` 必须非空。
- `cabinetCount` 当前未强制提交必填；有值时为非负整数字符串。
- 等级是对象数组而非名称数组；运营模式可参考自建、行业内托管、行业外托管，最终以实际字典为准。

<a id="sample-1120100"></a>

**样例数据**

```json
[
  {
    "roomName": "深圳示例主机房",
    "roomLevels": [
      {
        "itemName": "A级",
        "parentItemName": "国标"
      }
    ],
    "operateMode": "自建",
    "address": "深圳市南山区科技园示例路1号",
    "cabinetCount": "120"
  },
  {
    "roomName": "深圳示例同城灾备机房",
    "roomLevels": [
      {
        "itemName": "B级",
        "parentItemName": "国标"
      }
    ],
    "operateMode": "行业内托管",
    "address": "深圳市福田区示例路2号",
    "cabinetCount": "80"
  }
]
```

<a id="form-1120200"></a>

### 1120200 云平台

data：`List<CloudPlatformInfo>`；数组；DTO：[CloudPlatformInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/CloudPlatformInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].cloudName` | 云名称 | `string` | `1120201` | - | - |
| `data[].cloudType` | 云类型 | `string` | `1120202` | `CLOUD_TYPE` | 无 |
| `data[].brand` | 云平台信息技术服务商名称 | `string` | `1120203` | `CLOUD_VENDOR` | 无 |
| `data[].brandValue` | 云平台信息技术服务商名称自定义值 | `string` | - | - | - |
| `data[].creditCode` | 云平台信息技术服务商统一社会信用代码 | `string` | `1120204` | - | - |
| `data[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120205` | - | - |

**提交与格式要点**

- `cloudName`、`cloudType`、`brand` 提交必填。
- `brand = "其他"` 时显示 `creditCode`，`brandValue`、`creditCode` 和 `isDomestic` 提交必填。信用代码有值时按 18 位 USCC 字符集校验。
- `isDomestic` 默认隐藏，切换服务商时清空当前行的值。

<a id="sample-1120200"></a>

**样例数据**

```json
[
  {
    "cloudName": "基金生产私有云",
    "cloudType": "私有云",
    "brand": "其他",
    "brandValue": "深圳测试云科技有限公司",
    "creditCode": "91440300MA5ABCDE01",
    "isDomestic": "是"
  },
  {
    "cloudName": "基金灾备私有云",
    "cloudType": "私有云",
    "brand": "其他",
    "brandValue": "上海测试云科技有限公司",
    "creditCode": "91310115MA1ABCDE02",
    "isDomestic": "是"
  }
]
```

<a id="form-1120300"></a>

### 1120300 互联网资源信息

data：`InternetResourceInfoDTO`；单对象；DTO：[InternetResourceInfoDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/InternetResourceInfoDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.exitAddresses` | 互联网出口地址明细 | `InternetExitAddress[]` | - | - | - |
| `data.exitAddresses[].addressSegment` | 互联网出口地址 | `string` | `1120301` | - | - |
| `data.exitAddresses[].addressRemark` | 地址备注 | `string`（选填） | `1120303` | - | - |
| `data.mainDomain[]` | 互联网主域名 | `string`（`mainDomain` 为 `string[]`） | `1120302` | - | - |

**提交与格式要点**

- 两组明细分别维护，允许条数不同，空列表提交为 `[]`。每个地址、地址备注和域名长度最多 500 字。
- 地址备注填报说明为「如有互联网出口地址备注信息，请填写」。
- 下载生成同一工作簿内的「互联网出口地址」和「互联网主域名」两个工作表。


<a id="sample-1120300"></a>

**样例数据**

```json
{
  "exitAddresses": [
    {
      "addressSegment": "192.0.2.0/28",
      "addressRemark": "总部互联网出口"
    },
    {
      "addressSegment": "198.51.100.0/28",
      "addressRemark": "灾备互联网出口"
    }
  ],
  "mainDomain": [
    "example.com",
    "example.net"
  ]
}
```

<a id="form-1120400"></a>

### 1120400 网络设备

data：`List<NetDeviceInfo>`；数组；DTO：[NetDeviceInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/NetDeviceInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].type` | 网络设备类型 | `string` | `1120401` | `NETWORK_DEVICE_TYPE` | 无 |
| `data[].typeValue` | 网络设备类型自定义的值 | `string` | - | - | - |
| `data[].vendor` | 网络设备供应商名称 | `string` | `1120402` | `NETWORK_DEV_VENDOR` | 无 |
| `data[].vendorValue` | 网络设备供应商名称自定义值 | `string` | - | - | - |
| `data[].creditCode` | 网络设备供应商统一社会信用代码 | `string` | `1120403` | - | - |
| `data[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120404` | - | - |

**提交与格式要点**

- 每条 `type`、`vendor` 提交必填。
- 网络设备类型选择“其他”时显示 `typeValue`，自定义值最多 500 字，提交必填。取消选择会清空自定义值，指标转换将有效值写入 `1120401` 的 `remark`，Excel 在网络设备类型后追加一列。
- `vendor = "其他"` 时显示 `creditCode`，`vendorValue`、`creditCode` 和 `isDomestic` 提交必填。信用代码有值时按 18 位 USCC 字符集校验，切换供应商时清空当前行的信用代码和 `isDomestic`。

<a id="sample-1120400"></a>

**样例数据**

```json
[
  {
    "type": "交换机",
    "typeValue": "",
    "vendor": "其他",
    "vendorValue": "深圳测试网络设备有限公司",
    "creditCode": "91440300MA5ABCDE01",
    "isDomestic": "是"
  },
  {
    "type": "路由器",
    "typeValue": "",
    "vendor": "其他",
    "vendorValue": "上海测试网络设备有限公司",
    "creditCode": "91310115MA1ABCDE02",
    "isDomestic": "是"
  }
]
```

<a id="form-1120500"></a>

### 1120500 网络安全防护

data：`NetworkSecurityProtectionInfo`；单对象；DTO：[NetworkSecurityProtectionInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/NetworkSecurityProtectionInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.networkSecurityProducts` | 网络安全产品 | `NetworkSecurityProductInfo[]` | - | - | - |
| `data.networkSecurityProducts[].networkSecurityType` | 网络安全产品类型 | `string` | `1120501` | `NETWORK_SEC_DEVICE_TYPE` | 无 |
| `data.networkSecurityProducts[].networkSecurityVendor` | 网络安全产品供应商名称 | `string` | `1120502` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.networkSecurityProducts[].networkSecurityVendorValue` | 网络安全产品供应商名称自定义值 | `string` | - | - | - |
| `data.networkSecurityProducts[].networkSecurityCreditCode` | 网络安全产品供应商统一社会信用代码 | `string` | `1120503` | - | - |
| `data.networkSecurityProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120525` | - | - |
| `data.endpointSecurityProducts` | 主机/终端安全产品 | `EndpointSecurityProductInfo[]` | - | - | - |
| `data.endpointSecurityProducts[].endpointSecurityType` | 主机/终端安全产品类型 | `string` | `1120504` | `HOST_SEC_TYPE` | 无 |
| `data.endpointSecurityProducts[].endpointSecurityVendor` | 主机/终端安全产品供应商名称 | `string` | `1120505` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.endpointSecurityProducts[].endpointSecurityVendorValue` | 主机/终端安全产品供应商名称自定义值 | `string` | - | - | - |
| `data.endpointSecurityProducts[].endpointSecurityCreditCode` | 主机/终端安全产品供应商统一社会信用代码 | `string` | `1120506` | - | - |
| `data.endpointSecurityProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120526` | - | - |
| `data.dataSecurityProducts` | 数据安全产品 | `DataSecurityProductInfo[]` | - | - | - |
| `data.dataSecurityProducts[].dataSecurityType` | 数据安全产品类型 | `string` | `1120507` | `DATA_SEC_TYPE` | 无 |
| `data.dataSecurityProducts[].dataSecurityVendor` | 数据安全产品供应商名称 | `string` | `1120508` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.dataSecurityProducts[].dataSecurityVendorValue` | 数据安全产品供应商名称自定义值 | `string` | - | - | - |
| `data.dataSecurityProducts[].dataSecurityCreditCode` | 数据安全产品供应商统一社会信用代码 | `string` | `1120509` | - | - |
| `data.dataSecurityProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120527` | - | - |
| `data.developmentSecurityProducts` | 开发安全产品 | `DevelopmentSecurityProductInfo[]` | - | - | - |
| `data.developmentSecurityProducts[].developmentSecurityType` | 开发安全产品类型 | `string` | `1120510` | `DEVELOP_SEC_TYPE` | 无 |
| `data.developmentSecurityProducts[].developmentSecurityVendor` | 开发安全产品供应商名称 | `string` | `1120511` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.developmentSecurityProducts[].developmentSecurityVendorValue` | 开发安全产品供应商名称自定义值 | `string` | - | - | - |
| `data.developmentSecurityProducts[].developmentSecurityCreditCode` | 开发安全产品供应商统一社会信用代码 | `string` | `1120512` | - | - |
| `data.developmentSecurityProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120528` | - | - |
| `data.cloudSecurityProducts` | 云安全产品 | `CloudSecurityProductInfo[]` | - | - | - |
| `data.cloudSecurityProducts[].cloudSecurityType` | 云安全产品类型 | `string` | `1120513` | `CLOUD_SEC_TYPE` | 无 |
| `data.cloudSecurityProducts[].cloudSecurityVendor` | 云安全产品供应商名称 | `string` | `1120514` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.cloudSecurityProducts[].cloudSecurityVendorValue` | 云安全产品供应商名称自定义值 | `string` | - | - | - |
| `data.cloudSecurityProducts[].cloudSecurityCreditCode` | 云安全产品供应商统一社会信用代码 | `string` | `1120515` | - | - |
| `data.cloudSecurityProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120529` | - | - |
| `data.applicationSecurityProducts` | 应用安全产品 | `ApplicationSecurityProductInfo[]` | - | - | - |
| `data.applicationSecurityProducts[].applicationSecurityType` | 应用安全产品类型 | `string` | `1120516` | `APP_SEC_TYPE` | 无 |
| `data.applicationSecurityProducts[].applicationSecurityVendor` | 应用安全产品供应商名称 | `string` | `1120517` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.applicationSecurityProducts[].applicationSecurityVendorValue` | 应用安全产品供应商名称自定义值 | `string` | - | - | - |
| `data.applicationSecurityProducts[].applicationSecurityCreditCode` | 应用安全产品供应商统一社会信用代码 | `string` | `1120518` | - | - |
| `data.applicationSecurityProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120530` | - | - |
| `data.securityManagementOperationProducts` | 安全管理和运营产品 | `SecurityManagementOperationProductInfo[]` | - | - | - |
| `data.securityManagementOperationProducts[].securityManagementOperationType` | 安全管理和运营产品类型 | `string` | `1120519` | `SEC_OPERA_TYPE` | 无 |
| `data.securityManagementOperationProducts[].securityManagementOperationVendor` | 安全管理和运营产品供应商名称 | `string` | `1120520` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.securityManagementOperationProducts[].securityManagementOperationVendorValue` | 安全管理和运营产品供应商名称自定义值 | `string` | - | - | - |
| `data.securityManagementOperationProducts[].securityManagementOperationCreditCode` | 安全管理和运营产品供应商统一社会信用代码 | `string` | `1120521` | - | - |
| `data.securityManagementOperationProducts[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120531` | - | - |
| `data.securityServices` | 安全服务 | `SecurityServiceInfo[]` | - | - | - |
| `data.securityServices[].securityServiceType` | 安全服务类型 | `string` | `1120522` | `SEC_SER_TYPE` | 无 |
| `data.securityServices[].securityServiceVendor` | 安全服务供应商名称 | `string` | `1120523` | `NETWORK_SEC_DEVICE_VENDOR` | 无 |
| `data.securityServices[].securityServiceVendorValue` | 安全服务供应商名称自定义值 | `string` | - | - | - |
| `data.securityServices[].securityServiceCreditCode` | 安全服务供应商统一社会信用代码 | `string` | `1120524` | - | - |
| `data.securityServices[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1120532` | - | - |

**提交与格式要点**

- 顶层是单对象，内部8个数组在提交时全部要求非空，每个数组元素也不能为 null。
- 每类元素的类型字段、供应商名称字段提交必填。供应商为“其他”时显示对应信用代码，自定义名称、信用代码和 `isDomestic`（是否国产）提交必填。
- 供应商为“其他”且信用代码有值时，按 18 位 USCC 字符集校验。八类明细分别使用各自的字段和供应商。

<a id="sample-1120500"></a>

**样例数据**

```json
{
  "networkSecurityProducts": [
    {
      "networkSecurityType": "防火墙",
      "networkSecurityTypeValue": "",
      "networkSecurityVendor": "其他",
      "networkSecurityVendorValue": "深圳测试安全科技有限公司",
      "networkSecurityCreditCode": "91440300MA5ABCDE01",
      "isDomestic": "是"
    }
  ],
  "endpointSecurityProducts": [
    {
      "endpointSecurityType": "终端检测与响应",
      "endpointSecurityTypeValue": "",
      "endpointSecurityVendor": "其他",
      "endpointSecurityVendorValue": "深圳测试安全科技有限公司",
      "endpointSecurityCreditCode": "91440300MA5ABCDE01",
      "isDomestic": "是"
    }
  ],
  "dataSecurityProducts": [
    {
      "dataSecurityType": "数据库审计",
      "dataSecurityTypeValue": "",
      "dataSecurityVendor": "其他",
      "dataSecurityVendorValue": "深圳测试安全科技有限公司",
      "dataSecurityCreditCode": "91440300MA5ABCDE01",
      "isDomestic": "是"
    }
  ],
  "developmentSecurityProducts": [
    {
      "developmentSecurityType": "源代码安全检测",
      "developmentSecurityTypeValue": "",
      "developmentSecurityVendor": "其他",
      "developmentSecurityVendorValue": "深圳测试安全科技有限公司",
      "developmentSecurityCreditCode": "91440300MA5ABCDE01",
      "isDomestic": "是"
    }
  ],
  "cloudSecurityProducts": [
    {
      "cloudSecurityType": "云安全资源池",
      "cloudSecurityTypeValue": "",
      "cloudSecurityVendor": "其他",
      "cloudSecurityVendorValue": "上海测试安全科技有限公司",
      "cloudSecurityCreditCode": "91310115MA1ABCDE02",
      "isDomestic": "是"
    }
  ],
  "applicationSecurityProducts": [
    {
      "applicationSecurityType": "Web应用防火墙",
      "applicationSecurityTypeValue": "",
      "applicationSecurityVendor": "其他",
      "applicationSecurityVendorValue": "深圳测试安全科技有限公司",
      "applicationSecurityCreditCode": "91440300MA5ABCDE01",
      "isDomestic": "是"
    }
  ],
  "securityManagementOperationProducts": [
    {
      "securityManagementOperationType": "安全运营平台",
      "securityManagementOperationTypeValue": "",
      "securityManagementOperationVendor": "其他",
      "securityManagementOperationVendorValue": "深圳测试安全科技有限公司",
      "securityManagementOperationCreditCode": "91440300MA5ABCDE01",
      "isDomestic": "是"
    }
  ],
  "securityServices": [
    {
      "securityServiceType": "渗透测试",
      "securityServiceTypeValue": "",
      "securityServiceVendor": "其他",
      "securityServiceVendorValue": "上海测试安全科技有限公司",
      "securityServiceCreditCode": "91310115MA1ABCDE02",
      "isDomestic": "是"
    }
  ]
}
```

<a id="form-1060000"></a>

### 1060000 重要信息系统

data：`List<ImportantSystemInfo>`；数组；DTO：[ImportantSystemInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ImportantSystemInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].name` | 系统名称 | `string` | `1060101` | - | - |
| `data[].category` | 重要信息系统系统类别 | `string` | `1060102` | `SYS_CATEGORY` | 无 |
| `data[].businessType` | 重要信息系统的业务类别 | `string` | `1060111` | `SYS_BUSINESS_TYPE` | 有 |
| `data[].critical` | 是否是关基 | `string`（前端固定“是”或“否”） | `1060103` | - | - |
| `data[].realTimeSystem` | 是否是实时信息系统 | `string`（前端固定“是”或“否”） | `1060104` | - | - |
| `data[].protectionLevel` | 等级保护级别 | `string` | `1060105` | `ISOP_LEVEL` | 无 |
| `data[].certificateNo` | 关联的等级保护备案证书编号 | `string` | `1060106` | - | - |
| `data[].onlineDate` | 系统上线日期 | `string` | `1060107` | - | - |
| `data[].devMode` | 开发模式 | `string` | `1060108` | `DEV_MODE` | 无 |
| `data[].vendorName` | 信息技术服务商名称 | `string` | `1060109` | - | - |
| `data[].vendorCode` | 信息技术服务商统一社会信用代码 | `string` | `1060110` | - | - |
| `data[].majorChangeCount` | 重要信息系统重大变更次数 | `string` | `1060201` | - | - |
| `data[].changeCount` | 重要信息系统变更总数 | `string` | `1060202` | - | - |
| `data[].emergencyChangeCount` | 重要信息系统紧急变更总数 | `string` | `1060203` | - | - |
| `data[].productionChangeSuccessCount` | 重要信息系统生产环境变更成功次数 | `string` | `1060204` | - | - |
| `data[].mainRoom` | 主机房名称 | `string` | `1060301` | - | - |
| `data[].localDrRoom` | 同城灾备机房名称 | `string` | `1060302` | - | - |
| `data[].localDrCapacity` | 同城灾备处理能力 | `string` | `1060303` | - | - |
| `data[].remoteDrRoom` | 异地灾备机房名称 | `string` | `1060304` | - | - |
| `data[].remoteDrCapacity` | 异地灾备处理能力 | `string` | `1060305` | - | - |
| `data[].backupType` | 数据备份类型 | `string` | `1060306` | `DATA_BACKUP_TYPE` | 无 |
| `data[].backupTypeValue` | 数据备份类型自定义的值 | `string` | - | - | - |
| `data[].backupFrequency` | 数据备份频率 | `string` | `1060307` | `BACKUP_FREQ` | 无 |
| `data[].backupVerifyFrequency` | 备份验证频率 | `string` | `1060308` | `BACKUP_FREQ` | 无 |
| `data[].backupLevel` | 系统备份能力等级 | `string` | `1060309` | `SYS_BACKUP_CAP_LEVEL` | 无 |
| `data[].faultResponseLevel` | 故障应对能力分级 | `string` | `1060316` | `SYS_BACKUP_CAP_LEVEL` | 无 |
| `data[].faultRto` | 故障应对RTO | `string` | `1060310` | - | - |
| `data[].faultRpo` | 故障应对RPO | `string` | `1060311` | - | - |
| `data[].disasterResponseLevel` | 灾难应对能力分级 | `string` | `1060317` | `SYS_BACKUP_CAP_LEVEL` | 无 |
| `data[].disasterRto` | 灾难应对RTO | `string` | `1060312` | - | - |
| `data[].disasterRpo` | 灾难应对RPO | `string` | `1060313` | - | - |
| `data[].majorDisasterResponseLevel` | 重大灾难应对能力分级 | `string` | `1060318` | `SYS_BACKUP_CAP_LEVEL` | 无 |
| `data[].majorDisasterRto` | 重大灾难应对RTO | `string` | `1060314` | - | - |
| `data[].majorDisasterRpo` | 重大灾难应对RPO | `string` | `1060315` | - | - |
| `data[].os` | 操作系统 | `ProductNameVersion[]` | `os` | `OS_PROD` | 无 |
| `data[].os[].dictValue` | 字典值 | `string` | - | `OS_PROD` | 无 |
| `data[].os[].actualValue` | 实际值 | `string` | - | - | - |
| `data[].os[].version` | 版本号 | `string` | - | - | - |
| `data[].os[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | - | - | - |
| `data[].db` | 数据库 | `ProductNameVersion[]` | `db` | `DB_PROD` | 无 |
| `data[].db[].dictValue` | 字典值 | `string` | - | `DB_PROD` | 无 |
| `data[].db[].actualValue` | 实际值 | `string` | - | - | - |
| `data[].db[].version` | 版本号 | `string` | - | - | - |
| `data[].db[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | - | - | - |
| `data[].middleware` | 中间件 | `ProductNameVersion[]` | `middleware` | `MID_PROD` | 无 |
| `data[].middleware[].dictValue` | 字典值 | `string` | - | `MID_PROD` | 无 |
| `data[].middleware[].actualValue` | 实际值 | `string` | - | - | - |
| `data[].middleware[].version` | 版本号 | `string` | - | - | - |
| `data[].middleware[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | - | - | - |
| `data[].cpu` | 中央处理器 | `ProductNameVersion[]` | `cpu` | `CPU_PROD` | 无 |
| `data[].cpu[].dictValue` | 字典值 | `string` | - | `CPU_PROD` | 无 |
| `data[].cpu[].actualValue` | 实际值 | `string` | - | - | - |
| `data[].cpu[].version` | 版本号 | `string` | - | - | - |
| `data[].cpu[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | - | - | - |
| `data[].cloudVendor` | 云平台名称 | `string` | `1060409` | - | - |
| `data[].serverVendor` | 服务器厂商 | `ProductName[]` | `serverVendor` | `SERVER_VENDOR` | 无 |
| `data[].serverVendor[].dictValue` | 字典值 | `string` | - | `SERVER_VENDOR` | 无 |
| `data[].serverVendor[].actualValue` | 实际值 | `string` | - | - | - |
| `data[].serverVendor[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | - | - | - |
| `data[].businessLogRetention` | 业务日志留存时间 | `string` | `1060501` | - | - |
| `data[].systemLogRetention` | 系统日志留存时间 | `string` | `1060502` | - | - |
| `data[].tradingSettlement` | 是否属于交易结算类系统 | `string`（前端固定“是”或“否”） | `1060601` | - | - |
| `data[].systemCategories` | 系统类别 | `string[]` | `1060602` | `SYS_STRESS_TEST_CATEGORY` | 无 |
| `data[].stressTestCount` | 年度压力测试次数 | `string` | `1060603` | - | - |
| `data[].lastTestDate` | 最近一次测试时间 | `string` | `1060604` | - | - |
| `data[].peakOrderRateMax` | 峰值订单速率历史最大值（笔/秒）-（证券交易所-交易系统） | `string` | `1060607` | - | - |
| `data[].peakOrderRateMaxStressTestResult` | 峰值订单速率历史最大值压力测试结果（笔/秒）-（证券交易所-交易系统） | `string` | `1060608` | - | - |
| `data[].totalOrderMax` | 总订单笔数历史最大值（笔）-（证券交易所-交易系统） | `string` | `1060609` | - | - |
| `data[].totalOrderMaxStressTestResult` | 总订单笔数历史最大值压力测试结果（笔）-（证券交易所-交易系统） | `string` | `1060610` | - | - |
| `data[].totalTradeMax` | 总成交笔数历史最大值（笔）-（证券交易所-交易系统） | `string` | `1060611` | - | - |
| `data[].totalTradeMaxStressTestResult` | 总成交笔数历史最大值压力测试结果（笔）-（证券交易所-交易系统） | `string` | `1060612` | - | - |
| `data[].dailySettlementMax` | 日结算量历史最大值（笔）-（中国结算/中国结算分公司-结算系统） | `string` | `1060613` | - | - |
| `data[].dailySettlementMaxStressTestResult` | 日结算量历史最大值压力测试结果（笔）-（中国结算/中国结算分公司-结算系统） | `string` | `1060614` | - | - |
| `data[].dailyAccountOpenMax` | 日开户处理量历史最大值（个）-（中国结算/中国结算分公司-开户系统） | `string` | `1060615` | - | - |
| `data[].dailyAccountOpenMaxStressTestResult` | 日开户处理量历史最大值压力测试结果（个）-（中国结算/中国结算分公司-开户系统） | `string` | `1060616` | - | - |
| `data[].peakOrderRateMax2` | 峰值订单速率历史最大值（笔/秒）-（期货交易所-交易系统） | `string` | `1060617` | - | - |
| `data[].peakOrderRateMax2StressTestResult` | 峰值订单速率历史最大值压力测试结果（笔/秒）-（期货交易所-交易系统） | `string` | `1060618` | - | - |
| `data[].totalOrderMax2` | 总订单笔数历史最大值（笔）-（期货交易所-交易系统） | `string` | `1060619` | - | - |
| `data[].totalOrderMax2StressTestResult` | 总订单笔数历史最大值压力测试结果（笔）-（期货交易所-交易系统） | `string` | `1060620` | - | - |
| `data[].totalTradeMax2` | 总成交笔数历史最大值（笔）-（期货交易所-交易系统） | `string` | `1060621` | - | - |
| `data[].totalTradeMax2StressTestResult` | 总成交笔数历史最大值压力测试结果（笔）-（期货交易所-交易系统） | `string` | `1060622` | - | - |
| `data[].totalTradeMax3` | 总成交笔数历史最大值（笔）-（期货交易所-结算系统） | `string` | `1060623` | - | - |
| `data[].totalTradeMax3StressTestResult` | 总成交笔数历史最大值压力测试结果（笔）-（期货交易所-结算系统） | `string` | `1060624` | - | - |
| `data[].totalPositionMax` | 总持仓条数历史最大值（条）-（期货交易所） | `string` | `1060625` | - | - |
| `data[].dailySettlementCapacityStressTestResult` | 日结算处理容量压力测试结果（笔）-（期货交易所） | `string` | `1060626` | - | - |
| `data[].dailyAccountOpenMax2` | 日开户处理量历史最大值（笔）-（期货市场监控中心-开户系统） | `string` | `1060627` | - | - |
| `data[].dailyAccountOpenMax2StressTestResult` | 日开户处理量历史最大值压力测试结果（个）-（期货市场监控中心-开户系统） | `string` | `1060628` | - | - |
| `data[].vulnScanFrequency` | 漏洞扫描频率 | `string` | `1060701` | `SEC_CHECK_FREQ` | 无 |
| `data[].vulnScanFrequencyValue` | 漏洞扫描频率自定义的值 | `string` | - | - | - |
| `data[].pentestFrequency` | 渗透测试频率 | `string` | `1060702` | `SEC_CHECK_FREQ` | 无 |
| `data[].pentestFrequencyValue` | 渗透测试频率自定义的值 | `string` | - | - | - |
| `data[].emergencyDrill` | 重要信息系统应急演练 | `EmergencyDrillInfo[]` | - | - | - |
| `data[].emergencyDrill[].drillDate` | 应急演练时间 | `string` | `1060801` | - | - |
| `data[].emergencyDrill[].drillScope` | 应急演练场景范围 | `string` | `1060802` | `EMER_DRILL_SCENE` | 无 |
| `data[].emergencyDrill[].drillScopeValue` | 应急演练的场景范围自定义的值 | `string` | - | - | - |

**提交与格式要点**

- 基金公司提交时主要必填：`name`、`category`、`businessType`、`critical`、`realTimeSystem`、`protectionLevel`、`onlineDate`、`devMode`、四个变更次数、`mainRoom`、备份类型/频率/验证频率/等级、六个RTO/RPO、`cloudVendor`、两类日志留存、`tradingSettlement`、`stressTestCount`、`lastTestDate`、两类安全检查频率。
- 数据备份类型为多选，提交逗号分隔的字典项名称字符串，例如 `"全量,其他"`。指标转换将该字符串写入一条 `1060306` 记录。
- 数据备份类型包含“其他”，或任一安全检查频率选择“其他”时，显示对应的 `Value` 字段。自定义值最多 500 字，提交必填，取消选择时清空。指标转换将有效值写入对应指标的 `remark`，Excel 在各原指标列后追加自定义值列。
- `tradingSettlement` 为“是”时，`systemCategories` 提交必填且不能为空数组；为其他值时不强制。
- `businessType` 为重要信息系统的业务类别，最多500字符，与系统类别 `category` 分别填报。
- `protectionLevel` 为“一级”或“未定级”时，`certificateNo` 自动填“无”并只读。二级至五级须从备案证书编号候选中选择一项才能提交。
- 开发模式 `1060108` 取 `DEV_MODE` 字典，字典值为「完全自主开发」「核心自主开发」「引进后自主开发」「联合开发」「外包开发」「外购」。
- 选择「联合开发」「外包开发」或「外购」时，服务商名称（`1060109`）和统一社会信用代码（`1060110`）提交必填，信用代码按 USCC 校验。选择其他模式时，前端将两项自动填为「无」，后端提交校验要求两项均为「无」。
- 日期 `onlineDate`、`lastTestDate` 为 `yyyy-MM`，次数为非负整数。
- 业务日志和系统日志留存时间以月为单位，永久留存填 `-1` 并原样保存。非负月数最多可填两位小数，前端保存时补足两位。
- 填写同城/异地灾备机房时，对应处理能力提交必填；能力使用 `"80.00%"` 这样的两位百分数字符串，允许 `"无"`。
- 故障、灾难、重大灾难应对能力分级共用 `SYS_BACKUP_CAP_LEVEL` 字典，均为单选。保存时每项最多 500 字，提交时三项均必填。分级定义参考 JR/T 0059-2024《证券期货业信息系统备份能力规范》。
- 六个 RTO/RPO 填写大于 0 的秒数，提交为数字字符串，例如 `"90"`。编辑时移出输入框后显示保留两位小数的时长预览，预览内容仅在前端使用。保存带单位的历史记录时，前端按等值秒数提交。
- `os/db/middleware/cpu/serverVendor/emergencyDrill` 当前不强制数组非空；填写明细后会逐项校验。
- 四类带版本产品 `os/db/middleware/cpu` 的 `dictValue`、`version` 提交必填；服务器厂商明细 `serverVendor` 只要求 `dictValue`，没有版本字段。产品或厂商名称为“其他”时 `actualValue` 和 `isDomestic`（是否国产）必填。
- 演练日期为 `yyyy-MM` 或“无”；不为“无”时场景范围提交必填，范围为“其他”时 `drillScopeValue` 必填。
- `1060607` 至 `1060628` 的显示和提交必填条件按表中标注的机构类型与 `systemCategories` 判定。其中 `1060625`、`1060626` 仅按期货交易所这一机构类型判定。
- 这 22 个压力测试指标有值时，前后端在保存和提交阶段均按 `NON_NEGATIVE_NUMBER_TWO_DECIMAL_PLACES` 校验。接口传数字字符串，例如 `"0"`、`"12"`、`"12.3"`、`"12.34"`。单位显示在字段名称中。
- 《科技资产底数填报模板_表1-9.xlsx》和《科技资产底数填报模板_全量表单.xlsx》的「表6.6.重要信息系统压力测试情况」均在 F1 至 AA1 的表头和批注中标明单位。导入按全量模板逐列核对第 1 行表头，使用旧版模板的填报人需重新下载。具体范围见 [Sheet 读取范围](data-report-import-sheet-ranges.md#sheet-读取范围)。
- 服务层还校验系统名称在列表中不能重复；`category` 与 `systemCategories` 是不同字段。

**关联查询**

通过 `IndicatorDataController.getReportData` 调用 `POST /it-situation/api/data-report/data/getReportData`。请求的 `categoryCode` 为当前表单 `1060000`。证书编号查询仅在有通知时传 `noticeId`，优先从当前机构包含等保表单的通知中读取最新编号。无有效编号时返回空列表，页面提示先完善等保表单。

| 指标编码 | 填报字段 | `queryType` | 来源表单和字段 |
| --- | --- | --- | --- |
| `1060106` | 关联的等级保护备案证书编号 `certificateNo` | `CERNO` | [网络安全等级保护 `2010100`](#form-2010100)的 `data.levelProtectionSystems[].filingCertificateNo` |
| `1060301` | 主机房名称 `mainRoom` | `ZJF` | [机房 `1120100`](#form-1120100)的机房名称 `data[].roomName` |
| `1060302` | 同城灾备机房名称 `localDrRoom` | `TCZB` | [机房 `1120100`](#form-1120100)的机房名称 `data[].roomName` |
| `1060304` | 异地灾备机房名称 `remoteDrRoom` | `DYZB` | [机房 `1120100`](#form-1120100)的机房名称 `data[].roomName` |
| `1060409` | 云平台名称 `cloudVendor` | `CLOUD` | [云平台 `1120200`](#form-1120200)的云名称 `data[].cloudName` |

同城和异地灾备机房、云平台名称的候选项包含“无”。

<a id="sample-1060000"></a>

**样例数据**

```json
[
  {
    "name": "基金投资交易系统",
    "category": "交易系统",
    "businessType": "基金投资交易",
    "businessTypeValue": "",
    "critical": "否",
    "realTimeSystem": "是",
    "protectionLevel": "三级",
    "certificateNo": "TEST-MLPS-2024-001",
    "onlineDate": "2022-03",
    "devMode": "联合开发",
    "vendorName": "深圳测试科技有限公司",
    "vendorCode": "91440300MA5ABCDE01",
    "majorChangeCount": "2",
    "changeCount": "5",
    "emergencyChangeCount": "1",
    "productionChangeSuccessCount": "5",
    "mainRoom": "深圳示例主机房",
    "localDrRoom": "深圳示例同城灾备机房",
    "localDrCapacity": "80.00%",
    "remoteDrRoom": "无",
    "remoteDrCapacity": "无",
    "backupType": "全量,增量",
    "backupTypeValue": "",
    "backupFrequency": "每日",
    "backupVerifyFrequency": "每月",
    "backupLevel": "三级",
    "faultResponseLevel": "三级",
    "faultRto": "60",
    "faultRpo": "30",
    "disasterResponseLevel": "三级",
    "disasterRto": "1800",
    "disasterRpo": "600",
    "majorDisasterResponseLevel": "二级",
    "majorDisasterRto": "7200",
    "majorDisasterRpo": "1800",
    "os": [
      {
        "dictValue": "Linux",
        "actualValue": "",
        "version": "Rocky Linux 9.4",
        "isDomestic": "否"
      }
    ],
    "db": [
      {
        "dictValue": "MySQL",
        "actualValue": "",
        "version": "8.0",
        "isDomestic": "否"
      }
    ],
    "middleware": [
      {
        "dictValue": "Nginx",
        "actualValue": "",
        "version": "1.26",
        "isDomestic": "否"
      }
    ],
    "cpu": [
      {
        "dictValue": "鲲鹏",
        "actualValue": "",
        "version": "鲲鹏920",
        "isDomestic": "是"
      }
    ],
    "cloudVendor": "基金生产私有云",
    "serverVendor": [
      {
        "dictValue": "华为",
        "actualValue": "",
        "isDomestic": "是"
      }
    ],
    "businessLogRetention": "365.00",
    "systemLogRetention": "180.00",
    "tradingSettlement": "是",
    "systemCategories": [
      "交易系统"
    ],
    "stressTestCount": "2",
    "lastTestDate": "2026-09",
    "peakOrderRateMax": "",
    "peakOrderRateMaxStressTestResult": "",
    "totalOrderMax": "",
    "totalOrderMaxStressTestResult": "",
    "totalTradeMax": "",
    "totalTradeMaxStressTestResult": "",
    "dailySettlementMax": "",
    "dailySettlementMaxStressTestResult": "",
    "dailyAccountOpenMax": "",
    "dailyAccountOpenMaxStressTestResult": "",
    "peakOrderRateMax2": "",
    "peakOrderRateMax2StressTestResult": "",
    "totalOrderMax2": "",
    "totalOrderMax2StressTestResult": "",
    "totalTradeMax2": "",
    "totalTradeMax2StressTestResult": "",
    "totalTradeMax3": "",
    "totalTradeMax3StressTestResult": "",
    "totalPositionMax": "",
    "dailySettlementCapacityStressTestResult": "",
    "dailyAccountOpenMax2": "",
    "dailyAccountOpenMax2StressTestResult": "",
    "vulnScanFrequency": "每月",
    "vulnScanFrequencyValue": "",
    "pentestFrequency": "每半年",
    "pentestFrequencyValue": "",
    "emergencyDrill": [
      {
        "drillDate": "2026-08",
        "drillScope": "交易系统中断",
        "drillScopeValue": ""
      }
    ]
  }
]
```

<a id="form-1080000"></a>

### 1080000 门户网站

data：`List<WebsiteDTO>`；数组；DTO：[WebsiteDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/WebsiteDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].url` | 门户网站网址 | `string` | `1080101` | - | - |
| `data[].devMode` | 开发模式 | `string` | `1080102` | `DEV_MODE` | 无 |
| `data[].vendorName` | 信息技术服务商名称 | `string` | `1080103` | - | - |
| `data[].vendorCode` | 信息技术服务商统一社会信用代码 | `string` | `1080104` | - | - |
| `data[].tamperProofVendorName` | 防篡改系统供应商名称 | `string` | `1080105` | - | - |
| `data[].tamperProofVendorCode` | 防篡改系统供应商统一社会信用代码 | `string` | `1080106` | - | - |

**提交与格式要点**

- `url`、`devMode`、`tamperProofVendorName`、`tamperProofVendorCode` 提交必填。
- 开发模式 `1080102` 取与重要信息系统相同的 `DEV_MODE` 字典。选择「联合开发」「外包开发」或「外购」时，服务商名称（`1080103`）和统一社会信用代码（`1080104`）提交必填，信用代码按 USCC 校验。选择其他模式时，前端将两项自动填为「无」，后端提交校验要求两项均为「无」。
- 已保存的门户网站记录使用旧值「整体外包」或「部分外包」时，仍按外包模式校验服务商信息。新填报的可选项取自字典。
- 防篡改供应商代码为“自建”或“无”时跳过 USCC 校验，其他非空代码按 USCC 校验。
- 当前 DTO 没有 URL 格式校验；前端仍应按真实网址需求提供适当输入约束。

<a id="sample-1080000"></a>

**样例数据**

```json
[
  {
    "url": "https://www.example.com",
    "devMode": "外购",
    "vendorName": "深圳测试科技有限公司",
    "vendorCode": "91440300MA5ABCDE01",
    "tamperProofVendorName": "深圳测试安全科技有限公司",
    "tamperProofVendorCode": "91440300MA5ABCDE01"
  },
  {
    "url": "https://investor.example.com",
    "devMode": "完全自主开发",
    "vendorName": "无",
    "vendorCode": "无",
    "tamperProofVendorName": "自建",
    "tamperProofVendorCode": "自建"
  }
]
```

<a id="form-1090000"></a>

### 1090000 生成式人工智能（大语言模型）

data：`List<AiModelInfo>`；数组；DTO：[AiModelInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/AiModelInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].appName` | 应用名称 | `string` | `1090111` | - | - |
| `data[].name` | 模型名称 | `string` | `1090101` | - | - |
| `data[].buildMode` | 建设模式 | `string` | `1090102` | `BUILD_MODE` | 无 |
| `data[].isDomestic` | 是否国产 | `string`（前端固定“是”或“否”） | `1090113` | - | - |
| `data[].vendorName` | 服务商名称 | `string` | `1090103` | - | - |
| `data[].vendorCode` | 信息技术服务商统一社会信用代码 | `string` | `1090112` | - | - |
| `data[].mainFunction` | 主要功能 | `string[]` | `1090104` | `AI_MAIN_FUNC` | 无 |
| `data[].mainFunctionValue` | 主要功能自定义的值 | `string` | - | - | - |
| `data[].scenario` | 应用场景 | `string[]` | `1090105` | `AI_APPLY_SCENE` | 无 |
| `data[].scenarioValue` | 应用场景自定义的值 | `string` | - | - | - |
| `data[].appMode` | 应用模式 | `string[]` | `1090106` | `AI_APPLY_SER_MOD` | 无 |
| `data[].serviceScale` | 服务对象数量级 | `string` | `1090107` | `SERVICE_OBJECT_SCALE` | 无 |
| `data[].tradingExecution` | 是否涉及交易执行 | `string`（前端固定“是”或“否”） | `1090108` | - | - |
| `data[].customerCount` | 如涉及交易，服务的客户量 | `string` | `1090109` | - | - |
| `data[].onlineDate` | 上线时间 | `string` | `1090110` | - | - |
| `data[].securityAssessmentDone` | 是否开展安全评估 | `string`（前端固定“是”或“否”） | `1090201` | - | - |
| `data[].evaluationOrg` | 评估机构名称 | `string` | `1090204` | - | - |
| `data[].evaluationOrgCode` | 评估机构统一社会信用代码 | `string` | `1090205` | - | - |
| `data[].evaluationDate` | 评估时间 | `string` | `1090206` | - | - |
| `data[].evaluationResult` | 评估结论 | `string` | `1090207` | - | - |
| `data[].filed` | 是否已向监管部门备案 | `string`（前端固定“是”或“否”） | `1090301` | - | - |
| `data[].filingNo` | 备案编号 | `string` | `1090302` | - | - |
| `data[].filingDate` | 备案日期 | `string` | `1090303` | - | - |

**提交与格式要点**

- 除主要功能自定义值、场景自定义值及条件字段外，基本信息、是否开展安全评估和是否备案字段提交均要求非空，服务商名称另按建设模式处理。
- `securityAssessmentDone` 提交必填。选择“是”时，评估机构名称（`evaluationOrg`）、评估时间（`evaluationDate`）和评估结论（`evaluationResult`）提交必填。
- 评估机构统一社会信用代码（`evaluationOrgCode`）选填，填写后按 USCC 格式校验。
- 建设模式为“合作开发”或“外购”时，`isDomestic`（是否国产）提交必填。
- 建设模式 `1090102` 取 `BUILD_MODE` 字典。选择「自研」时，前端将服务商名称（`1090103`）和统一社会信用代码（`1090112`）自动填为「无」。后端允许自研时名称为空或「无」，信用代码要求为「无」。选择「合作开发」或「外购」时，名称提交必填，信用代码按 USCC 校验。
- 主要功能或应用场景包含“其他”时，对应的 `mainFunctionValue` 或 `scenarioValue` 提交必填。
- `tradingExecution = "是"` 时 `customerCount` 提交必填且为正整数字符串；否则该字段必须空。
- `filed = "是"` 时 `filingNo`、`filingDate` 必填；否则二者必须空。
- 三个日期均为 `yyyy-MM`；评估结论最多50字符；建设模式取自研、合作开发、外购等实际字典值。
- `mainFunction`、`scenario` 和 `appMode` 保存为字符串数组，提交时每个数组至少包含一项，每项非空且最多 500 字符。下载时同一字段的选项在一个单元格内用「、」连接。

<a id="sample-1090000"></a>

**样例数据**

```json
[
  {
    "appName": "基金投研知识助手",
    "name": "测试投研语言模型",
    "buildMode": "自研",
    "isDomestic": "",
    "vendorName": "无",
    "vendorCode": "无",
    "mainFunction": [
      "人机对话"
    ],
    "mainFunctionValue": "",
    "scenario": [
      "投资研究"
    ],
    "scenarioValue": "",
    "appMode": [
      "内部使用"
    ],
    "serviceScale": "0-1万人",
    "tradingExecution": "否",
    "customerCount": "",
    "onlineDate": "2026-03",
    "securityAssessmentDone": "否",
    "evaluationOrg": "",
    "evaluationOrgCode": "",
    "evaluationDate": "",
    "evaluationResult": "",
    "filed": "否",
    "filingNo": "",
    "filingDate": ""
  },
  {
    "appName": "基金合规审阅助手",
    "name": "测试合规语言模型",
    "buildMode": "合作开发",
    "isDomestic": "是",
    "vendorName": "深圳测试科技有限公司",
    "vendorCode": "91440300MA5ABCDE01",
    "mainFunction": [
      "文字生成"
    ],
    "mainFunctionValue": "",
    "scenario": [
      "合规管理"
    ],
    "scenarioValue": "",
    "appMode": [
      "人机协同"
    ],
    "serviceScale": "0-1万人",
    "tradingExecution": "否",
    "customerCount": "",
    "onlineDate": "2026-06",
    "securityAssessmentDone": "是",
    "evaluationOrg": "测试基金公司模型评估工作组",
    "evaluationOrgCode": "91440300MA5ABCDE01",
    "evaluationDate": "2026-05",
    "evaluationResult": "通过内部评估，生成内容必须经合规人员复核",
    "filed": "是",
    "filingNo": "TEST-AI-2026-002",
    "filingDate": "2026-05"
  }
]
```

<a id="form-1100000"></a>

### 1100000 重要及核心数据

data：`List<ImportantDataInfo>`；数组；DTO：[ImportantDataInfo.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ImportantDataInfo.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].name` | 数据名称 | `string` | `1100101` | `DATA_NAME_TYPE` | 无 |
| `data[].category` | 数据分类 | `string` | `1100102` | `CORE_DATA_CATEGORY` | 无 |
| `data[].totalGb` | 数据总量（GB） | `string` | `1100103` | - | - |
| `data[].personalInfoTotal` | 个人信息总量（万条） | `string` | `1100104` | - | - |
| `data[].storageSystems` | 数据存储系统信息 | `DataStorageSystemInfo[]` | - | - | - |
| `data[].storageSystems[].systemName` | 数据主要存储的应用系统名称 | `string` | `1100201` | - | - |
| `data[].storageSystems[].protectionLevel` | 该系统的等保定级 | `string` | `1100202` | `ISOP_LEVEL` | 无 |
| `data[].cloudPlatform` | 数据存储的云平台 | `string` | `1100203` | `DATA_STORE_CLOUD` | 无 |
| `data[].storageLocation` | 数据存储的位置 | `string` | `1100204` | `DATA_STORE_LOC` | 无 |
| `data[].interactionDetails` | 与其他数据处理者的交互明细 | `object[]` | - | - | - |
| `data[].interactionDetails[].interaction` | 与其他数据处理者的交互情况 | `string` | `1100205` | `DATA_PROC_INTERACT` | 无 |
| `data[].interactionDetails[].otherDataProcessor` | 其他数据处理者 | `string` | `1100206` | - | - |
| `data[].exportSecurityAssessmentFiled` | 是否涉及数据出境 | `string`（前端固定“是”或“否”） | `1100301` | - | - |
| `data[].exportSecurityAssessmentDate` | 数据出境安全评估时间 | `string` | `1100302` | - | - |
| `data[].riskAssessmentDone` | 是否开展数据安全风险评估 | `string`（前端固定“是”或“否”） | `1100401` | - | - |
| `data[].riskAssessmentDate` | 数据安全风险评估的时间 | `string` | `1100402` | - | - |
| `data[].riskAssessmentOrg` | 数据安全风险评估的机构名称 | `string` | `1100403` | - | - |
| `data[].riskAssessmentOrgCode` | 数据安全风险评估的机构统一社会信用代码 | `string` | `1100404` | - | - |
| `data[].riskAssessmentResult` | 数据安全风险评估的结论 | `string` | `1100405` | - | - |

**提交与格式要点**

- 名称、数据分类、数据总量、个人信息总量、存储系统列表、云平台、存储位置、交互情况、是否涉及数据出境、是否开展数据安全风险评估提交必填。
- `totalGb` 为大于0的数字字符串；`personalInfoTotal` 为大于0的数字字符串或“无”，不能用 `"0"` 替代“无”。
- 每个存储系统明细的系统名称、等保级别提交必填。
- `exportSecurityAssessmentFiled` 为“是”时，提交须填写数据出境安全评估时间，格式为 `yyyy-MM`，未评估时填“无”。为“否”时，评估时间留空。
- 风险评估为“是”时，日期、机构名称、结论在保存阶段也要求非空；机构信用代码非空时校验 USCC。
- 风险评估日期为 `yyyy-MM`，结论最多50字符；该机构信用代码当前未强制必填。

**关联查询**

数据名称 `data[].name`（`1100101`）变更后，前端清空旧分类，通过 `IndicatorDataController.lookupDataType` 调用 `POST /api/data-report/data/getDataTypeByName`，请求体为 `{ "dataName": "所选数据名称" }`。接口按名称匹配 `CORE_DATA_CATEGORY` 字典项，返回其父级分类名称。前端将该名称作为字符串回填到 `data[].category`（`1100102`），未匹配时可手工选择分类。

<a id="sample-1100000"></a>

**样例数据**

```json
[
  {
    "name": "基金投资交易数据",
    "nameValue": "",
    "category": "业务活动类",
    "totalGb": "2048.50",
    "personalInfoTotal": "无",
    "storageSystems": [
      {
        "systemName": "基金投资交易系统",
        "protectionLevel": "三级"
      }
    ],
    "cloudPlatform": "私有云",
    "storageLocation": "境内",
    "interactionDetails": [
      {
        "interaction": "无交互",
        "otherDataProcessor": ""
      }
    ],
    "exportSecurityAssessmentFiled": "否",
    "exportSecurityAssessmentDate": "",
    "riskAssessmentDone": "是",
    "riskAssessmentDate": "2026-08",
    "riskAssessmentOrg": "深圳测试安全评估有限公司",
    "riskAssessmentOrgCode": "91440300MA5ABCDE01",
    "riskAssessmentResult": "风险可控，已完成访问权限与备份恢复验证"
  }
]
```

<a id="form-2010100"></a>

### 2010100 网络安全等级保护

data：`LevelProtectionDTO`；单对象；DTO：[LevelProtectionDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/LevelProtectionDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.coversAllInformationSystems` | 是否覆盖公司所有信息系统 | `string`（前端固定“是”或“否”） | `2010101` | - | - |
| `data.systemNameLv0` | 未定级系统名称 | `string` | `2010107` | - | - |
| `data.levelProtectionSystems` | 等保系统明细 | `LevelProtectionSystemInfo[]` | - | - | - |
| `data.levelProtectionSystems[].filedSystemName` | 等级保护备案系统名称 | `string` | `2010102` | - | - |
| `data.levelProtectionSystems[].filingCertificateNo` | 等级保护备案证书编号 | `string` | `2010103` | - | - |
| `data.levelProtectionSystems[].classificationLevel` | 等级保护定级级别 | `string` | `2010104` | `ISOP_LEVEL` | 无 |
| `data.levelProtectionSystems[].classificationDate` | 等级保护定级日期 | `string` | `2010105` | - | - |
| `data.levelProtectionSystems[].assessmentReportDate` | 等级保护测评报告日期 | `string` | `2010106` | - | - |

**提交与格式要点**

- `coversAllInformationSystems`、`levelProtectionSystems` 及每条明细的 `filedSystemName`、`classificationLevel` 提交必填。
- 覆盖情况选“否”时，显示 `systemNameLv0` 并校验必填，最多 500 字。填报说明为“填写没有定级的系统名称。”切换为“是”或清空覆盖情况时，清空并隐藏该字段。
- 明细未选定级级别或选“未定级”时，隐藏并清空 `filingCertificateNo`、`classificationDate`、`assessmentReportDate`。定级级别每次发生变更时清空当前明细的这三个字段，选择其他级别时显示并校验必填。
- 定级日期、测评报告日期使用 `yyyy-MM` 格式，测评报告日期也可填“无”。
- 每条明细使用单个字符串 `filedSystemName`。该字段与 `classificationLevel` 共同作为商用密码应用安全评估的系统名单来源。

<a id="sample-2010100"></a>

**样例数据**

```json
{
  "coversAllInformationSystems": "是",
  "systemNameLv0": "",
  "levelProtectionSystems": [
    {
      "filedSystemName": "基金投资交易系统",
      "filingCertificateNo": "TEST-MLPS-2024-001",
      "classificationLevel": "三级",
      "classificationDate": "2024-01",
      "assessmentReportDate": "2026-06"
    },
    {
      "filedSystemName": "基金份额登记系统TA",
      "filingCertificateNo": "TEST-MLPS-2024-002",
      "classificationLevel": "三级",
      "classificationDate": "2024-04",
      "assessmentReportDate": "2026-07"
    }
  ]
}
```

<a id="form-2010200"></a>

### 2010200 商用密码应用安全评估

data：`List<CryptoAssessmentDTO>`；数组；DTO：[CryptoAssessmentDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/CryptoAssessmentDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].systemName` | 等保三级及以上系统名称 | `string` | `2010201` | - | - |
| `data[].assessmentDone` | 开展商用密码应用安全评估情况 | `string` | `2010202` | `CRYPTO_ASSESSMENT` | 无 |
| `data[].assessmentOrg` | 商用密码应用安全评估机构 | `string` | `2010203` | - | - |
| `data[].assessmentResult` | 商用密码应用安全评估结果 | `string` | `2010204` | - | - |
| `data[].assessmentDate` | 商用密码应用安全评估时间 | `string` | `2010205` | - | - |

**提交与格式要点**

- 仅在[网络安全等级保护 `2010100`](#form-2010100)中存在定级为三级、四级或五级且备案系统名称非空的记录时填报此表单。
- 编辑表单时通过 `IndicatorDataController.getReportData` 调用 `POST /api/data-report/data/getReportData`，传 `queryType: "LEVEL3"`、`categoryCode: "2010200"` 及当前 `noticeId`、`orgCode`。接口筛选 `data.levelProtectionSystems[].classificationLevel`，返回去重后的非空 `filedSystemName` 列表。名单为空时无需填报。
- 前端按名单生成评估行并回显同名系统已有的评估内容。`systemName` 由名单带入并只读，每行提交必填、最多500字符。
- `assessmentDone` 使用 `CRYPTO_ASSESSMENT` 字典单选，保存字典项名称，提交必填，最多500字符。
- 评估机构、结果、时间默认隐藏。选择「完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告」或「将评估报告报密码局备案」时显示，提交时三项必填。切换评估情况时清空本行三项明细。
- 其他状态的三项明细不保存，Excel 对应列留空，指标转换省略 `2010203` 至 `2010205`。
- 评估机构、日期最多500字符，结果最多100字符；填写日期时，保存和提交均使用 `yyyy-MM`。

<a id="sample-2010200"></a>

**样例数据**

```json
[
  {
    "systemName": "基金投资交易系统",
    "assessmentDone": "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告",
    "assessmentOrg": "深圳测试商用密码评估有限公司",
    "assessmentResult": "符合要求，已完成密码应用整改复核",
    "assessmentDate": "2026-08"
  },
  {
    "systemName": "基金份额登记系统TA",
    "assessmentDone": "完成系统商用密码评估，测评机构出具针对系统的商用密码应用安全性评估报告",
    "assessmentOrg": "上海测试商用密码评估有限公司",
    "assessmentResult": "基本符合要求，已建立持续改进计划",
    "assessmentDate": "2026-09"
  }
]
```

<a id="form-2010300"></a>

### 2010300 关基保护评估情况

data：`List<CriticalAssessmentDTO>`；数组；DTO：[CriticalAssessmentDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/CriticalAssessmentDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].assessmentOrg` | 关基保护评估机构 | `string` | `2010301` | - | - |
| `data[].assessmentResult` | 关基保护评估结果 | `string` | `2010302` | - | - |
| `data[].assessmentDate` | 关基保护评估时间 | `string` | `2010303` | - | - |

**提交与格式要点**

- 三个字段提交全部必填；评估日期为 `yyyy-MM`；结果最多100字符。
- 分类是否适用由机构关基状态决定，不根据基金公司类型自动推断。

<a id="sample-2010300"></a>

**样例数据**

```json
[
  {
    "assessmentOrg": "深圳测试关基安全评估有限公司",
    "assessmentResult": "演示场景评估通过，访问控制与监测预警措施有效",
    "assessmentDate": "2026-07"
  }
]
```

<a id="form-2010400"></a>

### 2010400 攻防演习情况

data：`CyberDrillDTO`；对象；DTO：[CyberDrillDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/CyberDrillDTO.java)、[CyberDrillDetailDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/CyberDrillDetailDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data.participated` | 是否参加攻防演习 | `string`（前端固定“是”或“否”） | `2010406` | - | - |
| `data.drillDetails` | 攻防演习明细 | `CyberDrillDetailDTO[]` | — | - | - |
| `data.drillDetails[].drillLevel` | 参加的攻防演习活动级别 | `string` | `2010401` | `ATTACK_DEFENSE_DRILL_LEVEL` | 无 |
| `data.drillDetails[].drillPeriod` | 攻防演习活动的起止时间 | `string` | `2010402` | - | - |
| `data.drillDetails[].drillResult` | 攻防演习活动的成绩 | `string` | `2010403` | - | - |
| `data.drillDetails[].issues` | 攻防演习活动的问题事项 | `string` | `2010404` | - | - |
| `data.drillDetails[].rectificationType` | 整改情况填写方式 | `"txt" \| "file"` | `2010405` 的 `indicatorValue` | - | - |
| `data.drillDetails[].rectification` | 攻防演习活动的整改情况文本 | `string` | 文本方式下为 `2010405` 的 `remark` | - | - |
| `data.drillDetails[].rectificationAttachment` | 整改情况附件 | `WarnNoticeAttachmentDto \| null` | 附件方式下取 `fileId` 作为 `2010405` 的 `remark` | - | - |

**提交与格式要点**

- `participated` 按报告年度填报一次，提交时必选「是」或「否」。填报说明为「选择报告要求年度机构是否参加攻防演习」。
- 选择「是」才显示「新增攻防演习明细」，提交至少需要一条明细，每条五项均必填。切换到「否」或清空选项时，清空并隐藏明细。
- `drillPeriod` 为 `yyyy-MM-dd-yyyy-MM-dd`，例如 `"2026-09-07-2026-09-11"`；校验真实日期且开始不晚于结束。
- 每条明细可选择「文本填写」或「上传附件」，默认文本填写，缺少填写方式的文本明细也按文本回显。文本最多 500 字，附件最多一个。切换方式时清空原内容。提交时必须完成所选方式的填写或上传。
- 附件为单个对象，包含 `fileId`、`fileName`、`fileType`、`fileSize`、`fileUrl` 及可选的 `attachmentId`，上传来源为 `DATA_REPORT`。已上传附件可下载或从明细中删除。
- Excel 分别导出参加状态和演习明细。整改情况列在文本方式下输出文本，附件方式下留空。选择「否」时仅导出参加状态。
- 指标转换将 `2010406` 转换一次，每条明细的 `2010405` 与其他明细指标使用同一个 `parentId`。文本方式写入 `indicatorValue=txt` 和文本 `remark`，附件方式写入 `indicatorValue=file` 和文件 ID `remark`。

<a id="sample-2010400"></a>

**样例数据**

```json
{
  "participated": "是",
  "drillDetails": [
    {
      "drillLevel": "行业级",
      "drillPeriod": "2026-06-15-2026-06-19",
      "drillResult": "演示成绩95分，未发生核心业务中断",
      "issues": "发现两项低风险配置问题",
      "rectificationType": "txt",
      "rectification": "已完成配置加固并通过复测",
      "rectificationAttachment": null
    },
    {
      "drillLevel": "省级",
      "drillPeriod": "2026-09-07-2026-09-11",
      "drillResult": "演示成绩98分，告警响应满足预定目标",
      "issues": "发现一项安全告警规则覆盖不足",
      "rectificationType": "txt",
      "rectification": "已补充告警规则并完成验证",
      "rectificationAttachment": null
    }
  ]
}
```

<a id="form-2010500"></a>

### 2010500 信息技术审计

data：`List<RiskAuditDTO>`；数组；DTO：[RiskAuditDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/RiskAuditDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].type` | 信息技术审计类型 | `string` | `2010501` | `IT_AUDIT_TYPE` | 无 |
| `data[].scope` | 信息技术审计范围 | `string` | `2010502` | `IT_AUDIT_SCOPE` | 有 |
| `data[].scopeValue` | 信息技术审计范围自定义值 | `string` | - | - | - |
| `data[].period` | 信息技术审计覆盖时间范围 | `string` | `2010503` | - | - |

**提交与格式要点**

- `type`、`scope`、`period` 提交必填；`scope = "其他"` 时 `scopeValue` 提交必填。
- `IT_AUDIT_SCOPE` 中可直接选择“全面审计”，也可展开“专项审计”选择子项。
- `period` 为两个年月用 U+2014 分隔；JSON 示例为 `"2026-01\u20142026-09"`，解析后使用该字符。
- 校验实际年月且开始不晚于结束；不要用 ASCII `-`、斜杠或“至”替代分隔符。

<a id="sample-2010500"></a>

**样例数据**

```json
[
  {
    "type": "内部审计",
    "scope": "全面审计",
    "scopeValue": "",
    "period": "2026-01—2026-06"
  },
  {
    "type": "外部审计",
    "scope": "其他",
    "scopeValue": "基金投资交易与份额登记系统的数据安全专项审计",
    "period": "2026-07—2026-09"
  }
]
```

<a id="form-2020100"></a>

### 2020100 年度重大变更计划

data：`List<ChangePlanDTO>`；数组；DTO：[ChangePlanDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ChangePlanDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].name` | 系统名称 | `string` | `2020101` | - | - |
| `data[].critical` | 是否为关键信息基础设施 | `string`（前端固定“是”或“否”） | `2020102` | - | - |
| `data[].type` | 变更类型 | `string` | `2020103` | `SYS_CHANGE_TYPE` | 无 |
| `data[].content` | 变更内容 | `string` | `2020104` | - | - |
| `data[].period` | 计划变更时间 | `string` | `2020105` | - | - |

**提交与格式要点**

- 每条五个字段提交全部必填；`content` 最多100字符。
- 指标 `2020105`（`period`）使用 `DATE_YYYY_MM`。前端按月选择，保存和提交校验均使用单个 `yyyy-MM` 字符串，例如 `"2026-07"`。

<a id="sample-2020100"></a>

**样例数据**

```json
[
  {
    "name": "基金投资交易系统",
    "critical": "否",
    "type": "升级改造",
    "typeValue": "",
    "content": "升级订单处理组件，扩容交易节点并完善交易链路监控。",
    "period": "2026-07"
  },
  {
    "name": "基金份额登记系统TA",
    "critical": "否",
    "type": "迁移",
    "typeValue": "",
    "content": "迁移至基金生产私有云，完成数据核对、灾备同步与回退验证。",
    "period": "2026-08"
  }
]
```

<a id="form-2020200"></a>

### 2020200 重大变更记录

data：`List<ChangeRecordDTO>`；数组；DTO：[ChangeRecordDTO.java](../src/main/java/com/szkingdom/module/dataReport/dto/form/ChangeRecordDTO.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].yearStartPlannedChange` | 是否是年初计划变更事项 | `string`（前端固定“是”或“否”） | `2020208` | - | - |
| `data[].type` | 重大变更类型 | `string` | `2020201` | `SYS_CHANGE_TYPE` | 无 |
| `data[].name` | 变更重要信息系统名称 | `string` | `2020202` | - | - |
| `data[].summary` | 重大变更原因及情况概述 | `string` | `2020203` | - | - |
| `data[].result` | 重大变更结果 | `string` | `2020204` | - | - |
| `data[].emergency` | 是否紧急变更 | `string`（前端固定“是”或“否”） | `2020205` | - | - |
| `data[].actualPeriod` | 实际变更时间 | `string` | `2020207` | - | - |

**提交与格式要点**

- 每条七个字段提交全部必填；`summary`、`result` 分别最多100字符。
- `actualPeriod` 为 `yyyy-MM-dd-yyyy-MM-dd`，校验真实日期且开始不晚于结束。
- `yearStartPlannedChange` 为是否是年初计划变更事项，不是旧版计划日期字段。

<a id="sample-2020200"></a>

**样例数据**

```json
[
  {
    "yearStartPlannedChange": "是",
    "type": "升级改造",
    "typeValue": "",
    "name": "基金投资交易系统",
    "summary": "按年度计划升级订单处理组件并扩容交易节点，提升高峰交易处理能力。",
    "result": "变更成功，交易核对与性能验证通过，未触发回退。",
    "emergency": "否",
    "actualPeriod": "2026-07-18-2026-07-19"
  },
  {
    "yearStartPlannedChange": "是",
    "type": "迁移",
    "typeValue": "",
    "name": "基金份额登记系统TA",
    "summary": "按年度计划迁移至基金生产私有云，完成生产数据核对及灾备同步。",
    "result": "迁移成功，批量处理、份额核对和备份恢复验证通过。",
    "emergency": "否",
    "actualPeriod": "2026-08-15-2026-08-16"
  }
]
```

<a id="form-3010000"></a>

### 3010000 其他

data：`List<WarnNoticeAttachmentDto>`；数组；DTO：[WarnNoticeAttachmentDto.java](../src/main/java/com/szkingdom/module/warnNotice/dto/WarnNoticeAttachmentDto.java)。

| 字段路径 | 字段名称 | TypeScript 类型 | 指标编码 | 字典代码 | 字典代码有无父级 |
| --- | --- | --- | --- | --- | --- |
| `data[].attachmentId` | 附件关联ID | `string` | - | - | - |
| `data[].fileId` | 文件ID | `string` | - | - | - |
| `data[].fileName` | 文件名称 | `string` | - | - | - |
| `data[].fileType` | 文件类型 | `string` | - | - | - |
| `data[].fileSize` | 文件大小 | `number` | - | - | - |
| `data[].fileUrl` | 文件访问地址 | `string` | - | - | - |

**提交与格式要点**

- 自定义表单提交/保存数据为附件对象数组，业务校验至少要求整个列表非空；当前方法不逐字段调用标准表单 DTO 校验。
- 字段中文名按字段含义补充，原类未提供 `@Schema` 或 `@IndicatorCode`；`fileSize` 是 `Long`，对应 JSON 数字，不是字符串。
- 附件ID、文件ID和地址使用实际上传服务返回值，不自行生成文件路径冒充上传结果。


<a id="sample-3010000"></a>

**样例数据**

```json
[
  {
    "attachmentId": "ATT-2026-001",
    "fileId": "FILE-2026-001",
    "fileName": "信息安全整改说明.pdf",
    "fileType": "application/pdf",
    "fileSize": 245760,
    "fileUrl": "/api/file/download/FILE-2026-001"
  }
]
```

<!-- FORM_DETAILS_END -->

## 5. 前端编码适配清单

以下是 `edit-fill-content/index.vue` 的当前页面映射与后端新映射的差异。
“需要适配”不是“当前已支持”；兼容常量存在也不代表所有新旧保存、查询路径都等价。

| 当前前端编码/组件 | 当前后端目标编码 | 需要适配的内容 |
| --- | --- | --- |
| `1010000 / BasicInfo.vue` | `1010000` | 编码不变，字段以本文件为准 |
| `1020000 / OrgPeople.vue` | `1020100`、`1020200` | 人员投入、治理委员会拆成两个独立对象；旧组件当前返回合并对象 |
| `1110000 / LeaderDepartment.vue` | `1020300`、`1020400` | 领导单对象、部门列表分开保存；部门列表不再包在 `departmentDuties` 下 |
| `1030000 / CapitalInvestment.vue` | `1030000` | 编码不变；补齐金额备注联动规则 |
| `1040000 / MachineRoom.vue` | `1120100` | 页面映射、组件内字典查询编码和 `10401xx` 字段码一起核对 |
| `1050000 / InternetResources.vue` | `1120300` | 页面编码及字典/字段码同步核对 |
| 无独立页面映射；旧 `2080000 / SupplyChain.vue` 含云平台部分 | `1120200` | 新建或拆分云平台表单，返回 `CloudPlatformInfo[]` |
| 无独立页面映射；旧 `2080000 / SupplyChain.vue` 含网络设备部分 | `1120400` | 新建或拆分网络设备表单，返回 `NetDeviceInfo[]` |
| 无独立页面映射；旧 `2080000 / SupplyChain.vue` 含部分安全设备 | `1120500` | 按新的 8 个产品/服务数组组装单对象；不能原样复用旧供应链合并对象 |
| `1060000 / ImportantSystem.vue` | `1060000` | 编码不变，但字段、数组结构和指标码有明显差异，见下一节 |
| `1080000 / Website.vue` | `1080000` | 编码不变，注意自研和防篡改供应商规则 |
| `1090000 / AiModel.vue` | `1090000` | 编码不变，核对新字段 `appName`、`vendorCode` 及安全评估字段 |
| `1100000 / CoreData.vue` | `1100000` | 编码不变，存储系统改为 `storageSystems[]` |
| `2010000 / LevelProtection.vue` | `2010100` | 页面映射、组件默认编码、字段形状和日期精度都要核对 |
| `2020000 / CryptoAssessment.vue` | `2010200` | 系统名称由等保三级及以上系统名单带入，`assessmentDone` 使用 `CRYPTO_ASSESSMENT` 字典单选，日期使用 `yyyy-MM` |
| `2030000 / CriticalProtection.vue` | `2010300` | 改表单编码，按实际机构关基属性决定适用性 |
| `2040000 / Drill.vue` | `2010400` | 改表单编码及关联指标码，数据改为 `participated` 和 `drillDetails[]` 组成的对象 |
| `2050000 / RiskAudit.vue` | `2010500` | 改表单编码，时间范围使用 U+2014 分隔 |
| `2060000 / MajorChange.vue` | `2020100` | 改页面映射、组件默认编码、特殊分支和关联查询编码，计划变更时间 `2020105` 使用 `DATE_YYYY_MM` |
| `2090000 / MajorChangeRecord.vue` | `2020200` | 改页面映射和字段码，保留记录列表外层 |
| `3010000 / Other.vue` | `3010000` | 上传后提交附件元数据列表，不是文件二进制或路径字符串 |

同步检查位置：页面 `categoryKeyMap`、`categoryMetadataMap`、`SideNav.vue`、
组件默认 `categoryCode`、字典查询、`indicatorCode`、缓存键、保存/查询/下载和系统关联查询。
不要只替换侧栏文字或页面入口编码。

## 6. 需要特别处理的字段差异

| 表单 | 前端当前写法/现状 | 当前后端字段/行为 |
| --- | --- | --- |
| 人员投入 | `subsidiaryItEmployees`、`subsidiarySecurityEmployees` | `StaffInput` 没有这两个字段；新增 `itEmployeesRemark`、`securityEmployeesRemark` |
| 人员投入 | IT人数等仍使用正整数校验 | 后端相关字段允许 `0`；IT、安全人数为 `0` 时备注必填 |
| 分管领导 | `itWorkYears`、`regulatorWorkYears` | `ItLeaderInfo` 没有这两个字段；领导字段仅姓名、职务、两类电话、邮箱 |
| 部门信息 | 旧 `11102xx` 字段码 | 当前注解为 `1020401` 至 `1020408`，排列顺序也应按字段核对 |
| 机房 | `roomTypes` | 当前 `ComputerRoomDTO` 不存在该字段，不能当作当前保存字段 |
| 重要系统 | `businessType` | 当前 DTO 已有该字段，指标码 `1060111`，提交必填；与系统类别 `category` 分别填报 |
| 重要系统 | 未提供 `realTimeSystem` | 当前 DTO 有 `realTimeSystem`，提交必填 |
| 重要系统 | `upgradeCount` | 当前字段是 `majorChangeCount`，名称为“重要信息系统重大变更次数”，不只是改键名 |
| 重要系统 | `changeSuccessRate` | 当前字段是 `productionChangeSuccessCount`，要求成功次数的非负整数字符串，不是百分比 |
| 重要系统 | `osName`、`osVersion` 等平铺字段 | 当前为 `os[]`、`db[]`、`middleware[]`、`cpu[]`，各项含 `dictValue`、`actualValue`、`version`、`isDomestic` |
| 重要系统 | `serverVendor` 为字符串 | 当前为 `ProductName[]`，各项含 `dictValue`、`actualValue`、`isDomestic` |
| 重要系统 | `drillDate`、`drillScope` 等平铺字段 | 当前为 `emergencyDrill[]`，包含 `drillScopeValue` |
| 重要系统 | 未提供 `systemCategories` | 当前为 `string[]`；`tradingSettlement` 为“是”时提交非空；它与基本信息中的 `category` 不是同一字段 |
| 重要系统 | 最近测试日期仅在次数大于0时必填 | 当前 DTO 提交时无条件要求 `lastTestDate`；应与后端统一口径，不能只按旧前端规则隐藏 |
| 重要系统、门户网站 | 开发模式使用各表单写死的选项 | `1060108`、`1080102` 共用 `DEV_MODE` 字典，并按开发模式联动校验服务商信息 |
| 人工智能模型 | 建设模式使用前端写死的选项 | `1090102` 使用 `BUILD_MODE` 字典，选择「自研」时服务商名称和信用代码自动填「无」 |
| 人工智能模型 | 安全评估提供是否开展、评估机构、时间和结论 | 选择开展安全评估时，机构、时间和结论提交必填，评估机构统一社会信用代码（`1090205`）选填 |
| 商用密码应用安全评估 | 旧版仅有是否开展、机构、结果、时间四个字段 | `systemName`（`2010201`）取等保三级及以上的非空系统名称，有系统名单时才填报。评估情况（`2010202`）使用 `CRYPTO_ASSESSMENT` 字典，选择出具报告或报密码局备案时显示机构、结果、时间并要求提交 |
| 重要及核心数据 | 平铺 `systemName`、`protectionLevel` | 当前为 `storageSystems[]`；新增 `riskAssessmentOrgCode` |
| 网络安全等级保护 | 旧版使用 `levelProtectionSystems[].filedSystemNames: string[]` | 当前每条明细用 `filedSystemName: string` 保存一个备案系统名称，供商用密码应用安全评估查询 |
| 网络安全等级保护 | 日期控件帮助文案为 `YYYY-MM-DD` | 当前 DTO 的定级日期、测评报告日期校验为 `yyyy-MM`；报告日期还接受“无” |
| 多个表单 | 旧指标编码与当前 DTO 注解不一致 | 不根据序号推断新编码，逐字段使用本文提取的 `@IndicatorCode` 原值 |

## 7. 当前后端待确认项

以下为当前源码中仍需确认的事项。

1. **机构类型校验同名参数。** `OrgBasicInfoDTO.validate(String type, String orgType)`
   内的 `requirePresent(orgType, ...)` 使用传入参数，而非显式 `this.orgType`；
   不应把它误读为已经对 JSON 中的同名字段做了完整校验。
2. **历史兼容路径仍在。** 后端常量/部分转换逻辑保留 `1020000`、`1110000`、`2080000`，
   前端也保留多处旧映射；本文的新映射不代表兼容转换链已经逐项联调通过。

## 8. 联调与来源

- 后端字典按当前 `categoryCode` 查询。涉及机构专属字典时携带实际 `orgCode`。
- 标注为前端固定“是”或“否”的字段直接使用前端 `choices` 中的两个字符串，选项无需查询后端字典。
- `DictionaryLevel` 传 `itemName`、`parentItemName` 对象，不只传名称字符串。
- “其他”选项的补充输入写入 DTO 的自定义值字段，例如产品明细的 `actualValue`。
  标注 `customValueWhenOther = true` 的字段在选中“其他”时把自定义值写入指标 `remark` 并展示在 Excel。
  多选按选项拆行时，只有“其他”所在的指标行写入自定义值。
- 关基保护评估是否适用由实际机构状态决定，不能根据“基金公司”三个字直接推断必须填或不填。
- 已有 [19类测试数据索引](../test-data/fund-company/README.md)、
  [完整样例](../test-data/fund-company/samples.md)、
  [按表单编码汇总JSON](../test-data/fund-company/all-by-category.json) 可用于字段组装参考。
  使用样例中的 `2020100` 数据时，按[年度重大变更计划](#form-2020100)的单月格式填写 `period`。

### 全量导入模板的「是／否」列

全量模板使用 `D_037` 作为 Excel 下拉列表名称。下表的直接映射字段在线上表单使用固定选项 `choices: ["是", "否"]`，保存值为字符串「是」或「否」。字段明细中的后端字典代码保持 `-`。

| Sheet | 列 | 填报项 | 指标编码 | 保存字段 |
| --- | --- | --- | --- | --- |
| 表 1 | H | 是否有科技子公司 | `1010108` | `data.haveSub` |
| 表 1 | J | 网络安全等级保护是否覆盖公司所有信息系统 | `2010101` | `data.coversAllInformationSystems` |
| 表 1 | L | 报告期内是否参加攻防演习 | `2010406` | `data.participated` |
| 表 6.1 | F | 是否是关基 | `1060103` | `data[].critical` |
| 表 6.1 | G | 是否是实时信息系统 | `1060104` | `data[].realTimeSystem` |
| 表 6.6 | B | 是否属于交易结算类系统 | `1060601` | `data[].tradingSettlement` |
| 表 8 | M | 是否涉及交易执行 | `1090108` | `data[].tradingExecution` |
| 表 8 | P | 是否开展安全评估 | `1090201` | `data[].securityAssessmentDone` |
| 表 8 | U | 是否已向监管部门备案 | `1090301` | `data[].filed` |
| 表 9 | J | 是否对外提供给其他数据处理者 | `1100205`（派生） | `data[].interactionDetails[].interaction` |
| 表 9 | L | 是否委托其他数据处理者处理 | `1100205`（派生） | `data[].interactionDetails[].interaction` |
| 表 9 | N | 是否与其他数据处理者共同处理 | `1100205`（派生） | `data[].interactionDetails[].interaction` |
| 表 9 | P | 是否涉及数据出境 | `1100301` | `data[].exportSecurityAssessmentFiled` |
| 表 9 | R | 是否开展数据安全风险评估 | `1100401` | `data[].riskAssessmentDone` |
| 表 10.1 | B | 是否为关键信息基础设施 | `2020102` | `data[].critical` |
| 表 10.2 | A | 是否是年初计划变更事项 | `2020208` | `data[].yearStartPlannedChange` |
| 表 10.2 | G | 是否紧急变更 | `2020205` | `data[].emergency` |

表 9 的 J、L、N 是模板用于组装 `interactionDetails` 的三个开关，共用指标 `1100205`。每个值为「是」的开关生成一条对应交互类型的明细，`interaction` 取 `DATA_PROC_INTERACT` 的条目名称，`otherDataProcessor`（`1100206`）分别取相邻的 K、M、O 列。三项均明确为「否」时，组装一条「无交互」明细，其他数据处理者留空。

「是否国产」在线上也使用固定选项「是」「否」。模板中的对应属地列使用 `D_051`，填「国内」或「国外」，具体转换见[导入字典值校验](data-report-import-sheet-ranges.md#字典值校验)。

主要源码：

- [当前保存参数 SaveVo](../src/main/java/com/szkingdom/module/dataReport/vo/request/SaveVo.java)
- [表单常量与编码名称](../src/main/java/com/szkingdom/module/dataReport/constant/DataReportCategoryConstants.java)
- [分类、记录属性、DTO结构映射](../src/main/java/com/szkingdom/module/dataReport/util/IndicatorReportExportConfigUtil.java)
- [保存与提交校验分支](../src/main/java/com/szkingdom/module/dataReport/service/impl/IndicatorReportRecordServiceImpl.java)
- [通用格式校验规则](../src/main/java/com/szkingdom/module/dataReport/util/RegexValidateUtils.java)
- [表单字典和关联查询接口](../src/main/java/com/szkingdom/module/dataReport/controller/IndicatorDataController.java)
- [前端字段字典及关联类型配置](../../../webapp/src/projects/data-fill-management/views/edit-fill-content/model/fields.ts)
- [数据名称和分类联动](../../../webapp/src/projects/data-fill-management/views/edit-fill-content/components/ReportForm.vue)
- [当前前端页面映射](../../../webapp/src/projects/data-fill-management/views/edit-fill-content/index.vue)
- [当前前端请求封装](../../../webapp/src/projects/data-fill-management/views/edit-fill-content/services/api.ts)
