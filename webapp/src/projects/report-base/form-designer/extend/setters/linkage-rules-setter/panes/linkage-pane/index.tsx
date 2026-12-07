import { defineComponent, getCurrentInstance } from "vue";
import RuleList from "../../components/rule-list";
import RuleEdtiorA from "../../components/rule-editor/rule-editor-a";
import { useVModel } from "@vueuse/core";
import { v4 as uuidv4 } from "uuid";
import { cloneDeep } from "lodash-es";
enum OperateType {
  A = "A",
  U = "U",
}
export default defineComponent({
  name: "DataLinkagePane",
  components: {
    RuleList,
    RuleEdtiorA,
  },
  props: {
    modelValue: {
      type: Object,
      default: () => [],
    },
    linkageDesc: {
      type: String,
      default: "",
    },
    ruleType: {
      type: String,
      required: true,
    },
  },
  setup(props, { emit }) {
    const { $confirm } = getCurrentInstance()?.proxy!;
    const ruleEditorRef = ref(null);
    const modelValue = useVModel(props, "modelValue", emit);
    let operate = "";
    const ruleInDialog = ref(null);

    function handleAddRule() {
      operate = OperateType.A;
      ruleInDialog.value = {
        name: "",
        id: uuidv4(),
        type: props.ruleType,
        criteria: {
          logic: "and",
          conditions: [
            {
              field: "",
              operator: "==",
              value: "",
            },
          ],
        },
        actions: [{}],
      };
      ruleEditorRef.value.open(ruleInDialog.value);
    }

    function handleUpdateRule(data) {
      operate = OperateType.U;
      ruleInDialog.value = cloneDeep(data);
      ruleEditorRef.value?.open(ruleInDialog.value);
    }

    function handleDelRule(data) {
      $confirm(`确定删除规则【${data.name}】吗？`, "提示", {
        type: "warning",
      })
        .then(() => {
          modelValue.value = modelValue.value.filter((item) => item.id !== data.id);
        })
        .catch(() => {});
      emit("update:modelValue", modelValue.value);
    }

    function handleConfirm(data) {
      if (operate === OperateType.A) {
        handleConfirmAdd(data);
      }
      if (operate === OperateType.U) {
        handleConfirmUpdate(data);
      }
    }

    function handleConfirmAdd(data) {
      modelValue.value.push(data);
      emit("update:modelValue", modelValue.value);
    }

    function handleConfirmUpdate(data) {
      const index = modelValue.value.findIndex((item) => item.id === data.id);
      modelValue.value[index] = data;
      emit("update:modelValue", modelValue.value);
    }

    return () => (
      <>
        <RuleList
          data={modelValue.value}
          linkage-desc={props.linkageDesc}
          onAdd={handleAddRule}
          onUpdate={handleUpdateRule}
          onDelete={handleDelRule}
        />
        <RuleEdtiorA ref={ruleEditorRef} onConfirm={handleConfirm} ruleType={props.ruleType} />
      </>
    );
  },
});
