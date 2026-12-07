ALTER TABLE tsgz_user_external_identity
    MODIFY COLUMN external_user_id
        VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL
        COMMENT '第三方用户标识';
