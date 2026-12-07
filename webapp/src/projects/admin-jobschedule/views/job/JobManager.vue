<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout class="job-manager">
      <kui-field ref="formPage" is-block>
        <kui-form-page
          :model="formProp.model"
          :items="formProp.items"
          :btns="formProp.btns"
          :is-test="true"
          test-suffix="form"
          :col-num="3"
          :hide-num="3"
          :side-right-offset="1"
          :auth="getPermissions"
          @query="queryTableData"
        />
      </kui-field>
      <kui-field is-block class="table-wrap">
        <kui-table-page
          ref="tablePage"
          remote-pagi
          :loading="loading"
          :btns="tableProp.btns"
          :items="tableProp.items"
          :is-test="true"
          @query-page="queryTableData()"
          @select="selectTable"
          @select-all="handleSelectAll"
        >
          <template #expand="{ row }">
            <kui-list
              style="margin-left: 100px; font-size: 13px"
              :data="getExpandData(row)"
              label-separator="："
              :label-key="labelKeyList"
              :value-key="'label'"
            >
              <template #label="scope">
                <div class="job-content">
                  <span class="label">{{ scope.label }}</span
                  >：
                  <span class="value">{{ scope.value }}</span>
                </div>
              </template>
            </kui-list>
          </template>
        </kui-table-page>
      </kui-field>
      <!-- 任务管理 新增 修改 -->
      <kui-dialog
        v-model="dialogVisible1"
        :ok-callback="confirm"
        :cancel-callback="cancel"
        :title="`${t('job.job.renwu_guanli')}-${
          isUpdate ? t('job.job.xiugai') : t('job.job.xinzeng')
        }`"
        :teleport="false"
        class="job-dlg"
      >
      <kui-scrollbar max-height="68vh">
        <kui-form
          :variant="variant"
          ref="manageForm"
          :model="form"
          label-width="140px"
          :items="dialogFormItems"
          :field-arr="fieldArr"
          :col-num="2"
          small-groups
          inline
          clearable
        >
          <template #nodeChooseParamData>
            <div>
            <kui-table-edit :data="nodeChooseParamData" :items="tableEditColumns" edit-trigger="hover" />
          </div>
         </template>
          <template #paramData>
            <div>
            <kui-table-edit :data="paramData" :items="tableEditColumns"  edit-trigger="hover"/>
          </div>
          </template>
        </kui-form>
      </kui-scrollbar>  
      
      </kui-dialog>
      <kui-dialog title="Cron表达式设置" v-model="CronVisible" :ok-callback="confirmCron" :width="780" @close="hideCronDialog" :teleport="false">
        <Cron ref="cronRef" v-model="form.cronExpr" />
      </kui-dialog>
    </kui-layout>
  </page-wrapper>
</template>
<script lang="ts" setup name="JobManager">
  import { Delete, Plus } from "@element-plus/icons-vue";
  import { Pause, RefreshLeft } from "@szkingdom.koca/icons-vue";
  import { useTableScroll } from "@szkingdom.koca/template/hooks";
  import { useGlobal, useI18n } from "@szkingdom.koca/template/hooks";
  import { dateFormat } from "@szkingdom.koca/template/utils/date";
  import { cloneDeep, isEqual } from "lodash-es";
  import { getCurrentInstance, onMounted, reactive, ref, watch } from "vue";

  import { PERMISSIONS } from "../../permissions";
  import Cron from "./components/Cron.vue";
  import {
    jobMap,
    jobStatusMap,
    jobTypeMap,
    jobTypeOpts,
    triggerTypeMap,
    triggerTypeOpts,
  } from "./setting";
  import ApiList from "./url.config";
  import { useJobDiagForm } from "./useJobDiagForm";
  // import { repairUnit as _repairUnit } from "@szkingdom.koca/ui/lib/utils";
  // const repairUnit = _repairUnit;
  const { t } = useI18n();
  const { $message, $confirm } = useGlobal();
  const { $http } = getCurrentInstance()!.proxy!;
  let PERMISSION = Object.freeze(PERMISSIONS);
  const triggerTypeOptions = triggerTypeOpts;
  const dialogVisible1 = ref(false);
  const variant = localStorage.getItem("__SKIN_MODE") === "TechPurple" ? "fill" : "default";

  const cronRef = ref(null)
  const {
    addJob,
    jobList,
    updateJob,
    deleteJob,
    pauseJob,
    resumeJob,
    manualexecuteJob,
    reloadJobs,
  } = ApiList;
  const formPage = ref();
  const tablePage = ref();
  const jobGroupList = ref<any>([]);
    useTableScroll(tablePage);
  const manageForm = ref();
  const { form, dialogFormItems, isUpdate, fieldArr, CronVisible } = useJobDiagForm(jobGroupList);



  const tableEditColumns = [
    {
      prop: "key",
      label: "key",
    },
    {
      prop: "value",
      label: "value",
    },
  ]


  const paramData = ref<any>([]);
  const nodeChooseParamData = ref<any>([]);

  const loading = ref(false);
  let selectedList = ref<any>([]);
  const labelKeyList = ["label", "value"];

  const formProp = reactive({
    model: {
      jobName: "",
      jobGroup: "",
      jobType: "",
      triggerType: "",
      beanName: "",
    },
    items: [
      {
        mold: "input",
        prop: "jobName",
        clearable: true,
        label: t("job.job.renwu_mingchen"),
        rules: { valid: "length[1, 200]" },
      },
      {
        mold: "select",
        prop: "jobGroup",
        label: t("job.job.renwu_fenzu"),
        clearable: true,
        options: [],
        rules: { valid: "length[1,200]" },
      },
      {
        mold: "select",
        prop: "jobType",
        label: t("job.job.renwu_leixin"),
        clearable: true,
        options: jobTypeOpts,
      },
      {
        mold: "select",
        prop: "triggerType",
        label: t("job.job.chufaqi_leixin"),
        clearable: true,
        options: triggerTypeOptions,
      },
      {
        mold: "input",
        prop: "beanName",
        label: t("job.job.diaoyong_mubiao"),
        clearable: true,
        rules: { valid: "length[1,250]" },
      },
    ],
    btns: [
      // {
      //   key: "reset",
      //   text: "重置",
      //   icon: "",
      //   type: "default",
      //   click: resetForm,
      // },
    ],
  });
  const tableProp = reactive({
    btns: [
      {
        key: "add",
        text: t("job.job.xinzeng"),
        icon: Plus,
        click: handleAddJob,
      },
      {
        key: "delete",
        text: t("job.job.shanchu"),
        type: "default",
        disabled: true,
        icon: Delete,
        click: handleDeleteJob,
      },
      {
        key: "stop",
        text: t("job.job.zanting"),
        disabled: true,
        icon: Pause,
        click: handlePauseJob,
        type: "default",
      },
      {
        key: "recover",
        text: t("job.job.huifu"),
        icon: RefreshLeft,
        disabled: true,
        click: handleResumeJob,
        type: "default",
      },
      {
        key: "reload",
        text: t("job.job.chongzai_renwu"),
        click: handleReloadJob,
        type: "default",
      },
    ],
    items: [
      {
        type: "select",
        fixed: true,
      },
      {
        type: "expand",
        fixed: true,
      },
      {
        prop: "jobName",
        label: t("job.job.renwu_mingchen"),
        width: 150,
      },
      {
        prop: "jobGroup",
        label: t("job.job.renwu_fenzu"),
        width: 150,
      },
      {
        prop: "jobStatus",
        label: t("job.job.zhuangtai"),
        isHtml: true,
        formatter: formatterStatus,
        width: 100,
      },
      {
        prop: "jobDesc",
        label: t("job.job.renwu_miaoshu"),
        width: 150,
      },
      {
        prop: "jobType",
        label: t("job.job.renwu_leixin"),
        formatter: (val) => jobTypeMap[val.jobType],
        width: 100,
      },
      {
        prop: "beanName",
        label: t("job.job.diaoyong_mubiao"),
        width: 150,
      },
      {
        prop: "routeStrategy",
        label: "路由策略",
        dict: 'ROUTE_STRATEGY',
        width: 150,
      },
      {
        prop: "triggerType",
        label: t("job.job.chufaqi_leixin"),
        formatter: (val) => triggerTypeMap[val.triggerType],
        width: 120,
      },
      {
        prop: "cronExpr",
        label: t("job.job.cron_biaodashi"),
        width: 150,
      },
      {
        prop: "intervalInSeconds",
        label: t("job.job.zhixing_shijian_jiange"),
        width: 140,
      },
      {
        prop: "repeatCount",
        label: t("job.job.chongfu_cishu"),
        width: 100,
      },
      {
        prop: "previousFireTime",
        label: t("job.job.shangci_zhixing_shijian"),
        formatter: (row) =>
          row.previousFireTime ? dateFormat(row.previousFireTime, "yyyy-MM-dd hh:mm:ss") : "",
        width: 230,
      },
      {
        prop: "nextFireTime",
        label: t("job.job.xiaci_zhixing_shijian"),
        formatter: (row) =>
          row.nextFireTime ? dateFormat(row.nextFireTime, "yyyy-MM-dd hh:mm:ss") : "",
        width: 230,
      },
      {
        prop: "retryCount",
        label: t("job.job.chongshi_cishu"),
        width: 100,
      },
      {
        prop: "startTime",
        label: t("job.job.kaishi_shijian"),
        formatter: formatStartTime,
        width: 230,
      },
      {
        prop: "endTime",
        label: t("job.job.jieshu_shijian"),
        formatter: formatEndTime,
        width: 230,
      },
      {
        type: "button",
        width: 200,
        fixed: "right",
        btns: [
          {
            text: t("job.job.bianji"),
            click: handleUpdateJob,
          },
          {
            text: t("job.job.shoudong_diaoyong"),
            click: handleManualexecuteJob,
          },
        ],
      },
    ],
  });

  function getPermissions() {
    return {
      query: PERMISSION["JobManager:query"],
      reset: PERMISSION["JobManager:refresh"],
    };
  }
  watch(
    () => [selectedList.value],
    () => {
      if (selectedList.value.length === 0) {
        tableProp.btns[1].disabled = true;
        tableProp.btns[2].disabled = true;
        tableProp.btns[3].disabled = true;
        return;
      } else if (selectedList.value.length === 1) {
        tableProp.btns[1].disabled = false;
      } else {
        tableProp.btns[1].disabled = false;
      }
      const hasPaused = selectedList.value.find((item) => {
        return item.jobStatus === "PAUSED";
      });
      const hasNormal = selectedList.value.find((item) => {
        return item.jobStatus === "NORMAL";
      });
      tableProp.btns[2].disabled = !hasNormal;
      tableProp.btns[3].disabled = !hasPaused;
    },
    { deep: true },
  );
  watch(
    () => dialogVisible1.value,
    (val) => {
      if (!val) {
        dataInit();
      }
    },
  );

  async function queryFormList() {
    await $http.post(ApiList.groupList, {}).then((data) => {
      let { data: groupList } = data;
      jobGroupList.value = groupList.map((group) => {
        return { label: group, value: group };
      });
      formProp.items[1].options = jobGroupList.value;
    });
  }
  onMounted(async () => {
    await queryFormList();
    await queryTableData();
  });
  function formatterStatus(val) {
    let color;
    switch (val.jobStatus) {
      case "NORMAL":
        color = "#2A60A2";
        break;
      case "PAUSED":
        color = "#8E9095";
        break;
      case "COMPLETE":
        color = "#67C23A";
        break;
      case "ERROR":
        color = "#EB4E4E";
        break;
      case "BLOCKED":
        color = "#F1B641";
        break;
    }
    return `<span style="color:${color}">${jobStatusMap[val.jobStatus]}</span>`;
  }


  function confirm() {
    manageForm.value.valid(
      () => {
        if (!isUpdate.value) {
          confirmAdd();
        } else {
          confirmUpdate();
        }
      },
      (_, obj) => {
        // 0 :单体结构 1：分布式架构
        let validArr1 = form.value.jobType === "1" ? [] : ["executorPath"];
        // 0 :周期任务 1：cron表达式
        let validArr2 =
          form.value.triggerType === "1" ? ["intervalInSeconds", "repeatCount"] : ["cronExpr"];
        let res = [...validArr1, ...validArr2];
        for (let key in obj) {
          if (!res.includes(key)) {
            return;
          }
        }
        if (!isUpdate.value) {
          confirmAdd();
        } else {
          confirmUpdate();
        }
      },
    );
  }

  function confirmCron(){
    cronRef.value?.setData();
    CronVisible.value = false;
  }
  // 时间格式化
  function timestampToTime(timestamp) {
    let chinaStandard = timestamp;
    let date = new Date(chinaStandard);
    let y = date.getFullYear();
    let m: string | number = date.getMonth() + 1;
    m = m < 10 ? "0" + m : m;
    let d: string | number = date.getDate();
    d = d < 10 ? "0" + d : d;
    let h = date.getHours();
    let minute = (date.getMinutes() + "").padStart(2, "0");
    let second = (date.getSeconds() + "").padStart(2, "0");
    let Time = y + "-" + m + "-" + d + " " + h + ":" + minute + ":" + second;
    return Time;
  }

  function transformData() {
    let params = Object.assign(
      { startTimeStr: "", endTimeStr: "", executeData: {}, nodeChooseParam: {} },
      cloneDeep(form.value),
    );
    if (params.jobType !== "1") {
      // 单体架构任务不需要ip、port、uri
      // params.executorIp = "";
      // params.executorHost = "";
      params.executorPath = "";
    } else {
      // 分布式架构不需要调用目标
      params.beanName = "";
      if (params.callMode === "1") {
        delete params.callMode;
        delete params.serviceName;
        delete params.api;
      } else {
        delete params.callMode;
        params.executorPath = "";
      }
    }
    if (params.triggerType === "0") {
      // 周期任务不填写cron表达式
      params.cronExpr = "";
    }
    if (params.triggerType === "1") {
      // cron 表达式不填写间隔时间和重复次数
      params.intervalInSeconds = "";
      params.repeatCount = 0;
    }
    if (params.startTime == form.value.startTime) {
      //没有改变当前开始时间,将当前值传给startTimeStr
      params.startTimeStr = params.startTime;
    } else {
      //改变当前开始时间,将当前值转化后传给startTimeStr
      params.startTime = timestampToTime(params.startTime);
      params.startTimeStr = params.startTime.replace(/:|-/g, "");
    }
    if (params.endTime == form.value.endTime) {
      //没有改变当前结束时间,将当前值传给startTimeStr
      params.endTimeStr = params.endTime;
    } else {
      //改变当前结束时间,将当前值转化后传给endTimeStr
      params.endTime = timestampToTime(params.endTime);
      params.endTimeStr = params.endTime.replace(/:|-/g, "");
    }
    delete params.startTime;
    delete params.endTime;
    paramData.value.map((item) => {
      params.executeData[item.key] = item.value;
    });
    nodeChooseParamData.value.map((item) => {
      params.nodeChooseParam[item.key] = item.value;
    });
    return params;
  }

  function confirmUpdate() {
    if (!isEqual(selectedList.value[0], form.value)) {
      let params = transformData();
      $http.post(updateJob, params).then(() => {
        queryTableData();
        selectedList.value = [];
        $message.success(t("job.job.xiugaichenggong"));
        dialogVisible1.value = false;
      });
    } else {
      $message.warning(t("job.job.shuju_meiyou_xiugai"));
    }
  }

  function confirmAdd() {
    manageForm.value.valid(() => {
      let params = transformData();
      $http.post(addJob, params).then(() => {
        $message.success(t("job.job.tianjia_chenggong"));
        queryTableData();
        dialogVisible1.value = false;
      });
    });
  }

  function dataInit() {
    for (let key in form.value) {
      if (key === "triggerType" || key === "jobType") {
        form.value[key] = "0";
      } else if (key === "callMode") {
        form.value[key] = "1";
      } else if (
        key === "repeatCount" ||
        key === "retryCount" ||
        key === "concurrentExecutionDisallowed"
      ) {
        form.value[key] = 0;
      } else {
        form.value[key] = "";
      }
    }
    manageForm.value.clearValidate();
    paramData.value = [];
    nodeChooseParamData.value = [];
    isUpdate.value = false;
  }

  function cancel() {
    dialogVisible1.value = false;
  }
  function hideCronDialog() {
    CronVisible.value = false;
  }
  /**
   * 删除任务
   */
  function handleDeleteJob() {
    $confirm(t("job.job.queren_shanchu"))
      .then((_) => {
        $http.post(deleteJob, selectedList.value).then(() => {
          $message.success(t("job.job.shanchu_chenggong"));
          selectedList.value = [];
          queryTableData();
        });
      })
      .catch((_) => {
        $message.info(t("job.job.yiquxiao"));
      });
  }

  /**
   * 暂停任务
   */
  function handlePauseJob() {
    $confirm(t("job.job.queren_zanding"))
      .then((_) => {
        $http.post(pauseJob, selectedList.value).then(() => {
          selectedList.value = [];
          $message.success(t("job.job.zanting_chenggong"));
          queryTableData();
        });
      })
      .catch((_) => {
        $message.info(t("job.job.yiquxiao"));
      });
  }

  /**
   * 恢复任务
   */
  function handleResumeJob() {
    $confirm(t("job.job.queren_huifu"))
      .then((_) => {
        $http.post(resumeJob, selectedList.value).then(() => {
          selectedList.value = [];
          $message.success(t("job.job.huifu_chenggong"));
          queryTableData();
        });
      })
      .catch((_) => {
        $message.info(t("job.job.yiquxiao"));
      });
  }

  /**
   * 重载任务
   */
  function handleReloadJob() {
    if (selectedList.value.length > 0) {
      $http.post(reloadJobs, selectedList.value).then(() => {
        $message.success(t("job.job.chongzai_chenggong"));
        queryTableData();
      });
    } else {
      $confirm(t("job.job.chongzai_tips"), t("job.job.queren_chongzai"))
        .then(() => {
          $http.post(reloadJobs, selectedList.value).then(() => {
            $message.success(t("job.job.chongzai_chenggong"));
            queryTableData();
          });
        })
        .catch(() => {
          $message.info(t("job.job.yiquxiao"));
        });
    }
  }

  /**
   * 修改任务
   */
  function handleUpdateJob(row) {
    for (let key in form.value) {
      form.value[key] = row[key];
    }
    for (let key in row.executeData) {
      let obj: any = {};
      obj.key = key;
      obj.value = row.executeData[key];
      paramData.value.push(obj);
    }
    for (let key in row.nodeChooseParam) {
      let obj: any = {};
      obj.key = key;
      obj.value = row.nodeChooseParam[key];
      nodeChooseParamData.value.push(obj);
    }
    if (row.executorPath === "") {
      form.value.callMode = "2";
    } else {
      form.value.callMode = "1";
    }
    if(!row.concurrentExecutionDisallowed){
      form.value.concurrentExecutionDisallowed = 0;
    }
    console.log(form.value, "form.value")
    isUpdate.value = true;
    dialogVisible1.value = true;
  }

  /**
   * 手动调用
   */
  function handleManualexecuteJob(row) {
    $confirm(t("job.job.queren_shoudong_diaoyong"))
      .then(() => {
        interface IParam {
          jobName: string;
          jobGroup: string;
          jobDesc: string;
          jobType: string;
          triggerType: string;
          beanName: string;
          intervalInSeconds: string;
          repeatCount: string;
          cronExpr: string;
          api: string;
          serviceName: string;
          executorPath: string;
          executeData: string;
          startTimeStr: string;
          endTimeStr: string;
        }
        const {
          api,
          beanName,
          cronExpr,
          executorPath,
          executeData,
          intervalInSeconds,
          jobName,
          jobGroup,
          jobDesc,
          jobType,
          repeatCount,
          serviceName,
          triggerType,
          startTime: startTimeStr,
          endTime: endTimeStr,
        } = row;
        let params: IParam = {
          jobName,
          jobGroup,
          jobDesc,
          jobType,
          triggerType,
          beanName,
          intervalInSeconds,
          repeatCount,
          cronExpr,
          api,
          serviceName,
          executorPath,
          executeData,
          startTimeStr,
          endTimeStr,
        };
        $http.post(manualexecuteJob, params).then(() => {
          queryTableData();
          selectedList.value = [];
          $message.success(t("job.job.shoudong_diaoyong_chenggong"));
        });
      })
      .catch(() => {});
  }

  function handleAddJob() {
    dialogVisible1.value = true;
  }

  
  function formatStartTime(val) {
    val = val.startTime;
    if (val) {
      return val === ""
        ? ""
        : `${val.substring(0, 4)}-${val.substring(4, 6)}-${val.substring(6, 8)} ${val.substring(
            9,
            11,
          )}:${val.substring(11, 13)}:${val.substring(13, 15)}`;
    }
  }
  function formatEndTime(val) {
    val = val.endTime;
    if (val) {
      return val === ""
        ? ""
        : `${val.substring(0, 4)}-${val.substring(4, 6)}-${val.substring(6, 8)} ${val.substring(
            9,
            11,
          )}:${val.substring(11, 13)}:${val.substring(13, 15)}`;
    }
  }
  async function queryTableData() {
    const { pageNum, pageSize } = tablePage.value;
    await $http
      .post(jobList, {
        ...formProp.model,
        pageNum,
        pageSize,
      })
      .then((data) => {
        let { data: tableData, total } = data;
        tablePage.value.loadData(tableData, total, pageNum, pageSize);
      });
  }
  

function selectTable(row, flag) {
    if (flag) {
      let hasSelected = selectedList.value.find((item) => {
        return item.jobName === row.jobName && item.jobGroup === row.jobGroup;
      });
      !hasSelected &&
        selectedList.value.push({
          jobName: row.jobName,
          jobGroup: row.jobGroup,
          jobStatus: row.jobStatus,
        });
    } else {
      let ind = selectedList.value.findIndex((item) => {
        return row.jobName === item.jobName && row.jobGroup === item.jobGroup;
      });
      selectedList.value.splice(ind, 1);
    }
  }
  function handleSelectAll(selection) {
    if (selection.length !== 0) {
      tableProp.btns[1].disabled = false;
      tableProp.btns[2].disabled = false;
    } else {
      tableProp.btns[1].disabled = true;
      tableProp.btns[2].disabled = true;
    }
  }
  function getExpandData(obj) {
    let arr = reactive<any>([]);
    for (let key in obj) {
      let tempObj = { label: "", value: "" };
      tempObj.label = jobMap[key];
      if (!tempObj.label) {
        continue;
      }
      switch (key) {
        case "jobType":
          tempObj.value = jobTypeMap[obj[key]];
          break;
        case "triggerType":
          tempObj.value = triggerTypeMap[obj[key]];
          break;
        case "executeData":
        case "nodeChooseParam":
          tempObj.value = JSON.stringify(obj[key]);
          break;
        case "jobStatus":
          tempObj.value = jobStatusMap[obj[key]];
          break;
        case "startTime":
          tempObj.value = formatStartTime(obj[key]);
          break;
        case "endTime":
          tempObj.value = formatEndTime(obj[key]);
          break;
        case "previousFireTime":
        case "nextFireTime":
          tempObj.value = obj[key] ? dateFormat(new Date(obj[key]), "yyyy-MM-dd hh:mm:ss") : "";
          break;
        default:
          tempObj.value = obj[key] || "";
          break;
      }
      arr.push(tempObj);
    }
    return arr;
  }
</script>
<style lang="scss" scoped>
  .text-left .el-input__inner {
    text-align: left !important;
  }
  .job-manager {
    .text-left .el-input__inner {
      text-align: left !important;
    }
    .kui-list {
      .list-node {
        .node-label {
          font-size: 13px;
        }
      }
    }
    .el-button--primary.is-disabled,
    .el-button--primary.is-disabled:hover,
    .el-button--primary.is-disabled:focus,
    .el-button--primary.is-disabled:active {
      color: #c3c2cf;
      background-color: #ffffff;
      border-color: #f4f4f4;
    }
    .job-content {
      font-size: 13px;
      color: #111;
    }
    .kui-field.is-block:first-child {
      :deep(.field-body) {
        padding-bottom: 0;
      }
    }
    .kui-field.is-block + .is-block {
      margin-top: 0;
      :deep(.field-body) {
        padding-top: 0;
      }
    }
  }
  .suffix-icon {
    font-size: 18px;
    color: #99a8c2;
    cursor: pointer;
    user-select: none;
    margin-left: 10px;
  }
  .job-manager {
    :deep(.kui-main-content.use-scrollbar) {
      height: 100%;
      overflow: hidden;
    }
    :deep(.kui-main-content.use-scrollbar>.el-scrollbar > .el-scrollbar__wrap> .el-scrollbar__view) {
      display: flex;
      flex-direction: column;
      height: 100%;
      overflow: hidden;
      .kui-field.table-wrap {
        flex: 1;
        overflow: hidden;   
        .field-wrap {
         height: 100%;
         .field-body {
          height: 100%;
          .kui-table-wrapper {
            height: 100%;
          }
          .el-table  {
            height: 100% !important;
          }
         }
        }       
      }
    }
  }
</style>
<style lang="scss">
  .job-dlg {
    &.kui-dialog .el-dialog__body {
      max-height: unset;
    }
  }
</style>
