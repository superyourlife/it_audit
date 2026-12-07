import { defineComponent, ref, nextTick, provide } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useRoute } from "vue-router";
import DesignerLayout from "/@/projects/report-bi/components/designer-layout";
import PivotTable from "/@/projects/report-bi/components/pivot-table";
import TableRender from "/@/projects/report-bi/components/table-render";
import { httpClient } from "@szkingdom.koca/template/utils";
import apiList from "/@/projects/report-bi/api";
import { CURRENT_SCHEMA_VERSION } from "/@/projects/report-bi/utils";

export default defineComponent({
  name: "designer",
  setup() {
    const { t } = useI18n();
    const route: any = useRoute();
    const tableRef = ref();

    const customSave = async (id, data) => {
      await httpClient!.post(apiList.saveMeta, {
        version: CURRENT_SCHEMA_VERSION,
        biType: "PIVOT_TABLE",
        id,
        meta: data,
      });
    };

    const customInit = async (id, _data) => {
      try {
        const { data } = await httpClient!.get(apiList.getMeta, { biType: "PIVOT_TABLE", id });
        if (!data) return;
        Object.assign(_data, data);
        await nextTick();
        customRefresh();
      } catch (e) {
        // ignore
      }
    };

    const customRefresh = (filterForm = {}) => {
      tableRef.value?.getData(filterForm);
    };

    const customExport = async (cmd) => {
      tableRef.value?.exportData(cmd);
    };

    // 多页面 + 多语言兼容处理
    // index.html 入口，使用koca-template，通过@szkingdom.koca/template/hooks使用 useI18n
    // bi.html 入口，不使用koca-template，通过vue-i18n使用 useI18n
    // 因此在两个入口都会用到的地方，provide一个t进行使用。
    provide("t", t);

    return () => {
      return (
        <DesignerLayout
          type="pivotTable"
          title={route.query.name}
          id={route.query.id}
          customSave={customSave}
          customInit={customInit}
          customRefresh={customRefresh}
          customExport={customExport}
        >
          {{
            default: (state) => {
              return <PivotTable state={state} ref={tableRef} isDesign={true} />;
            },
            preview: (state) => {
              return <TableRender state={state} type="pivot" />;
            },
          }}
        </DesignerLayout>
      );
    };
  },
});
