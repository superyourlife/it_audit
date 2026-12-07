import { defineComponent, ref, onMounted, computed, provide } from "vue";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { Refresh, ArrowRight } from "@element-plus/icons-vue";
import { Save, Excel, Search } from "@szkingdom.koca/icons-vue";
import DatasetPicker from "../dataset-picker";
import DatasetFields from "../dataset-fields";
import SettingsPane from "../settings-pane";
import FormRender from "../form-render";
import AiAssist from "../ai-assist";
import { useFields } from "../../utils";
import { useUnload } from "/@/projects/report-bi/utils/useUnload";
import "./index.scss";

export default defineComponent({
  name: "designer-layout",
  props: {
    title: {
      type: String,
      default: "",
    },
    type: {
      type: String,
      default: "",
    },
    id: {
      type: String,
      default: "",
    },
    customInit: {
      type: Function,
      default: () => {},
    },
    customSave: {
      type: Function,
      default: () => {},
    },
    customRefresh: {
      type: Function,
      default: () => {},
    },
    customExport: {
      type: Function,
      default: () => {},
    },
  },
  setup(props, { slots }) {
    const appConfig: any = (window as any)?.__PRODUCTION__KOCA__CONF__?.APP_CONFIG;
    const { t } = useI18n();
    const panelsControl = ref<any>({});
    const showDatasetList = ref(false);
    const showPreview = ref(false);
    const loading = ref(false);
    const curTab = ref("data");
    const state = ref<any>({
      dataset: {} as any,
      settings: {} as any,
      filterForm: "" as any,
    });
    const exportOptions = [
      {
        label: "EXCEL",
        value: "excel",
      },
      {
        label: "CSV",
        value: "csv",
      },
    ];
    const { subTitle, setOldState } = useUnload(() => state.value);
    const { fieldState, loadingField } = useFields(computed(() => state.value.dataset));

    const isEmptyForm = computed(() => !state.value.filterForm.length);

    // 计算main区域的宽度，根据面板显示状态动态调整
    const mainContentWidth = computed(() => {
      // 计算所有可见面板的总宽度
      const visiblePanelsWidth = panels.value
        .filter((panel) => panelsControl.value[panel.value])
        .reduce((total, panel) => total + (panel.width || 0) + 1, 0);

      // 100% - 所有可见面板的总宽度 - 右侧控制按钮区域宽度(39px)
      return `calc(100% - ${visiblePanelsWidth}px - 39px)`;
    });

    const panels = computed(() =>
      [
        {
          label: t("reportBi.designerLayout.settings"),
          value: "setting",
          width: 229,
          render: () => (
            <kui-tabs size="small" v-model={curTab.value}>
              <kui-tab-pane label={t("reportBi.designerLayout.data")} name="data">
                <SettingsPane type={props.type} subType="data" v-model={state.value} />
              </kui-tab-pane>
              <kui-tab-pane label={t("reportBi.designerLayout.properties")} name="setting">
                <SettingsPane type={props.type} v-model={state.value.settings} />
              </kui-tab-pane>
            </kui-tabs>
          ),
        },
        {
          label: t("reportBi.designerLayout.data"),
          value: "data",
          width: 229,
          render: () => {
            return state.value.dataset?.id ? (
              <DatasetFields
                v-loading={loadingField.value}
                fieldState={fieldState}
                dataset={state.value.dataset}
                onSwitchDataset={() => (showDatasetList.value = true)}
              />
            ) : (
              <div class="no-dataset">
                <kui-empty image empty-text={t("reportBi.designerLayout.noData")} />
                <kui-button onClick={() => (showDatasetList.value = true)}>
                  {t("reportBi.designerLayout.selectDataset")}
                </kui-button>
              </div>
            );
          },
        },
        appConfig?.ENABLE_REPORT_BI_AI && {
          label: "辅助搭建",
          value: "ai",
          width: 600,
          onToggle: (visible) => {
            if (!visible) return;
            Object.keys(panelsControl.value).forEach((key) => {
              if (key !== "ai") {
                panelsControl.value[key] = false;
              }
            });
          },
          render: () => {
            if (!panelsControl.value.ai) return null;
            return <AiAssist type={props.type} refresh={refresh} />;
          },
        },
      ].filter(Boolean),
    );

    let lastFormModel: any = null;
    const refresh = () => {
      props.customRefresh(lastFormModel || {});
    };

    const save = async () => {
      await props.customSave?.(props.id, state.value);
      ElMessage.success(t("reportBi.designerLayout.saveSuccess"));
      setOldState(state.value);
    };

    const init = async () => {
      if (!props.id) return;
      try {
        loading.value = true;
        await props.customInit?.(props.id, state.value);
        setOldState(state.value, true);
      } finally {
        loading.value = false;
      }
    };

    const handleSubmit = (formModel) => {
      props.customRefresh(formModel);
      lastFormModel = { ...formModel };
    };

    const preview = () => {
      if (!state.value.dataset?.id) {
        return ElMessage.warning(t("reportBi.datasetPicker.selectDatasetError"));
      }
      showPreview.value = true;
    };

    const exportData = (cmd) => {
      props.customExport(cmd);
    };

    const handleChangeDataset = (dataset) => {
      state.value = {
        dataset,
        settings: {},
        filterForm: "" as any,
      };
    };

    const handleToggle = (item) => {
      panelsControl.value[item.value] = !panelsControl.value[item.value];
      item.onToggle?.(panelsControl.value[item.value]);
    };

    onMounted(() => {
      init();
    });

    provide("reportState", state);
    // 子组件调用保存设计函数
    provide("saveMeta", save);

    return () => {
      return (
        <>
          <div class="designer-layout" v-loading={loading.value}>
            <div class="designer-layout__header">
              <div class="designer-layout__header_title">
                <span>{props.title}</span>
                <span class="sub-title">{subTitle.value}</span>
              </div>
              <div class="designer-layout__header_btn">
                <el-button icon={Refresh} size="small" text onClick={refresh}>
                  {t("reportBi.designerLayout.refresh")}
                </el-button>
                <el-button icon={Save} size="small" text onClick={save}>
                  {t("reportBi.designerLayout.save")}
                </el-button>
                <el-divider direction="vertical" margin={6}></el-divider>
                <kui-dropdown items={exportOptions} onCommand={exportData}>
                  <el-button icon={Excel} size="small" text>
                    {t("reportBi.designerLayout.export")}
                  </el-button>
                </kui-dropdown>
                <el-button icon={Search} size="small" text onClick={preview}>
                  {t("reportBi.designerLayout.previewMode")}
                </el-button>
              </div>
            </div>
            <div class="designer-layout__content">
              <div class="designer-layout__content__main" style={{ width: mainContentWidth.value }}>
                <div class="form-wrapper">
                  <div class="form-wrapper-title">{t("reportBi.designerLayout.filterArea")}</div>
                  {isEmptyForm.value ? (
                    <kui-empty
                      size="small"
                      empty-text={t("reportBi.designerLayout.createFilterCondition")}
                    />
                  ) : (
                    <FormRender schema={state.value.filterForm} onSubmit={handleSubmit} />
                  )}
                </div>
                <div class="table-wrapper">{slots?.default?.(state.value)}</div>
              </div>
              {panels.value.map((item) => {
                return (
                  <div
                    class={["designer-panel", `designer-layout__content__${item.value}`]}
                    style={{ width: `${item.width}px` }}
                    v-show={panelsControl.value[item.value]}
                  >
                    <div class="designer-panel-header">
                      <span>{item.label}</span>
                      <el-button
                        class="designer-panel-header-hide"
                        icon={ArrowRight}
                        size="small"
                        circle
                        onClick={() => handleToggle(item)}
                      />
                    </div>
                    <div class="designer-panel-content">{item.render()}</div>
                  </div>
                );
              })}
              <div class="designer-layout__content__right">
                {panels.value.map((panel: any) => {
                  return (
                    <div
                      key={panel.value}
                      class={[
                        "button-item",
                        !!panelsControl.value[panel.value] && "checked",
                        panel.disabled && "disabled",
                      ]}
                      onClick={() => handleToggle(panel)}
                    >
                      {panel.label}
                    </div>
                  );
                })}
              </div>
            </div>
          </div>
          <DatasetPicker v-model={showDatasetList.value} onConfirm={handleChangeDataset} />
          <kui-dialog
            title={t("reportBi.designerLayout.previewMode")}
            v-model={showPreview.value}
            fullscreen
            show-footer={false}
            destroy-on-close={true}
            class="bi-preview-dialog"
          >
            {slots.preview?.(state.value)}
          </kui-dialog>
        </>
      );
    };
  },
});
