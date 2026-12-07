import type { TechRiskModelDraft, TechRiskModelVersion } from './types';

/** Decide whether saving needs an explicit major/minor selection. */
export function needsVersionTypeChoice(draft: TechRiskModelDraft, versions: TechRiskModelVersion[]): boolean {
  if (draft.versionId || !draft.modelId) return false;
  return versions.some((version) => version.versionState !== 'DRAFT');
}
