/**
 * 整体风险情况（行业关键指标明细表）的纯展示逻辑：查询条件、统计结果文字、悬停提示内容。
 * 统计值全部由后端 /techRisk/run/queryOverallRisk 按当前筛选范围重算（∑分子 ÷ ∑分母、求和、
 * 匹配计数、跨机构去重），这里只做格式化，不做任何聚合。
 */
import {
    toNumber,
    type AccessScope,
    type DetailInstitution,
    type DetailMode,
    type DetailOption,
} from "../institution-risk/detail-view";

export type OverallResultStatus = "SUCCESS" | "PARTIAL_SUCCESS" | "EMPTY" | "FAILED";

export interface OverallRiskMetric {
    modelMetricId: string;
    metricCode?: string;
    metricName: string;
    categoryName?: string;
    categorySortNo?: number;
    sortNo?: number;
    /** 统计值说明（指标主档“统计值说明”快照），显示在统计项名称下方。 */
    metricDesc?: string;
    calcDesc?: string;
    complianceRequirement?: string;
    displayUnit?: string;
    decimalScale?: number;
    aggregationType?: string;
    resultType?: string;
    resultValue?: number | string | null;
    numeratorValue?: number | string | null;
    denominatorValue?: number | string | null;
    resultStatus?: OverallResultStatus | string;
    errorMessage?: string;
    validCount?: number;
    emptyCount?: number;
    failedCount?: number;
    /** 单机构且结果类型为 BOOLEAN 时为“是 / 否”。 */
    flagValue?: string;
}

export interface OverallRisk {
    batchId: string;
    mode?: DetailMode;
    accessScope?: AccessScope;
    lockedCode?: string;
    regionCode?: string;
    institutionTypeId?: string;
    runObjectId?: string;
    selectedObject?: DetailInstitution;
    scopeObjectCount?: number;
    visibleObjectCount?: number;
    metricCategories: string[];
    institutionTypes: DetailOption[];
    regions: DetailOption[];
    institutions: DetailInstitution[];
    metrics: OverallRiskMetric[];
}

export interface OverallFilters {
    regionCode?: string;
    institutionTypeId?: string;
    runObjectId?: string;
}

export interface OverallRiskQuery extends OverallFilters {
    batchId: string;
}

export function emptyOverall(): OverallRisk {
    return {
        batchId: "",
        metricCategories: [],
        institutionTypes: [],
        regions: [],
        institutions: [],
        metrics: [],
    };
}

/**
 * 组装查询条件。统计大类只是前端过滤展示行，不影响统计口径，因此不上送；
 * 受限账号的辖区、机构由服务端锁定，前端照传也会被忽略。
 */
export function buildOverallQuery(batchId: string, filters: OverallFilters): OverallRiskQuery {
    return {
        batchId,
        regionCode: filters.regionCode || undefined,
        institutionTypeId: filters.institutionTypeId || undefined,
        runObjectId: filters.runObjectId || undefined,
    };
}

/** 按统计大类过滤展示行；后端已按统计大类排序号、指标排序号排好序。 */
export function filterByCategory(
    metrics: OverallRiskMetric[],
    category: string | undefined,
): OverallRiskMetric[] {
    return category ? metrics.filter((metric) => metric.categoryName === category) : metrics;
}

/** 表格行：统计大类与上一行相同时不重复显示，并标记分组起点画分隔线。 */
export function overallRows(
    metrics: OverallRiskMetric[],
): Array<OverallRiskMetric & { categoryStart: boolean }> {
    let previous: string | undefined;
    return metrics.map((metric) => {
        const categoryStart = metric.categoryName !== previous;
        previous = metric.categoryName;
        return { ...metric, categoryStart };
    });
}

/** 数值按指标精度格式化、千分位分隔；比例固定显示到精度位（如 25.0），计数去掉多余的 0。 */
export function formatResultNumber(
    value: number | string | null | undefined,
    decimalScale: number | undefined,
    unit = "",
): string | undefined {
    const number = toNumber(value ?? undefined);
    if (number === undefined) return undefined;
    const scale = Math.max(0, Math.min(4, decimalScale ?? (unit === "%" ? 1 : 2)));
    return number.toLocaleString("zh-CN", {
        minimumFractionDigits: unit === "%" ? scale : 0,
        maximumFractionDigits: scale,
    });
}

