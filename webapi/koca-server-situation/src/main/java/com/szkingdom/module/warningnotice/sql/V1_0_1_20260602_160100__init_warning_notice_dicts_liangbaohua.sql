-- 预警通报管理初始化字典/样例机构脚本
-- 字典表字段以 PRD 和 KOCA 默认字典表说明为基础，如现场字典表字段有差异，请执行前适配。

insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_NOTICE_TYPE', '预警通报类型'
where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_NOTICE_TYPE');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'NETWORK_RISK', '网络安全风险', 1
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'NETWORK_RISK');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'THREAT_INTEL', '威胁情报', 2
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'THREAT_INTEL');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'SOFTWARE_VULN', '行业专用软件漏洞', 3
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'SOFTWARE_VULN');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'MINISTRY_NOTICE', '其他部委通报事项', 4
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'MINISTRY_NOTICE');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'TRADE_RISK', '交易运行风险', 5
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'TRADE_RISK');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'APP_SECURITY', 'APP合规安全', 6
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'APP_SECURITY');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'ZERO_REPORT', '重保零报告', 7
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'ZERO_REPORT');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_TYPE', '-1', 'OTHER', '其他事项', 8
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_TYPE' and org_code = '-1' and dict_item = 'OTHER');

insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_URGENCY_LEVEL', '预警紧急程度'
where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_URGENCY_LEVEL');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_URGENCY_LEVEL', '-1', 'PROMPT', '提示', 1
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_URGENCY_LEVEL' and org_code = '-1' and dict_item = 'PROMPT');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_URGENCY_LEVEL', '-1', 'NORMAL', '一般', 2
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_URGENCY_LEVEL' and org_code = '-1' and dict_item = 'NORMAL');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_URGENCY_LEVEL', '-1', 'URGENT', '紧急', 3
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_URGENCY_LEVEL' and org_code = '-1' and dict_item = 'URGENT');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_URGENCY_LEVEL', '-1', 'CRITICAL', '特急', 4
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_URGENCY_LEVEL' and org_code = '-1' and dict_item = 'CRITICAL');

insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_NOTICE_STATUS', '预警通报状态'
where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_NOTICE_STATUS');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_STATUS', '-1', 'DRAFT', '草稿', 1
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_STATUS' and org_code = '-1' and dict_item = 'DRAFT');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_STATUS', '-1', 'FEEDBACKING', '反馈中', 2
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_STATUS' and org_code = '-1' and dict_item = 'FEEDBACKING');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_STATUS', '-1', 'FEEDBACKED', '已反馈', 3
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_STATUS' and org_code = '-1' and dict_item = 'FEEDBACKED');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_NOTICE_STATUS', '-1', 'COMPLETED', '已完成', 4
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_NOTICE_STATUS' and org_code = '-1' and dict_item = 'COMPLETED');

insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_FEEDBACK_STATUS', '机构反馈状态'
where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_FEEDBACK_STATUS');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_FEEDBACK_STATUS', '-1', 'PENDING', '待反馈', 1
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_FEEDBACK_STATUS' and org_code = '-1' and dict_item = 'PENDING');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_FEEDBACK_STATUS', '-1', 'DRAFT', '草稿', 2
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_FEEDBACK_STATUS' and org_code = '-1' and dict_item = 'DRAFT');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_FEEDBACK_STATUS', '-1', 'SUBMITTED', '已提交', 3
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_FEEDBACK_STATUS' and org_code = '-1' and dict_item = 'SUBMITTED');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_FEEDBACK_STATUS', '-1', 'PASSED', '已完结', 4
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_FEEDBACK_STATUS' and org_code = '-1' and dict_item = 'PASSED');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_FEEDBACK_STATUS', '-1', 'REJECTED', '审核退回', 5
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_FEEDBACK_STATUS' and org_code = '-1' and dict_item = 'REJECTED');

insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_AUDIT_STATUS', '预警审核状态'
where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_AUDIT_STATUS');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_AUDIT_STATUS', '-1', 'NONE', '未提交', 1
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_AUDIT_STATUS' and org_code = '-1' and dict_item = 'NONE');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_AUDIT_STATUS', '-1', 'AUDITING', '审核中', 2
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_AUDIT_STATUS' and org_code = '-1' and dict_item = 'AUDITING');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_AUDIT_STATUS', '-1', 'PASSED', '已通过', 3
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_AUDIT_STATUS' and org_code = '-1' and dict_item = 'PASSED');
insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_AUDIT_STATUS', '-1', 'REJECTED', '已退回', 4
where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_AUDIT_STATUS' and org_code = '-1' and dict_item = 'REJECTED');

insert into TB_IT_AUDIT_WN_ORG(tenant_id, org_code, org_name, org_type, region_code)
select null, '91310000132200000X', '中信证券股份有限公司', '证券公司', 'SZ'
where not exists (select 1 from TB_IT_AUDIT_WN_ORG where tenant_id is null and org_code = '91310000132200000X');
insert into TB_IT_AUDIT_WN_ORG(tenant_id, org_code, org_name, org_type, region_code)
select null, '914403001000000001', '国泰海通证券股份有限公司', '证券公司', 'SH'
where not exists (select 1 from TB_IT_AUDIT_WN_ORG where tenant_id is null and org_code = '914403001000000001');
insert into TB_IT_AUDIT_WN_ORG(tenant_id, org_code, org_name, org_type, region_code)
select null, '914400001000000002', '易方达基金管理有限公司', '基金公司', 'GD'
where not exists (select 1 from TB_IT_AUDIT_WN_ORG where tenant_id is null and org_code = '914400001000000002');


insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_ORG_TAG', '机构标签'
    where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_ORG_TAG');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TAG', '-1', 'KEY_ORG', '重点机构', 1
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TAG' and org_code = '-1' and dict_item = 'KEY_ORG');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TAG', '-1', 'NORMAL_ORG', '普通机构', 2
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TAG' and org_code = '-1' and dict_item = 'NORMAL_ORG');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TAG', '-1', 'RISK_ORG', '风险机构', 3
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TAG' and org_code = '-1' and dict_item = 'RISK_ORG');

insert into koca_sys_dictionary (dict_code, dict_name)
select 'WN_ORG_TYPE', '机构类型/构成'
    where not exists (select 1 from koca_sys_dictionary where dict_code = 'WN_ORG_TYPE');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TYPE', '-1', 'SECURITY', '证券公司', 1
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TYPE' and org_code = '-1' and dict_item = 'SECURITY');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TYPE', '-1', 'FUND', '基金公司', 2
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TYPE' and org_code = '-1' and dict_item = 'FUND');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TYPE', '-1', 'FUTURES', '期货公司', 3
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TYPE' and org_code = '-1' and dict_item = 'FUTURES');

insert into koca_sys_dictionary_item(dict_code, org_code, dict_item, dict_item_name, dict_ord)
select 'WN_ORG_TYPE', '-1', 'OTHER', '其他', 99
    where not exists (select 1 from koca_sys_dictionary_item where dict_code = 'WN_ORG_TYPE' and org_code = '-1' and dict_item = 'OTHER');


create table if not exists TSGZ_ORG_TAG_REL (
    id bigint not null auto_increment comment '主键ID',
    org_code varchar(64) not null comment '机构编码，关联 koca_org_info_base.org_code',
    org_tag varchar(100) not null comment '标签/分组名称',
    group_tag varchar(32) not null comment '分组标签/标签属性',
    remark varchar(500) null comment '备注',
    CREATED_USER_ID varchar(64) not null default 'system' comment '创建人ID',
    CREATED_AT datetime not null default current_timestamp comment '创建时间',
    UPDATED_AT datetime not null default current_timestamp on update current_timestamp comment '更新时间',
    primary key (id),
    unique key uk_wn_org_tag_rel_owner_org_tag (CREATED_USER_ID, org_code, org_tag),
    index idx_wn_org_tag_rel_owner (CREATED_USER_ID),
    index idx_wn_org_tag_rel_org (org_code),
    index idx_wn_org_tag_rel_tag (org_tag),
    index idx_wn_org_tag_rel_group_tag (group_tag)
) comment = '预警通报机构标签关系表';

alter table koca_org_info_base
    add column CREATED_AT datetime null comment '创建时间',
    add column UPDATED_AT datetime null comment '更新时间';










