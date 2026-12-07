import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";

export default defineComponent({
  name: "Txt",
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
              v-model={model.enabled}
              label={t("menu.export.txt.enabled")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-form>
              <kui-form-item label={t("menu.export.txt.separator")}>
                <kui-input v-model={model.separator} size="small"></kui-input>
              </kui-form-item>
            </kui-form>
          </div>
        </div>
      );
    };
  },
});
