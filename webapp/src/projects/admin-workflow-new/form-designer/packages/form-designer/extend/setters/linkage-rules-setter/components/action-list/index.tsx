import { defineComponent } from "vue";
import s from "./index.module.scss";
// 保留原有模块初始化和样式副作用。
import "../../../../../../form-lib/utils/schema";
export default defineComponent({
  name: "ActionList",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { emit, expose, slots }) {
    const modelValue = useVModel(props, "modelValue", emit);
    inject("LinkageRulesSetter");

    function handleAddAction() {
      // modelValue.value = [
      //   ...modelValue.value,
      //   {
      //     field: "",
      //     actionType: "",
      //     value: "",
      //   },
      // ]
      modelValue.value.push({
        component: "",
        prop: "",
        field: "",
        actionType: "",
        value: "",
      });
    }

    function handleDeleteAction(index) {
      modelValue.value.splice(index, 1);
    }


    expose({
      // addAction,
    });

    return () => (
      <kui-form class={s["action-list"]}>
        {modelValue.value.map((action, index) => (
          <div class={s["action-item"]}>
            {slots.item ? slots.item(action, index) : null}
            {/* <kui-form-item required>
              <kui-select
                v-model={action.field}
                options={fieldOpts.value}
                onVisibleChange={handleFieldSelectVisibleChange}
              ></kui-select>
            </kui-form-item>
            <kui-form-item required>
              <kui-select v-model={action.actionType} options={actionTypeOpts}></kui-select>
            </kui-form-item>
            <kui-form-item>
              <kui-input v-model={action.value}></kui-input>
            </kui-form-item> */}
            <kui-button
              type="text"
              icon="kui-icon-minus-circle"
              onClick={() => handleDeleteAction(index)}
            ></kui-button>
          </div>
        ))}
        <div>
          <kui-button type="text" icon="kui-icon-plus" onClick={handleAddAction}>
            添加动作
          </kui-button>
        </div>
      </kui-form>
    );
  },
});
