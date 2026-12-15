# 中证工作台

入口 `/workbench/regulator/index`。顶部行业关键指标调用科技风险服务，通报预警、埋点统计、数据填报使用 `services/api.ts` 中的三个概览接口；各区域独立处理加载、空数据和失败状态。

- 行业指标：`services/indicators.ts` 通过配置的 `AUDIT_URL_PREFIX` 调用 `POST /techRisk/workbench/indicators`。按用户确认清单固定展示7类22项，分类顺序为安全治理、关基安全、运行安全、人工智能安全、网络安全、数据安全、供应链安全；前6类各3项，供应链4项。名称和顺序由 `data.ts` 的 `indicatorDefinitions` 定义，仅按编码匹配接口值，单位和结果精度来自接口，不换算原型单位。`industry-indicators.ts` 按清单映射并为十进制文本添加千分位；清单外指标不展示，缺项和非成功结果保留名称并显示 `--`。卡片按内容高度展开。详情入口保持现状。

- 通报：分类卡展示各类型已下发且未完成的通报数（排除数据质量问题通知），科技司角色另计待科技司审核的通报，同时预览最新四条通报。点击分类仅按通报类型进入列表，状态默认选中“全部”，处理按钮传 `noticeId` 进入详情；反馈口径为 `SUBMITTED`，包含转发接收机构。
- 埋点：展示全部机构近30天、前30天对比、每日趋势及今日数据。页面访问量等于登录总次数，时长单位为分钟；前期零而本期有数据显示“新增”。无点击详情、无自动刷新，重新加载页面获取新数据。
- 填报：展示全系统最新六条通知，任务起止日期使用 `startTime`、`deadlineTime`，状态包含已下发、已截止、已封板。查看详情进入填报通知管理列表。

`overview.ts` 负责响应到视图的转换。后端口径及路径见后端 `workbench/README.md`。

验证命令（在 webapp 目录运行）：

```text
pnpm run test:unit -- --runInBand tests/workbench-overview.spec.ts
pnpm run test:unit -- --runInBand tests/workbench-indicators.spec.ts
node tests/workbench-overview-browser-check.mjs
```

浏览器脚本运行真实Vue组件和CSS，使用HTTP客户端夹具及本机Edge，覆盖正常、空数据、失败、导航和1920/1280宽度展示。行业指标夹具基于2026-11-23提供的48条结果，去除5组同义旧编码后为43项输入，页面只显示确认清单中的22项；覆盖分类顺序、排除项和缺项占位。测试结果不代表真实服务联调。截图存于 `node_modules/.cache/workbench-overview/`。
