package com.szkingdom.module.dataReport.controller;

import com.szkingdom.module.dataReport.service.impl.ReportImportService;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.MapResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.service.IndicatorReportRecordService;
import com.szkingdom.module.dataReport.service.RegionCodeService;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.vo.request.*;
import com.szkingdom.module.dataReport.vo.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.szkingdom.module.dataReport.transport.FillPayload;
import com.szkingdom.module.dataReport.transport.FillTransport;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.categoryName;

@RestController
@RequestMapping("/api/data-report/data")
@Tag(name = "指标数据接口", description = "查询、保存指标数据接口")
public class IndicatorDataController {

    @Autowired
    private IndicatorDataService indicatorDataService;

    @Autowired
    private RegionCodeService regionCodeService;

    @Autowired
    private IndicatorReportRecordService indicatorReportRecordService;


    @Autowired
    private FillTransport fillTransport;

    @Autowired
    private ReportImportService reportImportService;

    @GetMapping("/transportPolicy")
    public Result<FillTransport.Policy> transportPolicy(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return new Result<>(fillTransport.policy());
    }

    public record DataNameQuery(String dataName) {}

    @FillPayload
    @PostMapping("/getDataTypeByName")
    public Result<String> lookupDataType(@RequestBody DataNameQuery query) {
        return new Result<>(indicatorDataService.getDataTypeByName(query.dataName()));
    }

    @GetMapping("/getCritical")
    @Operation(summary = "01-查询当前用户的机构是否为关基单位")
    @ApiOperationSupport(order = 1)
    public Result<String> getCritical() {
        return new Result<>(indicatorDataService.getCritical());
    }

    @GetMapping("/getReportYear")
    @Operation(summary = "02-机构端查询报送年度")
    @ApiOperationSupport(order = 2)
    public ListResult<ReportYearVo> getReportYear() {
        return new ListResult<>(indicatorDataService.getReportYear());
    }

    @GetMapping("/getAllOrg")
    @Operation(summary = "03-查询所有机构列表")
    @ApiOperationSupport(order = 3)
    public ListResult<OrgBasicInfoVo> getAllOrg() {
        return new ListResult<>(indicatorDataService.getAllOrg());
    }

    @FillPayload
    @PostMapping("/getOwnerOrg")
    @Operation(summary = "04-查询当前登录用户的机构信息")
    @ApiOperationSupport(order = 4)
    public Result<OrgBasicInfoDTO> getOwnerOrg(@RequestBody OwnerOrgRequest request) {
        return new Result<>(indicatorDataService.getOwnerOrg(request.getOrgCode()));
    }

    @GetMapping("/getRegionTree")
    @Operation(summary = "05-查询省市层级树")
    @ApiOperationSupport(order = 5)
    public ListResult<RegionTreeVo> getRegionTree() {
        return new ListResult<>(regionCodeService.getRegionTree());
    }

    @PostMapping("/getDictByCategoryCode")
    @Operation(summary = "06-查询一级分类需要的字典项")
    @ApiOperationSupport(order = 6)
    public MapResult<String, List<DictItemInfo>> getDictByCategoryCode(@Validated @RequestBody DictVo query) {
        return new MapResult<>(indicatorDataService.getDictByCategoryCode(query));
    }


    @FillPayload
    @PostMapping("/getReportData")
    @Operation(summary = "07-查询关联的指标数据")
    @ApiOperationSupport(order = 7)
    public ListResult<String> getReportData(@Validated @RequestBody RecordDataQuery query) {
        return new ListResult<>(indicatorReportRecordService.getReportData(query));
    }


    @FillPayload
    @PostMapping("/save")
    @Operation(summary = "09-保存填报数据")
    @ApiOperationSupport(order = 9)
    public Result<String> save(@Validated @RequestBody SaveVo vo) throws Exception {
        return new Result<>(indicatorReportRecordService.save(vo));
    }


    @FillPayload
    @PostMapping(value = "/selectByCategoryCode", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "10-查询填报数据")
    @ApiOperationSupport(order = 10)
    public Result<Object> selectByCategoryCode(@Validated @RequestBody FormDataQuery query) throws Exception {
        return new Result<>(indicatorReportRecordService.selectByCategoryCode(query));
    }


    @PostMapping("/selectReportList")
    @Operation(summary = "11-历史更新记录列表查询")
    @ApiOperationSupport(order = 11)
    public PageListResult<ReportListVo> selectReportList(@RequestBody ReportListQuery query) {
        String orgCode = indicatorDataService.getOrgCodeByUserNo(null);
        query.setOrgCode(orgCode);
        return new PageListResult<>(indicatorDataService.selectReportList(query));
    }


