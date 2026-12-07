import { defineComponent, inject, watch, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useCacheFields } from "@/projects/report-dashboard/setters/form-items/useCacheFields";
import { useCompConfig } from "@/projects/report-dashboard/utils/components";
import "./LinkTreeSelect.scss";

export default defineComponent({
  name: "LinkTreeSelect",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    exclude: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const layout = inject<any>("layout");
    const { disableLinkType } = useCompConfig();
    const { fieldsMap, requestFields } = useCacheFields();

    const currentPickItem = computed<any>({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const defaultCheckedKeys = computed(() => {
      if (!currentPickItem.value) {
        return [];
      }
      return Object.keys(currentPickItem.value.controls || {});
    });

    const formatNode = (i) => ({
      label: i.config?.title,
      id: i.i,
      datasetId: i.config?.datasetId,
      children: Array.isArray(i.children) ? i.children.map(formatNode) : [],
    });

    const getCombineTitle = (view) =>
      [`[${t("reportDashboard.biCombineView.viewNamePrefix")}]`, view.name, view.config.title]
        .filter(Boolean)
        .join("-");

    const getTabTitle = (tab) =>
      [`[${t("reportDashboard.biTabView.tabNamePrefix")}]`, tab.name, tab.config.title]
        .filter(Boolean)
        .join("-");

    const getDialogTitle = (config) =>
      [`[${t("reportDashboard.setters.formItems.detailDialogPrefix")}]`, config.title]
        .filter(Boolean)
        .join("-");

    const processBiCombine = (i) =>
      (i.config.tabs || []).map((tab) => ({
        i: tab.id,
        config: {
          ...tab.config,
          title: getCombineTitle(tab),
        },
      }));

    const processBiTab = (i) =>
      (i.config.tabs || []).map((tab) => ({
        i: tab.id,
        config: {
          ...tab.config,
          title: getTabTitle(tab),
        },
      }));

    const processDialog = (i) => {
      if (!i.config.dialog?.enable || !i.config?.dialog?.config?.datasetId) {
        return i;
      }
      return {
        ...i,
        children: [
          {
            i: `${i.i}_detail`,
            config: {
              ...i.config.dialog.config,
              title: getDialogTitle(i.config.dialog),
            },
          },
        ],
      };
    };

    const treeData = computed(() => {
      const data = layout.value.flatMap((i) => {
        if (i.i === "drop" || props.exclude.includes(i.i)) {
          return [];
        }

        if (i.config.componentType === "BiTab") {
          return processBiTab(i);
        }

        if (i.config.componentType === "BiCombine") {
          return processBiCombine(i);
        }

        if (disableLinkType.value.has(i.config.componentType)) {
          return [];
        }

        return [i];
      });

      return data.map(processDialog).map(formatNode);
    });

    const handleCheckChange = ({ id }, checked) => {
      if (!checked) {
        delete currentPickItem.value.controls[id];
        return;
      }
      if (!currentPickItem.value.controls) {
        currentPickItem.value.controls = {};
      }
      currentPickItem.value.controls[id] = "";
    };

    watch(
      () => treeData.value,
      () => {
        treeData.value.forEach((data) => {
          requestFields(data.datasetId);
        });
      },
      { immediate: true },
    );

    return () => {
      return (
        <kui-tree
          size="small"
          class="link-tree-select"
          node-key="id"
          data={treeData.value}
          show-checkbox
          default-expand-all={true}
          check-strictly={true}
          expand-on-click-node={false}
          default-checked-keys={defaultCheckedKeys.value}
          onCheckChange={handleCheckChange}
        >
          {{
            default: ({ node, data }) => {
              return (
                <div style="display: flex; align-items: center;">
                  <span class="link-label">{node.label}</span>
                  {node.checked && (
                    <kui-select
                      size="small"
                      style="width: 100px; margin-left: 10px"
                      options={fieldsMap.value[data.datasetId]}
                      v-model={currentPickItem.value.controls[data.id]}
                      clearable={true}
                    />
                  )}
                </div>
              );
            },
          }}
        </kui-tree>
      );
    };
  },
});
