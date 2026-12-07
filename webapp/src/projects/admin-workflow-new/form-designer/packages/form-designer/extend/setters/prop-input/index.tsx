import type { Node } from "@szkingdom.koca/lowcode-engine";
import type { PropType } from "vue";
import { defineComponent, ref, getCurrentInstance } from "vue";
import {
  parseState,
  getClosestFormNode,
  getFormModelKey,
  strToObj,
} from "../../../../form-lib/utils";
import { merge } from "lodash-es";
import { deleteNestedProperty } from "../../../../form-lib/utils/schema";

export default defineComponent({
  name: "PropInput",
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

    let lastValue = "";
    const modelValue = ref("");

    watch(
      () => props.modelValue,
      (val: string) => {
        modelValue.value = val;
        lastValue = val;
      },
      { immediate: true }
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
      const { [closestFormKey]: rootState } = parseState(
        lcNode.document.schema.state
      );
      // 不再需要判断字段名是否存在，允许多个表单项使用同一个字段名
      // 必须先判断再设置字段的prop
      if (!isFieldUsedInMetaData(val, lcNode.document.schema)) {
        const obj = strToObj(
          `${closestFormKey}.${val}`,
          rootState[lastValue] ?? ""
        );
        const finalObj = merge(rootState, obj[closestFormKey]);
        lcNode.document.setState(closestFormKey, finalObj, true);
      }
      lcNode.props.propsValue.prop = val;
      if (!isFieldUsedInMetaData(lastValue, lcNode.document.schema)) {
        const currentState = parseState(lcNode.document.schema.state);
        // 使用新的方法删除多级路径属性
        deleteNestedProperty(currentState[closestFormKey], lastValue);
        lcNode.document.setState(
          closestFormKey,
          currentState[closestFormKey],
          true
        );
      }
      lastValue = val;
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

    return () => (
      <kui-input
        class="lc-input"
        width="100%"
        v-model={modelValue.value}
        onChange={handleChange}
      ></kui-input>
    );
  },
});
