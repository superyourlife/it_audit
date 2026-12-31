-- 预警通报 2.0 表结构。证联网、互联网两边都要执行，执行期间停掉双网同步。
-- 适用 MySQL 8 和金仓 V8（MySQL 兼容模式）。
-- 旧数据不做转换：先执行 docs/sql/预警通报2.0_清空旧数据_两端执行_xuyz.sql，再执行本脚本。

-- ===== 通报主表 =====
-- 预警等级只有“网络安全应急指挥”才有，其他类型为空，页面显示“--”
ALTER TABLE TSGZ_WARN_NOTICE MODIFY COLUMN urgency_level VARCHAR(16) NULL COMMENT '预警等级：BLUE-蓝色 YELLOW-黄色 ORANGE-橙色 RED-红色，仅网络安全应急指挥有值';
-- 正文改为富文本
ALTER TABLE TSGZ_WARN_NOTICE MODIFY COLUMN content MEDIUMTEXT NULL COMMENT '通报正文（富文本，保存前已过滤）';
ALTER TABLE TSGZ_WARN_NOTICE MODIFY COLUMN notice_status VARCHAR(32) NOT NULL COMMENT '通报状态：DRAFT-草稿 PENDING_AUDIT-待科技司审核 AUDIT_REJECTED-已驳回 PUBLISHED-已发布 COMPLETED-已完成 ARCHIVED-已归档';
ALTER TABLE TSGZ_WARN_NOTICE MODIFY COLUMN remind_nodes VARCHAR(200) NULL COMMENT '截止前提醒，多个值逗号分隔：BEFORE_24H,BEFORE_1H；下发后24小时未读提醒必有，不在此保存';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN publisher_unit VARCHAR(64) NULL COMMENT '下发单位：KJS-科技司 ZZJS-中证技术 ZJJ_辖区-证监局';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN feedback_audit_required VARCHAR(1) DEFAULT '0' NOT NULL COMMENT '是否审核机构反馈：1-是 0-否';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN target_json MEDIUMTEXT NULL COMMENT '下发对象名单，下发时据此生成回执';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN cc_json MEDIUMTEXT NULL COMMENT '抄送对象名单，下发时据此生成抄送记录';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN schedule_json VARCHAR(500) NULL COMMENT '草稿上的定时设置';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN source_notice_id VARCHAR(32) NULL COMMENT '来源通报ID';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN source_type VARCHAR(16) NULL COMMENT '来源方式：REISSUE-再次下发 FORWARD-证监局转发';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN schedule_id VARCHAR(32) NULL COMMENT '所属定时任务ID';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN deadline_minutes INT NULL COMMENT '定时任务生成的通报：下发后多少分钟截止';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN data_source VARCHAR(16) DEFAULT 'MANUAL' NOT NULL COMMENT '数据来源：MANUAL-手工 SCHEDULE-定时 HUAQING-华清';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN completed_at DATETIME NULL COMMENT '完成时间，满30天自动归档';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN archived_at DATETIME NULL COMMENT '归档时间';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN archive_type VARCHAR(16) NULL COMMENT '归档方式：AUTO-自动 MANUAL-人工关闭';
ALTER TABLE TSGZ_WARN_NOTICE ADD COLUMN archived_by VARCHAR(200) NULL COMMENT '归档人';

-- ===== 机构回执 =====
-- 逾期、已归档不落库，查询时按截止时间和通报状态得出，避免两边同时改同一列
ALTER TABLE TSGZ_WARN_RECEIPT MODIFY COLUMN feedback_status VARCHAR(32) DEFAULT 'PENDING' NOT NULL COMMENT '办理状态：PENDING-待处理 REVIEW-待审核 REJECT-被驳回 DONE-已完成';
ALTER TABLE TSGZ_WARN_RECEIPT MODIFY COLUMN dispose_conclusion VARCHAR(32) NULL COMMENT '反馈结论：FIXED/UNFIXED/NO_RISK（通常类型） TRUE/FALSE（交易运行风险） NORMAL/ABNORMAL（重保零报告）';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN audience VARCHAR(16) NULL COMMENT '限定可见角色：OPS-运维人员 TRADE-交易监测运维，为空不限';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN read_user_name VARCHAR(100) NULL COMMENT '首次阅读人姓名';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN read_user_phone VARCHAR(32) NULL COMMENT '首次阅读人电话';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN incident_contact VARCHAR(500) NULL COMMENT '重保零报告：当事机构、应急联系人及联系方式';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN incident_time_place VARCHAR(500) NULL COMMENT '重保零报告：事件发生时间、地点';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN incident_summary VARCHAR(2000) NULL COMMENT '重保零报告：事件简要经过';
ALTER TABLE TSGZ_WARN_RECEIPT ADD COLUMN done_time DATETIME NULL COMMENT '办理完成时间';

