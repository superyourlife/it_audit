import { defineComponent } from "vue";
import ToolItem from "./ToolItem";
import "./index.scss";
import { useToolbarStoreWithOut } from "/@/projects/report-renderer/store/modules/Toolbar";
import { useAppStoreWithOut } from "@/projects/report-renderer/store";
import PdfPageSuit from "./pdf-page-suit";

export default defineComponent({
  name: "Toolbar",
  setup(props) {
    const toolbarStore = useToolbarStoreWithOut();
    const appStore = useAppStoreWithOut();
    const renderToolItem = () => {
      const { items } = toolbarStore.toolbar;
      return items.map((item: any, index) => {
        return <ToolItem item={item} key={index}></ToolItem>;
      });
    };
    return () => {
      return (
        <div class="toolbar-container">
          <div class="toolbar-wrap">
            <div class="toolbar">{renderToolItem()}</div>
            {appStore.isPdf && (
              <div class="pdf-control">
                <PdfPageSuit />
              </div>
            )}
          </div>
        </div>
      );
    };
  },
});
