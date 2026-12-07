-- Merge one-to-one warning feedback data into TSGZ_WARN_RECEIPT.
-- The old TSGZ_WARN_FEEDBACK rows are backed up before the source table is dropped.

set @has_dispose_conclusion := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'dispose_conclusion'
);
set @ddl := if(
    @has_dispose_conclusion = 0,
    'alter table TSGZ_WARN_RECEIPT add column dispose_conclusion varchar(32) null comment ''dispose conclusion'' after last_urge_time',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_finish_time := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'finish_time'
);
set @ddl := if(
    @has_finish_time = 0,
    'alter table TSGZ_WARN_RECEIPT add column finish_time datetime null comment ''finish time'' after dispose_conclusion',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_contact_name := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'contact_name'
);
set @ddl := if(
    @has_contact_name = 0,
    'alter table TSGZ_WARN_RECEIPT add column contact_name varchar(64) null comment ''contact name'' after finish_time',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_contact_phone := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'contact_phone'
);
set @ddl := if(
    @has_contact_phone = 0,
    'alter table TSGZ_WARN_RECEIPT add column contact_phone varchar(32) null comment ''contact phone'' after contact_name',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_feedback_content := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'feedback_content'
);
set @ddl := if(
    @has_feedback_content = 0,
    'alter table TSGZ_WARN_RECEIPT add column feedback_content text null comment ''feedback content'' after contact_phone',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_submit_user_id := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'submit_user_id'
);
set @ddl := if(
    @has_submit_user_id = 0,
    'alter table TSGZ_WARN_RECEIPT add column submit_user_id varchar(64) null comment ''submit user id'' after feedback_content',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_submit_user_name := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'submit_user_name'
);
set @ddl := if(
    @has_submit_user_name = 0,
    'alter table TSGZ_WARN_RECEIPT add column submit_user_name varchar(100) null comment ''submit user name'' after submit_user_id',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_submit_time := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and column_name = 'submit_time'
);
set @ddl := if(
    @has_submit_time = 0,
    'alter table TSGZ_WARN_RECEIPT add column submit_time datetime null comment ''submit time'' after submit_user_name',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_feedback_table := (
    select count(1)
    from information_schema.tables
    where table_schema = database()
      and table_name = 'TSGZ_WARN_FEEDBACK'
);

set @ddl := if(
    @has_feedback_table > 0,
    'create table if not exists TSGZ_WARN_FEEDBACK_BAK_20260726 like TSGZ_WARN_FEEDBACK',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @ddl := if(
    @has_feedback_table > 0,
    'insert ignore into TSGZ_WARN_FEEDBACK_BAK_20260726 select * from TSGZ_WARN_FEEDBACK',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @ddl := if(
    @has_feedback_table > 0,
    'update TSGZ_WARN_RECEIPT r join (select f.* from TSGZ_WARN_FEEDBACK f left join TSGZ_WARN_FEEDBACK f2 on f2.receipt_id = f.receipt_id and (coalesce(f2.submit_time, f2.updated_at, f2.created_at) > coalesce(f.submit_time, f.updated_at, f.created_at) or (coalesce(f2.submit_time, f2.updated_at, f2.created_at) = coalesce(f.submit_time, f.updated_at, f.created_at) and f2.feedback_id > f.feedback_id)) where f2.feedback_id is null) f on f.receipt_id = r.receipt_id set r.dispose_conclusion = coalesce(r.dispose_conclusion, f.dispose_conclusion), r.finish_time = coalesce(r.finish_time, f.finish_time), r.contact_name = coalesce(r.contact_name, f.contact_name), r.contact_phone = coalesce(r.contact_phone, f.contact_phone), r.feedback_content = coalesce(r.feedback_content, f.feedback_content), r.submit_user_id = coalesce(r.submit_user_id, f.submit_user_id), r.submit_user_name = coalesce(r.submit_user_name, f.submit_user_name), r.submit_time = coalesce(r.submit_time, f.submit_time, f.updated_at, f.created_at), r.feedback_status = ''SUBMITTED'', r.updated_at = greatest(coalesce(r.updated_at, ''1970-01-01 00:00:00''), coalesce(f.updated_at, f.submit_time, f.created_at, ''1970-01-01 00:00:00''))',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @ddl := if(
    @has_feedback_table > 0,
    'update TSGZ_WARN_ATTACHMENT a join TSGZ_WARN_FEEDBACK f on f.feedback_id = a.biz_id set a.biz_id = f.receipt_id where a.biz_type = ''FEEDBACK''',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_receipt_submit_idx := (
    select count(1)
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'TSGZ_WARN_RECEIPT'
      and index_name = 'idx_tsgz_warn_receipt_submit'
);
set @ddl := if(
    @has_receipt_submit_idx = 0,
    'alter table TSGZ_WARN_RECEIPT add index idx_tsgz_warn_receipt_submit (notice_id, submit_time)',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @ddl := if(
    @has_feedback_table > 0,
    'drop table TSGZ_WARN_FEEDBACK',
    'select 1'
);
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;
