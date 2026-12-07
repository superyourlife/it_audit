import { useFont } from "@/projects/report-spreadsheet/views/designer/hooks/useFont";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";

export default defineComponent({
  name: "Pdf",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const { t } = useI18n();
    const { fontList } = useFont();

    return () => {
      return (
        <div>
          <div>
            <kui-checkbox
              v-model={props.model.enabled}
              label={t("menu.export.pdf.enabled")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={props.model.combineSheets}
              label={t("menu.export.pdf.combine")}
              size="small"
            ></kui-checkbox>
          </div>

          <kui-form-item label={t("menu.export.pdf.fontFile")}>
            <kui-select
              size="small"
              v-model={props.model.lightFont}
              options={fontList.value}
              style="width: 100%"
              clearable
            />
          </kui-form-item>

          <kui-form-item label={t("menu.export.pdf.boldFontFile")}>
            <kui-select
              size="small"
              v-model={props.model.boldFont}
              options={fontList.value}
              style="width: 100%"
              clearable
            />
          </kui-form-item>
        </div>
      );
    };
  },
});
