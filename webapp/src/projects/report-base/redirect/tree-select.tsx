import { defineComponent, computed, watch } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { httpClient } from "@szkingdom.koca/template/utils";
import { useRedirectConfig } from "./index";

export default defineComponent({
  name: "RedirectTreeSelect",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    rootFilter: {
      type: Function,
      default: (x) => x,
    },
  },
  emits: ["update:modelValue", "paramsChange"],
  setup(props, { emit, attrs }) {
    const { t } = useI18n();
    const { load, getRedirectParams } = useRedirectConfig(httpClient, t, props.rootFilter);
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    watch(
      () => val.value,
      async () => {
        const paramsList = await getRedirectParams(val.value);
        emit("paramsChange", paramsList);
      },
      { immediate: true },
    );

    return () => {
      return (
        <kui-tree-select
          props={{
            label: "label",
            value: "value",
            children: "children",
            isLeaf: "isLeaf",
          }}
          lazy={true}
          load={load}
          v-model={val.value}
          check-strictly={false}
          clearable={true}
          {...attrs}
        />
      );
    };
  },
});
