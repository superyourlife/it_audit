package com.szkingdom.module.warningnotice.vo.request;

import lombok.Data;

@Data
public class OrgUserQueryRequest {

    private String userNo;
    private String userName;
    private String orgCode;
    private String orgName;
    private String orgFlag;
    private Boolean withChildren;
}
