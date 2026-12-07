---
name: auth-authorization
description: KOCA 安全认证的鉴权与权限控制，涵盖简单 URL 鉴权配置、API 权限控制开发、垂直越权处理、水平越权处理。
---

## 鉴权与权限控制

### 简单 URL 鉴权配置

通过配置进行简单的鉴权，以及对匹配的 URL 路径进行 deny 禁止访问：

```yaml
koca:
  security:
    authorize:
      access-mappings:
        - /test/**=HAS_AUTHORITY,ROLE_TEST   # HAS_AUTHORITY 校验角色，后面携带角色 No，多个以逗号隔开
        - /deny/**=DENY                       # DENY，禁止访问
        - /pemit/demo=PERMIT_ALL              # PERMIT_ALL，与 ignored-url 功能相同
```

### 自定义 API 权限控制

#### 鉴权整体流程

1. 用户登录后访问 URL（token 模式需在头信息携带 token）
2. URL 在 ignore-url 列表中将放行，否则进行权限验证
3. 寻找配置对应的权限策略进行鉴权
4. 验证成功正常访问

#### 配置

```yaml
koca:
  security:
    auth:
      api-access-control:
        enabled: true
        strategy-name: default  # API 接口权限控制策略名称
```

#### 扩展接口

Servlet 版：`com.szkingdom.koca.auth.service.ApiControlService`

WebFlux 版：`com.szkingdom.koca.auth.service.ApiControlWebfluxService`

```java
package com.szkingdom.koca.auth.service;

import javax.servlet.http.HttpServletRequest;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;

public interface ApiControlService {

    /**
     * 判断 uri 是否有访问权限
     * @return true 表示鉴权通过，false 表示失败
     */
    boolean hasPermission(TrustedPrincipal trustedPrincipal, HttpServletRequest request);

    /**
     * 获取 api 控制策略
     */
    String getControlStrategy();
}
```

#### 基于角色的接口权限案例

```java
package com.szkingdom.sample.service.impl;

import java.util.*;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.service.ApiControlService;

@Service("koca-role-api-control")
public class RoleApiControlServiceImpl implements ApiControlService {

    private RoleApiAccessProperties roleApiAccessProperties;

    @Override
    public boolean hasPermission(TrustedPrincipal trustedPrincipal, HttpServletRequest request) {
        // 获取当前登录用户角色信息
        Set<AuthRole> roles = trustedPrincipal.getAuthRoles();

        // 获取当前请求的相对路径
        String servletPath = request.getServletPath();

        // 通过角色信息匹配对应的权限清单
        Set<String> whiteList = getAccessUrlByRoles(roles);

        // 通过权限清单匹配当前的请求路径
        AntPathMatcher matcher = new AntPathMatcher();
        return urlMatch(whiteList, servletPath, matcher);
    }

    @Override
    public String getControlStrategy() {
        return "role";
    }

    private Set<String> getAccessUrlByRoles(Set<AuthRole> roles) {
        Set<String> urls = new LinkedHashSet<>();
        if (!CollectionUtils.isEmpty(roles)) {
            for (RoleApiProperties roleApiProperties : roleApiAccessProperties.getRoleApiAccess()) {
                for (AuthRole authRole : roles) {
                    if (roleApiProperties.getRoleNo().equals(authRole.getAuthority())) {
                        urls.addAll(roleApiProperties.getWhitelist());
                    }
                }
            }
        }
        return urls;
    }

    private boolean urlMatch(Collection<String> urls, String servletPath, AntPathMatcher matcher) {
        for (String url : urls) {
            if (StringUtils.isEmpty(url)) {
                continue;
            }
            if (matcher.match(url, servletPath)) {
                return true;
            }
        }
        return false;
    }
}
```

配置类：

```java
package com.szkingdom.sample.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "koca.custom")
public class RoleApiAccessProperties {

    private List<RoleApiProperties> roleApiAccess = new ArrayList<>();

    public List<RoleApiProperties> getRoleApiAccess() {
        return roleApiAccess;
    }

    public void setRoleApiAccess(List<RoleApiProperties> roleApiAccess) {
        this.roleApiAccess = roleApiAccess;
    }
}
```

