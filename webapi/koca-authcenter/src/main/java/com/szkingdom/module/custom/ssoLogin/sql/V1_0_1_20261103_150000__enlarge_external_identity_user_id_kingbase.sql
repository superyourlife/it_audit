ALTER TABLE tsgz_user_external_identity
    ALTER COLUMN external_user_id TYPE VARCHAR(255);

COMMENT ON COLUMN tsgz_user_external_identity.external_user_id IS '第三方用户标识';
