import { onBeforeUnmount, ref } from "vue";
import { ElMessage } from "element-plus";
import { assetDetail } from "../services/asset-api";
import type { AssetQuery, AssetRow } from "../types";

export function useAssetDetail(query: () => AssetQuery) {
  const visible = ref(false);
  const loading = ref(false);
  const row = ref<AssetRow>();
  let requestId = 0;

  function invalidate() {
    ++requestId;
    visible.value = false;
    loading.value = false;
  }

  async function show(record: AssetRow) {
    const id = ++requestId;
    visible.value = true;
    loading.value = true;
    row.value = undefined;
    try {
      const result = await assetDetail({
        ...query(),
        recordId: record.recordId,
        orgCode: record.orgCode,
      });
      if (id === requestId) row.value = result;
    } catch {
      if (id === requestId) {
        ElMessage.error("详情不存在或无权访问");
        visible.value = false;
      }
    } finally {
      if (id === requestId) loading.value = false;
    }
  }

  onBeforeUnmount(invalidate);
  return { visible, loading, row, show, invalidate };
}
