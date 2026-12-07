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
import { createTable, updateTable } from "../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";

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
    const show = ref(false);
    const { t } = useI18n();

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
        label: t("manager.sheet.name"),
        required: true,
        itemWidth: "calc(100% - 32px)",
        rules: [{ valid: "length[1,64]" }],
      },
      {
        mold: "input",
        prop: "remark",
        label: t("manager.sheet.remark"),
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
        const params = { ...model };
        if (isAddTag.value) {
          await createTable(params, { timeout: 30 * 1000 });
        } else {
          await updateTable(params);
        }
        ctx.emit("confirm", isAddTag.value);
        ElMessage.success(
          isAddTag.value ? t("manager.sheet.addSuccess") : t("manager.sheet.updateSuccess"),
        );
        show.value = false;
      }
    };

    ctx.expose({ open });

    return () => {
      return (
        <kui-dialog
          class="page-add-container"
          title={isAddTag.value ? t("manager.sheet.add") : t("manager.sheet.edit")}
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
