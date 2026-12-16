package com.szkingdom.module.sync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 双网同步配置，前缀 {@code sync}。默认全部关闭，开发环境不配置时对业务没有任何影响。
 * 配置示例见 docs/双网同步_部署与配置说明.md。
 */
@ConfigurationProperties(prefix = "sync")
public class SyncProperties {

    public static final String ROLE_ZLW = "zlw";
    public static final String ROLE_INTERNET = "internet";

    /** 同步总开关：拉取、推送、快照、用户比对、对账、删除日志都受它控制。 */
    private boolean enabled = false;
    /** 本环境角色：zlw（证联网，发起同步）或 internet（互联网，只提供接口）。 */
    private String role = "";
    /** 互联网同步接口路径前缀（互联网侧生效）。 */
    private String pathPrefix = "/internal/sync";
    /** 证联网访问互联网同步接口的完整地址前缀（经 nginx），例如 https://nginx-host/internal/sync。 */
    private String remoteBaseUrl = "";
    /** 两边相同的签名密钥（SM3-HMAC），放配置中心。 */
    private String signKey = "";
    /** 请求时间戳允许的偏差（秒）。 */
    private int signMaxSkewSeconds = 300;
    /** 互联网侧允许访问同步接口的来源 IP；为空时不校验 IP（只校验签名）。 */
    private List<String> allowedIps = new ArrayList<>();
    /** 取来源 IP 时是否信任 X-Forwarded-For 的第一个地址（经 nginx 转发时按实际情况配置）。 */
    private boolean useForwardedFor = false;

    /** 增量拉取、推送和用户比对的间隔（毫秒）。 */
    private long intervalMs = 60_000;
    /** 快照（菜单权限、机构字典等）的间隔（毫秒）。 */
    private long snapshotIntervalMs = 600_000;
    /** 每页最多行数。 */
    private int pageMaxRows = 500;
    /** 每页最多字节数（按字段内容长度估算）。 */
    private int pageMaxBytes = 5 * 1024 * 1024;
    /** 单次运行每张表最多处理的页数。 */
    private int maxPagesPerRun = 20;
    /** 游标往前回看的秒数，防止事务晚提交漏数据。 */
    private int lookbackSeconds = 300;
    /** 回看部分最多读几页，超过就直接跳到上次的游标，防止数据量大时原地打转。 */
    private int lookbackMaxPages = 2;
    /** 删除日志保留天数。 */
    private int deleteLogRetentionDays = 30;
    /** 每次运行最多重试的失败行数。 */
    private int retryBatchSize = 200;

    private Http http = new Http();
    private File file = new File();
    private Cleanup cleanup = new Cleanup();
    private Recon recon = new Recon();
    private Alert alert = new Alert();
    private Snapshot snapshot = new Snapshot();
    private RunBatch runBatch = new RunBatch();

    public boolean isZlw() {
        return enabled && ROLE_ZLW.equalsIgnoreCase(role);
    }

    public boolean isInternet() {
        return enabled && ROLE_INTERNET.equalsIgnoreCase(role);
    }

    /** HTTP 客户端设置（证联网侧）。 */
    public static class Http {
        private int connectTimeoutMs = 10_000;
        private int readTimeoutMs = 120_000;
        /** 可选：自定义信任库（nginx 用内部 CA 证书时配置）。 */
        private String trustStore = "";
        private String trustStorePassword = "";
        private String trustStoreType = "JKS";

        public int getConnectTimeoutMs() { return connectTimeoutMs; }
        public void setConnectTimeoutMs(int v) { this.connectTimeoutMs = v; }
        public int getReadTimeoutMs() { return readTimeoutMs; }
        public void setReadTimeoutMs(int v) { this.readTimeoutMs = v; }
        public String getTrustStore() { return trustStore; }
        public void setTrustStore(String v) { this.trustStore = v; }
        public String getTrustStorePassword() { return trustStorePassword; }
        public void setTrustStorePassword(String v) { this.trustStorePassword = v; }
        public String getTrustStoreType() { return trustStoreType; }
        public void setTrustStoreType(String v) { this.trustStoreType = v; }
    }

