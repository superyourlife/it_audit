package com.szkingdom.module.warningnotice.vo.response;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

@Data
public class GroupListVo {

    private String groupId;
    private String groupName;
    private String groupTag;
    private String groupDesc;
    private Integer orgCount;
    private String ownerNo;
    private String ownerName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<OrgCompositionVo> composition = new ArrayList<>();
}
