import { defineComponent } from "vue";
import { queryHeaderConfig, saveHeaderConfig } from "../../apis";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ConfigExport",
  setup(props, { expose }) {
    const headerList = ref([]);
    const reportId = ref("");
    const showDrawer = ref(false);
    const { t } = useI18n();
    const items = [
      {
        prop: "title",
        label: t("manager.title"),
        width: 240,
        props: {
          disabled: true,
        },
      },
      {
        prop: "display",
        label: t("manager.display"),
        mold: "switch",
        width: 80,
      },
      {
        prop: "showTitle",
        label: t("manager.showTitle"),
        width: 240,
      },
      {
        prop: "colWidth",
        label: t("manager.colWidth"),
        width: 160,
        mold: "number",
        moldProps: {
          precision: 1,
        },
      },
    ];
    const btns = [
      {
        text: t("manager.cancel"),
        key: "cancel",
        type: null,
        click: () => {
          showDrawer.value = false;
        },
      },
      {
        text: "确认",
        key: "ok",
        click: async () => {
          const data = {
            reportId: reportId.value,
            configJson: headerList.value,
          };
          await saveHeaderConfig(data);
          ElMessage.success(t("manager.updateSuccess"));
          showDrawer.value = false;
        },
      },
    ];
    const open = async (row) => {
      reportId.value = row.id;
      const { data } = await queryHeaderConfig(row.id);
      headerList.value = data || [];
      showDrawer.value = true;
    };
    expose({ open });
    return () => {
      return (
        <kui-drawer
          v-model={showDrawer.value}
          title={t("manager.exportConfig")}
          size="800px"
          btns={btns}
        >
          <kui-editlist
            width="100%"
            v-model={headerList.value}
            items={items}
            addable={false}
            deleteable={false}
          ></kui-editlist>
        </kui-drawer>
      );
    };
  },
});
