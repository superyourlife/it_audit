package com.szkingdom.module.editUser.controller;

import com.szkingdom.koca.admin.mask.annotation.MaskFree;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.module.editUser.service.UserQueryService;
import com.szkingdom.module.editUser.vo.UserQueryAllPageVo;
import com.szkingdom.module.editUser.vo.UserQueryResultVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 自定义用户查询接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/custom")
@Tag(name = "自定义用户接口", description = "自定义用户接口")
public class UserQueryController {

    /** 自定义用户查询服务。 */
    private final UserQueryService userQueryService;

    /**
     * 分页查询人员综合信息。
     *
     * @param request 查询条件
     * @return 分页人员综合信息
     */
    @MaskFree
    @PostMapping("/user-query-all")
    @Operation(summary = "人员综合信息分页查询",
            description = "按机构名称及当前登录用户角色范围分页查询人员综合信息")
    public PageListResult<UserQueryResultVo> queryUserPage(
            @RequestBody(required = false) UserQueryAllPageVo request) {
        return new PageListResult<>(userQueryService.queryUserPage(request));
    }
}



