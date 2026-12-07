<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <div class="notify-manage">
      <kui-tabs v-model="activeTab" @tab-change="refresh">
        <kui-tab-pane label="自定义模板" name="custom"> </kui-tab-pane>
        <kui-tab-pane label="系统模板" name="sys"></kui-tab-pane>
      </kui-tabs>
      <kui-table-page
        ref="tablePageRef"
        :items="items"
        :btns="btns"
        :dataObj="dataObj"
        @select="tableSelectChange"
        remotePagi
        @currentPageChange="currentPageChange"
        @sizeChange="sizeChange"
      >
        <template #tableBtnsRight>
          <kui-input
            placeholder="请输入关键字搜索"
            v-model="name"
            prefix-icon="kui-icon-search"
            @keyup.enter="refresh"
          />
          <kui-button
            icon="kui-icon-refresh"
            type="default"
            class="ml-8px"
            @click="refresh"
          ></kui-button>
        </template>
      </kui-table-page>
    </div>
    <kui-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      :ok-callback="submitNotification"
      fullcontent
    >
      <kui-form
        ref="formRef"
        :model="dialogModel"
        :inline="false"
        :rules="{
          name: [
            { required: true, trigger: 'blur', message: '请输入长度1-64个字符' },
            {
              min: 1,
              max: 64,
              valid: 'length[1, 64]',
              trigger: 'blur',
              message: '请输入长度1-64个字符',
            },
          ],
        }"
      >
        <kui-form-item v-if="activeTab === 'custom'" label="模板名称" prop="name" required>
          <kui-input v-model="dialogModel.name" width="320px" />
        </kui-form-item>

        <kui-form-item v-if="activeTab === 'custom'" label="模板编码" prop="code" required>
          <kui-input v-model="dialogModel.code" width="320px" />
        </kui-form-item>
        <kui-form-item v-else label="模板" prop="code" required>
          <kui-select
            :options="notificationBizTypeOptions"
            v-model="dialogModel.code"
            labelKey="notificationDesc"
            valueKey="code"
            width="320px"
          />
        </kui-form-item>

        <kui-form-item label="消息类型" prop="details" required>
          <kui-checkbox-group
            :options="checkOptions"
            v-model="dialogModel.details"
            @change="typeChange"
          />
          <!-- <var-ref-input v-model="tmp" :popperVisible="dialogVisible" /> -->
        </kui-form-item>
        <kui-form-item>
          <div class="msg-content" v-if="msgContentList.length">
            <NotifyTemplateTabs v-model="msgContentList" :data="{ processSysVars }" />
          </div>
        </kui-form-item>
      </kui-form>
    </kui-dialog>
  </page-wrapper>
</template>

