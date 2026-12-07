<!-- 个人空间下的文件及文件夹列表 -->
<template>
  <contentWrapper   ref="contentRef" :page-title="pageTitle" :tabData="tabData">
    <template #default>
      <component 
      ref="listRef"
      keyWord="item"
      :is="components[systemStore.showData]"
      :data="listData"
      :nodeClickType="nodeClickType" 
      @selectChange="selectChange"
      @clickFolder="clickFolder"
      @renameFolder="renameFolder"
      @downLoad="downLoad"
       @collect="collect"
       @copyTo="copyTo"
       @moveTo="moveTo"
       @preview="preview"
       @shareTo="shareTo"
       @deleteFile="deleteFile"
        @editFile="editFile"
         />
    </template>
    <template #right_btn>
      <div class="right-btn flex items-center cursor-pointer" v-if="selection.length>0">
        <!-- <span class="mr-10px">已选{{selection}}项</span> -->
        <span class="color-[#0066FF] mr-10px" @click="clearSelect">取消选择</span>
        <kui-button v-if="nodeClickType=='folder'" type="text" color="red"  class="mr-5px" @click="deleteFileMulti">删除</kui-button>
      </div>
    </template>  
    <template #page-actions>
      <kui-button :icon="Export" @click="upload">上传文件</kui-button>
      <kui-button type="outline" @click="createNewFolder">新建文件夹</kui-button>
    </template>
  </contentWrapper>
</template>
<script lang="ts" setup>
  import contentWrapper from "/@/projects/admin-file-manage-new/layouts/contentWrapper.vue";
  import { useSystemStore } from "/@/store/system";
  import { ref, defineAsyncComponent,inject,getCurrentInstance } from "vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import {ElMessageBox} from "element-plus";
  import { Export } from "@szkingdom.koca/icons-vue";
  import { useRouter } from "vue-router";
  const router = useRouter();
  defineProps({
    nodeClickType:{
      type:String,
      default:()=> "folder"
    }
  });
  const emit = defineEmits(["clickFolder","createItem","refreshTeam"]);
  const addFolder = inject("addFolder")
  const refreshTree = inject("refreshTree")
  const getCurrentNode = inject("getCurrentNode")
  const listData = ref([]);
  const selection = ref([]);
  const listRef = ref();
  const contentRef = ref();
  const systemStore = useSystemStore();
  const { $http ,$message} = getCurrentInstance()?.proxy as any;
  const pageTitle = computed(() => {
    return systemStore.currentSpace.spaceName;
  });
  const tabData = [
    {
      label: "全部文件",
    },
    {
      label: "与人共享",
      disabled:true
    },
  ];

  const selectChange = (data) =>{
    selection.value = data;
    systemStore.selectionList = data;
  }
  provide("selectChange",selectChange)
  const components = {
    list: defineAsyncComponent(() => import("./list.vue")),
    icon: defineAsyncComponent(() => import("./icon.vue")),
  };
  const clearSelect = () =>{
  listRef.value.clearSelect()
  selectChange([]);
}
const renameFolder  = (row) =>{
  if(row.itemType=='1'){
    $http.post(ApiList.updateFileName,{
      fileCode:row.itemCode,
      fileNewName:row.itemName,
      spaceCode:systemStore.currentSpace.spaceCode,
      projectCode:row.projectCode
    }).then(()=>{
      $message.success("重命名成功！");
      refreshTree(row,"personal",true)
    }).catch(()=>{
      $message.error("重命名失败！")
      refreshTree(row,"personal",true)
    })
  }
  else {
    $http.post(ApiList.renameFolder,{
      folderCode:row.itemCode,
      folderNewName:row.itemName
    }).then(()=>{
      $message.success("重命名成功！");
      refreshTree(row,"personal",true)
    }).catch(()=>{
      $message.error("重命名失败！")
      refreshTree(row,"personal",true)
    })
  }
}
  const setListData = () =>{
    listData.value = systemStore.currentSpaceShowList;
  }
  const upload = () =>{
    const node = getCurrentNode();
    contentRef.value.uploadFile();
  }
  const clickFolder = (data,isPreViewItem,DoubleClick) =>{
    emit("clickFolder",data,isPreViewItem,DoubleClick)
  }
  const preview =(row) =>{
    contentRef.value.previewFile(row)
  }
  const editFile =(row) =>{
    contentRef.value.editFile(row)
  }
  const copyTo  = (row) =>{
    // 复制
    contentRef.value.copyTo(toRaw(row));
  }
  const downLoad =(row) =>{
    if(row.itemType=='1'){
      contentRef.value.downloadFile({
          ...row,
        fileCode:row.folderCode,
        fileSize:row.itemOriginSize,
        fileName:row.itemName,
        fileSizeShow:row.itemSize
      })
    }
    else {
      $message.info("只支持文件下载！")
    }
  }
  const moveTo  = (row) =>{
    // 移动
    contentRef.value.moveTo(toRaw(row));
  }
  const createNewFolder = ()=>{
    addFolder();
  }
  const fileOrFolder = (data) =>{
    let fileList = [];
    let folderList = [];
    if(data && data.length>0){
      folderList = data.filter(item => item.itemType==0)
      fileList  = data.filter(item => item.itemType==1)
      
    }
    return {fileList,folderList}
  };
  const deleteForFile = (fileList) =>{
    return new Promise((resolve,reject)=>{
      if(fileList && fileList.length>0){
        const fileCodes = fileList.map(item => item.itemCode)
        $http.post(ApiList.recycleFile,
          {
            fileCodes:fileCodes,
          }
        ).then(res=>{
          resolve(res)
        }).catch(err=>{
          reject(err)
        })
      }
      else {
        resolve({})
      }
    }) 
  }
 
  const deleteFolder = (folderList) =>{
    return new Promise((resolve,reject)=>{
      if(folderList && folderList.length>0){
        const folderCodeList = folderList.map(item => item.itemCode)
        $http.post(ApiList.recyclerFolder,
          {
            folderCodeList:folderCodeList,
            spaceCode:folderList[0]?.spaceCode,
            projectCode:folderList[0]?.projectCode,
          }
        ).then(res=>{
          resolve(res)
        }).catch(err=>{
          reject(err)
        })
      }
      else {
        resolve({})
      }
    }) 
  }
  const deleteFile = (row) =>{
    ElMessageBox.confirm(
    '确认删除,删除后可从回收站恢复。',
    '删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(()=>{
    const {fileList,folderList} = fileOrFolder(row);
    Promise.all([deleteForFile(fileList), deleteFolder(folderList)]).then(([res1, res2]) => {
        // 在这里处理两个请求的响应数据
        $message({
          message: h('div', null, [
          h('span', null, '已删除,可在回收站还原'),
          h(resolveComponent('kui-button'),{
            size:"small",
            type:"text",
            class:"ml-10 color-[#0066FF] cursor-pointer",
            onClick:()=>{
              // router.push({name:"recycle"})
              systemStore.currentComponent = "recycle"
            }
          },"查看")
          ]),
          type: "success",
          duration: 2000,
        })
        refreshTree(row[0],"personal",true) // 个人空间树节点没有我的项目，单独处理下
      }).catch(() => {
        // 处理错误
      })
  })
  }
  const deleteFileMulti = () =>{deleteFile(selection.value)}
  defineExpose({setListData,contentRef})
</script>
<style lang="scss" scoped></style>
