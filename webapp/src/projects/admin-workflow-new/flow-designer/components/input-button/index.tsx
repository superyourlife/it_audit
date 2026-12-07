/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-20 14:46:15
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-25 14:59:50
 * @Description: 基础组件- 输入框按钮
 * @FilePath: /web/src/projects/admin-workflow-new/flow-designer/components/input-button/index.tsx
 */
import { defineComponent } from "vue";
import "./index.scss";
export default defineComponent({
  name: "InputButton",
  emits: ["btn-click", "clear"],
  props: {
    moldProps: {
      type: Object,
      default: () => ({}),
    },
    buttonProps: {
      type: Object,
      default: () => ({}),
    },
    icon: {
      type: String,
      default: "",
    },
    variant: {
      type: String,
      default: "fill",
    },
  },
  setup(props, { emit }) {
    return () => (
      <kui-input
        class="input-button"
        {...props.moldProps}
        onClick={() => emit("btn-click")}
        clearable
        onClear={() => emit("clear")}
      >
        {{
          append: () => (
            <kui-icon
              class={props.icon}
              style="color: var(--el-text-color-secondary);"
              onClick={() => emit("btn-click")}
            ></kui-icon>
          ),
        }}
      </kui-input>
    );
  },
});
