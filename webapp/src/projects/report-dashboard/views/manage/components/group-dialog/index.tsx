import { defineComponent, reactive, ref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ElMessage } from "element-plus";
import { createGroupTree, updateGroupTree } from "../../apis";
import "./index.scss";

export default defineComponent({
  name: "GroupDialog",
  props: {
    id: {
      type: String,
      default: "",
    },
  },
  emits: ["create"],
  setup(props, ctx) {
    const { t } = useI18n();
    const dialogPage = ref<any>(null);

    const model = reactive({
      groupName: "",
      // groupCode: "",
    });

    const items = [
      {
        mold: "input",
        prop: "groupName",
        label: t("reportDashboard.manage.groupDialog.groupName"),
        size: "small",
        required: true,
        itemWidth: "calc(100% - 32px)",
        rules: [{ valid: "length[1,64]" }],
      },
      // {
      //   mold: "input",
      //   prop: "groupCode",
      //   label: "分组代码",
      //   required: true,
      //   width: "300px",
      //   rules: [
      //     { valid: "length[1,64]" },
      //   ],
      // },
    ];

    const addDefault = reactive({
      groupName: "",
      groupCode: "",
    });

    const isAdd = ref(false);
    const idRef = ref(-999);

    /**
     *
     * @param isCreate 是否为新增
     * @param id 新增时代表父级id，更新时代表当前id
     */
    const open = (isCreate: boolean, id: number, group: any) => {
      isAdd.value = isCreate;
      idRef.value = id;
      if (dialogPage.value) {
        if (isCreate) {
          addDefault.groupName = "";
          addDefault.groupCode = "";
        } else {
          addDefault.groupName = group.groupName;
          addDefault.groupCode = group.groupCode;
        }
        dialogPage.value.showAddDialog();
      }
    };

    const btns = [
      {
        key: "cancel",
        text: t("reportDashboard.manage.groupDialog.cancel"),
        size: "small",
        type: "default",
        click: () => {
          dialogPage.value.hideDialog();
        },
      },
      {
        key: "ok",
        text: t("reportDashboard.manage.groupDialog.confirm"),
        size: "small",
        click: async () => {
          // 添加分组、修改
          try {
            const id = idRef.value;
            if (isAdd.value) {
              const { data } = (await createGroupTree({
                groupName: model.groupName,
                // groupCode: model.groupCode,
                parentId: id,
              })) as any;
              dialogPage.value.hideDialog();
              ctx.emit("create", data);
              ElMessage.success(t("reportDashboard.manage.groupDialog.addSuccess"));
            } else {
              await updateGroupTree({
                groupName: model.groupName,
                // groupCode: model.groupCode,
                id,
              });
              dialogPage.value.hideDialog();
              ctx.emit("create");
              ElMessage.success(t("reportDashboard.manage.groupDialog.updateSuccess"));
            }
          } catch (e) {}
          dialogPage.value.hideDialog();
        },
      },
    ];

    ctx.expose({ open });

    return () => {
      return (
        <kui-dialog-page
          class="group-container"
          ref={dialogPage}
          customTitle={() =>
            isAdd.value
              ? t("reportDashboard.manage.groupDialog.addGroupTitle")
              : t("reportDashboard.manage.groupDialog.editGroupTitle")
          }
          model={model}
          items={items}
          btns={btns}
          size="small"
          add-default={addDefault}
          width="600px"
          label-width={120}
        ></kui-dialog-page>
      );
    };
  },
});