    /** 附件同步设置。 */
    public static class File {
        /** 分片大小（字节）。 */
        private int chunkSize = 5 * 1024 * 1024;
        /** 单个文件上限（字节）。 */
        private long maxFileSize = 512L * 1024 * 1024;
        /** 下载任务间隔（毫秒）。 */
        private long intervalMs = 30_000;
        /** 单个文件最多重试次数，超过后停在 FAILED，人工处理。 */
        private int maxAttempts = 50;
        /** 每次运行最多处理的文件数。 */
        private int batchSize = 20;
        /** 存储路径前缀映射：源路径前缀=本地路径前缀。两边存储根目录相同时不用配。 */
        private List<String> pathMappings = new ArrayList<>();
        /** 允许写入的额外根目录；默认只允许 koca_file_storage_config_info 里配置的根目录。 */
        private List<String> allowedRoots = new ArrayList<>();

        public int getChunkSize() { return chunkSize; }
        public void setChunkSize(int v) { this.chunkSize = v; }
        public long getMaxFileSize() { return maxFileSize; }
        public void setMaxFileSize(long v) { this.maxFileSize = v; }
        public long getIntervalMs() { return intervalMs; }
        public void setIntervalMs(long v) { this.intervalMs = v; }
        public int getMaxAttempts() { return maxAttempts; }
        public void setMaxAttempts(int v) { this.maxAttempts = v; }
        public int getBatchSize() { return batchSize; }
        public void setBatchSize(int v) { this.batchSize = v; }
        public List<String> getPathMappings() { return pathMappings; }
        public void setPathMappings(List<String> v) { this.pathMappings = v == null ? new ArrayList<>() : v; }
        public List<String> getAllowedRoots() { return allowedRoots; }
        public void setAllowedRoots(List<String> v) { this.allowedRoots = v == null ? new ArrayList<>() : v; }
    }

