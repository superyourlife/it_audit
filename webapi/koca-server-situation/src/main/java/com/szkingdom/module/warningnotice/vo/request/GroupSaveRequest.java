package com.szkingdom.module.warningnotice.vo.request;

import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GroupSaveRequest {

    private String groupId;
    private String groupName;
    private String groupTag;
    private String groupDesc;
    private List<WarningNoticeOrg> orgs = new ArrayList<>();
}
