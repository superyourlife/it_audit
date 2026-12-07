/**
 * 机构风险详情页的纯展示逻辑：查询条件、结果条数据、悬停提示内容。
 * 统计量全部由后端 /techRisk/run/queryInstitutionRiskDetail 计算，这里只做格式化和布局换算。
 */

export type DetailMode = "SINGLE" | "MULTI";
export type AccessScope = "ALL" | "REGION" | "ORG";
export type ResultType = "NUMBER" | "BOOLEAN" | "ENUM" | "NUMBER_BINNED";
export type CellStatus = "VALID" | "EMPTY" | "FAILED";

export interface DetailOption {
    id: string;
    name: string;
    parentId?: string;
}

export interface DetailInstitution {
    runObjectId: string;
    objectId?: string;
    objectCode?: string;
    objectName: string;
    institutionTypeId?: string;
    institutionTypeName?: string;
    regionCode?: string;
    regionName?: string;
}

export interface DetailMetric {
    modelMetricId: string;
    metricCode?: string;
    metricName: string;
    dataType?: string;
    parentCategoryName?: string;
    categoryName?: string;
    resultType?: ResultType;
    displayUnit?: string;
    calcDesc?: string;
    complianceRequirement?: string;
    complianceValue?: string;
    enumOptions?: string;
    referenceScope?: "INDUSTRY" | "SCOPE";
    objectCount?: number;
    validCount?: number;
    emptyCount?: number;
    failedCount?: number;
    currentValue?: string;
    singleValue?: string;
    currentStatus?: CellStatus;
    percentile?: number | string;
    min?: number | string;
    q1?: number | string;
    median?: number | string;
    q3?: number | string;
    max?: number | string;
    binCounts?: number[];
    yesCount?: number;
    noCount?: number;
    enumCounts?: Record<string, number>;
}

export interface InstitutionRiskDetail {
    batchId: string;
    mode?: DetailMode;
    accessScope?: AccessScope;
    lockedCode?: string;
    metricCategory?: string;
    institutionTypeId?: string;
    regionCode?: string;
    runObjectId?: string;
    selectedObject?: DetailInstitution;
    scopeObjectCount?: number;
    industryObjectCount?: number;
    metricCategories: string[];
    institutionTypes: DetailOption[];
    regions: DetailOption[];
    institutions: DetailInstitution[];
    metrics: DetailMetric[];
}

export interface DetailFilters {
    metricCategory?: string;
    institutionTypeId?: string;
    regionCode?: string;
    runObjectId?: string;
}

export interface InstitutionRiskDetailQuery extends DetailFilters {
    batchId: string;
}

export const STATISTIC_LABELS = ["最小值", "下四分位数", "中位数", "上四分位数", "最大值"];

export function emptyDetail(): InstitutionRiskDetail {
    return {
        batchId: "",
        metricCategories: [],
        institutionTypes: [],
        regions: [],
        institutions: [],
        metrics: [],
    };
}

/** 组装查询条件；受限账号的辖区、机构由服务端锁定，前端照传也会被忽略。 */
export function buildDetailQuery(
    batchId: string,
    filters: DetailFilters,
): InstitutionRiskDetailQuery {
    return {
        batchId,
        metricCategory: filters.metricCategory || undefined,
        institutionTypeId: filters.institutionTypeId || undefined,
        regionCode: filters.regionCode || undefined,
        runObjectId: filters.runObjectId || undefined,
    };
}

/** 机构类型下拉：按树的深度缩进，后端已按深度优先排好序。 */
export function institutionTypeOptions(
    types: DetailOption[],
): Array<DetailOption & { label: string }> {
    const depthCache = new Map<string, number>();
    const index = new Map(types.map((type) => [type.id, type]));
    const depth = (id: string, guard = new Set<string>()): number => {
        if (depthCache.has(id)) return depthCache.get(id)!;
        const parentId = index.get(id)?.parentId;
        const value =
            parentId && index.has(parentId) && !guard.has(parentId)
                ? depth(parentId, guard.add(id)) + 1
                : 0;
        depthCache.set(id, value);
        return value;
    };
    return types.map((type) => ({ ...type, label: `${"　".repeat(depth(type.id))}${type.name}` }));
}

