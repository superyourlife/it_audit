-- 预警通报管理表结构重建脚本（最新完整版本）
-- 用途：删除旧版预警通报相关表，并按当前代码模型重新创建完整表结构。
-- 注意：执行本脚本会删除 TB_IT_AUDIT_WN_* 和早期 wn_* 表中的全部数据，请先确认数据可丢弃或已备份。
-- 说明：当前脚本采用 MySQL 语法；tenant_id 允许为空，workflow 字段已内置。

set foreign_key_checks = 0;

drop table if exists TB_IT_AUDIT_WN_GROUP_ORG;
drop table if exists TB_IT_AUDIT_WN_GROUP;
drop table if exists TB_IT_AUDIT_WN_ATTACH;
drop table if exists TB_IT_AUDIT_WN_AUDIT;
drop table if exists TB_IT_AUDIT_WN_FEEDBACK;
drop table if exists TB_IT_AUDIT_WN_RECEIPT;
drop table if exists TB_IT_AUDIT_WN_NOTICE;
drop table if exists TB_IT_AUDIT_WN_ORG;

drop table if exists wn_group_org;
drop table if exists wn_group;
drop table if exists wn_attach;
drop table if exists wn_audit;
drop table if exists wn_feedback;
drop table if exists wn_receipt;
drop table if exists wn_notice;
drop table if exists wn_org;

set foreign_key_checks = 1;

create table TB_IT_AUDIT_WN_NOTICE (
  notice_id varchar(32) not null primary key comment '通报ID',
  tenant_id varchar(64) null comment '租户ID',
  notice_no varchar(64) not null comment '通报编号',
  title varchar(200) not null comment '通报标题',
  notice_type varchar(32) not null comment '通报类型',
  urgency_level varchar(16) not null comment '紧急程度',
  feedback_required varchar(16) not null comment '反馈要求 REQUIRED/OPTIONAL',
  long_term_flag varchar(1) default '0' comment '长期有效标识',
  deadline_time timestamp null comment '反馈截止时间',
  cc_targets varchar(500) null comment '抄送对象',
  important_flag varchar(1) default '0' comment '重点通知标识',
  remind_nodes varchar(200) null comment '提醒节点',
  custom_remind_type varchar(16) null comment '自定义提醒类型',
  custom_remind_value int null comment '自定义提醒数值',
  custom_remind_unit varchar(16) null comment '自定义提醒单位',
  custom_remind_content varchar(500) null comment '自定义提醒文案',
  content text null comment '通报正文',
  status varchar(32) not null comment '通报状态 DRAFT/FEEDBACKING/FEEDBACKED/COMPLETED',
  publish_org varchar(100) null comment '下发单位',
  creator_no varchar(64) null comment '创建人编号',
  creator_name varchar(100) null comment '创建人名称',
  publish_time timestamp null comment '发布时间',
  create_time timestamp not null comment '创建时间',
  update_time timestamp not null comment '更新时间'
) comment='预警通报主表';

create table TB_IT_AUDIT_WN_RECEIPT (
  receipt_id varchar(32) not null primary key comment '接收明细ID',
  tenant_id varchar(64) null comment '租户ID',
  notice_id varchar(32) not null comment '通报ID',
  org_code varchar(64) not null comment '机构编码',
  org_name varchar(200) not null comment '机构名称',
  org_type varchar(64) null comment '机构类型',
  read_status varchar(16) default 'UNREAD' comment '阅读状态',
  read_time timestamp null comment '阅读时间',
  feedback_status varchar(32) default 'PENDING' comment '反馈状态',
  audit_status varchar(32) default 'NONE' comment '审核状态',
  process_instance_id varchar(64) null comment '流程实例ID',
  workflow_status varchar(32) null comment '流程状态 RUNNING/COMPLETED',
  workflow_node varchar(32) null comment '流程业务节点 PROCESS/AUDIT/END',
  overdue_flag varchar(1) default '0' comment '逾期标识',
  urge_count int default 0 comment '催办次数',
  last_urge_time timestamp null comment '最近催办时间',
  create_time timestamp not null comment '创建时间',
  update_time timestamp not null comment '更新时间'
) comment='预警通报机构接收明细';

create table TB_IT_AUDIT_WN_FEEDBACK (
  feedback_id varchar(32) not null primary key comment '反馈ID',
  tenant_id varchar(64) null comment '租户ID',
  receipt_id varchar(32) not null comment '接收明细ID',
  notice_id varchar(32) not null comment '通报ID',
  org_code varchar(64) not null comment '机构编码',
  org_name varchar(200) not null comment '机构名称',
  dispose_conclusion varchar(32) null comment '处置结论',
  finish_time timestamp null comment '完成时间',
  contact_name varchar(100) null comment '联系人',
  contact_phone varchar(64) null comment '联系电话',
  feedback_content text null comment '反馈结论',
  submit_status varchar(32) not null comment '提交状态 DRAFT/SUBMITTED',
  audit_status varchar(32) not null comment '审核状态 NONE/AUDITING/PASSED/REJECTED',
  process_instance_id varchar(64) null comment '流程实例ID',
  workflow_node varchar(32) null comment '反馈时流程业务节点',
  submitter_no varchar(64) null comment '提交人编号',
  submitter_name varchar(100) null comment '提交人名称',
  submit_time timestamp null comment '提交时间',
  create_time timestamp not null comment '创建时间',
  update_time timestamp not null comment '更新时间'
) comment='机构处置反馈';

