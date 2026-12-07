package com.szkingdom.module.warningnotice.service;

import com.szkingdom.module.warningnotice.model.WarningNotice;
import com.szkingdom.module.warningnotice.model.WarningNoticeReceipt;
import com.szkingdom.module.warningnotice.vo.response.OrgUserVo;
import com.szkingdom.workflow.biz.BizNodeService;
import com.szkingdom.workflow.biz.BizProcessService;
import com.szkingdom.workflow.model.param.BizNodeRunParam;
import com.szkingdom.workflow.model.param.BizProcessStartParam;
import com.szkingdom.workflow.model.vo.ProcessInstanceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class WarningNoticeWorkflowService {

    public static final String BIZ_TYPE = "WARNING_NOTICE";
    public static final String WORKFLOW_STATUS_RUNNING = "RUNNING";
    public static final String WORKFLOW_STATUS_COMPLETED = "COMPLETED";
    public static final String WORKFLOW_NODE_PROCESS = "PROCESS";
    public static final String WORKFLOW_NODE_AUDIT = "AUDIT";
    public static final String WORKFLOW_NODE_END = "END";
    private static final int DEFAULT_ROLLBACK_OPERATION_ORDER = 3;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ObjectProvider<BizProcessService> bizProcessServiceProvider;
    private final ObjectProvider<BizNodeService> bizNodeServiceProvider;

    @Value("${warning-notice.workflow.rollback-operation-order:3}")
    private int rollbackOperationOrder;

    /**
     * 为单个机构接收明细启动流程实例；流程业务类型固定为 WARNING_NOTICE，业务主键固定为 receiptId。
     * <p>逻辑思路：
     * 1. checkWorkflowData() 校验通报和接收明细是否具备启动流程的最小业务数据；
     * 2. BizProcessStartParam.specificBizDataMap 保存业务定位数据，其中 bizType=WARNING_NOTICE、bizKey=receiptId；
     * 3. BizProcessStartParam.variable 保存流程表达式、节点处理人或回调中可能使用的流程变量；
     * 4. 调用 KOCA workflow 的 startBizProcess() 启动流程；
     * 5. 调用方负责把返回的 processInstanceId 回写到 TB_IT_AUDIT_WN_RECEIPT。
     */
    public ProcessInstanceVO startProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt, List<OrgUserVo> orgUsers) {
        checkWorkflowData(notice, receipt);
        BizProcessStartParam param = new BizProcessStartParam();
        param.setSpecificBizDataMap(buildBizData(notice, receipt, null, WORKFLOW_NODE_PROCESS, null, orgUsers));
        param.setVariable(buildVariable(notice, receipt, WORKFLOW_NODE_PROCESS, null, orgUsers));
        log.info("启动预警通报流程，noticeId={}, receiptId={}, orgCode={}, userNo={}, candidateUserCount={}",
            notice.getNoticeId(), receipt.getReceiptId(), receipt.getOrgCode(), userNo, orgUsers == null ? 0 : orgUsers.size());
        ProcessInstanceVO processInstanceVO = bizProcessService().startBizProcess(userNo, param);
        log.info("预警通报流程启动完成，receiptId={}, processInstanceId={}, status={}",
            receipt.getReceiptId(), processInstanceId(processInstanceVO), processStatus(processInstanceVO));
        return processInstanceVO;
    }

    /**
     * 完成当前流程任务，用于机构提交反馈或监管审核通过时推进流程。
     * <p>逻辑思路：
     * 1. 根据 receiptId 作为 bizKey 让 workflow 定位当前机构的流程实例；
     * 2. activityId 由前端传入时表示指定当前节点，不传则交由流程引擎按当前待办解析；
     * 3. workflowNode 表示业务希望同步到接收明细的节点，如 AUDIT 或 END；
     * 4. comment 会写入流程业务数据和流程变量，供流程审批意见或回调使用；
     * 5. 调用 KOCA workflow 的 completeTask() 推进当前任务。
     */
    public ProcessInstanceVO completeProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt,
                                             String activityId, String workflowNode, String comment) {
        return completeProcess(userNo, notice, receipt, activityId, workflowNode, comment, null);
    }

    public ProcessInstanceVO completeProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt,
                                             String activityId, String workflowNode, String comment,
                                             List<OrgUserVo> candidateUsers) {
        return completeProcess(userNo, notice, receipt, activityId, null, workflowNode, comment, candidateUsers);
    }

    public ProcessInstanceVO completeProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt,
                                             String activityId, String taskId, String workflowNode, String comment,
                                             List<OrgUserVo> candidateUsers) {
        checkWorkflowData(notice, receipt);
        BizNodeRunParam param = new BizNodeRunParam();
        param.setSpecificBizDataMap(buildBizData(notice, receipt, activityId, workflowNode, comment, candidateUsers));
        param.setVariable(buildVariable(notice, receipt, workflowNode, comment, candidateUsers));
        param.setTaskId(StringUtils.trimToNull(taskId));
        log.info("完成预警通报流程任务，noticeId={}, receiptId={}, workflowNode={}, activityId={}, taskId={}, userNo={}, candidateUserCount={}",
            notice.getNoticeId(), receipt.getReceiptId(), workflowNode, activityId, taskId, userNo,
            candidateUsers == null ? 0 : candidateUsers.size());
        ProcessInstanceVO processInstanceVO = bizNodeService().completeTask(userNo, param);
        log.info("预警通报流程任务完成，receiptId={}, processInstanceId={}, status={}",
            receipt.getReceiptId(), processInstanceId(processInstanceVO), processStatus(processInstanceVO));
        return processInstanceVO;
    }

    /**
     * 回退当前流程任务，用于监管审核退回机构重新处理。
     * <p>逻辑思路：
     * 1. 仍使用 receiptId 作为 bizKey 定位单个机构流程；
     * 2. activityId 表示当前审核节点，rollbackActivityId 表示目标退回节点；
     * 3. rollbackActivityId 为空时传 null，使用流程引擎默认退回策略；
     * 4. 流程变量中的 workflowNode 固定写 PROCESS，业务状态回到机构处理；
     * 5. operationOrder 对应流程设计器中的“退回”按钮顺序；
     * 6. 调用方在 rollback 成功后负责把接收明细 workflow_node 更新为 PROCESS。
     */
    public void rollbackProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt,
                                String activityId, String rollbackActivityId, String comment) {
        rollbackProcess(userNo, notice, receipt, activityId, rollbackActivityId, comment, null);
    }

    public void rollbackProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt,
                                String activityId, String rollbackActivityId, String comment,
                                List<OrgUserVo> candidateUsers) {
        rollbackProcess(userNo, notice, receipt, activityId, null, rollbackActivityId, comment, candidateUsers);
    }

    public void rollbackProcess(String userNo, WarningNotice notice, WarningNoticeReceipt receipt,
                                String activityId, String taskId, String rollbackActivityId, String comment,
                                List<OrgUserVo> candidateUsers) {
        checkWorkflowData(notice, receipt);
        BizNodeRunParam param = new BizNodeRunParam();
        param.setSpecificBizDataMap(buildBizData(notice, receipt, activityId, WORKFLOW_NODE_PROCESS, comment, candidateUsers));
        param.setVariable(buildVariable(notice, receipt, WORKFLOW_NODE_PROCESS, comment, candidateUsers));
        param.setTaskId(StringUtils.trimToNull(taskId));
        param.setOperationOrder(rollbackOperationOrder <= 0 ? DEFAULT_ROLLBACK_OPERATION_ORDER : rollbackOperationOrder);
        log.info("回退预警通报流程任务，noticeId={}, receiptId={}, taskId={}, activityId={}, rollbackActivityId={}, operationOrder={}, userNo={}, candidateUserCount={}",
            notice.getNoticeId(), receipt.getReceiptId(), taskId, activityId, rollbackActivityId, param.getOperationOrder(), userNo,
            candidateUsers == null ? 0 : candidateUsers.size());
        bizNodeService().rollback(userNo, StringUtils.trimToNull(rollbackActivityId), comment, param);
        log.info("预警通报流程任务回退完成，receiptId={}", receipt.getReceiptId());
    }

    /**
     * 判断流程引擎返回的流程实例是否已结束。
     * <p>逻辑思路：KOCA workflow 当前返回的完成状态字符串为 completed，
     * 这里做空对象保护和大小写兼容，供监管审核通过后判断接收明细是否应置为 COMPLETED。
     */
    public boolean isCompleted(ProcessInstanceVO processInstanceVO) {
        return processInstanceVO != null && "completed".equalsIgnoreCase(processInstanceVO.getStatus());
    }

    /**
     * 校验启动或流转流程所需的通报和接收明细数据。
     * <p>逻辑思路：workflow 的 bizKey 固定取 receiptId，如果通报、接收明细或 receiptId 缺失，
     * 流程实例无法和 TB_IT_AUDIT_WN_RECEIPT 正确绑定，因此直接抛出业务参数异常并回滚事务。
     */
    private void checkWorkflowData(WarningNotice notice, WarningNoticeReceipt receipt) {
        if (notice == null || receipt == null || StringUtils.isBlank(receipt.getReceiptId())) {
            log.warn("预警通报流程业务数据不完整，noticeExists={}, receiptExists={}, receiptId={}",
                notice != null, receipt != null, receipt == null ? null : receipt.getReceiptId());
            throw new IllegalArgumentException("预警通报流程业务数据不完整");
        }
    }

    /**
     * 延迟获取流程发起服务，避免应用启动阶段触发 workflow 组件内部循环依赖。
     * <p>逻辑思路：BizProcessService 依赖 workflow 内部多个 Bean，直接构造注入会在启动阶段触发
     * ProcessDefinitionInfoService 与 ActivityInfoService 的循环依赖；ObjectProvider 在真正调用时再取 Bean。
     */
    private BizProcessService bizProcessService() {
        return bizProcessServiceProvider.getObject();
    }

    /**
     * 延迟获取流程节点服务，避免应用启动阶段触发 workflow 组件内部循环依赖。
     * <p>逻辑思路：completeTask() 和 rollback() 只在业务动作发生时调用，
     * 延迟获取 BizNodeService 可以降低应用启动期 workflow Bean 初始化风险。
     */
    private BizNodeService bizNodeService() {
        return bizNodeServiceProvider.getObject();
    }

    /**
     * 组装流程业务数据；bizType 和 bizKey 是 KOCA workflow 定位流程实例的核心参数。
     * <p>字段说明：
     * bizType 固定 WARNING_NOTICE，用于匹配流程定义和回调过滤；
     * bizKey 固定 receiptId，用于把流程实例绑定到单个机构接收明细；
     * noticeId/noticeNo/orgCode/orgName/tenantId 用于回调时同步业务表；
     * activityId/comment 仅在节点流转或回退时传入。
     */
    private Map<String, Object> buildBizData(WarningNotice notice, WarningNoticeReceipt receipt,
                                             String activityId, String workflowNode, String comment,
                                             List<OrgUserVo> candidateUsers) {
        Map<String, Object> map = new HashMap<>();
        map.put("bizType", BIZ_TYPE);
        map.put("bizKey", receipt.getReceiptId());
        map.put("bizName", notice.getTitle());
        map.put("noticeId", notice.getNoticeId());
        map.put("noticeNo", notice.getNoticeNo());
        map.put("receiptId", receipt.getReceiptId());
        map.put("tenantId", receipt.getTenantId());
        map.put("orgCode", receipt.getOrgCode());
        map.put("orgName", receipt.getOrgName());
        appendWorkflowUsers(map, notice, workflowNode, candidateUsers);
        if (StringUtils.isNotBlank(activityId)) {
            map.put("activityId", activityId);
        }
        if (StringUtils.isNotBlank(comment)) {
            map.put("comment", comment);
        }
        log.debug("组装预警通报流程业务数据，bizType={}, bizKey={}, noticeId={}, activityId={}, tenantId={}",
            BIZ_TYPE, receipt.getReceiptId(), notice.getNoticeId(), activityId, receipt.getTenantId());
        return map;
    }

    /**
     * 组装流程变量，供流程网关、节点处理人表达式和后续业务回调使用。
     * <p>逻辑思路：
     * 1. 将通报类型、紧急程度、截止时间等页面业务字段放入变量，便于流程表达式判断；
     * 2. 将机构编码、机构类型放入变量，便于后续配置节点处理人或候选组；
     * 3. workflowNode 表示本次业务动作希望进入的业务节点；
     * 4. comment 用于记录反馈提交或审核意见。
     */
    private Map<String, Object> buildVariable(WarningNotice notice, WarningNoticeReceipt receipt,
                                              String workflowNode, String comment, List<OrgUserVo> candidateUsers) {
        Map<String, Object> map = new HashMap<>();
        map.put("bizType", BIZ_TYPE);
        map.put("noticeId", notice.getNoticeId());
        map.put("noticeNo", notice.getNoticeNo());
        map.put("noticeType", notice.getNoticeType());
        map.put("urgencyLevel", notice.getUrgencyLevel());
        map.put("receiptId", receipt.getReceiptId());
        map.put("tenantId", receipt.getTenantId());
        map.put("orgCode", receipt.getOrgCode());
        map.put("orgName", receipt.getOrgName());
        map.put("orgType", receipt.getOrgType());
        map.put("workflowNode", workflowNode);
        appendWorkflowUsers(map, notice, workflowNode, candidateUsers);
        if (notice.getDeadlineTime() != null) {
            map.put("deadlineTime", notice.getDeadlineTime().format(DATE_TIME_FORMATTER));
        }
        if (StringUtils.isNotBlank(comment)) {
            map.put("comment", comment);
        }
        log.debug("组装预警通报流程变量，receiptId={}, workflowNode={}, orgCode={}, tenantId={}",
            receipt.getReceiptId(), workflowNode, receipt.getOrgCode(), receipt.getTenantId());
        return map;
    }

    private void appendWorkflowUsers(Map<String, Object> map, WarningNotice notice, String workflowNode,
                                     List<OrgUserVo> candidateUsers) {
        List<OrgUserVo> auditUsers = buildAuditUsers(notice);
        appendCandidateUsers(map, auditUsers, "warningNoticeAuditUsers", "warningNoticeAuditNames", false);
        if (WORKFLOW_NODE_AUDIT.equals(workflowNode)) {
            appendCandidateUsers(map, candidateUsers == null || candidateUsers.isEmpty() ? auditUsers : candidateUsers,
                "warningNoticeAuditUsers", "warningNoticeAuditNames", true);
        } else if (WORKFLOW_NODE_PROCESS.equals(workflowNode)) {
            appendCandidateUsers(map, candidateUsers,
                "warningNoticeReceiverUsers", "warningNoticeReceiverNames", true);
        } else {
            appendCandidateUsers(map, candidateUsers,
                "warningNoticeCandidateUsers", "warningNoticeCandidateNames", true);
        }
    }

    private List<OrgUserVo> buildAuditUsers(WarningNotice notice) {
        if (notice == null || StringUtils.isBlank(notice.getCreatorNo())) {
            return new ArrayList<>();
        }
        OrgUserVo user = new OrgUserVo();
        user.setUserNo(notice.getCreatorNo());
        user.setUserName(notice.getCreatorName());
        return Collections.singletonList(user);
    }

    private void appendCandidateUsers(Map<String, Object> map, List<OrgUserVo> users,
                                      String userKey, String userNameKey, boolean includeGeneric) {
        if (users == null || users.isEmpty()) {
            return;
        }
        List<String> candidateUsers = new ArrayList<>();
        List<String> candidateUserNames = new ArrayList<>();
        for (OrgUserVo user : users) {
            if (user == null || StringUtils.isBlank(user.getUserNo())) {
                continue;
            }
            candidateUsers.add(user.getUserNo());
            if (StringUtils.isNotBlank(user.getUserName())) {
                candidateUserNames.add(user.getUserName());
            }
        }
        if (!candidateUsers.isEmpty()) {
            map.put(userKey, candidateUsers);
            map.put(userNameKey, candidateUserNames);
            if (includeGeneric) {
                map.put("candidateUsers", candidateUsers);
                map.put("candidateUserNames", candidateUserNames);
            }
        }
    }

    /**
     * 从流程实例中安全提取流程实例 ID，避免日志打印空对象异常。
     */
    private String processInstanceId(ProcessInstanceVO processInstanceVO) {
        return processInstanceVO == null ? null : processInstanceVO.getProcessInstanceId();
    }

    /**
     * 从流程实例中安全提取流程状态，避免日志打印空对象异常。
     */
    private String processStatus(ProcessInstanceVO processInstanceVO) {
        return processInstanceVO == null ? null : processInstanceVO.getStatus();
    }
}
