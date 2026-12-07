import { ref } from "vue";
import { onMounted } from "vue";
import { getFontFileList } from "../apis";

export function useFont() {
  const fontList = ref([]);

  onMounted(async () => {
    const { data } = await getFontFileList();
    fontList.value = (data || []).map(item => {
      return {
        label: item,
        value: item,
      }
    });
  })

  return {
    fontList,
  }
}