create table TB_IT_AUDIT_WN_AUDIT (
  audit_id varchar(32) not null primary key comment '审核记录ID',
  tenant_id varchar(64) null comment '租户ID',
  feedback_id varchar(32) not null comment '反馈ID',
  receipt_id varchar(32) not null comment '接收明细ID',
  notice_id varchar(32) not null comment '通报ID',
  audit_result varchar(32) not null comment '审核结论 PASSED/REJECTED',
  audit_opinion varchar(1000) null comment '审核意见',
  process_instance_id varchar(64) null comment '流程实例ID',
  workflow_node varchar(32) null comment '审核后流程业务节点',
  auditor_no varchar(64) null comment '审核人编号',
  auditor_name varchar(100) null comment '审核人名称',
  audit_time timestamp not null comment '审核时间'
) comment='预警反馈审核记录';

create table TB_IT_AUDIT_WN_ATTACH (
  attachment_id varchar(32) not null primary key comment '附件ID',
  tenant_id varchar(64) null comment '租户ID',
  biz_id varchar(32) not null comment '业务ID',
  biz_type varchar(32) not null comment '业务类型 NOTICE/FEEDBACK',
  file_id varchar(100) null comment '文件服务ID',
  file_name varchar(300) not null comment '文件名称',
  file_type varchar(32) null comment '文件类型',
  file_size bigint null comment '文件大小',
  file_url varchar(1000) null comment '文件访问地址',
  create_time timestamp not null comment '创建时间'
) comment='预警通报附件关联';

create table TB_IT_AUDIT_WN_ORG (
  org_code varchar(64) not null comment '机构编码',
  tenant_id varchar(64) null comment '租户ID',
  org_name varchar(200) not null comment '机构名称',
  org_type varchar(64) null comment '机构类型',
  region_code varchar(64) null comment '辖区编码',
  primary key (org_code)
) comment='预警通报机构搜索基础表';

create unique index uk_tiawn_notice_no on TB_IT_AUDIT_WN_NOTICE (tenant_id, notice_no);
create index idx_tiawn_notice_status on TB_IT_AUDIT_WN_NOTICE (tenant_id, status);
create index idx_tiawn_notice_type on TB_IT_AUDIT_WN_NOTICE (tenant_id, notice_type);
create index idx_tiawn_notice_pub on TB_IT_AUDIT_WN_NOTICE (tenant_id, publish_time);

create unique index uk_tiawn_receipt_org on TB_IT_AUDIT_WN_RECEIPT (tenant_id, notice_id, org_code);
create index idx_tiawn_receipt_notice on TB_IT_AUDIT_WN_RECEIPT (tenant_id, notice_id);
create index idx_tiawn_receipt_org on TB_IT_AUDIT_WN_RECEIPT (tenant_id, org_code);
create index idx_tiawn_receipt_status on TB_IT_AUDIT_WN_RECEIPT (tenant_id, feedback_status, audit_status);
create index idx_tiawn_receipt_process on TB_IT_AUDIT_WN_RECEIPT (process_instance_id);

create index idx_tiawn_feedback_receipt on TB_IT_AUDIT_WN_FEEDBACK (tenant_id, receipt_id);
create index idx_tiawn_feedback_notice on TB_IT_AUDIT_WN_FEEDBACK (tenant_id, notice_id);
create index idx_tiawn_feedback_audit on TB_IT_AUDIT_WN_FEEDBACK (tenant_id, audit_status);
create index idx_tiawn_feedback_submit on TB_IT_AUDIT_WN_FEEDBACK (tenant_id, submit_time);
create index idx_tiawn_feedback_process on TB_IT_AUDIT_WN_FEEDBACK (process_instance_id);

create index idx_tiawn_audit_feedback on TB_IT_AUDIT_WN_AUDIT (tenant_id, feedback_id);
create index idx_tiawn_audit_notice on TB_IT_AUDIT_WN_AUDIT (tenant_id, notice_id);
create index idx_tiawn_audit_process on TB_IT_AUDIT_WN_AUDIT (process_instance_id);

create index idx_tiawn_attach_biz on TB_IT_AUDIT_WN_ATTACH (tenant_id, biz_id, biz_type);

create index idx_tiawn_org_name on TB_IT_AUDIT_WN_ORG (tenant_id, org_name);
create index idx_tiawn_org_type on TB_IT_AUDIT_WN_ORG (tenant_id, org_type);