export type OverallResultView =
    | { kind: "value"; value: string; unit: string }
    | { kind: "flag"; text: string; yes: boolean }
    | { kind: "missing"; text: string; failed: boolean };

/** 单机构空值的简短原因：非关基“不适用”、没有重要数据“不涉及”、没报年报“未填报”。 */
export function emptyReasonLabel(message: string | undefined): string {
    const text = message || "";
    if (text.includes("不适用")) return "不适用";
    if (text.includes("不涉及")) return "不涉及";
    if (text.includes("未填报") || text.includes("未报送")) return "未填报";
    return "—";
}

/**
 * 把一行统计结果换算成“统计结果”列的显示内容（决策 B3、B5）：
 * 范围内没有有效数据、分母为 0 显示“—”；单机构空值显示本机构的原因；取数失败标红。
 */
export function overallResultView(metric: OverallRiskMetric, mode: DetailMode): OverallResultView {
    const status = metric.resultStatus || "";
    if (status === "FAILED") return { kind: "missing", text: "取数失败", failed: true };
    if (status === "EMPTY")
        return {
            kind: "missing",
            text: mode === "SINGLE" && metric.metricCode !== "OV_CI_ASSESSED_ORG_RATIO"
                ? emptyReasonLabel(metric.errorMessage) : "—",
            failed: false,
        };
    if (mode === "SINGLE" && metric.flagValue)
        return { kind: "flag", text: metric.flagValue, yes: metric.flagValue === "是" };
    const unit = metric.displayUnit || "";
    const value = formatResultNumber(metric.resultValue, metric.decimalScale, unit);
    if (value === undefined) return { kind: "missing", text: "—", failed: false };
    return { kind: "value", value, unit };
}

export interface OverallTooltip {
    title: string;
    subtitle: string;
    lines: Array<{ label: string; value: string; neutral?: boolean }>;
    reason?: string;
    calcDesc?: string;
    compliance?: string;
}

const isRatio = (metric: OverallRiskMetric) => metric.aggregationType === "RATIO";

/** 悬停提示：样本数、比例的分子分母、空值 / 失败原因、计算方式、合规要求（决策 B18）。 */
export function overallTooltip(metric: OverallRiskMetric, mode: DetailMode): OverallTooltip {
    const lines: OverallTooltip["lines"] = [];
    if (isRatio(metric)) {
        const numerator = formatResultNumber(metric.numeratorValue, 2);
        const denominator = formatResultNumber(metric.denominatorValue, 2);
        if (numerator !== undefined) lines.push({ label: "分子合计", value: numerator });
        if (denominator !== undefined) lines.push({ label: "分母合计", value: denominator });
    }
    if (mode === "MULTI") {
        lines.push({ label: "有效样本", value: `${metric.validCount ?? 0} 家` });
        if (metric.emptyCount)
            lines.push({
                label: "空值 / 不适用 / 未填报",
                value: `${metric.emptyCount} 家`,
                neutral: true,
            });
        if (metric.failedCount)
            lines.push({ label: "取数失败", value: `${metric.failedCount} 家`, neutral: true });
    }
    const status = metric.resultStatus || "";
    const reason =
        status === "EMPTY" || status === "FAILED" || status === "PARTIAL_SUCCESS" ||
        (metric.resultValue == null && metric.errorMessage)
            ? metric.errorMessage?.trim() || undefined
            : undefined;
    return {
        title: metric.metricName,
        subtitle: mode === "SINGLE" ? "本机构统计结果" : "当前筛选范围汇总",
        lines,
        reason,
        calcDesc: metric.calcDesc?.trim() || undefined,
        compliance: metric.complianceRequirement?.trim() || undefined,
    };
}

/** 结果区标题右侧的范围文字：机构类型 / 证监局，或选中的机构。 */
export function overallScopeText(
    detail: Pick<OverallRisk, "mode" | "selectedObject" | "regionCode" | "regions">,
    typeName: string | undefined,
): string {
    if (detail.mode === "SINGLE") return detail.selectedObject?.objectName || "—";
    const regionName = detail.regions.find((region) => region.id === detail.regionCode)?.name;
    return [typeName, regionName].filter(Boolean).join(" / ") || "全部机构";
}
