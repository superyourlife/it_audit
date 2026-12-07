import { defineComponent, provide, inject } from "vue";
import { ArrowDownBold, ArrowUpBold } from "@element-plus/icons-vue";
import "./index.scss";
import { useLinkage } from "../../utils";
import { isFunction } from "lodash-es";

export default defineComponent({
  name: "KuiWfFormWrapper",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    labelWidth: {
      type: Number,
      default: 120,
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
    preview: {
      type: Boolean,
    },
    isDesign: {
      type: Boolean,
      default: false,
    },
    size: {
      type: String,
      default: "",
    },
    isCollapsed: {
      type: Boolean,
      default: true,
    },
  },
  emits: ["submit", "reset"],
  setup(props, { emit, slots, expose }) {
    const lowcodeCtx = inject<any>("$LC_CTX_KEY$", {});
    const formRef = ref<any>(null);
    const isCollapsed = ref<any>(props.isCollapsed);

    const padding = computed(() =>
      props.padding
        .split(" ")
        .map((item) => {
          return isNaN(Number(item)) ? item : `${item}px`;
        })
        .join(" "),
    );

    // 当select选择了autoSelect时，如果低码Renderer同时提供了参数state={{ form: props.initFormState }}进行初始化
    // 会导致引用丢失，autoSelect失效，因此需要取得form_init进行初始化
    Object.assign(props.model, lowcodeCtx?.state?.form_init || {});

    const { formState } = useLinkage(props);

    provide("FORM_STATE", formState);

    async function validate(...args) {
      return await formRef.value?.validate?.(...args);
    }

    const queryForm = async () => {
      try {
        const valid = await formRef.value.validate();
        if (valid) {
          const r = await beforeSubmit(props.model);
          emit("submit", r);
        }
      } catch (error) {
        // 校验失败，展开折叠，方便用户查看错误信息
        isCollapsed.value = false;
      }
    };

    const resetForm = () => {
      formRef.value.resetFields();
      emit("reset", props.model);
    };

    async function beforeSubmit(context) {
      if (isFunction(props.beforeSubmit)) {
        return await props.beforeSubmit(context);
      }
      return context;
    }

    const toggleMoreCondition = async () => {
      isCollapsed.value = !isCollapsed.value;
    };

    expose({
      validate,
      beforeSubmit,
    });

    return () => {
      return (
        <div class={"kui-wf-form-wrapper"}>
          <div class={"form-content"} style={{ padding: padding.value }}>
            <kui-form
              size={props.size}
              ref={formRef}
              model={props.model}
              labelWidth={props.labelWidth}
              preview={props.preview}
              class={{ "collapse-form": !props.isDesign && isCollapsed.value }}
            >
              {slots.default?.()}
            </kui-form>
            <div>
              <kui-button onClick={queryForm} type="primary" size={props.size}>
                查询
              </kui-button>
              <kui-button onClick={resetForm} type="default" size={props.size}>
                重置
              </kui-button>
              <kui-button
                type="default"
                icon={isCollapsed.value ? ArrowDownBold : ArrowUpBold}
                onClick={toggleMoreCondition}
                size={props.size}
              />
            </div>
          </div>
        </div>
      );
    };
  },
});