-- ===== 审核记录：逐条保留 =====
ALTER TABLE TSGZ_WARN_AUDIT ADD COLUMN audit_type VARCHAR(16) DEFAULT 'TECH' NOT NULL COMMENT '审核类别：TECH-科技司审核通报 FEEDBACK-下发单位审核机构反馈';
ALTER TABLE TSGZ_WARN_AUDIT ADD COLUMN receipt_id VARCHAR(32) NULL COMMENT '机构回执ID，审核机构反馈时有值';

-- ===== 抄送：由按用户改为按单位 =====
ALTER TABLE TSGZ_WARN_CC MODIFY COLUMN cc_user_id VARCHAR(32) NULL COMMENT '已停用（1.0 按用户抄送）';
ALTER TABLE TSGZ_WARN_CC ADD COLUMN target_code VARCHAR(64) NULL COMMENT '抄送单位：KJS-科技司 ZJJ_辖区-证监局，其他为机构编码';
ALTER TABLE TSGZ_WARN_CC ADD COLUMN target_name VARCHAR(200) NULL COMMENT '抄送单位名称';
ALTER TABLE TSGZ_WARN_CC ADD COLUMN audience VARCHAR(16) NULL COMMENT '限定可见角色：OPS-运维人员 TRADE-交易监测运维，为空不限';
ALTER TABLE TSGZ_WARN_CC ADD COLUMN read_user_name VARCHAR(100) NULL COMMENT '首次阅读人姓名';
ALTER TABLE TSGZ_WARN_CC ADD COLUMN read_user_phone VARCHAR(32) NULL COMMENT '首次阅读人电话';

-- ===== 反馈流水：保留每次提交的内容 =====
ALTER TABLE TSGZ_WARN_FORM_EVENT ADD COLUMN content MEDIUMTEXT NULL COMMENT '提交时的完整反馈内容（JSON）';

-- ===== 新表：定时任务（只在证联网使用，不参与双网同步）=====
CREATE TABLE TSGZ_WARN_SCHEDULE (
    schedule_id       VARCHAR(32)  NOT NULL COMMENT '定时任务ID',
    task_no           VARCHAR(64)  NOT NULL COMMENT '任务编号',
    title             VARCHAR(200) NOT NULL COMMENT '通报标题',
    notice_type       VARCHAR(32)  NOT NULL COMMENT '通报类型',
    publisher_unit    VARCHAR(64)  NOT NULL COMMENT '下发单位',
    content_json      MEDIUMTEXT   NOT NULL COMMENT '通报内容和设置，每次执行据此新建通报',
    period_unit       VARCHAR(8)   NOT NULL COMMENT '周期单位：DAY/WEEK/MONTH/YEAR',
    period_interval   INT          NOT NULL COMMENT '周期间隔',
    run_time          VARCHAR(5)   NOT NULL COMMENT '下发时刻 HH:mm',
    start_date        DATE         NOT NULL COMMENT '任务开始日期',
    end_date          DATE         NOT NULL COMMENT '任务结束日期',
    next_run_at       DATETIME     NULL COMMENT '下次执行时间',
    last_run_at       DATETIME     NULL COMMENT '最近执行时间',
    run_count         INT          DEFAULT 0 NOT NULL COMMENT '已执行次数',
    status            VARCHAR(16)  NOT NULL COMMENT '状态：ACTIVE-执行中 COMPLETED-已结束 TERMINATED-已终止',
    last_error        VARCHAR(500) NULL COMMENT '最近一次执行失败的原因',
    terminated_by     VARCHAR(200) NULL COMMENT '终止人',
    terminated_at     DATETIME     NULL COMMENT '终止时间',
    created_user_id   VARCHAR(64)  NULL COMMENT '创建人ID',
    created_user_name VARCHAR(100) NULL COMMENT '创建人姓名',
    created_at        DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updated_at        DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间',
    PRIMARY KEY (schedule_id)
) COMMENT = '预警通报定时任务表';
CREATE INDEX IDX_WARN_SCHEDULE_NEXT ON TSGZ_WARN_SCHEDULE (status, next_run_at);

