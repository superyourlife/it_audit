package com.szkingdom.module.warningnotice.vo.response;

import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class NoticePublishResultVo {

    private String noticeId;
    private Integer targetOrgCount = 0;
    private Integer sentOrgCount = 0;
    private Integer skippedOrgCount = 0;
    private List<WarningNoticeOrg> skippedOrgs = new ArrayList<>();
    private String warningMessage;
}
