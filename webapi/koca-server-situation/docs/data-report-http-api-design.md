# 数据报送与下载 HTTP 接口说明

**2026-12-21**　本文说明调用参数、业务规则、错误处理和免登录配置。部署说明见第 7 节。

调用方通过 HTTP 完成两条流程，无需页面、浏览器会话或 Excel 上传。

- **报送**　查询可报送任务 → 按表单代码查询字典 → 传入本次要更新的表单及必需的关联表单 → 预检通过后保存一个草稿版本。
- **下载**　查询可下载任务 → 取同一行的 `noticeId` 和 `version` → 下载该版本的 Excel 文件。

草稿保存成功后状态为 `NON_SUBMITTED`。本次不触发提交审核、审核通过、封版或指标同步。

## 1. 接口总览

服务端统一前缀为 `/api/data-report/http`，经现有模块网关转发时前缀为 `/it-situation/api/data-report/http`。五个接口均使用 POST，请求头使用 `Content-Type: application/json`。表内列出已有任务的业务参数，新建主动任务的参数见第 5 节。`mobileTel`、任务 ID、版本号、表单代码均按字符串传输。

| 序号 | 用途与相对路径 | 请求参数 | 成功返回 |
| --- | --- | --- | --- |
| 1 | 查询字典 `/forms/dictionaries` | `mobileTel`、`categoryCode` | `categoryCode`、`categoryName`、`indicatorName`、`itemName`、`fieldPath`、`indicatorCode`、`dictCode`、`parentItemName` |
| 2 | 可报送任务 `/tasks/reportable` | `mobileTel` | `noticeId`、`versionType`、`title`、`selectedForm`、`selectedFormName`、`reportableFormCodes` |
| 3 | 可下载任务 `/tasks/downloadable` | `mobileTel` | `noticeId`、`versionType`、`title`、`version` |
| 4 | 批量报送并保存草稿 `/forms/saveDraft` | `mobileTel`、`noticeId`、`versionType`、`title`、`reportYear`、`forms` | `noticeId`、`versionType`、`version`、`auditStatus`、`changed` |
| 5 | 下载表单 `/forms/download` | `mobileTel`、`noticeId`、`version` | `填报数据.xlsx` 文件流 |

前三个接口使用项目的 `ListResult`，成功时从 `body` 读取数组。仅在用户与机构校验通过且没有匹配的业务数据时返回空列表。接口 4 使用 `Result`，成功时从 `body` 读取草稿信息。接口 5 成功时直接返回附件，调用方应检查响应的媒体类型，避免把 JSON 错误保存为 Excel。

业务错误按项目约定读取 `code`、`msg`。表单预检失败时 `code` 为 `200001`，`msg` 为首条提示，`body.errors` 为全部已发现的问题。下文的成功与失败示例仅展示 `body` 内容。

### 手机号与机构校验

五个接口只需提供 `mobileTel` 作为用户标识。调用方无需传用户编号、应用凭证、登录令牌或短信验证码。部署时核对这五条 POST 路由的免登录配置，其他接口沿用现有鉴权规则。

1. **检查格式。** `mobileTel` 为必填字符串，去除首尾空白后按项目 [RegexValidateUtils](../src/main/java/com/szkingdom/module/dataReport/util/RegexValidateUtils.java) 的 `MOBILE_CN` 规则校验。中国大陆手机号为 11 位数字，首位为 1，第二位为 3 至 9。空值提示“手机号不能为空”，格式错误提示“手机号格式不正确”。校验失败时不查库。
2. **查询用户。** 按 `koca_user_info_base.mobile_tel` 精确匹配手机号，取得 `user_no` 和 `user_status`。先判断匹配到的不同用户编号数量，唯一匹配后再检查 `user_status` 是否为 `0`。同一手机号关联多个用户时，即使其中只有一个状态正常，也直接报错。
3. **查询机构。** 将查到的 `user_no` 作为内部 `userNo` 调用 `indicatorDataDao.selectOrgInfoByUserNo(userNo)`。未取得唯一有效机构时拒绝访问。字典、任务、草稿和下载均限定在查得的机构范围内，调用方不能自行指定机构。

