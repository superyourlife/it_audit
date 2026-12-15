package com.szkingdom.module.workbench.service;

import com.szkingdom.module.softwarevulnerability.constant.VulnRoleConstants;
import com.szkingdom.module.softwarevulnerability.util.VulnContext;
import java.util.List;

public final class WarningCardStatuses {
    private WarningCardStatuses() { }

    public static List<String> forCurrentUser() {
        return VulnContext.hasAnyRole(VulnContext.requirePrincipal(), VulnRoleConstants.TECH_DEPT)
            ? List.of("PUBLISHED", "PENDING_AUDIT") : List.of("PUBLISHED");
    }
}
