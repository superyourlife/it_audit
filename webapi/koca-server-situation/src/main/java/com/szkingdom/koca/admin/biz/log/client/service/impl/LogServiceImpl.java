//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.szkingdom.koca.admin.biz.log.client.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.szkingdom.koca.admin.biz.log.client.constant.RecordFlagEnum;
import com.szkingdom.koca.admin.biz.log.client.dao.LogDao;
import com.szkingdom.koca.admin.biz.log.client.interceptor.LogProcessor;
import com.szkingdom.koca.admin.biz.log.client.interceptor.RestControllerLogAspect;
import com.szkingdom.koca.admin.biz.log.client.model.InterceptLogInfo;
import com.szkingdom.koca.admin.biz.log.client.model.LogApi;
import com.szkingdom.koca.admin.biz.log.client.model.LogValue;
import com.szkingdom.koca.admin.biz.log.client.util.LogDatasourceUtil;
import com.szkingdom.koca.admin.biz.log.client.util.UserUtil;
import com.szkingdom.koca.admin.biz.log.client.vo.request.LogPageVo;
import com.szkingdom.koca.admin.biz.log.client.vo.response.LogResponseVo;
import com.szkingdom.koca.bex.bean.ServiceRequest;
import com.szkingdom.koca.bex.bean.ServiceResponse;
import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.client.bex.BexClient;
import com.szkingdom.koca.core.protocol.Result;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.expression.MapAccessor;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.ParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.szkingdom.koca.admin.biz.log.client.config.BizLogProperties;
import com.szkingdom.koca.admin.biz.log.client.model.Log;
import com.szkingdom.koca.admin.biz.log.client.service.BizLogCacheService;
import com.szkingdom.koca.admin.biz.log.client.service.BizLogTokenProvider;
import com.szkingdom.koca.admin.biz.log.client.service.LogIdGenerator;
import com.szkingdom.koca.admin.biz.log.client.service.LogSaveService;
import com.szkingdom.koca.admin.biz.log.client.service.LogService;

import com.szkingdom.koca.admin.biz.log.client.service.TenantService;

@Service("koca-biz-log-log-service")
public class LogServiceImpl implements LogService {
    private static final String KEY_OLD_VALUE = "oldValue";
    private static final String KEY_NEW_VALUE = "newValue";
    private static final String KEY_RESP_VALUE = "responseValue";
    private static final String KEY_OPERATE_RESULT = "operateResult";
    private static final String GET_OLD_VALUE_BY_API = "0";
    private static final String GET_OLD_VALUE_BY_BODY = "1";
    private static final String HTTP_SEPARATOR = "/";
    private static final String KEY_LOG_DETAIL = "bizLogDetail";
    private static final MapAccessor MAP_ACCESSOR = new MapAccessor();
    private static final String PATH_SEPARATOR = "#";
    private static final int PATH_SPLIT_LENGTH = 2;
    private static final Logger LOGGER = LoggerFactory.getLogger(RestControllerLogAspect.class);
    @Autowired
    private LogDao logDao;

    @Autowired
    private LogIdGenerator logIdGenerator;

    @Autowired
    private BizLogCacheService bizLogCacheService;

    @Autowired
    private LogProcessor logProcessor;

    @Autowired(required = false)
    private TenantService tenantService;

    @Value("${koca.bex.web.api.path:/api}")
    private String bexPath;

    @Autowired
    private LogSaveService logSaveService;

    @Autowired
    private BizLogProperties bizLogProperties;

    @Autowired(required = false)
    private BizLogTokenProvider bizLogTokenProvider;

    public LogServiceImpl() {
    }

    @Override
    @Transactional(
            rollbackFor = {Exception.class}
    )
    public void saveLog(InterceptLogInfo interceptLogInfo, ServiceRequest serviceRequest, ServiceResponse serviceResponse) {
        Log log = this.generateLog(interceptLogInfo);
        if (log != null) {
            this.logProcessor.saveLogPreProcessor(serviceRequest, serviceResponse, log);
            this.logSaveService.saveLog(log);
        }

    }

    @Override
    @Transactional(
            rollbackFor = {Exception.class}
    )
    public void saveLog(InterceptLogInfo interceptLogInfo, Object[] requestArgs, Object responseObject) {
        Log log = this.generateLog(interceptLogInfo);
        if (log != null) {
            this.logProcessor.saveLogPreProcessor(log, requestArgs, responseObject);
            this.logSaveService.saveLog(log);
        }

    }

