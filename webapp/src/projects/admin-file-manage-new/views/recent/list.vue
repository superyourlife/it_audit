<template>
  <TableList 
  ref="tableList" 
  :data="props.data"
   @renameFolder="renameFolder" 
   :items="tableItems"
    @selectChange="handleSelectionChange"
    />
</template>
<script lang="ts" setup>
  import { h,ref,toRaw} from "vue";
  import TableList from  "/@/projects/admin-file-manage-new/components/TableList.tsx";
  import { Share,Star, Delete,Import, Edit, View,Copy,Move } from "@szkingdom.koca/icons-vue";
  const props = defineProps({
    data: {
      type: Array,
      default: () => [],
    },
  });
  const tableList = ref();
  const queryRecentFiles = inject("queryRecentFiles")
  const emit = defineEmits([ "deleteFile","preview","selectChange","renameFolder","downLoad","collect","copyTo","moveTo","shareTo","editFile"]);
  const tableItems = [
    {
      label: "文件名",
      prop: "fileName",
      edit:true,
      slots:{
        default:(row,col)=>h(
          "div",{
           class:"flex"
          },[
            row.fileName,
            h('img',{
              class:["ml-5px cursor-pointer",row.isFavorite?"":"hidden"],
              src:new URL("../../../../assets/icons/collected.svg", import.meta.url).href
            }),
            h('img',{
              class:["ml-5px cursor-pointer",row.isPersonal!='1'?"":"hidden"],
              src:new URL("../../../../assets/icons/tuan.svg", import.meta.url).href
            }),
            h('img',{
              class:["ml-5px cursor-pointer",row.isPersonal=='1'?"":"hidden"],
              src:new URL("../../../../assets/icons/ge.svg", import.meta.url).href
            }),
            h('img',{
              class:["ml-5px cursor-pointer",row.share?"":"hidden"],
              src:new URL("../../../../assets/icons/shared.svg", import.meta.url).href
            })
          ]
        )
      }
    },
    {
      label: "成员",
    },
    {
      label: "最后修改",
      prop: "updateTime",
    },
    {
      label: "大小",
      prop: "fileSize",
      tag: "fileSize",
    },
    {
      type: "button",
      minWidth: "96px",
      btns: [
        {
          icon: Share,
          click:shareTo,
        },
        {
          icon: Delete,
          click:deleteFile
        },
      ],
      moreBtns: [
      {
        text:"预览",
        click:preview,
        icon:View
      },
      {
        text:"编辑",
        click:editFile,
        icon:Edit,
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
      ],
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
      tableList.value.inputRef.focus();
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
    tableList.value.clearSelection()
  }
  defineExpose({
    clearSelect
  });
</script>
