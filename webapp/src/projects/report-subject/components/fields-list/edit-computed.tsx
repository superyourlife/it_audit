import { defineComponent, ref, unref } from "vue";
import { ParamList } from "..";
import CategoryList from "./category-list";
import "./edit-computed.scss";
import { FieldDataType, FieldCategoryInfosMap } from "../../constants";
import Expression from "./expression";
import { cloneDeep, groupBy } from "lodash-es";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "EditComputed",
  props: {},
  emits: ["success"],
  setup(_, { expose }) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();

    const visible = ref(false);
    const oriFieldName = ref("");
    const isEdit = ref(false);
    const formRef = ref();
    const formModel = ref<Record<string, any>>({});
    const expressionRef = ref();

    const formItems = computed(() => {
      const isDateType = formModel.value.fieldType === FieldDataType.DATE;

      return [
        {
          label: t("reportSubject.fieldsListEditComputed.name"),
          prop: "fieldName",
          required: true,
          rules: [
            { valid: "length[1,32]" },
            {
              validator: (model, value, callback) => {
                const { fields } = unref(subjectInstance)!;
                const names = fields.map((i) => i.fieldName);

                if (!isEdit.value && names.includes(value)) {
                  callback(new Error(t("reportSubject.fieldsListEditComputed.nameDuplicated")));
                } else if (
                  isEdit.value &&
                  names.includes(value) &&
                  value !== oriFieldName.value
                ) {
                  callback(new Error(t("reportSubject.fieldsListEditComputed.nameDuplicated")));
                } else {
                  callback();
                }
              },
              trigger: "blur",
            },
          ],
        },
        {
          label: t("reportSubject.fieldsListEditComputed.metricOrDimension"),
          prop: "fieldCategory",
          required: true,
        },
        {
          label: t("reportSubject.fieldsListEditComputed.type"),
          prop: "fieldType",
          required: true,
          mold: "select",
          moldProps: {
            options: unref(subjectInstance)?.dicts["FIELD_TYPE"] || [],
          },
        },
        isDateType && {
          label: t("reportSubject.fieldsListEditComputed.format"),
          prop: "fieldFormat",
          required: true,
        },
        {
          label: t("reportSubject.fieldsListEditComputed.expression"),
          prop: "expression",
        },
      ].filter(Boolean);
    });

    const fields = ref<any[]>([]);

    const buildFieldCategoryList = (fields) => {
      const groupDict = groupBy(fields as [], "fieldCategory");
      const categoryList = Object.keys(groupDict).map((key) => {
        const children = groupDict[key].map((i: any) => ({
          ...i,
          label: i.fieldName,
          value: i.fieldName,
        }));

        return {
          name: t(FieldCategoryInfosMap[key].label),
          children,
        };
      });

      return categoryList;
    };

    const functions = computed(() => {
      return (unref(subjectInstance)?.calciteFuntions || []).map((group) => ({
        name: group.groupName,
        children: group.functions.map((i) => ({
          ...i,
          label: i.functionName,
          value: i.functionValue,
        })),
      }));
    });

    const confirmAddEdit = async () => {
      await formRef.value?.validate();

      if (oriFieldName.value) {
        unref(subjectInstance)!.updateComputedField(
          oriFieldName.value,
          formModel.value
        );
      } else {
        unref(subjectInstance)!.addComputedField(formModel.value);
      }

      visible.value = false;
    };

    const onFieldDbclick = (item) => {
      expressionRef.value?.addTextToEditor(
        `\$\{${item.sourceNodeId}.${item.sourceFieldName}\}`
      );
    };

    const onFuncDbclick = (item) => {
      expressionRef.value?.addTextToEditor(item.label);
    };

    const onParamDbclick = (paramName) => {
      expressionRef.value?.addTextToEditor(`\$[${paramName}]`);
    };

    expose({
      startEdit(data, oriFields) {
        visible.value = true;
        formModel.value = cloneDeep(data);
        formRef.value?.clearValidate();
        oriFieldName.value = data.fieldName;
        fields.value = buildFieldCategoryList(oriFields);
        isEdit.value = true;
      },
      startAdd(data, oriFields) {
        visible.value = true;
        formModel.value = cloneDeep(data);
        formRef.value?.clearValidate();
        oriFieldName.value = "";
        fields.value = buildFieldCategoryList(oriFields);
        isEdit.value = false;
      },
    });

    return () => {
      const title = isEdit.value ? t("reportSubject.fieldsListEditComputed.dialogTitleNew") : t("reportSubject.fieldsListEditComputed.dialogTitleEdit");
      return (
        <kui-dialog
          v-model={visible.value}
          title={title}
          width={1200}
          height={720}
          ok-callback={confirmAddEdit}
          class="rs-computed-field-edit"
        >
          <div class="tip">
            {(function renderTip() {
              return unref(subjectInstance)?.isCrossDs ? (
                <kui-alert type="warning" closable={false} show-icon>
                  <div>
                    {t("reportSubject.fieldsListEditComputed.tipCrossDs")}
                    <kui-link
                      type="primary"
                      href="https://element.eleme.io"
                      target="_blank"
                    >
                      {t("reportSubject.fieldsListEditComputed.tipDocLink")}
                    </kui-link>
                  </div>
                </kui-alert>
              ) : (
                <kui-alert
                  title={t("reportSubject.fieldsListEditComputed.tipDbSpecific")}
                  type="warning"
                  closable={false}
                  show-icon
                />
              );
            })()}
          </div>
          <kui-row class="main">
            <kui-col span={10}>
              <kui-form
                ref={formRef}
                model={formModel.value}
                items={formItems.value}
                width="100%"
                col-num={1}
              >
                {{
                  fieldCategory() {
                    return (
                      <kui-radio-group v-model={formModel.value.fieldCategory}>
                        {Object.values(FieldCategoryInfosMap).map((item) => {
                          return (
                            <kui-radio-button label={item.value}>
                              {t(item.label)}
                            </kui-radio-button>
                          );
                        })}
                      </kui-radio-group>
                    );
                  },
                  expression() {
                    return (
                      <Expression
                        ref={expressionRef}
                        v-model={formModel.value.expression}
                      />
                    );
                  },
                }}
              </kui-form>
            </kui-col>
            <kui-col span={4}>
              <CategoryList
                data={fields.value}
                title={t("reportSubject.fieldsListEditComputed.categoryFieldTitle")}
                placeholder={t("reportSubject.fieldsListEditComputed.searchFieldPlaceholder")}
                onDbclick={onFieldDbclick}
              />
            </kui-col>
            <kui-col span={4}>
              <CategoryList
                data={functions.value}
                title={t("reportSubject.fieldsListEditComputed.categoryFuncTitle")}
                placeholder={t("reportSubject.fieldsListEditComputed.searchFuncPlaceholder")}
                onDbclick={onFuncDbclick}
              />
            </kui-col>
            <kui-col span={6}>
              <ParamList onDbclick={onParamDbclick} />
            </kui-col>
          </kui-row>
        </kui-dialog>
      );
    };
  },
});
