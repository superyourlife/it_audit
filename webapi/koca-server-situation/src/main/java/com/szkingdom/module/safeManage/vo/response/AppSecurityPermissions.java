package com.szkingdom.module.safeManage.vo.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppSecurityPermissions {
    private boolean canWrite;
    private boolean canManageDepartments;
}
