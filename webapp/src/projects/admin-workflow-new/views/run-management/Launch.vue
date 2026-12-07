<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <div class="launch-page">
      <kui-tabs v-model="activeTab" @tab-change="handleTabChange">
        <kui-tab-pane label="流程概览" name="all">
          <kui-layout is-block aside-width="240" class="launch-wrapper">
            <template #aside>
              <aside-tree
                :data="categoryList"
                labelKey="categoryName"
                valueKey="categoryId"
                @update:modelValue="handleUpdateCategory"
              ></aside-tree>
            </template>
            <div class="launch-main">
              <div class="launch-search">
                <kui-input
                  v-model="queryParams.solutionName"
                  placeholder="请输入方案名称"
                  clearable
                  @input="handleSearch"
                ></kui-input>
              </div>
              <kui-field
                v-for="category in categoryList"
                v-show="isVisible(category)"
                :key="category.categoryId"
                class="process-category-item"
                :title="category.categoryName"
                :closable="true"
              >
                <div v-if="category.categoryId !== 'other'">
                  <div
                    v-for="subCategory in category.children"
                    :key="subCategory.categoryId"
                    :class="['process-sub-category-item', subCategory.collapsed ? 'collapsed' : '']"
                    v-show="isVisible(subCategory)"
                  >
                    <div class="process-sub-category-item-title">
                      <i
                        class="caret kui-icon-caret-bottom-fill"
                        @click="handleToggle(subCategory)"
                      ></i>
                      <span>{{ subCategory.categoryName }}</span>
                    </div>
                    <div class="process-list-wrapper">
                      <kui-row
                        class="process-list"
                        v-show="categoryMap.get(subCategory.categoryId)?.length"
                      >
                        <kui-col
                          v-for="process in categoryMap.get(subCategory.categoryId)"
                          :key="process.solutionKey"
                          class="process-item"
                          :span="7"
                          @click="() => handleStartProcess(process)"
                        >
                          <span
                            v-tooltip="{ content: process.solutionName }"
                            class="process-name"
                            >{{ process.solutionName }}</span
                          >
                          <span class="split"></span>
                          <component
                            :is="() => renderIdTag(process.solutionKey, false)"
                          ></component>
                          <div
                            :class="[`favor-btn ${process.favoriteFlag ? 'active' : ''}`]"
                            @click.stop="() => collectProcess(process.solutionKey)"
                          >
                            <kui-icon
                              :class="process.favoriteFlag ? 'kui-icon-star-fill' : 'kui-icon-star'"
                            ></kui-icon>
                          </div>
                        </kui-col>
                      </kui-row>
                    </div>
                  </div>
                </div>
                <kui-row v-else class="process-list">
                  <kui-col
                    v-for="process in categoryMap.get('other')"
                    :key="process.solutionKey"
                    class="process-item"
                    :span="7"
                    @click="() => handleStartProcess(process)"
                  >
                    <span class="process-name" v-tooltip="{ content: process.solutionName }">{{
                      process.solutionName
                    }}</span>
                    <span class="split"></span>
                    <component :is="() => renderIdTag(process.solutionKey, false)"></component>
                    <div
                      :class="[`favor-btn ${process.favoriteFlag ? 'active' : ''}`]"
                      @click.stop="() => collectProcess(process.solutionKey)"
                    >
                      <kui-icon
                        :class="process.favoriteFlag ? 'kui-icon-star-fill' : 'kui-icon-star'"
                      ></kui-icon>
                    </div>
                  </kui-col>
                </kui-row>
              </kui-field>
            </div>
          </kui-layout>
        </kui-tab-pane>
        <kui-tab-pane label="我的收藏" name="favor">
          <kui-scrollbar class="process-list-wrapper" max-height="200px">
            <kui-row class="process-list" v-show="favorProcessList.length">
              <kui-col
                v-for="process in favorProcessList"
                :key="process.solutionKey"
                class="process-item"
                :span="7"
                @click="() => handleStartProcess(process)"
              >
                <span v-tooltip="{ content: process.solutionName }" class="process-name">{{
                  process.solutionName
                }}</span>
                <span class="split"></span>
                <component :is="() => renderIdTag(process.solutionKey, false)"></component>
                <div
                  :class="[`favor-btn ${process.favoriteFlag ? 'active' : ''}`]"
                  @click.stop="() => collectProcess(process.solutionKey)"
                >
                  <kui-icon
                    :class="process.favoriteFlag ? 'kui-icon-star-fill' : 'kui-icon-star'"
                  ></kui-icon>
                </div>
              </kui-col>
            </kui-row>
            <kui-common-empty v-show="!favorProcessList.length"></kui-common-empty>
          </kui-scrollbar>
        </kui-tab-pane>
      </kui-tabs>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="Launch">
  import { getCurrentInstance } from "vue";
  import AsideTree from "/@/projects/admin-workflow-new/components/aside-tree/index";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { debounce } from "lodash-es";
  import { useProcessDetail } from "./hooks/useProcessDetail";
  import { PROCESS_CARD_LIST } from "./const";
  import { Tooltip as vTooltip } from "@szkingdom.koca/ui";
  import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";

  const { $http, $message } = getCurrentInstance()?.proxy!;

  const { renderIdTag } = useDynamicComponents();

  const activeTab = ref("all");

  const categoryList = ref([]);

  const processList = ref([]);

  const favorProcessList = ref([]);

  const categoryMap = ref(new Map());

  const activeCategory = ref("");

  const queryParams = reactive({
    solutionName: "",
  });

  const handleSearch = debounce(handleQueryProcess, 300);

  watch(
    [() => processList.value, () => categoryList.value],
    () => {
      if (!categoryList.value.length) return;
      // 清空map
      categoryMap.value.forEach((value, key) => {
        categoryMap.value.set(key, []);
      });
      processList.value.forEach((process) => {
        if (!process.category) {
          categoryMap.value.get("other").push(process);
        } else {
          categoryMap.value.get(process.category)?.push(process);
        }
      });
    },
    { deep: true },
  );

  async function handleQueryProcess() {
    const { data } = await $http.post(apiList.proSolutionPage, {
      pageNum: 1,
      pageSize: 0,
      statuses: [1, 2],
      ...queryParams,
    });
    processList.value = data;
  }

  async function updateFavorProcessList() {
    const { data } = await $http.post(apiList.proSolutionPage, {
      pageNum: 1,
      pageSize: 0,
      statuses: [1, 2],
      solutionName: "",
    });
    favorProcessList.value = data.filter((process) => process.favoriteFlag);
  }

  async function collectProcess(solutionKey) {
    await $http.post(apiList.collectProcess, {
      solutionKey,
    });
    activeTab.value === "all" ? handleQueryProcess() : updateFavorProcessList();
    $message.success("操作成功");
  }

  async function handleQueryCategoryList() {
    let { data } = await $http.post(apiList.categoryList, { type: "workflow" });
    data = [...data, { categoryId: "other", categoryName: "其他", children: [] }];
    handleGeneralCategoryMap(data);
    categoryList.value = data;
  }

  function handleGeneralCategoryMap(data) {
    data.forEach((item) => {
      categoryMap.value.set(item.categoryId, []);
      if (item.children?.length) {
        handleGeneralCategoryMap(item.children);
      }
    });
  }

  function handleUpdateCategory(category) {
    activeCategory.value = category;
  }

  function isVisible(category) {
    if (!activeCategory.value) {
      return true;
    }
    return (
      category.categoryId === activeCategory.value ||
      category.parentId === activeCategory.value ||
      category.children?.find((subCategory) => subCategory.categoryId === activeCategory.value)
    );
  }

  const { gotoProcessDetail, gotoProcessDetailOld } = useProcessDetail();
  function handleStartProcess(process) {
    if (process.paintTool === "antvx6") {
      gotoProcessDetail(
        {
          title: process.solutionName,
          solutionKey: process.solutionKey,
        },
        PROCESS_CARD_LIST.PROCESS_START,
      );
    } else {
      gotoProcessDetailOld({
        type: "Launch",
        title: process.solutionName,
        processDefinitionId: process.processDefinitionId,
      });
    }
  }

  function handleToggle(category) {
    category.collapsed = !category.collapsed;
  }

  function handleTabChange(name) {
    if (name === "favor") {
      updateFavorProcessList();
    } else {
      handleQueryProcess();
    }
  }

  onBeforeMount(async () => {
    handleQueryCategoryList();
    await handleQueryProcess();
  });
