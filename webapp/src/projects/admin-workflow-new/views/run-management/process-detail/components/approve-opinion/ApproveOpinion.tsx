import { defineComponent, watch, getCurrentInstance } from "vue";
import styles from "./ApproveOpinion.module.scss";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { isMobileFlow } from "/@/projects/admin-workflow-new/hooks/usePlatform";
export default defineComponent({
  name: "ApproveOpinion",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    type: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const modelValue = useVModel(props, "modelValue", emit);
    const { $http } = getCurrentInstance()?.proxy!;
    const items = ref([
      {
        label: "同意",
        value: "同意",
      },
    ]);
    watch(
      () => props.type,
      async (val, oldVal) => {
        if (val !== oldVal) {
          const { data } = await $http.post(ApiList.getUserComment, {
            operation: val,
          });
          if (data?.length && data[0].msg) {
            items.value = JSON.parse(data[0].msg).map((item: any) => ({
              label: item,
              value: item,
            }));
          }
          if (data?.length === 2 && data[1].msg) {
            const list = JSON.parse(data[1].msg).map((item: any) => ({
              label: item,
              value: item,
            }));
            items.value = [...items.value, ...list];
          }
        }
      },
      { immediate: true },
    );
    const isMobile = isMobileFlow();
    return () => (
      <div class={styles["approve-opinion"]}>
        <kui-textarea
          v-model={modelValue.value}
          resize="both"
          width="100%"
          rows={6}
          placeholder="请输入处理意见"
        ></kui-textarea>
        <div class={styles["common-opinions"]}>
          <kui-dropdown
            items={items.value}
            onCommand={(msg) => (modelValue.value = msg)}
            maxHeight="280px"
            trigger={isMobile ? "click" : "hover"}
          >
            <kui-button type="text" text="常用意见" icon="kui-icon-message"></kui-button>
            {/* <span class="el-dropdown-link">
              常用意见
              <i class="kui-icon-arrow-up"></i>
            </span> */}
          </kui-dropdown>
        </div>
      </div>
    );
  },
});
