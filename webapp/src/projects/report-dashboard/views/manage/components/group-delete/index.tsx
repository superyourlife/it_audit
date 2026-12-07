import { defineComponent, reactive, ref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ElMessage } from "element-plus";
import InstanceWarning from "/@/projects/report-dashboard/assets/img/instance-warning.svg";
import "./index.scss";
import { deleteGroupTree } from "../../apis";

export default defineComponent({
  name: "DeleteModel",
  emits: ["delete"],
  setup(props, ctx) {
    const { t } = useI18n();
    const dialogPage = ref<any>(null);

    const visible = ref(false);

    const group = reactive({
      id: 0,
      name: "",
    });

    const open = (data) => {
      group.id = data.id;
      group.name = data.groupName;
      visible.value = true;
    };

    const onConfirm = async () => {
      if (!group.id) return;
      await deleteGroupTree({
        id: group.id,
      });
      visible.value = false;
      ctx.emit("delete", group.id);
      ElMessage.success(t('reportDashboard.manage.groupDelete.deleteSuccess'));
    };

    const onCancel = () => {
      visible.value = false;
    };

    ctx.expose({ open });

    return () => {
      return (
        <kui-dialog
          ref={dialogPage}
          title={t('reportDashboard.manage.groupDelete.deleteGroupTitle')}
          v-model={visible.value}
          width="450px"
          top="calc(50vh - 122px)"
          ok-callback={onConfirm}
          cancel-callback={onCancel}
          v-slots={{
            default() {
              return visible.value ? (
                <div class="delete-group-model">
                  <div class="warn-icon">
                    <kui-icon size={24}>
                      <img src={InstanceWarning}/>
                    </kui-icon>
                  </div>
                  <div class="model-content">
                    <p class="title">{t('reportDashboard.manage.groupDelete.deleteWarning')}</p>
                    <div class="content">
                      <p style="margin-top: 4px;">{t('reportDashboard.manage.groupDelete.confirmDelete', { groupName: group.name })}</p>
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
