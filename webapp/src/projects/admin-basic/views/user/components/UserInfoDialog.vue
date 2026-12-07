<template>
  <kui-dialog-page
    ref="dialogPage"
    :title="t('user.user.renyuan_xinxi')"
    :model="data"
    :add-default="addDefault"
    :loading="loading"
    :items="items"
    :form="formProps"
    :field-arr="fieldArr"
    width="920"
    label-width="100"
    item-width="330"
    fullcontent
    showHeaderBack
    :showClose="false"
  >
    <template #userIcon>
      <div class="avatar-wrap">
        <div class="avatar-content" @click="isUploadAvatarVisible = true">
          <img :src="avatarBase64 ? avatarBase64 : avatarSvg" class="avatar-icon" alt="个人头像" />
        </div>
        <div class="avatar-tips" v-text="t('user.user.dianji_xiugai_touxiang')"></div>
      </div>
    </template>
  </kui-dialog-page>
  <upload-avatar
    v-model="isUploadAvatarVisible"
    biz-type="user-icon"
    :biz-key="data.userNo"
    :avatar-data="avatarBase64"
    @handle-avatar-change="handleAvatarChange"
  />
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { cloneDeep, isEqual, pick } from "lodash-es";

  import avatarSvg from "../../../images/avatar.svg";
  import getApiList from "../url.config";
  import UploadAvatar from "./UploadAvatar.vue";
  const { t } = useI18n();
  export default {
    name: "UserInfoDialog",
    components: {
      UploadAvatar,
    },
    emits: ["refresh-table"],
    data() {
      return {
        getApiList,
        t,
        avatarSvg,
        data: {
          userStatus: "",
          userType: "",
          idType: "",
          userNo: "",
          userName: "",
          idCode: "",
          idAddress: "",
          idIssAgcy: "",
          idBeginDate: "",
          idExpDate: "",
          mobileTel: "",
          email: "",
          address: "",
          userCode: "",
          birthday: "",
          sex: "",
          nationality: "",
          citizenship: "",
          education: "",
          nativePlace: "",
          zipCode: "",
          remark: "",
          jobNo: "",
          officeTel: "",
          QQ: "",
          fax: "",
        },
        dateMin: null,
        dateMax: null,
        isUploadAvatarVisible: false,
        avatarBase64: "",
        loading: false,
        formProps: {
          colNum:2,
        },
        items: [
          {
            label: t("user.user.tou_xiang"),
            prop: "userIcon",
          },
          {
            label: t("user.user.renyuan_bianhao"),
            prop: "userNo",
            required: true,
            rules: [{ valid: "numEn[1,8]" }],
            editFlag: "1",
          },
          {
            label: t("user.user.xing_ming"),
            prop: "userName",
            required: true,
            rules: [{ valid: "chEnNum[1,32]" }],
          },
          {
            label: t("user.user.shouji_haoma"),
            prop: "mobileTel",
            rules: [{ valid: "phone" }],
          },
          {
            label: t("user.user.you_xiang"),
            prop: "email",
            rules: [{ valid: "email" }, { valid: "length[1,32]" }],
          },
          {
            label: t("user.user.zhengjian_leixing"),
            prop: "idType",
            mold: "select",
            dict: "ID_TYPE",
            required: true,
            clearable: true,
            filterable: true,
          },
          {
            label: t("user.user.zhengjian_haoma"),
            prop: "idCode",
            required: true,
            rules: [{ valid: "chEnNum[1,32]" }],
          },
          {
            label: t("user.user.zhengjian_kaishi_riqi"),
            prop: "idBeginDate",
            mold: "date",
            max: null,
            valueFormat: "YYYYMMDD",
            onChange: this.idBeginDateChange,
          },
          {
            label: t("user.user.zhengjian_jieshu_riqi"),
            prop: "idExpDate",
            mold: "date",
            valueFormat: "YYYYMMDD",
            min: null,
            onChange: this.idExpDateChange,
          },
          {
            label: t("user.user.fazheng_jiguan"),
            prop: "idIssAgcy",
            rules: [{ valid: "length[1,32]" }],
            colspan: 2,
          },
          {
            label: t("user.user.zhengjian_dizhi"),
            prop: "idAddress",
            rules: [{ valid: "length[0,64]" }],
            colspan: 2,
          },
          {
            label: t("user.user.qita_xinxi"),
            prop: "address",
            rules: [{ valid: "length[0,64]" }],
            colspan: 2,
          },
          {
            label: t("user.user.renyuan_daima"),
            prop: "userCode",
            rules: [{ valid: "numEn[1,8]" }],
            required: true,
          },
          {
            label: t("user.user.renyuan_leixing"),
            prop: "userType",
            mold: "select",
            dict: "USER_TYPE",
            clearable: true,
            rules: [{ valid: "numEn[1,8]" }],
            required: true,
            filterable: true,
          },
          {
            label: t("user.user.chusheng_riqi"),
            prop: "birthday",
            mold: "date",
            valueFormat: "YYYYMMDD",
          },
          {
            label: t("user.user.xing_bie"),
            prop: "sex",
            mold: "select",
            dict: "SEX",
            clearable: true,
            filterable: true,
          },
          {
            label: t("user.user.min_zu"),
            prop: "nationality",
            mold: "select",
            dict: "NATIONALITY",
            clearable: true,
            filterable: true,
          },
          {
            label: t("user.user.guo_ji"),
            prop: "citizenship",
            mold: "select",
            dict: "CITIZENSHIP",
            clearable: true,
            filterable: true,
          },
          {
            label: t("user.user.xue_li"),
            prop: "education",
            mold: "select",
            dict: "EDUCATION",
            clearable: true,
            filterable: true,
          },
          {
            label: t("user.user.ji_guan"),
            prop: "nativePlace",
            rules: [{ valid: "length[1,32]" }],
          },
          {
            label: t("user.user.you_bian"),
            prop: "zipCode",
            rules: [{ valid: "num[6,6]" }],
          },
          {
            label: t("user.user.beizhu_xinxi"),
            prop: "remark",
            mold: "textarea",
            rules: [{ valid: "length[0,64]" }],
            colspan: 2,
          },
          {
            label: t("user.user.gong_hao"),
            prop: "jobNo",
            rules: [{ valid: "num[1,64]" }],
          },
          {
            label: t("user.user.bangong_dianhua"),
            prop: "officeTel",
            rules: [{ valid: "length[1,64]" }],
          },
          {
            label: t("user.user.QQ"),
            prop: "QQ",
            rules: [{ valid: "num[1,64]" }],
          },
          {
            label: t("user.user.chuan_zhen"),
            prop: "fax",
            rules: [{ valid: "length[1,64]" }],
          },
        ],
        addDefault: {
          userStatus: "0",
          userType: "0",
          idType: "00",
        },
        fieldArr: [
          {
            title: t("user.user.jiben_xinxi"),
            propArr: [
              "userIcon",
              "userNo",
              "userName",
              "mobileTel",
              "email",
              "idType",
              "idCode",
              "idBeginDate",
              "idExpDate",
              "idIssAgcy",
              "idAddress",
              "address",
            ],
          },
          {
            title: t("user.user.qita_xinxi"),
            propArr: [
              "userCode",
              "userType",
              "birthday",
              "sex",
              "nationality",
              "citizenship",
              "education",
              "nativePlace",
              "zipCode",
              "remark",
            ],
          },
          {
            title: t("user.user.tuozhan_xinxi"),
            propArr: ["jobNo", "officeTel", "QQ", "fax"],
          },
        ],
      };
    },
    methods: {
      idBeginDateChange(val) {
        const item = this.items.find((item) => {
          return item.prop === "idExpDate";
        });
        item.min = val;
      },
      idExpDateChange(val) {
        const item = this.items.find((item) => {
          return item.prop === "idBeginDate";
        });
        item.max = val;
      },
      // 头像修改
      handleAvatarChange(fileCode, avatarBase64) {
        this.avatarBase64 = avatarBase64;
        this.data.userIcon = fileCode;
      },
      add() {
        if (this.$refs.dialogPage.form) {
          this.$refs.dialogPage.form.resetFields();
          this.$refs.dialogPage.form.clearValidate();
          this.avatarBase64 = "";
          this.data.userIcon = "";
        }
        this.$refs.dialogPage.showAddDialog((data) => {
          data.userInfoExts = pick(data, ["jobNo", "officeTel", "QQ", "fax"]);
          const menuId = "10101103";
          this.$http
            .post(
              this.getApiList.addUserInfo,
              { ...data, dataId: data.userNo },
              {
                waiting_tip: 0,
                successMsg: this.t("user.user.renyuan_xinzeng_chenggong"),
                headers: {
                  MenuId: menuId || this.$router.currentRoute.value.meta.menuId,
                  ActionId: "A",
                },
              },
            )
            .then(() => {
              this.$refs.dialogPage.hideDialog();
              this.$emit("refresh-table");
            })
            .catch((err) => {
              console.log(err);
            });
        });
      },
      edit(row) {
        const { userNo } = row;
        this.avatarBase64 = "";
        this.$http
          .post(this.getApiList.queryUserDetail, { userNo })
          .then(async (res) => {
            if (res.data) {
              const userIcon = res.data.userIcon;
              this.idBeginDateChange(res.data.idBeginDate);
              this.idExpDateChange(res.data.idExpDate);
              this.data = cloneDeep(res.data);
              this.data.userInfoExts = pick(res.data, ["jobNo", "officeTel", "QQ", "fax"]);
              try {
                if (userIcon) {
                  const data = await this.$http.post(
                    this.getApiList.avatarDownload,
                    { fileCode: userIcon },
                    { config: { responseType: "blob" } },
                  );
                  const blob = data.response.data;
                  const reader = new FileReader();
                  reader.readAsDataURL(blob);
                  reader.onload = (e) => {
                    this.$nextTick(() => {
                      this.avatarBase64 = e.target.result;
                    });
                  };
                }
              } catch (err) {
                this.avatarBase64 = "";
                console.log("获取用户头像出错: ", err);
              } finally {
                const data = res.data;
                data.userInfoExts = pick(data, ["jobNo", "officeTel", "QQ", "fax"]);

                this.$refs.dialogPage.showUpdateDialog(data, (newData) => {
                  if (!isEqual(newData, data)) {
                    newData.userInfoExts = pick(newData, ["jobNo", "officeTel", "QQ", "fax"]);
                    this.loading = true;
                    const menuId = "10101106";
                    this.$http
                      .post(
                        this.getApiList.updateUserInfo,
                        { ...newData, dataId: data.userNo },
                        {
                          waiting_tip: 0,
                          successMsg: this.t("user.user.renyuan_xiugai_chenggong"),
                          headers: {
                            MenuId: menuId || this.$router.currentRoute.value.meta.menuId,
                            ActionId: "U",
                          },
                        },
                      )
                      .then(() => {
                        this.loading = false;
                        this.$refs.dialogPage.hideDialog();
                        this.$emit("refresh-table");
                      })
                      .catch((err) => {
                        console.log(err);
                        this.loading = false;
                      });
                  } else {
                    this.$message.warning(this.t("user.user.shuju_meiyou_xiugai"));
                  }
                });
              }
            }
          })
          .catch((err) => {
            console.log(err);
          })
          .finally(() => (this.loading = false));
      },
    },
  };
</script>

<style lang="scss">
  .avatar-wrap {
    display: flex;
    align-items: center;
    .avatar-content {
      .avatar-icon {
        width: 100px !important;
        height: 100px !important;
        border-radius: 50%;
        cursor: pointer;
      }
    }
    .avatar-tips {
      margin-left: 20px;
      font-size: 12px;
      color: #8e9095;
    }
  }
</style>
