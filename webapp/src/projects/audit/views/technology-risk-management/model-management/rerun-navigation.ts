import type { TechRiskRerunPayload } from "./types";

export interface RerunNavigation {
  payload: TechRiskRerunPayload;
}

export interface ConsumedRerunNavigation {
  pending: undefined;
  payload: TechRiskRerunPayload | undefined;
}

function clonePayload(payload: TechRiskRerunPayload): TechRiskRerunPayload {
  return {
    ...payload,
    scope: {
      ...payload.scope,
      categoryIds: [...payload.scope.categoryIds],
      sceneIds: [...payload.scope.sceneIds],
    },
  };
}

export function createRerunNavigation(payload: TechRiskRerunPayload): RerunNavigation {
  return { payload: clonePayload(payload) };
}

export function consumeRerunNavigation(
  pending: RerunNavigation | undefined,
  view: string,
  modelId: string,
): ConsumedRerunNavigation {
  return {
    pending: undefined,
    payload:
      pending && view === "manual" && pending.payload.modelId === modelId
        ? clonePayload(pending.payload)
        : undefined,
  };
}
