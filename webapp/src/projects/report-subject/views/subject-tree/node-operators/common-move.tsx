import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ref } from "vue";
import { moveGroup, moveSubject } from "../../../service";
import { NodeTypes } from "../types";

export default defineComponent({
  name: "CommonMove",
  emits: ["success"],
  setup(_, { emit, expose }) {
    const { t } = useI18n();
    const canSelectGroups = ref<any[]>([]);
    const treeProps = {
      label: "groupName",
      value: "id",
    };
    const formRef = ref();
    const dialogVisible = ref(false);
    const formModel = ref<Record<string, any>>({});

    const handleMove = ({ id, type }, groups) => {
      dialogVisible.value = true;
      formModel.value = {
        id,
        type,
      };
      canSelectGroups.value = groups;
    };

    const confirmMove = async () => {
      if (!formModel.value.parentId) {
        ElMessage.warning(t("reportSubject.subjectTree.moveSelectGroupTip"));
        return;
      }

      if (formModel.value.type === NodeTypes.GROUP) {
        await moveGroup({
          ...formModel.value,
        });
      } else {
        await moveSubject({
          ...formModel.value,
          groupId: formModel.value.parentId,
        });
      }

      ElMessage.success(t("reportSubject.subjectTree.moveSuccess"));
      dialogVisible.value = false;
      emit("success");
    };

    expose({
      handleMove,
    });

    return () => {
      return (
        <kui-dialog
          v-model={dialogVisible.value}
          width="500px"
          title={t("reportSubject.subjectTree.moveDialogTitle")}
          ok-callback={confirmMove}
          destroy-on-close
        >
          <kui-form ref={formRef} model={formModel.value}>
            <kui-form-item label={t("reportSubject.subjectTree.moveSelectGroupLabel")} prop="id" required width="300px">
              <kui-tree-select
                v-model={formModel.value.parentId}
                data={canSelectGroups.value}
                check-strictly
                clearable
                fit-input-width
                default-expand-all
                render-after-expand={false}
                placeholder={t("reportSubject.subjectTree.moveSelectGroupPlaceholder")}
                value-key="id"
                props={treeProps}
              />
            </kui-form-item>
          </kui-form>
        </kui-dialog>
      );
    };
  },
});
