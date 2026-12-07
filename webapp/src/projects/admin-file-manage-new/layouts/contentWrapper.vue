<!-- 内容包裹容器 -->
<template>
  <div class="content-wrapper">
    <slot name="header" v-if="$slots?.header"></slot>
    <div class="page-header" v-else>
      <nav class="page-title">
        <div class="page-title_left">
          <div>
            {{ pageTitle }}
            <img src="/@/assets/images/circle-bg.png" />
          </div>
          <slot name="title-set"></slot>
        </div>
        <div class="page-title_right">
          <kui-badge is-dot>
            <kui-icon><Bell /> </kui-icon>
          </kui-badge>
        </div>
      </nav>
      <div class="page-actions">
        <div class="upload" v-show="false">
          <kui-chunk-upload ref="kuiChunkUpload" :chunk-upload-url="ApiList.chunkUpload"
            :chunk-upload-progress="ApiList.uploadProgress" @beforeHandleUpload="beforeHandleUpload"  />
        </div>
        <slot name="page-actions"></slot>
      </div>
      <main>
        <div class="file-header">
          <div class="file-header_left">
            <kui-tabs v-model="activeTab">
              <kui-tab-pane v-for="(tab, index) in tabData" :key="index" :disabled="tab.disabled">
                <template #label>
                  <span class="font-bold">{{ tab.label }}</span>
                  <span v-if="dataLength[index]" class="color-#00000052 ml-8px">
                    {{ dataLength[index] }}
                  </span>
                </template>
              </kui-tab-pane>
            </kui-tabs>
          </div>
          <div class="file-header_right">
            <slot name="right_btn"></slot>
            <ButtonGroupSwitch :btns="btns1" />
            <ButtonGroupSwitch v-if="!noBtns2" :btns="btns2" />
          </div>
        </div>
      </main>
    </div>
    <div class="page-content overflow-y-auto">
      <slot :activeTab="activeTab" ref="pageContent"></slot>
    </div>
    <taskPopover
      v-if="showPanel"
      @closePanel="closePanel"        
      @refresh="refresh" />
    <kui-chunk-download
      ref="kuiChunkDownload"
      :chunk-download-url="ApiList.chunkDownload"
      :constants="constants"
      :operateFileType="operateFileType"
      @beforeDownloadFile="beforeHandleUpload"
    />
    <CopyAndMoveDir
     ref="copyOrMoveRef"
      :type="operate"
       @copyMoveAction="copyMoveAction" />
      <!-- docx/excel/pdf文件预览 -->
    <!-- <kui-preview ref="previewRef" :data="previewData" /> -->
  </div>
