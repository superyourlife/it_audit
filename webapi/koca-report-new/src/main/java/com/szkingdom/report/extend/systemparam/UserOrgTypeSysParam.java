package com.szkingdom.report.extend.systemparam;

import com.szkingdom.koca.report.common.enums.CustomParamType;
import com.szkingdom.koca.report.common.sysparam.SysParam;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;
@Component
public class UserOrgTypeSysParam extends SysParam {
    public UserOrgTypeSysParam() {
        super("userOrgType", CustomParamType.TEXT, (String) null, (String) null, "900000");
    }

    public UserOrgTypeSysParam(String name, CustomParamType paramType, String format, String defaultValue, String description) {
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
        Object orgType = ((Map<?, ?>) orgInfo).get("orgType");
        return orgType == null ? "" : String.valueOf(orgType);
    }
}
