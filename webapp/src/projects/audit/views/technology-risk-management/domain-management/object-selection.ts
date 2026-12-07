export function mergeSceneObjectIds(existingIds: string[], selectedIds: string[]): string[] {
  return [...new Set([...existingIds, ...selectedIds])];
}
