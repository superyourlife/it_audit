/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-11 13:43:16
 * @LastEditors: luoguo
 * @LastEditTime: 2024-10-24 15:14:14
 * @Description:
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/views/workflow-form/designer/extend/components/layout/form-group/index.tsx
 */
import s from "./index.module.scss";
import { defineComponent } from "vue";
export default defineComponent({
  name: "KuiWfmFormGroup",
  // styles,
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    title: {
      type: String,
      default: "",
    },
    description: {
      type: String,
      default: "",
    },
    closable: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { slots }) {
    return () => (
      <div class={s["form-m-group"]}>
        <kui-field title={props.title} closable={props.closable} titleBar={false}>
          {{
            default: () => {
              return slots.default?.().map((item) => {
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
              });
            },
            title: () => (
              <div>
                <span class={s["form-m-group-title"]}>{props.title}</span>
                <span class={s["form-m-group-desc"]} v-html={props.description}></span>
              </div>
            ),
          }}
        </kui-field>
      </div>
    );
  },
});
