<template>
  <kui-layout is-block :drag="false" aside-width="280" class="set-info_wrapper">
    <template #aside>
      <div class="set-info_wrapper--left">
        <div class="side-header">
          <div class="side-back" @click="handleBack">
            <kui-icon class="mr-12px">
              <ArrowLeft />
            </kui-icon>
            返回
          </div>
          <div class="side-title">
            <div
              class="side-title_avatar"
              :style="{ background: `var(--space-color-${currentSpace?.colorIndex})` }"
              >{{ "公" }}</div
            >
            <span class="side-title_text">{{ "公开项目" }}</span>
          </div>
        </div>
        <kui-divider :margin="5" />
        <div class="side-menus">
          <div class="side-menus--item" v-for="item in menus" :key="item.title">
            <div class="menu-item_left">
              <img :src="getImage(item.icon)" class="mr-9px" />
              {{ item.title }}
            </div>
            <div class="menu-item_right">
              <kui-icon>
                <ArrowRight />
              </kui-icon>
            </div>
          </div>
        </div>
      </div>
    </template>
    <template #default>
      <info />
    </template>
  </kui-layout>
</template>
<script lang="ts" setup>
  import { ArrowLeft, ArrowRight } from "@szkingdom.koca/icons-vue";
  import { useSystemStore } from "/@/store/system.ts";
  import { computed } from "vue";
  import { getImage } from "/@/projects/admin-file-manage-new/utils";
  import { useRouter } from "vue-router";
  import info from "./info.vue";

  const systemStore = useSystemStore();
  const router = useRouter();

  const currentSpace = computed(() => systemStore.currentSpace);

  const menus = [
    {
      title: "项目信息",
      icon: "team",
    },
    {
      title: "人员管理",
      icon: "user",
    },
    {
      title: "权限设置",
      icon: "auth",
    },
  ];

  const handleBack = () => {
    router.back();
  };
</script>
<style lang="scss" scoped>
  .set-info_wrapper {
    :deep(.kui-aside) {
      padding: 0 !important;
    }
    &--left {
      height: 100%;
      display: flex;
      flex-direction: column;
      background: #f0f6ff;
      background-image: url("/src/assets/images/menu-top_bg.png"),
        url("/src/assets/images/menu-bottom_bg.png");
      background-position: top, bottom;
      background-repeat: no-repeat;
      background-size: 100% 244px, 100% 280px;
      overflow: hidden;
    }
    .side-header {
      padding: 20px 32px;
      .side-back {
        display: flex;
        align-items: center;
        margin-bottom: 20px;
        font-size: 14px;
        line-height: 14px;
        color: #5a6371;
        cursor: pointer;
      }
      .side-title {
        display: flex;
        &_avatar {
          width: 28px;
          height: 28px;
          background: #7e4aeb;
          border-radius: 4px;
          text-align: center;
          line-height: 28px;
          color: rgba(255, 255, 255, 0.94);
          font-weight: bold;
        }
        &_text {
          margin-left: 10px;
          font-size: 20px;
          color: rgba(0, 0, 0, 0.94);
          font-weight: bold;
        }
      }
    }
    .side-menus {
      padding: 12px 18px;
      &--item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 11px 13px;
        margin: 2px 0;
        border-radius: 3px;
        line-height: 14px;
        &:hover {
          background: #dce5f3;
        }
      }
      .menu-item {
        &_left {
          display: flex;
        }
      }
    }
    &.kui-layout.is-block
      > :deep(.kui-main)
      > .kui-main-content.use-scrollbar
      > .el-scrollbar
      > .el-scrollbar__wrap
      > .el-scrollbar__view {
      padding: 0;
    }
  }
</style>
