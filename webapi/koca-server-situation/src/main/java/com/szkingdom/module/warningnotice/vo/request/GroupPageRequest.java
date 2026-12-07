package com.szkingdom.module.warningnotice.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GroupPageRequest extends PageParam {

    private String tenantId;
    private String keyword;
    private String groupTag;
    private String ownerNo;
}
