import { checkIcon, morefillIcon } from "/@/projects/admin-workflow-new/assets/icons";
export const runtimeProcessInstanceStatusMap = {
  completed: {
    key: "completed",
    icon: "kui-icon-success",
    text: "完成",
    type: "success",
    status: "1",
  },
  running: {
    key: "running",
    icon: "",
    class: "running-icon",
    text: "运行中",
    type: "primary",
    status: "2",
  },
  pending: {
    key: "pending",
    icon: "kui-icon-pause",
    text: "挂起",
    status: "3",
    type: "warning",
  },
  end: {
    key: "end",
    icon: "kui-icon-error",
    text: "终止",
    status: "4",
    type: "error",
  },
};

export const taskStatusMap = {
  completed: {
    text: "已处理",
    icon: checkIcon,
    type: "success",
  },
  notCompleted: {
    text: "处理中",
    icon: morefillIcon,
    type: "warning",
  },
  notPlanned: {
    text: "未处理",
    icon: morefillIcon,
    type: "info",
  },
};

export const processPublishStatusList = [
  {
    value: 0,
    text: "未发布",
    type: "primary",
  },
  {
    value: 1,
    text: "已发布",
    type: "success",
  },
  {
    value: 2,
    text: "已修改，待发布",
    type: "primary",
  },
];

export const getProcessPublishStatusMap = () => {
  const res = {};
  processPublishStatusList.forEach((item) => {
    res[item.value] = item;
  });
  return res;
};

export const processPublishStatusMap = getProcessPublishStatusMap();
