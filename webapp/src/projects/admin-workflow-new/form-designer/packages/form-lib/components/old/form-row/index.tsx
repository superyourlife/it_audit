import { defineComponent } from "vue";
import s from "./index.module.scss";
export default defineComponent({
  name: "FormRow",
  setup(props, { slots }) {
    return () => <div class={s["form-row"]}>{slots.default?.()}</div>;
  },
});
