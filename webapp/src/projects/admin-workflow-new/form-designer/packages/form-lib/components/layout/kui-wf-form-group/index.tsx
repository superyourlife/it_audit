/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-11 13:43:16
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-06-22 11:29:03
 * @Description:
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/views/workflow-form/designer/extend/components/layout/form-group/index.tsx
 */
import s from "./index.module.scss";
import { defineComponent } from "vue";
export default defineComponent({
  name: "KuiWfFormGroup",
  // styles,
  props: {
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
      <div class={s["form-group"]}>
        <kui-field title={props.title} closable={props.closable} titleBar={false}>
          {{
            default: () => slots.default?.(),
            title: () => (
              <div>
                <span class={s["form-group-title"]}>{props.title}</span>
                <span class={s["form-group-desc"]} v-html={props.description}></span>
              </div>
            ),
          }}
        </kui-field>
      </div>
    );

  },
});
