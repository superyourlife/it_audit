import { defineComponent } from "vue";
import { useVModel } from "@vueuse/core";
import ActionList from "../action-list";
import ConditionItem from "../condition-item";
export default defineComponent({
  name: "RuleEditor",
  components: {
    ActionList,
    ConditionItem,
  },
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { emit }) {
    const modelValue = useVModel(props, "modelValue", emit);

    const actionListRef = ref(null);




    return () => (
      <kui-form>
        <div>
          <kui-form-item label="规则名称" required>
            <kui-input v-model={modelValue.value.name}></kui-input>
          </kui-form-item>
        </div>
        <div>
          <div>条件</div>
          <condition-item v-model={modelValue.value!.criteria}></condition-item>
        </div>
        <div>
          <div>执行操作</div>
          <action-list ref={actionListRef} v-model={modelValue.value.actions}></action-list>
        </div>
        <div>
          <div>逻辑</div>
        </div>
      </kui-form>
    );
  },
});
