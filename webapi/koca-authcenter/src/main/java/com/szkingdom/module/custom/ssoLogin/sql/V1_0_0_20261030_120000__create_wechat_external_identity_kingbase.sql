CREATE TABLE IF NOT EXISTS tsgz_user_external_identity (
    provider VARCHAR(32) NOT NULL,
    external_user_id VARCHAR(255) NOT NULL,
    local_user_no VARCHAR(32) NOT NULL,
    binding_status CHAR(1) DEFAULT '0' NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL,
    last_login_time TIMESTAMP,
    CONSTRAINT pk_user_external_identity PRIMARY KEY (provider, external_user_id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_user_external_identity_local_user
    ON tsgz_user_external_identity (provider, local_user_no);

COMMENT ON TABLE tsgz_user_external_identity IS '第三方外部身份与本地用户绑定关系';
COMMENT ON COLUMN tsgz_user_external_identity.provider IS '身份来源，如 zzjs_we_chat';
COMMENT ON COLUMN tsgz_user_external_identity.external_user_id IS '第三方用户标识';
COMMENT ON COLUMN tsgz_user_external_identity.local_user_no IS '本系统用户编号';
COMMENT ON COLUMN tsgz_user_external_identity.binding_status IS '绑定状态：0 有效';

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
