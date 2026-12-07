<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block class="have-done">
      <list-page
        ref="listPageRef"
        header-title="我的已办"
        :form-prop="formProp"
        :items="items"
        :query-url="apiList.doneTasksPage"
        :query-params="formProp.model"
        :selectable="true"
        @click-title="handleCheckDetail"
      >
        <template #processInstanceName="{ data }">
          <div class="custom-title">
            <span class="title-content">{{ data.processInstanceName }}</span>
            <process-status-tag
              :status="data.runStatus"
              :enumObj="runtimeProcessInstanceStatusMap"
            />
          </div>
        </template>
        <template #nameLabel>
          <component :is="renderCurrentNode"></component>
        </template>
        <!-- <template #name="{ value }">
          <span class="current-process-node">{{ value }}</span>
        </template> -->
      </list-page>
    </kui-layout>
  </page-wrapper>
</template>
<script name="HaveDone" lang="ts" setup>
  import { onMounted, ref, getCurrentInstance } from "vue";
  import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
  import ProcessStatusTag from "/@/projects/admin-workflow-new/components/process-status-tag/index";
  import { runtimeProcessInstanceStatusMap } from "/@/projects/admin-workflow-new/components/process-status-tag/enum";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { refreshPageFuncInit, useProcessDetail } from "./hooks/useProcessDetail";
  import { PROCESS_CARD_LIST } from "./const";
  import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
  import { useSearchForm } from "./hooks/useSearchForm";
  const { $http } = getCurrentInstance()?.proxy!;
  const { renderCurrentNode } = useDynamicComponents();

  const listPageRef = ref(null);
  const { formProp } = useSearchForm([
    "searchKey",
    "starter",
    "name",
    "todoTaskAssignee",
    "runStatus",
    "startTime",
    "endTime",
  ]);
  const items = [
    {
      type: "title",
      prop: "processInstanceName",
    },
    {
      type: "column",
      prop: "runStatus",
      label: "流程状态",
      position: "left",
      width: 85,
    },
    {
      prop: "starterName",
      label: "申请人",
      width: 180,
    },
    {
      prop: "name",
      label: "当前节点",
      width: 200,
    },

    {
      prop: "startTime",
      label: "接收时间",
      width: 220,
    },
    {
      prop: "endTime",
      label: "结束时间",
      width: 220,
    },
    {
      prop: "durationTime",
      label: "耗时",
    },
    // {
    //   type: "button",
    //   btns: [
    //     {
    //       text: "详情",
    //       icon: "kui-icon-task",
    //       type: null,
    //       click: handleCheckDetail,
    //     },
    //   ],
    // },
  ];

  const { gotoProcessDetail, gotoProcessDetailOld } = useProcessDetail();
  async function handleCheckDetail(row) {
    const { processInstanceId, processInstanceName, taskDefinitionKey } = row;
    // 这里请求接口仅仅只为了获取paintTool是否等于"antvx6"，用于兼容新旧
    const res = await $http.get(apiList.getTaskGraphData, { processInstanceId });
    if (res.data?.paintTool === "antvx6") {
      gotoProcessDetail(
        {
          title: processInstanceName,
          processInstanceId,
          activityId: taskDefinitionKey,
        },
        PROCESS_CARD_LIST.PROCESS_HAVE_DONE,
      );
    } else {
      gotoProcessDetailOld({
        type: "HaveDone",
        title: processInstanceName,
        processInstanceId,
      });
    }
  }


  async function queryPage() {
    listPageRef.value?.queryPage();
  }
  onMounted(() => {
    // 挂载刷新方法到window，用于提供子窗口保存数据是刷新父窗口list数据
    refreshPageFuncInit(PROCESS_CARD_LIST.PROCESS_HAVE_DONE, queryPage);
  });
</script>
<style scoped lang="scss">
  .have-done {
    :deep(.list-item-column) {
      align-items: flex-start;
    }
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
</style>
