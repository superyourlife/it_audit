package com.szkingdom.module.safeManage.dao;

import com.szkingdom.module.safeManage.model.UserDepartment;
import com.szkingdom.module.safeManage.vo.request.UserDepartmentPageRequest;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserDepartmentDao {
    List<UserDepartment> selectPage(UserDepartmentPageRequest request);
    String selectDepartment(@Param("userNo") String userNo);
    int userExists(@Param("userNo") String userNo);
    int insert(UserDepartment row);
    int update(UserDepartment row);
    int delete(@Param("userNo") String userNo);
}