```java
package com.szkingdom.sample.config;

import java.util.List;

public class RoleApiProperties {

    private String roleNo;
    private List<String> whitelist;
    private List<String> blackList;

    // getter/setter...
}
```

配置：

```yaml
koca:
  security:
    auth:
      api-access-control:
        enabled: true
        strategy-name: role
  custom:
    role-api-access:
      - roleNo: "1"
        whiteList:
          - /role/**
          - /**
      - roleNo: "2"
        whiteList:
          - /admin/**
```

### 垂直越权处理（接口权限校验）

防止用户在未授权的情况下，通过非界面操作访问未授权接口。

#### 整体流程

登录后访问接口 -> 获取用户权限信息 -> 与当前请求 URL 做对比

#### 配置

```yaml
koca:
  security:
    auth:
      api-access-control:
        enabled: true
        permissionLoaderStrategy: default
        permissionLoaderRemoteUrl: http://admin/menu-exec/user-permission
        removePrefix: false
        allowedNotFound: true
```

#### 单体应用

依赖引入：

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-server</artifactId>
</dependency>
<dependency>
    <groupId>com.szkingdom.koca.admin</groupId>
    <artifactId>koca-admin-basic</artifactId>
</dependency>
```

创建数据库表：

```sql
create table koca_menu_api (
   menu_id              varchar(10) not null comment '菜单编号',
   api_code             varchar(100) not null comment '主键',
   resource_url         varchar(255) comment '接口请求路径',
   menuId_alias         varchar(16) comment '可用 menuId_alias 去映射菜单权限',
   resource_action      varchar(16) comment '资源请求方式',
   primary key (api_code)
);
```

- 菜单对应的 URL 插入表中
- 不与菜单绑定的 URL，menu_id 配置为 `*`，表示所有用户可访问

#### 微服务应用

网关依赖：

```xml
<dependency>
    <groupId>com.szkingdom.koca.boot</groupId>
    <artifactId>koca-boot-starter-auth-client</artifactId>
</dependency>
```

网关配置：

```yaml
koca:
  security:
    auth:
      api-access-control:
        enabled: true
        permissionLoaderStrategy: remote
        permissionLoaderRemoteUrl: http://admin/menu-exec/user-permission
        removePrefix: false
        allowedNotFound: true
```

#### 扩展接口

`com.szkingdom.koca.auth.service.UserPermissionLoader`：

```java
package com.szkingdom.koca.auth.service;

import java.util.List;
import com.szkingdom.koca.auth.ben.TrustedPrincipal;
import com.szkingdom.koca.auth.bean.Permission;

public interface UserPermissionLoader {
    List<Permission> load(TrustedPrincipal principal);
}
```

### 水平越权处理（操作用户校验）

防止盗用 token 或 session 导致的越权。

#### 配置

```yaml
koca:
  security:
    operator-validator:
      enabled: true
      validate-field-location: head  # 校验的位置：head/body
      validate-field-name: operUserToken
      encrypt: false
      url-list:
        - /*/api/*
      ignore-list:
        - /test/
```

#### 自定义校验逻辑

Servlet 版：`com.szkingdom.koca.auth.security.authorization.servlet.operator.OperatorValidator`

WebFlux 版：`com.szkingdom.koca.auth.security.authorization.webflux.operator.WebfluxOperatorValidator`

#### 自定义校验失败逻辑

Servlet 版：`com.szkingdom.koca.auth.security.authorization.servlet.operator.ValidateOperatorFailedHandler`

WebFlux 版：`com.szkingdom.koca.auth.security.authorization.webflux.operator.WebfluxValidateOperFailedHandler`

#### 使用案例

登录后会在返回的 body 和头中携带加密的校验 token（`operUserToken`）。后续请求需在头中携带 `operUserToken`。