    @Override
    public List<LogResponseVo> querySummaryPage(LogPageVo logPageVo) {
        logPageVo.setTenantId(this.getTenantId());

        List var2;
        try {
            LogDatasourceUtil.set();
            var2 = this.logDao.selectPageAssociation(logPageVo);
        } finally {
            LogDatasourceUtil.reset();
        }

        return var2;
    }

    @Override
    public LogResponseVo queryLogDetail(LogPageVo logPageVo) {
        LogResponseVo var2;
        try {
            LogDatasourceUtil.set();
            var2 = this.logDao.selectDetail(logPageVo.getLogSerialNo());
        } finally {
            LogDatasourceUtil.reset();
        }

        return var2;
    }

    @Override
    public LogValue getOldValue(LogApi logApi, Object requestBody) {
        if ("0".equals(logApi.getOldValueMode())) {
            return this.getLogParamByQueryOldValue(logApi, requestBody);
        } else {
            return "1".equals(logApi.getOldValueMode()) ? this.getLogParamByParseLogDetail(requestBody) : new LogValue();
        }
    }

    @Override
    public LogValue getRestOldValue(LogApi logApi, Object requestBody) {
        if (GET_OLD_VALUE_BY_API.equals(logApi.getOldValueMode())) {
            // 通过接口配置查旧值
            return getLogParamByQueryOldValue(logApi, requestBody);
        } else if (GET_OLD_VALUE_BY_BODY.equals(logApi.getOldValueMode())) {
            // 解析新旧值
            return getLogParamByParseLogDetail(requestBody);
        }
        return new LogValue();
    }

    @Override
    @Transactional(
            rollbackFor = {Exception.class}
    )
    public void add(Log log) {
        String serialNo = this.logIdGenerator.getLogSerialNo();
        log.setLogSerialNo(serialNo);

        try {
            LogDatasourceUtil.set();
            this.logDao.insert(log);
        } finally {
            LogDatasourceUtil.reset();
        }

    }

    private Log generateLog(InterceptLogInfo interceptLogInfo) {
        Cache<String, Map<String, LogApi>> cache = this.bizLogCacheService.getLogApiCache();
        LogApi logApi = null;
        if (cache != null) {
            Map<String, LogApi> typeMap = (Map) cache.get(interceptLogInfo.getApiCode());
            if (typeMap != null) {
                String apiType = interceptLogInfo.getApiType();
                apiType = apiType == null ? "" : apiType;
                if (typeMap.containsKey(apiType)) {
                    logApi = (LogApi) typeMap.get(apiType);
                } else if (typeMap.containsKey("")) {
                    logApi = (LogApi) typeMap.get("");
                }
            }
        }

        // return logApi == null ? null : this.transformToLogSummary(logApi, interceptLogInfo);
        if (logApi == null) {
            // api 配置不存在，不记录
            return null;
        }
        Log log = transformToLogSummary(logApi, interceptLogInfo);
        String serialNo = logIdGenerator.getLogSerialNo();
        log.setLogSerialNo(serialNo);
        log.setTenantId(getTenantId());
        return log;
    }

    private Log transformToLogSummary(LogApi logApi, InterceptLogInfo interceptLogInfo) {
        Log logInfo = this.getLogInfo(logApi, interceptLogInfo);
        String template = logApi.getDescriptionTemplate();
        String text = null;
        if (StringUtils.hasText(template)) {
            Object oldValue = interceptLogInfo.getOldValue();
            Object newValue = interceptLogInfo.getRequestBody();
            Object responseValue = interceptLogInfo.getResponseObject();
            Map<String, Object> paramMap = new HashMap(16);
            paramMap.put("oldValue", oldValue);
            paramMap.put("newValue", newValue);
            paramMap.put("operateResult", logInfo.getOperateResult());
            paramMap.put("responseValue", responseValue);
            text = this.generateTextByTemplate(template, paramMap);
        }

        logInfo.setDescriptionText(text);
        return logInfo;
    }

