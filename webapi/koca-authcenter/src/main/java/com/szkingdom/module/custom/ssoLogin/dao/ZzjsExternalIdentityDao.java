package com.szkingdom.module.custom.ssoLogin.dao;

import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalIdentity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
 * 第三方外部身份绑定数据访问接口。
 */
@Mapper
public interface ZzjsExternalIdentityDao {

    /**
     * 按身份来源和第三方用户标识查询绑定。
     *
     * @param provider 身份来源
     * @param externalUserId 第三方用户标识
     * @return 绑定关系，不存在时返回 null
     */
    ZzjsExternalIdentity getByExternalUserId(
            @Param("provider") String provider,
            @Param("externalUserId") String externalUserId);

    /**
     * 新增绑定关系。
     *
     * @param identity 绑定关系
     * @return 受影响行数
     */
    int insert(ZzjsExternalIdentity identity);

    /**
     * 更新最近登录时间。
     *
     * @param provider 身份来源
     * @param externalUserId 第三方用户标识
     * @param lastLoginTime 最近登录时间
     * @return 受影响行数
     */
    int updateLastLoginTime(
            @Param("provider") String provider,
            @Param("externalUserId") String externalUserId,
            @Param("lastLoginTime") Date lastLoginTime);

    /**
     * 修正外部身份绑定对应的本地用户编号。
     *
     * @param provider 身份来源
     * @param externalUserId 第三方用户标识
     * @param expectedLocalUserNo 预期原本地用户编号
     * @param localUserNo 新本地用户编号
     * @param updateTime 更新时间
     * @return 受影响行数
     */
    int updateLocalUserNo(
            @Param("provider") String provider,
            @Param("externalUserId") String externalUserId,
            @Param("expectedLocalUserNo") String expectedLocalUserNo,
            @Param("localUserNo") String localUserNo,
            @Param("updateTime") Date updateTime);
}
