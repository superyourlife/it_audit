<template>
  <TableList
   ref="tableList" 
   :data="data"
    @renameFolder="renameFolder"
    :items="tableItems"
    @selectChange="handleSelectionChange"/>
</template>
<script lang="ts" setup>
import TableList from  "/@/projects/admin-file-manage-new/components/TableList.tsx";
import { Share, Delete, Plus, Edit,View, Import,Star,Copy,Move } from "@szkingdom.koca/icons-vue";
import {getImageUrl} from "/@/projects/admin-file-manage-new/utils";
const props = defineProps({
  data: {
    type: Array,
    default: () => [],
  },
});
const tableList = ref();
const addFolder = inject("addFolder")
const emit = defineEmits(["deleteFile","deleteItem","preview","renameItem","selectChange","renameFolder","downLoad","collect","copyTo","moveTo","shareTo","editFile"]);
const handleSelectionChange = (selection) => {
  emit("selectChange",selection)
};
const tableItemsForFolder =[
  {
    label: "文件名",
    prop:"itemName",
    edit:true,
    slots:{
      default:(row,col)=>h(
        "div",{
         class:"flex items-center"
        },[
          h('img',{
            class:["mr-5px cursor-pointer"],
            width:"23",
            height:"23",
            src:row.itemType=='0'?new URL("../../../../assets/images/folderIcon.png", import.meta.url).href: getImageUrl(row.fileType),
          }),
          row.itemName,
          h('img',{
            class:["ml-5px cursor-pointer",row.isFavorite?"":"hidden"],
            src:new URL("../../../../assets/icons/collected.svg", import.meta.url).href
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
    label: "最后修改",
    prop: "updateTime",
  },
  {
    label: "大小",
    prop: "itemSize",
    tag: "fileSize",
  },
  {
    type: "button",
    minWidth: "96px",
    btns: [
      {
        icon: Share,
        click:shareTo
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
]
const tableItems  = ref(tableItemsForFolder)
function renameFolder (row){
  // 重命名
    emit("renameFolder",row)
  
}

function rename (row) {
  props.data.map(item=>{
    if(item.itemCode == row.itemCode){
      item.edit = true;
    }
  })
  setTimeout(() => {
    tableList.value.inputRef.focus();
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
  console.log([toRaw(row)],"[toRaw(row)]")
 emit("copyTo",[toRaw(row)])
}
function moveTo (row){
  emit("moveTo",[toRaw(row)])
}
function shareTo (row){
  // 分享
  emit("shareTo",row)
}
function preview  (row){
  emit("preview",row)
}
function editFile  (row){
    emit("editFile",row)
  }
function deleteFile (row){
  // 删除
  emit("deleteFile",[row])
}
function clearSelect (){
  tableList.value.clearSelection()
}
defineExpose({
  clearSelect
});
</script>
