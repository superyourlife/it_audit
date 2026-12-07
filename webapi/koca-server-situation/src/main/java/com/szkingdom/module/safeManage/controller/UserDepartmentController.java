package com.szkingdom.module.safeManage.controller;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.safeManage.model.UserDepartment;
import com.szkingdom.module.safeManage.service.UserDepartmentService;
import com.szkingdom.module.safeManage.vo.request.UserDepartmentPageRequest;
import com.szkingdom.module.safeManage.vo.request.UserDepartmentSaveRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user-department")
@Tag(name = "用户部门关联")
public class UserDepartmentController {
    private final UserDepartmentService service;

    @PostMapping("/page")
    @Operation(summary = "查询koca用户及部门关联，包含未关联用户")
    public PageListResult<UserDepartment> page(@RequestBody(required = false) UserDepartmentPageRequest request) {
        return new PageListResult<>(service.queryPage(request));
    }

    @PostMapping("/save")
    @Operation(summary = "设置或修改用户部门")
    public Result<String> save(@RequestBody UserDepartmentSaveRequest request) {
        service.save(request);
        return new Result<>("success");
    }

    @PostMapping("/remove")
    @Operation(summary = "取消用户部门关联")
    public Result<String> remove(@RequestBody UserDepartmentSaveRequest request) {
        service.remove(request);
        return new Result<>("success");
    }
}
