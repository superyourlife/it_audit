import { defineComponent } from "vue";
import { get, set } from "lodash-es";
import { CircleCheckFilled } from "@szkingdom.koca/icons-vue";
import { Dropdown, Menu, MenuItem, SubMenu } from "ant-design-vue";
import "./index.scss";

export default defineComponent({
  name: "ReportsDropdown",
  props: {
    options: {
      type: Array,
      default: () => [],
    },
    field: {
      type: Object,
      default: () => ({}),
    },
    selectedKeys: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["command"],
  setup(props, { slots, emit }) {
    // 是否应该展示勾选按钮
    const isChecked = (pNodes, current: any) => {
      if (current.isCmd) return false;
      const key = pNodes.map((i) => i.value).join(".") || current.key;
      return get(props.field, key) === current.value;
    };

    // 更新值
    const updateValue = (pNodes, current: any) => {
      if (current.isCmd) {
        emit("command", current.value);
      }
      const key = pNodes.map((i) => i.value).join(".") || current.key;
      if (!key) return;
      set(props.field, key, get(props.field, key) === current.value ? "" : current.value);
    };

    // 递归渲染菜单项
    const renderMenu = (options, pNodes: any[] = []) => {
      return options.map((item) => {
        if (item.children && item.children.length > 0) {
          const newPNodes = [...pNodes, { ...item }];
          return (
            <SubMenu key={item.value} title={item.label} disabled={item.disabled}>
              {renderMenu(item.children, newPNodes)}
            </SubMenu>
          );
        }
        return (
          <MenuItem
            key={item.value + item.key}
            disabled={item.disabled}
            onClick={() => updateValue(pNodes, item)}
          >
            <div style="display: flex; align-items: center;">
              {isChecked(pNodes, item) && (
                <kui-icon style="margin-right: 5px; color: var(--el-color-primary)">
                  <CircleCheckFilled />
                </kui-icon>
              )}
              <span>{item.label}</span>
            </div>
          </MenuItem>
        );
      });
    };
    return () => {
      return (
        <Dropdown overlayClassName="bi-dropdown-menu">
          {{
            default: () => slots.default?.(),
            overlay: () => <Menu>{renderMenu(props.options, [])}</Menu>,
          }}
        </Dropdown>
      );
    };
  },
});
