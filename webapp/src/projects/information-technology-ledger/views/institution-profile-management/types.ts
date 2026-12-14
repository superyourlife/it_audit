export interface AssetGroup {
  category: string;
  code: string;
  name: string;
  anchor: string;
  unit: string;
}
export interface AssetColumn {
  code: string;
  name: string;
  parentCode: string;
}
export interface AssetFilter {
  code: string;
  value: string;
  match?:
    | "OPTION"
    | "EQUAL"
    | "LIKE"
    | "GT_ZERO"
    | "COUNT_BUCKET"
    | "HALF_YEAR"
    | "MISSING"
    | "TAMPER_STATE"
    | "STORAGE_LOCATION"
    | "TRADING"
    | "ASSESSMENT_YEAR"
    | "AUDIT_TYPE"
    | "EXPORT_ASSESSMENT"
    | "RECOVERY";
}
export interface AssetFilterOption {
  value: string;
  label: string;
  children: AssetFilterOption[];
}
export interface AssetFilterDefinition {
  code: string;
  kind: "TEXT" | "SELECT" | "TREE";
  dictionaryCode?: string;
  options: AssetFilterOption[];
}
export interface AssetFilterDefinitions {
  fields: AssetFilterDefinition[];
}
export interface AssetQuery {
  groupCode: string;
  reportYear: string;
  pageNum?: number;
  pageSize?: number;
  filters?: AssetFilter[];
  sortCode?: string;
  descending?: boolean;
  province?: string;
  recordId?: number | null;
  orgCode?: string;
  visibleCodes?: string[];
}
export interface AssetRow {
  rectificationFileId?: string;
  recordId: number | null;
  orgCode: string;
  reportYear: string;
  values: Record<string, string[]>;
  details: Record<string, unknown>;
  warnings: string[];
}
export interface AssetSeries {
  code: string;
  title: string;
  kind: string;
  unit: string;
  data: Array<{ name: string; value: number | string; group?: string }>;
}
export interface AssetStatistics {
  totals: { records: number; institutions: number; pressureTested: number };
  series: AssetSeries[];
}
export interface AssetCatalog {
  groups: AssetGroup[];
  years: string[];
  regionLocked: boolean;
}
export interface AssetMetadata {
  columns: AssetColumn[];
  filterColumns: AssetColumn[];
  metrics: Omit<AssetSeries, "data">[];
}
export interface AssetPage {
  total: number;
  institutions: number;
  rows: AssetRow[];
}

export interface AssetDashboardProps {
  category: string;
  groupCode: string;
  groupName: string;
  unit: string;
  statistics: AssetStatistics;
  comparison?: AssetStatistics;
  year: string;
  compareYear?: string;
  province?: string;
  filters?: AssetFilter[];
}

export interface AssetDashboardEmits {
  select: [series: AssetSeries, name: string, secondary?: string];
  filter: [code: string, value: string];
  clearProvince: [];
}

export type AssetChartTheme = "system" | "network" | "ai" | "data" | "audit" | "change";
export type AssetMapTheme = "people" | "network";

export interface AssetChartProps {
  series: AssetSeries;
  comparison?: AssetSeries;
  year: string;
  compareYear?: string;
  embedded?: boolean;
  mapTheme?: AssetMapTheme;
  chartTheme?: AssetChartTheme;
  interactive?: boolean;
  province?: string;
  roomSummary?: AssetSeries;
}

export type AssetChartEmits = Pick<AssetDashboardEmits, "select" | "clearProvince">;

export interface AssetSortChange {
  prop?: string;
  order?: string;
}
