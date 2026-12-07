<template>
  <IconList ref="iconListRef" keyWord="item" :data="data" nofolder="true" :moreBtns="moreBtns" @renameFolder="renameFolder"   @selectChange="handleSelectionChange"/>
</template>
<script lang="ts" setup>
  import IconList from  "/@/projects/admin-file-manage-new/components/IconList.tsx";
  import { ref,toRaw} from "vue";
  defineProps({
    data: {
      type: Array,
      default: () => [],
    },
  });
  const iconListRef = ref()
  const emit = defineEmits([ "deleteFile","selectChange","resumeFile",]);
  const moreBtns =  [
        {
          text:"恢复",
          color:"#0066FF",
          click:resumeFile,
        },
        {
          text:"彻底删除",
          color:"#F04730",
          click:deleteFile
        },
    ];
    const handleSelectionChange = (selection) => {
    emit("selectChange",selection)
  };
  function resumeFile (row){
    // 恢复
    emit("resumeFile",[toRaw(row)])
  }
  function deleteFile (row){
    // 删除
    emit("deleteFile",[toRaw(row)])
  }
  function clearSelect (){
    iconListRef.value.clearSelection()
  }
  defineExpose({
    clearSelect
  });
</script>