/** 当前已选机构不在新的可选范围内时清空，避免请求被后端拒绝。 */
export function keepSelectedInstitution(
    runObjectId: string | undefined,
    institutions: DetailInstitution[],
): string {
    if (!runObjectId) return "";
    return institutions.some((item) => item.runObjectId === runObjectId) ? runObjectId : "";
}

export function toNumber(value: number | string | undefined | null): number | undefined {
    if (value === undefined || value === null || value === "") return undefined;
    const number = typeof value === "number" ? value : Number(value);
    return Number.isFinite(number) ? number : undefined;
}

/** 数值统一保留至多两位小数，千分位分隔。 */
export function formatNumber(value: number | string | undefined | null, unit = ""): string {
    const number = toNumber(value);
    if (number === undefined) return "—";
    const text = number.toLocaleString("zh-CN", { maximumFractionDigits: 2 });
    return unit ? `${text}${unit === "%" ? "" : " "}${unit}` : text;
}

export function formatPercent(value: number | undefined): string {
    if (value === undefined || !Number.isFinite(value)) return "—";
    return `${value.toLocaleString("zh-CN", { maximumFractionDigits: 1 })}%`;
}

export function resolveResultType(metric: DetailMetric): ResultType {
    if (metric.resultType) return metric.resultType;
    if (metric.dataType === "BOOLEAN") return "BOOLEAN";
    return "NUMBER";
}

export type ResultView =
    | { kind: "missing"; text: string }
    | { kind: "single"; text: string }
    | { kind: "percentile"; current: string; percentile?: number }
    | {
    kind: "distribution";
    values: number[];
    labels: string[];
    points: number[];
    equal: boolean;
    unit: string;
    bins?: number[];
}
    | {
    kind: "binary";
    current?: string;
    hasShare: boolean;
    yes: number;
    no: number;
    yesPercent: number;
    noPercent: number;
}
    | {
    kind: "enum";
    entries: Array<{ name: string; count: number; percent: number }>;
    total: number;
};

const EMPTY_TEXT: Record<CellStatus, string> = { VALID: "", EMPTY: "未填报", FAILED: "取数失败" };

/** 把后端一行统计结果换算成结果条需要的数据。 */
export function resultView(metric: DetailMetric, mode: DetailMode): ResultView {
    const type = resolveResultType(metric);
    const unit = metric.displayUnit || "";
    if (mode === "SINGLE") {
        const status = metric.currentStatus || "EMPTY";
        if (status !== "VALID") return { kind: "missing", text: EMPTY_TEXT[status] };
        const singleValue = metric.singleValue?.trim();
        if (singleValue) {
            const text = toNumber(singleValue) === undefined
                ? singleValue
                : formatNumber(singleValue, unit);
            return { kind: "single", text };
        }
        if (type === "BOOLEAN") return { ...binaryShares(metric), current: metric.currentValue };
        if (type === "ENUM") return enumView(metric.enumCounts);
        return {
            kind: "percentile",
            current: formatNumber(metric.currentValue, unit),
            percentile: toNumber(metric.percentile),
        };
    }
    if (!metric.validCount) return { kind: "missing", text: "暂无有效样本" };
    if (type === "BOOLEAN") return binaryShares(metric);
    if (type === "ENUM") return enumView(metric.enumCounts);
    const values = [metric.min, metric.q1, metric.median, metric.q3, metric.max].map(
        (value) => toNumber(value) ?? 0,
    );
    const span = values[4] - values[0];
    return {
        kind: "distribution",
        values,
        labels: values.map((value) => formatNumber(value)),
        points: values.map((value) => (span ? ((value - values[0]) / span) * 1000 : 500)),
        equal: !span,
        unit,
        bins: type === "NUMBER_BINNED" ? metric.binCounts || [0, 0, 0, 0] : undefined,
    };
}

/** 是否占比；机构账号不返回全行业家数时 hasShare 为 false，只显示本机构值。 */
function binaryShares(metric: DetailMetric): Extract<ResultView, { kind: "binary" }> {
    const hasShare = metric.yesCount !== undefined && metric.yesCount !== null;
    const yes = metric.yesCount || 0;
    const no = metric.noCount || 0;
    const total = yes + no;
    return {
        kind: "binary",
        hasShare,
        yes,
        no,
        yesPercent: total ? (yes / total) * 100 : 0,
        noPercent: total ? (no / total) * 100 : 0,
    };
}

