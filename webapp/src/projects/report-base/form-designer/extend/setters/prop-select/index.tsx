import type { Node } from "@szkingdom.koca/lowcode-engine";
import type { PropType } from "vue";
import { defineComponent, ref, getCurrentInstance, inject } from "vue";
import { parseState, getClosestFormNode, getFormModelKey, strToObj } from "../../utils";
import { merge } from "lodash-es";

export default defineComponent({
  name: "PropSelect",
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: String,
      required: true,
    },
    lcNode: {
      type: Object as PropType<Node>,
      required: true,
    },
  },
  setup(props) {
    const { $message } = getCurrentInstance()?.proxy!;
    const options = inject<Ref<any>>("fieldOptionsList", ref<any[]>([]))!;

    let lastValue = "";
    const modelValue = ref("");

    watch(
      () => props.modelValue,
      (val: string) => {
        modelValue.value = val;
        lastValue = val;
      },
      { immediate: true },
    );

    const handleChange = (val) => {
      if (val === lastValue) return;
      if (val === "") {
        modelValue.value = lastValue;
        $message.warning("不允许为空");
        return;
      }
      /**
       * 1. 获取到最近的Form节点
       * 2. 处理Form的model
       * 3. 维护state
       */
      const { lcNode } = props;
      const closestFormNode = getClosestFormNode(lcNode);
      const closestFormKey = getFormModelKey(closestFormNode!);
      const { [closestFormKey]: rootState } = parseState(lcNode.document.schema.state);
      // 不再需要判断字段名是否存在，允许多个表单项使用同一个字段名
      // 必须先判断再设置字段的prop
      if (!isFieldUsedInMetaData(val, lcNode.document.schema)) {
        const obj = strToObj(`${closestFormKey}.${val}`, rootState[lastValue] ?? "");
        const finalObj = merge(rootState, obj[closestFormKey]);
        lcNode.document.setState(closestFormKey, finalObj, true);
      }
      lcNode.props.propsValue.prop = val;
      if (!isFieldUsedInMetaData(lastValue, lcNode.document.schema)) {
        const currentState = parseState(lcNode.document.schema.state);
        delete currentState[closestFormKey][lastValue];
        lcNode.document.setState(closestFormKey, currentState[closestFormKey], true);
      }
      lastValue = val;
      // 更新label
      const label = options.value.find((i) => i.value === val)?.label;
      if (label) {
        lcNode.props.propsValue.label = label;
      }
    };

    function isFieldUsedInMetaData(field, metadata) {
      if (metadata && metadata.props && metadata.props.prop === field) {
        return true;
      }
      if (metadata && metadata.children) {
        for (let i = 0; i < metadata.children.length; i++) {
          if (isFieldUsedInMetaData(field, metadata.children[i])) {
            return true;
          }
        }
      }
      return false;
    }

    return () => {
      return options.value.length ? (
        <kui-select
          options={options.value}
          class="lc-select"
          width="100%"
          v-model={modelValue.value}
          onChange={handleChange}
        ></kui-select>
      ) : (
        <kui-input
          class="lc-input"
          width="100%"
          v-model={modelValue.value}
          onChange={handleChange}
        ></kui-input>
      );
    };
  },
});
