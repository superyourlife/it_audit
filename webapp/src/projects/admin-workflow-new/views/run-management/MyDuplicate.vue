<template>
  <page-wrapper fixedHeight contentFullHeight class="my-duplicate">
    <kui-layout is-block>
      <kui-tabs v-model="activeTab">
        <kui-tab-pane :label="paneMap.ALL.label" :name="paneMap.ALL.name">
          <template #label>
            <span>{{ getTabLabel(paneMap.ALL.name) }}</span>
          </template>
          <my-duplicate-pane
            :ref="(el) => (paneRefs[paneMap.ALL.name] = el)"
            :form-prop="all_formProp"
            :items="all_items"
            :query-params="all_formProp.model"
            :btns="all_listProp.btns"
            :type="paneMap.ALL.name"
            @selection-change="handleSelectionChange"
          >
            <template #label>
              <span>{{ getTabLabel(paneMap.ALL.name) }}</span>
            </template>
          </my-duplicate-pane>
        </kui-tab-pane>
        <kui-tab-pane :label="paneMap.TOREAD.label" :name="paneMap.TOREAD.name">
          <template #label>
            <span>{{ getTabLabel(paneMap.TOREAD.name) }}</span>
          </template>
          <my-duplicate-pane
            :ref="(el) => (paneRefs[paneMap.TOREAD.name] = el)"
            :form-prop="unRead_formProp"
            :items="unRead_items"
            :query-params="unRead_formProp.model"
            :type="paneMap.TOREAD.name"
            :btns="unRead_listProp.btns"
            @selection-change="handleSelectionChange"
          >
          </my-duplicate-pane>
        </kui-tab-pane>
        <kui-tab-pane :label="paneMap.READ.label" :name="paneMap.READ.name">
          <template #label>
            <span>{{ getTabLabel(paneMap.READ.name) }}</span>
          </template>
          <my-duplicate-pane
            :ref="(el) => (paneRefs[paneMap.READ.name] = el)"
            :form-prop="read_formProp"
            :items="read_items"
            :query-url="ApiList.ccTaskListPage"
            :query-params="read_formProp.model"
            :show-page-header="false"
            :type="paneMap.READ.name"
          ></my-duplicate-pane>
        </kui-tab-pane>
      </kui-tabs>
    </kui-layout>
  </page-wrapper>
</template>

