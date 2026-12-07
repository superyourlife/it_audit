<!-- 左侧 项目文件列表 -->
<template>
  <div class="items-folder-wrapper">
    <div :class="[actived?'list-item_actived':'','list-item']" @click="handleItemClick" v-click-outside= "onClickOutside">
      <!-- 个人空间 -->
      <div v-if="currentSpace.spaceType == '0'" class="list-item_title">
        <div class="user">
          <img src="/@/assets/images/person.png" width="14" />
        </div>
        {{ currentSpace.spaceName }}
      </div>
      <!-- 团队空间 -->
      <div v-else class="list-item_title">
        <div :style="{ background: `var(--space-color-${currentSpace.colorIndex})` }">{{
          currentSpace.spaceName?.substring(0, 1)
        }}</div>
        {{ currentSpace.spaceName }}
      </div>
      <kui-button-group class="list-item_btn" :btns="btns" />
    </div>
    <div v-show="arrowVisible">
      <kui-tree  
      ref="folderTreeRef" 
      :data="folderList" 
      :expand-on-click-node="false"
      class="folder-tree" 
      :style="{maxHeight:treeHeight,width:'239px'}" 
      node-key="uuid"
       @node-click="nodeClick" >
        <template #default="{ node }">
          <div class="flex items-center">
            <img class="mr-9px" :src="getImage(node)" />
            <kui-p
              :ellipsis="{
                rows: 1,
                showTooltip: true,
              }"
            >
              {{ node.data?.isItem ? node.data.projectName : node.data.folderName }}
            </kui-p>
            <MorePanel  class="ml-9px morePanel" :btns="filterBtn(node.data)" :data="node.data" />
          </div>
        </template>
      </kui-tree>
    </div>
    <!-- 创建项目弹窗 v-if="node?.isCurrent"-->
    <createItem ref="createItemRef" @refreshTeam="refreshTeam" />
    <kui-dialog v-model="createFolderVisible" class="w-[440px] h-[204px]" title="新建文件夹" :ok-callback="createFolder" :cancel-callback="cancelCreateFolder">
      <kui-input v-model="newFolderName" placeholder="请输入名称" class="ml-50px mt-30px"></kui-input>
    </kui-dialog>
    <kui-dialog v-model="renameVisible"  class="w-[440px] h-[204px]" title="修改名称" :ok-callback="renameFolder" :cancel-callback="cancelRenameFolder">
      <kui-input v-model="newRename" placeholder="请输入名称"  class="ml-50px mt-30px"></kui-input>
    </kui-dialog>
  </div>
