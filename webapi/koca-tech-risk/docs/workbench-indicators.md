# 中证工作台行业关键指标

`POST /techRisk/workbench/indicators`，不需要请求体。仅允许登录的中证技术、科技司角色；租户来自 `TenantIdHolder`，空租户只查空租户数据。

接口读取持久化统计结果，不调用模型、汇总处理器，不修改结果表，无新增DDL。

前端指标卡按用户后续确认的7类22项清单展示，分类与行顺序由前端 `indicatorDefinitions` 固定。接口继续返回本批次指标结果，清单外项目由展示层排除；即使接口缺少清单中的某项，页面仍保留该项名称并显示 `--`。供应链只显示开发商数量、数据库国产化率、中间件国产化率、服务器国产化率。

1. 在当前租户按 `TB_M_TR_RUN_BATCH.GMT_CREATED DESC, ID DESC` 选最新跑批；不按成功状态筛选，不回退历史。即使最新批次没有ALL结果，也返回该批次模型中的统计指标空结果。
2. 只读取 `TB_M_TR_RUN_STAT_RESULT.SCOPE_TYPE='ALL'`。同批次有多个ALL策略/分组时，按结果创建时间、策略ID、分组ID、结果ID倒序选定一个，后续只查这一组，不混合分组。
3. 指标清单来自该批次版本的 `TB_M_TR_MODEL_METRIC` 中 `METRIC_USAGE=2` 的模型快照，并补充结果表中仍存在但快照缺失的历史项。分类优先使用快照父分类，其次快照分类，不读取当前可变指标目录重定义历史结果。
4. 有结果使用结果中的名称、单位、精度；缺结果使用模型快照定义，数值为 `--`。`SUCCESS` 且值非空时使用BigDecimal按 `DECIMAL_SCALE` 四舍五入，未设置精度时保留原数值有效小数。返回 `displayValue` 十进制字符串，前端避免Number精度丢失。百分比结果已是百分数，不再乘100；单位为空保持空，不换算PB或亿。
5. `PARTIAL_SUCCESS`、`FAILED`、`EMPTY`、空结果均显示 `--`，保留原始状态和错误信息。成功的零值正常展示。

同义指标替代只在当前批次清单内判断，新项缺结果也不回退旧项；不同业务的总数、比例、分项和合计继续独立展示。

| 旧编码 | 优先展示的新编码 |
| --- | --- |
| `1101001_COUNT_ORG` | `OV_CORE_DATA_ORG_COUNT` |
| `1100402_COUNT_ORG` | `OV_DATA_RISK_ASSESSED_ORG_COUNT` |
| `1060603_IN_ONEYARE_SUM_D_1060101_SUM` | `OV_SYS_STRESS_TEST_RATIO` |
| `RGZN_BA_R_T` | `OV_AI_FILED_RATIO` |
| `RGZN_GC_R_T` | `OV_AI_DOMESTIC_RATIO` |

后端定向验证：

```text
mvn -o -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskWorkbenchIndicatorsTest -Djacoco.skip=true -DforkCount=0 test
```

使用真实MyBatis/H2查询与认证上下文，覆盖租户隔离、ALL分组隔离、最新失败或无ALL结果不回退、模型缺项、新旧编码、数值精度和角色限制。实际部署数据库与接口需在联调环境核对。
