package com.szkingdom.module.editUser.service;

import com.szkingdom.module.editUser.vo.UserQueryAllPageVo;
import com.szkingdom.module.editUser.vo.UserQueryResultVo;

import java.util.List;

/**
 * 自定义用户查询服务。
 */
public interface UserQueryService {

    /**
     * 分页查询人员综合信息。
     *
     * @param query 查询条件
     * @return 人员综合信息
     */
    List<UserQueryResultVo> queryUserPage(UserQueryAllPageVo query);
}
