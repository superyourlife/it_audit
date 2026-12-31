-- 预警通报 1.0 的表结构（取自 2026-12-31 用户提供的建表语句）和用到的系统表（只保留相关列）
create table TSGZ_WARN_NOTICE (
  notice_id varchar(32) not null primary key, notice_no varchar(64) not null, title varchar(200) not null, notice_type varchar(32) not null,
  urgency_level varchar(16) not null, feedback_required varchar(16) not null, long_term_flag varchar(1) default '0' not null, deadline_time datetime,
  tech_audit_required varchar(1) default '0' not null, notice_status varchar(32) not null, important_flag varchar(1) default '0' not null,
  remind_nodes varchar(200), custom_remind_type varchar(16), custom_remind_value int, custom_remind_unit varchar(16), custom_remind_content varchar(500),
  content text, target_scope_desc varchar(500), target_org_count int default 0, publisher_role_type varchar(32), publisher_agency_code varchar(64),
  publisher_agency_name varchar(100), publish_time datetime, created_user_id varchar(64), created_user_name varchar(100),
  created_at datetime default current_timestamp not null, updated_at datetime default current_timestamp not null, custom_form mediumtext);
create table TSGZ_WARN_RECEIPT (
  receipt_id varchar(32) not null primary key, notice_id varchar(32) not null, org_code varchar(64) not null, org_name varchar(200), org_type varchar(64),
  csrc_region_name varchar(100), read_time datetime, feedback_status varchar(32) default 'PENDING' not null, last_urge_time datetime,
  dispose_conclusion varchar(32), finish_time datetime, contact_name varchar(64), contact_phone varchar(32), feedback_content text,
  submit_user_id varchar(64), submit_user_name varchar(100), submit_time datetime, created_at datetime default current_timestamp not null,
  updated_at datetime default current_timestamp not null, is_forward varchar(255), custom_draft mediumtext, custom_rows mediumtext, custom_revision int default 0 not null);
create table TSGZ_WARN_AUDIT (
  audit_id varchar(32) not null primary key, notice_id varchar(32) not null, audit_result varchar(16) not null, audit_opinion varchar(1000),
  auditor_user_id varchar(64), auditor_role varchar(100), auditor_agency_code varchar(64), auditor_agency_name varchar(100), audit_time datetime not null);
create table TSGZ_WARN_CC (
  cc_id varchar(32) not null primary key, notice_id varchar(32) not null, cc_user_id varchar(32) not null, read_time datetime,
  created_at datetime default current_timestamp not null, updated_at datetime default current_timestamp not null);
create table TSGZ_WARN_FORM_EVENT (
  event_id varchar(40) not null primary key, receipt_id varchar(64) not null, event_type varchar(24) not null, actor varchar(200) not null,
  opinion varchar(1000), revision int not null, event_time datetime not null);
create table TSGZ_WARN_ATTACHMENT (
  attachment_id varchar(32) not null primary key, biz_type varchar(32) not null, biz_id varchar(32) not null, file_id varchar(100) not null,
  file_name varchar(300) not null, file_type varchar(32), file_size bigint, file_url varchar(1000), created_user_id varchar(64),
  created_user_name varchar(100), created_at datetime default current_timestamp not null);

create table koca_org_info_base (org_code varchar(64) primary key, org_name varchar(200), org_full_name varchar(200), org_type varchar(64),
  csrc_region_name varchar(100), unified_social_credit_code varchar(64));
create table koca_sys_dictionary_item (dict_code varchar(64), org_code varchar(64), dict_item varchar(64), dict_item_name varchar(200), parent_dict_item varchar(64));
create table koca_user_info_base (user_no varchar(64) primary key, user_name varchar(100), mobile_tel varchar(32));
create table koca_user_org_info (user_no varchar(64), org_code varchar(64));
create table koca_user_role_info (user_no varchar(64), role_no varchar(64));
create table koca_role_info (role_no varchar(64), role_name varchar(100));

insert into koca_sys_dictionary_item values ('ORG_TYPE','-1','01','证券公司','JYJG'),('ORG_TYPE','-1','02','基金公司','JYJG'),('ORG_TYPE','-1','03','期货公司','JYJG'),
  ('ORG_TYPE','-1','11','证券交易所','HXJG'),('ORG_TYPE','-1','12','会管单位','HXJG');
insert into koca_org_info_base values ('SSE','上交所','上海证券交易所','11','上海','91S'),('CSDC','中国结算','中国证券登记结算有限责任公司','12','北京','91C'),
  ('ZQ1','首创证券','首创证券股份有限公司','01','北京','91A'),('ZQ2','国泰海通','国泰海通证券股份有限公司','01','上海','91B'),
  ('QH1','国信期货','国信期货有限责任公司','03','上海','91D'),('JJ1','华安基金','华安基金管理有限公司','02','上海','91E');
insert into koca_user_info_base values ('zq1','赵一','13800000001'),('sse','孙二','13800000002'),('jj1',null,null);
insert into koca_user_org_info values ('zq1','ZQ1'),('sse','SSE');
insert into koca_role_info values ('10006','核心机构运维人员'),('20260714','经营机构运维人员'),('T1','交易监测运维');
insert into koca_user_role_info values ('zq1','20260714');
