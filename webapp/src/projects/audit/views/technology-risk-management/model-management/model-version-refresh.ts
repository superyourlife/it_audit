/** Run a version mutation, then refresh the dialog data and the model list together. */
export async function mutateModelVersionAndRefresh(
  mutate: () => Promise<void>,
  refreshVersions: () => Promise<void>,
  refreshModels: () => Promise<void>,
): Promise<void> {
  await mutate();
  await Promise.all([refreshVersions(), refreshModels()]);
}
