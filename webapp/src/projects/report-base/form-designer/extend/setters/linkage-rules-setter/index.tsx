import DataLinkagePane from "./panes/data-linkage-pane";
import RequiredLinkagePane from "./panes/required-linkage-pane";
import type { Node } from "@szkingdom.koca/lowcode-engine";
import s from "./index.module.scss";
export default defineComponent({
  name: "LinkageRulesSetter",
  components: { DataLinkagePane, RequiredLinkagePane },
  emits: ["update:modelValue"],
  props: {
    /**
     * 表单联动规则
     * 这里的数据结构是一个数组，规则的每一项有一个type，有update、visible、disabled等，
     * @type {Array}
     */
    modelValue: {
      type: Object,
      default: () => [],
    },
    lcNode: {
      type: Object as PropType<Node>,
      required: true,
    },
  },
  setup(props, { emit }) {
    provide("LinkageRulesSetter", {
      getSchema() {
        return props.lcNode.document.schema;
      },
      getState() {
        return props.lcNode.document.schema.state;
      },
    });

    const dialogVisible = ref(false);
    const activePane = ref("data");
    const panes = [
      {
        name: "data",
        label: "数据联动",
      },
      {
        name: "visible",
        label: "显示/隐藏",
      },
      {
        name: "disabled",
        label: "启用/禁用",
      },
      {
        name: "required",
        label: "必填规则",
      },
    ];

    const dataLinkageRules = computed({
      get() {
        return reactive(props.modelValue.filter((item) => item.type === "data"));
      },
      set(val) {
        const newModelValue = [...props.modelValue.filter((item) => item.type !== "data"), ...val];
        emit("update:modelValue", newModelValue);
      },
    });

    const requiredRules = computed({
      get() {
        return reactive(props.modelValue.filter((item) => item.type === "required"));
      },
      set(val) {
        const newModelValue = [
          ...props.modelValue.filter((item) => item.type !== "required"),
          ...val,
        ];
        emit("update:modelValue", newModelValue);
      },
    });

    const visibleRules = computed({
      get() {
        return reactive(props.modelValue.filter((item) => item.type === "visible"));
      },
      set(val) {
        const newModelValue = [
          ...props.modelValue.filter((item) => item.type !== "visible"),
          ...val,
        ];
        emit("update:modelValue", newModelValue);
      },
    });

    const disabledRules = computed({
      get() {
        return reactive(props.modelValue.filter((item) => item.type === "disabled"));
      },
      set(val) {
        const newModelValue = [
          ...props.modelValue.filter((item) => item.type !== "disabled"),
          ...val,
        ];
        emit("update:modelValue", newModelValue);
      },
    });

    function handleOpenDialog() {
      dialogVisible.value = true;
    }

    return () => (
      <>
        <kui-button onClick={handleOpenDialog}>设置表单联动规则</kui-button>
        <kui-dialog
          v-model={dialogVisible.value}
          title="表单规则设置"
          fullscreen
          show-footer={false}
          class={s["linkage-rules-setter-dialog"]}
          teleport={true}
        >
          <kui-tabs v-model={activePane.value} panes={panes}>
            {{
              data: () => (
                <DataLinkagePane
                  v-model={dataLinkageRules.value}
                  linkage-desc="数据联动规则"
                  rule-type="data"
                />
              ),
              visible: () => (
                <RequiredLinkagePane
                  v-model={visibleRules.value}
                  linkage-desc="显示/隐藏的规则"
                  rule-type="visible"
                />
              ),
              disabled: () => (
                <RequiredLinkagePane
                  v-model={disabledRules.value}
                  linkage-desc="启用/禁用的规则"
                  rule-type="disabled"
                />
              ),
              required: () => (
                <RequiredLinkagePane
                  v-model={requiredRules.value}
                  linkage-desc="必填的规则"
                  rule-type="required"
                />
              ),
            }}
          </kui-tabs>
        </kui-dialog>
      </>
    );
  },
});
