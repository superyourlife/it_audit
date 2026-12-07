package com.szkingdom.module.safeManage.service;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.safeManage.dao.UserDepartmentDao;
import com.szkingdom.module.safeManage.model.UserDepartment;
import com.szkingdom.module.safeManage.vo.request.UserDepartmentPageRequest;
import com.szkingdom.module.safeManage.vo.request.UserDepartmentSaveRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDepartmentService {
    private final UserDepartmentDao dao;
    private final AppSecurityPermissionService permissions;

    public List<UserDepartment> queryPage(UserDepartmentPageRequest request) {
        permissions.requireAdmin();
        return dao.selectPage(request == null ? new UserDepartmentPageRequest() : request);
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(UserDepartmentSaveRequest request) {
        String operator = permissions.requireAdmin().getUserNo();
        if (request == null || StringUtils.isBlank(request.getUserNo())) {
            throw new BizException("200001", "请选择用户");
        }
        String department = request.getDepartmentCode();
        if (!AppSecurityPermissionService.SECURITY.equals(department)
                && !AppSecurityPermissionService.STANDARD.equals(department)) {
            throw new BizException("200001", "请选择安全部或科标部");
        }
        if (dao.userExists(request.getUserNo()) == 0) {
            throw new BizException("200001", "用户不存在，请刷新列表");
        }
        UserDepartment row = new UserDepartment();
        row.setUserNo(request.getUserNo());
        row.setDepartmentCode(department);
        row.setUpdatedBy(operator);
        if (dao.selectDepartment(row.getUserNo()) == null) dao.insert(row);
        else dao.update(row);
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(UserDepartmentSaveRequest request) {
        permissions.requireAdmin();
        if (request == null || StringUtils.isBlank(request.getUserNo())) {
            throw new BizException("200001", "请选择用户");
        }
        dao.delete(request.getUserNo());
    }
}
