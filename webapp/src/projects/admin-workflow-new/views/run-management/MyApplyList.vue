<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block class="my-apply-list">
      <list-page
        ref="listPageRef"
        header-title="我的发起"
        :form-prop="formProp"
        :items="items"
        :query-url="apiList.myStartedProcessPage"
        :query-params="formProp.model"
        @click-title="handleCheckDetail"
      >
        <template #processInstanceName="{ data }">
          <div class="custom-title">
            <span class="title-content">{{ data.processInstanceName }}</span>
            <process-status-tag :status="data.status" :enumObj="runtimeProcessInstanceStatusMap" />
          </div>
        </template>
        <template #activityNameLabel>
          <component :is="renderCurrentNode"></component>
        </template>
      </list-page>
    </kui-layout>
  </page-wrapper>
</template>

<script name="HaveDone" lang="ts" setup>
  import { getCurrentInstance, onMounted, ref } from "vue";
  import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
  import ProcessStatusTag from "/@/projects/admin-workflow-new/components/process-status-tag/index";
  import { runtimeProcessInstanceStatusMap } from "/@/projects/admin-workflow-new/components/process-status-tag/enum";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { refreshPageFuncInit, useProcessDetail } from "./hooks/useProcessDetail";
  import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
  import { PROCESS_CARD_LIST } from "./const";
  import { useSearchForm } from "./hooks/useSearchForm";
  const { $http, $message } = getCurrentInstance()?.proxy!;
  const { renderCurrentNode } = useDynamicComponents();
  const apiList = ApiList;

  const urgentList = ref([]);
  const { formProp } = useSearchForm([
    "searchKey",
    "todoTaskAssignee",
    "processInstanceName",
    "createTime",
    "status",
  ]);

  async function processUrgent(row) {
    await $http.post(apiList.processUrgent, {
      processInstanceId: row.processInstanceId,
    });
    urgentList.value.push(row.processInstanceId);
    $message.success("催办成功!");
  }
  const items = [
    {
      type: "title",
      prop: "processInstanceName",
    },
    {
      type: "column",
      position: "left",
      prop: "status",
      label: "流程状态",
      width: 85,
    },
    {
      prop: "createTime",
      label: "申请时间",
      width: 220,
    },
    {
      prop: "businessKey",
      label: "申请单",
      width: 280,
    },
    {
      prop: "activityName",
      label: "当前节点",
      width: 200,
    },
    {
      prop: "activityAssigne",
      label: "当前处理人",
      width: 180,
    },
    {
      type: "button",
      btnFilter: (btn, row) => {
        if (row.status === "running") {
          if (urgentList.value.includes(row.processInstanceId)) {
            return btn.key === "urgented";
          } else {
            return btn.key === "urgent";
          }
        }
        return false;
      },
      btns: [
        {
          text: "催办",
          key: "urgent",
          icon: "kui-icon-task",
          type: null,
          click: processUrgent,
        },
        {
          text: "已催办",
          key: "urgented",
          icon: "kui-icon-check",
          type: null,
          disabled: true,
        },
      ],
    },
  ];
  const listPageRef = ref(null);


  const { gotoProcessDetail, gotoProcessDetailOld } = useProcessDetail();

  async function handleCheckDetail(row) {
    const { processInstanceId, processInstanceName } = row;
    // 这里请求接口仅仅只为了获取paintTool是否等于"antvx6"，用于兼容新旧
    const res = await $http.get(apiList.getTaskGraphData, { processInstanceId });
    if (res.data?.paintTool === "antvx6") {
      gotoProcessDetail(
        {
          processInstanceId,
          title: processInstanceName,
        },
        PROCESS_CARD_LIST.PROCESS_APPLY,
      );
    } else {
      gotoProcessDetailOld({
        type: "MyApplyList",
        title: processInstanceName,
        processInstanceId,
      });
    }

    // $message.info("查看详情 暂未开发");
  }

  async function queryPage() {
    listPageRef.value?.queryPage();
  }
  onMounted(() => {
    // 挂载刷新方法到window，用于提供子窗口保存数据是刷新父窗口list数据
    refreshPageFuncInit(PROCESS_CARD_LIST.PROCESS_APPLY, queryPage);
  });
</script>
<style scoped lang="scss">
  .my-apply-list {
    :deep(.list-item-column) {
      align-items: flex-start;
    }
    .current-process-node {
      color: var(--kui-color-primary);
    }
    .name-label-slot {
      display: flex;
      align-items: center;
      img {
        margin-right: 8px;
      }
    }
  }
</style>
