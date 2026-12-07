<!-- 团队空间下的项目列表 -->
<template>
  <contentWrapper :page-title="pageTitle" :tabData="tabData" :hasUpLoad="true" ref="contentRef">
    <template #default>
      <component 
      ref="listRef"
      :is="components[systemStore.showData]"
      :data="listData"
      :nodeClickType="nodeClickType" 
      @selectChange="selectChange"
      @clickFolder="clickFolder"
      @renameItem="renameItem"
      @deleteItem="deleteItem"
      @renameFolder="renameFolder"
      @downLoad="downLoad"
       @collect="collect"
       @copyTo="copyTo"
       @moveTo="moveTo"
       @shareTo="shareTo"
      @deleteFile="deleteFile"
      @preview="preview"
      @editFile="editFile"
         />
    </template>
    <template #title-set>
      <kui-icon class="ml-6px" :size="18" color="#677995">
        <Setting />
      </kui-icon>
    </template>
    <template #right_btn>
      <div class="right-btn flex items-center cursor-pointer" v-if="selection.length>0">
        <!-- <span class="mr-10px">已选{{selection}}项</span> -->
        <span class="color-[#0066FF] mr-10px" @click="clearSelect">取消选择</span>
        <kui-button v-if="nodeClickType=='item'" type="text" color="red"  class="mr-5px" @click="deleteItemMulti">删除</kui-button>
        <kui-button v-if="nodeClickType=='folder'" type="text" color="red"  class="mr-5px" @click="deleteFileMulti">删除</kui-button>
      </div>
      <kui-button :icon="Plus" class="mr-5px" @click="createItem">创建项目</kui-button>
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
  import { ref, defineAsyncComponent,inject,unref,getCurrentInstance } from "vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import {ElMessageBox } from "element-plus"
  import { Setting, Plus, Export } from "@szkingdom.koca/icons-vue";
  import { useRouter } from "vue-router";
  const router = useRouter();
  const props = defineProps({
    nodeClickType:{
      type:String,
      default:()=> "folder"
    }
  }) 
  const emit = defineEmits(["clickFolder","createItem"]);
  const addFolder = inject("addFolder")
  const refreshTree = inject("refreshTree")
  const getCurrentNode = inject("getCurrentNode")
  const listData = ref([]);
  const selection = ref([]);
  const listRef = ref();
  const contentRef = ref();
  const systemStore = useSystemStore();
  const { $http ,$message} = getCurrentInstance()?.proxy as any;
  const tabData = ref();
  const pageTitle = computed(() => {
    return systemStore.currentSpace.spaceName;
  });
  const obj = computed(()=>{
    const data = props.data;
    const nodeClickType = props.nodeClickType;
    return {nodeClickType,data}
  })
  watch(
    ()=>obj.value,
    (val)=>{
      if(val.nodeClickType == 'item'){
        tabData.value =  [{label: "所有项目"}];
      }
      else {
        tabData.value =  [{label:"全部文件"},{label:"我创建的",disabled:true},{label:"他人创建的",disabled:true},]
      }
    },
  )
  // const tabData  = computed(()=>{
  //   return unref(props.nodeClickType)== "item"? [{
  //     label: "所有项目",
  //   },]:[
  //     {
  //       label:"全部文件"
  //     },
  //     {
  //       label:"我创建的",
  //       disabled:true
  //     },
  //     {
  //       label:"他人创建的",
  //       disabled:true
  //     },
  //   ]

  // })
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
const createItem = () =>{
    emit("createItem")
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
      refreshTree(row)
    }).catch(()=>{
      $message.error("重命名失败！")
      refreshTree(row)
    })
  }
  else {
    $http.post(ApiList.renameFolder,{
      folderCode:row.itemCode,
      folderNewName:row.itemName
    }).then(()=>{
      $message.success("重命名成功！");
    }).catch(()=>{
      $message.error("重命名失败！")
    })
  }
}
  const renameItem = (row) =>{
    $http.post(ApiList.updateProject,{
      projectCode:row.projectCode,
      projectName:row.projectName,
    }).then(()=>{
      $message.success("重命名成功！");
      setListData()
    }).catch(()=>{
      $message.error("重命名失败！")
      setListData()
    })
  }
  const deleteItem =(row) =>{
    ElMessageBox.confirm(
    '确认删除,删除后可从回收站恢复。',
    '删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(()=>{
    const projectCodeList = row.map(item => item.projectCode)
    $http.post(ApiList.recycleProject,{
      spaceCode:systemStore.currentSpace.spaceCode,
      projectCodeList:projectCodeList,
    }).then(()=>{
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
      emit("refreshTeam",true)
    }).catch(()=>{
      emit("refreshTeam",true)
      $message.error("删除失败！")
    })
  })
  }

  const setListData = () =>{
    listData.value = unref(props.nodeClickType)=="item" ? systemStore.currentSpace.projectInfoList : systemStore.currentSpaceShowList;
  }
  const upload = () =>{
    const node = getCurrentNode();
    if(node){
      contentRef.value.uploadFile();
      return;
    }
    $message.info("请在文件夹里上传！")
  }
  const clickFolder = (data,isPreViewItem,DoubleClick) =>{
    emit("clickFolder",data,isPreViewItem,DoubleClick)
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
      folderList = data.filter(item => item?.itemType==0)
      fileList  = data.filter(item => item?.itemType==1)
      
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
  ).then(() => {    
    const {fileList,folderList} = fileOrFolder(row);
    Promise.all([deleteForFile(fileList), deleteFolder(folderList)]).then(([res1, res2]) => {
        // 在这里处理两个请求的响应数据
        // $message.success("删除成功！");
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
        refreshTree(row[0],false,true)
      }).catch(() => {
        // 处理错误
      })
  })
  }
  const preview =(row) =>{
    contentRef.value.previewFile(row)
  }
  const editFile =(row) =>{
    contentRef.value.editFile(row)
  }
  const deleteFileMulti = () =>{deleteFile(selection.value)}
  const deleteItemMulti = () =>{deleteItem(selection.value)}
  defineExpose({setListData,contentRef})
</script>
<style lang="scss" scoped></style>
