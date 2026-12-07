<template>
  <component 
    ref="iconListRef"
    :is="nodeClickType=='item'?iconItemList : iconList"
    :data="listData"
    :nodeClickType="nodeClickType" 
    :moreBtns="moreBtns"
    keyWord="item"
    @renameFolder="renameFolder" 
    @selectChange="handleSelectionChange"
  />
</template>
<script lang="ts" setup>
  import { computed, ref,toRaw,watch,unref} from "vue";
  import iconList from  "/@/projects/admin-file-manage-new/components/IconList.tsx";
  import iconItemList from  "/@/projects/admin-file-manage-new/components/iconItemList.tsx";
  import { useSystemStore } from "/@/store/system";
  import { Share, Delete,Import, Plus, Edit,Copy,Move,Star,View } from "@szkingdom.koca/icons-vue";
  const props =defineProps({
    data: {
      type: Array,
      default: () => [],
    },
    nodeClickType:{
      type:String,
      default:()=> "item"
    }
  });
  const obj = computed(()=>{
    const data = props.data;
    const nodeClickType = props.nodeClickType;
    return {nodeClickType,data}
  })
  const systemStore = useSystemStore();
  const addFolder = inject("addFolder")
  const listData  = ref();
  const iconListRef = ref()
  const emit = defineEmits(["deleteFile","deleteItem","renameItem","selectChange","preview","renameFolder","downLoad","collect","copyTo","moveTo","shareTo","editFile"]);
  watch(
    ()=>obj.value,
    (val)=>{
      if(val.nodeClickType == 'item'){
        listData.value =  systemStore.currentSpacePreList;
      }
      else {
        listData.value =  unref(props.data);
      }
      // tableItems.value = (val == 'item' ? tableItemsForItem: tableItemsForFolder);
      console.log(listData.value,"listData")
    },
    {immediate: true }
  )
  const moreBtns =  [
        {
          text: "新建文件夹",
          icon: Plus,
          showOnlyFolder:true,
          click:(data)=>{
            if(data.itemType == '1'){
            //  是文件的时候添加文件夹，父文件为外层
            addFolder()
            return;
          }
          addFolder(data)
          }
        },
        {
          text: "重命名",
          icon: Edit,
          click:rename
        },
        {
        text:"预览",
        click:preview,
        icon:View,
        showOnlyFile:true,
      },
      {
          text:"编辑",
          click:editFile,
          icon:Edit,
          showOnlyFile:true,
        },
        {
          text: "分享",
          icon: Share,
          click:shareTo
        },
        {
          text: "删除",
          icon: Delete,
          click:deleteFile
        },
        {
        text: "复制到",
        icon: Copy,
        click:copyTo
      },
      {
        text: "移动到",
        icon:Move,
        click:moveTo
      },
      {
        text: "收藏",
        icon:Star,
        click:collect
      },
      {
        text: "下载",
        icon:Import,
        click:downLoad
      },
    ];
  const handleSelectionChange = (selection) => {
    emit("selectChange",selection)
  };

  function renameFolder (row){
    // 重命名
    if(props.nodeClickType == "item"){
      emit("renameItem",row)
      // 项目
    }
    else {
      emit("renameFolder",row)
    }
  }
  function rename (row) {
    props.data.map(item=>{
      if(item.itemCode == row.itemCode){
        item.edit = true;
      }
    })
    setTimeout(() => {
      iconListRef.value.inputRef.focus();
    }, 100);
  }
  function renameItem (row) {
    props.data.map(item=>{
      if(item.projectCode == row.projectCode){
        item.edit = true;
      }
    })
    setTimeout(() => {
      iconListRef.value.inputRef.focus();
    }, 100);
  }
  function downLoad (row){
    // 下载
    emit("downLoad",row)
  }
  function collect (row){
   emit("collect",row)
  }
  function copyTo (row){
   emit("copyTo",[toRaw(row)])
  }
  function moveTo (row){
    emit("moveTo",[toRaw(row)])
  }
  function shareTo (row){
    // 分享
    emit("shareTo",row)
  }
  function deleteFile (row){
    // 删除
    emit("deleteFile",[row])
  }
  function preview  (row){
    emit("preview",row)
  }
  function editFile  (row){
    emit("editFile",row)
  }
  function clearSelect (){
    iconListRef.value.clearSelection()
  }
  defineExpose({
    clearSelect
  });
</script>