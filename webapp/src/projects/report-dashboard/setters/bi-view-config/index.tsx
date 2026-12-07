import { computed, defineComponent, reactive } from "vue";
import { Setting } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import SettingsPane from "../../components/settings-pane";
import DataPanel from "../../views/designer/components/dataPanel";

export default defineComponent({
  name: "BiViewConfig",
  props: {
    modelValue: {
      type: Object,
      default: () => null,
    },
    nodeId: {
      type: String,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, slots, attrs, expose }) {
    const { t } = useI18n();
    const drawerState = reactive({
      visible: false,
      activeTab: "data",
    });

    const config = computed({
      get: () => props.modelValue,
      set: (val) => emit("update:modelValue", val),
    });

    const openSetting = () => {
      if (!config.value) {
        config.value = { componentType: "KuiVeLine" };
      }
      drawerState.visible = true;
    };

    expose({
      openSetting,
    });

    return () => (
      <>
        <kui-button icon={Setting} {...attrs} onClick={openSetting} size="small">
          {t("reportDashboard.designerLayout.setting")}
        </kui-button>
        <kui-drawer
          v-model={drawerState.visible}
          title={t("reportDashboard.designerLayout.setting")}
          destroy-on-close
          size={500}
        >
          {config.value && (
            <div style="display: flex; height: 100%; gap: 12px">
              <div style="width: 250px; overflow: auto">
                <kui-tabs v-model={drawerState.activeTab}>
                  <kui-tab-pane label={t("reportDashboard.designerLayout.data")} name="data">
                    <SettingsPane
                      type="data"
                      nodeId={props.nodeId}
                      componentType={config.value.componentType || "KuiVeLine"}
                      v-model={config.value}
                    />
                  </kui-tab-pane>
                  <kui-tab-pane
                    label={t("reportDashboard.designerLayout.properties")}
                    name="setting"
                  >
                    <SettingsPane
                      type={config.value.componentType || "KuiVeLine"}
                      nodeId={props.nodeId}
                      v-model={config.value}
                    />
                  </kui-tab-pane>
                  {slots.default?.()}
                </kui-tabs>
              </div>
              <div style="width: 0.5px; background: var(--el-border-color-dark); height: 100%"></div>
              <div style="width: 160px; overflow: auto; padding-left: 12px">
                <DataPanel modelValue={{ pickModel: config.value }} />
              </div>
            </div>
          )}
        </kui-drawer>
      </>
    );
  },
});
