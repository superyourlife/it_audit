import { defineComponent, computed } from "vue";

export default defineComponent({
  name: "KuiWfDialog",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    modelValue: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
      default: "标题",
    },
    showClose: {
      type: Boolean,
      default: true,
    },
    showOkBtn: {
      type: Boolean,
      default: true,
    },
    showCancelBtn: {
      type: Boolean,
      default: true,
    },
    showFooter: {
      type: Boolean,
      default: true,
    },
    okCallback: {
      type: Function,
      default: () => {},
    },
    cancelCallback: {
      type: Function,
      default: () => {},
    },
    okBtnProps: {
      type: Object,
      default: () => ({}),
    },
    cancelBtnProps: {
      type: Object,
      default: () => ({}),
    },
    labelWidth: {
      type: Number,
      default: 120,
    },
  },
  setup(props, { attrs, slots }) {
    const btns = computed(() => [
      {
        key: "cancel",
        text: "取消",
        type: "default",
        ...props.cancelBtnProps,
      },
      {
        key: "ok",
        text: "确定",
        ...props.okBtnProps,
      },
    ]);

    return () => (
      <kui-dialog
        {...attrs}
        {...props}
        v-model={props.modelValue}
        title={props.title}
        btns={btns.value}
      >
        <kui-form style={{ minHeight: "100px" }} model={props.model} label-width={props.labelWidth}>
          {slots.default?.()}
        </kui-form>
      </kui-dialog>
    );
  },
});