</template>
<script lang="ts" setup>
 import MorePanel from "/@/projects/admin-file-manage-new/components/MorePanel.tsx"
  import {
    Plus,
    Setting,
    ArrowUp,
    ArrowDown,
    Share,
    Edit,
    Copy,
    Star,
    Delete,
    Move,
  } from "@szkingdom.koca/icons-vue";
  import { useRouter } from "vue-router";
  import { createItem } from "./index.ts";
  import { useSystemStore } from "/@/store/system.ts";
  import { ClickOutside as vClickOutside,ElMessageBox } from 'element-plus'
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import { computed,getCurrentInstance,inject,nextTick,onMounted,toRaw } from "vue";
  const emit = defineEmits([ "refreshTeam","treeNode","setListData","copyTo","moveTo"]);
  const { $http ,$message} = getCurrentInstance()?.proxy as any;
  const systemStore = useSystemStore();
  const treeHeight = ref("0px");
  const router = useRouter();
  // const currentTreeNode = ref({}) //点击目前的树节点
  const currentSpace = computed(() => systemStore.currentSpace);
  const createFolderVisible = ref(false)
  const renameVisible = ref(false)
  const actived = ref(false)
  const arrowVisible = ref(true)
  const currentNode = ref({});
  const folderTreeRef = ref();
  const newFolderName  = ref("")
  const refreshTree = inject("refreshTree")
  const setNodeClickType = inject("setNodeClickType")
  const newRename  = ref("")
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

  const getImage = (node) => {
    const { data, expanded } = node;
    return new URL(
      `../../../../assets/icons/${
        data.isItem ? "project" : expanded ? "folder_open" : "folder_close"
      }.svg`,
      import.meta.url,
    ).href;
  };

  const btns = computed(() => [
    {
      type: "text",
      icon: Plus,
      tip:currentSpace.value.spaceType == "1"?"创建项目":"新建文件夹",
      click: () => handleAddItem(),
    },
    {
      type: "text",
      icon: Setting,
      tip:"团队设置",
      visible: currentSpace.value.spaceType == "1",
      disabled:true,
      click: () => {
        router.push({
          name: "SetInfo",
        });
      },
    },
    {
      type: "text",
      icon: ArrowUp,
      tip:"收起",
      visible:arrowVisible.value,
      click:()=>{
        arrowVisible.value = false
      }
    },
    {
      type: "text",
      icon: ArrowDown,
      tip:"展开",
      visible: !arrowVisible.value,
      click:()=>{
        arrowVisible.value = true
      }
    },
  ]);
  const moreBtnsForItem = [
    {
      text: "新建子文件夹",
      icon: Plus,
      click: (data) => {
        addFolder()
      },
    },
    {
      text: "重命名",
      icon: Edit,
      click:(data)=>{
        rename(data)
      }
    },
    {
      text: "删除",
      type: "danger",
      icon: Delete,
      click:(data) =>{
        const row = data.folderCode?[data.folderCode]:[];
        const projectCode = data.projectCode;
        deleteFile(row,projectCode,data.isItem,data)
      }
    },
  ];
  const moreBtns = [
    {
      text: "新建子文件夹",
      icon: Plus,
      click: (data) => {
        addFolder()
      },
    },
    {
      text: "分享",
      icon: Share,
    },
    {
      text: "重命名",
      icon: Edit,
      click:(data)=>{
        rename(data)
      }
    },
    {
      text: "复制文件夹到",
      icon: Copy,
      click:(data)=>{
        copyTo(data)
      }
    },
    {
      text: "移动文件夹到",
      icon: Move,
      click:(data)=>{
        moveTo(data)
      }
    },
    {
      text: "收藏",
      icon: Star,
    },
    {
      text: "删除",
      type: "danger",
      icon: Delete,
      click:(data) =>{
        const row = data.folderCode?[data.folderCode]:[];
        const projectCode = data.projectCode;
        deleteFile(row,projectCode,data.isItem,data)
      }
    },
  ];
  const onClickOutside =()=>{
    actived.value = false;
  }
  const nodeClick =(data,node)=>{
    // 如果当前不是在路由内，需先跳转
    //   if(data.isItem){
    //     setNodeClickType("item")
    //   }else {
    //     setNodeClickType("folder")
    //   }
    const name = currentSpace.value.spaceType == "0" ? "personal" : "team";
    if(systemStore.currentComponent!=name){
      systemStore.currentComponent =name;
    }
    setTimeout(() => {   
      if(!node.expanded){
          nextTick(()=>{
            node.expanded = true;
          })
        }
      emit("treeNode",node);
    }, 200);
  }
  const filterBtn = (data) =>{
    const res = data?.isItem?moreBtnsForItem:moreBtns
    return res;
  }
  const setCurrentKey = (uuid) =>{
    folderTreeRef.value.setCurrentKey(uuid)
    const currentNode = folderTreeRef.value.getNode(uuid);
    !currentNode.expanded && folderTreeRef.value.expandNode(currentNode)
    nodeClick("",currentNode)
  }
  const createItemRef = ref();
  const handleAddItem = () => {
    if(currentSpace.value.spaceType == "0"){
      addFolder();
    }
    else{
      createItemRef.value.open(currentSpace.value);
    }
  };
  const cancelCreateFolder = () =>{
    createFolderVisible.value = false;
    newFolderName.value = ""
  }
  const cancelRenameFolder = () =>{
    renameVisible.value = false;
    newRename.value = ""
  }
  const  copyTo = (data) =>{
    emit("copyTo",[toRaw(data)])
  }
  const  moveTo = (data) =>{
    emit("moveTo",[toRaw(data)])
  }
  const addFolder=(data)=>{
    const spaceType = currentSpace.value.spaceType;
    const nodeData = folderTreeRef.value.getCurrentNode();
    currentNode.value = data || nodeData;
    if(!currentNode.value && spaceType!="0"){
      $message.warning("请选择父项目和父文件夹！")
      return;
    }
    createFolderVisible.value = true;
  }
  const rename = (data) =>{
    const nodeData = folderTreeRef.value.getCurrentNode();
    currentNode.value = data || nodeData;
    newRename.value = data.isItem?data.projectName:data.folderName
    renameVisible.value = true;
  }
  const createFolder = async () =>{
    const nodeData = currentNode.value;
    if(newFolderName.value!=""){
       const {data} = await $http.post(ApiList.createFolder,{
        folderName:newFolderName.value,
        parentFolderCode:currentSpace.value.spaceType=='0'?nodeData?.folderCode:nodeData.folderCode,
        projectCode:currentSpace.value.spaceType=='0'?null:nodeData.projectCode,
        spaceCode:currentSpace.value.spaceCode,
      })
      cancelCreateFolder();
      $message.success("新建文件夹成功")
      refreshTree(nodeData,false,false);
    }else {
      $message.error("内容不能为空！")
    }
  }
  const renameFolder= async () =>{
    const nodeData = currentNode.value;
    if(newRename.value!=""){
       const {data} = await $http.post(nodeData.isItem?ApiList.updateProject:ApiList.renameFolder,nodeData.isItem?
       {
        projectCode:nodeData.projectCode,
        projectName:newRename.value,
       }
       :
       {
        folderNewName:newRename.value,
        folderCode:nodeData.folderCode
      })
      cancelRenameFolder();
      $message.success("重命名成功")
      // emit("refreshTree",nodeData);
      refreshTree(nodeData)
    }else {
      $message.error("内容不能为空！")
    }
  }
  const handleItemClick = () => {
    actived.value = true;
    const name = currentSpace.value.spaceType == "0" ? "personal" : "team";
    if(name=="personal"){
      // 个人空间需要手动点击我的项目
      setNodeClickType("folder")
      const {projectInfoList } = currentSpace.value;
      const node = projectInfoList[0];
      folderTreeRef.value.setCurrentKey(null)
      systemStore.currentComponent = name;
      emit("treeNode",{data:node});
      return;
    }
    setNodeClickType("item")
    folderTreeRef.value.setCurrentKey(null)
    systemStore.currentComponent = name;
    setTimeout(() => {
      emit("setListData","isItem")
    }, 200)
  };
  const deleteFile =  (data,projectCode,isItem,nodeData) =>{
    ElMessageBox.confirm(
    '确认删除,删除后可从回收站恢复。',
    '删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async ()=>{
    await $http.post(isItem?ApiList.recycleProject:ApiList.recyclerFolder,isItem?
    {
     spaceCode:currentSpace.value.spaceCode,
     projectCodeList:[projectCode],
    }:{
     folderCodeList:data.length>0?data:[],
     projectCode:projectCode,
     spaceCode:currentSpace.value.spaceCode,
    })
    isItem?refreshTeam("defauleClickSpace"):refreshTree(nodeData,false,true);
    $message({
          message: h('div', null, [
          h('span', null, '已删除,可在回收站还原'),
          h(resolveComponent('kui-button'),{
            size:"small",
            type:"text",
            class:"ml-10 color-[#0066FF] cursor-pointer",
            onClick:()=>{
              // router.push({name:"recycle"})
              systemStore.currentComponent = "recycle";
            }
          },"查看")
          ]),
          type: "success",
          duration: 2000,
        })
  })
  }
  const refreshTeam = (defauleClickSpace) =>{
    emit("refreshTeam",defauleClickSpace);
  }
  const getCurrentNode = () =>{
    return folderTreeRef.value.getCurrentNode();
  }
  onMounted(()=>{
      const node = document.querySelector("#side_wrapper");
      let a = 0;
      if(node){
        a = node.clientHeight - 400; 
      }
      treeHeight.value  = a+"px";
    })
  defineExpose({
    addFolder,
    setCurrentKey,
    handleAddItem,
    handleItemClick,
    getCurrentNode,
  })