    @GetMapping("/getCsrcRegionName")
    @Operation(summary = "12-监管端-查询证监局名称")
    @ApiOperationSupport(order = 12)
    public ListResult<String> getCsrcRegionName() {
        return new ListResult<>(indicatorDataService.getCsrcRegionName());
    }


    @GetMapping("/getOrgTypeDict")
    @Operation(summary = "13-监管端-查询机构类型字典值")
    @ApiOperationSupport(order = 13)
    public ListResult<DictItemInfo> getOrgTypeDict() {
        return new ListResult<>(indicatorDataService.getOrgTypeDict());
    }

    @GetMapping("/getIndicatorCard")
    @Operation(summary = "14-监管端-指标卡查询")
    @ApiOperationSupport(order = 14)
    public Result<IndicatorCardVo> getIndicatorCard() {
        return new Result<>(indicatorDataService.getIndicatorCard(null));
    }

    @PostMapping("/getRegulatorReportList")
    @Operation(summary = "15-监管端-列表查询")
    @ApiOperationSupport(order = 15)
    public PageListResult<RegulatorReportListVo> getRegulatorReportList(@RequestBody RegulatorReportListQuery query) {
        return new PageListResult<>(indicatorDataService.getRegulatorReportList(query));
    }

    @PostMapping("/orgSubmit")
    @Operation(summary = "16-机构端-提交审核")
    @ApiOperationSupport(order = 16)
    public Result<String> orgSubmit(@Validated @RequestBody OrgSubmitVo vo) {
        return new Result<>(indicatorReportRecordService.orgSubmit(vo));
    }

    @PostMapping("/regulatorBatchAudit")
    @Operation(summary = "17-监管端-批量审核")
    @ApiOperationSupport(order = 17)
    public Result<String> regulatorBatchAudit(@Validated @RequestBody RegulatorAuditRequest request) {
        return new Result<>(indicatorDataService.regulatorBatchAudit(request));
    }

    @PostMapping("/regulatorBatchUrge")
    @Operation(summary = "18-监管端-批量催办")
    @ApiOperationSupport(order = 18)
    public Result<String> regulatorBatchUrge(@Validated @RequestBody List<RegulatorAuditOrgRequest> request) {
        return new Result<>(indicatorDataService.regulatorBatchUrge(request));
    }

    @PostMapping("/regulatorBatchSeal")
    @Operation(summary = "19-监管端-批量封版")
    @ApiOperationSupport(order = 19)
    public Result<String> regulatorBatchSeal(@Validated @RequestBody RegulatorAuditOrgRequest request) {
        return new Result<>(indicatorDataService.regulatorBatchSeal(request));
    }


    @GetMapping("/regulatorGetReportYear")
    @Operation(summary = "21-监管端查询报送年度下拉框")
    @ApiOperationSupport(order = 21)
    public ListResult<String> regulatorGetReportYear() {
        return new ListResult<>(indicatorDataService.regulatorGetReportYear());
    }


    @PostMapping("/getCardByYear/{noticeId}")
    @Operation(summary = "24-监管端-封板时查询指标卡")
    @ApiOperationSupport(order = 24)
    public Result<IndicatorCardVo> getCardByYear(@Parameter(description = "通知ID", required = true) @PathVariable("noticeId") String noticeId) {
        return new Result<>(indicatorDataService.getIndicatorCard(noticeId));
    }

    @PostMapping("/downloadRegulatorReportList")
    @Operation(summary = "25-监管端下载列表数据")
    @ApiOperationSupport(order = 25)
    public ResponseEntity<byte[]> downloadRegulatorReportList(@RequestBody RegulatorReportListQuery query) {
        return DocUtil.buildDownloadResponse(indicatorDataService.downloadRegulatorReportList(query));
    }


    @GetMapping("/getReportVersionList/{queryType}")
    @Operation(summary = "27-机构端-查询可报送版本列表")
    @ApiOperationSupport(order = 27)
    public ListResult<ReportVersionVo> getReportVersionList(@Parameter(required = true,
            description = "查询类型：edit-可报送的版本列表，all-所有的版本列表，fb-查看所有可封板的任务")
                                                            @PathVariable("queryType") String queryType) {
        return new ListResult<>(indicatorReportRecordService.getReportVersionList(queryType));
    }


