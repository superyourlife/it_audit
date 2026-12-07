export const jobTypeMap = {
  "0": "Bean任务",
  "1": "远程调用任务",
};

export const triggerTypeMap = {
  "0": "周期任务",
  "1": "Cron表达式",
  "2": "手动触发",
  "3": "每日触发器",
};

export const jobStatusMap = {
  NORMAL: "正常",
  PAUSED: "暂停",
  COMPLETE: "完成",
  ERROR: "错误",
  BLOCKED: "阻塞",
};

export const scheduleResultMap = {
  SUCCESSFUL: "成功",
  FAILURE: "失败",
  EXECUTE_ING_MANUAL: "执行中",
};
import { useI18n } from "@szkingdom.koca/template/hooks";
const { t } = useI18n();
export const jobMap = {
  jobName: t("job.job.renwu_mingchen"),
  jobGroup: t("job.job.renwu_fenzu"),
  jobDesc: t("job.job.renwu_miaoshu"),
  jobType: t("job.job.renwu_leixin"),
  triggerType: t("job.job.chufaqi_leixin"),
  beanName: t("job.job.diaoyong_mubiao"),
  intervalInSeconds: t("job.job.zhixing_shijian_jiange"),
  repeatCount: t("job.job.chongfu_cishu"),
  cronExpr: t("job.job.cron_biaodashi"),
  startTime: t("job.job.kaishi_shijian"),
  endTime: t("job.job.jieshu_shijian"),
  serviceName: t("job.job.fuwu_mingchen"),
  api: t("job.job.api"),
  executorPath: t("job.job.diaoyong_dizhi"),
  executeData: t("job.job.zhixing_suoxu_canshu"),
  nodeChooseParam: '节点选择参数',
  jobStatus: t("job.job.zhuangtai"),
  creator: t("job.job.chuangjianren"),
  previousFireTime: t("job.job.shangci_zhixing_shijian"),
  nextFireTime: t("job.job.xiaci_zhixing_shijian"),
  retryCount: t("job.job.chongshi_cishu"),
};

/**
 * 任务类型的选项
 */
export const jobTypeOpts = [
  { label: "Bean任务", value: "0" },
  { label: "远程调用架构", value: "1" },
];

/**
 * 触发类型的选项
 */
export const triggerTypeOpts = [
  { label: "周期任务", value: "0" },
  { label: "Cron表达式", value: "1" },
  { label: "每日触发器", value: "3" },
];

export const executeTimeOpts = [
  { label: "工作日", value: 0 },
  { label: "周末", value: 1 },
  { label: "所有时间", value: 2 },
];

export const triggerTypeInStreamOpts = [
  { label: "周期任务", value: "0" },
  { label: "Cron表达式", value: "1" },
  { label: "手动触发", value: "2" },
  { label: "每日触发器", value: "3" },
];

/**
 * 默认cron表达式
 */
export const defaultCronExpr = "* * * ? * * ?";
