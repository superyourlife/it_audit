import { defineComponent } from "vue";
import type { Node } from "@szkingdom.koca/lowcode-engine";
import type { PropType } from "vue";
import styles from "./index.module.scss";
export default defineComponent({
  name: "WidthSetter",
  emits: ["update:modelValue"],
  props: {
    modelValue: String,
    lcNode: Object as PropType<Node>,
  },
  setup(props, { emit }) {
    const valueList = ["1/4", "1/3", "1/2", "2/3", "3/4", "1"];
    const realValueList = ["25%", "33.333333%", "50%", "66.666667%", "75%", "100%"];

    // const valueMap = new WeakMap();

    // valueList.forEach((item, index) => {
    //   valueMap.set(item, realValueList[index]);
    // });

    const modelValue = computed({
      get() {
        return valueList[realValueList.findIndex((item) => item === props.modelValue)];
      },
      set(val) {
        const realValue = realValueList[valueList.findIndex((item) => item === val)];
        emit("update:modelValue", realValue);
      },
    });

    return () => (
      <kui-radio-group class={styles["width-setter"]} v-model={modelValue.value}>
        <kui-radio-button label="1/4" />
        <kui-radio-button label="1/3" />
        <kui-radio-button label="1/2" />
        <kui-radio-button label="2/3" />
        <kui-radio-button label="3/4" />
        <kui-radio-button label="1" />
      </kui-radio-group>
    );
  },
});
