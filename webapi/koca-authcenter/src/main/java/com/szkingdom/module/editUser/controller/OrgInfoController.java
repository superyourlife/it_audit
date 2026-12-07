package com.szkingdom.module.editUser.controller;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.module.editUser.service.OrgInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 机构名称模糊查询接口。
 *
 * <p>用于机构名称输入联想场景：根据机构名称关键字返回全部匹配名称。</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/custom")
@Tag(name = "机构名称查询", description = "机构名称模糊查询接口")
public class OrgInfoController {

    /** 机构名称查询服务。 */
    private final OrgInfoService orgInfoService;

    /**
     * 按机构名称模糊查询所有匹配的机构名称。
     *
     * @param orgName 机构名称关键字，不能为空
     * @return 统一 Result 包装的机构名称列表
     */
    @GetMapping("/org-names")
    @Operation(summary = "机构名称模糊查询",
            description = "根据机构名称关键字模糊匹配，返回全部匹配的机构名称")
    public ListResult<String> queryOrgNames(
            @RequestParam("orgName")
            @Parameter(description = "机构名称关键字，支持模糊匹配", required = true, example = "证券")
            String orgName) {
        return new ListResult<>(orgInfoService.queryOrgNames(orgName));
    }
}
