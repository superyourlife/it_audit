package com.szkingdom.module.sync.config;

import com.szkingdom.common.crypto.StorageCrypto;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.deletelog.DeleteLogInterceptor;
import com.szkingdom.module.sync.deletelog.DeleteLogReader;
import com.szkingdom.module.sync.file.FileStorage;
import com.szkingdom.module.sync.file.ZlwFileSync;
import com.szkingdom.module.sync.internet.InternetCleanupJob;
import com.szkingdom.module.sync.internet.InternetSyncScheduler;
import com.szkingdom.module.sync.internet.InternetSyncService;
import com.szkingdom.module.sync.internet.SnapshotCacheEvictor;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.jdbc.TableMetaCache;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncSigner;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncConditions;
import com.szkingdom.module.sync.support.SyncTaskScheduler;
import com.szkingdom.module.sync.zlw.MergeRunner;
import com.szkingdom.module.sync.zlw.MirrorSyncService;
import com.szkingdom.module.sync.zlw.ReconService;
import com.szkingdom.module.sync.zlw.RetryService;
import com.szkingdom.module.sync.zlw.RunBatchSyncService;
import com.szkingdom.module.sync.zlw.ScanSyncService;
import com.szkingdom.module.sync.zlw.SchemaGuard;
import com.szkingdom.module.sync.zlw.StreamSyncService;
import com.szkingdom.module.sync.zlw.ZlwSyncScheduler;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.sql.DataSource;

/**
 * 双网同步的装配。sync.enabled 默认 false：开发环境什么都不创建，对业务零影响。
 * 打开后按 sync.role 装配证联网（发起方）或互联网（接口方）的组件；两边都会注册删除日志拦截器。
 */
@Configuration
@EnableConfigurationProperties(SyncProperties.class)
public class SyncConfiguration {

