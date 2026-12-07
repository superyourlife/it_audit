# 工作台模块

`workbench` 是工作台聚合业务的后端包，负责为监管端、机构端工作台提供统一的数据查询和聚合接口。

## 当前结构

```text
workbench/
├── constant/       # 模块常量
├── controller/     # HTTP 接口
├── dao/            # 工作台聚合查询
├── service/        # 业务接口
├── service/impl/   # 业务实现
└── vo/response/    # 强类型响应对象
```

当前已完成 Spring 组件扫描所需的包初始化、模块状态接口，以及行业专用软件漏洞库汇总接口。

## 初始化接口

`GET /api/workbench/status`

用于确认模块已被 Spring 正常加载。

`POST /api/workbench/vulnerability/summary`

统计行业漏洞库全量历史有效数据：

- 收集漏洞：漏洞库记录数；
- 涉及服务商：按厂商 ID 去重；
- 涉及产品：按产品 ID 去重。

接口仅允许科技司、证监局和平台管理员访问，数据范围为行业全量，不按机构或厂商过滤。

`POST /api/workbench/warning-notice/type-summary`

统计 `TSGZ_WARN_NOTICE` 中 `notice_status = 'PUBLISHED'` 的通报，固定返回 8 类卡片数据：

- 科技司、平台管理员：统计全量已发布通报；
- 证监局：通过 `IndicatorDataService#getCurrentUserRegionQuery()` 获取辖区，统计
  `publisher_role_type = '证监局'` 且 `publisher_agency_name` 与辖区精确匹配的通报；
- 未出现的通报类型补零，未知类型不进入固定 8 类统计。

`POST /api/workbench/technology-asset/summary`

统计行业科技资产底数概览：

- 机构档案总数、关基机构总数：来自 `koca_org_info_base`，仅统计统一社会信用代码非空的机构，
  关基机构按 `is_ci_unit = 'Y'` 统计；
- 信息科技人员、年度信息技术投入、重要信息系统、机房、人工智能模型：来自
  `TSGZ_INDICATOR_DATA` 最新年报，并按机构、指标和父记录取最新版本；
- APP数量：来自 `TSGZ_APP_FILING`，排除删除记录，并按 `APP_NAME + ORG_NAME` 跨平台合并；
- 科技司、平台管理员统计全量；证监局通过 `idIssAgcy` 对应证监局辖区；
- 信息科技人员返回人数，年度信息技术投入返回万元。

## 中证工作台业务概览

以下三个 POST 接口不需要入参，仅允许中证技术、科技司登录用户访问，按全系统范围统计，不沿用旧版分类汇总接口的辖区条件。

| 路径 | 响应内容 |
| --- | --- |
| `/api/workbench/warning-notice/overview` | 分类累计数量、通知总数、最新四条通报 |
| `/api/workbench/analytics/overview` | 近30天、前30天、今日及30个自然日趋势 |
| `/api/workbench/fill-notice/overview` | 按创建时间倒序的最新六条填报通知 |

通报分类统计已发布、已完成通知，按通知ID去重；最新通报包含待审核、被驳回、已发布、已完成。接收机构从接收表按机构去重，包含核心机构转发的接收机构；已反馈只计 `SUBMITTED`。填报通知使用任务起止时间，状态为已下发、已截止、已封板，不将填报所属月份作为任务日期。

埋点仅覆盖关联有效机构的用户。页面访问量统计所有登录流水（含失败）；人数按区间内操作用户去重，不累加每日去重人数。平均时长复用成功登录/登出配对逻辑，按登出时间归属，保留跨期会话完整时长，以分钟返回；无完整会话返回零。近30天包含今日，结束于查询时刻，前30天为此前完整30个自然日。访问频率为区间登录次数除以30，今日及单日频率为当日登录次数。认证历史只扫描一次，逐日补零，不为每天单独查询。

验证：后端定向运行工作台与原埋点 Mapper/Service 的34项测试，生产代码编译通过。全量测试编译仍存在其他模块历史测试的构造方法不匹配问题；未验证实际数据库和部署接口。无需新增DDL。
