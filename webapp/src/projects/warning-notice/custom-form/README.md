# 其他事项在线填报

部署顺序：先在目标 MySQL 库执行 warnNotice/sql/V1_0_3_20261201_100000__warn_custom_form.sql，再发布 koca-server-situation 和 webapp。不要为历史 OTHER 通报回填 custom_form；空值保留原反馈方式。

每个任务保存最终生效的字段定义。默认下载文件是后端 classpath 的 template/warn-online-default.xlsx，不依赖微信或下载目录。上传单工作表 .xlsx 解析出字段，不导入示例答案。配置和机构预览共用字段顺序。任务发布后不能换模板；复制发送只复制配置。

上传文件不需要继承默认模板：第一行有至少一个业务字段名称即可导入，空列和仅有样式的列跳过。第二行说明可省略。不支持的 Excel 校验不执行、不阻断导入；下发前在字段配置中核对规则。下发和机构提交仍校验最终配置。

接口前缀为 /it-situation/api/warn-notice，均使用 POST：

| 接口 | 数据与用途 |
|---|---|
| regulator/form/default、regulator/form/download | 默认配置、模板文件流 |
| regulator/form/parse | multipart 的 file 字段，返回可编辑配置 |
| regulator/send | 其他事项附 customForm（未提供则取默认）；沿用发文审核 |
| institution/form/draft、institution/form/submit | receiptId、revision、rows；草稿不覆盖最近正式答案 |
| regulator/form/review | receiptId、revision、decision（PASS/REJECT）、opinion（驳回必填） |
| regulator/detail/export | 自定义任务导出全部接收机构，不接受筛选范围；普通任务沿用原口径 |

回执状态：PENDING / OVERDUE → FORM_REVIEW → FORM_PASS 或 FORM_RETURN（过期为 FORM_LATE）。退回后可再提交。统计按机构计数；待监管审核不算逾期。保存和审核都需要回执版本号，遇到版本冲突须刷新。填报内容只保留当前草稿和最新正式提交；流水不保存历史答案。

联调建议：使用两家机构，分别测试多行和未填；第一家提交、退回、暂存后先导出确认仍为原提交值，再重新提交并审核。两家全部通过才应变为已完成。用另一机构账号验证不能读取/提交对方回执，用不同辖区监管账号验证不能审核。最后抽查历史 OTHER 和非 OTHER 通报仍使用固定反馈页。