</script>
<style lang="scss" scoped>
  .items-folder-wrapper {
    padding: 9px 0px;
    .list-item:hover{
      background-color:#DCE8FE;
    }
    .list-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      line-height: 14px;
      width: 100%;
      padding: 6px 6px;
      border-radius: 5px;
      margin:6px 0;
      cursor: pointer;
      &_actived{
        background-color:#DCE5F3 ;
      }
      &_title {
        display: flex;
        align-items: center;
        color: rgba(0, 0, 0, 0.8);
        > div {
          &.user {
            background: #5ebef6;
          }
          width: 20px;
          height: 20px;
          display: flex;
          justify-content: center;
          align-items: center;
          margin-right: 5px;
          text-align: center;
          line-height: 20px;
          border-radius: 50%;
          font-size: 12px;
          color: #ffffff;
        }
      }
      &_btn {
        :deep(.el-button) {
          width: 24px;
          height: 24px;
          padding: 5px;
          border-radius: 3px;
          .el-icon {
            color: rgba(0, 0, 0, 0.6);
          }
          &:hover {
            background: var(--kui-color-secondary-l2) !important;
          }
          &:focus {
            background: var(--kui-color-secondary-l3) !important;
          }
        }
      }
    }
    .kui-tree {
      background: transparent;
      .el-tree-node {
        .kui-typography {
          flex-grow: 1;
        }
      }
    }
    .folder-tree{
      overflow-y: auto;
    }
    :deep(.el-tree--highlight-current) {
      .is-current>.el-tree-node__content{
        background-color:#DCE5F3 ;
      }
    }
    :deep(.el-tree-node__content:hover){
      background-color:#DCE8FE;
      .morePanel{
        visibility: visible;
      }
    }
    .list-item_btn{
      :deep(.el-button+.el-button){
      margin-left:0px;
    }
    }
  :deep(.el-tree-node__content){
    height:36px;
    .morePanel{
      visibility: hidden;
    }
  }
  }
</style>
