import { COMMENT_TYPE_MAP } from "./const";
import { taskStatusMap } from "/@/projects/admin-workflow-new/components/process-status-tag/enum";
import AttachmentList from "../../components/attachment-list/index.vue";
import "./node-task-log.scss";

export const useRenderNodeTask = (log, maxShowUserCount = 0) => {
  let userOptions = [],
    userTaskList = [];
  if (["notCompleted", "notPlanned", ""].includes(log.status)) {
    const assigneeList = log.taskInstInfos?.map((task) => task.assignee);
    userOptions = [
      ...assigneeList,
      ...(log.taskInstInfos[0]?.candidateUsers || []),
      ...(log.taskInstInfos[0]?.candidateGroups || []),
    ];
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
    <>
      <div class="time-node">
        {log.taskStartTime && <div class="complete-time">接收时间：{log.taskStartTime}</div>}
        {log.processInstanceStatus !== "running" && log.totalElapsedTime && !log.isEndNode && (
          <div class="complete-time">耗时：{log.totalElapsedTime}</div>
        )}
      </div>
      {renderAllUserOptionsNode(userOptions, maxShowUserCount)}
      {renderUserTaskNode(userTaskList)}
    </>
  );

  function renderUserItem(userName, bg = false) {
    return userName ? (
      <div class={`flow-user-item ${bg ? "bg" : ""}`}>
        <kui-avatar autoBgColor size={16}>
          {userName[0]}
        </kui-avatar>
        <span class="name">{userName}</span>
      </div>
    ) : null;
  }

  function toggleAttachementList(log) {
    log.collapse = !log.collapse;
  }

  function renderAllUserOptionsNode(userList, maxShowUserCount = 0) {
    if (userList && userList?.length)
      return (
        <div class="user-list-wrapper">
          {maxShowUserCount > 0 && userList.length > maxShowUserCount ? (
            <kui-avatar-group size={24} maxCount={maxShowUserCount} popoverWidth={240}>
              {{
                default: () =>
                  userList.map((name) => <kui-avatar autoBgColor={true}>{name[0]}</kui-avatar>),
                popoverPanel: () => (
                  <div class="user-list-popover">
                    {userList.map((name) => renderUserItem(name, true))}
                  </div>
                ),
              }}
            </kui-avatar-group>
          ) : (
            userList.map((name) => renderUserItem(name, true))
          )}
        </div>
      );
    else {
      return null;
    }
  }

  function renderUserTaskNode(taskInfos) {
    return taskInfos.map((task) => {
      const { comments } = task;
      const taskAttachments = task.attachments.map((item) => ({
        id: item.attachmentId,
        fileName: item.attachmentFileName,
      }));
      return (
        <div class="process-node-detail-user">
          <div class="task-title-wrapper">
            {renderUserItem(comments[0]?.commentUser, false)}
            <div class={["task-status"]}>{taskStatusMap[task.taskStatus]?.text}</div>
            <div class="complete-time">{task.taskExecutedTime}</div>
          </div>
          {comments && comments.length ? (
            <div class="comment-info-wrapper">
              {comments.map((comment) => (
                <div class="comment-info">
                  <div class="comment-from">
                    <div class="comment-user">{comment.commentUser}</div>
                    <div class="comment-content">
                      <kui-tag type={COMMENT_TYPE_MAP[comment.commentType]?.class}>
                        {COMMENT_TYPE_MAP[comment.commentType]?.text}
                      </kui-tag>
                      {comment.comment ? "：" + comment.comment : ""}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          ) : null}
          {!!task.attachments?.length && (
            <div class={["process-handelr-attachment", task.collapse && "is-collapse"]}>
              <div class="process-handler-item">
                <div class="label-text">附件</div>
                <div class={["attachment-num"]} onClick={() => toggleAttachementList(task)}>
                  <span class="attachment-length">{task.attachments?.length}</span>
                  <span class="kui-icon-arrow-up"></span>
                </div>
              </div>
              <div class={["attachment-list"]}>
                <AttachmentList
                  hideProp={["createTime", "createUserName", "selection"]}
                  showHeader={false}
                  data={taskAttachments}
                  showBatchBtn={false}
                />
              </div>
            </div>
          )}
        </div>
      );
    });
  }
};
