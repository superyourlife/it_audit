# 证网 CAS 自动开户改造前备份

- 日期：2026-11-03
- 备份原因：在证网 CAS 登录中接入外部身份绑定和自动开户，并抽取企微/CAS 通用开户服务前，保留原实现。
- 备份方式：仅备份本次修改、重命名或删除的原文件，新增文件不在备份范围内。

## 原始文件清单

- `src/main/java/com/szkingdom/module/custom/ssoLogin/config/ZzjsHttpSsoLoginProperties.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/config/SSO登录模块交接文档.md`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/dao/ZzjsWeChatExternalIdentityDao.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/exception/ZzjsHttpSsoErrorCode.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/model/ZzjsHttpAuthenticationSuccess.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/model/ZzjsHttpCasAttributes.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/model/ZzjsWeChatExternalIdentity.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/service/impl/ZzjsHttpSsoLoginServiceImpl.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/service/impl/ZzjsWeChatSsoLoginServiceImpl.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/service/impl/ZzjsWeChatUserProvisioningService.java`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/util/ZzjsWeChatUserNoGenerator.java`
- `src/main/resources/mybatis/ssoLogin/ZzjsWeChatExternalIdentityDao.xml`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/sql/V1_0_0_20261030_120000__create_wechat_external_identity_mysql.sql`
- `src/main/java/com/szkingdom/module/custom/ssoLogin/sql/V1_0_0_20261030_120000__create_wechat_external_identity_kingbase.sql`
- `src/test/java/com/szkingdom/module/custom/ssoLogin/service/impl/ZzjsWeChatSsoLoginServiceImplTest.java`
- `src/test/java/com/szkingdom/module/custom/ssoLogin/service/impl/ZzjsWeChatUserProvisioningServiceTest.java`
- `src/test/java/com/szkingdom/module/custom/ssoLogin/util/ZzjsWeChatUserNoGeneratorTest.java`

## 还原说明

将对应 `.bak` 文件内容放回上述原始路径即可。`ZzjsWeChatExternalIdentity.java`、
`ZzjsWeChatExternalIdentityDao.java`、其 MyBatis XML 和企微用户号生成器在本次改造中
重命名为通用类型；还原时需同步恢复类名、文件名和引用。
