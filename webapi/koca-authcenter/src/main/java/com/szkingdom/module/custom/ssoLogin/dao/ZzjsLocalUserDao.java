package com.szkingdom.module.custom.ssoLogin.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 第三方登录本地用户匹配数据访问接口。
 */
@Mapper
public interface ZzjsLocalUserDao {

    /**
     * 按手机号码查询本地用户编号。
     *
     * @param mobileTel 手机号码
     * @return 匹配的本地用户编号列表
     */
    List<String> getUserNosByMobileTel(@Param("mobileTel") String mobileTel);
}
