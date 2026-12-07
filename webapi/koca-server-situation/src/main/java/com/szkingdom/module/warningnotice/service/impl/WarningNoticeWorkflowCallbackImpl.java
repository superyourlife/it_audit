package com.szkingdom.module.warningnotice.service.impl;

import com.szkingdom.module.warningnotice.dao.WarningNoticeDao;
import com.szkingdom.module.warningnotice.service.WarningNoticeWorkflowService;
import com.szkingdom.module.warningnotice.util.WarningNoticeContext;
import com.szkingdom.workflow.biz.callback.BizNodeRunCallback;
import com.szkingdom.workflow.biz.callback.BizProcessEndCallback;
import com.szkingdom.workflow.biz.callback.BizProcessStartCallback;
import com.szkingdom.workflow.model.param.BizNodeRunParam;
import com.szkingdom.workflow.model.vo.ProcessInstanceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service("warningNoticeWorkflowCallbackImpl")
@RequiredArgsConstructor
public class WarningNoticeWorkflowCallbackImpl implements BizNodeRunCallback, BizProcessStartCallback, BizProcessEndCallback {

    private static final String OPERATION_COMPLETE = "COMPLETE";
    private static final String OPERATION_ROLLBACK = "ROLLBACK";

    private final WarningNoticeDao noticeDao;

    /**
     * 兼容旧版节点回调签名，仅记录预警通报流程节点流转事件，不直接改变业务状态。
     * <p>逻辑思路：
     * 1. workflow 可能同时回调多个业务模块，因此先通过 bizType 判断是否为 WARNING_NOTICE；
     * 2. 旧版签名只能拿到流程实例和业务数据，缺少操作类型，无法可靠区分完成或退回；
     * 3. 这里仅打印关键业务主键和流程实例 ID，业务状态同步交给新版节点回调或流程结束回调处理。
     */
    public void callback(ProcessInstanceVO processInstanceVO, Map<String, Object> specificBizDataMap) {
        if (!isWarningNotice(specificBizDataMap)) {
            log.debug("忽略非预警通报旧版节点回调，processInstanceId={}", processInstanceId(processInstanceVO));
            return;
        }
        log.info("预警通报流程节点回调，receiptId={}, processInstanceId={}",
            specificBizDataMap.get("bizKey"), processInstanceId(processInstanceVO));
    }

    /**
     * 处理新版节点运行回调：退回时同步到机构处理节点，流程结束时同步接收明细完成状态。
     * <p>逻辑思路：
     * 1. 从 BizNodeRunParam.specificBizDataMap 中取 bizType、bizKey、noticeId、tenantId；
     * 2. bizType 不是 WARNING_NOTICE 时直接忽略，避免处理其他业务流程；
     * 3. bizKey 固定为 receiptId，缺失时无法定位接收明细，记录告警后返回；
     * 4. operationType=ROLLBACK 时，将接收明细流程状态同步为 RUNNING/PROCESS；
     * 5. operationType=COMPLETE 且流程实例状态 completed 时，将接收明细置为 COMPLETED/END；
     * 6. 接收明细完成后尝试 completeNoticeIfAllReceiptsDone()，全部机构完成才更新通报主表。
     */
    @Transactional(rollbackFor = Exception.class)
    public void callback(ProcessInstanceVO processInstanceVO, BizNodeRunParam param) {
        Map<String, Object> bizData = param == null ? null : param.getSpecificBizDataMap();
        if (!isWarningNotice(bizData)) {
            log.debug("忽略非预警通报新版节点回调，processInstanceId={}, operationType={}",
                processInstanceId(processInstanceVO), param == null ? null : param.getOperationType());
            return;
        }
        String receiptId = stringValue(bizData.get("bizKey"));
        if (StringUtils.isBlank(receiptId)) {
            log.warn("预警通报流程节点回调缺少业务主键，processInstanceId={}", processInstanceId(processInstanceVO));
            return;
        }
        String operationType = param.getOperationType();
        log.debug("收到预警通报流程节点回调，receiptId={}, operationType={}, processInstanceId={}, processStatus={}",
            receiptId, operationType, processInstanceId(processInstanceVO),
            processInstanceVO == null ? null : processInstanceVO.getStatus());
        if (OPERATION_ROLLBACK.equals(operationType)) {
            noticeDao.updateReceiptWorkflow(receiptId, processInstanceId(processInstanceVO),
                WarningNoticeWorkflowService.WORKFLOW_STATUS_RUNNING,
                WarningNoticeWorkflowService.WORKFLOW_NODE_PROCESS, tenantValue(bizData.get("tenantId")));
            log.info("预警通报流程退回回调完成，receiptId={}, processInstanceId={}",
                receiptId, processInstanceId(processInstanceVO));
            return;
        }
        if (OPERATION_COMPLETE.equals(operationType)
            && processInstanceVO != null
            && "completed".equalsIgnoreCase(processInstanceVO.getStatus())) {
            completeReceipt(receiptId, processInstanceVO, bizData);
            log.info("预警通报流程完成回调完成，receiptId={}, processInstanceId={}",
                receiptId, processInstanceVO.getProcessInstanceId());
        }
    }

    /**
     * 处理流程发起回调，返回业务主键 receiptId，便于流程实例和业务数据绑定。
     * <p>逻辑思路：
     * 1. startBizProcess() 传入的 specificBizDataMap 中 bizKey 已固定为 receiptId；
     * 2. workflow 使用本回调返回值作为流程 businessKey；
     * 3. 返回 receiptId 后，流程实例、待办和业务接收明细可以通过同一个 bizKey 串起来；
     * 4. 非预警通报流程返回默认值，保持对其他流程调用方的兼容。
     */
    public String callback(Map<String, Object> specificBizDataMap) {
        if (!isWarningNotice(specificBizDataMap)) {
            log.debug("忽略非预警通报流程发起回调");
            return "默认:" + System.currentTimeMillis();
        }
        String bizKey = stringValue(specificBizDataMap.get("bizKey"));
        log.info("预警通报流程发起回调，receiptId={}", bizKey);
        return StringUtils.defaultIfBlank(bizKey, "默认:" + System.currentTimeMillis());
    }

