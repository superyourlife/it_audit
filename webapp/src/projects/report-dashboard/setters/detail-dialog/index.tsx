import { computed, defineComponent, inject } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import SettingsPane from "../../components/settings-pane";

interface IDetailDialog {
  enable: boolean;
  // 弹窗标题
  title: string;
  // 渲染图形配置
  config: Record<string, any>;
  // 对于饼图/线图/柱状图等echarts图来说，都是处理echarts的onClick事件
  // 对于表格来说，需要指定某个列id，用该列来渲染为链接形式，弹出明细
  tableColumn: string;
}

export default defineComponent({
  name: "DetailDialog",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const rootModel = inject<any>("rootModel");
    const { t } = useI18n();

    const items = computed(() => {
      return [
        {
          label: t("reportDashboard.detailDialog.title"),
          prop: "title",
          setter: "KuiInput",
          setterProps: {
            size: "small",
          },
        },
        {
          label: t("reportDashboard.detailDialog.width"),
          prop: "width",
          setter: "KuiNumber",
          setterProps: {
            size: "small",
          },
        },
        isTable.value && {
          label: t("reportDashboard.detailDialog.triggerColumn"),
          prop: "tableColumn",
          setter: "KuiSelect",
          setterProps: {
            size: "small",
            clearable: true,
            options: tableItemOptions.value,
          },
        },
        {
          label: t("reportDashboard.detailDialog.chartConfig"),
          prop: "config",
          setter: "BiViewConfig",
        },
      ].filter(Boolean);
    });

    const val = computed<IDetailDialog>({
      get() {
        return props.modelValue as any;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const isTable = computed(() => {
      return rootModel.value.componentType === "BiTable";
    });

    const tableItemOptions = computed(() => {
      if (!isTable.value) return [];
      return (rootModel.value.items || []).map((i) => ({
        label: i.label,
        value: i.prop,
      }));
    });

    return () => {
      return (
        <div class="detail-dialog-setter">
          <div style="margin-bottom: 10px">
            <kui-checkbox
              modelValue={!!val.value.enable}
              onUpdate:modelValue={(v) => (val.value.enable = !!v)}
              size="small"
            >
              {t("reportDashboard.settingsPane.common.enable")}
            </kui-checkbox>
          </div>
          {val.value.enable && (
            <SettingsPane config={items.value} v-model={val.value} nodeId={props.nodeId} />
          )}
        </div>
      );
    };
  },
});
