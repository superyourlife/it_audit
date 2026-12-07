<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block>
      <list-page
        ref="listPageRef"
        :form-prop="formProp"
        :items="listProp.items"
        :query-url="apiList.draftPage"
        :query-params="formProp.model"
        @selection-change="handleSelectionChange"
        @click-title="handleStart"
      >
        <template #headerTitle>
          <div class="header-title-slot">
            <span>草稿箱</span>
            <span class="split"></span>
            <kui-button-group :btns="listProp.btns" />
          </div>
        </template>
      </list-page>
    </kui-layout>
  </page-wrapper>
</template>

<script lang="ts" setup name="Draft">
  import { getCurrentInstance, onMounted, ref, reactive } from "vue";
  import { useProcessDetail, refreshPageFuncInit } from "./hooks/useProcessDetail";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
  import { PROCESS_CARD_LIST } from "./const";
  const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
  const apiList = ApiList;
  const listPageRef = ref();

  const formProp = reactive({
    model: { createTime: [], draftName: "" },
    defaultSearch: "draftName",
    items: [
      {
        prop: "draftName",
        label: "流程名称",
        moldProps: {
          clearable: true,
          placeholder: "请输入流程名称",
        },
      },
      {
        mold: "date",
        prop: "createTime",
        label: "保存时间",
        width: 480,
        moldProps: {
          clearable: true,
          type: "datetimerange",
          valueFormat: "YYYY-MM-DD HH:mm:ss",
        },
      },
    ],
  });

  const listProp = reactive({
    btns: [
      {
        text: "批量删除",
        type: null,
        icon: "kui-icon-delete",
        class: "delete-btn",
        disabled: true,
        click: () => handleDelete(),
      },
    ],
    items: [
      {
        type: "select",
      },
      {
        type: "title",
        prop: "draftName",
      },
      {
        prop: "createTime",
        label: "创建时间",
      },
      {
        type: "button",
        btns: [
          {
            text: "启动流程",
            icon: "kui-icon-caret-right",
            click: (row) => handleStart(row),
          },
          {
            text: "删除",
            icon: "kui-icon-delete",
            class: "delete-btn",
            click: (row) => handleDelete(row),
          },
        ],
      },
    ],
  });

  const { gotoProcessDetail, gotoProcessDetailOld } = useProcessDetail();
  async function handleStart(row) {
    const { processDefinitionId, draftName, draftId, solutionKey } = row;
    // 这里请求接口仅仅只为了获取paintTool是否等于"antvx6"，用于兼容新旧
    const res = await $http.get(apiList.processDefinition, {
      processDefinitionId,
    });
    if (res.data?.paintTool === "antvx6") {
      gotoProcessDetail(
        {
          processDefinitionId,
          title: draftName,
          draftId,
          solutionKey,
        },
        PROCESS_CARD_LIST.PROCESS_DRAFT,
      );
    } else {
      gotoProcessDetailOld({
        type: "Draft",
        title: draftName,
        processDefinitionId,
      });
    }
  }

  function handleDelete(row = null) {
    const tip = row ? `确认删除【${row.draftName}】？` : "确认删选中的草稿？";
    $confirm(tip, "提示", {
      type: "warning",
    })
      .then(async (_) => {
        const params = row
          ? [row.draftId]
          : listPageRef.value?.getSelection().map((select) => select.draftId);
        await $http.post(apiList.deleteDraft, params);
        $message.success("删除成功");
        queryPage();
      })
      .catch((_) => {});
  }

  function queryPage() {
    listPageRef.value?.queryPage();
  }

  function handleSelectionChange(selection) {
    listProp.btns[0].disabled = !selection.length;
  }

  onMounted(() => {
    refreshPageFuncInit(PROCESS_CARD_LIST.PROCESS_DRAFT, queryPage);
  });
</script>
<style scoped lang="scss">
  .header-title-slot {
    display: flex;
    align-items: center;
    > .split {
      width: 1px;
      height: 24px;
      margin: 0 16px;
      background-color: #c9ccd0;
    }
  }
</style>