</script>
<style scoped lang="scss">
  .launch-page {
    // height: calc(100% - 60px);
    padding: 0 var(--kui-page-x-padding, 16px) var(--kui-page-y-padding, 20px)
      var(--kui-page-x-padding, 16px);
  }
  .launch-page,
  .launch-page .kui-tabs,
  .launch-page .kui-tabs .el-tab-pane {
    height: 100%;
    // .kui-tabs-header {
    //   padding: 0 16px;
    // }
  }
  .launch-wrapper.kui-layout.is-block {
    width: 100% !important;
    .launch-main {
      overflow: auto;
      .launch-search {
        display: flex;
        justify-content: flex-end;
        margin-bottom: 16px;
      }
    }
  }

  .process-category-item {
    :deep(.field-header) {
      border-bottom: none;
      background-color: #f7f9fb;
      border-radius: 6px 6px 0px 0px;
      margin-bottom: 16px;
    }
    :deep(.field-header > .field-title-wrap) {
      min-height: 40px;
      height: 40px;
    }
    :deep(.field-title-bar:before) {
      width: 2px;
      margin-right: 18px;
    }
    :deep(.field-icon) {
      padding-right: 20px;
    }
    :deep(.field-body) {
      padding-top: 0;
      padding-bottom: 0;
    }
  }
  .process-sub-category-item {
    overflow: hidden;
    &.collapsed {
      .process-sub-category-item-title {
        .caret {
          transform: rotate(-90deg);
        }
      }
    }
    .process-sub-category-item-title {
      line-height: 14px;
      padding-bottom: 24px;
      > .caret {
        margin-right: 6px;
        color: #a4a9b1;
        transition: all 0.3s;
        cursor: pointer;
      }
    }
  }

  .process-sub-category-item.collapsed {
    .process-list-wrapper {
      grid-template-rows: 0fr;
    }
    .process-list {
      margin-bottom: -16px;
    }
  }
  .process-list-wrapper {
    display: grid;
    grid-template-rows: 1fr;
    transition: all 0.3s;
  }
  .process-list {
    min-height: 0;
    padding-bottom: 16px;
    margin-bottom: -10px;
  }
  .process-item {
    display: flex;
    padding: 16px 20px;
    border-radius: 2px;
    border-radius: 8px;
    border: 1px solid #ebebeb;
    width: 400px;
    margin-bottom: 10px;
    margin-right: 10px;
    position: relative;
    cursor: pointer;
    .process-name {
      font-size: 16px;
      font-weight: bold;
      text-align: left;
      color: #364459;
      line-height: 16px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    .split {
      width: 1px;
      height: 16px;
      background: #e0e1e4;
      margin: 0 16px;
    }
    .process-no {
      font-size: 12px;
      color: #a4a9b1;
      margin-left: 6px;
    }
    &:hover {
      .favor-btn {
        display: block;
      }
    }
    .favor-btn {
      cursor: pointer;
      position: absolute;
      bottom: 10px;
      right: 10px;
      font-size: 16px;
      display: none;
      color: rgb(153, 153, 153);
      &.active {
        display: block;
        color: rgb(246, 205, 20);
      }
    }
  }
  .recent-process-title {
    font-weight: bold;
    margin-bottom: 8px;
  }
</style>
