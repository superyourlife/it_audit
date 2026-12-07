alter table TSGZ_WARN_CC
  add column read_time datetime null comment '抄送查看时间' after cc_target_name,
  add column updated_at datetime not null default current_timestamp comment '更新时间' after created_at;

create index idx_tsgz_warn_cc_read on TSGZ_WARN_CC (cc_target_code, read_time);
