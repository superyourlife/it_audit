import { getEditor } from "@szkingdom.koca/lowcode-engine";
import { defineComponent, h, ref, onMounted, computed } from "vue";
// export default (Vue) => {
// const { defineComponent, h, ref, onMounted, computed } = Vue;

export default defineComponent({
  name: "KuiWfCurrentUser",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(_, { emit }) {
    const userInfo = ref({});
    const editor = getEditor();
    const { api } = editor.get("business");

    const displayLabel = computed(() => {
      return userInfo.value.userName || "-";
    });

    const getCurrentUser = async () => {
      const { data } = await api.getCurrentUser();
      userInfo.value = data;
      emit("update:modelValue", userInfo.value.userNo);
    };

    onMounted(() => {
      getCurrentUser();
    });

    return () => {
      return h("span", null, displayLabel.value);
    };
  },
});
// };
