import { defineComponent } from "vue";
import "./index.scss";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { checkIcon, signIcon } from "../../../../../assets/icons";
import { useQueryData } from "../../../hooks/useQueryData";
import { useRenderNodeTask } from "./node-task-log";
export default defineComponent({
  name: "ProcessLog",
  props: {
    processInstanceId: String,
  },
  setup(props) {
    const { $http } = getCurrentInstance()?.proxy;

    const { processInstanceId } = useQueryData();

    const processLog = ref([]);
    const logRef = ref(null);
    const maxCount = ref(0);

    const isFinish = computed(() =>
      processLog.value.every((log) => log.status === "completed" || log.isEndNode),
    );

    const getNodeTagStr = (log) => {
      if (log.counterSign) {
        if (log.counterSignStrategy === "minCompleteNumber") {
          return `最少处理人数：${log.counterSignStrategyParams}`;
        } else if (log.counterSignStrategy === "oneVoteNo") {
          return "";
        }
      } else {
        const taskInstInfos = log.taskInstInfos;
        if (
          !log.assignee &&
          taskInstInfos &&
          (taskInstInfos[0]?.candidateUsers.length || taskInstInfos[0]?.candidateGroups.length)
        ) {
          return `任一处理`;
        }
      }
      return "";
    };

    /**
     * 预览，当前仅支持浏览器支持预览的文件类型，word，excel等浏览器不支持预览
     * @param attachment
     */

    async function getProcessLog() {
      const { data } = await $http.get(ApiList.getAllTaskInfo, {
        processInstanceId: props.processInstanceId || processInstanceId.value,
      });
      return data;
    }

    onMounted(async () => {
      const data = await getProcessLog();
      processLog.value = data?.taskInfoIncludeCommentAndAttachments?.reverse();
      processLog.value.length &&
        processLog.value.unshift({
          taskName: "结束",
          isEndNode: true,
          processInstanceStatus: data.processInstanceStatus,
          processTotalElapsedTime: data.processTotalElapsedTime,
        });

      if (logRef.value?.offsetWidth < 530) {
        maxCount.value = parseInt(logRef.value?.offsetWidth / 100);
      }
    });

    return () => (
      <div class="process-log" ref={logRef}>
        {processLog.value.length ? (
          <kui-timeline>
            {processLog.value.map((log) => (
              <kui-timeline-item class={log.status && `status-${log.status}`}>
                {{
                  default: () => {
                    const counterSignStr = getNodeTagStr(log);
                    // 备选处理人列表 会签时展示会签人员数据，配置多个处理人
                    let userOptions = [],
                      userTaskList = [];
                    if (["notCompleted", "notPlanned"].includes(log.status)) {
                      if (log.counterSign) {
                        userOptions = log.taskInstInfos?.map((task) => task.assignee);
                      } else if (log.taskInstInfos[0]?.candidateUsers?.length) {
                        userOptions = log.taskInstInfos[0]?.candidateUsers;
                      } else if (log.taskInstInfos[0]?.candidateGroups?.length) {
                        userOptions = log.taskInstInfos[0]?.candidateGroups;
                      } else {
                        userOptions = [log.taskInstInfos[0]?.assignee];
                      }
                    }
                    if (log.status !== "notPlanned") {
                      if (log.counterSign) {
                        userTaskList = log.taskInstInfos.filter((task) => task.comments.length);
                      } else {
                        if (log.status === "completed") {
                          userTaskList = log.taskInstInfos;
                        }
                      }
                    }

                    return (
                      <div class="process-node-detail">
                        <div class="process-node-detail-header">
                          <div class="task-name-wrapper">
                            <div class="task-name">{log.taskName}</div>
                            {counterSignStr !== "" && (
                              <kui-tag
                                text={counterSignStr}
                                type="info"
                                bColor="#eeeeee"
                                bgColor="#ffffff"
                              ></kui-tag>
                            )}
                          </div>
                        </div>

                        {/* 备选处理人列表 */}
                        {/* {renderAllUserOptionsNode(userOptions, maxCount.value)} */}
                        {/* 处理人操作记录 */}
                        {/* {renderUserTaskNode(userTaskList)} */}
                        {useRenderNodeTask(log, maxCount.value)}
                      </div>
                    );
                  },
                  dot: () => (
                    <div class={["user-icon", log.status]}>
                      {log.isEndNode ? (
                        <>
                          <div class={["end-icon", isFinish.value && "is-finish"]}></div>
                          {isFinish.value && (
                            <span class="status-icon completed">
                              <kui-svg-icon
                                data={checkIcon}
                                width="10px"
                                height="10px"
                                color="#fff"
                              ></kui-svg-icon>
                            </span>
                          )}
                        </>
                      ) : (
                        <>
                          <kui-svg-icon data={signIcon} />
                          <span class={["status-icon", log.status]}>
                            {log.status === "completed" && (
                              <kui-svg-icon
                                data={checkIcon}
                                width="10px"
                                height="10px"
                                color="#fff"
                              />
                            )}
                            {log.status === "notCompleted" && <i class="running-icon" />}
                          </span>
                        </>
                      )}
                    </div>
                  ),
                }}
              </kui-timeline-item>
            ))}
          </kui-timeline>
        ) : (
          <kui-empty />
        )}
      </div>
    );
  },
});
