import { defineComponent, computed } from "vue";
import { CirclePlus, Close, DragHor } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { VueDraggable } from "vue-draggable-plus";
import { customAlphabet } from "nanoid";
import { emitForceRender } from "@/projects/report-dashboard/utils/useEvents";
import SettingsPane from "../../components/settings-pane";
import BiViewConfig from "../bi-view-config";
import "./index.scss";

const nanoid = customAlphabet("1234567890abcdef", 8);

export interface TabItem {
  id: string;
  name: string;
  config: Record<string, any>;
}

export default defineComponent({
  name: "TabList",
  props: {
    modelValue: {
      type: Array as () => TabItem[],
      default: () => [],
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const conditionConfig = [
      {
        label: t("reportDashboard.biTabView.conditionExpression"),
        prop: "conditionExpression",
        // TODO 存在多语言处理错误，暂时注释
        // tips: t("reportDashboard.biTabView.conditionExpressionTips"),
        setter: "KuiInput",
        setterProps: {
          size: "small",
          placeholder: t("reportDashboard.biTabView.conditionExpressionPlaceholder"),
        },
      },
    ];

    const tabs = computed<TabItem[]>({
      get() {
        return props.modelValue;
      },
      set(v: TabItem[]) {
        emit("update:modelValue", v);
      },
    });

    const addTab = () => {
      const newTabs = [...tabs.value];
      newTabs.push({
        id: nanoid(),
        name: `${t("reportDashboard.biTabView.tabNamePrefix")} ${newTabs.length + 1}`,
        config: {
          componentType: "KuiVeLine",
        },
      });
      tabs.value = newTabs;
    };

    const removeTab = (index: number) => {
      const newTabs = [...tabs.value];
      newTabs.splice(index, 1);
      tabs.value = newTabs;
    };

    const handleDragEnd = () => {
      emitForceRender(props.nodeId);
    };

    return () => {
      return (
        <div class="tab-list-setter">
          <VueDraggable
            v-model={tabs.value}
            class="tab-list-group"
            ghost-class="ghost"
            item-key="id"
            onEnd={handleDragEnd}
          >
            {tabs.value.map((element, index) => (
              <div class="tab-list-item" key={element.id}>
                <div class="drag-handle">
                  <kui-icon size={16} style="cursor: grab">
                    <DragHor />
                  </kui-icon>
                </div>

                <div class="item-content">
                  <div class="item-header">
                    <kui-input
                      placeholder={t("reportDashboard.biTabView.inputTabName")}
                      v-model={element.name}
                      size="small"
                      style="width: 150px"
                    />
                    <kui-button
                      type="text"
                      size="small"
                      icon={Close}
                      onClick={() => removeTab(index)}
                      style="margin-left: 8px"
                    />
                  </div>

                  <div class="item-body">
                    <BiViewConfig
                      v-model={element.config}
                      nodeId={element.id}
                      class="config-placeholder"
                    >
                      <kui-tab-pane
                        label={t("reportDashboard.biTabView.conditionDisplay")}
                        name="condition"
                      >
                        <SettingsPane
                          config={conditionConfig}
                          nodeId={element.id}
                          v-model={element.config}
                        />
                      </kui-tab-pane>
                    </BiViewConfig>
                  </div>
                </div>
              </div>
            ))}
          </VueDraggable>

          <div class="toolbar">
            <kui-button icon={CirclePlus} type="text" onClick={addTab} size="small">
              {t("reportDashboard.biTabView.addTab")}
            </kui-button>
          </div>
        </div>
      );
    };
  },
});
