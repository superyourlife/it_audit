/*
 * <p>文件名称: TechRiskKocaJobSynchronizerTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.client.KocaJobKey;
import com.szkingdom.audit.module.techrisk.client.KocaJobRequest;
import com.szkingdom.audit.module.techrisk.client.KocaJobResult;
import com.szkingdom.audit.module.techrisk.client.KocaJobScheduleClient;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** KOCA 任务同步器测试：任务参数、Cron、签名与新增/更新回退。 */
class TechRiskKocaJobSynchronizerTest {

    private KocaJobScheduleClient client;
    private TechRiskKocaJobSynchronizer synchronizer;

    /** 使用固定配置构造同步器。 */
    @BeforeEach
    void setUp() {
        client = mock(KocaJobScheduleClient.class);
        synchronizer = new TechRiskKocaJobSynchronizer();
        ReflectionTestUtils.setField(synchronizer, "client", client);
        ReflectionTestUtils.setField(synchronizer, "jobGroup", "TECH_RISK");
        ReflectionTestUtils.setField(synchronizer, "callbackService", "koca-tech-risk");
        ReflectionTestUtils.setField(synchronizer, "callbackApi", "/techRisk/schedule/fire");
        ReflectionTestUtils.setField(synchronizer, "callbackSecret", "secret");
        ReflectionTestUtils.setField(synchronizer, "remoteTimeoutMs", 60000);
        ReflectionTestUtils.setField(synchronizer, "retryCount", 0);
    }

    /** 远程调用任务按服务名回调本服务，回调参数只带主键、租户和签名。 */
    @Test
    void buildsRemoteCronJob() {
        KocaJobRequest request = synchronizer.buildRequest(schedule("1"));

        assertEquals("TR_schedule-1", request.getJobName());
        assertEquals("TECH_RISK", request.getJobGroup());
        assertEquals(KocaJobRequest.JOB_TYPE_REMOTE, request.getJobType());
        assertEquals(KocaJobRequest.TRIGGER_TYPE_CRON, request.getTriggerType());
        assertEquals("0 30 2 * * ?", request.getCronExpr());
        assertEquals("koca-tech-risk", request.getServiceName());
        assertEquals("/techRisk/schedule/fire", request.getApi());
        assertEquals(1, request.getConcurrentExecutionDisallowed());
        assertEquals(0, request.getRetryCount());
        assertEquals("tenant-1", request.getTenantId());
        assertEquals("schedule-1", request.getExecuteData().get(TechRiskKocaJobSynchronizer.PARAM_SCHEDULE_ID));
        assertEquals("tenant-1", request.getExecuteData().get(TechRiskKocaJobSynchronizer.PARAM_TENANT_ID));
        String sign = (String) request.getExecuteData().get(TechRiskKocaJobSynchronizer.PARAM_SIGN);
        assertTrue(synchronizer.verify("tenant-1", "schedule-1", sign));
        assertFalse(synchronizer.verify("tenant-1", "schedule-2", sign));
        assertFalse(synchronizer.verify("tenant-1", "schedule-1", null));
    }

    /** 未配置密钥时不生成签名，回调校验放行。 */
    @Test
    void skipsSignatureWithoutSecret() {
        ReflectionTestUtils.setField(synchronizer, "callbackSecret", "");

        KocaJobRequest request = synchronizer.buildRequest(schedule("1"));

        assertNull(request.getExecuteData().get(TechRiskKocaJobSynchronizer.PARAM_SIGN));
        assertTrue(synchronizer.verify("tenant-1", "schedule-1", null));
    }

    /** KOCA 中没有对应任务时，更新失败后改为新增，再按本地状态暂停。 */
    @Test
    void upsertFallsBackToAddAndAppliesDisabledState() {
        when(client.update(any(KocaJobRequest.class))).thenReturn(result("120056"));
        when(client.add(any(KocaJobRequest.class))).thenReturn(result("0"));
        when(client.pause(any())).thenReturn(result("0"));

        synchronizer.upsert(schedule("0"));

        verify(client).add(any(KocaJobRequest.class));
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<KocaJobKey>> keys = ArgumentCaptor.forClass(List.class);
        verify(client).pause(keys.capture());
        assertEquals("TR_schedule-1", keys.getValue().get(0).getJobName());
        verify(client, never()).resume(any());
    }

    /** KOCA 返回失败码时抛出带操作说明的异常，由调用方事务回滚。 */
    @Test
    void createFailsOnKocaErrorCode() {
        KocaJobResult failure = result("121052");
        failure.setMsg("任务已存在");
        when(client.add(any(KocaJobRequest.class))).thenReturn(failure);

        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> synchronizer.create(schedule("1")));

        assertEquals("新增KOCA定时任务失败：121052 任务已存在", error.getMessage());
        verify(client, never()).resume(any());
    }

    /** 展示用下次执行时间：首次时间未到取首次时间，已过取下一个周期点，停用为空。 */
    @Test
    void computesDisplayNextFireTime() {
        Timestamp first = Timestamp.from(LocalDateTime.of(2026, 11, 1, 2, 30)
            .atZone(TechRiskKocaJobSynchronizer.SCHEDULE_ZONE).toInstant());
        Timestamp before = Timestamp.from(LocalDateTime.of(2026, 10, 20, 0, 0)
            .atZone(TechRiskKocaJobSynchronizer.SCHEDULE_ZONE).toInstant());
        Timestamp after = Timestamp.from(LocalDateTime.of(2026, 11, 3, 8, 0)
            .atZone(TechRiskKocaJobSynchronizer.SCHEDULE_ZONE).toInstant());
        Timestamp expectedAfter = Timestamp.from(LocalDateTime.of(2026, 11, 4, 2, 30)
            .atZone(TechRiskKocaJobSynchronizer.SCHEDULE_ZONE).toInstant());

        assertEquals(first, synchronizer.nextFireTime("DAILY", first, "1", before));
        assertEquals(expectedAfter, synchronizer.nextFireTime("DAILY", first, "1", after));
        assertNull(synchronizer.nextFireTime("DAILY", first, "0", after));
    }

    private TechRiskSchedule schedule(String enabledFlag) {
        TechRiskSchedule schedule = new TechRiskSchedule();
        schedule.setId("schedule-1");
        schedule.setTenantId("tenant-1");
        schedule.setScheduleName("daily-risk");
        schedule.setPeriodType("DAILY");
        schedule.setFirstRunTime(Timestamp.from(LocalDateTime.of(2026, 11, 1, 2, 30)
            .atZone(TechRiskKocaJobSynchronizer.SCHEDULE_ZONE).toInstant()));
        schedule.setEnabledFlag(enabledFlag);
        return schedule;
    }

    private KocaJobResult result(String code) {
        KocaJobResult result = new KocaJobResult();
        result.setCode(code);
        return result;
    }
}
