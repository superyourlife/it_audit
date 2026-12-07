import { ElMessage, ElMessageBox } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ref } from "vue";
import { copySubject, deleteSubject, renameSubject } from "../../../service";
import CommonMove from "./common-move";

export default defineComponent({
  name: "OperatorsSubject",
  emits: ["edit-success", "move-success", "delete-success", "copy-success"],
  setup(_, { emit, expose }) {
    const { t } = useI18n();
    const editRef = ref();
    const editVisible = ref(false);
    const editModel = ref<Record<string, any>>({});
    const editFormItems = [
      {
        label: t("reportSubject.subjectTree.subjectNameLabel"),
        prop: "subjectName",
        required: true,
        rules: [{ valid: "length[1,32]" }],
      },
    ];

    const handleEdit = (editData) => {
      editVisible.value = true;
      editModel.value = {
        ...editData,
      };
    };

    const confirmEdit = async () => {
      await editRef.value?.validate();
      await renameSubject(editModel.value);
      ElMessage.success(t("reportSubject.subjectTree.renameSuccess"));
      editVisible.value = false;
      emit("edit-success", editModel.value.id, editModel.value.subjectName);
    };

    const handleDelete = async ({ subjectName, id }) => {
      await ElMessageBox.confirm(
        t("reportSubject.subjectTree.deleteConfirmContent", { subjectName }),
        t("reportSubject.subjectTree.deleteConfirmTitle"),
        {
          confirmButtonText: t("reportSubject.common.confirm"),
          cancelButtonText: t("reportSubject.common.cancel"),
          type: "warning",
        }
      );
      await deleteSubject({
        id,
      });
      ElMessage.success(t("reportSubject.subjectTree.deleteSuccess"));
      emit("delete-success", id);
    };

    const handleCopy = async ({ subjectName, id }) => {
      await ElMessageBox.confirm(
        t("reportSubject.subjectTree.copyConfirmContent", { subjectName }),
        t("reportSubject.subjectTree.copyConfirmTitle"),
        {
          confirmButtonText: t("reportSubject.common.confirm"),
          cancelButtonText: t("reportSubject.common.cancel"),
          type: "warning",
        }
      );
      await copySubject({
        id,
      });
      ElMessage.success(t("reportSubject.subjectTree.copySuccess"));
      emit("copy-success", id);
    };

    const moveRef = ref();
    const handleMove = ({ id, type }, filterGroup) => {
      moveRef.value?.handleMove({ id, type }, filterGroup);
    };
    const handleMoveSuccess = () => {
      emit("move-success");
    };

    expose({
      handleEdit,
      handleMove,
      handleDelete,
      handleCopy,
    });

    return () => {
      return (
        <>
          <kui-dialog
            v-model={editVisible.value}
            width="500px"
            title={t("reportSubject.subjectTree.renameDialogTitle")}
            ok-callback={confirmEdit}
            destroy-on-close
          >
            <kui-form
              ref={editRef}
              model={editModel.value}
              items={editFormItems}
              width="100%"
              col-num={1}
            />
          </kui-dialog>
          <CommonMove ref={moveRef} onSuccess={handleMoveSuccess} />
        </>
      );
    };
  },
});
