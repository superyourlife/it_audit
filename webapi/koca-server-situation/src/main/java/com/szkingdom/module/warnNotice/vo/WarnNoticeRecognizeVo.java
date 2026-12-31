package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.dto.WarnNoticeOrgDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 从正文识别机构的结果 */
@Data
public class WarnNoticeRecognizeVo {

    private List<WarnNoticeOrgDto> orgs = new ArrayList<>();
    /** 正文里写了、但没有匹配到的机构名称。 */
    private List<String> unmatched = new ArrayList<>();
}
