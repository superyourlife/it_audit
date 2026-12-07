# 机构历史更新记录

检索条件保留报送年度、审核状态、更新时间，新增可清空的任务类型。

| 展示选项及列表文案 | 查询字段 `versionType` | 业务归组 |
| --- | --- | --- |
| 主动报送 | `REALTIME` | 机构主动创建的报送任务 |
| 年度报送 | `NOTICE` | 接收的填报通知任务，包含尚未保存和仅保存变更表单的通知 |

未选择或清空查询全部；重置清空任务类型并返回第一页。翻页保留当前筛选。参数传入 `POST /api/data-report/data/selectReportList`，在父任务分页和计数前按 `parent.versionType` 过滤；不在前端过滤已分页数据。子版本仍按已返回父任务的真实任务ID加载。

验证：`pnpm run test:unit -- --runInBand tests/history-task-type.spec.ts`；浏览器脚本及后端 `HistoryTaskTypeMapperTest` 使用模拟服务/临时H2数据库，不代表部署接口联调。
