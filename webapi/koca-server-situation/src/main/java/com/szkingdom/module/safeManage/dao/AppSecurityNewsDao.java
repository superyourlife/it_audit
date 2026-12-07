package com.szkingdom.module.safeManage.dao;

import com.szkingdom.module.safeManage.model.AppSecurityNews;
import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import com.szkingdom.module.safeManage.vo.request.AppSecurityNewsPageRequest;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AppSecurityNewsDao {
    List<AppSecurityNews> selectPage(AppSecurityNewsPageRequest request);
    List<AppSecurityNews> selectForExport(AppSecurityNewsPageRequest request);
    AppSecurityNews selectById(@Param("id") String id);
    int update(AppSecurityNews row);
    int logicalDelete(@Param("id") String id, @Param("user") String user);

    int insert(AppSecurityNews row);
    List<AppSecurityAttachment> selectAttachments(@Param("newsId") String newsId);
    int deleteAttachments(@Param("newsId") String newsId);
    int insertAttachments(@Param("newsId") String newsId, @Param("rows") List<AppSecurityAttachment> rows);
}
