/*
 * @Author: luoguo
 * @Date: 2024-08-07 15:17:01
 * @LastEditTime: 2024-09-03 18:22:47
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, reactive, ref, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ElMessage } from "element-plus";

import "./index.scss";
import { createTable, initSchema, updateTable } from "../../apis";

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
    const show = ref(false);

    const model = reactive<any>({
      groupId: "",
      name: "",
      remark: "",
      fixed: "N", // 默认BI页面
      __tableId: "",
    });

    const items = computed(() => {
      const baseItems: any[] = [
        {
          mold: "input",
          prop: "name",
          label: t("reportDashboard.manage.tableAdd.sheetName"),
          required: true,
          itemWidth: "calc(100% - 32px)",
          rules: [{ valid: "length[1,64]" }],
        },
        {
          mold: "input",
          prop: "remark",
          label: t("reportDashboard.manage.tableAdd.remark"),
          required: false,
          itemWidth: "calc(100% - 32px)",
          rules: [{ valid: "length[1,64]" }],
        },
        {
          mold: "radio-group",
          prop: "fixed",
          label: t("reportDashboard.manage.tableAdd.pageType"),
          required: true,
          itemWidth: "calc(100% - 32px)",
          disabled: !isAddTag.value, // 编辑时禁用页面类型修改
          options: [
            { label: t("reportDashboard.manage.tableAdd.biPage"), value: "N" },
            { label: t("reportDashboard.manage.tableAdd.dashboardPage"), value: "Y" },
          ],
        },
      ];

      // 当选择大屏页面时，添加宽高输入框
      if (model.fixed === "Y") {
        baseItems.push(
          {
            mold: "number",
            prop: "width",
            label: t("reportDashboard.manage.tableAdd.width"),
            required: true,
            min: 1,
            disabled: !isAddTag.value, // 编辑时禁用宽度修改
          },
          {
            mold: "number",
            prop: "height",
            label: t("reportDashboard.manage.tableAdd.height"),
            required: true,
            min: 1,
            disabled: !isAddTag.value, // 编辑时禁用高度修改
          },
        );
      }

      return baseItems;
    });

    let isAddTag = ref(true);

    const addDefault = {
      name: "",
      remark: "",
      fixed: "N",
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
          const { data } = await createTable(params, { timeout: 30 * 1000 });
          await initSchema(data, {
            isFixed: params.fixed === "Y",
            width: params.width,
            height: params.height,
          });
        } else {
          await updateTable(params);
        }
        ctx.emit("confirm", isAddTag.value);
        ElMessage.success(
          isAddTag.value
            ? t("reportDashboard.manage.tableAdd.addSuccess")
            : t("reportDashboard.manage.tableAdd.editSuccess"),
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
              ? t("reportDashboard.manage.tableAdd.addTitle")
              : t("reportDashboard.manage.tableAdd.editTitle")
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
