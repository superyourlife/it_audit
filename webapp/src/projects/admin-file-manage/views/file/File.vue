<template>
  <div
    :class="['file-box']"
    :style="{
      display: 'inline-block',
      height: '110px',
      textAlign: 'center',
      paddingLeft: '0px',
      paddingRight: '0px',
      'justify-content': 'center',
      'align-items': 'center',
      padding: '10px',
      flex: 1,
      transition: 'all .5s linear',
    }"
  >
    <!-- 进度条 -->
    <kui-progress
      v-if="data.isPreview"
      :class="['file-box-progress']"
      type="circle"
      :percentage="Number(data.percentage)"
      :width="40"
    ></kui-progress>
    <kui-tooltip :open-delay="1000" placement="bottom-end">
      <template #content>
        <span :style="{}">
          <p>{{ t("file.FileManager.wenjianming") + "：" + data.fileName }}</p>
          <p>{{ t("file.FileManager.wenjian_daxiao") + "：" + getFileSize(data.fileSize) }}</p>
          <p>{{
            t("file.FileManager.shangchuan_shijian") + "：" + formatterDatetime(data.operateTime)
          }}</p>
        </span>
      </template>
      <div
        :class="['file-box-content', data.isPreview ? 'file-box-preview' : '']"
        :style="{
          position: 'relative',
          width: '220px',
          maxWidth: '220px',
          height: '100%',
          textAlign: 'left',
          paddingLeft: '0px',
          paddingRight: '0px',
          padding: '5px',
          'border-radius': '5px',
          flex: 1,
          display: 'flex',
          cursor: 'pointer',
        }"
        data-test-id="downloadFile"
        @mouseenter="showDeleteBtn"
        @mouseleave="hiddenDeleteBtn"
      >
        <span
          :class="['file-img']"
          :style="{
            display: 'inline-block',
            minWidth: '80px',
            maxWidth: '80px',
            height: '100%',
            textAlign: 'center',
            flex: 1,
          }"
        >
          <img
            ref="img"
            :style="{
              width: '100%',
              height: '100%',
              padding: '10px',
              textAlign: 'center',
            }"
            :src="imgSrc"
          />
        </span>
        <span
          :style="{
            display: 'inline-block',
            paddingRight: '10px',
            height: '80%',
            overflow: 'hidden',
            flex: 1,
            'margin-top': '12px',
          }"
        >
          <span
            :style="{
              display: 'inline-block',
              'word-break': 'break-all',
              'word-wrap': 'break-word',
              'white-space': 'pre-line',
              'max-height': '36px',
              'line-height': '18px',
              color: '#000',
              'text-overflow': 'ellipsis',
              'line-clamp': '2',
              'font-size': '14px',
              overflow: 'hidden',
            }"
            >{{ data.fileName }}</span
          >
          <p
            :style="{
              color: '#aaa',
              fontSize: '13px',
            }"
            >{{ getFileSize(data.fileSize) }}</p
          >
        </span>
        <span
          :style="{
            position: 'absolute',
            right: '5px',
            top: '0',
          }"
        >
          <kui-button
            type="text"
            :is-test="true"
            test-id="deleteFile"
            class="file-delete-button"
            v-if="deleteBtnVisible"
            :icon="Close"
            :auth="PERMISSIONS['FileMananger:delete']"
            @click="deleteFile"
            stopClick
            :debounce="0"
          ></kui-button>
        </span>
        <span
          v-show="deleteBtnVisible && allowPreview"
          class="file-operate file-preview-text"
          :style="{ right: language === LOCALE.EN_US ? '70px' : '40px' }"
          @click="previewFile"
        >
          {{ t("file.FileManager.yulan") }}
        </span>
        <span
          v-show="deleteBtnVisible"
          class="file-operate file-download-text"
          style="right: 10px"
          @click="downloadFile"
        >
          {{ t("file.FileManager.xiazai") }}
        </span>
      </div>
    </kui-tooltip>
  </div>
</template>

