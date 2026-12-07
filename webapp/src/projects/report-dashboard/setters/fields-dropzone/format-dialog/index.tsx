import { defineComponent, computed, watch, ref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { formatCell } from "/@/projects/report-dashboard/utils";

export default defineComponent({
  name: "FormatDialog",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    field: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue", "submit"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const typeOptions = [
      { label: t("reportDashboard.settingsPane.formatDialog.string"), value: "text" },
      { label: t("reportDashboard.settingsPane.formatDialog.date"), value: "date" },
      { label: t("reportDashboard.settingsPane.formatDialog.number"), value: "number" },
    ];
    const model = ref<any>({
      type: "text",
    });

    const exampleValue = computed(() => {
      const v = {
        text: t("reportDashboard.settingsPane.formatDialog.sampleText"),
        date: Date.now(),
        number: 10000.01,
      }[model.value.type];
      return formatCell(model.value, v);
    });

    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });

    watch(
      () => props.field,
      () => {
        model.value = props.field.formatter || { type: "text" };
      },
    );

    const handleSubmit = () => {
      emit("submit", model.value);
      visible.value = false;
    };

    return () => {
      return (
        <kui-dialog
          ref="formatDialog"
          v-model={visible.value}
          title={t("reportDashboard.settingsPane.formatDialog.dataSettings")}
          ok-callback={handleSubmit}
          destroy-on-close={true}
        >
          <kui-form inline={false} label-width={160}>
            <kui-form-item
              label={t("reportDashboard.settingsPane.formatDialog.fieldType")}
              prop="type"
            >
              <kui-radio-group v-model={model.value.type} options={typeOptions} clearable={true} />
            </kui-form-item>
            <kui-form-item
              label={t("reportDashboard.settingsPane.formatDialog.prefix")}
              prop="prefix"
            >
              <kui-input
                v-model={model.value.prefix}
                placeholder={t("reportDashboard.settingsPane.formatDialog.pleaseEnter")}
              />
            </kui-form-item>
            <kui-form-item
              label={t("reportDashboard.settingsPane.formatDialog.suffix")}
              prop="suffix"
            >
              <kui-input
                v-model={model.value.suffix}
                placeholder={t("reportDashboard.settingsPane.formatDialog.pleaseEnter")}
              />
            </kui-form-item>
            {model.value.type === "date" && (
              <>
                <kui-form-item
                  label={t("reportDashboard.settingsPane.formatDialog.formatTemplate")}
                  prop="format"
                >
                  <kui-input
                    v-model={model.value.format}
                    placeholder={t("reportDashboard.settingsPane.formatDialog.pleaseEnter")}
                  />
                </kui-form-item>
                <kui-form-item
                  label={t("reportDashboard.settingsPane.formatDialog.isTimeStamp")}
                  prop="isTimeStamp"
                >
                  <kui-switch v-model={model.value.isTimeStamp} />
                </kui-form-item>
              </>
            )}
            {model.value.type === "number" && (
              <>
                <kui-form-item
                  label={t("reportDashboard.settingsPane.formatDialog.decimalPlaces")}
                  prop="precision"
                >
                  <kui-input-number v-model={model.value.precision} />
                </kui-form-item>
                <kui-form-item
                  label={t("reportDashboard.settingsPane.formatDialog.thousandsSeparator")}
                  prop="isThousands"
                >
                  <kui-switch v-model={model.value.isThousands} />
                </kui-form-item>
                <kui-form-item
                  label={t("reportDashboard.settingsPane.formatDialog.reductionRatio")}
                  prop="ratio"
                >
                  <kui-input-number v-model={model.value.ratio} />
                </kui-form-item>
              </>
            )}
          </kui-form>
          <div style="display: flex; align-items: center; color: #999;">
            <div style="width: 120px; text-align: right; margin-right: 10px;">
              {t("reportDashboard.settingsPane.formatDialog.previewEffect")}
            </div>
            <div>{exampleValue.value}</div>
          </div>
        </kui-dialog>
      );
    };
  },
});
