import {
  defineComponent,
  provide,
  reactive,
  computed,
  onMounted,
  ref,
  watch,
  defineAsyncComponent,
} from "vue";
import { set, debounce } from "lodash-es";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useRoute } from "vue-router";
import { getPageMeta, savePageMeta } from "/@/projects/report-dashboard/api";
import DesignerLayout from "/@/projects/report-dashboard/components/designer-layout";
import FixedDesigner from "/@/projects/report-dashboard/components/fixed-renderer";
import GridRenderer from "/@/projects/report-dashboard/components/grid-renderer";
import SettingsPane from "/@/projects/report-dashboard/components/settings-pane";
import ComponentsList from "/@/projects/report-dashboard/components/components-list";
import Layer from "/@/projects/report-dashboard/components/fixed-layer";
import DesignerHeader from "./components/header";
import DataPanel from "./components/dataPanel";
import { useCodeViewer } from "@/projects/report-dashboard/utils/useCodeViewer";
import { generateFullCode, materialKeyOf } from "../../utils";
import { useEvents, emitForceRender } from "../../utils/useEvents";
import { useCompConfig } from "../../utils/components";
import { useUnload } from "../../utils/useUnload";
import { usePanelControl } from "/@/projects/report-dashboard/components/designer-layout/usePanelControl";
import "./index.scss";

const hasAiModule = (__APP_INFO__ as any).kocaPkg?.modules?.find?.(
  (i) => i.name === "admin-ai-common-agent",
);
const AiAssist = hasAiModule
  ? defineAsyncComponent(() => import("../../ai-common-agent-extends/ai-assist"))
  : null;