</template>
<script lang="ts" setup>
  import { Bell } from "@szkingdom.koca/icons-vue";
  import ButtonGroupSwitch from  "/@/projects/admin-file-manage-new/components/ButtonGroupSwitch.tsx";
  // 保留原有模块初始化和样式副作用。
  import "../components/KuiChunkUpload.vue";
  import "../components/KuiChunkDownload.vue";
  import CopyAndMoveDir from "../components/CopyAndMoveDir.vue"
  import constants from "../components/constant";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import { useSystemStore } from "/@/store/system";
  import { taskPopover } from "./components/index.ts";
  import { computed, ref, inject,unref} from "vue";
  defineProps({
    pageTitle: {
      type: String,
      default: "",
    },
    hasUpLoad: {
      type: Boolean,
      default: false,
    },
    noBtns2: {
      type: Boolean,
      default: false,
    },
    tabData: {
      type: Array,
      default: () => [
        {
          label: "全部文件",
        },
        {
          label: "个人文件",
        },
        {
          label: "团队文件",
        },
      ],
    },
    dataLength:{
      type:Object,
      default:{
        "0":0,
        "1":0,
        "2":0,
      }
    }
  });
  const { $http ,$message} = getCurrentInstance()?.proxy as any;
  const kuiChunkUpload = ref();
  const kuiChunkDownload = ref();
  const refreshTree = inject("refreshTree")
  const previewRef  = ref(null);
  const operateFileType = ref("")
  const previewData = ref({
    src:"",
    type:""
  })
  const copyOrMoveRef  = ref();
  const operate  = ref("");
  const activeTab = ref("0");
  const selectChange = inject("selectChange")
  const queryRecentFiles = inject("queryRecentFiles")
  const showPanel  = ref(true)
  const systemStore = useSystemStore(); 
  const btns1 = computed(() => [
    {
      icon: "icon",
      active: systemStore.showData == "icon",
      click: () => {
        systemStore.showData = "icon";
      },
    },
    {
      icon: "list",
      active: systemStore.showData == "list",
      click: () => {
        systemStore.showData = "list";
      },
    },
  ]); 
  const btns2 = computed(() => [
    {
      icon: "info",
      active: systemStore.showFileInfo,
      click: () => {
        systemStore.showFileInfo = !systemStore.showFileInfo;
      },
    },
  ]);
  const currentSpace = computed(() => systemStore.currentSpace);
  watch(
      () => activeTab.value,
      () => {
        // 初始化selectRows
        selectChange([]);
      },
    );
  const closePanel = () => {
    systemStore.taskList = [];
    showPanel.value = false;
  };
  const refresh = (task,tabName) => {
    task.status = "";// 去除失败状态
    if(tabName=="0"){
      kuiChunkUpload.value.refresh(task) 
    }
    else  {
      kuiChunkDownload.value.refresh(task)
    }
  };
  const beforeHandleUpload = () =>{
    if(!showPanel.value){
      showPanel.value = true;
    }
  };
  const downloadFile = (data) =>{ 
    // 下载文件
    operateFileType.value = "DOWNLOAD";
    kuiChunkDownload.value.downloadFile(data)
  };
  const editFile =async (data) =>{
    const wpsFileType = wpsType(data.fileType);
    const fileId =  data.fileCode || data.itemCode
    const res  =  await $http.post(ApiList.editFile,{fileId,wpsFileType});
    const { origin, pathname } = location;
    const link  = encodeURIComponent(res.data.link);
    const url =   origin +pathname + `#/admin-file-manage-new/preview?link=${link}`;
    const   tempWin:any  = window.open("","_blank","scrollbars=yes,resizable=1,modal=false,alwaysRaised=yes");
    tempWin.location.href = url;
      // window.open(
      //   origin +
      //     pathname +
      //     `#/admin-file-manage-new/preview?link=${link}`,
      //   "_blank",
      //   "scrollbars=yes,resizable=1,modal=false,alwaysRaised=yes",
      // );
  }
  const previewFile =async (data) =>{
    // operateFileType.value = "PREVIEW";
    // previewData.value.type = data.fileType;
    // kuiChunkDownload.value.downloadFile(data)
    // wps文件预览和编辑
    const wpsFileType = wpsType(data.fileType);
    const fileId =  data.fileCode || data.itemCode
    const res  =  await $http.post(ApiList.preview,{fileId,wpsFileType});
    const link  = encodeURIComponent(res.data.link);
    const { origin, pathname } = location;
    const url =   origin +pathname + `#/admin-file-manage-new/preview?link=${link}`;
    const   tempWin:any  = window.open("","_blank","scrollbars=yes,resizable=1,modal=false,alwaysRaised=yes");
    tempWin.location.href = url;
      // window.open(
      //   origin +
      //     pathname +
      //     `#/admin-file-manage-new/preview?link=${link}`,
      //     "_blank",
      //     "scrollbars=yes,resizable=1,modal=false,alwaysRaised=yes",
      // );
  }
  const wpsType = (filetype) =>{
    switch (filetype) {
      case "doc":
          return "WORD";
      case "docx":
          return "WORD";
      case "txt":
          return "WORD";
      case "md":
          return "WORD";
        case "pdf":
          return "PDF";
        case "xls":
          return "EXCEL";
        case "ppt":
          return "PPT";
        case "pptx":
          return "PPT";
      default:
        return "OTHER"
    }
  }
       // docx,excel,pdf文件预览
  // const dealPreview = (blobs) => {
  //   previewData.value.src = blobs;
  //   previewRef.value.handleShow(true);
  // };
  // const handlePreview = (data) =>{
  //   dealPreview(data.blobs)
  // }
  const uploadFile = () =>{ 
    // 上传
    kuiChunkUpload.value.handleClick()
  };
  const fileOrFolder = (data,onlyFile) =>{
    let fileList = [];
    let folderList = [];
    if(data && data.length>0){
      if(onlyFile){
        fileList = data
      }
      else{
        folderList = data.filter(item => item.itemType==0 || (item.uuid && item.projectCode))
        fileList  = data.filter(item => item.itemType==1)
      }
    }
    return {fileList,folderList}
  };
  const copyTo = (data,onlyFile) =>{
    // 复制到
    operate.value = "copy"
    const {fileList,folderList} = fileOrFolder(data,onlyFile);
    copyOrMoveRef.value.setVisible(true,fileList,folderList);
  };
  const moveTo = (data,onlyFile) =>{
    // 移动到
    operate.value = "move"
    const {fileList,folderList} = fileOrFolder(data,onlyFile);
    copyOrMoveRef.value.setVisible(true,fileList,folderList);
  };
  const copyFile = (nodeData,fileList) =>{
    return new Promise((resolve,reject)=>{
      if(fileList && fileList.length>0){
        const fileCodes = fileList.map(item => item.itemCode||item.fileCode)
        $http.post(operate.value=="copy"?ApiList.copyFile:ApiList.moveFile,
          {
            fileCodes:fileCodes,
            targetFolderCode:nodeData.folderCode
          }
        ).then(res=>{
          resolve(res)
        }).catch(err=>{
          reject(err)
        })
      }
      else {
        resolve({
          data:{
            filedFiles:[]
          }
        })
      }
    })
  };
  const copyFolder = (nodeData,folderList) =>{
    return new Promise((resolve,reject)=>{
      if(folderList && folderList.length>0){
        const folderCodes = folderList.map(item => item.itemCode||item.folderCode)
        $http.post(operate.value=="copy"?ApiList.copyFolder:ApiList.moveFolder,
          {
            folderCodes:folderCodes,
            newParentFolderCode:nodeData.folderCode,
            // projectCode:nodeData.projectCode,
            // spaceCode:currentSpace.value.spaceCode
          }
        ).then(res=>{
          resolve(res)
        }).catch(err=>{
          reject(err)
        })
      }
      else {
        resolve({
          data:{
            filedFiles:[]
          }
        })
      }
    })
  };
  const copyMoveAction = (targetNode,operateFile) =>{
    const nodeData =  unref(targetNode).data;
    const {fileList,folderList} = operateFile;
      Promise.all([copyFile(nodeData,fileList), copyFolder(nodeData,folderList)]).then(([res1, res2]) => {
        // 在这里处理两个请求的响应数据
        copyMoveAfter(res1,res2,fileList,folderList)
      }).catch(() => {
        // 处理错误
      })
  }
  const copyMoveAfter  = (res1,res2,fileList,folderList) =>{
    let flag = false;
    let msg = ""
    if(res1.data.filedFiles && res1.data.filedFiles.length>0){
      flag = true;
      res1.data.filedFiles.map(item=>{
        msg=msg + item.message;
      })
    }
    if(res2.data.filedFiles && res2.data.filedFiles.length>0){
      flag = true;
      res2.data.filedFiles.map(item=>{
        msg = msg + item.message;
      })
    }
    if(flag){
      $message.error(msg)
    }
    else {
      const a = operate.value =="copy"?"复制成功！":"移动成功！";
      const row = fileList[0] || folderList[0];
      queryRecentFiles ? queryRecentFiles():refreshTree(row,false,true);
      $message.success(a)
    }
    copyOrMoveRef.value.setVisible(false,[],[])
  }
  defineExpose({
    activeTab,
    downloadFile,
    previewFile,
    editFile,
    copyTo,
    moveTo,
    uploadFile
  });
