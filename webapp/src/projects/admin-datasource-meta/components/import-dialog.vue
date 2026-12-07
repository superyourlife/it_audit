<template>
  <kui-dialog
    v-model="uploadVisible"
    :title="t('datasourceMeta.dialog.tip')"
    :width="600"
    :show-ok-btn="false"
    :show-cancel-btn="false"
  >
    <kui-alert :title="title" type="warning" :closable="false" style="margin-bottom: 10px" />
    <kui-form label-width="100px">
      <kui-form-item labelTooltip labelEllipsis :label="t('datasourceMeta.dialog.uploadFile')">
        <kui-upload
          :action="action"
          :file-list="fileList"
          width="400px"
          :accept="accept"
          :http-request="upFilehttpRequest"
          @before-upload="handleChange"
          @file-success="fileSuccess"
          @error="errFile"
        >
          <template #default>
            <kui-tooltip
              effect="dark"
              :content="t('datasourceMeta.dialog.supportFileType') + accept"
              placement="right"
            >
              <kui-button type="primary" :stop-click="false">{{
                fileList.length === 0
                  ? t("datasourceMeta.dialog.selectFile")
                  : t("datasourceMeta.dialog.replace")
              }}</kui-button>
            </kui-tooltip>
          </template>
        </kui-upload>
      </kui-form-item>
    </kui-form>
  </kui-dialog>
</template>

<script setup name="importDialog" lang="ts">
  import { computed, ref } from "vue";
  import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";
  import { httpClient } from "@szkingdom.koca/template/utils";
  import { ElMessage } from "element-plus";
  import { useI18n } from "@szkingdom.koca/template/hooks";

  const { t } = useI18n();

  const appStore = useAppStoreWithOut();

  const props = defineProps({
    accept: {
      type: String,
      default: "package",
    },
    tip: {
      type: String,
      default: "",
    },
  });
  const emit = defineEmits(["successAction"]);

  const title = computed(() => {
    return props.tip || t("datasourceMeta.dialog.importTip", { accept: props.accept });
  });

  const action = computed(() => {
    if (window.$wujie) {
      return `${window.location.origin}/${appStore.apiPrefix.METADATA_URL_PREFIX}file/dipFileUpload`;
    } else {
      return `/${appStore.apiPrefix.METADATA_URL_PREFIX}file/dipFileUpload`;
    }
    // return `/${appStore.apiPrefix.METADATA_URL_PREFIX}file/dipFileUpload`;
    // 作为微应用子应用时文件上传地址不完整时使用
    // return `${window.location.origin}/${appStore.apiPrefix.METADATA_URL_PREFIX}file/dipFileUpload`;
  });

  const uploadVisible = ref(false);
  const fileList = ref([]);

  const handleChange = (file) => {
    const index = file.name.lastIndexOf(".");
    const str = file.name.substring(index + 1).toLowerCase();
    if (props.accept.indexOf(str) < 0) {
      ElMessage({
        message: t("datasourceMeta.dialog.invalidFileType", { accept: props.accept }),
        type: "warning",
      });
      return false;
    } else {
      return true;
    }
  };

  const fileSuccess = (res, file, filelist) => {
    if (res.code !== "0") {
      ElMessage({
        message: res.msg,
        type: "warning",
      });
      return;
    }
    const data = [];
    data.push(file);
    fileList.value = data;
    ElMessage({
      message: t("datasourceMeta.dialog.uploadSuccess"),
      type: "success",
    });
    res.data.fileName = file.name || "";
    res.body = res.data;
    emit("successAction", res);
  };

  const errFile = (err) => {
    ElMessage({
      message: t("datasourceMeta.dialog.uploadFailed"),
      type: "info",
    });
    // console.log(err);
  };

  const changeShowStatus = (flag = false) => {
    fileList.value = [];
    uploadVisible.value = flag;
  };
  const upFilehttpRequest = (param) => {
    if (!handleChange(param.file)) {
      changeShowStatus(true);
      return;
    }
    const formData = new FormData();
    formData.append("file", param.file);
    httpClient
      .post(action.value, formData)
      .then((res) => {
        fileSuccess(res, param.file, param.filelist);
      })
      .finally(() => {
        // this.upLoading = false;
      });
  };
  defineExpose({
    changeShowStatus,
  });
</script>

<style scoped></style>