export default defineComponent({
  name: "designer",
  setup() {
    const appConfig: any = (window as any)?.__PRODUCTION__KOCA__CONF__?.APP_CONFIG;
    const { t } = useI18n();
    const route: any = useRoute();
    const { handleOpenCodeDialog, renderCodeViewer } = useCodeViewer();

    const state = ref<any>({
      pickType: "",
      pickCompName: "",
      pickModel: {},
      tempModel: {},
      pickId: "",
      compConfig: {},
      curTab: "data",
    });
    const biState = reactive({
      layout: [] as any[],
      settings: {} as any,
    });
    const { subTitle, setOldState } = useUnload(biState);
    const { getCompConfig } = useCompConfig(
      null,
      computed(() => biState.settings),
      t,
    );
    const loading = ref(false);
    const designer = ref();
    const componentListRef = ref();
    const forceRenderKey = ref(0);
    const debouncedSettings = ref(null);
    useEvents("designer", {
      forceRender() {
        forceRenderKey.value++;
      },
    });
    // 使用 usePanelControl hook 管理面板控制逻辑
    const { panelsControl, panels, handleTogglePanel } = usePanelControl(
      () => [
        {
          label: t("reportDashboard.designerLayout.globalSettings"),
          value: "globalSetting",
          group: "right",
          width: 250,
        },
        {
          label: t("reportDashboard.designerLayout.componentProperties"),
          value: "settings",
          disabled: !state.value.pickId,
          subTitle: () => {
            if (!state.value.pickCompName) return null;
            return <kui-tag style="margin-left: 4px">{state.value.pickCompName}</kui-tag>;
          },
          group: "right",
          width: 250,
        },
        {
          label: t("reportDashboard.designerLayout.data"),
          value: "dataset",
          disabled: !state.value.pickId || state.value.compConfig?.dataPanel === false,
          width: 160,
        },
        {
          hideBtn: true,
          label: t("reportDashboard.designerLayout.componentsPanel"),
          value: "components",
          left: true,
          hideHeader: true,
          width: 250,
        },
        hasAiModule &&
          appConfig?.ENABLE_REPORT_DASHBOARD_AI && {
            label: t("reportDashboard.designerLayout.aiAssist"),
            disabled: !state.value.pickId || state.value.compConfig?.dataPanel === false,
            value: "ai",
            group: "right",
            width: 400,
          },
        dashboardMeta.value.isFixed && {
          label: t("reportDashboard.designerLayout.layers"),
          value: "layer",
          left: true,
          hideBtn: true,
          width: 250,
        },
      ],
      {
        globalSetting: true,
        components: true,
        layer: true,
      },
    );

    const layout = computed(() => biState.layout);

    const dashboardMeta = computed(() => {
      // 给常用尺寸添加默认缩放比例 1080P 2K 4K
      const defaultScaleMap = {
        1920: 0.5,
        2560: 0.4,
        3840: 0.25,
      };
      return {
        isFixed: biState.settings?.isFixed ?? false,
        width: biState.settings?.width ?? 1920,
        height: biState.settings?.height ?? 1080,
        defaultScale: defaultScaleMap[biState.settings?.width ?? 1920] ?? 0.5,
      };
    });

    const customSave = async () => {
      const payload = JSON.parse(JSON.stringify(biState));
      if (designer.value?.getExtraSettings) {
        set(payload, "settings.design.reference", designer.value.getExtraSettings());
      }
      await savePageMeta({
        id: route.query.pageId,
        meta: JSON.stringify(payload),
      });
      setOldState(payload);
      ElMessage.success(t("reportDashboard.designerLayout.saveSuccess"));
    };

    const init = async () => {
      const id = route.query.pageId;
      if (!id) return;

      try {
        loading.value = true;
        const { data } = await getPageMeta({
          id: id,
        });
        const r = JSON.parse(data || "{}");
        Object.assign(biState, r);
        if (!biState?.settings?.theme) {
          set(biState, "settings.theme", biState.settings.isFixed ? "dark-fixed" : "light");
        }
        afterInit();
        setOldState(biState, true);
      } finally {
        loading.value = false;
      }
    };
    const afterInit = () => {
      setupGridDesigner();
      // 如果不是大屏 && layout没有初始化drop元素，添加该元素
      // 如果是大屏，避免存在异常的drop元素
      if (!dashboardMeta.value.isFixed) {
        if (!biState.layout.some((i) => i.i === "drop")) {
          biState.layout.unshift({
            i: "drop",
            x: 0,
            y: 0,
            w: 0,
            h: 0,
            show: false,
            moved: false,
            config: { componentType: "placeholder" },
          });
        }
      } else {
        biState.layout = biState.layout.filter((i) => i.i !== "drop");
        // 初始化时确保层级z从大到小排列，并重新设定Z值
        biState.layout.sort((a, b) => (b.z || 0) - (a.z || 0));
        let maxZIndex = biState.layout.length;
        biState.layout.forEach((item) => {
          item.z = maxZIndex--;
        });
      }
    };

    const customRefresh = () => {
      forceRenderKey.value++;
    };

    const exportCode = async () => {
      handleOpenCodeDialog(generateFullCode(biState, dashboardMeta.value.isFixed));
    };

    const handleNodeChange = (nodeItem, noToggle = false) => {
      state.value.pickId = nodeItem?.i;
      state.value.pickModel = nodeItem?.config || {};
      state.value.pickType = materialKeyOf(nodeItem?.config?.componentType);
      state.value.tempModel = nodeItem || {};
      state.value.compConfig = getCompConfig(state.value.pickType);
      // 兼容大屏的layerTitle
      if (dashboardMeta.value.isFixed && nodeItem && !nodeItem.layerTitle) {
        nodeItem.layerTitle = nodeItem?.config?.title || "";
      }
      let openStatus = !!state.value.pickId;
      if (noToggle) {
        return;
      }
      // 存在选中节点时，隐藏全局配置，但是不存在选择节点时，不打开全局配置
      if (nodeItem) {
        state.value.pickCompName = componentListRef.value.getComponentName(nodeItem?.config);
        handleTogglePanel("globalSetting", false);
      } else {
        state.value.pickCompName = null;
      }
      handleTogglePanel("settings", openStatus);
      // 如果组件不支持数据面板，切换tab到设置
      if (!state.value.compConfig?.dataPanel) {
        state.value.curTab = "setting";
        openStatus = false;
      }
      handleTogglePanel("dataset", openStatus);
    };

    const setupGridDesigner = () => {
      debouncedSettings.value = { ...biState.settings };
    };

    const handleLayerPick = (nodeItem) => {
      designer.value.setActive(null, nodeItem, true);
    };

    const debounceUpdateSettings = debounce(() => {
      setupGridDesigner();
    }, 300);

    watch(() => biState.settings, debounceUpdateSettings, {
      deep: true,
    });

    onMounted(() => {
      init();
    });

    provide("t", t);
    provide("settings", debouncedSettings);
    provide("layout", layout);
    provide("getDashboardSchema", () => {
      return biState;
    });
    provide("setDashboardSchema", (o) => {
      if (!!biState.settings?.isFixed !== !!o?.settings?.isFixed) {
        throw new Error(t("reportDashboard.designerLayout.importDifferentTypeError"));
      }
      // 导入时避免settings中的配置影响导入后的状态，如：isFixed是否是大屏，width大屏宽度，height大屏高度
      Object.assign(biState, {
        ...(o || {}),
        settings: {
          ...(o?.settings || {}),
          isFixed: biState.settings.isFixed,
          width: biState.settings.width,
          height: biState.settings.height,
          theme: biState.settings.theme,
        },
      });
      afterInit();
      emitForceRender("designer");
    });

    return () => {
      return (
        <>
          <DesignerLayout
            title={route.query.pageName}
            subTitle={subTitle.value}
            loading={loading.value}
            panels={panels.value}
            panelsControl={panelsControl.value}
            onToggle={handleTogglePanel}
          >
            {{
              header: () => {
                return (
                  <DesignerHeader
                    dashboardMeta={dashboardMeta.value}
                    onExportCode={exportCode}
                    onRefresh={customRefresh}
                    onSave={customSave}
                  />
                );
              },
              default: () => {
                if (!debouncedSettings.value) return null;
                const Designer = dashboardMeta.value.isFixed ? FixedDesigner : GridRenderer;
                return (
                  <Designer
                    ref={designer}
                    isDesign={true}
                    key={forceRenderKey.value}
                    settings={debouncedSettings.value}
                    v-model:layout={biState.layout}
                    onNodeChange={handleNodeChange}
                    onOpenCodeDialog={handleOpenCodeDialog}
                    dashboardMeta={dashboardMeta.value}
                  />
                );
              },
              components() {
                if (!debouncedSettings.value) return null;
                return (
                  <ComponentsList
                    ref={componentListRef}
                    onDragStart={(...args) => designer.value.handleComponentDragStart(...args)}
                    onDragMove={(...args) => designer.value.handleComponentDragMove(...args)}
                    onDragEnd={(...args) => designer.value.handleComponentDragEnd(...args)}
                  />
                );
              },
              settings: () => {
                if (!state.value.pickId || !debouncedSettings.value) {
                  return null;
                }
                return (
                  <kui-tabs size="small" v-model={state.value.curTab}>
                    {state.value.compConfig?.dataPanel !== false && (
                      <kui-tab-pane label={t("reportDashboard.designerLayout.data")} name="data">
                        <SettingsPane
                          type="data"
                          key={state.value.pickType}
                          nodeId={state.value.pickId}
                          componentType={state.value.pickType}
                          v-model={state.value.pickModel}
                        />
                      </kui-tab-pane>
                    )}
                    <kui-tab-pane
                      label={t("reportDashboard.designerLayout.properties")}
                      name="setting"
                    >
                      {dashboardMeta.value.isFixed && (
                        <SettingsPane
                          nodeId={state.value.pickId}
                          key={state.value.pickType}
                          type="locate"
                          componentType={state.value.pickType}
                          v-model={state.value.tempModel}
                        />
                      )}
                      <SettingsPane
                        nodeId={state.value.pickId}
                        key={state.value.pickType}
                        type={state.value.pickType}
                        componentType={state.value.pickType}
                        v-model={state.value.pickModel}
                      />
                    </kui-tab-pane>
                  </kui-tabs>
                );
              },
              dataset: () => {
                if (!debouncedSettings.value) return null;
                return <DataPanel v-model={state.value} />;
              },
              globalSetting: () => {
                if (!debouncedSettings.value) return null;
                return (
                  <SettingsPane
                    key={forceRenderKey.value}
                    type={dashboardMeta.value.isFixed ? "global_big_screen" : "global"}
                    v-model={biState.settings}
                  />
                );
              },
              layer: () => {
                return (
                  <Layer
                    v-model:layout={biState.layout}
                    onPick={handleLayerPick}
                    pickId={state.value.pickId}
                  />
                );
              },
              ai: () => {
                if (!panelsControl.value["ai"]) return null;
                return <AiAssist pickId={state.value.pickId} key={state.value.pickId} />;
              },
            }}
          </DesignerLayout>
          {renderCodeViewer()}
        </>
      );
    };
  },
});
