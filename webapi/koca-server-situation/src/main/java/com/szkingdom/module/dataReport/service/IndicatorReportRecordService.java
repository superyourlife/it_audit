package com.szkingdom.module.dataReport.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.vo.request.*;
import com.szkingdom.module.dataReport.vo.response.IndicatorInfoVo;
import com.szkingdom.module.dataReport.vo.response.ReportFormVo;
import com.szkingdom.module.dataReport.vo.response.ReportVersionVo;

import java.util.List;

/**
 * @author wenyiwu
 * @description: 指标报送记录服务层
 */
public interface IndicatorReportRecordService {
    /**
     * 每次保存单个表单，但是对所有表单打快照
     *
     * @param vo 表单数据
     * @return 返回值
     */
    String save(SaveVo vo) throws JsonProcessingException;

    /**
     * 查询可报送的版本列表，默认有一条 noticeId 为空，标题为“实时更新”的数据，并排在首位
     *
     * @return List<ReportVersionVo>
     */
    List<ReportVersionVo> getReportVersionList(String queryType);

    /**
     * 根据选择的 noticeId 判断表单是否只读
     * noticeId 为空说明是实时更新的表单
     *
     * @param query 选择的通知id
     * @return List<ReportFormVo>
     */
    List<ReportFormVo> getReportFormList(ReportFormQuery query);

    /**
     * 填报时回显/查询详情时的表单数据
     *
     * @param query 指标数据查询参数
     * @return 单个表单数据
     * @throws Exception 异常提示
     */
    JsonNode selectByCategoryCode(FormDataQuery query) throws Exception;

    /**
     * 下载填报记录表单数据。
     *
     * @param query 下载查询参数
     * @return XLSX 下载文件
     * @throws Exception 下载文件生成失败时抛出异常
     */
    DocUtil.DownloadFile downloadFormData(DownloadFormDataQuery query) throws Exception;

    /**
     * 根据报送任务类型和通知下发的表单选择填报模板。
     *
     * @param query 模板下载参数，通知 ID 和任务类型均可为空
     * @return 单个 XLSX 模板或包含两份模板的 ZIP 文件
     */
    DocUtil.DownloadFile downloadReportTemplate(DownloadReportTemplateQuery query);

    List<String> getReportData(RecordDataQuery query);

    /**
     * 查询指定机构全部表单的最新指标数据。
     *
     * @param request 机构查询参数，orgCode 为空时使用当前登录用户机构，year 为空时不限年份
     * @return 最新指标数据列表
     */
    List<IndicatorInfoVo> getLatestIndicatorData(OwnerOrgRequest request);


    /**
     * 判断指定机构实时更新表单是否需要新建任务。
     *
     * @param orgCode 机构代码
     * @return 最后一条审批状态为空或已通过时返回 true，否则返回 false
     */
    boolean needCreateRealtimeTask(String orgCode);

    String orgSubmit(OrgSubmitVo vo);
}
