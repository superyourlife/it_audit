import { ElMessage, ElMessageBox } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { ref, computed } from "vue";
import { createGroup, deleteGroup, updateGroup } from "../../../service";
import CommonMove from "./common-move";

export default defineComponent({
  name: "OperatorsGroup",
  props: {},
  emits: ["success"],
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const createEditRef = ref();
    const isCreate = ref(false);
    const createEditVisible = ref(false);
    const createEditModel = ref<Record<string, any>>({});
    const createEditTitle = computed(() => {
      return isCreate.value ? t("reportSubject.subjectTree.groupCreateTitle") : t("reportSubject.subjectTree.groupRenameTitle");
    });
    const createEditFormItems = computed(() => {
      return [
        isCreate.value && {
          label: t("reportSubject.subjectTree.groupFormParentLabel"),
          prop: "parentId",
          required: true,
          disabled: true,
          mold: "select",
          options: [
            {
              label: createEditModel.value?.parentGroupName,
              value: createEditModel.value?.parentGroupId,
            },
          ],
        },
        {
          label: t("reportSubject.subjectTree.groupFormNameLabel"),
          prop: "groupName",
          required: true,
          rules: [{ valid: "length[1,32]" }],
        },
      ].filter(Boolean);
    });

    const confirmCreateEdit = async () => {
      await createEditRef.value?.validate();

      const api = isCreate.value ? createGroup : updateGroup;
      await api(createEditModel.value);
      ElMessage.success(isCreate.value ? t("reportSubject.subjectTree.groupCreateSuccess") : t("reportSubject.subjectTree.groupRenameSuccess"));
      createEditVisible.value = false;
      emit("success");
    };

    const handleAdd = ({ groupName, id }) => {
      createEditVisible.value = true;
      isCreate.value = true;

      createEditModel.value = {
        parentGroupId: id,
        parentGroupName: groupName,
        parentId: id,
      };
    };
    const handleEdit = (editData) => {
      createEditVisible.value = true;
      isCreate.value = false;
      createEditModel.value = {
        ...editData,
      };
    };
    const handleDelete = async ({ groupName, id }) => {
      await ElMessageBox.confirm(
        t("reportSubject.subjectTree.groupDeleteConfirmContent", { groupName }),
        t("reportSubject.subjectTree.deleteConfirmTitle"),
        {
          confirmButtonText: t("reportSubject.common.confirm"),
          cancelButtonText: t("reportSubject.common.cancel"),
          type: "warning",
        }
      );
      await deleteGroup({ id });
      ElMessage.success(t("reportSubject.subjectTree.groupDeleteSuccess"));
      emit("success");
    };

    const moveRef = ref();
    const handleMove = ({ id, type }, filterGroups) => {
      moveRef.value?.handleMove({ id, type }, filterGroups);
    };
    const handleMoveSuccess = () => {
      emit("success");
    };

    expose({
      handleAdd,
      handleEdit,
      handleMove,
      handleDelete,
    });

    return () => {
      return (
        <>
          <kui-dialog
            v-model={createEditVisible.value}
            width="500px"
            title={createEditTitle.value}
            ok-callback={confirmCreateEdit}
            destroy-on-close
          >
            <kui-form
              ref={createEditRef}
              model={createEditModel.value}
              items={createEditFormItems.value}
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
