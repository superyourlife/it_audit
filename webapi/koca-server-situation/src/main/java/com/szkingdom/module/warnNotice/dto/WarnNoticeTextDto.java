package com.szkingdom.module.warnNotice.dto;

import lombok.Data;

@Data
public class WarnNoticeTextDto {

    private String content;
    /** 直接给出机构名称或编码（粘贴名单、导入），优先于 content。 */
    private java.util.List<String> names;
}
