import { defineComponent, reactive, ref } from "vue";

import { ElMessage } from "element-plus";

import "./index.scss";
import iconWarning from "/@/assets/icons/instance-warning.svg";
import { deleteTable } from "../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "DeleteTable",
  emits: ["delete"],
  setup(props, ctx) {
    const dialogPage = ref<any>(null);
    const { t } = useI18n();

    const visible = ref(false);

    const group = reactive({
      id: 0,
      name: "",
    });

    const open = (data) => {
      group.id = data.id;
      group.name = data.sheetName;
      visible.value = true;
    };

    const onConfirm = async () => {
      if (!group.id) return;
      await deleteTable({
        id: group.id,
      });
      visible.value = false;
      ctx.emit("delete", group.id);
      ElMessage.success(t("manager.sheet.deleteSuccess"));
    };

    const onCancel = () => {
      visible.value = false;
    };

    ctx.expose({ open });

    return () => {
      return (
        <kui-dialog
          ref={dialogPage}
          title={t("manager.sheet.delete")}
          v-model={visible.value}
          width="450px"
          top="calc(50vh - 122px)"
          ok-callback={onConfirm}
          cancel-callback={onCancel}
          v-slots={{
            default() {
              return visible.value ? (
                <div class="delete-model">
                  <div class="warn-icon">
                    <kui-icon size={24}>
                      <kui-svg-icon data={iconWarning} original></kui-svg-icon>
                    </kui-icon>
                  </div>
                  <div class="model-content">
                    <p class="title">
                      {t("manager.sheet.delete")} - {group.name}
                    </p>
                    <div class="content">
                      <p style="margin-top: 4px;">
                        {t("manager.sheet.deleteConfirm", { name: group.name })}
                      </p>
                    </div>
                  </div>
                </div>
              ) : (
                <div></div>
              );
            },
          }}
        ></kui-dialog>
      );
    };
  },
});
