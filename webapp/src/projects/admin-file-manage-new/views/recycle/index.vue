<template>
    <contentWrapper page-title="回收站" :noBtns2="true" :dataLength="dataLength" :tabData="tabData" ref="contentRef">
      <template #default="{ activeTab }">
        <div v-if="recycleList[activeTab]?.length == 0" class="empty-content">
          <img src="/@/assets/images/list-empty.png" />
          <div class="line-height-14px mt-16px">空空如也!</div>
        </div>
        <component
         v-else 
         :is="components[systemStore.showData]" 
         :data="recycleList[activeTab]"
          @selectChange="selectChange"
          @resumeFile="resumeFile"
          @deleteFile="deleteFile"
          ref="listRef"
          />
      </template>
      <template #right_btn>
        <div class="right-btn flex items-center cursor-pointer" >
          <!-- <span class="mr-10px">已选{{selection}}项</span> -->
          <span class="color-[#0066FF] mr-10px" @click="clearSelect" v-if="selection.length>0">取消选择</span>
          <kui-button-group class="mr-10px" :btns="btns3" merge v-if="selection.length>0"></kui-button-group>
          <span class="color-red mr-10px" v-if="hasFile" @click="emptyBin">清空回收站</span>
        </div>
      </template> 
    </contentWrapper>
    <kui-dialog v-model="resumeDialog"  :btns="btns">
      <kui-tree   @node-click="nodeClick" :data="folderList"   node-key="uuid" ref="folderTreeRef"   :render-content="handleRenderContent">
      </kui-tree>
    </kui-dialog>
</template>
<script lang="ts" setup>
  import contentWrapper from "/@/projects/admin-file-manage-new/layouts/contentWrapper.vue";
  import { ref, onMounted, getCurrentInstance, inject, computed } from "vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import { useSystemStore } from "/@/store/system";
  import {  ElMessageBox } from 'element-plus'
  const { $http ,$message} = getCurrentInstance()?.proxy as any;
  const { getRecycleList } = ApiList;
  const systemStore = useSystemStore();
  const resumeDialog = ref(false)
  const recycleList = ref({});
  const listRef = ref();
  const hasFile = ref(true);
  const components = {
    list: defineAsyncComponent(() => import("./list.vue")),
    icon: defineAsyncComponent(() => import("./icon.vue")),
  };
  const btns3 = [
  { text: '全部恢复', type: 'plain',rectangle:true,click:resumeFileMulti},
  { text: '彻底删除', type: 'plain',rectangle:true,click:deleteMulti },
  ]
  const btns =[
    {text: '取消',key:"cancel",click:()=>{resumeDialog.value = false;clearResume()} },
    {text: '恢复',key:"ok" ,click:resumeDialogCallback}
  ]
  const selection = ref([]);
  const resumeToFolderList = ref([]);
  const contentRef = ref();
  const currentNode = ref({});
  const activeTab = inject("activeTab");
  const currentSpace = computed(() => systemStore.currentSpace);
  const folderList = computed(() => {
    let list = [];
    const { spaceType, projectInfoList } = currentSpace.value;
    // 个人空间
    if (spaceType == "0") {
      if(projectInfoList && projectInfoList[0]){
        list = projectInfoList[0].folderInfoList;
      }
    } else {
      if(projectInfoList && projectInfoList.length>0){
        list = projectInfoList.map((item) => ({
          ...item,
          children: item.folderInfoList,
          isItem: true, // 标记是否为项目
        }));
      }
    }
    return list;
  });
  const tabData = computed(()=>{
    const data = systemStore.currentSpace.spaceType == "0" ? [
    {
      label: "文件夹",
    },
    {
      label: "文件",
    },
  ]:[
    {
      label: "项目",
    },
    {
      label: "文件夹",
    },
    {
      label: "文件",
    }
  ]
  return data;
  })
  const dataLength = ref({})
  const nodeClick =(data,node)=>{
    currentNode.value = node;
  }
