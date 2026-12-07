<template>
  <page-wrapper class="process-proxy" fixedHeight contentFullHeight>
    <kui-layout is-block fixed block-margin>
      <template #header>
        <kui-form-page
          :model="formModel"
          :items="formItems"
          :reset-num="1"
          :btns="formBtns"
          @query="getTableData"
        />
      </template>
      <kui-button-group :btns="btns" />
      <kui-tabs v-model="tabValue" @tab-change="tabChange">
        <kui-tab-pane
          v-for="(item, index) in tabsList"
          :key="item.value"
          :label="item.label"
          :name="item.value"
        >
          <kui-page
            :ref="(el) => getPageRef(el, item.value)"
            :auto-query="index === 0"
            :remote-pagi="true"
            :query-url="apiList.delegatePage"
            :table-prop="{ items: tableItems }"
            @selection-change="handleSelectionChange"
            :transQueryData="transQueryData"
          />
        </kui-tab-pane>
      </kui-tabs>
    </kui-layout>
    <ProcessProxyForm
      v-model="dialogModel"
      v-model:dialog-is-add="dialogIsAdd"
      v-model:dialog-visible="dialogVisible"
      @confirm-callback="getTableData"
    />

    <!-- 代理日志 -->
    <kui-dialog title="流程代理日志" v-model="proxyLogDialogVisible">
      <kui-table
        v-bind="proxyLogPageProps"
        v-loading="proxyLogTableLoading"
        empty-cell-text="--"
      ></kui-table>
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, ref, reactive, nextTick } from "vue";
  import ProcessProxyForm from "./ProcessProxyForm.vue";
  import apiList from "/@/projects/admin-workflow-new/url.config";

  const { $http, $confirm, $message } = getCurrentInstance()?.proxy!;

  const userInfo = computed(() => {
    let user;
    try {
      user = sessionStorage.getItem("KOCA_APP-USER");
      if (user) {
        user = JSON.parse(user);
      }
    } catch (error) {
      console.log(error);
    }
    return user?.userInfo;
  });

  const tabsList = [
    { value: "0", label: "我的委托" },
    { value: "1", label: "我的代理" },
    { value: "2", label: "其他人的代理" },
  ];

  const formBtns = [
    {
      key: "reset",
      text: "重置",
      icon: "",
      type: "default",
    },
    {
      key: "collapsed",
      text: "更多搜索",
      type: "default",
    },
  ];

  // 编辑时候选中的项的row数据
  const editItem = ref({});
  const dialogVisible = ref(false);
  const dialogIsAdd = ref(true);
  const dialogModel = ref<Record<string, any>>({
    principal: userInfo.value?.userName,
    scope: "custom",
  });

  // 表格多选选中数组
  const multipleSelection = ref<any[]>([]);

  const tabValue = ref("0");
  // 搜索条件
  const formModel = reactive({
    processDefinitionName: "",
    startTime: [],
    endTime: [],
    reqType: "0",
  });
  const formItems = [
    {
      mold: "input",
      prop: "processDefinitionName",
      label: "流程名称",
    },
    {
      mold: "date",
      type: "datetimerange",
      prop: "startTime",
      itemWidth: 440,
      inputWidth: 355,
      label: "开始时间",
      format: "YYYY-MM-DD HH:mm:ss",
      valueFormat: "YYYY-MM-DDTHH:mm:ss.sssZ",
      defaultTime: [new Date(), new Date()],
      clearable: true,
      maxlength: 32,
      labelWidth: 70,
    },
    {
      mold: "date",
      type: "datetimerange",
      prop: "endTime",
      itemWidth: 440,
      inputWidth: 355,
      label: "结束时间",
      format: "YYYY-MM-DD HH:mm:ss",
      valueFormat: "YYYY-MM-DDTHH:mm:ss.sssZ",
      defaultTime: [new Date(), new Date()],
      clearable: true,
      maxlength: 32,
      labelWidth: 70,
    },
  ];

  const btns = computed(() => {
    return [
      {
        text: "新增",
        key: "add",
        icon: "kui-icon-plus",
        click: () => handleAdd(),
      },
      {
        text: "删除",
        key: "delete",
        icon: "kui-icon-delete",
        type: "outline",
        disabled: multipleSelection.value.length === 0,
        click: () => handleDelete(),
      },
    ];
  });

  const tableItems = computed(() => {
    const selectArr = [{ type: "select" }];
    const commonArr = [
      {
        prop: "assigneeName",
        label: "代理人",
      },
      {
        prop: "principalName",
        label: "委托人",
      },
      {
        prop: "processDefinitionName",
        label: "流程/实例名称",
      },
      {
        prop: "processType",
        label: "代理对象",
        formatter: (row) => {
          return row.processType === 1 ? "流程实例" : "流程";
        },
      },
      {
        prop: "startTime",
        icon: "kui-icon-time",
        label: "开始时间",
      },
      {
        prop: "endTime",
        label: "结束时间",
      },
      {
        prop: "status",
        label: "当前状态",
        formatter: (row) => getStatus(row),
      },
    ];
    const operateArr = [
      {
        type: "button",
        width: 180,
        label: "操作",
        btnFilter: (row, btn) => {
          if (tabValue.value === "0") {
            return btn.key === "edit";
          }
          if (tabValue.value === "1") {
            return btn.key === "log";
          }
          if (tabValue.value === "2") {
            return true;
          }
        },
        btns: [
          {
            key: "edit",
            text: "编辑",
            click(row) {
              handleEdit(row);
            },
          },
          {
            key: "log",
            text: "查看代理日志",
            click: handleCheckProxyLog,
          },
        ],
      },
    ];
    // const operateArr2 = [
    //   {
    //     type: "button",
    //     label: "操作",
    //     btns: [
    //       {
    //         text: "查看代理日志",
    //         click: handleCheckProxyLog,
    //       },
    //     ],
    //   },
    // ];
    return tabValue.value === "1"
      ? [...commonArr, ...operateArr]
      : [...selectArr, ...commonArr, ...operateArr];
  });

  const pageRefs = ref({});
  function getPageRef(el, key) {
    pageRefs.value[key] = el;
  }

  const proxyLogDialogVisible = ref(false);
  const operationMap = {
    CREATE: "创建",
    DELETE: "删除",
    UPDATE: "更新",
  };
  const proxyLogPageProps = reactive({
    items: [
      {
        label: "操作类型",
        prop: "operation",
        width: 200,
        formatter: (row) => {
          return operationMap[row.operation] || row.operation;
        },
      },
      {
        label: "操作时间",
        prop: "createTime",
        width: 200,
      },
      {
        label: "委托人",
        prop: "principalName",
        width: 200,
      },
      {
        label: "代理人",
        prop: "assigneeName",
        width: 200,
      },
      {
        label: "开始日期",
        prop: "startTime",
        width: 200,
      },
      {
        label: "结束日期",
        prop: "endTime",
        width: 200,
      },
    ],
    data: [],
  });
  const proxyLogTableLoading = ref(false);

  /**
   * 查看代理日志
   * @param row 当前流程代理
   */
  async function handleCheckProxyLog(row) {
    proxyLogDialogVisible.value = true;
    proxyLogTableLoading.value = true;
    const { delegateId } = row;
    const params = {
      delegateId,
    };
    const { data } = await $http.post(apiList.delegateLogPage, params);
    proxyLogPageProps.data = data;
    proxyLogTableLoading.value = false;
  }

  // 打开编辑弹窗
  const handleEdit = async (row) => {
    dialogVisible.value = true;
    dialogIsAdd.value = false;
    const res = await $http.post(apiList.delegateDetail, {
      delegateId: row.delegateId,
    });
    if (res.code === "0") {
      editItem.value = res.data;
      dialogModel.value.processDefinitionId = row.processDefinitionId;
      dialogModel.value.processType = row.processType;
      dialogModel.value.delegateId = row.delegateId;
      dialogModel.value.principal = res.data.principal;
      dialogModel.value.principalName = res.data.principalName;
      dialogModel.value.assignGroup = [res.data.assignGroup];
      dialogModel.value.startTime = res.data.startTime;
      dialogModel.value.endTime = res.data.endTime;
    }
  };

  // 打开新增弹窗
  function handleAdd() {
    dialogVisible.value = true;
    dialogIsAdd.value = true;
    dialogModel.value.principal = userInfo.value?.userName;
    dialogModel.value.assignGroup = "";
    dialogModel.value.startTime = null;
    dialogModel.value.endTime = "";
    dialogModel.value.processDefinitionIds = [];
  }

  // 删除
  function handleDelete() {
    $confirm(`确认删除文件选中项吗`, "提示", {
      type: "warning",
      confirmButtonText: "确认",
      cancelButtonText: "取消",
    })
      .then(async (_) => {
        const selectedList = multipleSelection.value.map((item) => item.delegateId);
        const res = await $http.post(apiList.revocationDelegate, selectedList);
        if (res.code === "0") {
          $message.success("删除成功");
          getTableData();
          return;
        }
        $message.error("删除失败");
      })
      .catch((_) => {});
  }

  // 获取table代理状态列文本
  function getStatus(record) {
    // 当前时间大于开始时间，小于结束时间，代理中；当前时间小于开始时间，未开始；当前时间大于结束时间，已结束
    let currentDate = new Date();
    if (record.startTime) {
      let startDate = new Date(Date.parse(record.startTime.replace(/-/g, "/")));
      if (currentDate < startDate) return "未开始";
    }
    if (record.endTime) {
      let endDate = new Date(Date.parse(record.endTime.replace(/-/g, "/")));
      if (currentDate > endDate) return "已结束";
    }
    return "代理中";
  }

  // 多选
  const handleSelectionChange = (val: any[]) => {
    multipleSelection.value = val;
  };

  function transQueryData(res) {
    Object.assign(res, formModel);
  }

  // 获取table数据
  async function getTableData() {
    await nextTick();
    formModel.reqType = tabValue.value;
    pageRefs.value[tabValue.value]?.queryPage();
  }

  // 切换tab
  const tabChange = () => {
    getTableData();
    // 切换清空table多选
    multipleSelection.value = [];
  };
</script>
<style lang="scss" scoped>
  .process-proxy {
    :deep(.el-scrollbar__view) {
      display: flex;
      flex-direction: column;
    }
    :deep(.el-tabs) {
      display: flex;
      flex: 1;
    }
    :deep(.el-tabs .el-tabs__content) {
      flex: 1;
    }
    :deep(.el-tabs .el-tabs__content .el-tab-pane) {
      height: 100%;
    }
    :deep(.kui-header) {
      padding-top: 16px;
      padding-bottom: 0;
    }
  }

  .custom-transfer-option {
    display: flex;
    justify-content: space-between;
    .name {
      width: 50%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      float: left;
    }
    .version {
      width: 40%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      float: right;
      color: #8492a6;
      font-size: 13px;
    }
  }
</style>
<style lang="scss">
  .proxy-form-dialog {
    --kui-input-default-width: 100%;
    .el-form-item__content > .el-tooltip__trigger {
      width: 100%;
    }
  }
  .proxy-form-dialog .el-transfer-panel {
    width: 400px;
  }
</style>
