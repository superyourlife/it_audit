<template>
  <kui-layout is-block :drag="false" aside-width="280" class="file-manage_wrapper">
    <template #aside>
      <sideMenu 
        ref="sideMenuRef"
        @treeNode="treeNode"
        @setListData="setListData"
        @moveTo="moveTo"
        @copyTo="copyTo"
      />
    </template>
    <template #default>
      <kui-layout-field content-direction="column">
        <kui-layout-field is-block>
            <component
              ref="componentRef"
              :is="tab[currentComponent]"
              :nodeClickType="nodeClickType"
              @clickFolder="clickFolder"
              @refreshTeam="refreshTeam"
              @createItem="createItem"
            />
        </kui-layout-field>
        <kui-layout-field is-block v-show="systemStore.showFileInfo">
          <fileInfoPanel />
        </kui-layout-field>
      </kui-layout-field>
    </template>
  </kui-layout>
</template>
<script lang="ts" setup>
  import sideMenu from "./sideMenu.vue";
  import fileInfoPanel from "./fileInfoPanel.vue";
  import { useSystemStore } from "/@/store/system";
  import { ref, provide,getCurrentInstance,nextTick,computed } from "vue";
  import recent from "/@/projects/admin-file-manage-new/views/recent/index.vue";
  import share from "/@/projects/admin-file-manage-new/views/share/index.vue";
  import favor from "/@/projects/admin-file-manage-new/views/favor/index.vue";
  import team from "/@/projects/admin-file-manage-new/views/team/index.vue";
  import personal from "/@/projects/admin-file-manage-new/views/personal/index.vue";
  import recycle from "/@/projects/admin-file-manage-new/views/recycle/index.vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  const { $http} = getCurrentInstance()?.proxy as any;
  const sideMenuRef = ref();
  const systemStore = useSystemStore();
  const  nodeClickType = ref("item");
  const componentRef = ref();
  const addFolder= (data) => {
    sideMenuRef.value.folderRef.addFolder(data);
  };
  const tab={
    recent,
    share,
    favor,
    team,
    personal,
    recycle,
  }
  const currentComponent  = computed(()=>{
    return systemStore.currentComponent;
  });
  provide("addFolder", addFolder)

  const getFolderItemInfo = (node) =>{
    $http.post(ApiList.getFolderItemInfo,{
      spaceType:systemStore.currentSpace.spaceType,
      spaceCode:systemStore.currentSpace.spaceCode,
      folderCode:node.data.folderCode,
      projectCode:node.data.projectCode,
    }).then(res=>{
      systemStore.currentSpaceShowList = dealFolderItem(res.data.folderItemInfoList,res.data);
      componentRef.value.setListData()
    })
  }
  function dealFolderItem(data,result){
    if(data && data.length>0){
      data.map(item=>{
        item.projectCode = result.projectCode;
        item.spaceCode = result.spaceCode;
        item.folderCode = item.itemCode;
      })
    }
    return data;
  }
  const refreshTeam = (defauleClickSpace)=>{
    // 刷新左侧树
    sideMenuRef.value.refreshTeam(defauleClickSpace);
  }
  const refreshTree = (row,defauleClickSpace,isParentNode=false) =>{
    console.log(row,"row-手动点击树-refreshTree",defauleClickSpace)
    // 手动点击树节点
    sideMenuRef.value.refreshTeam(defauleClickSpace,row,isParentNode);
  }
  provide("refreshTree",refreshTree)
  const treeNode = (node) =>{
    nodeClickType.value = node.isItem? "item" : "folder";
    getFolderItemInfo(node)
  }
  function doTree (data,doubleClick){
    //双击和添加子文件的处理一致
    let uuid = ""
    let arr = [];
    const projectInfoLists = systemStore.currentSpace.projectInfoList;
    projectInfoLists.forEach(item=>{
      // 个人项目不需要添加自身
      const spaceType = systemStore.currentSpace.spaceType;
      spaceType!="0" && arr.push(item)// 将自己本身添加进去
      arr = arr.concat(item.folderInfoList) // 将子节点添加进去
    });
    const dofolder = (tree)=>{
      tree.forEach(treeNode=>{
        if(doubleClick){
          if(treeNode.folderCode == data.itemCode){
            uuid=treeNode.uuid;
            return;
          }
        }
        treeNode.children && treeNode.children.length>0 &&dofolder(treeNode.children)
      })
    }
    dofolder(arr);
    if(uuid){
      sideMenuRef.value.folderRef.setCurrentKey(uuid);
    }
  }
  const setTreeDefaultExpand =(data,isParentNode) =>{
    // 双击设置默认展开的节点
    let uuid = "";
    let arr = [];
    const projectInfoLists = systemStore.currentSpace.projectInfoList;
    projectInfoLists.forEach(item=>{
      // 个人项目不需要添加自身
      const spaceType = systemStore.currentSpace.spaceType;
      spaceType!="0" && arr.push(item)// 将自己本身添加进去
      arr = arr.concat(item.folderInfoList) // 将子节点添加进去
    });
    const dofolder = (tree)=>{
      tree.forEach(treeNode=>{
        if(isParentNode){
          if(treeNode.folderCode == data.parentFolderCode){
            uuid=treeNode.uuid;
            return;
          }
        }
        else {
          if(treeNode.folderCode == data.folderCode){
            uuid=treeNode.uuid;
            return;
          }
        }
        treeNode.children && treeNode.children.length>0 &&dofolder(treeNode.children)
      })
    }
    dofolder(arr);
    console.log(arr,"projectInfoLists-arr",uuid,"uuid",data,"data",isParentNode)
    uuid && sideMenuRef.value.folderRef.setCurrentKey(uuid);
  }
  provide("setTreeDefaultExpand",setTreeDefaultExpand)
  const clickFolder = (node,isPreViewItem=false,doubleClick) =>{
    // 设置树当前节点
    if(node.uuid && doubleClick){
      // 如果是双击的直接打开
      sideMenuRef.value.folderRef.setCurrentKey(node.uuid);
      return;
    }
    if(isPreViewItem){
      // 是预览的previewItem数据
      let   uuid = ""
      const projectInfoLists = systemStore.currentSpace.projectInfoList;
      projectInfoLists.map(item=>{
        if(item.projectCode == node.projectCode){
          uuid = item.uuid;
        }
      })
      uuid && sideMenuRef.value.folderRef.setCurrentKey(uuid);
    }
    else {
      // 没有，则需要查询树,匹配到节点
      doTree(node,doubleClick)
    }
  }
  const setListData  = (row) =>{
    nextTick(()=>{
      componentRef.value.setListData()
    })
  }
  const setNodeClickType = (type) =>{
    nodeClickType.value = type;
  }
  provide("setNodeClickType",setNodeClickType);
  const copyTo = (data) =>{
    componentRef.value.contentRef.copyTo(data)
  }
  const moveTo =(data) =>{
    componentRef.value.contentRef.moveTo(data)
  }
  const createItem = () =>{
    sideMenuRef.value.folderRef.handleAddItem();
  }
  const getCurrentNode = ()=>{
    return sideMenuRef.value.folderRef.getCurrentNode();
  }
  provide("getCurrentNode",getCurrentNode)
</script>
<style lang="scss">
  .file-manage_wrapper {
    &.kui-layout.is-block {
      & > .kui-aside {
        padding: 0;
        background: #f0f6ff;
        + .kui-main {
          > .kui-main-content > .el-scrollbar > .el-scrollbar__wrap {
            .el-scrollbar__view {
              padding: 0;
            }
          }
        }
      }
      .kui-layout-field {
        width: unset;
        overflow: hidden;
        > .kui-layout-field {
          flex: 1;
          + .kui-layout-field {
            margin: 0;
            flex: unset;
          }
        }
      }
    }
  }
</style>