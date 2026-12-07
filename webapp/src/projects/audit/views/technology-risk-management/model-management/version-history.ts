import type { TechRiskModelDraft, TechRiskModelVersion, TechRiskModelVersionDetail } from './types';
import { normalizeDraftForEdit } from './draft-normalization';

/** Select the newest immutable version returned by the version history. */
export function selectLatestVersion(versions: TechRiskModelVersion[]): TechRiskModelVersion | undefined {
  return [...versions]
    .filter((version) => version.versionState !== 'DRAFT')
    .sort((left, right) => String(right.gmtCreated || '').localeCompare(String(left.gmtCreated || '')))[0];
}

/** Convert an immutable version snapshot into a new unsaved editable draft. */
export function buildDraftFromVersion(detail: TechRiskModelVersionDetail): TechRiskModelDraft {
  const normalized = normalizeDraftForEdit(detail);
  return {
    ...normalized,
    versionId: undefined,
    versionState: 'DRAFT',
    validated: false,
  };
}

/** Translate the persisted version state for display. */
export function versionStateName(state: TechRiskModelVersion['versionState']): string {
  return { DRAFT: '草稿', PUBLISHED: '已发布', ACTIVE: '运行中', ARCHIVED: '已归档' }[state] || state;
}
