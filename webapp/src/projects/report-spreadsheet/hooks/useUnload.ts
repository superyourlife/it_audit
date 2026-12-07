import { onMounted, onUnmounted } from "vue";
import { useChange } from "./useChange";

export function useUnload(univerAPI) {
  const handleBeforeUnload = (event) => {
    const { hasChanged } = useChange();
    if (hasChanged(univerAPI.value?.getActiveWorkbook().getSnapshot())) {
      event.preventDefault();
      event.returnValue = "";
    }
  };

  onMounted(() => {
    window.addEventListener("beforeunload", handleBeforeUnload);
  });

  onUnmounted(() => {
    window.removeEventListener("beforeunload", handleBeforeUnload);
  });
}
