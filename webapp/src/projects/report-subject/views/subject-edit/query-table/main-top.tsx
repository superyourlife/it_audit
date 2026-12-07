import { defineComponent, unref } from "vue";
import { ParamList } from "/@/projects/report-subject/components";
import { useQueryContext } from "../query-context-provider";
import { useSubjectContext } from "../subject-context-provider";
import { ParamsType } from "@/projects/report-subject/constants";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "MainTop",
  setup(_) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();
    const { detail } = useQueryContext();

    const tableRef = ref();

    const items = computed(() => {
      return [
        {
          type: "selection",
        },
        {
          prop: "sourceFieldName",
          label: t("reportSubject.fieldsList.physicalFieldName"),
        },
        {
          prop: "sourceFieldType",
          label: t("reportSubject.fieldsList.physicalFieldType"),
          width: "120px",
        },
        {
          prop: "remark",
          label: t("reportSubject.fieldsList.remark"),
        },
        {
          prop: "fieldName",
          label: t("reportSubject.fieldsListEditNormal.fieldName"),
          width: "140px",
          "render-cell": (row) => {
            return (
              <kui-input v-model={row.fieldName} style={{ width: "100px" }} />
            );
          },
        },
        {
          prop: "fieldType",
          label: t("reportSubject.fieldsListEditNormal.fieldType"),
          width: "160px",
          "render-cell": (row) => {
            return (
              <kui-select
                v-model={row.fieldType}
                options={unref(subjectInstance)?.dicts["FIELD_TYPE"] || []}
                style={{ width: "130px" }}
              />
            );
          },
        },
        {
          prop: "fieldFormat",
          label: t("reportSubject.fieldsListEditNormal.fieldFormat"),
          width: "140px",
          "render-cell": (row) => {
            return row.fieldType === ParamsType.DATE ? (
              <kui-input v-model={row.fieldFormat} style={{ width: "100px" }} />
            ) : (
              <div />
            );
          },
        },
      ];
    });
    const handleSelectionChange = (selections) => {
      detail.tableDetail.columns = selections.map((i) => i.sourceFieldName);
    };

    watch(
      () => detail.tableDetail.fields,
      (nv) => {
        if (nv) {
          nextTick(() => {
            nv.forEach((item) => tableRef.value?.toggleRowSelection(item));
          });
        }
      },
      { immediate: true }
    );
    return () => {
      return (
        <div class="top">
          <div class="left">
            <kui-table
              ref={tableRef}
              data={detail.tableDetail.fields}
              border
              height="100%"
              items={items.value}
              onSelectionChange={handleSelectionChange}
            />
          </div>
          <div class="right">
            <ParamList enableDbClick={false} />
          </div>
        </div>
      );
    };
  },
});