-- ===== 新表：发送给科技司、证监局的审核意见 =====
CREATE TABLE TSGZ_WARN_OPINION (
    opinion_id     VARCHAR(32)   NOT NULL COMMENT '主键',
    audit_id       VARCHAR(32)   NOT NULL COMMENT '审核记录ID',
    notice_id      VARCHAR(32)   NOT NULL COMMENT '通报ID',
    receipt_id     VARCHAR(32)   NOT NULL COMMENT '机构回执ID',
    org_name       VARCHAR(200)  NULL COMMENT '被审核机构名称',
    audit_opinion  VARCHAR(1000) NULL COMMENT '审核意见',
    sender_name    VARCHAR(200)  NULL COMMENT '发送单位和审核人',
    receiver_code  VARCHAR(64)   NOT NULL COMMENT '接收单位：KJS-科技司 ZJJ_辖区-证监局',
    read_time      DATETIME      NULL COMMENT '首次阅读时间',
    created_at     DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    updated_at     DATETIME      DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间',
    PRIMARY KEY (opinion_id)
) COMMENT = '预警通报审核意见发送表';
CREATE INDEX IDX_WARN_OPINION_RECEIVER ON TSGZ_WARN_OPINION (receiver_code, created_at);
CREATE INDEX IDX_WARN_OPINION_NOTICE ON TSGZ_WARN_OPINION (notice_id);
CREATE INDEX IDX_SYNC_TSGZ_WARN_OPINION ON TSGZ_WARN_OPINION (updated_at, opinion_id);

-- ===== 新表：系统内提醒和催办 =====
CREATE TABLE TSGZ_WARN_REMIND (
    remind_id    VARCHAR(32)  NOT NULL COMMENT '主键',
    notice_id    VARCHAR(32)  NOT NULL COMMENT '通报ID',
    receipt_id   VARCHAR(32)  NOT NULL COMMENT '机构回执ID',
    org_code     VARCHAR(64)  NOT NULL COMMENT '接收单位',
    remind_type  VARCHAR(16)  NOT NULL COMMENT '类型：UNREAD_24H-下发24小时未读 BEFORE_24H-截止前24小时 BEFORE_1H-截止前1小时 URGE-催办',
    remind_key   VARCHAR(16)  NOT NULL COMMENT '去重键：催办为日期（同一机构每天一次），其他为 ONCE',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '生成时间',
    read_time    DATETIME     NULL COMMENT '阅读时间',
    updated_at   DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '更新时间',
    PRIMARY KEY (remind_id)
) COMMENT = '预警通报提醒表';
CREATE UNIQUE INDEX UK_WARN_REMIND ON TSGZ_WARN_REMIND (receipt_id, remind_type, remind_key);
CREATE INDEX IDX_WARN_REMIND_ORG ON TSGZ_WARN_REMIND (org_code, read_time);
CREATE INDEX IDX_WARN_REMIND_NOTICE ON TSGZ_WARN_REMIND (notice_id);
CREATE INDEX IDX_SYNC_TSGZ_WARN_REMIND ON TSGZ_WARN_REMIND (updated_at, remind_id);

-- ===== 索引 =====
CREATE INDEX IDX_WARN_NOTICE_SOURCE ON TSGZ_WARN_NOTICE (source_notice_id);
CREATE INDEX IDX_WARN_NOTICE_STATUS_PUB ON TSGZ_WARN_NOTICE (notice_status, publish_time);
CREATE INDEX IDX_WARN_RECEIPT_NOTICE_ORG ON TSGZ_WARN_RECEIPT (notice_id, org_code);
CREATE INDEX IDX_WARN_RECEIPT_ORG_NOTICE ON TSGZ_WARN_RECEIPT (org_code, notice_id);
CREATE INDEX IDX_WARN_CC_TARGET ON TSGZ_WARN_CC (target_code, notice_id);
CREATE INDEX IDX_WARN_AUDIT_RECEIPT ON TSGZ_WARN_AUDIT (receipt_id);
