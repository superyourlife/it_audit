package com.szkingdom.module.dataReport.dao;


import com.szkingdom.module.dataReport.dto.IndicatorQueryDTO;
import com.szkingdom.module.dataReport.vo.response.IndicatorInfoVo;
import com.szkingdom.module.dataReport.vo.response.IndicatorQueryVo;
import com.szkingdom.module.dataReport.vo.response.ReportFormVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface IndicatorDao {
    /** 通知保存的共同目录锁，覆盖定期和变更有效单元，按固定编码顺序锁定。 */
    List<String> selectNoticeFormCodesForUpdate();

    /**
     * 定期通知保存事务的共同锁；固定顺序锁定普通定期二级、106/110一级整表及301特殊入口。
     * 仅用于写事务，防止首次下发时无通知行可锁而绕过占用检查。
     */
    List<String> selectPeriodicNoticeFormCodesForUpdate();

    List<String> selectExistingIndicatorCodes(@Param("indicatorCodes") List<String> indicatorCodes);

    /** 按层级、频率直接查询TSGZ_INDICATOR，不维护固定一级/二级编码或名称清单。 */
    List<IndicatorQueryVo> query(IndicatorQueryDTO request);

    /**
     * 历史列表有效表单目录：普通二级与106/109/110一级整表，不包含整表内部章节。
     * 子级归属读取PARENT_CODE，新增/删除二级随目录生效，不按编码前缀推断。
     * 与通知保存共用有效处理单元筛选规则；不改变通用定义树查询或快照存储契约。
     */
    List<IndicatorQueryVo> selectHistoryForms(@Param("updateFrequency") String updateFrequency);

    List<ReportFormVo> selectFormInfoByCodes(@Param("indicatorCodes")List<String> indicatorCodes);

    List<IndicatorInfoVo> selectIndicator(@Param("request")IndicatorQueryDTO request);

    String getUpdateFrequency(@Param("indicatorCode")String indicatorCode);
}
