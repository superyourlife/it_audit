import { defineComponent, ref, unref } from "vue";
import { ElMessage } from "element-plus";
import { useQueryContext } from "../../views/subject-edit/query-context-provider/index";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import { debounce } from "lodash-es";
import { SvgIcon } from "..";
import { QueryJoinTypeInfos } from "../../constants";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "RelationsConfigue",
  setup() {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();
    const { queryInstance: currentQuery } = useQueryContext();

    const preQuery = computed(() => {
      const preQueryId = unref(subjectInstance)?.activeQuery?.parentId;

      return unref(subjectInstance)?.getQueryById(preQueryId);
    });

    const preQueryFieldList = computed(() => {
      return preQuery?.value?.previewData?.fields || preQuery?.value?.data?.fields || [];
    });

    const currentQueryFieldList = computed(() => {
      return currentQuery?.previewData?.fields || currentQuery?.data?.fields || [];
    });

    const joinFieldsItems = computed(() => {
      return [
        {
          prop: "preFieldValue",
          label: preQuery.value?.name,
          mold: "autocomplete",
          "show-overflow-tooltip": false,
          require: true,
        },
        {
          prop: "currFieldValue",
          label: currentQuery.name,
          mold: "autocomplete",
          "show-overflow-tooltip": false,
          require: true,
        },
        {
          type: "button",
          label: t("reportSubject.tableForm.actions"),
          "show-overflow-tooltip": false,
          width: "200px",
        },
      ];
    });

    const joinFieldsRef = ref();

    const onFieldBeforeSave = (row) => {
      if (!row.preFieldValue) {
        ElMessage.warning(t("reportSubject.relationsConfigue.selectPreField"));
        return false;
      }
      if (!row.currFieldValue) {
        ElMessage.warning(t("reportSubject.relationsConfigue.selectCurField"));
        return false;
      }
      return true;
    };

    const onFieldAdd = () => {
      joinFieldsRef.value?.addData();
    };

    return () => {
      // 已经预览过或已配置过
      const canConfigure = currentQuery.data.joinFields?.length || currentQuery.hasPreview;
      return canConfigure ? (
        <div class='joinFields-configue'>
          <kui-form
            ref='formRef'
            model={currentQuery.data}
            label-width={120}
            item-width={1000}
          >
            <kui-form-item
              label={t("reportSubject.relationsConfigue.connectType")}
              prop='joinType'
              required
            >
              <kui-radio-group v-model={currentQuery.data.joinType}>
                {(unref(subjectInstance)?.dicts["JOIN_TYPE"] || []).map((item) => {
                  const iconName = QueryJoinTypeInfos[item.value].icon;
                  return (
                    <kui-radio-button label={item.value}>
                      <div class='join-type-item'>
                        <SvgIcon name={iconName} />
                        {item.label}
                      </div>
                    </kui-radio-button>
                  );
                })}
              </kui-radio-group>
            </kui-form-item>
            <kui-form-item
              label={t("reportSubject.relationsConfigue.joinFields")}
              prop='joinFields'
              required
            >
              <kui-table-edit
                ref={joinFieldsRef}
                data={currentQuery.data.joinFields}
                items={joinFieldsItems.value}
                before-save={onFieldBeforeSave}
                onAdd={onFieldAdd}
              >
                {{
                  currFieldValue_edit(row) {
                    const fetchMethod = (queryString: string, cb: any) => {
                      if (!queryString) return cb(currentQueryFieldList.value);

                      const results = (currentQueryFieldList.value || []).filter(
                        (i) => i.sourceFieldName === queryString
                      );
                      cb(results);
                    };

                    const onChange = debounce((val) => {
                      if (!val) {
                        row.currFieldValue = "";
                        row.currFieldType = "";
                      }

                      const allFieldNames = currentQueryFieldList.value.map((i) => i.sourceFieldName) || [];
                      const isLiteral = !allFieldNames?.includes(val);

                      if (isLiteral) {
                        row.currFieldType = "LITERAL";
                        row.currFieldValue = val;
                      } else {
                        row.currFieldType = "FIELD";
                        row.currFieldValue = val;
                      }
                    }, 200);

                    const onSelect = ({ sourceFieldName }) => {
                      onChange(sourceFieldName);
                    };

                    return (
                      <kui-autocomplete
                        v-model={row.currFieldValue}
                        label-key='sourceFieldName'
                        value-key='sourceFieldName'
                        clearable
                        placeholder={t("reportSubject.relationsConfigue.selectOrInput")}
                        fetch-suggestions={fetchMethod}
                        onSelect={onSelect}
                        onChange={onChange}
                      />
                    );
                  },
                  currFieldValue(row) {
                    return row.currFieldValue;
                  },
                  preFieldValue_edit(row) {
                    const fetchMethod = (queryString: string, cb: any) => {
                      if (!queryString) return cb(preQueryFieldList.value);

                      const results = (preQueryFieldList.value || []).filter((i) => i.sourceFieldName === queryString);
                      cb(results);
                    };

                    const onChange = debounce((val) => {
                      if (!val) {
                        row.preFieldType = "";
                        row.preFieldValue = "";
                      }

                      const allFieldNames = preQueryFieldList.value.map((i) => i.sourceFieldName) || [];
                      const isLiteral = !allFieldNames?.includes(val);

                      if (isLiteral) {
                        row.preFieldType = "LITERAL";
                        row.preFieldValue = val;
                      } else {
                        row.preFieldType = "FIELD";
                        row.preFieldValue = val;
                      }
                    }, 200);

                    const onSelect = ({ sourceFieldName }) => {
                      onChange(sourceFieldName);
                    };

                    return (
                      <kui-autocomplete
                        v-model={row.preFieldValue}
                        label-key='sourceFieldName'
                        value-key='sourceFieldName'
                        clearable
                        placeholder={t("reportSubject.relationsConfigue.selectOrInput")}
                        fetch-suggestions={fetchMethod}
                        onSelect={onSelect}
                        onChange={onChange}
                      />
                    );
                  },
                  preFieldValue(row) {
                    return row.preFieldValue;
                  },
                }}
              </kui-table-edit>
            </kui-form-item>
          </kui-form>
        </div>
      ) : (
        <kui-empty
          image
          empty-text={t("reportSubject.relationsConfigue.beforeConfigTip")}
        />
      );
    };
  },
});
