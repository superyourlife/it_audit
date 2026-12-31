# 在线填报表单

监管端新建“其他事项”等通报时，上传 .xlsx 解析出字段，核对后随通报下发；机构在反馈页面里和常规反馈一起填写、一起提交。

- 默认模板是后端 classpath 的 `template/warn-online-default.xlsx`，只有单条或多条明细的结构，不预设格式要求。
- 上传文件不需要沿用默认模板：第一行至少有一个字段名称即可导入，空列和只有样式的列跳过，第二行说明可省略。不支持的 Excel 校验不执行、不阻断导入，下发前在字段配置里核对。下发和机构提交时按最终配置校验。
- 通报保存自己的字段定义。复制、再次下发、转发、定时生成的通报各存一份，互不影响。

相关接口（前缀 `/it-situation/api/warn-notice`，均为 POST）：

| 接口 | 用途 |
|---|---|
| regulator/form/download、regulator/form/parse | 下载默认模板；上传文件（multipart 的 file），返回字段配置 |
| regulator/send、regulator/save-draft | `customForm` 为字段配置，不带则没有在线表单 |
| institution/feedback/draft、institution/feedback/submit | `rows` 为填报内容；`revision` 为回执版本号，不一致时提示刷新 |
| regulator/detail/export | 每个字段一列，多条明细逐行导出 |

- `FormDesigner.vue`：字段配置和预览。
- `AnswerRows.vue`：填写和只读展示。
