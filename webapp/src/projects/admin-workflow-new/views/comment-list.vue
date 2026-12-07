<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <div class="comment-list">
      <kui-tabs v-model="activeTab" @tab-change="queryList">
        <kui-tab-pane label="我的常用意见" name="personal">
          <div class="operation-btn">
            <template v-if="editFlag">
              <kui-button type="default" @click="editFlag = !editFlag">取消</kui-button>
              <kui-button @click="savePersonalComment">提交</kui-button>
            </template>
            <kui-button v-else type="default" @click="editFlag = !editFlag">编辑</kui-button>
          </div>

          <ElInputTag
            tagType=""
            size="large"
            :readonly="!editFlag"
            v-model="input"
            trigger="Space"
          />
        </kui-tab-pane>
        <kui-tab-pane label="系统常用意见" name="sys">
          <kui-table ref="tablePageRef" :items="items" :btns="btns" :data="tableData"> </kui-table>
        </kui-tab-pane>
      </kui-tabs>
    </div>
    <kui-dialog v-model="dialogVisible" :title="dialogTitle" :ok-callback="saveComment">
      <kui-form :items="formItems" :model="formModel" :colNum="2">
        <template #msg>
          <ElInputTag
            tagType=""
            size="large"
            v-model="formModel.msg"
            trigger="Space"
            tips="按空格输入多条意见"
          />
        </template>
      </kui-form>
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { ref, onMounted } from "vue";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  import ElInputTag from "/@/projects/admin-workflow-new/components/input-tag";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  const flowStore = useAppFlowStoreWithOut();
  const tableData = ref([]);
  const activeTab = ref("personal");

  const { $http, $message } = getCurrentInstance()?.proxy!;

  const dialogVisible = ref(false);
  const dialogTitle = ref("");

  const showDialog = (row) => {
    dialogVisible.value = !dialogVisible.value;
    formModel.value = {
      name: "",
      msg: row.msg ? JSON.parse(row.msg) : [],
      operation: row.operation,
    };

    dialogTitle.value = `${row ? "编辑" : "新增"}系统常用意见`;
  };

  const items = [
    {
      prop: "operation",
      label: "操作类型",
      formatter: (row, col, operation) => {
        if (!operation) return "--";
        const op = formItems[0].options.find((item) => item.value === operation);
        return op ? op.label : "";
      },
    },
    { label: "意见详情", prop: "msg" },
    { label: "更新时间", prop: "updateTime" },
    {
      type: "button",
      label: "操作",
      btns: [
        {
          text: "编辑",
          click: showDialog,
        },
      ],
    },
  ];
  const input = ref<string[]>();
  const formModel = ref({
    operation: "",
    msg: [],
    name: "",
  });

  const editFlag = ref(false);
  const formItems = [
    // {
    //   label: "名称",
    //   prop: "name",
    // },
    {
      mold: "select",
      label: "操作",
      prop: "operation",
      required: true,
      options: [],
      colspan: 2,
    },
    {
      mold: "textarea",
      placeholder: "请输入意见内容, 支持输入多条审批意见，以逗号分割",
      colspan: 2,
      label: "意见内容",
      prop: "msg",
      required: true,
      resize: true,
      tips: "支持逗号分割输入多条审批意见",
    },
  ];

  const savePersonalComment = async () => {
    await $http.post(apiList.saveComment, {
      type: activeTab.value,
      msg: JSON.stringify(input.value),
      operation: "",
      name: "",
    });
    $message.success("保存成功");
  };
  const saveComment = async () => {
    await $http.post(apiList.saveComment, {
      ...formModel.value,
      msg: JSON.stringify(formModel.value.msg),
      type: activeTab.value,
    });
    dialogVisible.value = !dialogVisible.value;
    $message.success("保存成功");
    await queryList(activeTab.value);
  };

  const queryList = async (tab: string) => {
    const resData = await flowStore.getCommentList(tab);

    if (tab === "personal") {
      if (resData.length > 0 && resData[0].msg) {
        input.value = JSON.parse(resData[0].msg);
      }
    } else {
      tableData.value = formItems[0].options.map((item) => {
        const findItem = resData.find((res) => res.operation === item.value);
        if (findItem) {
          return findItem;
        } else {
          return {
            operation: item.value,
            updateTime: "--",
          };
        }
      });
    }
  };

  onMounted(async () => {
    formItems[0].options = flowStore.getDictOpts("sysCommentMsgOperationTypes");
    await queryList(activeTab.value);
  });
</script>

<style lang="scss" scoped>
  .comment-list {
    padding: 0 16px;
  }
  .operation-btn {
    padding: 16px 0;
    display: flex;
    justify-content: flex-end;
  }
</style>
"
