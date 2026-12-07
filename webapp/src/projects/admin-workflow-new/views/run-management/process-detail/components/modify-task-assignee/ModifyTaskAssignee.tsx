import { defineComponent } from "vue";
import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
import s from "./ModifyTaskAssignee.module.scss";
export default defineComponent({
  name: "ModifyTaskAssignee",
  components: {
    UserSelector,
  },
  emits: ["update:modelValue"],
  props: {
    // 记录已经修改的节点和其完成人
    modelValue: {
      type: Array,
      default: () => [],
    },
    taskList: {
      type: Array,
      required: true,
    },
    allTaskList: {
      type: Array,
      required: true,
    },
    formInfo: {
      type: Object,
      required: true,
    },
  },
  setup(props, { emit }) {
    // 节点列表
    const taskList = ref([]);
    // onMounted(() => {

    // });

    watch(
      () => props.allTaskList,
      (val) => {
        if (!val?.length) return;
        taskList.value = props.formInfo.modifyTask.taskConfigs.map((task) => {
          task = props.allTaskList.find((item) => item.activityId === task.taskActivityId);
          return {
            activityId: task.activityId,
            activityName: task.activityName,
            assignee: task.assignee || [],
            isEdit: false,
          };
        });
      },
      {
        immediate: true,
        deep: true,
      },
    );



    function handleChangeAssignee(task, newAssignee) {
      task.assignee = newAssignee;
      const newModuleValue = props.modelValue.filter((item) => item.activityId !== task.activityId);
      emit("update:modelValue", [...newModuleValue, task]);
    }

    function handleEdit(task) {
      task.isEdit = true;
    }

    function handleCancelEdit(task) {
      task.isEdit = false;
    }

    return () => {
      const renderTask = (task) => {
        return (
          <div class={s["task-item"]}>
            <div class={s["task-info"]}>
              <div class={s["task-name"]}>
                <span class=""></span>
                <span>{task.activityName}</span>
              </div>
              <div class={s["task-btn"]}>
                {task.isEdit ? (
                  <span onClick={() => handleCancelEdit(task)} class={s["cancel-edit-btn"]}>
                    取消修改
                  </span>
                ) : (
                  <span
                    onClick={() => handleEdit(task)}
                    class={[s["edit-btn"], "kui-icon-edit"]}
                  ></span>
                )}
              </div>
            </div>

            {task.isEdit ? (
              <div class={s["user-selector"]}>
                <user-selector
                  modelValue={task.assignee}
                  onUpdate:modelValue={(val) => handleChangeAssignee(task, val)}
                ></user-selector>
              </div>
            ) : null}
          </div>
        );
      };

      return taskList.value.map((task) => renderTask(task));
    };
  },
});