function enumView(counts: Record<string, number> | undefined): ResultView {
    const entries = Object.entries(counts || {}).map(([name, count]) => ({
        name,
        count: Number(count) || 0,
    }));
    const total = entries.reduce((sum, item) => sum + item.count, 0);
    return {
        kind: "enum",
        total,
        entries: entries.map((item) => ({ ...item, percent: total ? (item.count / total) * 100 : 0 })),
    };
}

/** 分档区间文字：左闭右开，最后一档两端都闭。 */
export function binRanges(values: number[], unit = ""): string[] {
    const [min, q1, median, q3, max] = values.map((value) => formatNumber(value));
    const suffix = unit ? ` ${unit}` : "";
    return [`[${min}, ${q1})`, `[${q1}, ${median})`, `[${median}, ${q3})`, `[${q3}, ${max}]`].map(
        (text) => text + suffix,
    );
}

/** 同一对一级、二级分类共用一张表，沿用批次返回的分类和指标顺序。 */
export function metricGroups(metrics: DetailMetric[], mode: DetailMode) {
    interface Group {
        key: string;
        title: string;
        metrics: Array<DetailMetric & { view: ResultView }>;
    }
    const groups = new Map<string, Group>();
    for (const metric of metrics) {
        const names = [metric.parentCategoryName, metric.categoryName];
        const key = JSON.stringify(names);
        let group = groups.get(key);
        if (!group) {
            group = { key, title: names.filter(Boolean).join(" / ") || "未分类", metrics: [] };
            groups.set(key, group);
        }
        group.metrics.push({ ...metric, view: resultView(metric, mode) });
    }
    return Array.from(groups.values());
}

export interface TooltipContent {
    title: string;
    subtitle: string;
    lines: Array<{ label: string; value: string; neutral?: boolean }>;
    compliance?: string;
    note?: string;
}

/** 悬停提示：参照范围、有效样本、空值与失败数、合规取值、口径说明。 */
export function tooltipContent(metric: DetailMetric, mode: DetailMode): TooltipContent {
    const type = resolveResultType(metric);
    const reference = mode === "SINGLE" ? "全行业" : "当前范围";
    const lines: TooltipContent["lines"] = [];
    if (type === "BOOLEAN" && metric.yesCount !== undefined && metric.yesCount !== null) {
        lines.push({ label: "结果为“是”", value: `${metric.yesCount || 0} 家` });
        lines.push({ label: "结果为“否”", value: `${metric.noCount || 0} 家`, neutral: true });
    }
    if (mode === "MULTI" && type === "NUMBER_BINNED" && metric.binCounts) {
        const values = [metric.min, metric.q1, metric.median, metric.q3, metric.max].map(
            (value) => toNumber(value) ?? 0,
        );
        binRanges(values, metric.displayUnit).forEach((range, index) =>
            lines.push({
                label: `第 ${index + 1} 档 ${range}`,
                value: `${metric.binCounts?.[index] ?? 0} 家`,
            }),
        );
    }
    if (metric.emptyCount)
        lines.push({ label: "未填报 / 不适用", value: `${metric.emptyCount} 家`, neutral: true });
    if (metric.failedCount)
        lines.push({ label: "取数失败", value: `${metric.failedCount} 家`, neutral: true });
    let note: string | undefined;
    if (mode === "SINGLE" && metric.singleValue?.trim()) {
        note = "展示本机构样本系统中的最小记录值。";
    } else if (mode === "SINGLE" && (type === "NUMBER" || type === "NUMBER_BINNED")) {
        note = "百分位＝（低于本机构数＋同值机构数÷2）÷全行业有效样本数×100%，按数值从低到高排列。";
    } else if (mode === "MULTI" && (type === "NUMBER" || type === "NUMBER_BINNED")) {
        note = "下四分位数、上四分位数分别为第 25、75 百分位数，采用线性插值。";
        if (type === "NUMBER_BINNED")
            note += "分档按当前范围的四分位数切分，左闭右开，最后一档含最大值。";
    } else if (type === "ENUM") {
        note =
            mode === "SINGLE"
                ? "按本机构各系统的取值计数。"
                : "按当前范围内全部系统的取值累加，计数单位是系统。";
    }
    return {
        title: metric.metricName,
        subtitle: `${reference}参照 · ${metric.validCount ?? 0} 家有效样本`,
        lines,
        compliance: metric.complianceValue?.trim() || undefined,
        note,
    };
}
