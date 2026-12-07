export const COMMENT_TYPE_MAP = {
  commit_comment: {
    text: "提交流程",
    class: "default",
  },
  agree_comment: {
    text: "审批同意",
    class: "default",
  },
  disagree_comment: {
    text: "审批不同意",
    class: "error",
  },
  rollback_comment: {
    text: "回退",
    class: "error",
  },
  rollback_last_comment: {
    text: "回退到上一步",
    class: "error",
  },
  rollback_start_comment: {
    text: "驳回",
    class: "error",
  },
  cc_comment: {
    text: "抄送",
    class: "info",
  },
  jump_comment: {
    text: "自由跳转",
    class: "warning",
  },
  handover_comment: {
    text: "移交",
    class: "info",
  },
  serial_assist_comment: {
    text: "串行协助",
    class: "default",
  },
  other_comment: {
    text: "其他",
    class: "info",
  },
  before_addsign_comment: {
    text: "向前加签",
    class: "default",
  },
  after_addsign_comment: {
    text: "向后加签",
    class: "default",
  },
  notCompleted: {
    text: "审批中...",
    class: "warning",
  },
  notPlanned: {
    text: "等待审批",
    class: "info",
  },
  vote_comment: {
    text: "否决",
    class: "error",
  },
  change_assignee_comment: {
    text: "修改执行人",
    class: "warning",
  },
  pend_process_comment: {
    text: "暂停",
    class: "warning",
  },
  active_process_comment: {
    text: "激活",
    class: "success",
  },
};
