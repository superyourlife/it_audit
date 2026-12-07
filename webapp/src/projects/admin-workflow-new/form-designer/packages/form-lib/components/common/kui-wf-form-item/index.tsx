import { defineComponent, inject } from "vue";
import styles from "./index.module.scss";
import { KuiWfFormItemProps } from "../../../config/index";
export default defineComponent({
  props: KuiWfFormItemProps,
  setup(props, { slots, emit }) {
    const formState = inject("FORM_STATE");

    const isRequired = computed(() => {
      if (!formState || !formState.required?.hasOwnProperty(props.prop)) return props.required;
      return formState.required[props.prop];
    });

    const isVisible = computed(() => {
      if (!formState || !formState.visible?.hasOwnProperty(props.prop)) return true;
      return formState.visible[props.prop];
    });

    return () => (
      <kui-form-item
        class={styles["wf-form-item"]}
        {...props}
        v-show={isVisible.value}
        name={props.prop}
        item-width={props.width}
        required={isRequired.value}
        label={!props.hideLabel ? props.label : ""}
      >
        {slots.default?.()}
      </kui-form-item>
    );
  },
});
