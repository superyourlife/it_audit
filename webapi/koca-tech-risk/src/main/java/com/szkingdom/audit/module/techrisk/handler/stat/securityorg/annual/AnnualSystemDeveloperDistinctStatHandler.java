package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.annual;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgAnnualStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 重要信息系统开发商：按开发商统一社会信用代码跨机构去重计数（§8 X；整体风险情况 19 号）。
 *
 * <p>机构级返回本机构去重后的开发商集合（DISTINCT_SET），模型里配 UNION_DISTINCT 聚合后，
 * 分类和全部机构的结果是范围内信用代码合并去重后的数量，同一开发商服务多家机构只算一次。
 * 以前用“引用评分指标 + DISTINCT_COUNT”，按机构去重后再累加，同一开发商会被重复计数。</p>
 *
 * <p>仅使用有效信用代码，缺码记录不参与去重。</p>
 */
@Component("annualSystemDeveloperDistinctStatHandler")
public class AnnualSystemDeveloperDistinctStatHandler
    extends AbstractSecurityOrgAnnualStatMetricHandler {

    /** 重要信息系统开发商统一社会信用代码字段。 */
    static final String CREDIT_CODE = "1060110";

    /** 表示“没有开发商”的占位值。 */
    private static final Set<String> PLACEHOLDERS = Set.of("无", "暂无");

    /** 一个字段里填多个开发商时的分隔符。 */
    private static final Pattern SEPARATOR = Pattern.compile("[,，、;；]");

    /** 名称内部的空白（含全角空格）。 */
    private static final Pattern WHITESPACE = Pattern.compile("[\\s\\u3000]+");

    /** 创建开发商去重统计处理器。 */
    public AnnualSystemDeveloperDistinctStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "重要信息系统开发商（按统一社会信用代码跨机构去重，聚合方式选“跨机构去重计数”）";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 65;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.DISTINCT_SET;
    }

    /** {@inheritDoc} */
    @Override
    protected List<String> sourceCodes() {
        return List.of(CREDIT_CODE);
    }

    /** {@inheritDoc} */
    @Override
    protected TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows,
        TechRiskStatMetricLoadContext context) {
        Set<String> developers = new LinkedHashSet<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row
            : TechRiskSecurityOrgStatHandlerUtils.nonBlank(rows, CREDIT_CODE)) {
            developers.addAll(split(row.getIndicatorValue()));
        }
        if (developers.isEmpty()) {
            return TechRiskSecurityOrgStatHandlerUtils.failed(objectId, metric.getMetricCode(),
                TechRiskRunStat.STATUS_EMPTY, "未填报有效的开发商统一社会信用代码");
        }
        // 第二步：机构值为本机构去重数量，集合交给统计引擎做跨机构合并去重。
        TechRiskStatMeasure measure = TechRiskSecurityOrgStatHandlerUtils.number(objectId,
            metric.getMetricCode(), Integer.toString(developers.size()),
            BigDecimal.valueOf(developers.size()));
        measure.setDistinctValues(new ArrayList<>(developers));
        return measure;
    }

    /** 拆分多值并规范写法；信用代码统一大写；排除“无”“暂无”。 */
    private static List<String> split(String value) {
        List<String> result = new ArrayList<>();
        Arrays.stream(SEPARATOR.split(value)).map(AnnualSystemDeveloperDistinctStatHandler::normalize)
            .map(item -> item.toUpperCase(Locale.ROOT))
            .filter(item -> !item.isEmpty() && !PLACEHOLDERS.contains(item))
            .forEach(result::add);
        return result;
    }

    /** 去掉全部空白，全角括号统一为半角。 */
    static String normalize(String name) {
        if (name == null) {
            return "";
        }
        return WHITESPACE.matcher(name).replaceAll("").replace('（', '(').replace('）', ')');
    }
}
