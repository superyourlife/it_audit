import { defineComponent } from "vue";
import s from "./index.module.scss";

export default defineComponent({
  name: "FormWrapper",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    title: {
      type: String,
      default: "表单标题",
    },
    labelWidth: {
      type: Number,
      default: 120,
    },
  },
  setup(props, { slots, expose }) {
    const formRef = ref(null);

    async function validate(...args) {
      return await formRef.value?.validate?.(...args);
    }

    expose({
      validate,
    });
    return () => (
      <div class={s["form-wrapper"]}>
        <div class={s["form-title"]}>{props.title}</div>
        <div class={s["form-content"]}>
          <kui-form ref={formRef} model={props.model} labelWidth={props.labelWidth}>
            {slots.default?.()}
          </kui-form>
        </div>
      </div>
    );
  },
});
