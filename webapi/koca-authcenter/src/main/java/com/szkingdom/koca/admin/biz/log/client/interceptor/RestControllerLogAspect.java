//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.szkingdom.koca.admin.biz.log.client.interceptor;

import com.alibaba.fastjson.JSON;
import com.szkingdom.koca.admin.biz.log.client.constant.OperateResultEnum;
import com.szkingdom.koca.admin.biz.log.client.constant.RecordFlagEnum;
import com.szkingdom.koca.admin.biz.log.client.model.InterceptLogInfo;
import com.szkingdom.koca.admin.biz.log.client.model.LogApi;
import com.szkingdom.koca.admin.biz.log.client.model.LogValue;
import com.szkingdom.koca.admin.biz.log.client.service.BizLogCacheService;
import com.szkingdom.koca.admin.biz.log.client.service.LogService;
import com.szkingdom.koca.admin.biz.log.client.util.BizLogUtil;
import com.szkingdom.koca.cache.core.Cache;
import com.szkingdom.koca.core.util.WebUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.Map;

@Aspect
public class RestControllerLogAspect {
    private static final Logger LOGGER = LoggerFactory.getLogger(RestControllerLogAspect.class);
    @Autowired
    private LogService logService;
    @Autowired
    private BizLogCacheService bizLogCacheService;

    public RestControllerLogAspect() {
    }

    @Pointcut("@within(org.springframework.web.bind.annotation.RestController)||@within(org.springframework.stereotype.Controller)")
    private void businessLog() {
    }

    @Around("businessLog()")
    @Transactional(
            propagation = Propagation.REQUIRED,
            rollbackFor = {Exception.class}
    )
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        LOGGER.debug("操作流水切面拦截======");
        Object[] args = pjp.getArgs();
        ServletRequestAttributes attributes = (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            LOGGER.debug("非 HTTP 请求跳过拦截");
            return pjp.proceed(args);
        } else {
            HttpServletRequest request = attributes.getRequest();
            String apiCode = request.getServletPath();
            // 获取本应用  server.servlet.context-path 路径
            String apiConfigPath = request.getContextPath();
            // 判断apiConfigPath 是否为空 或者是简单的 /
            if (apiConfigPath != null && !"/".equals(apiConfigPath)) {
                apiCode =  apiConfigPath + apiCode;
            }
            String apiType = request.getMethod();
            LogApi logApiConfig = this.isLogApi(apiCode, apiType);
            if (logApiConfig == null) {
                LOGGER.debug("无需记录接口日志：apiCode：[{}]，apiType：[{}]", apiCode, apiType);
                return pjp.proceed(args);
            } else {
                LOGGER.debug("记录接口日志：apiCode：[{}]，apiType：[{}]", apiCode, apiType);
                Object responseObject = null;
                Date operateDate = new Date();
                Long operateTime = null;
                LogValue logValue = new LogValue();
                String ip = WebUtils.getRemoteIp(request);
                ip = StringUtils.hasText(ip) ? ip : "UNKNOWN";
                Object requestBody = null;
                String bodyStr = null;
                if (request instanceof BodyReaderHttpServletRequestWrapper) {
                    BodyReaderHttpServletRequestWrapper requestWrapper = (BodyReaderHttpServletRequestWrapper)request;
                    bodyStr = requestWrapper.getBodyString();
                }

                if (StringUtils.hasText(bodyStr)) {
                    requestBody = JSON.parse(bodyStr);
                } else if (args != null && args.length > 0) {
                    requestBody = JSON.toJSON(args);
                }

                try {
                    logValue = this.logService.getOldValue(logApiConfig, requestBody);
                    long startTime = System.currentTimeMillis();
                    responseObject = pjp.proceed(args);
                    operateTime = System.currentTimeMillis() - startTime;
                } catch (Exception var17) {
                    Exception e = var17;
                    this.saveLog(logApiConfig.getApiPath(), apiCode, apiType, ip, operateDate, operateTime, OperateResultEnum.FAIL, logValue.getNewValue(), responseObject, logValue.getOldValue(), args);
                    LOGGER.error("执行原方法异常:", e);
                    throw e;
                }

                this.saveLog(logApiConfig.getApiPath(), apiCode, apiType, ip, operateDate, operateTime, OperateResultEnum.SUCCESS, logValue.getNewValue(), responseObject, logValue.getOldValue(), args);
                return responseObject;
            }
        }
    }

    private LogApi isLogApi(String apiCode, String apiType) {
        Cache<String, Map<String, LogApi>> cache = this.bizLogCacheService.getLogApiCache();
        if (cache == null) {
            return null;
        } else {
            LogApi logApi = BizLogUtil.matchLogApi(apiCode, apiType, cache);
            if (logApi == null) {
                return null;
            } else {
                return !RecordFlagEnum.STOP.getCode().equals(logApi.getRecordFlag()) ? logApi : null;
            }
        }
    }

    private void saveLog(String apiConfigPath, String apiCode, String apiType, String ip, Date operateDate, Long operateTime, OperateResultEnum operateResult, Object requestBody, Object responseObject, Object oldValue, Object[] requestArgs) {
        try {
            InterceptLogInfo interceptLogInfo = BizLogUtil.getBizLog(apiConfigPath, apiCode, apiType, ip, operateDate, operateTime, operateResult, requestBody, responseObject, oldValue);
            this.logService.saveLog(interceptLogInfo, requestArgs, responseObject);
        } catch (Exception var13) {
            Exception e = var13;
            LOGGER.error("操作流水记录失败", e);
        }

    }
}
