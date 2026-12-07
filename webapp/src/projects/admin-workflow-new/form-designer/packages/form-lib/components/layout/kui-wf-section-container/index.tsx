/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-11 13:43:16
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-06-22 11:29:03
 * @Description:
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/views/workflow-form/designer/extend/components/layout/form-group/index.tsx
 */
import { useProcess } from "@/projects/admin-workflow-new/form-extends/utils/form";
import s from "./index.module.scss";
import { defineComponent } from "vue";
export default defineComponent({
  name: "KuiWfSectionContainer",
  // styles,
  props: {
    label: {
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
    Init: {
      type: Function,
      default: () => {},
    },
  },
  setup(props, { slots }) {
    console.log("section", props);
    const { ctx } = useProcess();
    onMounted(() => {
      console.log("section ctx", ctx);
      if (props.Init && typeof props.Init === "function") {
        props.Init();
      }
    });

    return () => (
      <div class={s["section-container"]}>
        <kui-field title={props.label} closable={props.closable} hairline={false}>
          {{
            default: () => slots.default?.(),
            label: () => (
              <div>
                <span class={s["section-title"]}>{props.label}</span>
                <span class={s["section-desc"]} v-html={props.description}></span>
              </div>
            ),
          }}
        </kui-field>
      </div>
    );
  },
});
