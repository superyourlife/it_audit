/* eslint-disable vue/no-mutating-props */
import { defineComponent } from "vue";
import { Expand, Fold } from "@element-plus/icons-vue";
import { Format, Center } from "./tools";

import "./index.scss";

export default defineComponent({
  name: "GraphTools",
  props: {
    modelValue: {
      type: Boolean,
      default: true,
    },
    state: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const open = ref(true);

    const switchCollapse = () => {
      open.value = !open.value;
      emit("update:modelValue", !props.modelValue);
    };

    return () => {
      return (
        <div class="lg-graph-tools">
          <kui-icon class="icon collapse-icon" onClick={() => switchCollapse()}>
            {open.value ? <Expand /> : <Fold />}
          </kui-icon>

          <div class="main">
            {open.value && <Center />}
            {open.value && <Format />}
          </div>
        </div>
      );
    };
  },
});
