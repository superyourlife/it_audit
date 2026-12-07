-- Migration: move warning-notice organization tag relations out of koca_org_info_base.
--
-- Target table shape follows the confirmed relation model:
--   one row = one organization has one tag/group name.
--   org_tag stores the tag/group name.
--   group_tag stores the tag property/type, such as system/custom/special.
--   composition is derived by joining koca_org_info_base and grouping org_type.
--
-- Old model:
--   1. Tag/group header row: parent_org = '-1', org_code like WG000003.
--   2. Header org_name is the tag/group name, such as 标签A.
--   3. Header/child org_tag is the tag property and maps to new group_tag.
--   4. Tagged organizations point to the header through parent_org = WG000003.
--
-- Before running:
--   1. Back up the database.
--   2. Confirm old koca_org_info_base has org_tag, CREATED_AT, UPDATED_AT columns.
--   3. Confirm old warning tag pseudo rows use parent_org = '-1' and org_code like WG000001.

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

-- Compatible upgrade for databases where TSGZ_ORG_TAG_REL already exists without group_tag.
set @has_group_tag := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_ORG_TAG_REL'
      and column_name = 'group_tag'
);
set @ddl := if(
    @has_group_tag = 0,
    'alter table TSGZ_ORG_TAG_REL add column group_tag varchar(32) null comment ''分组标签/标签属性'' after org_tag',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

alter table TSGZ_ORG_TAG_REL
    modify column org_tag varchar(100) not null comment '标签/分组名称';

update TSGZ_ORG_TAG_REL
set group_tag = 'CUSTOM'
where group_tag is null or group_tag = '';

alter table TSGZ_ORG_TAG_REL
    modify column group_tag varchar(32) not null comment '分组标签/标签属性';

set @has_created_user_id := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_ORG_TAG_REL'
      and column_name = 'CREATED_USER_ID'
);
set @ddl := if(
    @has_created_user_id = 0,
    'alter table TSGZ_ORG_TAG_REL add column CREATED_USER_ID varchar(64) null comment ''创建人ID'' after remark',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

update TSGZ_ORG_TAG_REL
set CREATED_USER_ID = 'system'
where CREATED_USER_ID is null or CREATED_USER_ID = '';

alter table TSGZ_ORG_TAG_REL
    modify column CREATED_USER_ID varchar(64) not null default 'system' comment '创建人ID';

set @has_group_tag_idx := (
    select count(1)
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'TSGZ_ORG_TAG_REL'
      and index_name = 'idx_wn_org_tag_rel_group_tag'
);
set @ddl := if(
    @has_group_tag_idx = 0,
    'alter table TSGZ_ORG_TAG_REL add index idx_wn_org_tag_rel_group_tag (group_tag)',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_owner_idx := (
    select count(1)
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'TSGZ_ORG_TAG_REL'
      and index_name = 'idx_wn_org_tag_rel_owner'
);
set @ddl := if(
    @has_owner_idx = 0,
    'alter table TSGZ_ORG_TAG_REL add index idx_wn_org_tag_rel_owner (CREATED_USER_ID)',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_old_org_tag_uk := (
    select count(1)
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'TSGZ_ORG_TAG_REL'
      and index_name = 'uk_wn_org_tag_rel_org_tag'
);
set @ddl := if(
    @has_old_org_tag_uk > 0,
    'alter table TSGZ_ORG_TAG_REL drop index uk_wn_org_tag_rel_org_tag',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_owner_org_tag_uk := (
    select count(1)
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'TSGZ_ORG_TAG_REL'
      and index_name = 'uk_wn_org_tag_rel_owner_org_tag'
);
set @ddl := if(
    @has_owner_org_tag_uk = 0,
    'alter table TSGZ_ORG_TAG_REL add unique key uk_wn_org_tag_rel_owner_org_tag (CREATED_USER_ID, org_code, org_tag)',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

-- Backup old rows touched by this migration.
create table if not exists TSGZ_ORG_INFO_BASE_TAG_BAK_20260715 like koca_org_info_base;

insert ignore into TSGZ_ORG_INFO_BASE_TAG_BAK_20260715
select g.*
from koca_org_info_base g
where g.parent_org = '-1'
  and g.org_code regexp '^WG[0-9]{6}$';

insert ignore into TSGZ_ORG_INFO_BASE_TAG_BAK_20260715
select o.*
from koca_org_info_base o
join koca_org_info_base g on g.org_code = o.parent_org
where g.parent_org = '-1'
  and g.org_code regexp '^WG[0-9]{6}$'
  and o.parent_org is not null
  and o.parent_org != '-1';

-- Migrate old organization-tag relations only. No tag header rows are inserted.
-- old g.org_name -> new org_tag
-- old g.org_tag/o.org_tag -> new group_tag
insert into TSGZ_ORG_TAG_REL (
    org_code,
    org_tag,
    group_tag,
    remark,
    CREATED_USER_ID,
    CREATED_AT,
    UPDATED_AT
)
select
    o.org_code,
    g.org_name,
    coalesce(g.org_tag, o.org_tag, 'CUSTOM'),
    g.remark,
    'system',
    coalesce(o.CREATED_AT, current_timestamp),
    coalesce(o.UPDATED_AT, o.CREATED_AT, current_timestamp)
from koca_org_info_base o
join koca_org_info_base g on g.org_code = o.parent_org
where g.parent_org = '-1'
  and g.org_name is not null
  and g.org_name != ''
  and g.org_code regexp '^WG[0-9]{6}$'
  and o.parent_org is not null
  and o.parent_org != '-1'
on duplicate key update
    group_tag = values(group_tag),
    remark = values(remark),
    UPDATED_AT = values(UPDATED_AT);

-- Check migrated relation count.
select 'migrated_org_tag_relation_count' as check_item, count(1) as check_count
from TSGZ_ORG_TAG_REL;

-- Cleanup old warning-notice tag traces from organization master table.
-- Step 1: delete old pseudo organization rows used only as tag headers.
delete g
from koca_org_info_base g
where g.parent_org = '-1'
  and g.org_code regexp '^WG[0-9]{6}$'
  and exists (
      select 1
      from TSGZ_ORG_INFO_BASE_TAG_BAK_20260715 b
      where b.org_code = g.org_code
  );

-- Step 2: clear old tag linkage only for rows whose parent_org pointed to an old WG pseudo tag.
-- This avoids touching real organization hierarchy relations.
update koca_org_info_base o
join TSGZ_ORG_INFO_BASE_TAG_BAK_20260715 g on g.org_code = o.parent_org
join TSGZ_ORG_TAG_REL r on r.org_code = o.org_code and r.org_tag = g.org_name
set
    o.parent_org = null,
    o.org_tag = null,
    o.UPDATED_AT = current_timestamp
where g.parent_org = '-1'
  and g.org_name is not null
  and g.org_name != ''
  and g.org_code regexp '^WG[0-9]{6}$';

-- Final checks. Both counts should be 0.
select 'remaining_old_tag_header_count' as check_item, count(1) as check_count
from koca_org_info_base
where parent_org = '-1'
  and org_code regexp '^WG[0-9]{6}$';

select 'remaining_old_tag_relation_count' as check_item, count(1) as check_count
from koca_org_info_base o
join TSGZ_ORG_INFO_BASE_TAG_BAK_20260715 g on g.org_code = o.parent_org
where g.parent_org = '-1'
  and g.org_code regexp '^WG[0-9]{6}$'
  and o.parent_org is not null;
