import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.JOB_URL_PREFIX;
const ApiList = {
  // 调度流水
  scheduleQuery: "scheduleFlow/query",
  scheduleDelete: "scheduleFlow/delete",
  // 任务管理
  addJob: "job/add",
  jobList: "job/list",
  updateJob: "job/update",
  deleteJob: "job/delete",
  pauseJob: "job/pause",
  resumeJob: "job/resume",
  groupList: "job/grouplist",
  manualexecuteJob: "job/manualexecute",
  reloadJobs: "job/reloadJobs",
};
for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
