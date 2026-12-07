package com.szkingdom.module.editUser.dao;

import com.szkingdom.module.editUser.vo.UserQueryAllPageVo;
import com.szkingdom.module.editUser.vo.UserQueryResultVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 自定义用户查询数据访问接口。
 */
@Mapper
public interface UserQueryDao {

    /**
     * 查询人员综合信息（非租户隔离场景）。
     *
     * @param query 查询条件
     * @return 人员综合信息
     */
    List<UserQueryResultVo> queryUserSyntheticalPage(UserQueryAllPageVo query);

    /**
     * 查询人员综合信息（租户隔离场景）。
     *
     * @param query 查询条件
     * @return 人员综合信息
     */
    List<UserQueryResultVo> queryUserTenantPage(UserQueryAllPageVo query);

    /**
     * 查询用户所属机构代码，按机构代码排序后由业务层取第一个。
     *
     * @param userNo 用户编号
     * @return 机构代码列表
     */
    List<String> selectOrgCodesByUserNo(@Param("userNo") String userNo);
}
