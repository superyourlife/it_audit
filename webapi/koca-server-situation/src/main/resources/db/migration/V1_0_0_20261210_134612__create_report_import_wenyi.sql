-- 数据报送导入批次
CREATE TABLE tsgz_data_report_import_batch (
    import_id VARCHAR(64) NOT NULL PRIMARY KEY COMMENT '导入批次标识',
    org_code VARCHAR(64) NOT NULL COMMENT '报送机构代码',
    version_type VARCHAR(16) NOT NULL COMMENT '报送任务类型：NOTICE 为年度下发，REALTIME 为主动报送',
    notice_id VARCHAR(64) COMMENT '报送任务标识，首次创建主动报送任务前为空',
    report_year VARCHAR(4) NOT NULL COMMENT '报送年度，格式为 YYYY',
    title VARCHAR(64) COMMENT '主动报送任务标题',
    status VARCHAR(16) NOT NULL COMMENT '批次状态：PENDING 为待确认，CONFIRMED 为已确认',
    payload_json LONGTEXT COMMENT '预检生成的待导入表单数据 JSON，确认后清空',
    check_context_json TEXT COMMENT '确认时用于复核任务和底稿的预检上下文 JSON，确认后清空',
    report_version VARCHAR(64) COMMENT '确认导入后生成的报送草稿版本号',
    created_by VARCHAR(64) NOT NULL COMMENT '发起预检的用户编号',
    created_at DATETIME NOT NULL COMMENT '导入批次创建时间',
    confirmed_by VARCHAR(64) COMMENT '确认导入的用户编号',
    confirmed_at DATETIME COMMENT '首次确认导入时间',
    expires_at DATETIME NOT NULL COMMENT '有效期截止时间，待确认时对应预检结果，已确认时对应首次确认结果'
) COMMENT = '数据报送 Excel 导入批次';

-- Excel 导入确认操作记录
CREATE TABLE tsgz_data_report_import_log (
    import_id VARCHAR(64) NOT NULL PRIMARY KEY COMMENT '导入批次标识，与导入批次表对应',
    operation_name VARCHAR(32) NOT NULL COMMENT '操作名称，记录为 Excel 导入确认',
    org_code VARCHAR(64) NOT NULL COMMENT '报送机构代码',
    notice_id VARCHAR(64) NOT NULL COMMENT '报送任务标识',
    report_version VARCHAR(64) NOT NULL COMMENT '确认导入后生成的报送草稿版本号',
    confirmed_by VARCHAR(64) NOT NULL COMMENT '确认导入的用户编号',
    confirmed_at DATETIME NOT NULL COMMENT '首次确认导入时间'
) COMMENT = '数据报送 Excel 导入确认操作日志';

