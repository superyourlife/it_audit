package com.szkingdom.module.dataReport.dao;

import lombok.Data;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** HTTP 报送身份与任务查询。任务行仅包含元数据，避免在列表中加载表单正文。 */
public interface HttpReportDao {
    @Data
    class User {
        private String userNo;
        private String userStatus;
        private int orgCount;
    }

    @Data
    class Task {
        private String noticeId;
        private String versionType;
        private String title;
        private String selectedForm;
        private String status;
        private String version;
        private String snapshotStatus;
        private boolean annualPresent;
        private boolean realtimePresent;
    }

    List<User> usersByMobile(@Param("mobileTel") String mobileTel);

    List<Task> tasks(@Param("orgCode") String orgCode, @Param("noticeId") String noticeId);
}