const clearSelect = () =>{
  listRef.value.clearSelect()
  selectChange([]);
}
  const selectChange = (data) =>{
      selection.value = data;
      systemStore.selectionList = data;
    }
  provide("selectChange",selectChange)
  const queryBinFiles = async () => {
    const spaceCode = systemStore.currentSpace.spaceCode;
    const { data } = await $http.post(getRecycleList, {
      spaceCode: spaceCode,
    });
    hasFile.value = data.length> 0? true:false;
    fenLeiData(data);
  };
  provide("queryBinFiles",queryBinFiles)
  watch(
    () =>systemStore.currentSpace.spaceCode,
    (val)=>{
      val && queryBinFiles();
    },
    {immediate:true}
  )
  const fenLeiData  = (data) =>{
    const spaceType = systemStore.currentSpace.spaceType;
    if(spaceType=="0"){
      // 个人空间
      const folderPersonList = data.filter(item=>{return item.itemType == '0'}) 
      const filePersonList = data.filter(item=>{return item.itemType == '1'}) 
      recycleList.value ={
        "0":folderPersonList,
        "1":filePersonList
      }
      dataLength.value = {
        "0":folderPersonList.length,
        "1":filePersonList.length
      }
    }
    else {
      // 团队空间
      const folderList = data.filter(item=>{return item.itemType == '0'}) 
      const fileList = data.filter(item=>{return item.itemType == '1'}) 
      const projectList = data.filter(item=>{return item.itemType == '2'}) 
      recycleList.value ={
        "0":projectList,
        "1":folderList,
        "2":fileList,
      }
      dataLength.value = {
        "0":projectList.length,
        "1":folderList.length,
        "2":fileList.length
      }
    }
  }
  function deleteMulti () {
    deleteFile(selection.value)
  }
  function resumeFileMulti () {
    resumeFile(selection.value)
  }
  function resumeFile (row,resumeToFolderCode) {
    $http.post(ApiList.resumeRecycle,{
        binItemList:row,
        spaceCode:row[0]?.spaceCode,
        resumeToFolderCode:resumeToFolderCode
      }).then(res=>{
        const data = res.data.data;
        let msg = "";
        let resumeToFolderList1 =[];
        if(data && data.length>0){
          data.map(item=>{
            if(item.code=="--89760"){
              resumeToFolderList1.push(item);
            }
            else{
              msg = msg + item.itemCode +"-" + item.reason+";"
            }
          })
          if(msg!=""){
            $message.error(msg)
          }
          if(resumeToFolderList1.length>0){
            $message.info("恢复文件父级目录不存在，需重新选择父级目录")
            resumeToFolderList.value = resumeToFolderList1;
            resumeDialog.value = true;
          }
        }
        else {
          $message.success("恢复成功！")
          queryBinFiles()
        }
      })
  }
  function emptyBin(){
    const spaceCode = systemStore.currentSpace.spaceCode;
    ElMessageBox.confirm(
    '回收站所有的项将删除，且不可恢复，是否继续操作？',
    '彻底删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      $http.post(ApiList.emptyRecycle,{
        spaceCode:spaceCode
      }).then(()=>{
        $message.success("清空回收站成功！")
        queryBinFiles()
      })
    })
    .catch(() => {
    })
  }
  
  function deleteFile (row){
    ElMessageBox.confirm(
    '选中的内容将删除，且不可恢复，是否继续操作？',
    '彻底删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      $http.post(ApiList.deleteRecycle,{
        binItemList:row,
        spaceCode:row[0]?.spaceCode
      }).then(()=>{
        $message.success("删除成功！")
        queryBinFiles()
      })
    })
    .catch(() => {
    })
  }
  function clearResume (){
    currentNode.value = {};
    resumeToFolderList.value =[];
  }
  function resumeDialogCallback(){
    const {data} = currentNode.value;
    if(data.folderCode){
      resumeFile(resumeToFolderList.value,data.folderCode)
      clearResume();
    } else {
      $message.error("请选择一个节点！")
    }
  }
  const getImageUrl = (node) => {
    const { data, expanded } = node;
    return new URL(
      `../../../../assets/icons/${
        data.isItem ? "project" : expanded ? "folder_open" : "folder_close"
      }.svg`,
      import.meta.url,
    ).href;
  };
    // 自定义树节点渲染内容
    function handleRenderContent(h, { node, data, store }) {
    return h("div", { class: "flex items-center" }, [
       h("div", { 
            class: "flex items-center",
         },[
          h('img',{src:getImageUrl(node),class:"mr-9px"})
         ],
         [
          h(resolveComponent("kui-p"), {
            ellipsis:{
                  rows: 1,
                  showTooltip: true,
                },
          },node.data?.isItem ? node.data.projectName : node.data.folderName),
         ],
        ),
    ]);
  }
  onMounted(() => {
    // getData();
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
