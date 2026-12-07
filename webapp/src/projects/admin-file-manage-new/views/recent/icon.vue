<template>
  <IconList 
  ref="iconListRef"
   :data="data"
    nofolder="true"
     :moreBtns="moreBtns" 
     @renameFolder="renameFolder"
        @selectChange="handleSelectionChange"/>
</template>
<script lang="ts" setup>
  import IconList from  "/@/projects/admin-file-manage-new/components/IconList.tsx";
  import { ref,toRaw} from "vue";
  import { Share, Delete,Import, Edit, View,Copy,Move,Star } from "@szkingdom.koca/icons-vue";
  const props =defineProps({
    data: {
      type: Array,
      default: () => [],
    },
  });
  const iconListRef = ref()
  const emit = defineEmits([ "deleteFile","selectChange","renameFolder","downLoad","collect","copyTo","moveTo","shareTo","preview","editFile"]);
  const moreBtns =  [
      {
        text: "预览",
        icon: View,
        click:preview
      },
      {
          text:"编辑",
          click:editFile,
          icon:Edit,
        },
      {
        text: "分享",
        icon: Share,
        click:shareTo
      },
      {
        text: "重命名",
        icon: Edit,
        click:rename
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
      {
        text: "删除",
        type: "danger",
        icon: Delete,
        click:deleteFile
      },
    ];
  const handleSelectionChange = (selection) => {
    emit("selectChange",selection)
  };
  function rename (row) {
    props.data.map(item=>{
      if(item.fileCode == row.fileCode){
        item.edit = true;
      }
    })
    setTimeout(() => {
      iconListRef.value.inputRef.focus();
    }, 100);
  }
  function renameFolder (row){
    // 重命名
    emit("renameFolder",row)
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