<script lang="ts" setup name="MyDuplicate">
  import { onMounted, ref, getCurrentInstance } from "vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { refreshPageFuncInit, useProcessDetail } from "./hooks/useProcessDetail";
  import { PROCESS_CARD_LIST } from "./const";
  import { cloneDeep } from "lodash-es";
  import MyDuplicatePane from "./components/my-duplicate-pane";
  import { useSearchForm } from "./hooks/useSearchForm";
  const { $http, $message } = getCurrentInstance()?.proxy!;

  const ccStatusMap = {
    ALL: "",
    TOREAD: "TOREAD",
    READ: "READ",
  };
  type ActiveTab = keyof typeof ccStatusMap;

  const activeTab = ref<ActiveTab>("ALL");

  const paneMap: Record<ActiveTab, { name: ActiveTab; label: string }> = {
    ALL: {
      name: "ALL",
      label: "全部",
    },
    TOREAD: {
      name: "TOREAD",
      label: "未读",
    },
    READ: {
      name: "READ",
      label: "已读",
    },
  };

  const paneRefs = ref({});

  const commonItems = [
    {
      type: "select",
      disabled: (data) => data.ccStatus === ccStatusMap.READ,
    },
    {
      type: "title",
      prop: "processInstanceName",
    },
    {
      prop: "starter",
      label: "申请人",
      width: 200,
    },
    {
      prop: "currentTaskNodes",
      label: "当前节点",
    },
    {
      prop: "startTime",
      label: "接收时间",
      width: 300,
    },
    {
      prop: "endTime",
      label: "结束时间",
      width: 300,
      visible: (data) => {
        return !!data.endTime;
      },
    },
    {
      type: "button",
      btnFilter: (btn, row) => {
        if (row.ccStatus === "READ" && btn.key === "read") {
          return false;
        }
        return true;
      },
      btns: [
        {
          key: "detail",
          text: "查看",
          icon: "kui-icon-task",
          type: null,
          click: handleCheckDetail,
        },
      ],
    },
  ];

  const { formProp } = useSearchForm([
    "searchKey",
    "starter",
    "todoTaskAssignee",
    "name",
    "createTime",
  ]);

  const listProp = {
    btns: [
      {
        text: "设置已读",
        type: null,
        icon: "kui-icon-view",
        class: "view-btn",
        disabled: true,
        click: handleRead,
      },
    ],
  };

  // 全部
  const all_items = computed(() => cloneDeep(commonItems));

  const all_formProp = computed(() => {
    return { ...formProp, model: { ccStatus: ccStatusMap.ALL } };
  });

  const all_listProp = ref(cloneDeep(listProp));

  // 待阅
  const unRead_items = computed(() => cloneDeep(commonItems));
  const unRead_formProp = computed(() => {
    return { ...formProp, model: { ccStatus: ccStatusMap.TOREAD } };
  });

  const unRead_listProp = ref(cloneDeep(listProp));

  // 已阅
  const read_items = computed(() => {
    const items = cloneDeep(commonItems).filter((item) => item.type !== "select");
    return items;
  });
  const read_formProp = ref(
    Object.assign(cloneDeep(formProp), {
      model: { ...formProp.model, ccStatus: ccStatusMap.READ },
    }),
  );

  async function handleRead(row = null) {
    const params = row
      ? [row.processInstanceId]
      : paneRefs.value[activeTab.value]?.listPageRef
          ?.getSelection()
          .map((select) => select.processInstanceId);
    const param = {
      processInstanceIds: params,
    };
    await $http.get(ApiList.readCcProcessInstance, param);
    !row && $message.success("设置成功");
    queryPage();
  }

  function handleSelectionChange(selection) {
    switch (activeTab.value) {
      case "ALL":
        all_listProp.value.btns[0].disabled = !selection.length;
        break;
      case "TOREAD":
        unRead_listProp.value.btns[0].disabled = !selection.length;
        break;
    }
  }

  const { gotoProcessDetail, gotoProcessDetailOld } = useProcessDetail();
  async function handleCheckDetail(row) {
    handleRead(row);
    const { processInstanceId, processInstanceName } = row;
    // 这里请求接口仅仅只为了获取paintTool是否等于"antvx6"，用于兼容新旧
    const res = await $http.get(ApiList.getTaskGraphData, { processInstanceId });
    if (res.data?.paintTool === "antvx6") {
      gotoProcessDetail(
        {
          processInstanceId,
          title: processInstanceName,
        },
        PROCESS_CARD_LIST.PROCESS_CC,
      );
    } else {
      gotoProcessDetailOld({
        type: "MyDuplicate",
        title: row.processInstanceName,
        processInstanceId: processInstanceId,
      });
    }
  }

  async function queryPage() {
    Object.keys(paneRefs.value).forEach((key) => {
      paneRefs.value[key]?.queryPage();
    });
  }

  function getTabLabel(type) {
    return `${paneMap[type].label}（${paneRefs.value[type]?.listPageRef?.total}）`;
  }

  onMounted(() => {
    // 挂载刷新方法到window，用于提供子窗口保存数据是刷新父窗口list数据
    refreshPageFuncInit(PROCESS_CARD_LIST.PROCESS_CC, queryPage);
  });
</script>
<style lang="scss" scoped>
  .my-duplicate {
    :deep(
        .kui-layout.is-block
          > .kui-main
          > .kui-main-content.use-scrollbar
          > .el-scrollbar
          > .el-scrollbar__wrap
          > .el-scrollbar__view
      ) {
      padding-top: 0;
      // padding-bottom: 0;
    }
    :deep(.kui-tabs),
    :deep(.kui-tabs .el-tab-pane) {
      height: 100%;
    }
    :deep(.el-tabs__item:focus-visible) {
      box-shadow: none;
      border-radius: 0;
    }
  }
</style>
