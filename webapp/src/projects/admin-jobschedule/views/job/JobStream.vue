<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout class="job-stream">
      <kui-field ref="formPage" is-block>
        <kui-form-page
          :model="formProp.model"
          :items="formProp.items"
          :btns="formProp.btns"
          :is-test="true"
          :hide-num="3"
          :col-num="3"
          :side-right-offset="1"
          test-suffix="form"
          @query="queryTableData"
        ></kui-form-page>
      </kui-field>
      <kui-field is-block class="table-wrap">
        <kui-table-page
          ref="tablePage"
          remote-pagi
          :loading="loading"
          :data-obj="dataObj"
          :btns="tableProp.btns"
          :items="tableProp.items"
          :is-test="true"
          @query-page="queryTableData"
          @select="selectTable"
          @select-all="handleSelectAll"
        ></kui-table-page>
      </kui-field>
    </kui-layout>
  </page-wrapper>
</template>
<script lang="ts" setup name="JobStream">
  import { onMounted, ref, watch, getCurrentInstance, reactive } from "vue";
  import ApiList from "./url.config";
  import { cloneDeep } from "lodash-es";
  import {
    jobTypeOpts,
    triggerTypeInStreamOpts,
    jobTypeMap,
    triggerTypeMap,
    scheduleResultMap,
  } from "./setting";
  import { useTableScroll } from '@szkingdom.koca/template/hooks';
  import { Delete } from "@szkingdom.koca/icons-vue";
  const { $http, $message, $messageBox } = getCurrentInstance()!.proxy!;
  const { groupList, scheduleQuery, scheduleDelete } = ApiList;
  const loading = ref(false);
  const groupLists = ref([]);
  const formPage = ref();
  const tablePage = ref();
  const dataObj = ref({});
  const selectedList = ref<any>([]);
  const scheduleResultOptions = Object.keys(scheduleResultMap).map( key => ({label: scheduleResultMap[key], value: key})) 
  const formProp = reactive({
    model: {
      jobName: "",
      jobGroup: "",
      jobType: "",
      triggerType: "",
      beginTime: "",
      endTime: "",
      timeRange: [],
    },
    items: [
      {
        mold: "input",
        prop: "jobName",
        clearable: true,
        label: "任务名称",
        rules: { valid: "length[1,200]" },
      },
      {
        mold: "select",
        prop: "scheduleResult",
        label: "执行结果",
        options: scheduleResultOptions,
        clearable: true,
      },
      {
        mold: "select",
        prop: "jobGroup",
        label: "任务分组",
        options: [],
        clearable: true,
      },
      {
        mold: "select",
        prop: "jobType",
        label: "任务类型",
        clearable: true,
        options: jobTypeOpts,
      },
      {
        mold: "select",
        prop: "triggerType",
        label: "触发器类型",
        clearable: true,
        options: triggerTypeInStreamOpts,
      },
      {
        mold: "date",
        type: "datetimerange",
        align: "left",
        "value-format": "YYYY-MM-DD HH:mm:ss",
        prop: "timeRange",
        clearable: true,
        itemWidth: 450,
        label: "起止时间",
        "range-separator": "~",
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
        key: "delete",
        text: "删除",
        icon: Delete,
        type: "default",
        click: deleteStream,
        disabled: true,
        // auth: PERMISSION["JobStream:delete"]
      },
    ],
    items: [
      {
        type: "select",
        fixed: true,
      },
      {
        prop: "jobName",
        label: "任务名称",
        width: 200,
      },
      {
        prop: "jobGroup",
        label: "任务分组",
        width: 200,
      },
      {
        prop: "jobType",
        label: "任务类型",
        formatter: (val) => jobTypeMap[val.jobType],
        width: 150,
      },
      {
        prop: "triggerType",
        label: "触发器类型",
        formatter: (val) => triggerTypeMap[val.triggerType],
        width: 150,
      },
      {
        prop: "beanName",
        label: "调用目标",
        width: 140,
      },
      {
        prop: "serviceName",
        label: "服务名称",
        width: 140,
      },
      {
        prop: "api",
        label: "api",
      },
      {
        prop: "executorPath",
        label: "调用地址",
        width: 140,
      },
      {
        prop: "scheduleDetail",
        label: "执行详情",
        width: 250,
      },
      {
        prop: "scheduleTime",
        label: "执行时间",
        formatter: formatScheduleTime,
        width: 220,
      },
      {
        prop: "retryCount",
        label: "重试次数",
        width: 100,
        align: "right",
      },
      {
        prop: "scheduleResult",
        label: "执行结果",
        isHtml: true,
        formatter: formatterResult,
        width: 150,
      },
    ],
  });
  useTableScroll(tablePage);
  watch(
    () => [selectedList.value],
    () => {
      tableProp.btns[0].disabled = selectedList.value.length === 0;
      if (selectedList.value.length !== 0) {
        tableProp.btns[0].disabled = false;
      }
    },
    { deep: true },
  );
  onMounted(async () => {
    await queryFormList();
    await queryTableData();
  });
  function formatterResult(val) {
    let color;
    switch (val.scheduleResult) {
      case "SUCCESSFUL":
        color = "#67C23A";
        break;
      case "FAILURE":
        color = "#EB4E4E";
        break;
    }
    return `<span style="color:${color}">${scheduleResultMap[val.scheduleResult]}<span>`;
  }

  function selectTable(item, flag) {
    if (flag) {
      selectedList.value.push(item.scheduleFlowId);
      tableProp.btns[0].disabled = false;
    } else {
      let ind = selectedList.value.findIndex((id) => {
        return id === item.scheduleFlowId;
      });
      selectedList.value.splice(ind, 1);
      tableProp.btns[0].disabled = true;
    }
  }
  function deleteStream() {
    $messageBox.confirm("确认删除?", "提示", {
      cancelButtonText: "取消",
      confirmButtonText: "确定",
      type: "warning",
    })
      .then(() => {
        $http.post(scheduleDelete, selectedList.value).then(() => {
          $message({
            type: "success",
            message: "删除成功",
          });
          selectedList.value = [];
          queryTableData();
        });
      })
      .catch(() => {
        $message({
          type: "info",
          message: "已取消",
        });
      });
  }
  function formatScheduleTime(val) {
    val = val.scheduleTime;
    if (val) {
      return val === ""
        ? ""
        : `${val.substring(0, 4)}-${val.substring(4, 6)}-${val.substring(6, 8)} ${val.substring(
            9,
            11,
          )}:${val.substring(11, 13)}:${val.substring(13, 15)}`;
    }
  }
  //手动勾选全选
  function handleSelectAll(selection) {
    if (selection.length !== 0) {
      tableProp.btns[0].disabled = false;
    } else {
      tableProp.btns[0].disabled = true;
    }
  }
  async function queryTableData() {
    loading.value = true;
    let params = Object.assign(
      { pageNum: "", pageSize: "", beginTime: "", endTime: "" },
      cloneDeep(formProp.model),
    );
    params.beginTime = (params.timeRange && params.timeRange[0]) || "";
    params.endTime = (params.timeRange && params.timeRange[1]) || "";
    delete params.timeRange;
    params.beginTime = params.beginTime && params.beginTime.replace(/:|-/g, "");
    params.endTime = params.endTime && params.endTime.replace(/:|-/g, "");
    if (tablePage.value.total > 0 && tablePage.value.pageNum > 1) {
      // 当页没有数据，但总数量存在，往前查询一页
      params.pageNum = (tablePage.value.pageNum - 1).toString();
    } else {
      params.pageNum = tablePage.value.pageNum;
    }
    params.pageSize = tablePage.value.pageSize;
    $http.post(scheduleQuery, params).then((data) => {
      let { data: tableData, total } = data;
      dataObj.value = {
        data: tableData,
        total: total,
        pageNum: tablePage.value.pageNum,
        pageSize: tablePage.value.pageSize,
      };
      loading.value = false;
    });
  }

  async function queryFormList() {
    $http.post(groupList, {}).then((data) => {
      let { data: groupList } = data;
      groupLists.value = groupList.map((group) => {
        return { label: group, value: group };
      });
      formProp.items[2].options = groupLists.value;
    });
  }
  //自定义重置
</script>
<style scoped lang="scss">
  .job-stream {
    .el-range-input {
      text-align: left;
    }
    .el-range-separator {
      padding-right: 15px;
    }
  }
  .job-stream {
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
