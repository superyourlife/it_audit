package com.szkingdom.module.editUser.vo;

import com.szkingdom.koca.admin.user.vo.request.UserPageVo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 自定义用户查询参数。
 *
 * <p>orgName 由前端传入；scopeRoleName、currentOrgCode 仅用于后端计算当前
 * 登录用户的数据范围，客户端传入后也会被服务层覆盖。</p>
 */
@Schema(description = "自定义用户分页查询参数")
public class UserQueryAllPageVo extends UserPageVo {

    /** 机构名称，模糊查询。 */
    @Schema(description = "机构名称，模糊查询")
    private String orgName;

    /** 后端数据范围：需要匹配的角色名称关键字。 */
    @Schema(hidden = true)
    private String scopeRoleName;

    /** 后端数据范围：机构人员/核心机构人员场景下当前用户的机构代码。 */
    @Schema(hidden = true)
    private String currentOrgCode;

    public UserQueryAllPageVo() {
        setPageNum(1);
        setPageSize(10);
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getScopeRoleName() {
        return scopeRoleName;
    }

    public void setScopeRoleName(String scopeRoleName) {
        this.scopeRoleName = scopeRoleName;
    }

    public String getCurrentOrgCode() {
        return currentOrgCode;
    }

    public void setCurrentOrgCode(String currentOrgCode) {
        this.currentOrgCode = currentOrgCode;
    }
}
