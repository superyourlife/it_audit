//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.szkingdom.koca.admin.biz.log.cache;

import com.szkingdom.koca.admin.biz.log.client.cache.AbstractBizLogCache;
import com.szkingdom.koca.admin.biz.log.client.model.LogApi;
import com.szkingdom.koca.admin.biz.log.manage.service.LogApiService;
import com.szkingdom.koca.cache.core.CacheManager;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;

public class LogApiCache extends AbstractBizLogCache<String, Map<String, LogApi>> {
    @Autowired
    private LogApiService logApiService;

    public LogApiCache() {
    }

    public static LogApiCache getInstance() {
        return (LogApiCache)CacheManager.getInstance().getCache(LogApiCache.class);
    }

    @Override
    protected Map<String, Map<String, LogApi>> load() {
        this.clear();
        List<LogApi> logApiList = this.logApiService.queryAll(new LogApi());
        Map<String, Map<String, LogApi>> map = new HashMap(logApiList.size());
        Iterator var3 = logApiList.iterator();

        while(var3.hasNext()) {
            LogApi logApi = (LogApi)var3.next();
            this.putApi(map, logApi);
        }

        return map;
    }

    public void putApi(LogApi api) {
        this.putApi(this.getAll(), api);
    }

    public void removeApi(LogApi api) {
        this.removeApi(this.getAll(), api);
    }

    private void putApi(Map<String, Map<String, LogApi>> cache, LogApi api) {
        Map<String, LogApi> typeMap = (Map)cache.computeIfAbsent(api.getApiPath(), (k) -> {
            return new HashMap(16);
        });
        String apiType = api.getType();
        typeMap.put(apiType == null ? "" : apiType, api);
        this.put(api.getApiPath(), typeMap);
    }

    private void removeApi(Map<String, Map<String, LogApi>> cache, LogApi api) {
        Map<String, LogApi> typeMap = (Map)cache.get(api.getApiPath());
        if (typeMap != null) {
            String apiType = api.getType();
            typeMap.remove(apiType == null ? "" : apiType);
            if (typeMap.isEmpty()) {
                cache.remove(api.getApiPath());
                this.remove(api.getApiPath());
            } else {
                this.put(api.getApiPath(), typeMap);
            }

        }
    }
}
