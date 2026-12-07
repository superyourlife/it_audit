import { defineComponent } from "vue";
import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
export default defineComponent({
  name: "ModifyTaskAssignee",
  components: {
    UserSelector,
  },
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
  setup(props, ctx) {

    // 节点列表
    const taskList = computed(() => props.formInfo.modifyTask.taskConfigs);





    function getTaskName(taskId) {
      return "人工节点";
    }

    return () => {
      const renderTask = (task) => {
        return (
          <div>
            <div>
              <span class=""></span>
              <span>{getTaskName("ddd")}</span>
            </div>
            <div>
              <span class="kui-icon-edit"></span>
              <span>取消修改</span>
            </div>
          </div>
        );
      };

      return taskList.value.map((task) => renderTask(task));
    };

  },
});
