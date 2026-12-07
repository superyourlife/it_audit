import { onMounted, onBeforeUnmount } from "vue";
import { initSheet } from "./init";
import { useAppStoreWithOut } from "../../store";
import { useHyperlinkStoreWithOut } from "../../store/modules/Hyperlink";

export default defineComponent({
  name: "SheetCanvas",
  setup() {
    const container = ref(null);
    let univerAPI;
    const appStore = useAppStoreWithOut();
    const HyperlinkStore = useHyperlinkStoreWithOut();
    let unitId;

    onMounted(() => {
      const { univerAPI: api, unitId: id } = initSheet({
        containerRef: container,
        sheetMetadata: appStore.workbookData,
        // sheetMetadata: defaultSchema,
        showFooter: appStore.showFooter,
      });
      univerAPI = api;
      unitId = id;

      // 初始化定位
      const box = container.value?.getBoundingClientRect();
      HyperlinkStore.setCanvas({
        top: box?.top,
        left: box?.left,
      });
    });

    watch(
      () => appStore.workbookData,
      (sheetMetadata) => {
        univerAPI.disposeUnit(unitId);
        const workbook = univerAPI.createUniverSheet(sheetMetadata);
        unitId = workbook.id;
        const permission = univerAPI.getPermission();
        const workbookEditablePermission =
          permission.permissionPointsDefinition.WorkbookEditablePermission;
        permission.setWorkbookPermissionPoint(workbook.id, workbookEditablePermission, false); // 禁止编辑
      },
    );

    onBeforeUnmount(() => {
      univerAPI = null;
    });

    return () => <div ref={container} class="sheet-container" style={appStore.sheetStyle} />;
  },
});
