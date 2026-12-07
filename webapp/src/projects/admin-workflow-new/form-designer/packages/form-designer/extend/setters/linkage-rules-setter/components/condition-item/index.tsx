import { defineComponent } from "vue";
import type { PropType } from "vue";
import { useVModel } from "@vueuse/core";
import FieldSelect from "../field-select";
import { Expression } from "@szkingdom.koca/lowcode-engine";
type Condition = {
  logic?: string;
  conditions?: Condition[];
  field?: string;
  operator?: string;
  value?: string;
  valueType?: string;
};
import s from "./index.module.scss";
enum CONDITION_TYPE {
  GROUP = "group",
  CONDITION = "condition",
}
export default defineComponent({
  name: "ConditionItem",
  components: { FieldSelect, Expression },
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: Object as PropType<Condition>,
      default: () => ({}),
    },
  },
  setup(props, { emit }) {
    console.log(Expression);
    const modelValue = useVModel(props, "modelValue", emit);

    const logicOptions = [
      {
        label: "且",
        value: "and",
      },
      {
        label: "或",
        value: "or",
      },
    ];

    const valueTypeOpts = [
      {
        label: "固定值",
        value: "fixed",
      },
      // {
      //   label: "公式",
      //   value: "formula",
      // },
    ];

    const operatorOpts = [
      {
        label: "===",
        value: "===",
      },
      {
        label: "!==",
        value: "!==",
      },
      {
        label: "==",
        value: "==",
      },
      {
        label: "!=",
        value: "!=",
      },
      {
        label: ">",
        value: ">",
      },
      {
        label: "<",
        value: "<",
      },
      {
        label: ">=",
        value: ">=",
      },
      {
        label: "<=",
        value: "<=",
      },
      {
        label: "包含",
        value: "contains",
      },
      {
        label: "不包含",
        value: "notContains",
      },
      {
        label: "为空",
        value: "isEmpty",
      },
      {
        label: "不为空",
        value: "isNotEmpty",
      },
      {
        label: "改变",
        value: "changed",
      },
    ];

    function handleAddCondition(type = CONDITION_TYPE.CONDITION) {
      if (!modelValue.value.conditions) {
        modelValue.value.conditions = [];
      }
      if (type === CONDITION_TYPE.GROUP) {
        modelValue.value.conditions!.push({
          logic: "and",
          conditions: [],
        });
      }
      if (type === CONDITION_TYPE.CONDITION) {
        modelValue.value.conditions!.push({
          field: "",
          operator: "==",
          value: "",
          valueType: "fixed",
        });
      }
    }

    function handleRemoveCondition(condition, index: number) {
      modelValue.value.conditions.splice(index, 1);
    }

    return () => (
      <div class={s["condition-item"]}>
        <div class={s["condition-item-logic"]}>
          <kui-select
            width={50}
            v-model={modelValue.value.logic}
            options={logicOptions}
          ></kui-select>
          <div>
            <kui-button type="text" onClick={() => handleAddCondition(CONDITION_TYPE.CONDITION)}>
              添加条件
            </kui-button>
            <kui-button type="text" onClick={() => handleAddCondition(CONDITION_TYPE.GROUP)}>
              添加组
            </kui-button>
          </div>
        </div>
        <div class={s["condition-item-list"]}>
          {modelValue.value.conditions?.map((condition, index) => {
            if (condition.logic) {
              return (
                <div class={s["sub-condition-item"]}>
                  <condition-item v-model={condition}></condition-item>
                  <kui-button
                    type="text"
                    icon="kui-icon-minus-circle"
                    class={s["sub-condition-item-remove-btn"]}
                    onClick={() => handleRemoveCondition(condition, index)}
                  ></kui-button>
                </div>
              );
            }
            return (
              <div class={s["condition-item-content"]}>
                <field-select v-model={condition.field}></field-select>
                {condition.field ? (
                  <>
                    <kui-select
                      width={80}
                      v-model={condition.operator}
                      options={operatorOpts}
                    ></kui-select>
                    <kui-select
                      v-show={
                        !(
                          condition.operator === "isEmpty" ||
                          condition.operator === "isNotEmpty" ||
                          condition.operator === "changed"
                        )
                      }
                      width={80}
                      v-model={condition.valueType}
                      options={valueTypeOpts}
                    ></kui-select>
                    <kui-input
                      v-show={
                        !(
                          condition.operator === "isEmpty" ||
                          condition.operator === "isNotEmpty" ||
                          condition.operator === "changed"
                        )
                      }
                      v-model={condition.value}
                    ></kui-input>
                    {/* <Expression /> */}
                  </>
                ) : null}
                <kui-button
                  type="text"
                  icon="kui-icon-minus-circle"
                  onClick={() => handleRemoveCondition(condition, index)}
                ></kui-button>
              </div>
            );
          })}
        </div>
      </div>
    );
  },
});
