package com.szkingdom.report.extend.systemparam;

import com.szkingdom.koca.report.common.enums.CustomParamType;
import com.szkingdom.koca.report.common.sysparam.SysParam;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;
@Component
public class UserOrgCodeSysParam extends SysParam {
    public UserOrgCodeSysParam() {
        super("userOrgCode", CustomParamType.TEXT, (String) null, (String) null, "900001");
    }

    public UserOrgCodeSysParam(String name, CustomParamType paramType, String format, String defaultValue, String description) {
        super(name, paramType, format, defaultValue, description);
    }

    @Override
    public Object getPreviewValue() {
        return "WG000005";
    }

    @Override
    public Object getRuntimeValue() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        if (principal == null || principal.getOthers() == null) {
            return "";
        }
        Object orgInfo = principal.getOthers().get("orgInfo");
        if (!(orgInfo instanceof Map<?, ?>)) {
            return "";
        }
        Object orgCode = ((Map<?, ?>) orgInfo).get("orgCode");
        return orgCode == null ? "" : String.valueOf(orgCode);
    }
}
