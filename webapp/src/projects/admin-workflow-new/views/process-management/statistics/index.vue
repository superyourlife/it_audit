<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      :query-url="ApiList.getProcessStatistics"
      :form-prop="formProp"
      :table-prop="tableProp"
    />
    <kui-dialog
      :title="'【' + currentUserName + '】审批统计'"
      v-model="statusDialogVisible"
      fullcontent
      :showFooter="false"
    >
      <table class="status-statistic" border="0">
        <tr>
          <td>{{ processStatus.running }}</td>
          <td>{{ processStatus.end }}</td>
          <td>{{ processStatus.completed }}</td>
        </tr>
        <tr>
          <td>运行中</td>
          <td>异常终止</td>
          <td>审批完成</td>
        </tr>
      </table>
      <kui-page
        :query-url="ApiList.queryUserInstList"
        :tableProp="dialogTableProp"
        :remote-pagi="true"
        :trans-query-data="transDialogQueryData"
      >
        <template #status="{ row }">
          <kui-tag
            :text="statusMap[row.status]?.text"
            :type="statusMap[row.status]?.type"
          ></kui-tag>
        </template>
      </kui-page>
    </kui-dialog>
  </page-wrapper>
</template>

<script setup lang="ts">
  import { ref, getCurrentInstance } from "vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  const { $http } = getCurrentInstance()?.proxy!;

  const formProp = ref({});

  const statusDialogVisible = ref(false);

  const processStatus = ref({
    running: 0,
    end: 0,
    completed: 0,
  });

  const currentUser = ref("");
  const currentUserName = ref("");

  const queryUserProcessStatus = async (assignee) => {
    const { data } = await $http.post(ApiList.queryProcInstStatus, { assignee });
    processStatus.value = { ...processStatus.value, ...data };
  };

  const tableProp = ref({
    height: "100%",
    items: [
      {
        label: "审批人",
        prop: "userName",
      },
      {
        label: "审批流程数量",
        prop: "num",
      },
      {
        label: "审批总耗时",
        prop: "totalCostTime",
      },
      {
        label: "审批平均耗时",
        prop: "averageCostTime",
      },
      {
        type: "button",
        btns: [
          {
            text: "状态统计",
            click: async (row) => {
              statusDialogVisible.value = true;
              currentUser.value = row.userId;
              currentUserName.value = row.userName;
              await queryUserProcessStatus(row.userId);
            },
          },
        ],
      },
    ],
  });

  const statusMap = {
    running: {
      text: "运行中",
      type: "primary",
    },
    pending: {
      text: "挂起",
      type: "warning",
    },
    completed: {
      text: "已完成",
      type: "success",
    },
    end: {
      text: "已终止",
      type: "info",
    },
  };

  const dialogTableProp = ref({
    items: [
      {
        label: "流程名称",
        prop: "processInstanceName",
      },
      {
        label: "当前节点",
        prop: "activityName",
        width: "200px",
      },
      {
        label: "流程状态",
        prop: "status",
        width: "100px",
      },
      {
        label: "申请人",
        prop: "startUser",
        width: "160px",
      },
      {
        label: "创建时间",
        prop: "createTime",
        width: "200px",
      },
    ],
  });

  const transDialogQueryData = (data) => {
    data.assignee = currentUser.value;
    // return {
    //   ...data,
    //   assignee: currentUser.value,
    // };
  };
</script>
<style lang="scss" scoped>
  .status-statistic {
    width: 100%;
    margin-top: 5px;
    border-top: 1px solid #ebebeb;
    border-left: 1px solid #ebebeb;
    text-align: center;
    font-weight: bold;
    tr:first-child {
      color: #c24f4a;
      & > td {
        padding: 40px 0;
      }
    }
    td {
      border-bottom: 1px solid #ebebeb;
      border-right: 1px solid #ebebeb;
      padding: 17px 5px;
    }
  }
</style>
