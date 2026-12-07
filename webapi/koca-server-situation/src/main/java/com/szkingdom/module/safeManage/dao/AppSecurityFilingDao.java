package com.szkingdom.module.safeManage.dao;

import com.szkingdom.module.safeManage.model.AppSecurityFiling;
import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import com.szkingdom.module.safeManage.vo.request.AppSecurityFilingPageRequest;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface AppSecurityFilingDao {
    List<AppSecurityFiling> selectPage(AppSecurityFilingPageRequest request);
    AppSecurityFiling selectById(@Param("id") String id);
    int update(AppSecurityFiling row);
    int logicalDelete(@Param("id") String id, @Param("user") String user);

    List<AppSecurityFiling> selectForExport(Map<String, Object> filters);
    int deleteAll();
    int insertBatch(@Param("rows") List<AppSecurityFiling> rows);
    List<String> selectOrganizations(@Param("keyword") String keyword);
    List<String> selectBureaus(@Param("keyword") String keyword);
}
