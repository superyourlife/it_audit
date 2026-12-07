CREATE TABLE IF NOT EXISTS tsgz_user_external_identity (
    provider VARCHAR(32) NOT NULL COMMENT '身份来源，如 zzjs_we_chat',
    external_user_id VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '第三方用户标识',
    local_user_no VARCHAR(32) NOT NULL COMMENT '本系统用户编号',
    binding_status CHAR(1) NOT NULL DEFAULT '0' COMMENT '绑定状态：0 有效',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间',
    last_login_time DATETIME NULL COMMENT '最近成功登录时间',
    PRIMARY KEY (provider, external_user_id),
    UNIQUE KEY uk_user_external_identity_local_user (provider, local_user_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='第三方外部身份与本地用户绑定关系';

INSERT INTO koca_sys_dictionary
    (dict_code, dict_name, dict_type, maintain_flag, remark, tenant_id)
SELECT 'ID_TYPE', '证件类型', '0', '@', NULL, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM koca_sys_dictionary WHERE dict_code = 'ID_TYPE'
);

INSERT INTO koca_sys_dictionary_item
    (dict_code, org_code, dict_item, dict_item_name, dict_ord, remark, parent_dict_item)
SELECT 'ID_TYPE', '-1', '99', '外部账号', 99, '企业微信等外部账号标识', NULL
WHERE NOT EXISTS (
    SELECT 1 FROM koca_sys_dictionary_item
    WHERE dict_code = 'ID_TYPE' AND dict_item = '99' AND org_code = '-1'
);
