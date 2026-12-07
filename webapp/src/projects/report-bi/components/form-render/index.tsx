import { defineComponent, onMounted, onBeforeUnmount, ref } from "vue";
import { Renderer } from "@szkingdom.koca/lowcode-engine";
import { useGlobalContent } from "/@/projects/report-base/form-designer/global-local";
import { formInstance } from "/@/projects/report-base/form-designer/extend";
import { mitt } from "/@/projects/report-bi/utils/events";

export default defineComponent({
  name: "FormRenderer",
  props: {
    schema: {
      type: String,
      default: "",
    },
    initFormState: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["submit"],
  setup(props, { emit }) {
    const key = ref(0);
    const components = formInstance.getComponents();
    const globalContent = useGlobalContent();

    const handleSubmit = (form) => {
      emit("submit", form);
    };

    const reRender = () => key.value++;

    onMounted(() => {
      mitt.on("reRenderForm", reRender);
    });

    onBeforeUnmount(() => {
      mitt.off("reRenderForm", reRender);
    });

    return () => {
      const schema = JSON.parse(props.schema);
      return (
        props.schema && (
          <Renderer
            key={key.value}
            schema={schema}
            onSubmit={handleSubmit}
            state={{ form_init: props.initFormState }}
            globalContent={globalContent}
            components={components}
            style="background: #fff"
          />
        )
      );
    };
  },
});
