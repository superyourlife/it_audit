<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block>
      <list-page
        ref="listPageRef"
        refresh-key="backlog"
        class="backlog-list"
        :form-prop="formProp"
        :items="listProp.items"
        :query-url="apiList.todoTaskListPage"
        :query-params="formProp.model"
        :before-query="beforeQuery"
        :trans-data="transData"
        :formItemDefaultShowProp="['searchKey']"
        @selection-change="handleSelectionChange"
        @click-title="handleCheck"
      >
        <template #headerTitle>
          <div class="header-title-slot">
            <span>我的待办列表</span>
            <span class="split"></span>
            <kui-button-group :btns="listProp.btns" />
          </div>
        </template>
        <template #nameLabel>
          <component :is="renderCurrentNode"></component>
        </template>
      </list-page>
    </kui-layout>
  </page-wrapper>
</template>

<script lang="ts" setup name="Backlog">
  import { getCurrentInstance, onMounted, ref, reactive, watch } from "vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
  import { refreshPageFuncInit, useProcessDetail } from "./hooks/useProcessDetail";
  import { PROCESS_CARD_LIST } from "./const";
  import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
  import { useSearchForm } from "./hooks/useSearchForm";
  const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
  const { renderCurrentNode } = useDynamicComponents();
  const listPageRef = ref(null);
  const apiList = ApiList;

  const { formProp } = useSearchForm(["searchKey", "starter", "name", "createTime"]);

  const listProp = reactive({
    btns: [
      {
        text: "一键通过",
        type: null,
        icon: "kui-icon-check",
        disabled: true,
        click: passAll,
      },
    ],
    items: [
      { type: "select" },
      { type: "title", prop: "processInstanceName" },
      { prop: "starterName", label: "申请人", width: 150 },
      { prop: "businessKey", label: "申请单", width: 250 },
      { prop: "createTime", label: "接收时间", width: 230 },
      { prop: "name", label: "当前节点", width: 150, icon: "kui-icon-user" },
      { prop: "assigneeList", label: "当前处理人", width: 180 },
      {
        type: "button",
        btns: [
          {
            text: "办理",
            type: null,
            icon: "kui-icon-seal",
            iconColor: "#0066FF",
            click: handleCheck,
          },
        ],
      },
    ],
  });

  const selectionList = ref([]);

  function handleSelectionChange(selection) {
    selectionList.value = selection;
  }

  const { gotoProcessDetail, gotoProcessDetailOld } = useProcessDetail();

  watch(
    () => selectionList.value,
    (val) => {
      listProp.btns.forEach((btn) => (btn.disabled = !val.length));
    },
    { deep: true },
  );

  function passAll() {
    $confirm("确定全部通过吗", "提示", { type: "warning" }).then(async (_) => {
      const params = selectionList.value.map((selection) => {
        return {
          id: selection.id,
        };
      });
      await $http.post(ApiList.batchCompleteTask, params);
      $message.success("处理成功");
      queryPage();
    });
  }

  function beforeQuery(params) {
    // if (params.createTime.length) {
    //   params.createTime = params.createTime.map((time) => new Date(time).toISOString());
    // }
    // clearSelection();
  }

  function transData(data) {
    return data.map((item) => {
      const { assignee, candidateUserNames, candidateGroupNames } = item;
      const assigneeArr = assignee ? assignee.split(",") : [];
      return {
        ...item,
        assigneeList: [...assigneeArr, ...candidateUserNames, ...candidateGroupNames].join(","),
      };
    });
  }

  async function queryPage() {
    listPageRef.value?.queryPage();
  }
  async function handleCheck(row) {
    const { processInstanceId, processInstanceName } = row;
    // 这里请求接口仅仅只为了获取paintTool是否等于"antvx6"，用于兼容新旧
    const res = await $http.get(apiList.getTaskGraphData, { processInstanceId });
    if (res.data?.paintTool === "antvx6") {
      gotoProcessDetail(
        {
          title: processInstanceName,
          id: row.id,
          processInstanceId,
        },
        PROCESS_CARD_LIST.PROCESS_TODO,
      );
    } else {
      gotoProcessDetailOld({
        type: "Backlog",
        title: row.processInstanceName,
        id: row.id,
        processInstanceId,
      });
    }
  }

  onMounted(() => {
    // emitter.on("workflow:update-backlog", queryPage);
    // 挂载刷新方法到window，用于提供子窗口保存数据是刷新父窗口list数据
    refreshPageFuncInit(PROCESS_CARD_LIST.PROCESS_TODO, queryPage);
  });
</script>
<style lang="scss" scoped>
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
  .header-title-slot {
    display: flex;
    align-items: center;
    :deep(.kui-icon-check) {
      color: var(--kui-color-primary);
    }
    > .split {
      width: 1px;
      height: 24px;
      margin: 0 16px;
      background-color: #c9ccd0;
    }
  }
  // .backlog-list {
  //   :deep(.list-item) {
  //     cursor: pointer;
  //     &:hover {
  //       .list-item-title {
  //         color: var(--kui-color-primary);
  //       }
  //     }
  //   }
  // }
  :deep(.backlog-list-page-header .el-checkbox) {
    margin-right: 32px;
    // width: 18px;
    // height: 18px;
    .el-checkbox__inner {
      width: 18px;
      height: 18px;
      &::after {
        top: 2px;
        left: 6px;
        height: 8px;
      }
      &::before {
        top: 7px;
      }
    }
  }
  :deep(.backlog-list-page-header .el-button + .el-button) {
    margin-left: 16px;
  }

  :deep(.backlog-list-page-header .el-button) {
    &.is-disabled {
      &:nth-child(1) {
        i {
          color: #b0d0ff;
        }
      }
      &:nth-child(2) {
        i {
          color: #fac2bb;
        }
      }
    }
    &:nth-child(1) {
      i {
        color: #0066ff;
      }
    }
    &:nth-child(2) {
      i {
        color: #ff1c78;
      }
    }
  }
  .backlog-list-page-header {
    display: flex;
    align-items: center;
    .desc {
      font-size: 16px;
      font-weight: bold;
      color: rgba(0, 0, 0, 0.8);
    }
    .slpit {
      width: 1px;
      height: 24px;
      background-color: rgba(0, 0, 0, 0.24);
      margin: 0 16px;
    }
  }
  :deep(.backlog-list .list-page-item .right .el-button) {
    &:nth-child(1) {
      i {
        color: var(--kui-color-primary);
      }
    }
  }
</style>
