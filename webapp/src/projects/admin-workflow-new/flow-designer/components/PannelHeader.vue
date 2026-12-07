<template>
  <!-- <kui-tag v-if="readonly" style="position: absolute; top: 10px; left: 0; z-index: 100" marker>
    流程名称：{{ name }}
  </kui-tag> -->

  <div class="pannel-header">
    <div class="header-title" v-tooltip="{ content: name }">
      <span class="icon-wrap">
        <kui-svg-icon :data="flowFilled" original></kui-svg-icon>
      </span>
      <span class="text">{{ name }}</span>
    </div>
    <div v-if="tabs.length" class="bp-tabs">
      <div
        :class="[`bp-tab ${activeTab === 'graph' && 'active'}`]"
        @click="() => togglePanel('graph')"
        >流程图</div
      >
      <div
        :class="[`bp-tab ${activeTab === 'properties' && 'active'}`]"
        @click="() => togglePanel('properties')"
        >流程属性</div
      >
    </div>

    <kui-space :size="16">
      <kui-popover v-if="from !== 'template'" trigger="click" @show="showPopover" width="270px">
        <template #reference>
          <kui-button is-text
            >{{ version === "" ? "草稿" : "版本V" + version }}
            <kui-icon class="kui-icon-arrow-down" />
          </kui-button>
        </template>
        <div class="version-popover-wrapper" v-loading="!versionQueryed">
          <div class="version-popover-title">
            {{
              status === 1
                ? `共${versionList.length}个版本`
                : `共${versionList.length + 1}个版本(含草稿)`
            }}
          </div>
          <div class="version-popover-content">
            <div v-if="status !== 1" class="version-popover-item" @click="switchVersion">
              <div class="version-popover-item-title">
                <div class="version-popover-item-ver">草稿</div>
                <kui-tag v-if="version === ''" class="version-popover-item-active">当前</kui-tag>
              </div>
              <div class="version-popover-item-desc"
                ><div>创建时间：{{ draftCreateTime }}</div></div
              >
            </div>
            <div
              class="version-popover-item"
              v-for="(item, index) in versionList"
              :key="index"
              @click="() => switchVersion(item.version)"
            >
              <div class="version-popover-item-title">
                <div class="version-popover-item-ver">版本V{{ item.version }}</div>
                <kui-tag v-if="version === item.version" class="version-popover-item-active"
                  >当前</kui-tag
                >
              </div>
              <div class="version-popover-item-desc"
                ><div>生效时间：{{ item.createTime }}</div></div
              >
            </div>
          </div>
        </div>
      </kui-popover>
      <!-- <kui-button shape="rectangle" is-text class="color-#3B414B"> 流程校验</kui-button> -->
      <template v-if="!readonly">
        <kui-button
          tip="流程发布"
          class="opt-btn color-#5A6371 border-#E0E1E4"
          type=""
          v-if="showPublish"
          @click="handlePublish"
        >
          <kui-svg-icon :data="promotionFilled" original></kui-svg-icon>
        </kui-button>
        <kui-button tip="保存" class="opt-btn" shape="rectangle" @click="saveSolution">
          <kui-svg-icon :data="saveFilled" original></kui-svg-icon>
        </kui-button>
      </template>
    </kui-space>
  </div>
</template>

