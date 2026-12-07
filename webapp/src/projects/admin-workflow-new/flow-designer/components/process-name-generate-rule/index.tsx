import { defineComponent, ref, h, resolveComponent } from "vue";
import type { PropType } from "vue";
import InputButton from "../input-button";
import styles from "./index.module.scss";
import dayjs from "dayjs";
import { RULE_ITEMS } from "./const";
type Rule = {
  value: string;
  type: "FIXED" | "DATE_FORMAT" | "USER_NAME" | "PROC_DEF_INFO" | "PROCESS_VARIABLE";
  [propName: string]: any;
};
export default defineComponent({
  props: {
    modelValue: {
      type: Array as PropType<Rule[]>,
      default: () => [] as Rule[],
    },
    processVariables: {
      type: Array as PropType<any[]>,
      default: () => [] as any[],
    },
    variant: {
      type: String,
      default: "fill",
    },
  },
  components: { InputButton },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const dialogVisible = ref(false);

    const ruleItems = computed(() => {
      return RULE_ITEMS.map((item) => {
        if (item.type === "PROCESS_VARIABLE") {
          return {
            ...item,
            props: {
              options: props.processVariables.map((variable) => ({
                label: variable.itemName,
                value: variable.id,
              })),
            },
          };
        }
        return item;
      });
    });

    const ruleResult = ref<Rule[]>([]);

    const previreText = computed(() => {
      const data = ruleResult.value?.length ? ruleResult.value : props.modelValue;
      return data.reduce((prev, cur) => {
        switch (cur.type) {
          case "FIXED":
            return prev + cur.value;
          case "DATE_FORMAT":
            return prev + dayjs().format(cur.value.toUpperCase());
          case "USER_NAME":
            return prev + "${用户名}";
          case "PROC_DEF_INFO":
            return prev + (cur.value === "PROC_DEF_NAME" ? "${流程名称}" : "${流程标识}");
          case "PROCESS_VARIABLE":
            return prev + "${流水号}";
          case "PROCESS_VARIABLE":
            return prev + "${" + cur.value + "}";
        }
      }, "");
    });

    function handleShowDialog() {
      if (Array.isArray(props.modelValue)) {
        ruleResult.value = props.modelValue.map((rule) => {
          const item = ruleItems.value.find((item) => {
            if (rule.value === "processInstanceSeq") {
              return item.aliasType === "PROCESS_INSTANCE_SEQ";
            }
            return rule.type === item.type && item.aliasType !== "PROCESS_INSTANCE_SEQ";
          });
          return {
            ...item,
            value: rule.value,
          };
        });
      } else {
        ruleResult.value = [];
      }
      dialogVisible.value = true;
    }

    function handleAddRule(item) {
      ruleResult.value.push(Object.assign({}, item, { value: item.defaultVal }));
    }

    function handleDeleteRule(index: number) {
      ruleResult.value.splice(index, 1);
    }

    function handleConfirm() {
      const newVal = ruleResult.value.map((rule) => ({ type: rule.type, value: rule.value }));
      emit("update:modelValue", newVal);
      dialogVisible.value = false;
    }

    return () => (
      <>
        <input-button
          icon="kui-icon-operation"
          mold-props={{ modelValue: previreText.value, showTooltip: true, variant: props.variant }}
          onBtnClick={handleShowDialog}
        />
        <kui-dialog
          class={styles["process-name-generate-rule-dialog"]}
          v-model={dialogVisible.value}
          title="流程实例名称生成规则"
          ok-callback={handleConfirm}
          width="900px"
        >
          <div class={styles["rule-wrapper"]}>
            <div class={styles["preview-text"]}>
              <span>预览：</span>
              <span class={styles["preview-text-value"]}>
                {ruleResult.value.length ? previreText.value : "请设置规则后自动生成预览"}
              </span>
            </div>
            <div class={styles["rule-list"]}>
              {ruleItems.value.map((item) => (
                <div class={styles["rule-item"]} onClick={() => handleAddRule(item)}>
                  <i class={item.icon}></i>
                  <span>{item.typeName}</span>
                </div>
              ))}
            </div>
          </div>
          <div class={styles["rule-result"]}>
            {ruleResult.value.length ? (
              <kui-draggable
                list={ruleResult.value}
                animation={500}
                handle={`.${styles["drag-icon"]}`}
              >
                {{
                  default: ({ element, index }) => (
                    <div class={styles["rule-item"]}>
                      <div class={styles["rule-item-cell"]}>
                        <div class={styles["rule-item-label"]}>
                          <i class={["kui-icon-drag", styles["drag-icon"]]}></i>
                          <i
                            class={["kui-icon-minus-circle", styles["delete-icon"]]}
                            onClick={() => handleDeleteRule(index)}
                          ></i>
                          <span>{element.typeName}</span>
                        </div>
                      </div>
                      <div class={styles["rule-item-options"]}>
                        {h(resolveComponent(element.mold), {
                          ...element.props,
                          modelValue: element.value,
                          "onUpdate:modelValue": (value) => (element.value = value),
                        })}
                      </div>
                    </div>
                  ),
                }}
              </kui-draggable>
            ) : (
              <div class={styles.empty}>
                <div class={styles["empty-bg"]}></div>
                <div class={styles["empty-text"]}>点击以上构成项，进行设置</div>
              </div>
            )}
          </div>
        </kui-dialog>
      </>
    );
  },
});
