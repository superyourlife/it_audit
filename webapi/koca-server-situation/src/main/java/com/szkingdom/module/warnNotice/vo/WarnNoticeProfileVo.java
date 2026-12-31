package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.util.List;

/** 当前账号在预警通报里的身份，前端据此显示按钮 */
@Data
public class WarnNoticeProfileVo {

    /** 当前账号所属监管单位，机构账号为空。 */
    private List<String> units;
    private String unitName;
    /** 接收通报时的单位编码。 */
    private String receiverCode;
    private String contactName;
    private String contactPhone;
    /** 是否可以撤回、转发、归档、设置定时（互联网不可以）。 */
    private boolean mainSite;
}
