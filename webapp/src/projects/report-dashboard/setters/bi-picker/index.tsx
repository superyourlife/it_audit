import { defineComponent } from "vue";
import RedirectTreeSelect from "/@/projects/report-base/redirect/tree-select";

export default defineComponent({
  name: "BiPicker",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  setup(props, { attrs }) {
    return () => {
      return <RedirectTreeSelect v-model={props.modelValue} {...attrs} style="width: 100%" />;
    };
  },
});
