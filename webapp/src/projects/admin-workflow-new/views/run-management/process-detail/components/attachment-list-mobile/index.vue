<template>
  <div class="attachment-container">
    <div class="p-4 flex">
      <van-button v-if="showBatchBtn" size="small" class="mr-2" @click="toggleAllCheck"
        >{{
          tableData.length && checkedFiles.length == tableData.length ? "取消" : ""
        }}全选</van-button
      >
      <van-button
        v-if="showBatchBtn"
        size="small"
        type="primary"
        @click="handleDownloadFileZip"
        :disabled="!checkedFiles.length"
        >批量下载</van-button
      >
      <div v-if="canUpload" class="flex-grow-1 flex flex-justify-end">
        <kui-upload
          v-if="!isThirdProvider"
          :drag="false"
          :multiple="false"
          :file-list="attachmentList"
          :show-file-list="false"
          :auto-upload="false"
          :on-change="addAttachment"
          accept=".jpg,.png,.doc,.docx,.pdf,.xlsx,.xls,.csv"
        >
          <van-button size="small" type="primary" :loading="fileUploadLoading" loading-text="上传中"
            >上传附件</van-button
          >
        </kui-upload>
        <van-button
          v-else
          size="small"
          type="primary"
          :loading="fileUploadLoading"
          loading-text="上传中"
          @click="thirdUpload"
          >上传附件</van-button
        >
      </div>
    </div>
    <van-checkbox-group ref="checkboxGroup" v-model="checkedFiles">
      <van-cell-group inset>
        <van-cell class="mb-2" v-for="item in tableData" :key="item.id" :title="item.fileName">
          <template #title>
            <div class="flex flex-items-center">
              <img :src="getFileIcon(item.fileName)" size="16px" style="margin-right: 4px" />
              <span>{{ item.fileName }}</span>
            </div>
          </template>
          <template #right-icon>
            <van-checkbox
              v-if="showBatchBtn"
              :name="item.id"
              :ref="(el) => (checkboxRefs[index] = el)"
              @click.stop
            />
          </template>
          <template #label>
            <div>
              <p
                ><span>文件大小: </span><span>{{ formatFileSize(item) }}</span></p
              >
              <p
                ><span>上传时间: </span><span>{{ item.createTime }}</span></p
              >
              <p
                ><span>上传人: </span><span>{{ item.createUserName }}</span></p
              >
              <p class="action"
                ><span class="pt-2 pr-2 pb-2" @click="handleDownloadFile(item.id)">预览</span
                ><span class="p-2" @click="handleDownloadFile(item.id)">下载</span></p
              >
            </div>
          </template>
        </van-cell>
      </van-cell-group>
    </van-checkbox-group>
    <div v-if="!tableData.length" class="empty">暂无附件</div>
  </div>
</template>

<script setup lang="ts">
  import { getCurrentInstance, onMounted, computed } from "vue";
  import {
    CheckboxGroup as VanCheckboxGroup,
    Cell as VanCell,
    CellGroup as VanCellGroup,
    Checkbox as VanCheckbox,
    Button as VanButton,
  } from "vant";
  import { showToast } from "vant";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { useQueryData } from "../../../hooks/useQueryData";
  import {
    pdfIcon,
    excelIcon,
    pngIcon,
    wordIcon,
    fileIcon,
  } from "/@/projects/admin-workflow-new/assets/icons";
  import { useFileProvider } from "./useFileProvider";

  const props = defineProps({
    hideProp: {
      type: Array,
      default: [],
    },
    showHeader: {
      type: Boolean,
      default: true,
    },
    collapsed: {
      type: Boolean,
      default: false,
    },
    data: {
      type: Array,
      default: () => [],
    },
    showBatchBtn: {
      type: Boolean,
      default: true,
    },
  });
  const { $http } = (getCurrentInstance() as any)?.proxy!;
  const { download, downloadZip, upload, chooseFile, isThirdProvider } = useFileProvider($http);
  const { id, processInstanceId, title, page } = useQueryData();
  const tableData = ref([]);

  const checkboxRefs = ref([]);
  const checkboxGroup = ref();
  const checkedFiles = ref([]);

  const toggleAllCheck = () => {
    checkboxGroup.value.toggleAll();
  };

  const formatFileSize = (row) => {
    if (row.fileSize && typeof row.fileSize === "number") {
      if (row.fileSize < 1024) {
        return row.fileSize + "b";
      } else {
        return (row.fileSize / 1024).toFixed(2) + "kb";
      }
    }
  };

  function getFileIcon(fileName) {
    const arr = fileName.split(".");
    const suffix = arr[arr.length - 1];
    switch (suffix.toLowerCase()) {
      case "png":
      case "webp":
      case "jpg":
      case "jpeg":
        return pngIcon;
      case "doc":
      case "docx":
        return wordIcon;
      case "pdf":
        return pdfIcon;
      case "xls":
      case "xlsx":
        return excelIcon;
      default:
        return fileIcon;
    }
  }

  async function handleDownloadFile(attachmentId) {
    download(ApiList.getAttachment, { attachmentId });
  }

  async function handleDownloadFileZip() {
    downloadZip(ApiList.getAttachmentZip, {
      zipFileName: "【附件】" + title.value,
      attachmentIds: checkedFiles.value,
    });
  }

  const getAttachmentList = async () => {
    const { data } = await $http.post(ApiList.getAttachmentIdsList, {
      taskId: id.value,
      processInstanceId: processInstanceId.value,
    });
    tableData.value = data;
  };

  onMounted(async () => {
    if (props.data?.length) {
      tableData.value = props.data;
    } else {
      await getAttachmentList();
    }
  });

  type Attachment = {
    id: string;
    fileName: string;
    fileSize: number;
  };

  const canUpload = computed(() => {
    return page.value === "PROCESS_TODO";
  });
  const attachmentList = ref<Attachment[]>([]);
  const fileUploadLoading = ref(false);

  const thirdUpload = async () => {
    try {
      fileUploadLoading.value = true;
      const res = await chooseFile(".jpg,.png,.doc,.docx,.pdf,.xlsx,.xls,.csv");
      const { data } = await fileUpload(res.file, res);
      if (!!data.length) {
        showToast("上传成功");
        await getAttachmentList();
      } else {
        showToast("上传失败");
      }
    } catch (error) {
      showToast("上传失败");
    }
    fileUploadLoading.value = false;
  };

  const fileUpload = async (file, extra?) => {
    return await upload(
      ApiList.uploadAttachment,
      {
        processInstanceId: processInstanceId.value!,
        taskId: id.value!,
        attachmentFiles: file,
      },
      extra,
    );
  };

  const addAttachment = async (file) => {
    if (file.size > 20 * 1024 * 1024) {
      showToast("文件大小不能超过20MB");
      return;
    }
    fileUploadLoading.value = true;
    try {
      const { data } = await fileUpload(file);
      if (!data.length) {
        showToast("上传失败");
      } else {
        await getAttachmentList();
        showToast("上传成功");
      }
    } catch (error) {
      showToast("上传失败：" + error.message);
    }
    attachmentList.value = [];
    fileUploadLoading.value = false;
  };
</script>

<style lang="scss" scoped>
  .attachment-container {
    --van-cell-background: #f0f0f0;
  }

  .action {
    color: #0066ff;
  }

  .kui-upload {
    width: auto !important;
  }

  .empty {
    color: #999999;
    font-size: 14px;
    text-align: center;
    margin-top: 20px;
  }
</style>
