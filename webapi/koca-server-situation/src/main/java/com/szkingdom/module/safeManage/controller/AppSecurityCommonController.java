package com.szkingdom.module.safeManage.controller;

import com.szkingdom.koca.core.protocol.MapResult;
import com.szkingdom.module.safeManage.service.AppSecurityService;
import com.szkingdom.module.safeManage.service.AppSecurityPermissionService;
import com.szkingdom.module.safeManage.vo.response.AppSecurityPermissions;
import com.szkingdom.koca.core.protocol.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/safe-manage")
@Tag(name = "APP安全-公共选项")
public class AppSecurityCommonController {
    private final AppSecurityService service;
    private final AppSecurityPermissionService permissions;

    @PostMapping("/permissions")
    @Operation(summary = "当前用户APP安全维护权限")
    public Result<AppSecurityPermissions> permissions() {
        return new Result<>(permissions.currentPermissions());
    }

    @PostMapping("/dict")
    @Operation(summary = "与原型一致的枚举选项")
    public MapResult<String, List<String>> dict() {
        return new MapResult<>(service.dict());
    }
}
