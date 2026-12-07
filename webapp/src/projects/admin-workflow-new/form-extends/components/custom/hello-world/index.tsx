import { defineComponent } from "vue";
import { useForm, useProcess } from "@/projects/admin-workflow-new/form-extends/utils/form";
import { ComponentHoc } from "../../../utils/component";

const HelloWorld = defineComponent({
  name: "HelloWorld",
  props: {
    prop: {
      type: String,
      default: "",
    },
    subFields: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { expose }) {
    console.log(props);
    const { form, val: model } = useForm(props);
    const { processInfo } = useProcess();

    return () => (
      <div>
        <kui-input v-model={model.value} />
      </div>
    );
  },
});

export default ComponentHoc(HelloWorld);
