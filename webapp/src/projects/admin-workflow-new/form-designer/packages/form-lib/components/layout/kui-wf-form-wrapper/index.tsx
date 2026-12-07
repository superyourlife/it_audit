import { defineComponent, provide } from "vue";
import "./index.scss";
import { useLinkage } from "../../../hooks/use-linkage";
import { isFunction } from "lodash-es";

export default defineComponent({
  name: "KuiWfFormWrapper",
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
    headerVisible: {
      type: Boolean,
      default: true,
    },
    padding: {
      type: String,
      default: "24 40 24 40",
    },
    linkageRules: {
      type: Object,
      default: () => [],
    },
    beforeSubmit: {
      type: Function,
    },
    afterSubmit: {
      type: Function,
    },
    preview: {
      type: Boolean,
    },
  },
  setup(props, { slots, expose }) {
    const formRef = ref(null);

    async function validate(...args) {
      return await formRef.value?.validate?.(...args);
    }

    const padding = computed(() =>
      props.padding
        .split(" ")
        .map((item) => {
          return isNaN(Number(item)) ? item : `${item}px`;
        })
        .join(" "),
    );

    const { formState } = useLinkage(props);

    console.log("formState", formState);

    provide("FORM_STATE", formState);

    /**
     * 在提交前执行的钩子函数
     * @param context 当前流程实例的上下文
     * @returns
     */
    async function beforeSubmit(context) {
      if (isFunction(props.beforeSubmit)) {
        return await props.beforeSubmit(context);
      }
    }

    /**
     * 在提交后执行的钩子函数
     * @param context 当前流程实例的上下文
     * @returns
     */
    async function afterSubmit(context) {
      if (isFunction(props.afterSubmit)) {
        return await props.afterSubmit(context);
      }
    }

    expose({
      validate,
      beforeSubmit,
      afterSubmit,
    });
    return () => (
      <div class={"kui-wf-form-wrapper"}>
        {props.headerVisible ? <div class={"form-title"}>{props.title}</div> : null}
        <div class={"form-content"} style={{ padding: padding.value }}>
          <kui-form
            ref={formRef}
            model={props.model}
            labelWidth={props.labelWidth}
            preview={props.preview}
          >
            {slots.default?.()}
          </kui-form>
        </div>
      </div>
    );
  },
});
