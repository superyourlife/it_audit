import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";

export default defineComponent({
  name: "Excel",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const { t } = useI18n();
    return () => {
      const { model } = props;
      return (
        <div>
          <div>
            <kui-checkbox
              v-model={model.xls}
              label={t("menu.export.excel.xls")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={model.xlsx}
              label={t("menu.export.excel.xlsx")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={model.xlspdf}
              label={t("menu.export.excel.xlspdf")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={model.xlsxpdf}
              label={t("menu.export.excel.xlsxpdf")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={model.block}
              label={t("menu.export.excel.block")}
              size="small"
            ></kui-checkbox>
          </div>
          {model.block && (
            <div>
              <kui-form>
                <kui-form-item label={t("menu.export.excel.size")}>
                  <kui-number v-model={model.blockSize} min={0} size="small"></kui-number>
                </kui-form-item>
              </kui-form>
            </div>
          )}
        </div>
      );
    };
  },
});