    /** 互联网 3 个月清理。 */
    public static class Cleanup {
        private boolean enabled = false;
        private int retentionMonths = 3;
        private String cron = "0 30 3 * * ?";
        /** 证联网最近一次来拉取距今超过这个小时数时不清理，防止没同步的数据被清掉。 */
        private int maxPullGapHours = 24;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean v) { this.enabled = v; }
        public int getRetentionMonths() { return retentionMonths; }
        public void setRetentionMonths(int v) { this.retentionMonths = v; }
        public String getCron() { return cron; }
        public void setCron(String v) { this.cron = v; }
        public int getMaxPullGapHours() { return maxPullGapHours; }
        public void setMaxPullGapHours(int v) { this.maxPullGapHours = v; }
    }

    /** 每日对账。 */
    public static class Recon {
        private String cron = "0 30 2 * * ?";
        private int days = 90;

        public String getCron() { return cron; }
        public void setCron(String v) { this.cron = v; }
        public int getDays() { return days; }
        public void setDays(int v) { this.days = v; }
    }

    /** 告警（先只写日志）。 */
    public static class Alert {
        /** 同步连续多少分钟没有成功就告警。 */
        private int stuckMinutes = 10;
        /** 接口连续失败多少次告警。 */
        private int httpFailureThreshold = 3;

        public int getStuckMinutes() { return stuckMinutes; }
        public void setStuckMinutes(int v) { this.stuckMinutes = v; }
        public int getHttpFailureThreshold() { return httpFailureThreshold; }
        public void setHttpFailureThreshold(int v) { this.httpFailureThreshold = v; }
    }

    /** 快照应用后的缓存清理（互联网侧）。 */
    public static class Snapshot {
        /** 菜单、权限、角色快照有变化后要删除的 Redis key 模式，例如 koca:auth:*。为空则不清。 */
        private List<String> evictCachePatterns = new ArrayList<>();

        public List<String> getEvictCachePatterns() { return evictCachePatterns; }
        public void setEvictCachePatterns(List<String> v) { this.evictCachePatterns = v == null ? new ArrayList<>() : v; }
    }

    /** 科技风险跑批结果推送（证联网侧）。 */
    public static class RunBatch {
        /** 是否推送；互联网没部署科技风险时关掉。 */
        private boolean enabled = true;
        /** 每次运行最多推几个批次（一个批次约 6 万行）。上线首次要补推全部历史批次，按这个速度分多轮推完。 */
        private int maxBatchesPerRun = 2;
        /** 每次请求最多行数（受 page-max-bytes 限制）。 */
        private int pageRows = 2000;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean v) { this.enabled = v; }
        public int getMaxBatchesPerRun() { return maxBatchesPerRun; }
        public void setMaxBatchesPerRun(int v) { this.maxBatchesPerRun = v; }
        public int getPageRows() { return pageRows; }
        public void setPageRows(int v) { this.pageRows = v; }
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role == null ? "" : role.trim(); }
    public String getPathPrefix() { return pathPrefix; }
    public void setPathPrefix(String pathPrefix) { this.pathPrefix = pathPrefix; }
    public String getRemoteBaseUrl() { return remoteBaseUrl; }
    public void setRemoteBaseUrl(String remoteBaseUrl) { this.remoteBaseUrl = remoteBaseUrl; }
    public String getSignKey() { return signKey; }
    public void setSignKey(String signKey) { this.signKey = signKey; }
    public int getSignMaxSkewSeconds() { return signMaxSkewSeconds; }
    public void setSignMaxSkewSeconds(int v) { this.signMaxSkewSeconds = v; }
    public List<String> getAllowedIps() { return allowedIps; }
    public void setAllowedIps(List<String> v) { this.allowedIps = v == null ? new ArrayList<>() : v; }
    public boolean isUseForwardedFor() { return useForwardedFor; }
    public void setUseForwardedFor(boolean v) { this.useForwardedFor = v; }
    public long getIntervalMs() { return intervalMs; }
    public void setIntervalMs(long v) { this.intervalMs = v; }
    public long getSnapshotIntervalMs() { return snapshotIntervalMs; }
    public void setSnapshotIntervalMs(long v) { this.snapshotIntervalMs = v; }
    public int getPageMaxRows() { return pageMaxRows; }
    public void setPageMaxRows(int v) { this.pageMaxRows = v; }
    public int getPageMaxBytes() { return pageMaxBytes; }
    public void setPageMaxBytes(int v) { this.pageMaxBytes = v; }
    public int getMaxPagesPerRun() { return maxPagesPerRun; }
    public void setMaxPagesPerRun(int v) { this.maxPagesPerRun = v; }
    public int getLookbackSeconds() { return lookbackSeconds; }
    public void setLookbackSeconds(int v) { this.lookbackSeconds = v; }
    public int getLookbackMaxPages() { return lookbackMaxPages; }
    public void setLookbackMaxPages(int v) { this.lookbackMaxPages = v; }
    public int getDeleteLogRetentionDays() { return deleteLogRetentionDays; }
    public void setDeleteLogRetentionDays(int v) { this.deleteLogRetentionDays = v; }
    public int getRetryBatchSize() { return retryBatchSize; }
    public void setRetryBatchSize(int v) { this.retryBatchSize = v; }
    public Http getHttp() { return http; }
    public void setHttp(Http http) { this.http = http; }
    public File getFile() { return file; }
    public void setFile(File file) { this.file = file; }
    public Cleanup getCleanup() { return cleanup; }
    public void setCleanup(Cleanup cleanup) { this.cleanup = cleanup; }
    public Recon getRecon() { return recon; }
    public void setRecon(Recon recon) { this.recon = recon; }
    public Alert getAlert() { return alert; }
    public void setAlert(Alert alert) { this.alert = alert; }
    public Snapshot getSnapshot() { return snapshot; }
    public void setSnapshot(Snapshot snapshot) { this.snapshot = snapshot; }
    public RunBatch getRunBatch() { return runBatch; }
    public void setRunBatch(RunBatch runBatch) { this.runBatch = runBatch; }
}
