import { defineComponent, ref, nextTick, provide } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useRoute } from "vue-router";
import DesignerLayout from "/@/projects/report-bi/components/designer-layout";
import ListTable from "/@/projects/report-bi/components/list-table";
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
        biType: "AD_HOC",
        id,
        meta: data,
      });
    };

    const customInit = async (id, _data) => {
      try {
        const { data } = await httpClient!.get(apiList.getMeta, { biType: "AD_HOC", id });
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

    provide("t", t);

    return () => {
      return (
        <DesignerLayout
          type="adhoc"
          title={route.query.name}
          id={route.query.id}
          customSave={customSave}
          customInit={customInit}
          customRefresh={customRefresh}
          customExport={customExport}
        >
          {{
            default: (state) => {
              return <ListTable state={state} ref={tableRef} isDesign={true} />;
            },
            preview: (state) => {
              return <TableRender state={state} type="adhoc" />;
            },
          }}
        </DesignerLayout>
      );
    };
  },
});
