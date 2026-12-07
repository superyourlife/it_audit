import { defineComponent } from "vue";
import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
import s from "./index.module.scss";
import { cloneDeep, isEqual, omit } from "lodash-es";
import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
export default defineComponent({
  name: "ModifyTask",
  components: {
    UserSelector,
  },
  props: {
    modelValue: {
      type: Object,
      default: () => [],
    },
    processInfo: {
      type: Object,
      required: true,
    },
  },
  setup(props, { emit, expose }) {
    const { renderFirstChar } = useDynamicComponents();
    const activeTab = ref("undo");
    const userSelectorRef = ref(null);

    const doneTableColumns = [
      { label: "任务名称", prop: "name" },
      { label: "执行人", prop: "assigneeName" },
    ];


    const unfinishedTasks = ref([]);

    const finishedTasks = ref([]);

    const changedTasks = ref(new Map());

    const activeTask = ref(null);

    // watch(
    //   () => unfinishedTasks.value,
    //   () => {
    //     const modifyTasks = unfinishedTasks.value
    //       .filter((task) => task.operationType && task.operationType !== "none")
    //       .map((task) => {
    //         const newTask = pick(task, ["taskId", "operationType", "groups"]);
    //         newTask.operationType = "none";
    //       });
    //     emit("update:modelValue", modifyTasks);
    //   },
    //   {
    //     deep: true,
    //   },
    // );

    watch(
      () => props.processInfo,
      () => {
        if (!props.processInfo?.processInstanceInfo?.unfinishedTasks) {
          return;
        }
        const _unfinishedTasks = cloneDeep(props.processInfo?.processInstanceInfo?.unfinishedTasks);
        _unfinishedTasks.forEach((task) => {
          task.operationType = "none";
        });
        unfinishedTasks.value = _unfinishedTasks;

        finishedTasks.value =
          cloneDeep(props.processInfo?.processInstanceInfo?.finishedTasks) ?? [];
      },
      {
        immediate: true,
      },
    );

    watch(
      () => changedTasks.value,
      () => {
        const modelValue: any[] = [];
        for (const [key, value] of changedTasks.value.entries()) {
          modelValue.push({
            ...value,
            operationType:
              value.operationType === "removeAssignee" ? "changeAssignee" : value.operationType,
          });
        }
        emit("update:modelValue", modelValue);
      },
      {
        deep: true,
      },
    );

    const items = [
      {
        label: "标记为已完成",
        value: "complete",
      },
      {
        label: "修改执行人",
        value: "changeAssignee",
      },
      {
        label: "移除执行人",
        value: "removeAssignee",
      },
    ];

    async function handleModifyTask(item, task) {
      const newTask = changedTasks.value.get(task.taskId) || {
        taskId: task.taskId,
        assignGroups: cloneDeep(task.assignGroups),
      };
      if (
        newTask.operationType &&
        ["complete", "removeAssignee"].includes(newTask.operationType) &&
        newTask.operationType === item
      ) {
        return;
      }
      switch (item) {
        case "complete":
          newTask.operationType = "complete";
          break;
        case "changeAssignee":
          activeTask.value = newTask;
          await nextTick();
          userSelectorRef.value?.handleOpenDialog();
          return;
        case "removeAssignee":
          newTask.operationType = "removeAssignee";
          newTask.assignGroups = [];
          break;
      }
      changedTasks.value.set(task.taskId, newTask);
    }

    function handleUpdateAssignee(value) {
      // 没有执行人
      if (!value || value.length === 0) {
        activeTask.value.operationType = "removeAssignee";
        changedTasks.value.set(activeTask.value.taskId, activeTask.value);
        return;
      }
      const originalAssignee = unfinishedTasks.value
        .find((task) => task.taskId === activeTask.value.taskId)
        .assignGroups.map((item) => omit(item, ["children"]));
      if (isEqual(value, originalAssignee)) {
        changedTasks.value.delete(activeTask.value.taskId);
      } else {
        activeTask.value.operationType = "changeAssignee";
        activeTask.value.assignGroups = value;
        changedTasks.value.set(activeTask.value.taskId, activeTask.value);
      }
    }

    function handleCancelModify(task) {
      changedTasks.value.delete(task.taskId);
    }

    function getOperateStatus(task) {
      const changedTask = changedTasks.value.get(task.taskId);
      if (changedTask) {
        switch (changedTask.operationType) {
          case "complete":
            return "标记为已完成";
          case "changeAssignee":
            return "已修改执行人";
          case "removeAssignee":
            return "已移除执行人";
        }
      }
      return "";
    }

    function getOperateStatusClass(task) {
      const changedTask = changedTasks.value.get(task.taskId);
      if (changedTask) {
        switch (changedTask.operationType) {
          case "complete":
            return s["complete"];
          case "changeAssignee":
            return s["change-assignee"];
          case "removeAssignee":
            return s["remove-assignee"];
        }
      }
      return "";
    }

    function reset() {
      activeTask.value = null;
      changedTasks.value.clear();
    }

    expose({
      reset,
    });

    return () => {
      function renderUserItem(name) {
        return (
          <div class={s["user-item"]}>
            <kui-avatar autoBgColor={true} size={16}>
              {name[0]}
            </kui-avatar>
            <span class={s["user-name"]}>{name}</span>
          </div>
        );
      }

      function renderTask(task) {
        const newTask = changedTasks.value.get(task.taskId) ?? {};
        const assignGroups = newTask?.assignGroups ?? task.assignGroups;
        return (
          <div class={[s["user-task"], getOperateStatusClass(task)]}>
            <div class={s["task-name"]}>{task.name}</div>
            <div class={s["task-content"]}>
              <div class={s["task-content-item"]}>
                {assignGroups.length ? (
                  <div class={s["operate-user"]}>
                    {/* <span class={s["operate-user-name"]}>{assignGroups[0].name}</span> */}
                    {assignGroups.length > 1 ? (
                      <kui-avatar-group size={24} maxCount={3} popoverWidth={300}>
                        {{
                          default: () =>
                            assignGroups.map((assignee) => (
                              <kui-avatar autoBgColor={true}>{assignee.name[0]}</kui-avatar>
                            )),
                          popoverPanel: () => (
                            <kui-scrollbar>
                              <div class={s["user-list-popover"]}>
                                {assignGroups.map((assignee) =>
                                  renderUserItem(assignee.name, true),
                                )}
                              </div>
                            </kui-scrollbar>
                          ),
                        }}
                      </kui-avatar-group>
                    ) : (
                      <>
                        {renderFirstChar(assignGroups[0]?.name)}
                        <span class={s["operate-user-name"]}>{assignGroups[0].name}</span>
                      </>
                    )}
                    {assignGroups.length > 1 ? <span>等{assignGroups.length}人</span> : null}
                  </div>
                ) : (
                  <div>无执行人</div>
                )}
                <div class={s["operate-status"]}>{getOperateStatus(task)}</div>
                {changedTasks.value.get(task.taskId) ? (
                  <div class={s["operate-btn"]} onClick={() => handleCancelModify(task)}>
                    撤销
                  </div>
                ) : null}
                <kui-dropdown
                  class={s["operate-btn2"]}
                  items={items}
                  onCommand={(item) => handleModifyTask(item, task)}
                >
                  <span class="kui-icon-more"></span>
                </kui-dropdown>
              </div>
            </div>
          </div>
        );
      }
      return (
        <div class={s["modify-assignee"]}>
          <kui-tabs v-model={activeTab.value}>
            <kui-tab-pane label="未完成" name="undo">
              <kui-form item-width={"100%"}>
                {unfinishedTasks.value.map((task) => renderTask(task))}
              </kui-form>
            </kui-tab-pane>
            <kui-tab-pane label="已完成" name="done">
              <kui-table items={doneTableColumns} data={finishedTasks.value}></kui-table>
            </kui-tab-pane>
          </kui-tabs>
          {/* 修改执行人的弹窗 */}
          {activeTask.value ? (
            <user-selector
              ref={userSelectorRef}
              class={s["user-selector"]}
              modelValue={activeTask.value.assignGroups ?? []}
              onUpdate:modelValue={handleUpdateAssignee}
            ></user-selector>
          ) : null}
        </div>
      );
    };
  },
});