<script>
  import { Close } from "@element-plus/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { useLocale } from "@szkingdom.koca/template/locales";
  import { LOCALE } from "@szkingdom.koca/template/settings/localeSetting";
  import { dateFormat } from "@szkingdom.koca/template/utils/date";

  import { PERMISSIONS } from "../../permissions";
  import constants from "./constant";
  import ApiList from "./url.config";
  const { t } = useI18n();
  export default {
    name: "File",
    components: {},
    props: {
      data: {
        type: Object,
        required: true,
        default: () => {
          return {};
        },
      },
    },
    data() {
      return {
        Close,
        ApiList,
        t,
        PERMISSIONS: Object.freeze(PERMISSIONS),
        imgSrc: new URL(`./fileIcon/file.png`, import.meta.url).href,
        deleteBtnVisible: false,
        constants,
        LOCALE,
      };
    },
    computed: {
      language() {
        const { getLocale } = useLocale();
        return getLocale.value;
      },
      allowPreview() {
        return this.constants.ALLOW_PREVIEW_FILE_TYPE.includes(this.data.fileType);
      },
    },
    watch: {
      data() {
        this.mapIcon();
      },
    },
    created() {},
    mounted() {
      this.mapIcon();
    },
    methods: {
      mapIcon() {
        const allows = ["doc", "xls", "ppt", "pdf", "html", "txt", "rar", "mp3", "video", "png"];
        let name = this.data.fileType.toLowerCase();
        if (name === "doc" || name === "docx") {
          name = "doc";
        }
        if (name === "jpg" || name === "png" || name === "jpeg" || name === "JPG") {
          name = "png";
        }
        if (name === "xls" || name === "xlsx") {
          name = "xls";
        }
        if (name === "zip" || name === "rar") {
          name = "rar";
        }
        if (name === "avi" || name === "mp4" || name === "rmvb" || name === "mov") {
          name = "video";
        }
        if (allows.indexOf(name) !== -1) {
          this.imgSrc = new URL(`./fileIcon/${name}.png`, import.meta.url).href;
        } else {
          this.imgSrc = new URL(`./fileIcon/file.png`, import.meta.url).href;
        }
      },
      downloadFile() {
        this.$emit("downloadFile", this.data, "DOWNLOAD");
      },
      showDeleteBtn() {
        this.deleteBtnVisible = true;
      },
      hiddenDeleteBtn() {
        this.deleteBtnVisible = false;
      },
      previewFile() {
        this.$emit("downloadFile", this.data, "PREVIEW");
      },
      deleteFile() {
        this.$confirm(
          t("file.FileManager.queren_shanchu_wenjian"),
          t("file.FileManager.wenjian_shanchu_tishi"),
          {
            type: "warning",
          },
        ).then(() => {
          const param = {
            fileCodes: [this.data.fileCode],
          };
          this.$http.post(this.ApiList.fileDelete, param).then(() => {
            this.$message.success(t("file.FileManager.wenjian_shanchu_chenggong"));
            this.$emit("emitFileQuery");
          });
        });
      },
      getFileSize(fileByte) {
        const fileSizeByte = Number(fileByte);
        let fileSizeMsg = "";
        if (fileSizeByte < 1048576) fileSizeMsg = (fileSizeByte / 1024).toFixed(2) + "KB";
        else if (fileSizeByte === 1048576) fileSizeMsg = "1MB";
        else if (fileSizeByte > 1048576 && fileSizeByte < 1073741824)
          fileSizeMsg = (fileSizeByte / (1024 * 1024)).toFixed(2) + "MB";
        else if (fileSizeByte > 1048576 && fileSizeByte === 1073741824) fileSizeMsg = "1GB";
        else if (fileSizeByte > 1073741824 && fileSizeByte < 1099511627776)
          fileSizeMsg = (fileSizeByte / (1024 * 1024 * 1024)).toFixed(2) + "GB";
        else fileSizeMsg = t("file.ileManager.wenjian_chaoguo_1tb");
        return fileSizeMsg;
      },
      // 日期时间格式化
      formatterDatetime(val) {
        if (!val || val === undefined) {
          return "";
        }
        if ((val.indexOf("-") === -1 || val.indexOf("/") === -1) && val.length === 15) {
          val =
            val.substring(0, 4) +
            "/" +
            val.substring(4, 6) +
            "/" +
            val.substring(6, 11) +
            ":" +
            val.substring(11, 13) +
            ":" +
            val.substring(13, 15);
        }
        const re = dateFormat(val, t("file.FileManager.riqi_geshi"));
        return re;
      },
    },
  };
</script>

<style lang="scss" scoped>
  .file-box {
    position: relative;
    .file-delete-button {
      color: rgb(100, 100, 100);
      &:hover {
        color: red;
      }
    }
    .file-box-content {
      background: rgb(255, 255, 255);
      &:hover {
        background: rgb(230, 242, 250);
      }
    }
    .file-box-preview {
      color: #c0c4cc;
      cursor: not-allowed;
      pointer-events: none;
      -webkit-user-select: none;
      -moz-user-select: none;
      -ms-user-select: none;
      user-select: none;
      background-image: none;
      background-color: #fff;
      border-color: #ebeef5;
      opacity: 0.5;
    }
    .file-box-progress {
      position: absolute;
      bottom: 35px;
      left: 35px;
      z-index: 20;
    }
    .file-operate {
      position: absolute;
      bottom: 4px;
      font-size: 12px;
      color: rgb(100, 100, 100);
      &:hover {
        color: #000;
      }
    }
  }
</style>
