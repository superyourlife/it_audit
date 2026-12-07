package com.szkingdom.module.editUser.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 机构名称查询数据访问接口。
 *
 * <p>仅查询机构名称字段，供前端机构名称模糊联想使用。</p>
 */
@Mapper
public interface OrgInfoDao {

    /**
     * 按机构名称模糊查询机构名称列表。
     *
     * @param orgNamePattern 已由服务层处理好的 LIKE 匹配串，不能为空
     * @return 去重并按名称排序的机构名称列表
     */
    List<String> queryOrgNames(@Param("orgNamePattern") String orgNamePattern);
}