五个接口共用以下提示。任一检查失败立即返回业务错误，停止后续查询、保存或下载。错误响应不包含用户和机构详情。新增业务代码不记录手机号，部署时还需核对网关和 SQL 日志的脱敏配置。

| 校验结果 | 返回提示 |
| --- | --- |
| 手机号为空 | 手机号不能为空 |
| 手机号格式错误 | 手机号格式不正确 |
| 未查到用户 | 该手机号对应的用户不存在 |
| 匹配多个用户 | 手机号关联多个用户 |
| 唯一匹配的用户状态为空或非 `0` | 用户状态异常 |
| 未找到所属机构或机构代码为空 | 用户未配置有效机构 |
| 无法唯一确定所属机构 | 用户关联多个机构 |

**访问风险。** 手机号只能定位账号，无法验证调用者持有该号码。任何能访问接口且知道有效手机号的人，都可能以对应机构的身份保存草稿或下载数据。建议将这五条路由限制在可信网络内。

## 2. 按表单查询字典

按[表单字段映射](frontend-form-field-mapping.md)维护“表单代码 + 字段路径 → 指标名称、指标编码、字典代码、取值形式”。查询与报送校验共用这份映射。文档用于核对配置，服务运行时从数据库获取实际条目。

| 表单 | 字段路径 | 指标名称 | 指标编码 | 字典代码 |
| --- | --- | --- | --- | --- |
| 机房 `1120100` | `data[].roomLevels` | 机房等级 | `1120102` | `COMPUTER_ROOM_LEVEL` |
| 机房 `1120100` | `data[].operateMode` | 机房运营模式 | `1120103` | `ROOM_OPERATE_MODE` |
| 重要信息系统 `1060000` | `data[].devMode` | 开发模式 | `1060108` | `DEV_MODE` |
| 门户网站 `1080000` | `data[].devMode` | 开发模式 | `1080102` | `DEV_MODE` |

当前映射文档中有 67 行标注了后端字典代码，涉及 46 个不同代码。部分行同时描述容器和实际取值字段，如操作系统列表与其 `dictValue`。此类绑定合并为一个业务指标，保留实际取值路径。多个独立指标共用字典时分别返回。

- 一行表示一个指标的一条可选值。`fieldPath`、`indicatorCode`、`dictCode`、`parentItemName` 用于定位嵌套字段和区分不同父项下的同名值。无直接指标编码时使用映射中的所属指标标识或留空。
- 按字典代码去重，调用 `selectImportDictionaries(orgCode, codes)` 批量查询，沿用机构类型、通用项和父子项过滤规则。按字段顺序、条目排序号和条目代码稳定排序。多选与父子项按字段实际结构校验。
- 映射明确标注的固定“是／否”作为静态选项一并返回，`dictCode` 为空。普通文本、数值、关联表单提供的名称不生成字典选项。合法表单无选项时返回空列表，未知代码返回参数错误。
- 报送时填写字典条目名称。机房等级 `roomLevels` 是由 `itemName` 和 `parentItemName` 组成的对象数组，同一标准只允许选择一个等级。数据分类 `category` 可由数据名称推导，若显式传入则须匹配推导结果。

例如查询 `1080000` 时，若当前机构的开发模式字典含“外购”，其中一行如下。

| categoryCode | categoryName | indicatorName | itemName | fieldPath | indicatorCode | dictCode | parentItemName |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1080000 | 门户网站 | 开发模式 | 外购 | data[].devMode | 1080102 | DEV_MODE | 空 |

## 3. 查询可报送任务

接口 2 和接口 4 共用以下判定，按机构和任务去重。允许的状态严格限定为 `NON_SUBMITTED`、`REJECT`。现有 Excel 导入还允许 `OVERDUE`，本入口不沿用该项。

| 类型 | 任务来源与状态依据 | 表单范围 |
| --- | --- | --- |
| `REALTIME` 主动报送 | 从 `TSGZ_REALTIME_INDICATOR_REPORT_RECORD` 取本机构记录。复用 `ProactiveTaskFilter`，要求标题非空值且 `TSGZ_NOTICE_INFO` 中不存在相同通知 ID。按 `noticeId` 取最新记录，再判断其审核状态，返回该行的 ID 和标题 | 严格取 `REALTIME_FORM_CODES` 的配置顺序 |
| `NOTICE` 年度报送 | 从 `TSGZ_NOTICE_ORG_INFO` 按机构和上述审核状态筛选，关联 `TSGZ_NOTICE_INFO` 取标题和 `SELECTED_FORM`，仅取报送类通知 `BS_NOTICE` | 按通知下发顺序拆分、去空白、去重。含变更表单的年度通知仍为 `NOTICE` |

