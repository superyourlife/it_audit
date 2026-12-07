package com.szkingdom.report.extend.systemparam;

import com.szkingdom.koca.report.common.enums.CustomParamType;
import com.szkingdom.koca.report.common.sysparam.SysParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** 当前日期前一年的同一日期系统参数。 */
@Component
public class OneYearAgoDateSysParam extends SysParam {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public OneYearAgoDateSysParam() {
        super("oneYearAgoDate", CustomParamType.TEXT, (String) null, (String) null, "900003");
    }

    @Override
    public Object getPreviewValue() {
        return oneYearAgo();
    }

    @Override
    public Object getRuntimeValue() {
        return oneYearAgo();
    }

    private String oneYearAgo() {
        return LocalDate.now().minusYears(1).format(DATE_FORMATTER);
    }
}
