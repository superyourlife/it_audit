import { defineComponent, getCurrentInstance } from "vue";
import { getCustomBtnCallbackServiceIns } from "/@/projects/report-spreadsheet/components/toolbar/custom/callbackService";
import { useAppStoreWithOut } from "/@/projects/report-renderer/store";

export default defineComponent({
  name: "Custom",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const customServiceIns = getCustomBtnCallbackServiceIns();
    const appStore = useAppStoreWithOut();
    const instance = getCurrentInstance();
    const handleClick = () => {
      const config = props.item.config;
      const action = customServiceIns.getAction(config.action);
      action?.click?.(props.item, appStore.workbookData, instance?.appContext);
    };
    return () => {
      const { item } = props;
      return (
        <div class="custom tool-item" onClick={handleClick}>
          {item.icon && <i class={item.icon} style="margin-right:4px;" />}
          {item.label && <span>{item.label}</span>}
        </div>
      );
    };
  },
});
