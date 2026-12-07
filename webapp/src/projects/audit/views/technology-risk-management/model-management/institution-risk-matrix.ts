export interface MatrixBatchOption {
  id: string;
  status: string;
  gmtCreated?: string;
}

export interface MatrixScoreCell {
  metricId: string;
  score?: number;
  colorValue?: string;
}

export interface InstitutionRiskFilters {
  metricCategory?: string;
  institutionTypeId?: string;
  institutionName?: string;
  ratings?: string[];
}

export interface InstitutionRiskMatrixQuery extends InstitutionRiskFilters {
  batchId: string;
  pageNum: number;
  pageSize: number;
}

export function buildInstitutionRiskMatrixQuery(
  batchId: string,
  filters: InstitutionRiskFilters,
  pageNum: number,
  pageSize: number,
): InstitutionRiskMatrixQuery {
  return {
    batchId,
    metricCategory: filters.metricCategory || undefined,
    institutionTypeId: filters.institutionTypeId || undefined,
    institutionName: filters.institutionName?.trim() || undefined,
    ratings: filters.ratings?.length ? [...filters.ratings] : undefined,
    pageNum,
    pageSize,
  };
}

export function selectFirstSuccessfulBatch(
  batches: MatrixBatchOption[],
): string {
  return batches.find((batch) => batch.status === "SUCCESS")?.id || "";
}

/** @deprecated Use selectFirstSuccessfulBatch. Kept for Vite hot-update compatibility. */
export const selectLatestSuccessfulBatch = selectFirstSuccessfulBatch;

export function buildMatrixScoreIndex(
  scores: MatrixScoreCell[]
): Record<string, Omit<MatrixScoreCell, "metricId">> {
  return scores.reduce<Record<string, Omit<MatrixScoreCell, "metricId">>>(
    (index, { metricId, score, colorValue }) => {
      index[metricId] = { score, colorValue };
      return index;
    },
    {}
  );
}

export function resolveMatrixTotal(
  total: number | undefined,
  currentRowCount: number,
): number {
  const normalizedTotal = Number(total);
  return Math.max(
    Number.isFinite(normalizedTotal) && normalizedTotal >= 0 ? normalizedTotal : 0,
    currentRowCount,
  );
}