    private Log getLogInfo(LogApi logApi, InterceptLogInfo interceptLogInfo) {
        Log log = new Log();
        log.setApiCode(interceptLogInfo.getApiCode());
        log.setApiName(logApi.getApiName());
        log.setOperateType(interceptLogInfo.getApiType());
        log.setOperateDate(interceptLogInfo.getOperateDate());
        log.setOperateTime(interceptLogInfo.getOperateTime());
        log.setOperateUser(UserUtil.getUserName());
        log.setOperateUserCode(UserUtil.getUserNo());
        log.setOperateIp(interceptLogInfo.getOperateIp());
        log.setOperateResult(interceptLogInfo.getOperateResult().getCode());
        log.setLogApiId(logApi.getId());
        log.setNewValue(this.getJsonString(interceptLogInfo.getRequestBody()));
        log.setOldValue(this.getJsonString(interceptLogInfo.getOldValue()));
        if (RecordFlagEnum.START_WITH_RESP.getCode().equals(logApi.getRecordFlag())) {
            log.setResponseValue(this.getJsonString(interceptLogInfo.getResponseObject()));
        }

        return log;
    }

    private String generateTextByTemplate(String template, Map<String, Object> paramMap) {
        try {
            ExpressionParser parser = new SpelExpressionParser();
            Expression expression = parser.parseExpression(template, ParserContext.TEMPLATE_EXPRESSION);
            StandardEvaluationContext evaluationContext = new StandardEvaluationContext(paramMap);
            evaluationContext.addPropertyAccessor(MAP_ACCESSOR);
            return (String) expression.getValue(evaluationContext, String.class);
        } catch (Exception var6) {
            Exception e = var6;
            LOGGER.error("日志模板渲染失败：", e);
            return null;
        }
    }

    private String getTenantId() {
        return this.tenantService != null ? this.tenantService.getTenantId() : null;
    }

    private LogValue getLogParamByParseLogDetail(Object requestBody) {
        try {
            if (requestBody != null) {
                JSONObject requestJson;
                LogValue logValue;
                if (requestBody instanceof JSONObject) {
                    requestJson = (JSONObject) requestBody;
                } else {
                    if (requestBody instanceof JSONArray) {
                        LOGGER.debug("暂不支持记录数组旧值");
                        logValue = new LogValue();
                        logValue.setNewValue(requestBody);
                        return logValue;
                    }

                    requestJson = JSONObject.parseObject(requestBody.toString());
                }

                String logDetailText = requestJson.getString("bizLogDetail");
                if (StringUtils.hasText(logDetailText)) {
                    return (LogValue) JSON.parseObject(logDetailText, LogValue.class);
                }

                logValue = new LogValue();
                logValue.setNewValue(requestBody);
                return logValue;
            }
        } catch (Exception var5) {
            Exception e = var5;
            LOGGER.error("解析前端传值失败：{}", e.getMessage());
        }

        return new LogValue();
    }

    private LogValue getLogParamByQueryOldValue(LogApi logApi, Object requestBody) {
        LogValue logValue = new LogValue();
        logValue.setNewValue(requestBody);
        String pathConfig = logApi.getOldValueApi();
        if (!StringUtils.hasText(pathConfig)) {
            return logValue;
        } else {
            String[] configs = pathConfig.split("#", 2);
            String serviceName;
            String apiPath;
            if (configs.length == 2) {
                serviceName = configs[0];
                apiPath = configs[1];
            } else {
                serviceName = null;
                apiPath = pathConfig;
            }

            Object oldValue = this.queryOldValue(serviceName, apiPath, requestBody);
            logValue.setOldValue(oldValue);
            return logValue;
        }
    }

    private Object queryOldValue(String serviceName, String apiPath, Object param) {
        if (apiPath.startsWith("/")) {
            apiPath = this.bexPath + apiPath;
        } else {
            apiPath = this.bexPath + "/" + apiPath;
        }

        Result result;
        try {
            result = BexClient.invokeBex(serviceName, apiPath, param);
        } catch (Exception var6) {
            Exception e = var6;
            LOGGER.error("调用旧值查询接口失败:", e);
            return null;
        }

        if ("0".equals(result.getCode())) {
            return result.getBody();
        } else {
            LOGGER.info("旧值查询失败:{}", result.getMsg());
            return null;
        }
    }

    private String getJsonString(Object o) {
        return o == null ? null : JSON.toJSONString(o, new SerializerFeature[]{SerializerFeature.WriteMapNullValue});
    }
}
