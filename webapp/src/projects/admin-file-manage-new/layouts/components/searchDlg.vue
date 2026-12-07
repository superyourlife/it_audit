<!-- 左侧搜索面板 -->
<template>
  <kui-dialog
    v-model="visible"
    class="search-dlg"
    :show-footer="false"
    width="560"
    :show-close="false"
  >
    <template #header>
      <div class="search-input_wrapper cursor-pointer">
        <el-input ref="inputRef" variant="underlined" placeholder="搜索" v-model="searchText" @input="search">
          <template #prefix>
            <kui-icon>
              <Search />
            </kui-icon>
            <div class="pre-tag" v-if="activeTab != 3">{{activeTab=="0"?"全部文件":tabData[activeTab].label }}</div>
          </template>
        </el-input>
        <kui-button v-if="searchText" type="text" color="#9096a0" @click="searchText = ''">
          清除
        </kui-button>
        <kui-divider
          direction="vertical"
          :margin="14"
          line-color="var(--kui-color-secondary-l2)"
        ></kui-divider>
        <kui-icon class="mr-10px" color="var(--kui-color-secondary)" @click="visible = false">
          <Close />
        </kui-icon>
      </div>
      <div class="tabs_wrapper">
        <kui-tabs v-model="activeTab" @tab-change="search">
          <kui-tab-pane v-for="(tab, index) in tabData" :name="tab.value">
            <template #label>
              <div class="label-wrapper flex flex-row">
                <img :src="getImage(tab, index)" class="mr-7px" />
                <span v-if="tab?.customLabel">
                  <component :is="tab.customLabel" />
                </span>
                <span v-else>{{ tab.label }}</span>
              </div>
            </template>
          </kui-tab-pane>
        </kui-tabs>
      </div>
    </template>
    <template #default>
      <div class="search-result_wrapper">
        <div class="result-title">最近浏览</div>
        <div class="history-list_wrapper cursor-pointer">
          <div class="history-list_item" v-for="file in results" :key="file.itemCode" @click="clickFile(file)">
            <div class="history-list_item--left">
              <img :src="`../../src/assets/images/others.png`" />
            </div>
            <div class="history-list_item--right">
              <div>{{ file.itemName }}</div>
              <div class="flex mt-4px color-#00000066">
                <img src="/@/assets/images/user.svg" class="mr-7px" />
                创建者：{{ file.creator }}
                <span class="ml-14px mr-14px text-16px">•</span>
                {{ file.updater }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </kui-dialog>
</template>
<script lang="ts" setup>
  import { ref, nextTick, h,getCurrentInstance, resolveComponent,inject } from "vue";
  import { Search, Close } from "@szkingdom.koca/icons-vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import { useSystemStore } from "/@/store/system.ts";
  const currentSpace = computed(() => systemStore.currentSpace);
  const systemStore = useSystemStore();
  const { $http} = getCurrentInstance()?.proxy as any;
  const activeTab = ref("3");

  const searchText = ref("");

  const visible = ref(false);
  const inputRef = ref();
  const refreshTree = inject("refreshTree")
  const open = () => {
    visible.value = true;
    searchText.value=""
    nextTick(() => {
      inputRef.value.focus();
    });
  };
  const currentFileType = ref("all");
  const results = ref([])
  const tabData = [
    {
      label: "综合",
      icon: "comprehensive",
      value:"3"
    },
    {
      label: "项目",
      icon: "project",
      value:"1"
    },
    {
      label: "文件夹",
      icon: "folder",
      value:"2"
    },
    {
      label: "全部文件",
      icon: "file",
      value:"0",
      customLabel: () =>
        h(
          resolveComponent("kui-dropdown"),
          {
            popperClass: "file-dropdown-popper",
            items: [
              {
                label: "全部文件",
                value: "all",
              },
              {
                label: "PDF",
                value: "pdf",
              },
              {
                label: "Word",
                value: "word",
              },
              {
                label: "Excel",
                value: "excel",
              },
              {
                label: "JPEG",
                value: "jpeg",
              },
              {
                label: "PNG",
                value: "png",
              },
              {
                label: "MD",
                value: "md",
              },
            ],
            onCommand: (type) => {
              currentFileType.value = type;
            },
          },
          h("span", { class: "el-dropdown-link" }, [
          fileType(currentFileType.value),
            h("i", { class: "kui-icon-arrow-down ml-4px" }),
          ]),
        ),
    },
  ];
  const fileType = (key) =>{
    switch (key) {
      case "all":
        return "全部文件"
      case "pdf":
        return "PDF"
      case "word":
        return "Word"
      case "excel":
        return "Excel"
      case "jpeg":
        return "JPEG"
      case "png":
        return "PNG"
      default:
        return "全部文件"
    }
  }
  const search = async () => {
    if(searchText.value.trim()==""){
      return;
    }
      try {
        const {data} = await $http.post(ApiList.search,{
          pageNum:0,
          pageSize:0,
          searchName:searchText.value,
          searchType:activeTab.value,
          fileType:currentFileType.value,
          spaceCode:currentSpace.value.spaceCode
        })
        results.value = data;
      } catch (error) {
        // Handle error
      }
    }
  const getImage = (tab, index) => {
    return new URL(
      `../../../../assets/icons/${tab.icon}${activeTab.value == index ? "_active" : ""}.svg`,
      import.meta.url,
    ).href;
  };
  const clickFile =(file) =>{
    refreshTree(file,true,true)
    visible.value = false;
  }

  defineExpose({
    open,
  });
</script>
<style lang="scss">
  .search-dlg.kui-dialog {
    .el-dialog__header {
      flex-direction: column;
      height: unset;
      line-height: unset;
      padding: 0 !important;
      background: unset;
      box-shadow: 0px 0px 6px 0px rgba(0, 0, 0, 0.1);
      .search-input_wrapper {
        display: flex;
        align-items: center;
        height: 50px;
        padding: 0 18px;
        border-bottom: 1px solid var(--kui-color-secondary-l2);
        .el-input {
          flex-grow: 1;
          &,
          .el-input:hover {
            .el-input__wrapper {
              box-shadow: unset;
            }
          }
          .pre-tag {
            height: 20px;
            margin-left: 7px;
            padding: 0 4px;
            line-height: 20px;
            background: #f1f4fe;
            border-radius: 1px;
            color: #2964bd;
          }
        }
        .el-divider.el-divider--vertical {
          height: 14px;
        }
      }
      .tabs_wrapper {
        .el-tabs__nav {
          .el-tabs__item {
            padding: 13px 24px;
            &.is-active {
              .el-dropdown-link {
                color: var(--kui-color-primary);
              }
            }
            &:nth-child(2) {
              padding-left: 0px;
              margin-left: 40px;
            }
          }
        }
      }
    }
    .el-dialog__body {
      padding: 0;
      & > .el-scrollbar > .el-scrollbar__wrap {
        & > .el-scrollbar__view {
          padding: 0;
        }
      }
      .search-result_wrapper {
        padding: 24px;
        min-height: 410px;
        .result-title {
          margin-left: 18px;
          color: #6c7481;
        }
        .history-list_wrapper {
          .history-list_item {
            display: flex;
            align-items: center;
            height: 62px;
            padding: 12px 18px;
            margin: 4px 0;
            border-radius: 3px;
            &--left {
              width: 20px;
              margin: 0 14px 5px 0;
            }
            &:hover {
              background: var(--kui-color-secondary-l2);
            }
          }
        }
      }
    }
  }
</style>
<style lang="scss">
  .file-dropdown-popper {
    &.kui-popper.el-popper {
      margin-top: 10px;
      padding: 0 !important;
    }
    .el-popper__arrow {
      display: none;
    }
    .el-dropdown-menu {
      padding: 8px;
    }
    .el-dropdown-menu__item {
      padding: 9px 14px 9px 8px;
      color: rgba(0, 0, 0, 0.8);
      line-height: 14px;
      border-radius: 3px;
      &:hover,
      &:focus {
        background: var(--kui-color-secondary-l1);
        color: unset !important;
      }
    }
  }
</style>
