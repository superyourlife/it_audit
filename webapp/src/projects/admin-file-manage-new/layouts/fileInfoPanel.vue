<!-- 文件信息面板 -->
<template>
  <div class="file-info_wrapper">
    <div class="info-header">
      <div class="info-header_left">文件信息</div>
      <div class="info-header_right cursor-pointer"> <kui-icon :icon="Swap" disabled/> 工具箱 </div>
    </div>
    <div class="info-content mt-20px" v-if="JSON.stringify(infoData)!='{}'">
      <div class="content-image" v-if="infoData.itemType!=0">
        <div class="content-image-title flex items-center">
          <img class="w-25px h-25px bg-cover" :src="getImageUrl(infoData.fileType)"/>
          <span class="ml-10px text-14px flex-1 cursor-pointer truncate" :title="infoData.fileName">{{infoData.fileName}}</span>
        </div>
        <img :src="getImagePng('test')" class="w-250px h-180px bg-cover mt-10px" />
      </div>
      <div class="content-version mt-10px" v-if="infoData.itemType!=0">
        <div class="content-version-title">
          <span class="border-l-4px border-[#0066FF] pl-8px font-medium">历史版本</span>
          <!-- <span>全部</span> -->
        </div>
        <div class="content-version-title-content   mt-20px">
          <kui-timeline class="min-h-120px h-[20vh] overflow-y-auto">
            <kui-timeline-item
              v-for="(activity, index) in testData.timeLine"
              :key="index"
              color="#6f99d7"
            >
              <span class="color-[#6c7481] ml-10px">{{activity.user}}</span>
              <span class="text-black/80 ml-10px">{{activity.time}}</span>
              <span class="text-black/40 ml-10px">{{activity.action}}</span>
            </kui-timeline-item>
          </kui-timeline>
        </div>
      </div>
      <div class="content-more mt-10px">
        <div class="content-version-title">
          <span class="border-l-4px border-[#0066FF] pl-8px font-medium">{{infoData.itemType==0?"信息":"更多信息"}}</span>
        </div>
        <div class="mt-10px">
          <span class="content-more-title">最后修改</span>
          <span class="content-more-content">{{infoData.lastViewTime}}</span>
        </div>
        <div class="mt-10px">
          <span class="content-more-title">创建时间</span>
          <span class="content-more-content">{{infoData.createTime}}</span>
        </div>
        <div class="mt-10px">
          <span class="content-more-title">文件大小</span>
          <span class="content-more-content">{{infoData.fileSize}}</span>
        </div>
        <div class="mt-10px">
          <span class="content-more-title">文档类型</span>
          <span class="content-more-content">{{infoData.itemType==0?'文件夹':'文件'}}</span>
        </div>
        <div class="mt-10px">
          <span class="content-more-title">文档位置</span>
          <span class="content-more-content">{{infoData.filePath}}</span>
        </div>
      </div>
    </div>
    <div class="info-empty" v-else>
      <img src="/@/assets/images/empty.svg" />
      <div class="mt-16px">选择左侧单个文件/文件夹查看详情</div>
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { Swap } from "@szkingdom.koca/icons-vue";
  import {getImageUrl} from "/@/projects/admin-file-manage-new/utils";
  import {computed} from "vue";
  import { getImagePng } from "/@/projects/admin-file-manage-new/utils";
  import { useSystemStoreWithOut } from "/@/store/system";
  const systemStore = useSystemStoreWithOut();
  const infoData = computed(()=>{
    const list  = systemStore.clickRowContent
    return {
      ...list,
      lastViewTime:list.lastViewTime?list.lastViewTime:list.updateTime,
      fileSize:list.fileSize?list.fileSize:list.itemSize,
      fileName:list.itemName?list.itemName:list.fileName,
    }
  })
  const testData = {
      "createTime": "2024-07-10",
      "creator": "",
      "updateTime": "9999",
      "itemId": "0000000013",
      "updater": "",
      "userCode": "9999",
      "fileCode": "0000000070",
      "spaceCode": "0000000058",
      "projectCode": "",
      "folderCode": "0000000128",
      "lastViewTime": "2024-07-10 16:41:49",
      "filePath": "/我的空间/我的项目",
      "fileName": "2.pdf",
      "fileSize": "3104",
      "viewTimes": 7,
      "fileType": "pdf",
        timeLine: [
                {
                  user: '张三',
                  time: '2018-04-15',
                  action:"更新"
                },
                {
                  user: '张三三',
                  time: '2018-04-14',
                  action:"更新"
                },
                {
                  user: '张三一',
                  time: '2018-04-13',
                  action:"更新"
                },
                {
                  user: '张三二',
                  time: '2018-04-12',
                  action:"更新"
                },
                {
                  user: '张三六',
                  time: '2018-04-11',
                  action:"创建"
                },
              ]
    }
</script>
<style lang="scss" scoped>
  .file-info_wrapper {
    width: 300px;
    display: flex;
    flex-direction: column;
    padding: 20px;
    margin: 0 !important;
    background: linear-gradient(180deg, #eaf2fe 2%, rgba(234, 242, 254, 0) 72%) no-repeat;
    background-size: auto 219px;
    border-left: 1px solid var(--kui-color-secondary-l2);
    .info-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      &_left {
        font-weight: bold;
        font-size: 16px;
        color: rgba(0, 0, 0, 0.8);
      }
      &_right {
        display: flex;
        align-items: center;
        color: rgba(0, 0, 0, 0.6);
        .el-icon {
          width: 24px;
          height: 24px;
          margin-right: 4px;
          color: var(--kui-color-primary-l10);
          background: linear-gradient(180deg, #eaecf1, #ffffff);
          border: 1px solid #ffffff;
          border-radius: 50%;
          box-shadow: 0px 0px 4px 0px #d5dae2;
        }
      }
    }
    .info-empty {
      flex-grow: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      font-size: 13px;
      line-height: 13px;
      color: rgba(0, 0, 0, 0.32);
    }
  }
  .content-version-title{
    font-size: 14px;
    font-family: PingFang SC, PingFang SC-Medium;
  }
  .content-more-title{
    font-size: 14px;
    font-family: PingFang SC, PingFang SC-Regular;
    font-weight: Regular;
    color: #6c7481;
  }
  .content-more-content {
    font-size: 14px;
    font-family: PingFang SC, PingFang SC-Regular;
    font-weight: Regular;
    text-align: left;
    color: rgba(0,0,0,0.80);
    margin-left:20px;
    word-wrap: break-word;
  }
</style>
