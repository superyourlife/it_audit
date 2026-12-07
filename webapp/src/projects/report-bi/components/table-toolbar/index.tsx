import { defineComponent } from "vue";
import { Refresh, Export } from "@szkingdom.koca/icons-vue";
import { useI18n } from "vue-i18n";

export default defineComponent({
  props: {
    style: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["refresh", "export"],
  setup(props, { emit }) {
    const t: any = inject("t") || useI18n().t;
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

    const refresh = () => {
      emit("refresh");
    };

    const exportData = (cmd) => {
      emit("export", cmd);
    };

    return () => {
      return (
        <div style={props.style}>
          <kui-button size="small" icon={Refresh} type="default" onClick={refresh}>
            {t("reportBi.designerLayout.refresh")}
          </kui-button>
          <kui-dropdown items={exportOptions} onCommand={exportData} style="margin-left: 12px;">
            <kui-button size="small" icon={Export} type="default">
              {t("reportBi.designerLayout.export")}
            </kui-button>
          </kui-dropdown>
        </div>
      );
    };
  },
});
