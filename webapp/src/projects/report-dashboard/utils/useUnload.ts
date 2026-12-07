import { watch, onMounted, onUnmounted, ref } from "vue";
import { debounce } from "lodash-es";
import dayjs from "dayjs";
import { useI18n } from "@szkingdom.koca/template/hooks";

export function useUnload(watchSource) {
  const { t } = useI18n();
  const hasChanged = ref(false);
  const oldState = ref<string>("");
  const subTitle = ref<string>(t("reportDashboard.utils.saved"));
  let lastSubTitle = "";

  const handleBeforeUnload = (event) => {
    // 开发态不提示
    if (import.meta.env.DEV) return;
    event.preventDefault();
    event.returnValue = "";
  };

  const checkChange = (state: unknown) => {
    if (!oldState.value) return;
    const changed = JSON.stringify(state) !== oldState.value;
    hasChanged.value = changed;
    subTitle.value = changed ? t("reportDashboard.utils.unsaved") : lastSubTitle;
  };

  const debouncedCheck = debounce(checkChange, 1000);

  watch(watchSource, debouncedCheck, { deep: true });

  watch(
    () => hasChanged.value,
    (changed) => {
      if (changed) {
        window.addEventListener("beforeunload", handleBeforeUnload);
      } else {
        window.removeEventListener("beforeunload", handleBeforeUnload);
      }
    },
  );

  onMounted(() => {
    if (hasChanged.value) {
      window.addEventListener("beforeunload", handleBeforeUnload);
    }
  });

  onUnmounted(() => {
    window.removeEventListener("beforeunload", handleBeforeUnload);
  });
  const setOldState = (v: unknown, init = false) => {
    oldState.value = JSON.stringify(v);
    hasChanged.value = false;

    if (init) {
      subTitle.value = t("reportDashboard.utils.savedInit");
    } else {
      subTitle.value = t("reportDashboard.utils.saved", { time: dayjs().format("HH:mm:ss") });
    }
    lastSubTitle = subTitle.value;
  };

  return {
    subTitle,
    hasChanged,
    setOldState,
  };
}