    /**
     * 处理流程结束回调，按业务主键或流程实例 ID 同步接收明细完成状态。
     * <p>逻辑思路：
     * 1. 流程结束时 workflow 会传入 ProcessInstanceVO；
     * 2. processDefinitionKey 必须等于 WARNING_NOTICE，否则不是本业务流程；
     * 3. 优先使用 businessKey，也就是 receiptId，精确更新单条接收明细；
     * 4. 如果 businessKey 缺失，则兜底使用 processInstanceId 更新接收明细；
     * 5. 使用 receiptId 更新时会继续检查同一通报是否所有机构都已完成。
     */
    @Transactional(rollbackFor = Exception.class)
    public void callback(ProcessInstanceVO processInstanceVO) {
        if (processInstanceVO == null
            || !WarningNoticeWorkflowService.BIZ_TYPE.equals(processInstanceVO.getProcessDefinitionKey())) {
            log.debug("忽略非预警通报流程结束回调，processInstanceId={}, processDefinitionKey={}",
                processInstanceId(processInstanceVO),
                processInstanceVO == null ? null : processInstanceVO.getProcessDefinitionKey());
            return;
        }
        String receiptId = StringUtils.defaultIfBlank(processInstanceVO.getBusinessKey(), null);
        if (StringUtils.isNotBlank(receiptId)) {
            completeReceipt(receiptId, processInstanceVO, processInstanceVO.getVariable());
            log.info("预警通报流程结束回调完成，receiptId={}, processInstanceId={}",
                receiptId, processInstanceVO.getProcessInstanceId());
            return;
        }
        if (StringUtils.isNotBlank(processInstanceVO.getProcessInstanceId())) {
            noticeDao.updateReceiptWorkflowByProcessInstance(processInstanceVO.getProcessInstanceId(),
                WarningNoticeWorkflowService.WORKFLOW_STATUS_COMPLETED,
                WarningNoticeWorkflowService.WORKFLOW_NODE_END);
            log.info("预警通报流程结束回调按流程实例同步完成，processInstanceId={}",
                processInstanceVO.getProcessInstanceId());
        }
    }

    /**
     * 将指定机构接收明细同步为流程完成，并尝试把所有机构完成的通报主表置为完成。
     * <p>逻辑思路：
     * 1. 从流程变量中解析 tenantId，归一化后用于租户过滤；
     * 2. updateReceiptWorkflow() 将单个 receipt 更新为 COMPLETED/END；
     * 3. completeNoticeIfAllReceiptsDone() 的 SQL 使用 not exists 判断是否仍有未完成机构；
     * 4. 只有同一通报下所有接收明细均审核通过且流程完成时，通报主表才会置为 COMPLETED。
     */
    private void completeReceipt(String receiptId, ProcessInstanceVO processInstanceVO, Map<String, Object> bizData) {
        String tenantId = tenantValue(bizData == null ? null : bizData.get("tenantId"));
        noticeDao.updateReceiptWorkflow(receiptId, processInstanceId(processInstanceVO),
            WarningNoticeWorkflowService.WORKFLOW_STATUS_COMPLETED,
            WarningNoticeWorkflowService.WORKFLOW_NODE_END, tenantId);
        noticeDao.completeNoticeIfAllReceiptsDone(stringValue(bizData == null ? null : bizData.get("noticeId")), tenantId);
        log.debug("已同步预警通报接收明细流程完成状态，receiptId={}, noticeId={}, tenantId={}, processInstanceId={}",
            receiptId, stringValue(bizData == null ? null : bizData.get("noticeId")), tenantId,
            processInstanceId(processInstanceVO));
    }

    /**
     * 判断回调业务数据是否属于预警通报流程。
     * <p>逻辑思路：所有预警通报发起流程时都会写入 bizType=WARNING_NOTICE，
     * 回调入口用该字段做第一层过滤，防止本回调处理其他模块流程。
     */
    private boolean isWarningNotice(Map<String, Object> specificBizDataMap) {
        return specificBizDataMap != null
            && WarningNoticeWorkflowService.BIZ_TYPE.equals(specificBizDataMap.get("bizType"));
    }

    /**
     * 从流程实例中安全提取流程实例 ID。
     * <p>逻辑思路：workflow 在异常或部分回调场景可能传空对象，日志中统一通过该方法取值，
     * 避免为了打印日志触发 NullPointerException。
     */
    private String processInstanceId(ProcessInstanceVO processInstanceVO) {
        return processInstanceVO == null ? null : processInstanceVO.getProcessInstanceId();
    }

    /**
     * 将回调参数安全转换为字符串。
     * <p>逻辑思路：workflow 回调数据是 Map<String, Object>，不同变量来源可能是字符串或其他对象，
     * 统一转换后再用于 receiptId、noticeId、tenantId 等业务字段。
     */
    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 将流程变量中的租户编号归一化，避免 null/undefined 字面量参与租户过滤。
     * <p>逻辑思路：流程变量可能来自页面、上下文或历史实例，进入 SQL 前必须归一化；
     * 空值、"null"、"undefined"、"*" 等都按真实 null 处理，保持和业务查询的 tenant_id is null 约定一致。
     */
    private String tenantValue(Object value) {
        return WarningNoticeContext.normalizeTenantId(stringValue(value));
    }
}
