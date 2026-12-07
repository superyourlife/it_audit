<template>
  <kui-button v-if="showBatchBtn" style="margin-bottom: 16px;" type="default" 
    :disabled="!selectedIds.length"
    @click="handleDownloadFileZip"
    >批量下载</kui-button>
  <kui-table @selection-change="tableSelectChange" :showHeader="showHeader" :items="tableItems" :data="tableData">
    <template #fileName="{scope}">
      <div style="display: flex">
        <img :src="getFileIcon(scope.row.fileName)" size="16px" style="margin-right: 4px;"/>
        <div class="attachment-name">
          {{ scope.row.fileName }}
        </div>
      </div>
    </template>
  </kui-table>
</template>

<script setup lang="ts">
 import { getCurrentInstance, onMounted } from "vue";
 import ApiList from "/@/projects/admin-workflow-new/url.config";
 import { useQueryData } from "../../../hooks/useQueryData";
  import { pdfIcon, excelIcon, pngIcon, wordIcon, fileIcon } from "/@/projects/admin-workflow-new/assets/icons";

const props = defineProps({
  hideProp:{
    type: Array,
    default: []
  },
  showHeader: {
    type: Boolean,
    default: true
  },
  collapsed: {
    type: Boolean,
    default: false
  },
  data: {
    type: Array,
    default: () => []
  },
  showBatchBtn: {
    type: Boolean,
    default: true
  }
})
const { $http } = (getCurrentInstance() as any)?.proxy!;
const { id, processInstanceId, title } = useQueryData();
const tableData = ref([])

const selectedIds = ref([]);
const items = [
  {
    type: "selection"
  },{
    label: "文件名",
    prop: "fileName",
  },
  {
    label: "文件大小",
    prop: "fileSize",
    formatter: (row: any) => {
      if(row.fileSize && typeof row.fileSize === "number"){
        if(row.fileSize < 1024){
          return row.fileSize + "b"
        }else{
          return (row.fileSize / 1024).toFixed(2) + "kb"
        }
      }
      return row.fileSize;
    }
  },
  {
    label: "上传时间",
    prop: "createTime",
  },
  {
    label: "上传人",
    prop: "createUserName",
  },{
    type: "button",
    label: "操作",
    btns: [{
      type: "text",
      text: "预览",
      click: (row)=> {
        handleDownloadFile(row.id)
      }
    },{
      type: "text",
      text: "下载",
      click: (row)=> {
        handleDownloadFile(row.id)
      }
    }]
  }
]

function getFileIcon(fileName){
  const arr = fileName.split(".");
  const suffix = arr[arr.length - 1];
  switch(suffix.toLowerCase()){
    case 'png':
    case 'webp':
    case 'jpg':
    case 'jpeg':
      return pngIcon;
    case 'doc':
    case 'docx':
      return wordIcon;
    case 'pdf':
      return pdfIcon;
    case 'xls':
    case 'xlsx':
      return excelIcon;
    default:
      return fileIcon;
  }
}

async function handleDownloadFile(attachmentId) {
  await $http.post(
    ApiList.getAttachment,
    { attachmentId },
    { downloadFile: true }
  );
}

async function handleDownloadFileZip() {
  await $http.post(
    ApiList.getAttachmentZip,
    {zipFileName: "【附件】"+ title.value, attachmentIds: selectedIds.value },
    { downloadFile: true }
  );
}



function tableSelectChange(selection) {
  selectedIds.value = selection.map((item) => item.id);
}

const tableItems = computed(() => items.filter(item => !props.hideProp.includes(item.prop) && !props.hideProp.includes(item.type)));
 onMounted(async () => {
  if(props.data?.length){
    tableData.value = props.data;
  }else{
    const {data} = await $http.post(ApiList.getAttachmentIdsList, {
      taskId: id.value,
      processInstanceId: processInstanceId.value
    })
    tableData.value = data
  }
  
 });
</script>