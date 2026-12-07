<template>
  <div class="side_wrapper" id="side_wrapper">
    <div class="block-top">
      <div class="app-title">
        <img src="/@/assets/images/cloud-doc.svg" />
        KOCA 云文档
      </div>
      <kui-input :suffix-icon="Search" placeholder="搜索" @click="handleOpenSearch"></kui-input>
      <div class="menu-list">
        <div
          :class="['menu-item', { active: item.name === currentComponent }]"
          v-for="(item, index) in menuList"
          :key="index"
          @click="handleMenuClick(item)"
        >
          <img :src="item.icon" />
          {{ item.title }}
        </div>
      </div>
    </div>
    <kui-divider line-color="#dbe2eb" />
    <itemsFolder
      @refreshTeam="refreshTeam"
      @treeNode="nodeClick"
      @setListData="setListData"
      ref="folderRef"
      @copyTo="copyTo"
      @moveTo="moveTo"
    />
    <kui-divider line-color="#dbe2eb" />
    <div class="block-bottom">
      <div
        :class="['menu-item',{ active: currentComponent === 'recycle' }]"
        @click="
          handleMenuClick({
            name: 'recycle',
          })
        "
      >
        <img src="/@/assets/images/delete.svg" />
        回收站
      </div>
    </div>
    <div class="bottom-trigger">
      <changeTeam ref="changeTeamRef"  @defauleSpaceClick="defauleSpaceClick"/>
    </div>
    <searchDlg ref="searchDlgRef" />
  </div>
</template>
<script lang="ts" setup>
  import { Search } from "@szkingdom.koca/icons-vue";
  import { computed } from "vue";
  import { useSystemStore } from "/@/store/system";
  import { changeTeam, searchDlg, itemsFolder } from "./components/index.ts";
  const emit = defineEmits(["treeNode","setListData","moveTo","copyTo",]);
  const currentComponent  = computed(()=>{
    return systemStore.currentComponent;
  });
  const systemStore = useSystemStore();
  const menuList = [
    {
      title: "最近使用",
      name: "recent",
      icon: new URL(`/@/assets/images/recent.svg`, import.meta.url).href,
    },
    {
      title: "与我共享",
      icon: new URL(`/@/assets/images/share.svg`, import.meta.url).href,
      name: "share",
    },
    {
      title: "我的收藏",
      icon: new URL(`/@/assets/images/favor.svg`, import.meta.url).href,
      name: "favor",
    },
  ];

  const searchDlgRef = ref();
  const handleOpenSearch = () => {
    searchDlgRef.value.open();
  };

  const changeTeamRef = ref();
  const folderRef = ref();
  const refreshTeam = (defauleClickSpace,row,isPreViewItem,doubleClick) =>{
    // 刷新左侧树结构菜单
    changeTeamRef.value.refreshTeam(defauleClickSpace,row,isPreViewItem,doubleClick);
  }
  const defauleSpaceClick =() =>{
    // 点击空间
    folderRef.value.handleItemClick()
  }
  const handleMenuClick = (item) => {
    systemStore.currentComponent = item.name;
  };
  const nodeClick =(node)=>{
    emit("treeNode",node);
  }
  const setListData =(row)=>{
    emit("setListData",row);
  }
  const moveTo =(data)=>{
    emit("moveTo",data);
  }
  const copyTo =(data)=>{
    emit("copyTo",data);
  }
  defineExpose({
    folderRef,refreshTeam
  })
</script>
<style lang="scss" scoped>
  .side_wrapper {
    height: 100%;
    padding: 20px 20px 54px 20px;
    display: flex;
    flex-direction: column;
    background-image: url("/src/assets/images/menu-top_bg.png"),
      url("/src/assets/images/menu-bottom_bg.png");
    background-position: top, bottom;
    background-repeat: no-repeat;
    background-size: 100% 244px, 100% 280px;
    border-right: none;
    .bottom-trigger {
      display: flex;
      align-items: center;
      justify-content: space-between;
      width: 100%;
      padding: 9px 6px;
      position: absolute;
      left: 0;
      bottom: 0;
      white-space: nowrap;
    }
    .block {
      &-top {
        .app-title {
          display: flex;
          margin: 0 0 10px 0;
          font-size: 20px;
          font-weight: bold;
          color: rgba(0, 0, 0, 0.94);
          font-family: PingFang SC, PingFang SC-Medium;
          white-space: nowrap;
          img {
            margin-right: 10px;
          }
        }
        :deep(.kui-input) {
          width: 100%;
          height: 36px;
          margin: 10px 0;
          .el-input__wrapper {
            background: #f3f8fd;
            border: 1px solid #ffffff;
            border-radius: 3px;
            box-shadow: unset;
          }
        }
      }
      &-bottom {
      }
    }
    .menu-item {
      display: flex;
      margin: 4px 0;
      align-items: center;
      height: 36px;
      padding: 12px;
      border-radius: 3px;
      cursor: pointer;
      & > img {
        margin-right: 8px;
      }
      &:hover,
      &.active {
        font-weight: 500;
        background: #dce5f3;
      }
    }
    .el-divider--horizontal {
      margin: 0 !important;
      width: unset;
    }
  }
</style>