主动报送的 `selectedForm` 为 `1020300;1020400;1120300;1080000;2020200`。`selectedFormName` 为 `分管信息技术的公司领导;信息科技部门信息;互联网资源信息;门户网站;重大变更记录`。两个字段均用英文分号分隔，逐项对应，名称通过 `DataReportCategoryConstants.categoryName` 取得。

**为什么先取最新版本**　某任务的版本 100 是未提交草稿，版本 101 已提交。如果先按未提交筛选，版本 100 会让已提交任务再次可报送。两类列表均按 `REPORT_VERSION` 降序选最新记录，同版本以记录 ID 辅助排序。

**可选表单范围**　`selectedForm` 保留任务原始范围。接口 2 的 `reportableFormCodes` 字符串数组列出接口 4 允许传入的代码。调用方可以只更新其中部分表单，必需的关联表单取决于本批数据。

- `2020100`、`2020200` 仅核心机构适用，`2010300` 仅关基单位适用。`3010000` 附件暂不参与本次报送，保留已有附件。无适用业务表单的任务不进入可报送列表。
- 非核心机构的主动任务仍返回上述五个 `selectedForm` 代码，`reportableFormCodes` 只含前四个。
- 沿用现有实时表单待审核限制。机构已有实时快照处于 `SUBMITTED` 时，暂不列出需要写实时快照的主动任务和混合年度任务。纯定期表单任务不受此限制。
- 只列出真实的已有任务，排除空 ID 和 `LAST`。需要新建主动任务时由接口 4 按第 5 节的参数处理。

## 4. 查询可下载任务与按版本下载

接口 3 与接口 5 使用相同的任务归属和版本规则。本机构所有审核状态均可下载，每个 `noticeId` 只允许下载当前最新版本，包括未提交或已驳回的最新版本。尚未保存过的下发任务可出现在接口 2，但没有版本可供下载。

1. 主动任务按第 3 节的主动任务识别规则查询实时报送记录，取记录标题。年度任务按机构通知关系确认归属，取通知标题，并参考 `NoticeHistoryRecords` 合并 `TSGZ_ANNUAL_INDICATOR_REPORT_RECORD` 和 `TSGZ_REALTIME_INDICATOR_REPORT_RECORD`。
2. 同一机构、通知、报告期和版本的两张快照合并为一个版本。每个 `noticeId` 仅返回最新一行，`version` 为实际 `REPORT_VERSION` 字符串。混合任务只返回一个 `NOTICE`。只含附件且无可导出业务表单的任务不列入。
3. 接口 5 只接收 `mobileTel`、`noticeId`、`version`。拒绝空值和 `LAST`。先校验本机构、任务、版本三者的对应关系。若列表查询后已生成新版本，拒绝旧版本并返回“版本已更新，请重新查询可下载任务”，不自动切换版本。
4. 复用 `IndicatorDataController.downloadReportRecord` 下层的 `indicatorReportRecordService.downloadFormData` 和 `DocUtil.buildDownloadResponse`。内部传入解析出的 `orgCode`、原 `noticeId`、原 `version`，固定 `queryType` 为 `select`。成功返回现有 XLSX 附件，失败返回 JSON 错误。

**版本边界**　HTTP 入口会核对每张快照的机构、通知 ID 和版本。若混合任务的最新版本缺少应有的一侧快照，接口 3 不列出该任务，直接用该版本调用接口 5 提示“当前任务版本快照不完整”。禁止回退或拼接其他版本。正常空业务清单沿用现有工作簿导出规则。

假设接口 3 返回下列记录，调用接口 5 时传入同一手机号及该行的任务 ID 和版本号。

| noticeId | versionType | title | version |
| --- | --- | --- | --- |
| N2026001 | NOTICE | 2026 年度科技资产报送 | 1797379200000 |

```json
{
  "mobileTel": "13800138000",
  "noticeId": "N2026001",
  "version": "1797379200000"
}
```

