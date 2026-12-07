import { ref } from "vue";
import { useI18n, useGlobal } from "@szkingdom.koca/template/hooks";
import { jobTypeOpts, triggerTypeOpts, executeTimeOpts } from "./setting";
import { Cronfx } from "@szkingdom.koca/icons-vue";
export const useJobDiagForm = (jobGroupList) => {
  const isUpdate = ref(false);
  const { t } = useI18n();
  const CronVisible = ref(false);
  const { $message } = useGlobal();

  const form = ref<any>({
    jobName: "",
    jobGroup: "",
    jobDesc: "",
    jobType: "0",
    callMode: "1", // 1: 通过IP地址调用，2: 通过服务名调用
    beanName: "",
    serviceName: "",
    api: "",
    executorPath: "",
    triggerType: "0",
    cronExpr: "",
    intervalInSeconds: "",
    repeatCount: 0,
    startTime: "",
    endTime: "",
    retryCount: 0,
    executeTime: "",
    executeStartMoment: "",
    executeEndMoment: "",
    concurrentExecutionDisallowed: 0,
    routeStrategy: "1",
  });

  const dialogFormItems = computed(() => [
    {
      prop: "jobName",
      label: t("job.job.renwu_mingchen"),
      disabled: isUpdate.value,
      rules: [
        { required: true },
        { valid: "chEnNum_" },
        { valid: "length[1,200]" },
        { trigger: "blur" },
      ],
    },
    {
      prop: "jobGroup",
      mold: "autocomplete",
      label: t("job.job.renwu_fenzu"),
      rules: [{ required: true }, { valid: "chEnNum_" }, { valid: "length[1,200]" }],
      fetchSuggestions: querySearchAsync,
      labelKey: "label",
      disabled: isUpdate.value,
    },
    {
      prop: "routeStrategy",
      label: "路由策略",
      dict: "ROUTE_STRATEGY",
      required: true,
      disabled: isUpdate.value,
      mold: "select",
    },
    {
      prop: "jobType",
      label: t("job.job.renwu_leixin"),
      options: jobTypeOpts,
      required: true,
      mold: "select",
    },
    {
      prop: "callMode",
      label: "调用方式",
      options: [
        { value: "1", label: t("job.job.ip_dizhi") },
        { value: "2", label: t("job.job.fuwu_ming") },
      ],
      required: true,
      mold: "radio-group",
      itemVisible: form.value.jobType === "1",
    },
    {
      prop: "beanName",
      label: t("job.job.diaoyong_mubiao"),
      rules: [{ required: true }, { valid: "length[1,250]" }],
      required: true,
      placeholder: t("job.job.renwu_javabean_mingchen"),
      itemVisible: form.value.jobType === "0",
    },
    {
      prop: "retryCount",
      label: t("job.job.chongshi_cishu"),
      rules: [
        { required: true },
        { valid: "int[1,5]", message: t("job.job.retryCountRulesMess") },
        { validator: numValidator(t("job.job.retryCountRulesMess")) },
      ],
      required: true,
      mold: "number",
      textAlign: "left",
      placeholder: t("job.job.retryCountRulesMess"),
    },
    {
      prop: "jobDesc",
      label: t("job.job.renwu_miaoshu"),
      rules: [{ valid: "length[1,250]" }],
      mold: "input",
      colspan: 2,
      moldProps: {
        type: "textarea",
        rows: 3,
      },
    },
    {
      prop: "executorPath",
      label: t('job.job.diaoyong_dizhi'),
      rules: [{ required: true }, { valid: "length[1,250]" }],
      itemVisible: form.value.jobType === "1" && form.value.callMode === "1",
      tips: t("job.job.executorPathTip")
    },{
      prop: "api",
      label: t("job.job.api"),
      rules: [{ required: true }, { valid: "length[1,128]" }],
      itemVisible: form.value.jobType === "1" && form.value.callMode === "2",
    },{
      prop: "serviceName",
      label: t("job.job.fuwu_mingchen"),
      rules: [{ required: true }, { valid: "length[1,32]" }],
      itemVisible: form.value.jobType === "1" && form.value.callMode === "2",
    },{
      prop: "nodeChooseParamData",
      label: "节点选择参数",
      colspan: 2,
      itemVisible: form.value.jobType === "1" && form.value.callMode === "2",
    },{
      prop: "paramData",
      label: t('job.job.zhixing_suoxu_canshu'),
      colspan: 2,
    },
    // 触发配置
    {
      prop: "triggerType",
      label: t("job.job.chufaqi_leixin"),
      options: triggerTypeOpts,
      required: true,
      colspan: 2,
      mold: "radio-group",
    },
    {
      prop: "startTime",
      label: t("job.job.kaishi_shijian"),
      mold: "date",
      required: form.value.triggerType !== "1",
      moldProps: {
        type: "datetime",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYYMMDD HHmmss",
        onChange: changeStartTime
      }
    },
    {
      prop: "endTime",
      label: t("job.job.jieshu_shijian"),
      mold: "date",
      required: form.value.triggerType !== "1",
      moldProps: {
        type: "datetime",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYYMMDD HHmmss",
        onChange: changeEndTime
      }
    },
    {
      prop: "intervalInSeconds",
      label: t("job.job.zhixing_shijian_jiange"),
      rules: [{ required: true }, { valid: "nNInt[1,10]", message: t("job.job.intervalInSecondsRulesMess") }],
      itemVisible: form.value.triggerType !== "1",
      moldProps: {
        suffix: '秒'
      }
    },
    {
      prop: "repeatCount",
      label: t('job.job.chongfu_cishu'),
      rules: [
        { required: true },
        { valid: "int[1,7]", message: t("job.job.repeatCountRulesMess") },
        { validator: numValidator(t("job.job.repeatCountRulesMess"), false) },
      ],
      mold: "number",
      itemVisible: form.value.triggerType !== "1",
      moldProps: {
        tips: t("job.job.content"),
        textAlign: "left",
      }
    },
    {
      prop: "cronExpr",
      label: t("job.job.cron_biaodashi"),
      itemVisible: form.value.triggerType === "1",
      rules: [{ required: true }, { valid: "length[1,200]" }],
      colspan: 2,
      moldProps: {
        prefixIcon: Cronfx,
        onFocus: () => CronVisible.value = true
      }
    },

    {
      prop: "executeTime",
      label: t("job.job.zhixing_shijian"),
      mold: "radio-group",
      colspan: 2,
      options: executeTimeOpts,
      required: true,
      itemVisible: form.value.triggerType === "3",
    },
    {
      prop: "executeStartMoment",
      label: t("job.job.meiri_renwu_kaishi_shijian"),
      mold: "time",
      required: true,
      itemVisible: form.value.triggerType === "3",
      moldProps: {
        valueFormat: "HH:mm:ss",
      }
    },
    {
      prop: "executeEndMoment",
      label: t("job.job.meiri_renwu_jieshu_shijian"),
      mold: "time",
      itemVisible: form.value.triggerType === "3",
      required: true,
      moldProps: {
        valueFormat: "HH:mm:ss",
      }
    },
    {
      prop: "concurrentExecutionDisallowed",
      label: t("job.job.renwu_shifou_zusai"),
      required: true,
      mold: "checkbox",
      moldProps: {
        trueLabel: 1,
        falseLabel: 0,
      },
    },
  ]);

  const fieldArr = [
    { title: "基本信息", propArr: ["jobName", "jobGroup", "jobDesc", "routeStrategy", "jobType",  ] },
    { title: "执行配置", propArr: ["callMode", "beanName", "retryCount", "api", "serviceName", "executorPath", "nodeChooseParamData", "paramData"] },
    { title: "触发配置", propArr: ["triggerType", "startTime", "endTime","concurrentExecutionDisallowed", "intervalInSeconds", "repeatCount", "cronExpr",  "executeTime", "executeStartMoment", "executeEndMoment"] },
  ];

  function querySearchAsync(val, callback) {
    let res = jobGroupList.value.filter((item) => {
      return item.label.includes(val);
    });
    callback(res);
  }

  const numValidator = (message, flag = true) => {
    return (_, value, callback) => {
      let reg = /^[0-9]*$/;
      if (!reg.test(value) && flag && value !== -1) {
        callback(new Error(message));
      } else {
        callback();
      }
    };
  };

  function changeStartTime() {
    if (new Date(form.value.startTime) > new Date(form.value.endTime)) {
      form.value.startTime = "";
      $message.warning(t("job.job.changeStartTimeMess"));
    }
  }
  function changeEndTime() {
    if (new Date(form.value.startTime) > new Date(form.value.endTime)) {
      form.value.endTime = "";
      $message.warning(t("job.job.changeEndTimeMess"));
    }
  }

  return { form, dialogFormItems, isUpdate, fieldArr, CronVisible };
};
