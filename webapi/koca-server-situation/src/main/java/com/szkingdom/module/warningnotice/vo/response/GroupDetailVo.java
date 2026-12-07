package com.szkingdom.module.warningnotice.vo.response;

import com.szkingdom.module.warningnotice.model.WarningNoticeGroup;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GroupDetailVo {

    private WarningNoticeGroup group;
    private List<WarningNoticeOrg> orgs = new ArrayList<>();
}
