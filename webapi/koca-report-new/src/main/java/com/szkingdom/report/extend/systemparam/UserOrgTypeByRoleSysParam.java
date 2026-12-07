package com.szkingdom.report.extend.systemparam;

import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.report.common.enums.CustomParamType;
import com.szkingdom.koca.report.common.sysparam.SysParam;
import org.springframework.stereotype.Component;

@Component
public class UserOrgTypeByRoleSysParam extends SysParam {
    public UserOrgTypeByRoleSysParam() {
        super("userOrgTypeByRole", CustomParamType.TEXT, (String) null, (String) null, "900002");
    }

    public UserOrgTypeByRoleSysParam(String name, CustomParamType paramType, String format, String defaultValue, String description) {
        super(name, paramType, format, defaultValue, description);
    }
    private static final String REGULATOR_TYPE = "科技司";
    private static final String CSRC_OFFICE_TYPE = "证监局";
    private static final String INSTITUTION_TYPE = "机构";


    @Override
    public Object getPreviewValue() {
        return "证监局";
    }

    @Override
    public Object getRuntimeValue() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        if (principal == null || principal.getAuthRoles() == null) {
            return INSTITUTION_TYPE;
        }

        boolean csrcOffice = false;
        for (AuthRole role : principal.getAuthRoles()) {
            if (role == null || role.getRoleName() == null) {
                continue;
            }
            String roleName = role.getRoleName();
            if (roleName.contains("科技司")) {
                return REGULATOR_TYPE;
            }
            if (roleName.contains("证监局")) {
                csrcOffice = true;
            }
        }
        return csrcOffice ? CSRC_OFFICE_TYPE : INSTITUTION_TYPE;
    }
}
