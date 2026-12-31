package com.szkingdom.module.warnNotice.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 证监局把收到的通报转发给辖区机构 */
@Data
public class WarnNoticeForwardDto {

    private String noticeId;
    private List<WarnNoticeOrgDto> targetOrgs = new ArrayList<>();
}
