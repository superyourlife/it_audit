package com.szkingdom.module.warningnotice.service;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import com.szkingdom.module.warningnotice.vo.request.*;
import com.szkingdom.module.warningnotice.vo.response.*;

import java.util.List;

public interface WarningNoticeService {

    /**
     * 查询监管端通报列表。
     * <p>逻辑思路：
     * 1. 按当前登录上下文补齐 tenantId；
     * 2. 将页面关键字转换为 SQL like 参数；
     * 3. 通过 MyBatis 分页查询通报主表，并聚合接收机构、反馈、待审核、逾期等统计字段。
     * <p>该方法只读数据，不改变通报、接收明细或流程状态。
     */
    List<NoticeListVo> queryRegulatorPage(NoticePageRequest request);

    /**
     * 查询监管端通报列表统计。
     * <p>统计条件与列表查询一致，按当前登录用户创建的数据聚合，不受分页大小影响。
     */
    NoticeSummaryVo queryRegulatorSummary(NoticePageRequest request);

    /**
     * 保存监管端通报草稿。
     * <p>逻辑思路：
     * 1. 新增时生成通报主键和通报编号，编辑时沿用原通报编号；
     * 2. 保存通报主信息，状态固定为 DRAFT；
     * 3. 重建通报附件关系；
     * 4. 重建草稿已选机构接收明细，用于编辑页回显。
     * <p>草稿接收明细不启动 workflow 流程实例。
     */
    String saveDraft(NoticeSaveRequest request);

    /**
     * 发布监管端通报。
     * <p>逻辑思路：
     * 1. 保存或更新通报主信息，状态置为 FEEDBACKING；
     * 2. 清理该通报历史接收明细，避免编辑后目标机构残留；
     * 3. 按目标机构逐条生成 TB_IT_AUDIT_WN_RECEIPT 接收明细；
     * 4. 每条接收明细使用 receiptId 作为 workflow bizKey 启动独立流程实例；
     * 5. 将流程实例 ID 回写到对应接收明细。
     */
    NoticePublishResultVo publish(NoticeSaveRequest request);

    /**
     * 查询监管端通报详情。
     * <p>逻辑思路：
     * 1. 查询通报主信息和通报附件；
     * 2. 查询该通报下所有机构接收明细；
     * 3. 查询机构反馈和最新审核记录；
     * 4. 如已有反馈，返回首条反馈的附件用于页面展示。
     * <p>该方法只读数据，不标记已读。
     */
    NoticeDetailVo detail(String noticeId);

    /**
     * 删除未发布草稿。
     * <p>逻辑思路：
     * 1. 删除草稿通报附件；
     * 2. 删除可能残留的接收明细；
     * 3. 仅删除状态仍为 DRAFT 的通报主记录。
     * <p>已发布通报不会被该方法删除。
     */
    void deleteDraft(String noticeId);

    /**
     * 记录催办数据。
     * <p>逻辑思路：
     * 1. 前端传 receiptIds 时按接收明细逐条催办；
     * 2. 未传 receiptIds 但传 noticeId 时，查询该通报下未审核通过的接收明细并催办；
     * 3. 催办只累加 urge_count 并更新 last_urge_time。
     * <p>当前约定不触发 MQ、邮件或短信。
     */
    void urge(UrgeRequest request);

    /**
     * 查询监管端反馈审核列表。
     * <p>逻辑思路：
     * 1. 按当前 tenantId 和页面筛选条件组装查询参数；
     * 2. 只查询机构已提交的反馈；
     * 3. 关联通报、接收明细和最新审核记录，供监管端审核页展示。
     */
    List<AuditListVo> queryAuditPage(AuditPageRequest request);

    /**
     * 提交监管审核结论。
     * <p>逻辑思路：
     * 1. 根据 feedbackId 查询反馈、接收明细和通报主信息；
     * 2. 保存审核记录并同步反馈、接收明细审核状态；
     * 3. 审核通过时调用 workflow completeTask，接收明细流转到 END；
     * 4. 审核退回时调用 workflow rollback，接收明细回到 PROCESS；
     * 5. 通过后如果所有机构均完成，则通报主表状态置为 COMPLETED。
     */
    void submitAudit(AuditSubmitRequest request);

