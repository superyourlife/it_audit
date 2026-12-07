import { defineComponent, type PropType } from "vue";
import ActionList from "../../action-list";
import ConditionItem from "../../condition-item";
import fieldSelect from "../../field-select";
import LogicTranslate from "../../logic-translate";
import type { Rule } from "../../../type";
import s from "./index.module.scss";
export default defineComponent({
  name: "RuleEditor",
  components: {
    ActionList,
    ConditionItem,
    fieldSelect,
    LogicTranslate,
  },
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
    const formRef = ref(null);
    const rule = ref<Rule | null>(null);
    const visible = ref(false);

    const actionTypeOpts = {
      required: [
        {
          label: "必填",
          value: "required",
        },
        {
          label: "不必填",
          value: "notRequired",
        },
      ],
      visible: [
        {
          label: "显示",
          value: "show",
        },
        {
          label: "隐藏",
          value: "hide",
        },
      ],
      disabled: [
        {
          label: "启用",
          value: "enable",
        },
        {
          label: "禁用",
          value: "disable",
        },
      ],
    };

    function open(data) {
      visible.value = true;
      rule.value = data;
    }

    async function handleConfirm() {
      await formRef.value?.validate?.();
      visible.value = false;
      emit("confirm", rule.value);
    }

    expose({
      open,
    });

    return () => (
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
                    <field-select v-model={action.field} withoutSubFields={true}></field-select>
                    <kui-select
                      v-model={action.actionType}
                      options={actionTypeOpts[props.ruleType]}
                    ></kui-select>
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
    );
  },
});
