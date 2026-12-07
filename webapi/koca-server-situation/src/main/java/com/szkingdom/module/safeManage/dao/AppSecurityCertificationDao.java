package com.szkingdom.module.safeManage.dao;

import com.szkingdom.module.safeManage.model.AppSecurityCertification;
import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import com.szkingdom.module.safeManage.vo.request.AppSecurityCertificationPageRequest;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface AppSecurityCertificationDao {
    List<AppSecurityCertification> selectPage(AppSecurityCertificationPageRequest request);
    AppSecurityCertification selectById(@Param("id") String id);
    int update(AppSecurityCertification row);
    int logicalDelete(@Param("id") String id, @Param("user") String user);

    List<AppSecurityCertification> selectForExport(Map<String, Object> filters);
    int deleteAll();
    int insertBatch(@Param("rows") List<AppSecurityCertification> rows);
    List<String> selectBureaus();
}
