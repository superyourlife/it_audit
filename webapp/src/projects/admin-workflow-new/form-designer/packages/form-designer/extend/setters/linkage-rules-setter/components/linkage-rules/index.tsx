import { defineComponent, getCurrentInstance } from "vue";
import type { PropType } from "vue";
import RuleEditor from "../rule-editor";
import { useVModel } from "@vueuse/core";
import type { Rule } from "../../type";
import s from "./index.module.scss";
import { emptySvg as empty } from "/@/projects/admin-workflow-new/assets/icons";
import { v4 as uuidv4 } from "uuid";
enum OperateType {
  A = "A",
  U = "U",
}
export default defineComponent({
  name: "LinkageRules",
  components: {
    RuleEditor,
  },
  emits: ["update:modelValue"],
  props: {
    // 规则的列表
    modelValue: {
      type: Object as PropType<Rule[]>,
      default: () => [],
    },
    linkageDesc: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const operate = ref<OperateType | "">("");
    const dialogVisible = ref(false);
    const { $confirm } = getCurrentInstance()?.proxy!;

    const modelValue = useVModel(props, "modelValue", emit);

    console.log("modelValue", modelValue.value, props.modelValue);

    // const modelValue = computed({
    //   get: () => props.modelValue,
    //   set: (val) => emit("update:modelValue", val),
    // });

    const ruleInDialog = ref<Rule | null>(null);
    const newRule = ref<Rule | null>(null);

    function handleAddRule() {
      operate.value = OperateType.A;
      dialogVisible.value = true;
      newRule.value = {
        id: uuidv4(),
        name: "",
        status: "running",
        criteria: {
          logic: "and",
          conditions: [{}],
        },
        actions: [{}],
      } as Rule;
      console.log(newRule.value);
      ruleInDialog.value = newRule.value;
      console.log(props.lcNode);
    }

    async function handleConfirm() {
      if (operate.value === OperateType.A) {
        modelValue.value.push(ruleInDialog.value);
      } else if (operate.value === OperateType.U) {
        const index = modelValue.value.findIndex((item) => item.id === ruleInDialog.value?.id);
        if (index !== -1) {
          modelValue.value.splice(index, 1, ruleInDialog.value);
        }
      }
      // modelValue.value = [...modelValue.value, ruleInDialog.value];
      // emit("update:modelValue", [...modelValue.value, ruleInDialog.value]);
      // if (!Array.isArray(modelValue.value)) {
      //   modelValue.value = [];
      // }
      // modelValue.value.push(ruleInDialog.value);
      // modelValue.value = [...(modelValue.value ?? []), ruleInDialog.value];
      dialogVisible.value = false;
      // ruleInDialog.value = null;
      // newRule.value = null;
    }

    function handleUpdateRule(rule: Rule, index: number) {
      operate.value = OperateType.U;
      ruleInDialog.value = rule;
      dialogVisible.value = true;
    }

    function handleDeleteRule(rule: Rule, index: number) {
      $confirm(`确定删除规则【${rule.name}】吗？`, "提示", {
        type: "warning",
      })
        .then(() => {
          modelValue.value.splice(index, 1);
        })
        .catch(() => {});
      // emit("update:modelValue", modelValue.value);
    }

    return () => {
      function renderRuleList() {
        return (
          <>
            <div class={s["add-btn-in-rule-list"]}>
              <kui-button onClick={handleAddRule}>新建规则</kui-button>
            </div>
            <div class={s["rule-list"]}>
              {modelValue.value.map((rule, index) => (
                <div class={s["rule-item"]} key={index}>
                  <div>
                    <div class={s["rule-name"]}>{rule.name}</div>
                    <div class={s["rule-actions"]}>
                      <kui-button type="text" onClick={() => handleUpdateRule(rule, index)}>
                        编辑
                      </kui-button>
                      <kui-button type="text" onClick={() => handleDeleteRule(rule, index)}>
                        删除
                      </kui-button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </>
        );
      }
      function renderEmpty() {
        return (
          <div class={s["empty-wrap"]}>
            <div class={s["empty-img"]}>
              <kui-svg-icon data={empty} original width={68} height={68}></kui-svg-icon>
            </div>
            {/* <div class={s["empty-desc"]}>表单项数据之间的联动规则</div> */}
            <div class={s["empty-desc"]}>{props.linkageDesc}</div>
            <kui-button onClick={handleAddRule}>新建规则</kui-button>
          </div>
        );
      }
      return (
        <>
          <div class={s["linkage-rules"]}>
            {modelValue.value.length ? renderRuleList() : renderEmpty()}
          </div>
          <kui-dialog
            width="60%"
            v-model={dialogVisible.value}
            title="新建规则"
            ok-callback={handleConfirm}
          >
            <rule-editor v-model={ruleInDialog.value}></rule-editor>
          </kui-dialog>
        </>
      );
    };
  },
});
