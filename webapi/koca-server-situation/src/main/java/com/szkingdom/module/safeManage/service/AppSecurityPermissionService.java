package com.szkingdom.module.safeManage.service;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.safeManage.dao.UserDepartmentDao;
import com.szkingdom.module.safeManage.vo.response.AppSecurityPermissions;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppSecurityPermissionService {
    public static final String SECURITY = "SECURITY";
    public static final String STANDARD = "STANDARD";
    private final UserDepartmentDao departmentDao;

    public TrustedPrincipal requireLogin() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        if (principal == null || StringUtils.isBlank(principal.getUserNo())) {
            throw new BizException("200001", "请先登录");
        }
        return principal;
    }

    public AppSecurityPermissions currentPermissions() {
        TrustedPrincipal principal = requireLogin();
        boolean admin = AuthContextHolder.isCurrentAdmin(principal);
        // 仅信任认证后的角色集合；不接受请求参数、请求头或页面中的角色/部门声明。
        boolean cstc = principal.getAuthRoles() != null && principal.getAuthRoles().stream()
                .anyMatch(role -> role != null && "中证技术".equals(StringUtils.trim(role.getRoleName())));
        boolean canWrite = admin || (cstc && SECURITY.equals(departmentDao.selectDepartment(principal.getUserNo())));
        return new AppSecurityPermissions(canWrite, admin);
    }

    public void requireWrite() {
        if (!currentPermissions().isCanWrite()) {
            throw new BizException("200001", "无APP安全维护权限，仅系统管理员或中证技术安全部用户可操作");
        }
    }

    public TrustedPrincipal requireAdmin() {
        TrustedPrincipal principal = requireLogin();
        if (!AuthContextHolder.isCurrentAdmin(principal)) {
            throw new BizException("200001", "仅系统管理员可维护用户部门关联");
        }
        return principal;
    }
}
