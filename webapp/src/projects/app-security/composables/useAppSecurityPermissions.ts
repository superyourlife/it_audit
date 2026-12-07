import { onActivated, onMounted, ref } from "vue";
import { queryPermissions } from "../services/api";
import { errorText } from "../services/response";

export function useAppSecurityPermissions() {
  const canWrite = ref(false);
  const canManageDepartments = ref(false);
  const permissionError = ref("");
  const permissionLoading = ref(false);
  let sequence = 0;
  let loaded = false;

  async function reloadPermissions() {
    const current = ++sequence;
    canWrite.value = false;
    canManageDepartments.value = false;
    permissionLoading.value = true;
    permissionError.value = "";
    try {
      const result = await queryPermissions();
      if (current !== sequence) return;
      canWrite.value = result?.canWrite === true;
      canManageDepartments.value = result?.canManageDepartments === true;
    } catch (error) {
      if (current === sequence) permissionError.value = errorText(error);
    } finally {
      if (current === sequence) {
        permissionLoading.value = false;
        loaded = true;
      }
    }
  }

  onMounted(reloadPermissions);
  onActivated(() => {
    if (loaded) void reloadPermissions();
  });
  return { canWrite, canManageDepartments, permissionError, permissionLoading, reloadPermissions };
}
