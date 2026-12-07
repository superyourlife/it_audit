import { Plus, Search } from "@szkingdom.koca/icons-vue";
import { defineComponent, unref } from "vue";
import { FieldDataType, FieldCategory, QueryInfosMap } from "../../constants";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import EditComputed from "./edit-computed";
import EditNormal from "./edit-normal";
import { merge, omit } from "lodash-es";
import { isComputedField } from "./utils";
import { SvgIcon } from "..";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "FieldsList",
  props: {
    readonly: {
      type: Boolean,
      default: false,
    },
  },
  emits: [],
  setup(props) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();

    const editNormalRef = ref();
    const editComputedRef = ref();
    const currentEditRow = ref();
    const searchStr = ref("");

    const items = computed(() => {
      return [
        {
          prop: "fieldCategory",
          label: t("reportSubject.fieldsList.metricOrDimension"),
          width: "100px",
          "render-cell": (_, value, __) => {
            const label = value === FieldCategory.METRIC ? t("reportSubject.fieldsList.metric") : t("reportSubject.fieldsList.dimension");
            const tagType = value === FieldCategory.METRIC ? "default" : "success";
            return <kui-tag type={tagType}>{label}</kui-tag>;
          },
        },
        {
          prop: "sourceNodeId",
          label: t("reportSubject.fieldsList.query"),
          "render-cell": (row, value) => {
            const query = unref(subjectInstance)?.getQueryById(value);
            const IconName = QueryInfosMap[query?.type]?.icon;
            const label = query?.name;

            return isComputedField(row) ? (
              <div class='is-computed'>
                <kui-tag>{t("reportSubject.fieldsList.computedTag")}</kui-tag>
              </div>
            ) : (
              <div class='query-name'>
                {IconName && (
                  <SvgIcon
                    class='query-type-icon'
                    name={IconName}
                  />
                )}
                {label}
              </div>
            );
          },
        },
        {
          prop: "fieldName",
          label: t("reportSubject.fieldsList.fieldName"),
        },
        {
          prop: "fieldType",
          label: t("reportSubject.fieldsList.fieldType"),
          "render-cell": (row, value, __) => {
            const fieldTypeName = (unref(subjectInstance)?.dicts["FIELD_TYPE"] || []).find(
              (i) => i.value === value
            )?.label;
            return value === FieldDataType.DATE ? `${fieldTypeName}:${row.fieldFormat || ""}` : fieldTypeName;
          },
        },
        {
          prop: "sourceFieldName",
          label: t("reportSubject.fieldsList.physicalFieldName"),
          "render-cell": (row, value, __) => {
            return isComputedField(row) ? (
              <div class='is-computed'>
                <kui-tag>{t("reportSubject.fieldsList.computedTag")}</kui-tag>
              </div>
            ) : (
              value
            );
          },
        },
        {
          prop: "sourceFieldType",
          label: t("reportSubject.fieldsList.physicalFieldType"),
          "render-cell": (row, value, __) => {
            return isComputedField(row) ? (
              <div class='is-computed'>
                <kui-tag>{t("reportSubject.fieldsList.computedTag")}</kui-tag>
              </div>
            ) : (
              value
            );
          },
        },
        {
          prop: "remark",
          label: t("reportSubject.fieldsList.remark"),
        },
        !props.readonly && {
          prop: "operations",
          label: t("reportSubject.fieldsList.operations"),
          "show-overflow-tooltip": false,
          "render-cell": (row) => {
            return (
              <div class='operations'>
                <kui-tooltip
                  effect='dark'
                  content={row.fieldCategory === FieldCategory.METRIC ? t("reportSubject.fieldsList.convertToDimension") : t("reportSubject.fieldsList.convertToMetric")}
                  placement='bottom'
                >
                  <SvgIcon
                    name='change'
                    onClick={() => toggleFieldType(row)}
                  />
                </kui-tooltip>

                <kui-tooltip
                  effect='dark'
                  content={t("reportSubject.fieldsList.copy")}
                  placement='bottom'
                >
                  <SvgIcon
                    name='copy'
                    onClick={() => copy(row)}
                  />
                </kui-tooltip>

                <kui-tooltip
                  effect='dark'
                  content={t("reportSubject.fieldsList.edit")}
                  placement='bottom'
                >
                  <SvgIcon
                    name='edit'
                    onClick={() => edit(row)}
                  />
                </kui-tooltip>

                <kui-tooltip
                  effect='dark'
                  content={row.isShow === "1" ? t("reportSubject.fieldsList.clickToHide") : t("reportSubject.fieldsList.clickToShow")}
                  placement='bottom'
                >
                  <SvgIcon
                    name={row.isShow === "1" ? "display" : "hide"}
                    onClick={() => toggleVisible(row)}
                  />
                </kui-tooltip>

                {isComputedField(row) && (
                  <kui-tooltip
                    effect='dark'
                    content={t("reportSubject.fieldsList.delete")}
                    placement='bottom'
                  >
                    <SvgIcon
                      name='delete'
                      onClick={() => deleteComputed(row)}
                    />
                  </kui-tooltip>
                )}
              </div>
            );
          },
        },
      ].filter(Boolean);
    });

    const sortedFields = computed(() => {
      const oriFields = unref(subjectInstance)?.fields || [];
      const filterMethod = (i) => i.fieldName.includes(searchStr.value) || i.sourceFieldName.includes(searchStr.value);

      return oriFields
        .sort((a) => {
          if (a.fieldCategory === FieldCategory.METRIC) {
            return 1;
          } else if (a.fieldCategory === FieldCategory.DIMENSION) {
            return -1;
          } else {
            return 0;
          }
        })
        .filter(filterMethod);
    });

    const dynamicRowClass = ({ row }) => {
      return row.isShow !== "1" ? "user-hidden-row" : "";
    };

    const addComputedField = () => {
      const field = {
        fieldCategory: FieldCategory.METRIC,
        fieldName: "",
        fieldType: "",
        fieldFormat: "",
        expression: "",
      };
      editComputedRef.value.startAdd(field, unref(subjectInstance)?.fields || []);
    };

    const deleteComputed = (row) => {
      unref(subjectInstance)!.deleteComputedField(row.fieldName);
    };

    const copy = (field) => {
      const copyField = {
        ...omit(field, ["id", "sourceNodeId", "sourceNodeName", "sourceFieldName", "sourceFieldType"]),
        fieldName: `${field.fieldName}_copy`,
      } as any;

      if (isComputedField(field)) {
        copyField.expression = field.expression;
      } else {
        copyField.expression = `\$\{${field.sourceNodeId}.${field.sourceFieldName}\}`;
      }
      editComputedRef.value.startAdd(copyField, unref(subjectInstance)?.fields || []);
    };

    const edit = (row) => {
      currentEditRow.value = row;
      if (isComputedField(row)) {
        editComputedRef.value.startEdit(row, unref(subjectInstance)?.fields || []);
      } else {
        editNormalRef.value.startEdit(row);
      }
    };

    const onEditSuccess = (newData) => {
      merge(currentEditRow.value, newData);
      currentEditRow.value = null;
    };

    const toggleFieldType = (row) => {
      if (row.fieldCategory === FieldCategory.METRIC) {
        row.fieldCategory = FieldCategory.DIMENSION;
      } else {
        row.fieldCategory = FieldCategory.METRIC;
      }
    };

    const toggleVisible = (row) => {
      if (row.isShow === "1") {
        row.isShow = "0";
      } else {
        row.isShow = "1";
      }
    };

    return () => {
      return (
        <div>
          <div class='fields-list'>
            <div class='toolbar'>
              <div class='search'>
                <kui-input
                  v-model={searchStr.value}
                  placeholder={t("reportSubject.fieldsList.searchFieldPlaceholder")}
                  suffix-icon={Search}
                />
              </div>
              {!props.readonly && (
                <kui-button
                  type='primary'
                  icon={Plus}
                  onClick={addComputedField}
                >
                  {t("reportSubject.fieldsList.newComputedField")}
                </kui-button>
              )}
            </div>

            <kui-table
              data={sortedFields.value}
              items={items.value}
              row-class-name={dynamicRowClass}
              height='400px'
            />
          </div>
          <EditNormal
            ref={editNormalRef}
            onSuccess={onEditSuccess}
          />
          <EditComputed ref={editComputedRef} />
        </div>
      );
    };
  },
});
