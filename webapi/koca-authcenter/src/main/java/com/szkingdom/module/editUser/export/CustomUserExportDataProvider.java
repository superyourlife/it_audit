package com.szkingdom.module.editUser.export;

import com.alibaba.fastjson.JSON;
import com.szkingdom.koca.admin.export.data.BexApiDataProvider;
import com.szkingdom.module.editUser.service.UserQueryService;
import com.szkingdom.module.editUser.vo.UserQueryAllPageVo;
import com.szkingdom.module.editUser.vo.UserQueryResultVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 自定义用户查询导出数据提供器。
 *
 * <p>/file/export 默认通过 BexClient 取数，而自定义用户接口是普通
 * Controller。这里直接调用本模块 Service，其他导出接口继续使用 BexClient。</p>
 */
@Primary
@Component("customUserExportDataProvider")
public class CustomUserExportDataProvider extends BexApiDataProvider {

    private static final String USER_QUERY_API = "/api/custom/user-query-all";

    private final UserQueryService userQueryService;

    public CustomUserExportDataProvider(UserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    /**
     * 按接口路径选择取数方式。
     *
     * @param serviceName 服务名，普通 Controller 场景不使用
     * @param api 导出配置中的接口路径
     * @param param 查询及分页参数
     * @return 当前页数据
     */
    @Override
    public Object invoke(String serviceName, String api, Map<String, Object> param) {
        if (!isUserQueryApi(api)) {
            return super.invoke(serviceName, api, param);
        }
        UserQueryAllPageVo query = JSON.parseObject(
                JSON.toJSONString(param), UserQueryAllPageVo.class);
        List<UserQueryResultVo> rows = userQueryService.queryUserPage(query);
        return rows;
    }

    private boolean isUserQueryApi(String api) {
        if (StringUtils.isBlank(api)) {
            return false;
        }
        String normalizedApi = api.startsWith("/") ? api : "/" + api;
        return normalizedApi.equals(USER_QUERY_API)
                || normalizedApi.endsWith(USER_QUERY_API);
    }
}
