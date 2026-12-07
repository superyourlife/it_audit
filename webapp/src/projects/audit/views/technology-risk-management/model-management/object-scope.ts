import type { TechRiskRunScope, TechRiskRunScopeType, TechRiskSceneOption } from "./types";

export function selectedObjectCount(
  type: TechRiskRunScopeType,
  categoryIds: string[],
  sceneIds: string[],
  scenes: TechRiskSceneOption[],
  allCount: number,
  categories: TechRiskSceneOption[] = [],
): number {
  if (type === "ALL") return Math.max(0, allCount);
  if (type === "CATEGORY")
    return categoryIds.reduce((total, id) => {
      const category = categories.find((item) => item.id === id);
      return total + (category?.objectCount ?? category?.objectIds?.length ?? 0);
    }, 0);
  const ids = new Set(
    sceneIds.flatMap((sceneId) => scenes.find((scene) => scene.id === sceneId)?.objectIds || []),
  );
  return ids.size;
}

export function withCurrentObjectCount(
  scope: TechRiskRunScope,
  scenes: TechRiskSceneOption[],
  allCount: number,
  categories: TechRiskSceneOption[] = [],
): TechRiskRunScope {
  return {
    type: scope.type,
    categoryIds: [...scope.categoryIds],
    sceneIds: [...scope.sceneIds],
    objectCount: selectedObjectCount(
      scope.type,
      scope.categoryIds,
      scope.sceneIds,
      scenes,
      allCount,
      categories,
    ),
  };
}

export function normalizeObjectScope(
  type: TechRiskRunScopeType,
  categoryIds: string[],
  sceneIds: string[],
  scenes: TechRiskSceneOption[],
  allCount: number,
  categories: TechRiskSceneOption[] = [],
): TechRiskRunScope {
  const normalizedType = type || "CATEGORY";
  return {
    type: normalizedType,
    categoryIds:
      normalizedType === "CATEGORY"
        ? [
            ...new Set(
              categoryIds.filter((id) => categories.some((category) => category.id === id)),
            ),
          ]
        : [],
    sceneIds:
      normalizedType === "SCENE"
        ? [...new Set(sceneIds.filter((id) => scenes.some((scene) => scene.id === id)))]
        : [],
    objectCount: selectedObjectCount(
      normalizedType,
      categoryIds,
      sceneIds,
      scenes,
      allCount,
      categories,
    ),
  };
}
