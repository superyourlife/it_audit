/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-13 14:10:33
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-26 10:37:22
 * @Description: 流程设计器-节点配置信息
 * @FilePath: /web/src/projects/admin-workflow-new/workflow-base/config/NodeConfig.ts
 */
/**
 * 类型映射表，x6定义的节点类型，对应上之前bpmn中定义的类型
 */
export const typeMapping: any = {
  START: "StartNoneEvent", //开始节点
  END: "EndNoneEvent", //结束节点

  "NODE-DRAFT": "DraftUserTask", // 起草节点

  "NODE-MANUAL": "UserTask", //人工节点：用户任务
  "NODE-AUTO": "ServiceTask", //自动节点：服务任务

  "BRANCH-CONDITIONAL": "ExclusiveGateway", //条件分支：单一网关
  "BRANCH-MANUAL": "ExclusiveGateway", //条件分支：单一网关
  "BRANCH-PARALLEL": "ParallelGateway", //并行分支：并行网关
  "BRANCH-INCLUDE": "InclusiveGateway", //包含分支：包含网关
  "BRANCH-EVENT": "EventGateway", //事件分支：事件网关

  "SUB-PROCESS": "CallActivity", //子流程

  EDGE: "SequenceFlow", // 边
  LANE: "Lane", // 泳道
  LaneSetting: "Pool", // 泳道设置，相对于后端为泳池

  "EVENT-TIMER-CATCH": "CatchTimerEvent", // 定时器中间捕获事件
  "EVENT-MESSAGE-CATCH": "CatchMessageEvent", // 消息中间捕获事件

  // EventSubProcess: "SUB-PROCESS", //子流程的事件
  // callactivity: "", //调用活动
  // catchsignalevent: "", //信号中间捕获事件
  // catchtimerevent: "", //定时器中间捕获事件
  // catchmessageevent: "", //消息中间捕获事件
  // throwsignalevent: "", //信号中间抛出事件
  // thrownoneevent: "", //无触发中间抛出事件
  // boundarytimerevent: "", //边界定时事件
  // boundaryerrorevent: "", //边界出错事件
  // boundarysignalevent: "", //边界信号事件
  // boundarymessageevent: "", //边界消息事件
  // boundarycancelevent: "", //边界取消事件
  // boundarycompensationevent: "", //边界修正事件
};

export const extendTypeMapping = {
  endevent: "END",
  startevent: "START",
};

export const getX6Type = (type, isBranchManual = false) => {
  if (type.toLocaleLowerCase() === "exclusivegateway") {
    return isBranchManual ? "BRANCH-MANUAL" : "BRANCH-CONDITIONAL";
  }
  const types = {};
  Object.keys(typeMapping).forEach((key) => {
    const typeKey = typeMapping[key].toLocaleLowerCase();
    types[typeKey] = key;
  });
  return types[type.toLocaleLowerCase()] ?? extendTypeMapping[type.toLocaleLowerCase()];
};
