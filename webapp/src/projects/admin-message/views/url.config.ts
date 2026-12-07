import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.PARAM_URL_PREFIX;
const ApiList = {
  // message record
  deleteMessageRecord: "mq/messageManage/delete", // 删除消息记录
  updateMessageRecord: "mq/messageManage/update", // 修改消息记录
  queryMessageRecord: "mq/messageManage/page", // 查询消息记录
  resendMessageRecord: "mq/messageManage/retry", // 重发消息记录
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
