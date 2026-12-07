package com.szkingdom.module.editUser.service;

import java.util.List;

/**
 * 机构名称查询服务。
 *
 * <p>Controller 只依赖本接口，不直接感知 MyBatis 查询及 LIKE 匹配串的组装细节。</p>
 */
public interface OrgInfoService {

    /**
     * 按机构名称模糊查询所有匹配的机构名称。
     *
     * @param orgName 机构名称关键字，不能为空
     * @return 去重并按名称排序的机构名称列表
     */
    List<String> queryOrgNames(String orgName);
}