## 5. 按表单批量保存草稿

一次请求对应一个任务，允许只传一个表单。每个传入的表单按完整内容替换，未传的普通表单沿用底稿。`forms` 为非空数组，每项包含 `categoryCode` 和 `data`。`data` 使用[现有 DTO 字段结构](frontend-form-field-mapping.md)，单对象表单传对象，列表表单传数组，只有一行也保留数组。无需传表单名称、机构代码和审核状态。

### 表单 data 样例索引

接口调用方可以直接复用[表单字段映射](frontend-form-field-mapping.md)中对应的样例数据。每个样例只表示 `forms[i].data` 的值，外层的 `categoryCode` 仍需按下表传入。样例中的字典项、机构名称、信用代码和文件信息均为虚构值，正式报送前必须以字典接口、关联查询和上传服务返回值为准。

| 表单编码 | 表单名称 | data 形状 | 样例 |
| --- | --- | --- | --- |
| `1010000` | 机构基本信息 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1010000) |
| `1020100` | 人员投入 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1020100) |
| `1020200` | 信息技术治理委员会或类似机构 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1020200) |
| `1020300` | 分管信息技术的公司领导 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1020300) |
| `1020400` | 信息科技部门信息 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1020400) |
| `1030000` | 资金投入 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1030000) |
| `1120100` | 机房 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1120100) |
| `1120200` | 云平台 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1120200) |
| `1120300` | 互联网资源信息 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1120300) |
| `1120400` | 网络设备 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1120400) |
| `1120500` | 网络安全防护 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-1120500) |
| `1060000` | 重要信息系统 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1060000) |
| `1080000` | 门户网站 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1080000) |
| `1090000` | 生成式人工智能（大语言模型） | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1090000) |
| `1100000` | 重要及核心数据 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-1100000) |
| `2010100` | 网络安全等级保护 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-2010100) |
| `2010200` | 商用密码应用安全评估 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-2010200) |
| `2010300` | 关基保护评估情况 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-2010300) |
| `2010400` | 攻防演习情况 | 对象 | [查看样例](frontend-form-field-mapping.md#sample-2010400) |
| `2010500` | 信息技术审计 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-2010500) |
| `2020100` | 年度重大变更计划 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-2020100) |
| `2020200` | 重大变更记录 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-2020200) |
| `3010000` | 其他 | 数组 | [查看样例](frontend-form-field-mapping.md#sample-3010000)，接口 4 不接收 |

### 任务场景参数

| 场景 | 除 `mobileTel`、`forms` 外的参数 | 处理规则 |
| --- | --- | --- |
| 已有年度或主动任务 | `versionType`、`noticeId` | 依接口 2 选择任务，标题和年份取自已有任务。年度任务必须有 `noticeId` |
| 需要新建主动任务 | `versionType` 为 `REALTIME`，省略 `noticeId`，传 `title`、`reportYear` | 复用 `needCreateRealtimeTask` 及现有新建校验。标题去首尾空格后非空且最多 64 字，年份为四位数字，同机构同年度标题不得重复。通过预检后生成并返回实际 `noticeId` |

未传 `noticeId` 且新建条件不满足时，提示重新查询任务，避免误把本批数据写入其他已有任务。

### 请求示例

假设年度任务 `N2026001` 下发了人员投入、门户网站和资金投入。本次只更新前两项，资金投入沿用底稿。若本次只需更新人员投入，`forms` 也可以仅保留第一项。

```json
{
  "mobileTel": "13800138000",
  "noticeId": "N2026001",
  "versionType": "NOTICE",
  "forms": [
    {
      "categoryCode": "1020100",
      "data": {
        "employees": "500",
        "itEmployees": "65",
        "itEmployeesRemark": "",
        "securityEmployees": "12",
        "securityEmployeesRemark": "",
        "outsourcingEmployees": "20",
        "trainingCount": "6"
      }
    },
    {
      "categoryCode": "1080000",
      "data": [
        {
          "url": "https://www.example.com",
          "devMode": "外购",
          "vendorName": "深圳测试科技有限公司",
          "vendorCode": "91440300MA5ABCDE01",
          "tamperProofVendorName": "深圳测试安全科技有限公司",
          "tamperProofVendorCode": "91440300MA5ABCDE01"
        }
      ]
    }
  ]
}
```

当 `versionType` 为 `REALTIME` 且省略 `noticeId` 时，必须在同一请求中提供 `title` 和 `reportYear`。例如在上例外层增加 `"title": "2026 年度主动科技资产报送"` 与 `"reportYear": "2026"`。服务端通过预检后才创建主动任务，返回值中的 `noticeId` 是后续修改和下载时应复用的任务 ID。

### 预检与覆盖规则

| 检查 | 处理原则 |
| --- | --- |
| 任务 | 服务端按机构和 `noticeId` 重新解析任务并核对 `versionType`、审核状态、待审限制和实际范围 |
| 表单范围 | `forms` 中的代码必须属于实际可报送范围。未传普通表单不报错，缺少必需的关联表单才报缺表错误。重复、未知、越权或不适用的代码仍报错。`3010000` 不接收、不覆盖、不删除已有附件 |
| 表单数据 | 仅整体替换本次传入且校验通过的表单。表单项缺少 `data`、传 `data: null`、`data: []` 或 `data: {}` 时直接报“表单数据不能为空”，标明表单代码和 `forms[i].data`。字符串化 JSON 或对象与数组类型不符时返回格式错误 |
| 转换 | 以 DTO 和字段映射为准。机构基本信息由主数据补齐，保留允许填报的字段。沿用等保、商密、攻防演习的条件字段规范化及数据分类推导规则 |
| 字典 | 批量加载本次需要的字典。按名称、所属父项和字段类型校验，检查多选、固定选项及“其他”对应的补充字段。层级对象保留 `itemName`、`parentItemName` |
| 字段 | 参照导入预检，对本次数据执行 DTO 的 `submit` 级格式、长度、必填及条件必填校验。例如 IT 人员为 0 时要求备注，门户网站选择外购时要求服务商名称和有效信用代码 |
| 关联 | 先确定同批必需表单，再合并本次数据与底稿、校验引用。结果与 `forms` 的排列顺序无关。缺少必传表单时返回触发原因及缺少的代码，避免重复报告由此引起的逐行错误 |

**重点关联规则**

| 本批触发条件 | 需要的关联表单及校验 |
| --- | --- |
| `1060000` 重要信息系统有明细 | 参照 Excel 预检的表 6.1，要求同批提供任务范围内的 `1120100` 机房和 `1120200` 云平台。校验实际引用的机房名称和云平台名称，按原规则允许填“无”。任务未下发的来源表只读底稿，无法匹配时报关联错误 |
| 重要信息系统的等保级别非空且非一级、非未定级 | 同批 `2010100` 等保明细中，证书编号必须唯一匹配且等级一致，编号保留前导零。缺少下发表单时返回任务范围错误 |
| `2010200` 商密评估有明细 | 必须同批提供 `2010100` 等保明细，按备案系统名称与等保三级及以上系统一一匹配 |
| 本批替换等保明细 | 有三级及以上系统时，任务须下发商密评估。未传评估表时保留原有数据，传入时须覆盖所有符合条件的系统。若新等保明细导致已有评估关联失效，返回关联错误，整批不保存，不自动清空未传的评估表 |
| 仅更新机房、云平台或等保来源数据 | 复核任务适用范围内沿用的系统引用。新数据使旧引用失效时，定位受影响的表单和字段，整批不保存 |

未传的表单保留原有数据。缺少同批必需的关联表单时整批报错。表单项的 `data` 不能用空数组或空值清空原表单。表单内部的嵌套数组仍按各自字段规则校验。无需关联表单的人员投入、资金投入等可以单独报送。

### 事务与重试

1. 先做请求结构检查。在同一事务内依次锁机构、锁已有任务，复核资格，装载底稿并完成整批预检。新建主动任务时在机构锁下复核创建资格与标题。任何错误均不写快照。预检不生成 Excel 待确认批次，调用方无需二次确认。
2. 复用 `loadReportBase` 与 `writeDraft` 的草稿逻辑，整批只生成一个版本。主动任务写实时表，年度任务写年度表，年度任务含适用实时表单时还在实时表写相同版本。任一写入失败整批回滚。
3. 新快照的 `AUDIT_STATUS` 为 `NON_SUBMITTED`，不调用 `orgSubmit`。年度任务在 `TSGZ_NOTICE_ORG_INFO` 的审核状态沿用现有保存逻辑。驳回后重新保存时，新快照为草稿，机构通知关系仍可为 `REJECT`。
4. 同一任务当前已是草稿且合并后的数据规范化后完全相同，返回原版本和 `changed=false`。首次落地或驳回后首次重报即使内容相同，也要生成草稿。锁保证串行写入。后一次请求基于最新底稿，只替换本次传入的表单，历史版本保留。新建主动任务成功后，重试或修改请携带返回的 `noticeId`。

### 返回示例

成功时返回实际版本，可用接口 3 核对后下载。

```json
{
  "noticeId": "N2026001",
  "versionType": "NOTICE",
  "version": "1797379200000",
  "auditStatus": "NON_SUBMITTED",
  "changed": true
}
```

校验失败时返回可定位的错误列表，数组下标从 0 开始。`forms[i].data` 指向请求中的数据，`base.表单代码` 指向沿用的底稿。任务或表单级错误可省略无法确定的字段。若将上例的开发模式改为“外购”且服务商名称仍为“无”，错误列表中会出现以下问题。

```json
{
  "errors": [
    {
      "categoryCode": "1080000",
      "categoryName": "门户网站",
      "fieldPath": "forms[1].data[0].vendorName",
      "indicatorCode": "1080103",
      "type": "REQUIRED",
      "message": "信息技术服务商名称不能为空"
    }
  ]
}
```

## 6. 复用边界与验收

[HTTP 入口](../src/main/java/com/szkingdom/module/dataReport/http/HttpReportController.java)、[传输对象](../src/main/java/com/szkingdom/module/dataReport/http/vo/HttpReport.java)和[字典映射](../src/main/java/com/szkingdom/module/dataReport/http/ReportDictionaries.java)位于 `dataReport.http` 子包。[报送服务](../src/main/java/com/szkingdom/module/dataReport/service/impl/HttpReportService.java)与原服务共用包内的锁、底稿和写入逻辑。[新增 Mapper](../src/main/resources/mybatis/dataReport/HttpReportDao.xml) 沿用原有 DAO 扫描范围。无需新增业务表。

| 现有实现 | 复用方式 |
| --- | --- |
| [IndicatorDataDao.xml](../src/main/resources/mybatis/dataReport/IndicatorDataDao.xml) 与 [IndicatorReportRecordDao.xml](../src/main/resources/mybatis/dataReport/IndicatorReportRecordDao.xml) | 复用机构、字典、主动任务判定及历史记录合并规则。单独提供按手机号查询用户编号和状态、查可报送任务及查可下载版本的入口 |
| [IndicatorReportRecordServiceImpl](../src/main/java/com/szkingdom/module/dataReport/service/impl/IndicatorReportRecordServiceImpl.java) | 任务解析、底稿、锁及写草稿目前有包内方法。通过原包内的公共业务服务封装，显式传入已核验机构。保持原入口状态规则，避免逐表调用 `save` 生成多个版本 |
| [ReportImportService](../src/main/java/com/szkingdom/module/dataReport/service/impl/ReportImportService.java)、[ReportImportConversion](../src/main/java/com/szkingdom/module/dataReport/service/impl/ReportImportConversion.java) 与 [ReportImportRelations](../src/main/java/com/szkingdom/module/dataReport/service/impl/ReportImportRelations.java) | 现有预检依赖工作簿、行列位置及登录上下文。提取可共享的业务校验，JSON 入口用字段路径定位错误，Excel 入口继续用原行列。参照[导入校验规则](data-report-import-sheet-ranges.md)做对照测试 |
| [IndicatorDataController](../src/main/java/com/szkingdom/module/dataReport/controller/IndicatorDataController.java) | 沿用下载服务与附件响应，保留现有接口的调用方式 |

**验收重点**

| 场景 | 预期 |
| --- | --- |
| 五个接口未传手机号、空白、长度错误、含字母或分隔符、带 `+86`、传座机 | 在查库前返回手机号必填或格式错误 |
| 手机号未登记 | 五个接口均提示“该手机号对应的用户不存在”，不返回空列表或文件 |
| 手机号关联两个用户，其中仅一个状态正常 | 提示“手机号关联多个用户”，不选取任一用户 |
| 用户状态非 `0`、无唯一有效机构 | 按第 1 节返回对应错误，不返回用户及机构详情 |
| 手机号唯一匹配正常用户且机构有效 | 仅允许本机构数据，拒绝跨机构请求和串用其他任务版本 |
| 主动任务旧版为草稿、最新版已提交 | 可报送列表排除，可下载列表只返回最新版 |
| 年度任务尚无快照、非核心机构、非关基单位、实时表单待审核 | 两类列表正确区分，实际可传范围与保存校验一致 |
| 只报人员投入，省略资金投入、门户网站及附件 | 保存成功，其他表单与原附件保持不变 |
| 同批有合法表单，另一个表单的 `data` 为 `[]` 或 `null` | 提示“表单数据不能为空”，定位到该表单，整批不保存，原有数据不变 |
| 新建主动任务、重复标题、已有可编辑任务却再次省略 ID | 满足条件时返回新任务 ID，其他情况拒绝，不覆盖已有任务 |
| 同名子项、错误父项、缺少条件必填、重复证书、跨表引用失效、缺少必需关联表单或重复表单 | 返回可定位错误，无新版本 |
| 一个年度任务含定期与变更表单，第二张表写入失败 | 两张表均回滚。成功时两张表同版本且可下载同一份工作簿 |
| 重复调用、驳回后重报、下载前产生新版本 | 按第 4、5 节处理，不重复生成相同草稿，不将旧版本请求自动切换到新版本 |

自动化测试见 [HttpReportServiceTest](../src/test/java/com/szkingdom/module/dataReport/service/impl/HttpReportServiceTest.java)。测试使用 MockMvc、H2 的 MySQL 兼容模式、实际 MyBatis 映射、Spring 事务和 POI，不连接业务库或 Nacos。MockMvc 独立运行，网关和实际环境的安全过滤器仍需部署时核对。

## 7. 部署与联调

### 免登录范围

在启用 KOCA 鉴权的环境中，检查网关和服务端各自生效的 `koca.security.auth.ignored-url`。将下表相应列的路径**追加**到对应环境原有列表，保留其他条目。表中网关列按转发时去掉 `/it-situation` 前缀的现有约定填写，若现场有额外路径重写，以各层安全过滤器收到的路径为准。使用自定义授权规则时也要核对这五个 POST 路径。

| 网关入口 | 服务端入口 |
| --- | --- |
| `/it-situation/api/data-report/http/forms/dictionaries` | `/api/data-report/http/forms/dictionaries` |
| `/it-situation/api/data-report/http/tasks/reportable` | `/api/data-report/http/tasks/reportable` |
| `/it-situation/api/data-report/http/tasks/downloadable` | `/api/data-report/http/tasks/downloadable` |
| `/it-situation/api/data-report/http/forms/saveDraft` | `/api/data-report/http/forms/saveDraft` |
| `/it-situation/api/data-report/http/forms/download` | `/api/data-report/http/forms/download` |

只对接可信调用方，限制来源网络并使用 HTTPS。不要放开 `/api/data-report/**`，原有页面接口继续要求登录。不要在请求 URL、访问日志或 SQL 参数日志里暴露手机号和报送正文。

### 联调顺序

1. 不带登录令牌，向 `/tasks/reportable` 发送 `{"mobileTel":"123"}`，确认收到“手机号格式不正确”。若返回登录页、401 或 403，先核查两层路径与授权配置。
2. 使用测试机构的已登记手机号查询报送列表，从 `body` 中选择一条任务。按其中的 `reportableFormCodes` 选择表单。向 `/forms/dictionaries` 发送 `{"mobileTel":"13800138000","categoryCode":"1080000"}` 时，将示例手机号和表单代码替换为测试数据。
3. 在测试环境按第 5 节示例保存草稿，记录返回的 `body.noticeId` 和 `body.version`。再次查询 `/tasks/downloadable`，用返回的同一行参数下载，检查附件文件名和表单内容。
4. 用相同任务保存一次有实际变化的草稿，再使用旧版本下载，应收到“版本已更新，请重新查询可下载任务”。核对旧版页面接口仍要求原有登录凭证。
