import { defineComponent, computed, inject } from "vue";
import { SvgIcon } from "..";
import { FieldDataType, FieldCategory, QueryInfosMap } from "../../constants";
import { isComputedField } from "../fields-list/utils";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "FieldsListOuter",
  props: ["tableHeight"],
  setup() {
    const { t } = useI18n();
    const previewData: any = inject("PREVIEW_DATA");
    const dicts = inject("GLOBAL_DICTS") as Ref;

    const items = computed(() => {
      return [
        {
          prop: "fieldCategory",
          label: t("reportSubject.fieldsListOuter.metricOrDimension"),
          width: "100px",
          "render-cell": (_, value, __) => {
            const label = value === FieldCategory.METRIC ? t("reportSubject.fieldsList.metric") : t("reportSubject.fieldsList.dimension");
            const tagType =
              value === FieldCategory.METRIC ? "default" : "success";
            return <kui-tag type={tagType}>{label}</kui-tag>;
          },
        },
        {
          prop: "sourceNodeName",
          label: t("reportSubject.fieldsListOuter.query"),
          "render-cell": (row) => {
            const IconName = QueryInfosMap[row.sourceNodeType]?.icon;

            return isComputedField(row) ? (
              <div class="is-computed">{t("reportSubject.fieldsList.computedTag")}</div>
            ) : (
              <div class="query-name">
                {IconName && (
                  <SvgIcon class="query-type-icon" name={IconName} />
                )}
                {row.sourceNodeName}
              </div>
            );
          },
        },
        {
          prop: "fieldName",
          label: t("reportSubject.fieldsListOuter.fieldName"),
        },
        {
          prop: "fieldType",
          label: t("reportSubject.fieldsListOuter.fieldType"),
          "render-cell": (row, value, __) => {
            const fieldTypeName = (dicts.value["CUSTOM_PARAM_TYPE"] || []).find(
              (i) => i.value === value
            )?.label;
            return value === FieldDataType.DATE
              ? `${fieldTypeName}:${row.fieldFormat || ""}`
              : fieldTypeName;
          },
        },
        {
          prop: "sourceFieldName",
          label: t("reportSubject.fieldsListOuter.physicalFieldName"),
          "render-cell": (row, value, __) => {
            return isComputedField(row) ? (
              <div class="is-computed">{t("reportSubject.fieldsList.computedTag")}</div>
            ) : (
              value
            );
          },
        },
        {
          prop: "sourceFieldType",
          label: t("reportSubject.fieldsListOuter.physicalFieldType"),
          "render-cell": (row, value, __) => {
            const fieldTypeName = (dicts.value["FIELD_TYPE"] || []).find(
              (i) => i.value === value
            )?.label;

            return isComputedField(row) ? (
              <div class="is-computed">{t("reportSubject.fieldsList.computedTag")}</div>
            ) : (
              fieldTypeName
            );
          },
        },
        {
          prop: "remark",
          label: t("reportSubject.fieldsListOuter.remark"),
        },
      ].filter(Boolean);
    });

    const sortedFields = computed(() => {
      const oriFields = previewData.value?.fields.slice(0) || [];

      return oriFields.sort((a) => {
        if (a.fieldCategory === FieldCategory.METRIC) {
          return -1;
        } else if (a.fieldCategory === FieldCategory.DIMENSION) {
          return 1;
        } else {
          return 0;
        }
      });
    });

    const dynamicRowClass = ({ row }) => {
      return row.isShow !== "1" ? "user-hidden-row" : "";
    };

    return () => {
      return (
        <div class="fields-list">
          <div class="fields-list-content" style="height: calc(100% - 50px)">
            <kui-table
              data={sortedFields.value}
              items={items.value}
              height="100%"
              scrollbar-always-on={true}
              row-class-name={dynamicRowClass}
            />
          </div>
        </div>
      );
    };
  },
});
