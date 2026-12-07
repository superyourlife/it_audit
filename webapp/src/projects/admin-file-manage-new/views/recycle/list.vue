<template>
  <TableList ref="tableList" :data="props.data"  :showBtns="true" :items="tableItems" @selectChange="handleSelectionChange"/>
</template>
<script lang="ts" setup>
  import TableList from  "/@/projects/admin-file-manage-new/components/TableList.tsx";
  import { h,ref,toRaw} from "vue";
  const props = defineProps({
    data: {
      type: Array,
      default: () => [],
    },
  });
  const tableList = ref();
  const queryRecentFiles = inject("queryRecentFiles")
  const emit = defineEmits([ "deleteFile","selectChange","resumeFile",]);
  const tableItems = [
    {
      label: "名称",
      prop: "itemName",
      slots:{
        default:(row,col)=>h(
          "div",{
           class:"flex"
          },[
            row.itemName,
            h('img',{
              class:["ml-5px cursor-pointer",row.share?"hidden":""],
            }),
          ]
        )
      }
    },
    {
      label: "删除时间",
      prop:"updateTime",
      slots:{
        default:(row,col) =>h("span",{
          class:"flex items-center"
        },[
          row.updateTime,
          h("span",{class:"mx-5px font-weight text-[20px]"},"·"),
          h("span",{class:[row.leftDays<8?"text-red":""]},`剩${row.leftDays}天`)
        ])
      }
    },
    {
      label: "大小",
      prop: "fileSize",
      tag: "fileSize",
    },
    {
      type: "button",
      minWidth: "140px",
      btns: [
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
      ],
    }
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
    tableList.value.clearSelection()
  }
  defineExpose({
    clearSelect
  });
</script>
