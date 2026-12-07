<template>
  <kui-dialog
    class="admin-basic-user-upload-avatar"
    custom-class="admin-basic-user-upload-avatar"
    :title="t('user.user.xiugai_touxiang')"
    width="402px"
    @open="handleOpen"
    @close="handleCancel"
  >
    <div class="content-wrapper">
      <div class="left">
        <div class="upload-tips" v-text="t('user.user.shangchuan_tishi')"></div>
        <kui-upload
          v-if="!avatarBase64 || !fileCode"
          action="#"
          drag
          :show-file-list="false"
          :http-request="uploadAvatar"
          :before-upload="onBeforeUpload"
        >
          <span class="kui-icon-upload"></span>
          <div class="upload-text" v-text="t('user.user.dianji_shangchuan_touxiang')"></div>
        </kui-upload>
        <div v-else class="avatar-big">
          <img :src="avatarBase64" :alt="t('user.user.tou_xiang')" />
          <div class="hole"></div>
        </div>
      </div>
      <div class="right">
        <span class="">
          <img
            :src="avatarBase64 ? avatarBase64 : avatarSvg"
            :alt="t('user.user.touxiang_yulan')"
          />
          <!-- <kui-svg-icon v-else :data="avatarSvg" original class="avatar-icon"></kui-svg-icon> -->
        </span>
        <div class="preview-text" v-text="t('user.user.yu_lan')"></div>
      </div>
    </div>
    <template #footer>
      <div class="footer-wrap">
        <div class="left-btn-wrap">
          <el-upload
            ref="uploadRef"
            action="#"
            :disabled="!avatarBase64 || !fileCode"
            :show-file-list="false"
            :http-request="uploadAvatar"
            :before-upload="onBeforeUpload"
          >
            <template #trigger>
              <el-button type="text" :disabled="!avatarBase64 || !fileCode">{{
                t("user.user.chongxin_shangchuan")
              }}</el-button>
            </template>
          </el-upload>
        </div>
        <div class="right-btn-wrap">
          <kui-button type="default" :text="t('user.user.qu_xiao')" @click="handleCancel" />
          <kui-button :text="t('user.user.que_ren')" @click="handleConfirm" />
        </div>
      </div>
    </template>
  </kui-dialog>
</template>
<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";

  import avatarSvg from "../../../images/avatar.svg";
  import getApiList from "../url.config";
  const { t } = useI18n();
  export default {
    name: "UploadAvatar",
    props: {
      bizType: {
        type: String,
        default: "",
      },
      bizKey: {
        type: String,
        default: "",
      },
      avatarData: {
        type: String,
        default: "",
      },
    },
    emits: ["update:modelValue", "handle-avatar-change"],
    data() {
      return {
        getApiList,
        avatarBase64: "",
        fileCode: "",
        avatarSvg,
        t,
      };
    },
    methods: {
      // 打开弹窗
      handleOpen() {
        this.avatarBase64 = this.avatarData;
      },
      // 关闭弹窗
      handleCloseDialog() {
        this.$emit("update:modelValue", false);
        this.avatarBase64 = "";
        this.fileCode = "";
      },

      // 取消
      handleCancel() {
        this.handleCloseDialog();
      },

      // 确定
      handleConfirm() {
        if (this.fileCode && this.avatarBase64) {
          this.$emit("handle-avatar-change", this.fileCode, this.avatarBase64);
          this.handleCloseDialog();
        } else {
          this.$message.error("请上传头像");
        }
      },

      // 上传头像
      uploadAvatar(param) {
        const formData = new FormData();
        formData.append("file", param.file);
        formData.append("bizType", this.bizType);
        formData.append("bizKey", this.bizKey);
        this.$http.post(this.getApiList.uploadAvatar, formData).then((res) => {
          this.onUploadSuccess(res);
        });
      },

      //上传成功回调
      onUploadSuccess(res) {
        this.fileCode = res.data.userIcon;
        this.$http
          .post(
            this.getApiList.avatarDownload,
            { fileCode: res.data.userIcon },
            { config: { responseType: "blob" } },
          )
          .then((data) => {
            const blob = data.response.data;
            const reader = new FileReader();
            reader.readAsDataURL(blob);
            reader.onload = (e) => {
              this.$nextTick(() => {
                this.avatarBase64 = e.target.result;
              });
            };
          });
      },

      // 上传之前的回调
      onBeforeUpload(file) {
        const acceptFileType = ["image/jpg", "image/jpeg", "image/png"];
        const isAccept = acceptFileType.includes(file.type);
        const isLt3M = file.size / 1024 / 1024 < 3;
        if (!isAccept) {
          this.$message.error("图片只支持jpg、png格式");
        }
        if (!isLt3M) {
          this.$message.error("上传头像图片大小不能超过 3MB!");
        }
        return isLt3M && isAccept;
      },
    },
  };
</script>
<style lang="scss">
  .admin-basic-user-upload-avatar {
    .content-wrapper {
      display: flex;
      align-items: center;
      .upload-tips {
        margin-bottom: 16px;
        font-size: 12px;
        color: #8e9095;
      }
      .kui-upload {
        .el-upload-dragger {
          display: flex;
          flex-direction: column;
          justify-content: center;
          width: 192px;
          height: 192px;
          .kui-icon-upload {
            font-size: 28px;
            color: #3261ff;
          }
          .upload-text {
            margin-top: 8px;
            font-size: 14px;
            color: #111;
          }
        }
      }
      .avatar-big {
        width: 192px;
        height: 192px;
        position: relative;
        border-radius: 4px;
        overflow: hidden;
        img {
          width: 100%;
          height: 100%;
        }
        .hole {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          border-radius: 50%;
          box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.4);
        }
      }
      .right {
        margin-left: 45px;
        img,
        .avatar-icon {
          width: 60px !important;
          height: 60px !important;
          border-radius: 50%;
        }
        .preview-text {
          margin-top: 8px;
          font-size: 12px;
          text-align: center;
          color: #8e9095;
        }
      }
    }
    .footer-wrap {
      display: flex;
      justify-content: space-between;
    }
  }
</style>