<script setup lang="ts">
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { getCurrentInstance, onMounted, ref } from "vue";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  import { pick } from "lodash-es";
  import NotifyTemplateTabs from "/@/projects/admin-workflow-new/flow-designer/components/notifaction-config/notify-template-tabs.vue";
  import { ElMessageBox } from "element-plus";

  const dialogModel = ref({
    details: [],
    status: 0, // 激活
    code: "",
  });

  const pageNum = ref(1);
  const pageSize = ref(10);
  const name = ref("");

  const selectRows = ref([]);

  const tablePageRef = ref(null);

  const deleteClick = async (row) => {
    const deleteArr = row?.id ? [row.id] : selectRows.value;
    await ElMessageBox.confirm(`是否确定删除?`, "确认", {
      type: "warning",
    });
    await (proxy as any)?.$http.post(apiList.deleteNotification, deleteArr);
    (proxy as any)?.$message.success("操作成功");
    await queryPage();
  };

  const editClick = async (row) => {
    dialogTitle.value = activeTab.value === "custom" ? "编辑自定义模板" : "编辑系统模板";

    const { data } = await (proxy as any)?.$http.get(
      apiList.getNotificationDetail + "?templateId=" + row.id,
    );
    dialogVisible.value = true;
    dialogModel.value = pick(data, ["id", "name", "code", "status"]);
    dialogModel.value.details = data.details.map((item) => item.notificationType);
    msgContentList.value = data.details.map((item) => {
      const findItem = checkOptions.value.find((obj) => obj.value === item.notificationType);
      return {
        ...pick(item, ["title", "content"]),
        label: findItem.label,
        name: findItem.value,
      };
    });
  };

  const updateStatus = async (row) => {
    const { data } = await (proxy as any)?.$http.get(
      apiList.getNotificationDetail + "?templateId=" + row.id,
    );
    const submitData = pick(data, ["id", "name", "code", "status", "details"]);
    const res = await (proxy as any)?.$http.post(apiList.updateNotification, {
      ...submitData,
      status: row.status === 1 ? 0 : 1,
    });

    if (res.code === "0") {
      (proxy as any)?.$message.success("操作成功");
      queryPage();
    }
  };

  const items = [
    {
      type: "selection",
    },
    {
      type: "index",
      label: "序号",
    },
    {
      prop: "name",
      label: "模板名称",
    },
    {
      prop: "createUserName",
      label: "创建人",
    },
    {
      prop: "createTime",
      label: "创建时间",
    },
    {
      prop: "updateTime",
      label: "更新时间",
    },
    {
      prop: "status",
      label: "状态",
      renderType: (row, value, column) => {
        return {
          type: "tag",
          moldProps: {
            type: value === 1 ? "success" : "info",
          },
        };
      },
      formatter: (row, column, value) => {
        return value === "1" ? "已启用" : "已停用";
      },
    },
    {
      type: "button",
      btnFilter: (row, btn) => {
        if (row.status === 1) {
          return btn.key !== "enable";
        } else {
          return btn.key !== "disable";
        }
      },
      btns: [
        { key: "enable", text: "启用", click: updateStatus },
        { key: "disable", text: "禁用", click: updateStatus },
        { key: "edit", text: "编辑", click: editClick },
        { key: "delete", text: "删除", click: deleteClick },
      ],
    },
  ];

  const { proxy } = getCurrentInstance()!;
  const flowStore = useAppFlowStoreWithOut();

  const activeTab = ref("custom");
  const dialogVisible = ref(false);

  const dialogTitle = ref("");

  const processSysVars = ref([]);

  const formRef = ref(null);

  const dataObj = ref({
    data: [],
    total: 0,
  });

  const checkOptions = computed(() => flowStore.getNotifyChannelList);
  const notificationBizTypeOptions = computed(() => flowStore.notifyBizTypeList);
  const msgContentList = ref([]);

  const submitNotification = () => {
    const data = pick(dialogModel.value, ["name", "code", "status", "id"]);
    if (activeTab.value === "sys") {
      data.name = notificationBizTypeOptions.value.find(
        (item) => item.code === dialogModel.value.code,
      )?.notificationDesc;
    }
    const details = msgContentList.value.map((item) => ({
      notificationType: item.name,
      title: item.title,
      content: item.content,
    }));
    formRef.value?.validate(async (valid) => {
      if (valid) {
        const url = dialogModel.value.id ? apiList.updateNotification : apiList.addNotification;
        const res = await (proxy as any)?.$http.post(url, {
          ...data,
          details,
          templateType: activeTab.value,
        });
        if (res.code === "0") {
          (proxy as any)?.$message.success("操作成功");
          dialogVisible.value = !dialogVisible.value;
          queryPage();
        }
      }
    });
  };

  const typeChange = (val) => {
    msgContentList.value = val.map((item) => {
      const findItem = checkOptions.value.find((obj) => obj.value === item);
      const returnItem = {
        label: findItem.label,
        name: findItem.value,
        title: "",
        content: "",
      };
      if (findItem.requireTitle) {
        returnItem.title = "";
      }
      if (findItem.requireContent) {
        returnItem.content = "";
      }
      return returnItem;
    });
  };

  const currentPageChange = async (val) => {
    pageNum.value = val;
    await queryPage();
  };

  const sizeChange = async (val1, val2) => {
    pageSize.value = val2;
    await queryPage();
  };

  const refresh = async (val) => {
    selectRows.value = [];
    tablePageRef.value?.tableEl.value?.clearSelection();
    pageNum.value = 1;
    pageSize.value = 10;
    await queryPage();
  };

  const queryPage = async () => {
    const res = await (proxy as any)?.$http.post(apiList.notificationPage, {
      templateType: activeTab.value,
      name: name.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    });
    dataObj.value = { ...res, pageNum: pageNum.value, pageSize: pageSize.value };
  };

  const getSysVars = async () => {
    const { data } = await (proxy as any)?.$http.get(apiList.processVars);
    if (data) {
      processSysVars.value = Object.keys(data).map((key) => ({
        value: key,
        label: data[key],
      }));
    }
  };

  const tableSelectChange = (row, selected) => {
    if (selected) {
      if (selectRows.value.every((id) => id !== row.id)) {
        selectRows.value.push(row.id);
      }
    } else {
      if (selectRows.value.some((id) => id === row.id)) {
        selectRows.value = selectRows.value.filter((id) => id !== row.id);
      }
    }
  };

  const btns = computed(() => [
    {
      key: "add",
      text: "新增",
      icon: "kui-icon-plus",
      click: () => {
        dialogVisible.value = !dialogVisible.value;
        dialogModel.value = {
          name: "",
          code: "",
          status: 1,
          details: [],
        };
        msgContentList.value = [];
        dialogTitle.value = activeTab.value === "custom" ? "新增自定义模板" : "新增系统模板";
      },
    },
    {
      key: "delete",
      text: "批量删除",
      type: "danger",
      outline: true,
      disabled: selectRows.value.length === 0,
      click: deleteClick,
    },
  ]);
  onMounted(async () => {
    await queryPage();
    await flowStore.initNotifyChannelList();
    await flowStore.initNotifyBizTypeList();
    await getSysVars();
  });
</script>

<style lang="scss" scoped>
  .notify-manage {
    height: calc(100% - 60px);
    padding: 0 var(--kui-page-x-padding, 16px) var(--kui-page-y-padding, 20px)
      var(--kui-page-x-padding, 16px);
  }
  .msg-content {
    border: 1px solid #e6eaee;
    width: 100%;
    padding-left: 20px;
    min-height: 400px;
    .el-tab-pane {
    }
  }
</style>
