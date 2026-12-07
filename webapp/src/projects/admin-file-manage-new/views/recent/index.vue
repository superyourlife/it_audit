<template>
  <contentWrapper ref="contentRef" page-title="最近使用" :dataLength="dataLength" :tabData="tabData" >
    <template #default="{ activeTab }">
      <div v-if="recentFiles[activeTab]?.length == 0" class="empty-content">
        <img src="/@/assets/images/list-empty.png" />
        <div class="line-height-14px mt-16px">空空如也！</div>
      </div>
      <component
       v-else 
       ref="listRef"
       :is="components[systemStore.showData]"
       :data="recentFiles[activeTab]"
       @deleteFile="deleteFile"
       @selectChange="selectChange"
       @renameFolder="renameFolder"
       @downLoad="downLoad"
       @collect="collect"
       @copyTo="copyTo"
       @moveTo="moveTo"
       @preview="preview"
       @editFile="editFile"
       @shareTo="shareTo"
       />
    </template>
    <template #right_btn>
      <div class="right-btn flex items-center cursor-pointer" v-if="selection.length>0">
        <!-- <span class="mr-10px">已选{{selection}}项</span> -->
        <span class="color-[#0066FF] mr-10px" @click="clearSelect">取消选择</span>
        <kui-button-group class="mr-10px" :btns="btns3" merge></kui-button-group>
      </div>
    </template>  
  </contentWrapper>
</template>
<script lang="ts" setup>
  import contentWrapper from "/@/projects/admin-file-manage-new/layouts/contentWrapper.vue";
  import { ref, onMounted, getCurrentInstance, inject,provide } from "vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import {ElMessageBox} from "element-plus";
  import { useSystemStoreWithOut } from "/@/store/system";
  import { useRouter } from "vue-router";
  const router = useRouter();
  const systemStore = useSystemStoreWithOut();
  const { $http ,$message} = getCurrentInstance()?.proxy as any;
  const { getRecentlyFiles,removeRecentlyFile,updateFileName } = ApiList;
  const tabData = ref([
    {
      label: "全部文件",
    },
    {
      label: "个人文件",
    },
    {
      label: "团队文件",
    },
  ]);

  const selection = ref([]);
  const contentRef = ref();
  const listRef = ref();
  const activeTab = inject("activeTab");
  const recentFiles = ref({});
  const dataLength = ref({})
  const btns3 = [
  { text: '分享', type: 'plain',rectangle:true,click:shareToMulti},
  { text: '复制到', type: 'plain',rectangle:true,click:copyToMulti },
  { text: '移动到', type: 'plain' ,rectangle:true,click:moveToMulti},
  { text: '收藏到', type: 'plain' ,rectangle:true},
  { text: '下载', type: 'plain' ,rectangle:true,click:downLoadMulti},
  { text: '删除', type: 'danger',rectangle:true,click:deleteMulti},
  ]
  const selectChange = (data) =>{
    selection.value = data;
    systemStore.selectionList = data;
  }
  provide("selectChange",selectChange)
  const queryRecentFiles = async () => {
    const {
      data: {
        allRecentUsedFileList = [],
        otherSpaceRecentUsedFileList = [],
        personalRecentUsedFileList = [],
      },
    } = await $http.post(getRecentlyFiles, {});
    recentFiles.value = {
      "0": allRecentUsedFileList,
      "1": personalRecentUsedFileList,
      "2": otherSpaceRecentUsedFileList,
    }
    dataLength.value = {
      "0": allRecentUsedFileList.length,
      "1": personalRecentUsedFileList.length,
      "2": otherSpaceRecentUsedFileList.length,
    }
    selectChange([])
  };
  provide("queryRecentFiles",queryRecentFiles)
  const components = {
    list: defineAsyncComponent(() => import("./list.vue")),
    icon: defineAsyncComponent(() => import("./icon.vue")),
  };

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
    const fileCodes = row.map((item) => item.fileCode)
    $http.post(removeRecentlyFile,{
      fileCodes:fileCodes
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
      queryRecentFiles();
    })
  })
  }
  const clearSelect = () =>{
  listRef.value.clearSelect()
  selectChange([]);
}
  const renameFolder  = (row) =>{
    $http.post(`${updateFileName}`,{
      fileCode:row.fileCode,
      fileNewName:row.fileName,
      spaceCode:row.spaceCode,
      projectCode:row.projectCode
    }).then(()=>{
      $message.success("重命名成功！");
      queryRecentFiles();
    }).catch(()=>{
      $message.error("重命名失败！")
      queryRecentFiles();
    })
  }
  const downLoad =(row) =>{
    contentRef.value.downloadFile({
      ...row,
      fileSize:row.fileOriginSize,
      fileSizeShow:row.fileSize
    })
  }
  const preview =(row) =>{
    contentRef.value.previewFile(row)
  }
  const editFile =(row) =>{
    contentRef.value.editFile(row)
  }
  const copyTo  = (row) =>{
    // 复制
    contentRef.value.copyTo(row,true);
  }
  const moveTo  = (row) =>{
    // 移动
    contentRef.value.moveTo(row,true);
  }
  function shareToMulti(){}
  function moveToMulti(){ moveTo(selection.value)}
  function copyToMulti(){ copyTo(selection.value)}
  function downLoadMulti(){
    if(selection.value.length>0){
      selection.value.map(item=>{
        downLoad(item)
      })
    }
  }
  function deleteMulti(){deleteFile(selection.value)}
  onMounted(() => {
    queryRecentFiles();
  });
</script>
<style lang="scss" scoped>
  .empty-content {
    width: 100%;
    height: 100%;
    align-items: center;
    display: flex;
    justify-content: center;
    flex-direction: column;
  }
</style>
