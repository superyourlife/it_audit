import { defineComponent } from "vue";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
import { isString } from "lodash-es";

export const ComponentItem = defineComponent({
  name: "ComponentItem",
  props: {
    component: {
      type: Object,
    },
  },
  setup(props) {
    const { component } = props;
    const editor = getEditor();
    const onMouseDown = async (e: MouseEvent, data: any) => {
      // 只处理鼠标左键事件
      if (e.button !== 0) return;

      editor.get("designer").dragon.boost(
        {
          type: "nodedata",
          data: { schema: JSON.parse(data.sectionMeta) },
        },
        e
      );
    };
    return () => {
      return (
        <el-tooltip
          class="box-item"
          effect="light"
          show-after={1000}
          content={component && `组件名： ${component.label}`}
          placement="top-start"
        >
          <div
            class="lc-sec-component-asset-item"
            onMousedown={(e) => onMouseDown(e, component)}
          >
            <div class="lc-component-asset-item-icon">
              <lc-svg-icon
                name={
                  isString(component?.icon) ? component?.icon : "asset-collapse"
                }
              />
            </div>
            <span class="lc-component-asset-item-label">
              {component?.label ?? component?.componentName}
            </span>
          </div>
        </el-tooltip>
      );
    };
  },
});
