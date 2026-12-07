/*
 * @Author: luoguo
 * @Date: 2024-08-07 15:17:01
 * @LastEditTime: 2024-09-03 18:22:47
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, reactive, ref, inject } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ElMessage } from "element-plus";

import "./index.scss";
import { createTable, updateTable } from "../../apis";

export default defineComponent({
  name: "TableDialogAdd",
  props: {
    id: {
      type: String,
      default: "",
    },
  },
  emits: ["confirm"],
  setup(props, ctx) {
    const { t } = useI18n();
    const biType = inject<string>("biType", "PIVOT_TABLE");
    const show = ref(false);

    const model = reactive<any>({
      groupId: "",
      sheetName: "",
      remark: "",
      __tableId: "",
    });

    const items = ref<any[]>([
      {
        mold: "input",
        prop: "sheetName",
        label: t("reportBi.pivotTable.manage.tableAdd.sheetName"),
        required: true,
        itemWidth: "calc(100% - 32px)",
        rules: [{ valid: "length[1,64]" }],
      },
      {
        mold: "input",
        prop: "remark",
        label: t("reportBi.pivotTable.manage.tableAdd.remark"),
        required: false,
        itemWidth: "calc(100% - 32px)",
        rules: [{ valid: "length[1,64]" }],
      },
    ]);

    let isAddTag = ref(true);

    const addDefault = {
      sheetName: "",
      remark: "",
    };
    /**
     *
     * @param groupId 分组id
     */
    const open = async (groupId: number, table) => {
      isAddTag.value = !table;
      if (table) {
        Object.assign(model, table);
      } else {
        Object.assign(model, addDefault);
      }
      formRef.value?.clearValidate();
      show.value = true;
      model.groupId = groupId;
      if (table) {
        model.__tableId = table.id;
      }
    };

    const formRef = ref();
    const onConfirm = async () => {
      const valid = await formRef.value?.validate();
      if (valid) {
        const params = { ...model, biType: biType };
        if (isAddTag.value) {
          await createTable(params, { timeout: 30 * 1000 });
        } else {
          await updateTable(params);
        }
        ctx.emit("confirm", isAddTag.value);
        ElMessage.success(
          isAddTag.value
            ? t("reportBi.pivotTable.manage.tableAdd.addSuccess")
            : t("reportBi.pivotTable.manage.tableAdd.editSuccess"),
        );
        show.value = false;
      }
    };

    ctx.expose({ open });

    return () => {
      return (
        <kui-dialog
          class="page-add-container"
          title={
            isAddTag.value
              ? t("reportBi.pivotTable.manage.tableAdd.addTitle")
              : t("reportBi.pivotTable.manage.tableAdd.editTitle")
          }
          v-model={show.value}
          width="600px"
          ok-callback={onConfirm}
        >
          <kui-form
            ref={formRef}
            model={model}
            items={items.value}
            size={"small"}
            label-width={120}
          ></kui-form>
        </kui-dialog>
      );
    };
  },
});
