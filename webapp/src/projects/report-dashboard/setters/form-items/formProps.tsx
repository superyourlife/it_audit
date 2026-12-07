import { defineComponent, computed, getCurrentInstance, ref, watch } from "vue";
import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
import { useInitReportSubject } from "/@/projects/report-base/form-designer/extend/utils/use-report-subject";
import { extendFormOptions } from "/@/projects/report-dashboard/extend/formComponents";
import { getOperatorOptions } from "/@/projects/report-dashboard/utils/const";
import { IBiFormItem } from "/@/projects/report-dashboard/types";
import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
import { useI18n } from "@szkingdom.koca/template/hooks";

const moduleName =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX?.REPORT_BI_URL_PREFIX || "";

export default defineComponent({
  name: "FormProps",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const { $http } = getCurrentInstance()?.proxy!;
    const { reportSubjectTreeData } = useInitReportSubject();
    const fieldList = ref([]);
    const defaultValue = JSON.stringify([{ label: t("reportDashboard.setters.formProps.optionText"), value: t("reportDashboard.setters.formProps.optionValue") }]);
    const moldTypeOptions = [
      { label: t("reportDashboard.setters.formProps.options.mold.input"), value: "input" },
      { label: t("reportDashboard.setters.formProps.options.mold.select"), value: "select" },
      { label: t("reportDashboard.setters.formProps.options.mold.date"), value: "date" },
      { label: t("reportDashboard.setters.formProps.options.mold.number"), value: "number" },
      ...extendFormOptions,
    ];
    const dataTypeOptions = [
      { label: t("reportDashboard.setters.formProps.options.dataSource.dataset"), value: "dataset" },
      { label: t("reportDashboard.setters.formProps.options.dataSource.manual"), value: "manual" },
      { label: t("reportDashboard.setters.formProps.options.dataSource.dict"), value: "dict" },
    ];
    const dateTypeOptions = [
      { label: t("reportDashboard.setters.formProps.options.dateType.year"), value: "year" },
      { label: t("reportDashboard.setters.formProps.options.dateType.month"), value: "month" },
      { label: t("reportDashboard.setters.formProps.options.dateType.week"), value: "week" },
      { label: t("reportDashboard.setters.formProps.options.dateType.date"), value: "date" },
      { label: t("reportDashboard.setters.formProps.options.dateType.datetime"), value: "datetime" },
      { label: t("reportDashboard.setters.formProps.options.dateType.daterange"), value: "daterange" },
      { label: t("reportDashboard.setters.formProps.options.dateType.datetimerange"), value: "datetimerange" },
      { label: t("reportDashboard.setters.formProps.options.dateType.monthrange"), value: "monthrange" },
    ];
    const val = computed({
      get() {
        return props.modelValue as IBiFormItem;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const handleDatasetChange = async () => {
      val.value.bi_labelField = "";
      val.value.bi_valueField = "";
    };

    watch(
      () => val.value.bi_dataset,
      async () => {
        const id = val.value.bi_dataset;
        if (!id) return;
        const { data } = await $http.post(moduleName + "report/subject/previewById", {
          id,
          rows: 1,
        });
        fieldList.value = data.fields.map((i) => ({
          value: i.id,
          label: i.fieldName,
        }));
      },
      { immediate: true },
    );

    return () => {
      return (
        <div class="form-props-container">
          <div class="form-props-row">
            <div class="form-props-row-label">{t("reportDashboard.settingsPane.conditionRules.operator")}</div>
            <div class="form-props-row-content">
              <kui-select v-model={val.value.operator} size="small" options={getOperatorOptions(t)} />
            </div>
          </div>
          <div class="form-props-row">
            <div class="form-props-row-label">{t("reportDashboard.setters.formProps.displayName")}</div>
            <div class="form-props-row-content">
              <kui-input v-model={val.value.label} size="small" />
            </div>
          </div>
          <div class="form-props-row">
            <div class="form-props-row-label">{t("reportDashboard.setters.formProps.displayType")}</div>
            <div class="form-props-row-content">
              <kui-select v-model={val.value.mold} options={moldTypeOptions} size="small" />
            </div>
          </div>
          <div class="form-props-row">
            <div class="form-props-row-label">{t("reportDashboard.setters.formProps.defaultValue")}</div>
            <div class="form-props-row-content">
              <kui-input
                v-model={val.value.bi_defaultVal}
                placeholder={t("reportDashboard.setters.formProps.placeholder.multipleValuesComma")}
                size="small"
              />
            </div>
          </div>
          <div class="form-props-row">
            <div class="form-props-row-label">{t("reportDashboard.setters.formProps.required")}</div>
            <div class="form-props-row-content">
              <kui-switch v-model={val.value.required} size="small" />
            </div>
          </div>
          {val.value.mold === "select" && (
            <>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.multiple")}</div>
                <div class="form-props-row-content">
                  <kui-switch v-model={val.value.multiple} size="small" />
                </div>
              </div>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.optionsSource")}</div>
                <div class="form-props-row-content">
                  <kui-radio-group
                    v-model={val.value.bi_sourceType}
                    options={dataTypeOptions}
                    size="small"
                  />
                </div>
              </div>
              {val.value.bi_sourceType === "manual" && (
                <div class="form-props-row">
                  <div class="form-props-row-content">
                    <KuiJsonEditor
                      modelValue={val.value.bi_options || defaultValue}
                      onUpdate:modelValue={(v) => (val.value.bi_options = v)}
                      type="json"
                    />
                  </div>
                </div>
              )}
              {val.value.bi_sourceType === "dict" && (
                <div class="form-props-row indent">
                  <div class="form-props-row-label">{t("reportDashboard.setters.formProps.dictValue")}</div>
                  <div class="form-props-row-content">
                    <kui-input v-model={val.value.dict} size="small" />
                  </div>
                </div>
              )}
              {val.value.bi_sourceType === "dataset" && (
                <>
                  <div class="form-props-row indent">
                    <div class="form-props-row-label">{t("reportDashboard.setters.formProps.dataset")}</div>
                    <div class="form-props-row-content">
                      <kui-tree-select
                        v-model={val.value.bi_dataset}
                        data={reportSubjectTreeData.value}
                        clearable={true}
                        filterable={true}
                        size="small"
                        onChange={handleDatasetChange}
                      />
                    </div>
                  </div>
                  <div class="form-props-row indent">
                    <div class="form-props-row-label">{t("reportDashboard.setters.formProps.queryField")}</div>
                    <div class="form-props-row-content">
                      <kui-select
                        v-model={val.value.bi_valueField}
                        options={fieldList.value}
                        size="small"
                      />
                    </div>
                  </div>
                  <div class="form-props-row indent">
                    <div class="form-props-row-label">{t("reportDashboard.setters.formProps.displayField")}</div>
                    <div class="form-props-row-content">
                      <kui-select
                        v-model={val.value.bi_labelField}
                        options={fieldList.value}
                        size="small"
                      />
                    </div>
                  </div>
                </>
              )}
            </>
          )}
          {val.value.mold === "number" && (
            <>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.minValue")}</div>
                <div class="form-props-row-content">
                  <kui-number v-model={val.value.min} size="small" />
                </div>
              </div>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.maxValue")}</div>
                <div class="form-props-row-content">
                  <kui-number v-model={val.value.max} size="small" />
                </div>
              </div>
            </>
          )}
          {val.value.mold === "date" && (
            <>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.dateType")}</div>
                <div class="form-props-row-content">
                  <kui-select v-model={val.value.type} options={dateTypeOptions} size="small" />
                </div>
              </div>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.displayFormat")}</div>
                <div class="form-props-row-content">
                  <kui-input
                    v-model={val.value.format}
                    placeholder="YYYY-MM-DD HH:mm:ss"
                    size="small"
                  />
                </div>
              </div>
              <div class="form-props-row">
                <div class="form-props-row-label">{t("reportDashboard.setters.formProps.valueFormat")}</div>
                <div class="form-props-row-content">
                  <kui-input
                    v-model={val.value.valueFormat}
                    placeholder="YYYY-MM-DD HH:mm:ss"
                    size="small"
                  />
                </div>
              </div>
            </>
          )}
        </div>
      );
    };
  },
});
