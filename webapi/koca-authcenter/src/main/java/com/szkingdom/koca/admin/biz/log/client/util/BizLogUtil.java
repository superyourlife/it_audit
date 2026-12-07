/*
 * <p>文件名称: BizLogUtil.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom.koca.admin.biz.log.client.util;

import com.szkingdom.koca.admin.biz.log.client.constant.OperateResultEnum;
import com.szkingdom.koca.admin.biz.log.client.model.InterceptLogInfo;
import com.szkingdom.koca.admin.biz.log.client.model.LogApi;
import com.szkingdom.koca.admin.biz.log.client.service.BizLogCacheService;
import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.core.context.AppContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作流水日志组装工具类
 *
 * @author caijunfeng
 * @since 5.0.1 2024/1/17
 */
public final class BizLogUtil {

    /**
     * 默认ip
     */
    public static final String DEFAULT_IP = "0:0:0:0:0:0:0:1";

    private static final String MULTIPART = "multipart";

    private static final String X_WWW_FORM_URLENCODED = "application/x-www-form-urlencoded";

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private BizLogUtil() {
    }

    /**
     * 生成业务日志信息.
     *
     * @param apiConfigPath the api config path
     * @param apiCode the api code
     * @param apiType the api type
     * @param operateDate the operate date
     * @param operateTime the operate time
     * @param operateResult the operate result
     * @param requestBody the request body
     * @param responseObject the response object
     * @return the biz log
     */
    public static InterceptLogInfo getBizLog(String apiConfigPath, String apiCode, String apiType, String ip,
                                             Date operateDate,
                                             Long operateTime, OperateResultEnum operateResult, Object requestBody, Object responseObject, Object oldValue) {

        InterceptLogInfo interceptLogInfo = new InterceptLogInfo();
        interceptLogInfo.setApiConfigPath(apiConfigPath);
        interceptLogInfo.setApiCode(apiCode);
        interceptLogInfo.setApiType(apiType);
        interceptLogInfo.setOperateDate(operateDate);
        interceptLogInfo.setOperateTime(operateTime);
        interceptLogInfo.setOperateIp(ip);
        interceptLogInfo.setOperateResult(operateResult);
        interceptLogInfo.setRequestBody(requestBody);
        interceptLogInfo.setResponseObject(responseObject);
        interceptLogInfo.setOldValue(oldValue);

        return interceptLogInfo;
    }

    /**
     * 获取缓存的api数据
     *
     * @return api数据 api map
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Map<String, LogApi>> getApiMap() {
        BizLogCacheService bizLogCacheService = AppContext.getBean(BizLogCacheService.class);
        Cache<String, Map<String, LogApi>> cache = bizLogCacheService.getLogApiCache();
        if (cache == null) {
            return new HashMap<>(16);
        }
        return cache.getAll();
    }

    /**
     * 判断是否需要记录日志
     * 支持通配符匹配，返回匹配到的 api url
     * 返回为 null 则说明没匹配到
     *
     * @param apiCode 链接
     * @param apiType 接口类型
     * @param apiConfig api 配置缓存
     * @return 匹配到的 api path
     */
    public static LogApi matchLogApi(String apiCode, String apiType, Cache<String, Map<String, LogApi>> apiConfig) {
        for (Map.Entry<String, Map<String, LogApi>> entry : apiConfig.getAll().entrySet()) {
            String apiPath = entry.getKey();
            if (MATCHER.match(apiPath, apiCode) ) {
                if(entry.getValue().containsKey(apiType)){
                    return entry.getValue().get(apiType);
                }else if (entry.getValue().containsKey("")){
                    return entry.getValue().get("");
                }
            }
        }
        return null;
    }

    /**
     * 判断是否为文件上传接口
     *
     * @param request 请求
     * @return 是否为文件上传接口 boolean
     */
    public static boolean isFileApi(HttpServletRequest request) {
        String contentType = request.getContentType();
        if (StringUtils.hasText(contentType) && contentType.contains(MULTIPART)) {
            return true;
        }
        if (StringUtils.hasText(contentType) && contentType.contains(X_WWW_FORM_URLENCODED)) {
            return true;
        }
        return false;
    }

}
