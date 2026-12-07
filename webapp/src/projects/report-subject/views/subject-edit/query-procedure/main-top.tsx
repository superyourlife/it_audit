import { defineComponent, ref, computed, unref } from "vue";
import { ParamList } from "/@/projects/report-subject/components";
import { useQueryContext } from "../query-context-provider";
import { numberAlphaDotValidator } from "/@/projects/report-subject/utils";
import { useSubjectContext } from "../subject-context-provider";
import { debounce } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "MainTop",
  setup() {
    const { t } = useI18n();
    const { detail } = useQueryContext();
    const { subjectInstance } = useSubjectContext();
    const tableEditRef = ref();

    const formItems = computed(() => {
      return [
        {
          label: t("reportSubject.queryProcedure.form.name"),
          prop: "procedureName",
          required: true,
          rules: [{ valid: "length[1,64]" }, { validator: numberAlphaDotValidator(t("reportSubject.queryProcedure.form.name")), trigger: "blur" }],
        },
        {
          label: t("reportSubject.queryProcedure.form.params"),
          prop: "params",
          rules: [
            {
              validator: (rule, value, callback) => {
                tableEditRef.value.validate(rule, value, callback);
              },
              trigger: "blur",
            },
          ],
        },
        {
          label: t("reportSubject.queryProcedure.form.result"),
          prop: "resultType",
          mold: "radio-group",
          moldProps: {
            options: [
              { value: "RS", label: "RS" },
              { value: "OUT", label: "OUT" },
            ],
          },
          rules: [{ valid: "length[0,128]" }],
        },
      ];
    });

    const paramListItems = computed(() => {
      return [
        {
          label: t("reportSubject.queryProcedure.form.name"),
          prop: "paramName",
          required: true,
          validator: (rule, value, callback) => {
            if (value.length > 128) {
              callback(new Error(t("reportSubject.queryProcedure.length1To128")));
            } else {
              numberAlphaDotValidator(t("reportSubject.queryProcedure.form.name"))(rule, value, callback);
            }
          },
        },
        {
          label: t("reportSubject.queryProcedure.form.paramType"),
          prop: "paramType",
          mold: "select",
          props: {
            options: unref(subjectInstance)?.dicts["PROCEDURE_PARAM_TYPE"] || [],
          },
          required: true,
        },
        {
          label: t("reportSubject.queryProcedure.form.jdbcType"),
          prop: "jdbcType",
          mold: "select",
          props: {
            options: unref(subjectInstance)?.dicts["J_D_B_C_TYPE"] || [],
          },
          required: true,
        },
        {
          label: t("reportSubject.queryProcedure.form.paramValue"),
          prop: "paramValue",
        },
        {
          type: "button",
          label: t("reportSubject.queryProcedure.form.operation"),
          width: "120",
        },
      ];
    });

    return () => {
      return (
        <div class="top">
          <div class="left">
            <kui-form
              model={detail.procedureDetail}
              items={formItems.value}
              width="100%"
              col-num={1}
            >
              {{
                params() {
                  return (
                    <kui-table-edit
                      ref={tableEditRef}
                      data={detail.procedureDetail.params}
                      items={paramListItems.value}
                    >
                      {{
                        paramValue_edit(row) {
                          const fetchMethod = (queryString: string, cb: any) => {
                            if (!queryString) return cb(unref(subjectInstance)?.allParams || []);

                            const results = (unref(subjectInstance)?.allParams || []).filter(
                              (i) => i.paramName === queryString
                            );
                            cb(results);
                          };

                          const onChange = debounce((val) => {
                            if (!val) {
                              row.paramValueType = "";
                              row.paramValue = "";
                            }

                            const allParamNames = unref(subjectInstance)?.allParams?.map((i) => i.paramName) || [];
                            const isLiteral = !allParamNames?.includes(val);

                            if (isLiteral) {
                              row.paramValueType = "LITERAL";
                              row.paramValue = val;
                            } else {
                              row.paramValueType = "PARAM";
                              row.paramValue = val;
                            }
                          }, 200);

                          const onSelect = ({ paramName }) => {
                            onChange(paramName);
                          };

                          return (
                          <kui-autocomplete
                            v-model={row.paramValue}
                            label-key="paramName"
                            value-key="paramName"
                            clearable
                            placeholder={t("reportSubject.queryProcedure.form.selectOrInput")}
                            fetch-suggestions={fetchMethod}
                            onSelect={onSelect}
                            onInput={onChange}
                          />
                          );
                        },
                        paramValue(row) {
                          return row.paramValue;
                        },
                      }}
                    </kui-table-edit>
                  );
                },
              }}
            </kui-form>
          </div>
          <div class="right">
            <ParamList enableDbClick={false} />
          </div>
        </div>
      );
    };
  },
});
