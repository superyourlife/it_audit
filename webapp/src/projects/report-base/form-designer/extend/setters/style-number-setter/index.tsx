import { defineComponent } from "vue";
import styles from "./index.module.scss";
export default defineComponent({
  name: "StyleNumberSetter",
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const top = computed({
      get() {
        return props.modelValue.split(" ")[0] ?? 0;
      },
      set(val) {
        emit("update:modelValue", [val, right.value, bottom.value, left.value].join(" "));
      },
    });
    const right = computed({
      get() {
        return props.modelValue.split(" ")[1] ?? 0;
      },
      set(val) {
        emit("update:modelValue", [top.value, val, bottom.value, left.value].join(" "));
      },
    });
    const bottom = computed({
      get() {
        return props.modelValue.split(" ")[2] ?? 0;
      },
      set(val) {
        emit("update:modelValue", [top.value, right.value, val, left.value].join(" "));
      },
    });
    const left = computed({
      get() {
        return props.modelValue.split(" ")[3] ?? 0;
      },
      set(val) {
        emit("update:modelValue", [top.value, right.value, bottom.value, val].join(" "));
      },
    });

    return () => (
      <div class={styles["style-number-setter"]}>
        <div class={styles["style-number-setter-item"]}>
          <label>上</label>
          <kui-number v-model={top.value} text-align="left"></kui-number>
        </div>
        <div class={styles["style-number-setter-item"]}>
          <label>右</label>
          <kui-number v-model={right.value} text-align="left"></kui-number>
        </div>
        <div class={styles["style-number-setter-item"]}>
          <label>下</label>
          <kui-number v-model={bottom.value} text-align="left"></kui-number>
        </div>
        <div class={styles["style-number-setter-item"]}>
          <label>左</label>
          <kui-number v-model={left.value} text-align="left"></kui-number>
        </div>
      </div>
    );
  },
});
