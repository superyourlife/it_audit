package com.szkingdom.module.custom.ssoLogin.service;

import com.szkingdom.module.custom.ssoLogin.vo.response.SsoLoginResponse;

/**
 * 中证技术 HTTP SSO 登录服务。
 *
 * <p>该接口是 Controller 与具体登录实现之间的业务边界。Controller 不直接依赖
 * CAS 客户端、用户 DAO 或 Token 组件，只通过本接口完成一次 ticket 登录。</p>
 */
public interface ZzjsHttpSsoLoginService {

    /**
     * 使用证网 CAS ticket 登录本系统。
     *
     * <p>实现类负责完成证网 ticket 校验、本地用户匹配、本地用户状态校验、
     * 角色组织信息组装以及本系统 Token 生成。</p>
     *
     * @param ticket 前端从证网认证回调地址获取的 CAS ticket
     * @return 登录成功后的状态、Token 和证网用户标识
     */
    SsoLoginResponse login(String ticket);
}
