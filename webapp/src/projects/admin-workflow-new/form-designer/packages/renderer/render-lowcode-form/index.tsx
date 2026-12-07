import { defineComponent, onMounted, reactive, ref } from "vue";
import styles from "./index.module.scss";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import Renderer from "../../form-renderer/renderer";
import * as api from "./api";

export default defineComponent({
  setup() {
    const router = useRouter();
    const rendererRef = ref(null);
    const state = reactive({
      meta: {
        title: "",
      },
    });

    const setupRenderer = async (pageCode, version, pageTitle) => {
      state.meta.title = pageTitle;
      const { data } = await api.getWorkflowInfo(
        router.currentRoute.value.query
      );
      await rendererRef.value.requestSchema(pageCode, version, data.permission);
    };

    onMounted(() => {
      const { pageCode, version, pageTitle } =
        router.currentRoute.value.query || {};
      if (pageCode && version && pageTitle) {
        setupRenderer(pageCode, version, pageTitle);
      } else {
        ElMessage.error("参数缺失");
      }
    });

    return () => {
      return (
        <kui-layout class={styles["render-lowcode-form"]}>
          {{
            header: () => (
              <div class={styles["fr-header"]}>
                <div class={styles["fr-header-title"]}>{state.meta.title}</div>
              </div>
            ),
            default: () => (
              <div class={styles["fr-content"]}>
                <Renderer ref={rendererRef} />
              </div>
            ),
          }}
        </kui-layout>
      );
    };
  },
});