<script lang="ts" setup>
  import {
    saveFilled,
    promotionFilled,
    flowFilled,
  } from "/@/projects/admin-workflow-new/assets/icons";

  import { getCurrentInstance } from "vue";
  import { Tooltip as vTooltip } from "@szkingdom.koca/ui";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { useRouter } from "vue-router";
  import { useHandleDesign } from "/@/projects/admin-workflow-new/views/config/hooks/useHandleDesign.ts";

  defineProps({
    name: {
      type: String,
      default: "",
    },
    activeTab: {
      type: String,
      default: "graph",
    },
    showPublish: {
      type: Boolean,
      default: false,
    },
    tabs: {
      type: Array,
      default: () => ["graph", "properties"],
    },
  });
  const { currentRoute } = useRouter();

  const { query } = currentRoute.value;
  const { $http } = getCurrentInstance()?.proxy!;
  const versionList = ref([]);
  const versionQueryed = ref(false);
  const emit = defineEmits(["save", "toggle-panel", "publish"]);

  const { handleOpenProcessDesigner } = useHandleDesign();

  const { solutionKey, draftCreateTime, solutionId, solutionName, from } = query;
  const version = ref("");
  if (query.version) {
    version.value = JSON.parse(query.version);
  }
  const status = query.status ? JSON.parse(query.status) : "";
  const readonly = query.readonly ? JSON.parse(query.readonly) : false;
  // 有版本，代表已发布，没版本代表为草稿

  const queryVersionList = async () => {
    const { data } = await $http.post(apiList.getProcessIns, {
      solutionKey: solutionKey,
      pageNum: 1,
      pageSize: 0,
    });
    versionList.value = data;
  };

  const switchVersion = (version) => {
    const params: any = { status, draftCreateTime, solutionKey, solutionId, solutionName };
    if (version) {
      params.version = version;
    }
    handleOpenProcessDesigner(params, false);
  };

  async function showPopover() {
    if (!versionQueryed.value) {
      await queryVersionList();
      versionQueryed.value = true;
    }
  }

  const saveSolution = () => {
    emit("save");
  };

  const handlePublish = () => {
    emit("publish");
  };

  const togglePanel = (value) => {
    emit("toggle-panel", value);
  };

  // 右上角操作按钮
</script>

<style lang="scss" scoped>
  .pannel-header {
    height: 48px;
    line-height: 48px;
    background-image: none;
    background-color: #fff;
    position: relative;
    display: flex;
    justify-content: space-between;
    box-shadow: 0px 3px 4px -3px rgba(0, 0, 0, 0.15);
    z-index: 100;
    padding: 0 20px;
    align-items: center;
    .header-title {
      flex: 1;
      margin-right: 20px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      .icon-wrap {
        display: inline-block;
        width: 32px;
        height: 32px;
        line-height: 32px;
        text-align: center;
        background: #b9c4d5;
        border-radius: 6px;
        margin-right: 10px;
      }
      .text {
        font-size: 16px;
        font-weight: bold;
        color: rgba(0, 0, 0, 0.8);
      }
    }
    .bp-tabs {
      display: flex;
      flex: 1;
      justify-content: center;
      .bp-tab {
        color: #9096a0;
        text-align: center;
        font-size: 14px;
        font-weight: bold;
        position: relative;
        cursor: pointer;
        &.active {
          color: var(--kui-color-primary);
          &::after {
            content: "";
            display: block;
            width: 70%;
            height: 2px;
            background-color: var(--kui-color-primary);
            position: absolute;
            bottom: 0;
            left: 50%;
            transform: translateX(-50%);
          }
        }
        + .bp-tab {
          margin-left: 32px;
        }
      }
    }
    :deep(.opt-btn) {
      width: 32px;
      height: 32px;
      border-radius: 8px;
    }
    .el-space {
      flex: 1;
      margin-left: 20px;
      justify-content: flex-end;
    }
  }
  .version-popover-wrapper {
    display: flex;
    flex-direction: column;
    max-height: 280px;
    min-width: 230px;
    .version-popover-title {
      display: flex;
      font-size: 14px;
      min-height: 40px;
      padding: 10px;
      box-sizing: border-box;
      color: #666;
      align-items: center;
    }
    .version-popover-content {
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      display: -webkit-box;
      max-height: 240px;
      overflow: auto;
      text-overflow: ellipsis;
      .version-popover-item {
        -webkit-box-orient: vertical;
        -webkit-box-direction: normal;
        display: flex;
        flex-direction: column;
        padding: 3px 12px 6px 10px;
        cursor: pointer;
        .version-popover-item-title {
          display: flex;
          font-size: 14px;
          color: #666;
        }
        .version-popover-item-desc {
          justify-content: space-between;
          margin-top: 2px;
          display: flex;
          color: #999;
        }
        &:hover {
          background-color: var(--kui-color-primary-l2);
        }
      }
    }
  }
</style>
