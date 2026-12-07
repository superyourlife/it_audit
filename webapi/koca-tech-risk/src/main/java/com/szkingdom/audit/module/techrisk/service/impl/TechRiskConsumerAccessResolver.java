/*
 * <p>文件名称: TechRiskConsumerAccessResolver.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * 从认证上下文解析消费端可见范围，口径与 {@code TechRiskStatisticsResultServiceImpl#resolveConsumerScope} 一致：
 * 证监局 → 本辖区（REGION，编码为登录用户的组织编码，与批次对象 REGION_CODE 对应）；
 * 机构人员（含核心机构）→ 本机构（ORG，编码与批次对象 OBJECT_CODE 对应）；其余角色 → 全部（ALL）。
 * 只信任服务端认证信息，不接受请求方声明的角色或机构。
 */
@Component("techRiskConsumerAccessResolver")
public class TechRiskConsumerAccessResolver {
    /** 全部机构。 */
    public static final String ALL = "ALL";
    /** 证监局本辖区。 */
    public static final String REGION = "REGION";
    /** 本机构。 */
    public static final String ORG = "ORG";

    /**
     * 解析当前登录用户的可见范围。
     *
     * @return 可见范围
     */
    public Access resolve() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Collection<AuthRole> roles = principal.getAuthRoles() == null
            ? Collections.emptyList() : principal.getAuthRoles();
        String organizationCode = organizationCode(principal);
        if (hasRole(roles, "证监局")) {
            Assert.hasText(organizationCode, "当前登录用户机构编码不存在");
            return new Access(REGION, organizationCode.trim());
        }
        if (hasRole(roles, "机构人员")) {
            Assert.hasText(organizationCode, "当前登录用户机构编码不存在");
            return new Access(ORG, organizationCode.trim(), hasRole(roles, "科技司"));
        }
        return new Access(ALL, null, hasRole(roles, "科技司"));
    }

    /** 从认证主体扩展信息读取可信组织编码。 */
    private String organizationCode(TrustedPrincipal principal) {
        Map<String, Object> others = principal.getOthers();
        Object orgInfo = others == null ? null : others.get("orgInfo");
        if (!(orgInfo instanceof Map<?, ?>)) {
            return null;
        }
        Object code = ((Map<?, ?>) orgInfo).get("orgCode");
        return code == null ? null : String.valueOf(code);
    }

    /** 判断认证角色名称是否包含指定监管角色。 */
    private boolean hasRole(Collection<AuthRole> roles, String keyword) {
        return roles.stream().anyMatch(role -> role != null && role.getRoleName() != null
            && role.getRoleName().contains(keyword));
    }

    /** 可见范围：类型 + 锁定编码。 */
    public static final class Access {
        private final String type;
        private final String code;
        private final boolean securityEventVisible;

        /** 创建可见范围。 */
        public Access(String type, String code) {
            this(type, code, REGION.equals(type));
        }

        Access(String type, String code, boolean securityEventVisible) {
            this.securityEventVisible = securityEventVisible;
            this.type = type;
            this.code = code;
        }

        public boolean isSecurityEventVisible() {
            return securityEventVisible;
        }

        /** @return ALL、REGION 或 ORG */
        public String getType() {
            return type;
        }

        /** @return 锁定的证监局或机构编码；ALL 时为空 */
        public String getCode() {
            return code;
        }
    }
}
