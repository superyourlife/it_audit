/*
 * @Author: luoguo
 * @Date: 2024-08-07 15:17:01
 * @LastEditTime: 2024-09-03 18:22:47
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, reactive, ref } from "vue";

import { ElMessage } from "element-plus";

import "./index.scss";
import { copyReport, getGroupTree } from "../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ReportCopyDlg",
  emits: ["confirm"],
  setup(props, ctx) {
    const show = ref(false);
    const treeData = ref([]);
    const { t } = useI18n();

    const model = reactive<any>({
      groupId: "",
      sheetName: "",
      remark: "",
      id: "",
    });

    const items = computed(() => [
      {
        mold: "input",
        prop: "sheetName",
        label: t("manager.sheet.name"),
        required: true,
        itemWidth: "calc(100% - 32px)",
        rules: [{ valid: "length[1,64]" }],
        width: "100%",
      },
      {
        mold: "tree-select",
        prop: "groupId",
        label: t("manager.sheet.group"),
        required: true,
        itemWidth: "calc(100% - 32px)",
        width: "100%",
        data: treeData.value,
        valueKey: "id",
        nodeKey: "id",
        props: {
          label: "groupName",
        },
        // defaultExpandAll: true,
        renderAfterExpand: false,
      },
      {
        mold: "input",
        prop: "remark",
        label: t("manager.sheet.remark"),
        required: false,
        itemWidth: "calc(100% - 32px)",
        rules: [{ valid: "length[1,64]" }],
        width: "100%",
      },
    ]);

    const setTreeData = async () => {
      const { data } = await getGroupTree();
      treeData.value = [data] as any;
    };
    /**
     *
     * @param groupId 分组id
     */
    const open = async (report) => {
      await setTreeData();
      Object.assign(model, report);
      model.sheetName = model.sheetName + t("manager.sheet.copy");
      formRef.value?.clearValidate();
      show.value = true;
    };

    const formRef = ref();
    const onConfirm = async () => {
      const valid = await formRef.value?.validate();
      if (valid) {
        const params = { ...model };
        await copyReport(params);
        ctx.emit("confirm");
        ElMessage.success(t("manager.sheet.copySuccess"));
        show.value = false;
      }
    };

    ctx.expose({ open });

    return () => {
      return (
        <kui-dialog
          title={t("manager.sheet.copyTitle")}
          v-model={show.value}
          width="600px"
          ok-callback={onConfirm}
        >
          <kui-form ref={formRef} model={model} items={items.value} size={"small"}></kui-form>
        </kui-dialog>
      );
    };
  },
});