    @PostMapping("/getReportFormList")
    @Operation(summary = "28-机构端-通过版本查询表单是否只读")
    @ApiOperationSupport(order = 28)
    public ListResult<ReportFormVo> getReportFormList(@RequestBody ReportFormQuery query) {
        return new ListResult<>(indicatorReportRecordService.getReportFormList(query));
    }


    @PostMapping("/downloadReportRecord")
    @Operation(summary = "29-下载填报详情")
    @ApiOperationSupport(order = 29)
    public ResponseEntity<byte[]> downloadReportRecord(@Validated @RequestBody DownloadFormDataQuery query) throws Exception {
        return DocUtil.buildDownloadResponse(indicatorReportRecordService.downloadFormData(query));
    }

    @GetMapping("/getDataTypeByName/{dataName}")
    @Operation(summary = "30-通过数据名称查询数据分类")
    @ApiOperationSupport(order = 30)
    public Result<String> getDataTypeByName(@Parameter(required = true, description = "数据名称-字典名称")
                                            @PathVariable(value = "dataName") String dataName) {
        if (fillTransport.policy().enabled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "数据名称查询需要使用密文 POST");
        }
        return new Result<>(indicatorDataService.getDataTypeByName(dataName));
    }


    @FillPayload
    @PostMapping("/getLatestIndicatorData")
    @Operation(summary = "31-查询最新指标数据")
    @ApiOperationSupport(order = 31)
    public ListResult<IndicatorInfoVo> getLatestIndicatorData(@RequestBody(required = false) OwnerOrgRequest request) {
        return new ListResult<>(indicatorReportRecordService.getLatestIndicatorData(request));
    }


    @GetMapping("/needCreateRealtimeTask")
    @Operation(summary = "32-判断实时更新表单是否需要新建任务")
    @ApiOperationSupport(order = 32)
    public Result<Boolean> needCreateRealtimeTask() {
        OrgBasicInfoDTO ownerOrg = indicatorDataService.getOwnerOrg(null);
        String userOrgCode = ownerOrg.getOrgCode();
        return new Result<>(indicatorReportRecordService.needCreateRealtimeTask(userOrgCode));
    }

    /** 接收单个工作簿及报送任务参数，返回校验结果和表单级覆盖预览。 */
    @PostMapping(value = "/import/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Excel导入预检")
    public Result<ReportImportPreview> validateImport(@RequestParam(value = "file", required = false) List<MultipartFile> files,
            @RequestParam(required = false) String noticeId, @RequestParam(required = false) String versionType,
            @RequestParam(required = false) String title, @RequestParam(required = false) String reportYear)
            throws JsonProcessingException {
        MultipartFile file = files != null && files.size() == 1 ? files.get(0) : null;
        ReportImportPreview preview = reportImportService.validate(file, noticeId, versionType, title, reportYear);
        var formImpacts = preview.getImpacts().stream()
                .filter(impact -> "REPLACE".equals(impact.type()) || "CLEAR".equals(impact.type()))
                .map(impact -> new ReportImportPreview.Impact(
                        impact.categoryCode(), categoryName(impact.categoryCode()), impact.type(), null))
                .distinct()
                .toList();
        preview.getImpacts().clear();
        preview.getImpacts().addAll(formImpacts);
        return new Result<>(preview);
    }

    /** 按批次确认写入草稿，返回实际任务 ID 和草稿版本。 */
    @PostMapping("/import/confirm")
    @Operation(summary = "确认Excel导入")
    public Result<ReportImportPreview.Draft> confirmImport(@RequestBody ImportConfirmation request)
            throws JsonProcessingException {
        return new Result<>(reportImportService.confirm(request.importId()));
    }

    /** 确认导入请求，仅携带预检生成的批次 ID。 */
    public record ImportConfirmation(String importId) {}

    /**
     * 下载科技资产底数填报模板，按文件格式设置下载响应头。
     *
     * @param query 包含通知 ID 和报送任务类型的请求对象
     * @return XLSX 或 ZIP 附件响应
     */
    @PostMapping("/downloadReportTemplate")
    @Operation(summary = "33-下载科技资产底数填报模板")
    @ApiOperationSupport(order = 33)
    public ResponseEntity<byte[]> downloadReportTemplate(@RequestBody DownloadReportTemplateQuery query) {
        DocUtil.DownloadFile file = indicatorReportRecordService.downloadReportTemplate(query);
        return file.getFileName().endsWith(".zip")
                ? DocUtil.buildZipDownloadResponse(file)
                : DocUtil.buildDownloadResponse(file);
    }

}
