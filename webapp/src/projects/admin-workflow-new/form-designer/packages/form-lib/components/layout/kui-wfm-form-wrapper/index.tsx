/*
 * @Author: luoguo
 * @Date: 2024-09-13 14:31:48
 * @LastEditTime: 2025-07-01 13:55:02
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, reactive, toRefs } from "vue";
import s from "./index.module.scss";
import { useLinkage } from "../../../hooks/use-linkage";
import { isFunction } from "lodash-es";
import { kuiFormKey } from "@szkingdom.koca/ui";

import { Form as VanForm } from "vant";

export default defineComponent({
  name: "KuiWfmFormWrapper",
  components: {
    VanForm,
  },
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
  setup(props, { slots, attrs, expose }) {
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

    const context = reactive(toRefs(props));
    provide(kuiFormKey, reactive(Object.assign(context, {})));

    expose({
      validate,
      beforeSubmit,
      afterSubmit,
    });
    return () => (
      <div class={s["form-m-wrapper"]}>
        {props.headerVisible ? <div class={s["form-m-title"]}>{props.title}</div> : null}
        <van-form ref={formRef} model={props.model}>
          {slots.default?.().map((item) => {
            if (item && item.children && item.children?.map) {
              return item.children?.map?.((child) => {
                if (child && !child.props["model"]) {
                  child.props["model"] = props.model;
                }
                return child;
              });
            } else if (item && item.props && !item.props["model"]) {
              item.props["model"] = props.model;
            }
            return item;
          })}
        </van-form>
      </div>
    );
  },
});