    /**
     * 查询当前用户维护的机构分组列表。
     * <p>逻辑思路：
     * 1. 本模块直接查询 TSGZ_ORG_TAG_REL，按 org_tag 聚合出标签列表；
     * 2. 按标签关键字、标签等条件过滤；
     * 3. 返回标签信息、机构数量和机构类型构成，不展开机构明细。
     */
    PageListResult<GroupListVo> queryGroupPage(GroupPageRequest request);

    /**
     * 保存机构分组及分组下的机构明细。
     * <p>逻辑思路：
     * 1. 标签必填，groupId 沿用接口字段，实际取值为 org_tag；
     * 2. 机构主数据仍保存在 koca_org_info_base；
     * 3. 先物理删除旧的标签关系，再按请求机构列表重建 TSGZ_ORG_TAG_REL。
     */
    String saveGroup(GroupSaveRequest request);

    /**
     * 查询机构分组详情和机构明细。
     * <p>逻辑思路：
     * 1. 按 groupId/org_tag 查询标签聚合信息；
     * 2. 查询 TSGZ_ORG_TAG_REL 中该标签下的机构明细；
     * 3. 组装为页面编辑弹窗需要的数据结构。
     */
    GroupDetailVo groupDetail(String groupId);

    /**
     * 删除当前用户拥有的机构分组。
     * <p>逻辑思路：
     * 1. 物理删除该 org_tag 下的机构标签关系；
     * 2. 不删除 koca_org_info_base 机构主数据；
     * 3. 该操作不影响已发布通报和接收明细。
     */
    void deleteGroup(String groupId);

    /**
     * 查询机构端当前机构收到的通报列表。
     * <p>逻辑思路：
     * 1. 优先使用请求 orgCode，未传时从当前登录上下文解析；
     * 2. 只查询该机构对应的接收明细；
     * 3. 关联通报主表和最新反馈，用于“我的通报”列表展示。
     */
    List<ReceiptListVo> queryInstitutionPage(FeedbackPageRequest request);

    /**
     * 查询机构端通报详情，并标记机构接收明细为已读。
     * <p>逻辑思路：
     * 1. 解析当前机构编码；
     * 2. 按 receiptId + orgCode 查询接收明细，确保机构只能查看自己的数据；
     * 3. 命中后将接收明细 read_status 标记为 READ；
     * 4. 返回通报、附件、接收明细、反馈历史和反馈附件。
     */
    NoticeDetailVo institutionDetail(String receiptId, String orgCode);

    /**
     * 保存机构反馈草稿。
     * <p>逻辑思路：
     * 1. 校验 receiptId 存在且属于当前机构；
     * 2. 新建或更新最近一次反馈记录；
     * 3. 保存反馈内容和附件，submit_status 为 DRAFT；
     * 4. 不调用 workflow，接收明细仍停留在机构处理节点。
     */
    String saveFeedbackDraft(FeedbackSaveRequest request);

    /**
     * 提交机构反馈并推进流程至监管审核。
     * <p>逻辑思路：
     * 1. 校验 receiptId 存在且属于当前机构；
     * 2. 保存反馈内容和附件，submit_status 为 SUBMITTED，audit_status 为 AUDITING；
     * 3. 调用 workflow completeTask 推进该机构流程；
     * 4. 接收明细 workflow_node 更新为 AUDIT，等待监管审核。
     */
    String submitFeedback(FeedbackSaveRequest request);

    /**
     * 查询机构端反馈历史和审核结果。
     * <p>逻辑思路：
     * 1. 解析当前机构编码；
     * 2. 复用反馈审核列表查询，但追加 orgCode 限制；
     * 3. 返回该机构已提交反馈及其最新审核结论。
     */
    List<AuditListVo> queryFeedbackHistory(AuditPageRequest request);

    /**
     * 搜索可下发机构，供通报发布和机构分组维护使用。
     * <p>逻辑思路：
     * 1. 本模块直接查询 koca_org_info_base；
     * 2. 关键字同时匹配机构名称和机构编码；
     * 3. 默认只取前 20 条，避免选择器首次加载数据过多。
     */
    List<WarningNoticeOrg> searchOrg(OrgSearchRequest request);
}