</script>
<style lang="scss" scoped>
  .content-wrapper {
    position: relative;
    display: flex;
    flex-direction: column;
    width: 100%;
    height: 100%;
    background: url("/@/assets/images/center-bg.png") no-repeat;
    background-position: bottom center;
    background-size: 100% auto;
    .page-header {
      padding: 16px 40px 0 40px;
      background: url("/@/assets/images/center-top-bg.png") no-repeat;
      background-position: bottom right;
      background-size: auto 100%;
      .page-title {
        display: flex;
        align-items: center;
        justify-content: space-between;
        &_left {
          position: relative;
          display: flex;
          align-items: center;
          padding: 12px 0;
          line-height: 20px;
          font-weight: 500;
          font-size: 20px;
          color: rgba(0, 0, 0, 0.94);
          & > div {
            position: relative;
            z-index: 1;
            img {
              position: absolute;
              width: 18px;
              height: 18px;
              top: 7px;
              right: -11px;
              z-index: -1;
            }
          }
        }
        &_right {
          :deep(.el-badge__content).is-dot {
            width: 5px;
            height: 5px;
            right: 2px;
          }
        }
      }
    }
    .page-actions {
      padding: 20px 0 12px 0;
    }
    .page-content {
      flex: 1;
    }
  }
  .file-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1px solid var(--kui-color-secondary-l2);
    .el-tabs.kui-tabs {
      :deep(.el-tabs__header) {
        .el-tabs__nav {
          .el-tabs__item {
            padding: 13px 28px;
            &.is-active {
              color: rgba(0, 0, 0, 0.8);
            }
            &:nth-child(2) {
              padding-left: 0;
            }
          }
        }
      }
    }
    &_right {
      display: flex;
    }
  }
  .empty-content {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    color: rgba(0, 0, 0, 0.32);
  }
</style>
