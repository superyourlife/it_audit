import { defineComponent } from "vue";
import type { Rule } from "../../../type";
import s from "./index.module.scss";
import ActionList from "../../action-list";
import ConditionItem from "../../condition-item";
import FieldSelect from "../../field-select";
import LogicTranslate from "../../logic-translate";
import ApiEditor from "../../api-editor";
import { cloneDeep } from "lodash-es";
export default defineComponent({
  name: "RuleEditorA",
  components: { ActionList, LogicTranslate, ConditionItem, FieldSelect, ApiEditor },
  emits: ["confirm"],
  props: {
    rule: {
      type: Object as PropType<Rule>,
      default: () => ({}),
    },
    visible: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
      default: "新建规则",
    },
    ruleType: {
      type: String,
      required: true,
    },
  },
  setup(props, { emit, expose }) {
    const visible = ref(false);
    const rule = ref<Rule | null>(null);

    const formRef = ref(null);

    const actionTypeOpts = [
      {
        label: "设置表单数据",
        value: "set",
      },
      {
        label: "设置页面数据",
        value: "updateState",
      },
      {
        label: "调用接口",
        value: "fetch",
      },
    ];

    const sourceTypeOpts = [
      {
        label: "固定值",
        value: "fixed",
      },
      {
        label: "调用接口",
        value: "api",
      },
    ];

    const setTypeOptions = [
      {
        label: "固定值",
        value: "fixed",
      },
      {
        label: "表达式",
        value: "expression",
      },
    ];

    const apiDialogVisible = ref(false);

    async function handleConfirm() {
      await formRef.value?.validate?.();
      visible.value = false;
      emit("confirm", rule.value);
    }

    function open(data) {
      visible.value = true;
      rule.value = data;
    }

    const apiInfo = ref({});

    const currentAction = ref(null);
    const currentActionIndex = ref(null);
    function handleOpenApiDialog(action, index) {
      apiDialogVisible.value = true;
      currentAction.value = action;
      currentActionIndex.value = index;
      apiInfo.value = action.apiInfo ? cloneDeep(action.apiInfo) : {};
    }

    function handleSetApiInfo() {
      console.log(rule.value);
      apiDialogVisible.value = false;
      rule.value!.actions[currentActionIndex.value!].apiInfo = cloneDeep(apiInfo.value);
    }
    expose({
      open,
    });

    return () => (
      <>
        <kui-dialog
          v-model={visible.value}
          title={props.title}
          width="60%"
          ok-callback={handleConfirm}
        >
          <kui-form ref={formRef} model={rule.value}>
            <kui-form-item label="规则名称" required prop="name">
              <kui-input v-model={rule.value!.name}></kui-input>
            </kui-form-item>
            <div>
              <div class={s["sub-title"]}>条件</div>
              <condition-item v-model={rule.value!.criteria}></condition-item>
            </div>
            <div>
              <div class={s["sub-title"]}>执行操作</div>
              <action-list v-model={rule.value!.actions}>
                {{
                  item: (action, index) => (
                    <div class={s["action-item"]}>
                      <kui-form-item required>
                        <kui-select
                          v-model={action.actionType}
                          options={actionTypeOpts}
                          style="width: 140px;"
                        ></kui-select>
                      </kui-form-item>
                      {action.actionType === "set" ? (
                        <>
                          <FieldSelect v-model={action.field} />
                          <kui-form-item>
                            <kui-select
                              style="width: 80px"
                              options={setTypeOptions}
                              v-model={action.type}
                            />
                          </kui-form-item>
                          <kui-form-item>
                            <kui-input
                              v-model={action.value}
                              placeholder={action.type === "expression" ? "例如ctx.state.form" : ""}
                            ></kui-input>
                          </kui-form-item>
                        </>
                      ) : null}
                      {action.actionType === "updateState" ? (
                        <>
                          <FieldSelect v-model={action.field} type="page" />
                          <kui-select
                            v-model={action.sourceType}
                            options={sourceTypeOpts}
                            style="width: 100px;"
                          ></kui-select>
                          {action.sourceType === "fixed" ? (
                            <kui-input v-model={action.value}></kui-input>
                          ) : (
                            <kui-button onClick={() => handleOpenApiDialog(action, index)}>
                              设置接口数据
                            </kui-button>
                          )}
                        </>
                      ) : null}
                      {action.actionType === "fetch" ? (
                        <kui-button onClick={() => handleOpenApiDialog(action, index)}>
                          设置接口数据
                        </kui-button>
                      ) : null}

                      {/*  */}
                    </div>
                  ),
                }}
              </action-list>
            </div>
            <div>
              <div class={s["sub-title"]}>逻辑</div>
              <LogicTranslate rule={rule.value} />
            </div>
          </kui-form>
        </kui-dialog>
        <kui-dialog
          width="50%"
          title="设置接口数据"
          v-model={apiDialogVisible.value}
          ok-callback={handleSetApiInfo}
        >
          <ApiEditor v-model={apiInfo.value} />
        </kui-dialog>
      </>
    );
  },
});
