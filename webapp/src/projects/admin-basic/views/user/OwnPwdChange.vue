<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <kui-card shadow="never" header="修改密码" class="updatepwd-card">
      <div class="wrapper">
        <kui-form
          ref="form3"
          :model="data"
          :items="items"
          item-width="600"
          :inline="false"
          label-width="110"
          :is-test="true"
          :btns="btns"
        />
      </div>
    </kui-card>
  </page-wrapper>
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { encrypt_ECB } from "@szkingdom.koca/template/utils";
  import { useUserStore } from "@szkingdom.koca/template/store/modules";

  import getApiList from "./url.config";
  const { t } = useI18n("user");
  export default {
    components: {},
    data() {
      return {
        getApiList,
        t,
        data: {
          oldPwd: "",
          newPwd: "",
          newPwd2: "",
        },
        items: [
          {
            mold: "input",
            prop: "oldPwd",
            label: t("ownPwdChange.jiu_mima"),
            showPassword: true,
            required: true,
            rules: { valid: "length[0,32]" },
          },
          {
            mold: "input",
            prop: "newPwd",
            label: t("ownPwdChange.xin_mima"),
            showPassword: true,
            required: true,
            rules: { valid: "length[0,32]" },
          },
          {
            mold: "input",
            prop: "newPwd2",
            label: t("ownPwdChange.queren_xin_mima"),
            showPassword: true,
            required: true,
            rules: { valid: "length[0,32]" },
          },
        ],
        btns: [
          {
            text: t("user.ownPwdChange.bao_cun"),
            click: this.submitForm,
          },
        ],
      };
    },
    created() {},
    methods: {
      // 返回相关页面
      goBack() {
        this.$router.push(`/ownInfo`);
      },
      // 提交人员密码
      submitForm() {
        this.$refs.form3.validate(() => {
          if (this.data.newPwd === this.data.oldPwd) {
            this.$message.error(t("ownPwdChange.xinjiu_bu_xiangtong"));
          } else if (this.data.newPwd !== this.data.newPwd2) {
            this.$message.error(t("ownPwdChange.liangci_bu_xaingtong"));
          } else {
            const data = {
              oldPwd: encrypt_ECB(this.data.oldPwd),
              newPwd: encrypt_ECB(this.data.newPwd),
            };
            this.$http
              .post(this.getApiList.updateOwnPwd, data, {
                successMsg: t("ownPwdChange.mima_xiugai_chenggong_chongxin_denglu"),
              })
              .then((res) => {
                if (res.code === "0") {
                  const userStore = useUserStore();
                  userStore.logout(true);
                } else {
                  this.$message.error(res.response.msg);
                }
              });
          }
        });
      },
    },
  };
</script>
<style scoped lang="scss">
  .wrapper {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding-top: 100px;
  }
  .updatepwd-card {
    :deep(.el-card__header) {
      border-bottom: none;
      font-weight: 500;
      font-size: 16px;
      padding: 20px;
    }
  }
  :deep(.el-form-item) {
    // width: 100% !important;
    .el-form-item__content {
      width: 394px;
    }
    .el-input {
      width: 100% !important;
    }
  }
</style>
