package com.szkingdom.module.dataReport.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.model.AnnualIndicatorReportRecord;
import com.szkingdom.module.dataReport.model.IndicatorData;
import com.szkingdom.module.dataReport.model.RealtimeIndicatorReportRecord;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.vo.request.*;
import com.szkingdom.module.dataReport.vo.response.*;

import java.util.List;
import java.util.Map;

public interface IndicatorDataService {


    /**
     * @description: 查询所有的机构列表
     * @author: wenyiwu
     * @date: 2026/7/9 13:59
     */

    List<OrgBasicInfoVo> getAllOrg();

    OrgBasicInfoDTO getOwnerOrg(String orgCode);

    /**
     * @param userNo 用户编号
     * @description: 查询指定用户的机构代码，如果参数为空查询登录用户的机构代码
     * @author: wenyiwu
     * @date: 2026/7/13 14:37
     */

    String getOrgCodeByUserNo(String userNo);

    Map<String, List<DictItemInfo>> getDictByCategoryCode(DictVo query);

    /**
     * @param dto          DTO对象
     * @param orgCode      机构代码
     * @param reportYear   报送年度
     * @param reportPeriod 报送期间
     * @param parentId     父级数据ID
     * @return 指标数据列表
     * @description: 将带有@IndicatorCode注解的DTO对象转换为指标数据列表
     */
    List<IndicatorData> toIndicatorDataList(Object dto,
                                            String orgCode,
                                            String reportYear,
                                            String reportPeriod,
                                            String parentId);

    List<IndicatorData> convertFormDataToIndicatorData(String categoryCode,
                                                       JsonNode data,
                                                       String orgCode,
                                                       String reportYear,
                                                       String reportPeriod);

    List<IndicatorData> toIndicatorDataList(RealtimeIndicatorReportRecord record);

    List<IndicatorData> toIndicatorDataList(AnnualIndicatorReportRecord record,
                                            List<String> formCodeList);




    String getCritical();





    List<ReportYearVo> getReportYear();

    List<ReportListVo> selectReportList(ReportListQuery query);

    List<String> getCsrcRegionName();

    /**
     * 获取当前登录证监局用户所属辖区。
     *
     * @return 证监局用户的 idIssAgcy，例如“上海”“北京”；非证监局用户返回空
     */
    String getCurrentUserRegionQuery();

    IndicatorCardVo getIndicatorCard(String noticeId);

    List<RegulatorReportListVo> getRegulatorReportList(RegulatorReportListQuery query);

    DocUtil.DownloadFile downloadRegulatorReportList(RegulatorReportListQuery query);

    List<DictItemInfo> getOrgTypeDict();



    String regulatorBatchAudit(RegulatorAuditRequest request);

    String regulatorBatchUrge(List<RegulatorAuditOrgRequest> request);

    String regulatorBatchSeal(RegulatorAuditOrgRequest request);


    List<String> regulatorGetReportYear();



    void synchronizeAnnualData(List<RegulatorAuditOrgRequest> noticeAuditList);


    List<RegulatorAuditOrgRequest> getVersionByNoticeId(String noticeId);

    String getDataTypeByName(String dataName);
}