    // ------------------------------------------------------------------ 两边共用

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public SyncDb syncDb(DataSource dataSource, SyncProperties props) {
        if (!props.isZlw() && !props.isInternet()) {
            throw new IllegalStateException("sync.enabled=true 时 sync.role 必须是 zlw 或 internet，当前为：" + props.getRole());
        }
        return new SyncDb(dataSource);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public TableMetaCache syncTableMetaCache(SyncDb db) {
        return new TableMetaCache(db.jdbc());
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public RowStore syncRowStore(SyncDb db, TableMetaCache meta, StorageCrypto crypto) {
        return new RowStore(db.jdbc(), meta, crypto);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public SyncStateStore syncStateStore(SyncDb db) {
        return new SyncStateStore(db);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public SyncSigner syncSigner(SyncProperties props) {
        return new SyncSigner(props.getSignKey(), props.getSignMaxSkewSeconds());
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public RowApplier syncRowApplier(SyncDb db, RowStore store, SyncStateStore state, SyncProperties props) {
        // 只有互联网会清理任务通知；证联网不做“已清理”判断
        return new RowApplier(db, store, props.isInternet() ? state::isNoticeCleaned : noticeId -> false);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public DeleteLogReader syncDeleteLogReader(SyncStateStore state, RowStore store) {
        return new DeleteLogReader(state, store);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public FileStorage syncFileStorage(RowStore store, SyncDb db, SyncProperties props) {
        return new FileStorage(store, db.jdbc(), props.getFile());
    }

    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public SyncTaskScheduler syncTaskScheduler(SyncStateStore state) {
        return new SyncTaskScheduler(state, 5);
    }

    /** 和 KingbaseMybatisConfiguration 一样通过 ConfigurationCustomizer 注册，不改业务的 MyBatis 配置。 */
    @Bean
    @ConditionalOnExpression(SyncConditions.ENABLED)
    public ConfigurationCustomizer syncDeleteLogCustomizer() {
        return configuration -> configuration.addInterceptor(new DeleteLogInterceptor());
    }

    // ------------------------------------------------------------------ 互联网

    @Bean(destroyMethod = "shutdown")
    @ConditionalOnExpression(SyncConditions.INTERNET)
    public SnapshotCacheEvictor syncSnapshotCacheEvictor(SyncProperties props, ObjectProvider<StringRedisTemplate> redis) {
        return new SnapshotCacheEvictor(props.getSnapshot().getEvictCachePatterns(), redis);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.INTERNET)
    public InternetSyncService internetSyncService(SyncProperties props, SyncDb db, RowStore store, RowApplier applier,
                                                   SyncStateStore state, DeleteLogReader deleteLogReader,
                                                   FileStorage files, SnapshotCacheEvictor evictor) {
        return new InternetSyncService(props, db, store, applier, state, deleteLogReader, files, evictor);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.INTERNET)
    public InternetCleanupJob internetCleanupJob(SyncProperties props, SyncDb db, SyncStateStore state) {
        return new InternetCleanupJob(props, db, state);
    }

    @Bean(initMethod = "start")
    @ConditionalOnExpression(SyncConditions.INTERNET)
    public InternetSyncScheduler internetSyncScheduler(SyncProperties props, SyncTaskScheduler scheduler,
                                                       InternetCleanupJob cleanup, SyncStateStore state) {
        return new InternetSyncScheduler(props, scheduler, cleanup, state);
    }

    // ------------------------------------------------------------------ 证联网

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public InternetSyncClient internetSyncClient(SyncProperties props, SyncSigner signer) {
        return new InternetSyncClient(props, signer);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public SchemaGuard syncSchemaGuard(TableMetaCache meta) {
        return new SchemaGuard(meta);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public ZlwFileSync zlwFileSync(FileStorage files, InternetSyncClient client, SyncStateStore state, SyncProperties props) {
        return new ZlwFileSync(files, client, state, props.getFile());
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public MergeRunner syncMergeRunner(SyncDb db, RowApplier applier, SyncStateStore state, InternetSyncClient client,
                                       ZlwFileSync fileSync) {
        return new MergeRunner(db, applier, state, client, fileSync);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public StreamSyncService syncStreamService(SyncProperties props, InternetSyncClient client, RowStore store,
                                               RowApplier applier, MergeRunner merger, SyncStateStore state,
                                               DeleteLogReader deleteLogReader, SchemaGuard guard) {
        return new StreamSyncService(props, client, store, applier, merger, state, deleteLogReader, guard);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public ScanSyncService syncScanService(InternetSyncClient client, RowStore store, MergeRunner merger,
                                           SyncStateStore state, SchemaGuard guard) {
        return new ScanSyncService(client, store, merger, state, guard);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public MirrorSyncService syncMirrorService(InternetSyncClient client, RowStore store, SchemaGuard guard) {
        return new MirrorSyncService(client, store, guard);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public RunBatchSyncService syncRunBatchService(InternetSyncClient client, RowStore store, SchemaGuard guard,
                                                   SyncProperties props) {
        return new RunBatchSyncService(client, store, guard, props);
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public RetryService syncRetryService(RowStore store, MergeRunner merger, SyncStateStore state, SchemaGuard guard,
                                         SyncProperties props) {
        return new RetryService(store, merger, state, guard, props.getRetryBatchSize());
    }

    @Bean
    @ConditionalOnExpression(SyncConditions.ZLW)
    public ReconService syncReconService(SyncProperties props, SyncDb db, InternetSyncClient client, SchemaGuard guard) {
        return new ReconService(props, db, client, guard);
    }

    @Bean(initMethod = "start")
    @ConditionalOnExpression(SyncConditions.ZLW)
    public ZlwSyncScheduler zlwSyncScheduler(SyncProperties props, SyncTaskScheduler scheduler, StreamSyncService stream,
                                             ScanSyncService scan, RetryService retry, MirrorSyncService mirror,
                                             RunBatchSyncService runBatch, ReconService recon, ZlwFileSync files,
                                             SyncStateStore state) {
        return new ZlwSyncScheduler(props, scheduler, stream, scan, retry, mirror, runBatch, recon, files, state);
    }
}
