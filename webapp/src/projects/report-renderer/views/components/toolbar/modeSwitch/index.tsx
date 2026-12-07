import { useAppStoreWithOut } from "/@/projects/report-renderer/store";
import { defineComponent } from "vue";
import { useI18n } from "vue-i18n";

export default defineComponent({
  name: "ModeSwitch",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const appStore = useAppStoreWithOut();
    const { t } = useI18n();
    const items = [
      {
        label: t("menu.mode.excel"),
        icon: "kui-icon-excel",
        value: "excel",
      },
      {
        label: t("menu.mode.pdf"),
        icon: "kui-icon-document",
        value: "pdf",
      },
    ];
    const renderDefault = () => {
      const index = appStore.isPdf ? 1 : 0;
      const menu = items[index];
      const { item } = props;
      return (
        <span>
          {menu.icon && <i class={menu.icon} style="margin-right:4px;" />}
          {item.label && <span>{item.label}</span>}
        </span>
      );
    };

    const active = computed(() => {
      return appStore.isPdf ? "pdf" : "excel";
    });

    const handleCommand = (command) => {
      appStore.setWorkbookMode(command);
    };

    return () => {
      return (
        <div class="mode-switch tool-item">
          <kui-dropdown
            items={items}
            onCommand={handleCommand}
            v-slots={{
              default: renderDefault,
              dropdown() {
                return (
                  <el-dropdown-menu class="kui-dropdown-menu">
                    {items?.map((item: any, idx) => {
                      const value = item.value;
                      const label = item.label;
                      const dropdownItemProps = {
                        command: value,
                        divided: item.divided,
                        icon: item.icon,
                      };
                      return (
                        <el-dropdown-item key={`item${idx}`} {...dropdownItemProps}>
                          <i
                            class="kui-icon-check "
                            style={{
                              visibility: active.value == value ? "visible" : "hidden",
                              marginRight: "6px",
                            }}
                          ></i>
                          <i class={[item.icon, "dropdown-item-icon"]}></i>
                          {label}
                        </el-dropdown-item>
                      );
                    })}
                  </el-dropdown-menu>
                );
              },
            }}
          >
            {renderDefault()}
          </kui-dropdown>
        </div>
      );
    };
  },
});
