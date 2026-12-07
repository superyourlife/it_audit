/*
 * <p>文件名称: KocaJobScheduleClient.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * KOCA 任务调度服务（koca-job-schedule）的管理接口。
 *
 * <p>在用户请求线程内调用时，{@code FeignHeaderInterceptor} 会透传 Authorization 与 TenantId，
 * 任务因此归属到当前租户。服务名和路径前缀可在 Nacos 中按环境调整。</p>
 */
@FeignClient(contextId = "techRiskKocaJobScheduleClient",
    name = "${techrisk.schedule.koca-job.service-name:koca-job-schedule}",
    path = "${techrisk.schedule.koca-job.path-prefix:}")
public interface KocaJobScheduleClient {

    /** 新增任务。 @param request 任务配置 @return 调用结果 */
    @PostMapping("/job/add")
    KocaJobResult add(@RequestBody KocaJobRequest request);

    /** 修改任务；任务不存在时 KOCA 返回失败。 @param request 任务配置 @return 调用结果 */
    @PostMapping("/job/update")
    KocaJobResult update(@RequestBody KocaJobRequest request);

    /** 暂停任务。 @param keys 任务主键 @return 调用结果 */
    @PostMapping("/job/pause")
    KocaJobResult pause(@RequestBody List<KocaJobKey> keys);

    /** 恢复任务。 @param keys 任务主键 @return 调用结果 */
    @PostMapping("/job/resume")
    KocaJobResult resume(@RequestBody List<KocaJobKey> keys);
}
