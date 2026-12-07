/* eslint-disable func-call-spacing */
<!--
 * @Description:
 * @Author:
 * @Date: 2019-11-21 10:07:22
 * @LastEditors: wuqianyun wuqianyun@szkingdom.com
 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="page"
      remote-pagi
      :title="t('api.appAccess.disanfang_yingyong_xinxi_guanli')"
      :query-url="getApiList.getAppList"
      :add-url="getApiList.commonAppInterface"
      :upd-url="getApiList.commonAppInterface"
      delete-key="appKey"
      :del-url="getApiList.commonAppInterface"
      del-type="delete"
      upd-type="put"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      :auth="getPermissions"
      :table-height="tableHeight"
    />
    <kui-dialog
      v-model="configureVisible"
      width="600"
      :title="t('api.appAccess.peizhi_IP_dizhi')"
      :show-cancel-btn="false"
      :show-ok-btn="false"
      @close="closeDialog"
    >
      <kui-page
        ref="page1"
        :query-url="getApiList.getIpAdressList"
        :del-url="getApiList.delIpAdress"
        del-type="delete"
        :form-prop="formProp1"
        :table-prop="tableProp1"
      />
    </kui-dialog>
  </page-wrapper>
</template>
<script lang="ts" setup name="ThirdAppInfoManage">
  import { getApiList as apiList } from "./url.config";
  import { PERMISSIONS } from "../../../permissions";
  import { computed, getCurrentInstance, ref, reactive } from "vue";

  import { useRouter } from "vue-router";
  const router = useRouter();

  import { useI18n } from "@szkingdom.koca/template/hooks";
  const { t } = useI18n();

  const configureVisible = ref(false);
  const formProp = {
    "is-test": true,
    "test-suffix": "form",
    model: {
      enabled: "",
      limitType: "",
      appKeyOrName: "",
    },
    labelWidth: null,
    itemWidth: null,
    items: [
      {
        mold: "input",
        prop: "appKeyOrName",
        label: t("api.appAccess.yingyong_xinxi"),
        width: 220,
        placeholder: t("api.appAccess.shuru_disanfang_yingyong_mingcheng"),
        clearable: true,
      },
      {
        mold: "select",
        prop: "enabled",
        label: t("api.appAccess.yingyong_zhuangtai"),
        dict: "ACCESS_APP_ENABLED",
        clearable: true,
      },
      {
        mold: "select",
        prop: "limitType",
        label: t("api.appAccess.xianzhi_fangshi"),
        dict: "BLACK_WHITE_LIMIT_TYPE",
        clearable: true,
      },
    ],
  };
  const tableProp = {
    "is-test": true,
    btns: [
      {
        key: "add",
        text: t("api.appAccess.xinzeng_disanfang_yingyong"),
        click: addThridApp,
        "is-test": true,
        "test-id": "addThridApp",
      },
    ],
    items: [
      {
        prop: "appName",
        label: t("api.appAccess.disanfang_yingyong_mingcheng"),
        minWidth: 140,
      },
      {
        prop: "appKey",
        label: "appKey",
      },
      {
        prop: "limitType",
        label: t("api.appAccess.xianzhi_fangshi"),
        dict: "BLACK_WHITE_LIMIT_TYPE",
      },
      {
        prop: "enabled",
        label: t("api.appAccess.yingyong_zhuangtai"),
        badgeObj: {
          "1": { status: "success", text: t("api.appAccess.keyong") },
          "0": { status: "fail", text: t("api.appAccess.jinyong") },
        },
      },
      {
        prop: "creator",
        label: t("api.general.chuangjian_ren"),
      },
      {
        prop: "createTime",
        label: t("api.general.chuangjian_shijian"),
        minWidth: 160,
      },
      {
        type: "button",
        fixed: "right",
        "is-test": true,
        minWidth: 160,
        popoverProp: {
          width: 180,
        },
        btns: [
          {
            key: "configure",
            text: t("api.appAccess.peizhi_IP_dizhi"),
            click: configureIp,
            auth: PERMISSIONS["ThirdAppInfoManage:configure"],
          },
          {
            key: "auth",
            text: t("api.appAccess.shouquan_dao_yingyong"),
            click: authApp,
            auth: PERMISSIONS["ThirdAppInfoManage:auth"],
          },
        ],
      },
    ],
  };
  const dialogProp = {
    "is-test": true,
    labelWidth: 150,
    itemWidth: 500,
    model: {
      appKey: "",
      limitType: "",
      appSecurity: "",
      appName: "",
      enabled: "",
    },
    addDefault: {
      limitType: "1",
      enabled: "1",
      appSecurity: "",
    },
    items: [
      {
        wrap: true,
        width: 250,
        prop: "appKey",
        disabled: true,
        label: "appKey",
        clearable: false,
        required: true,
        rules: { valid: "numEn_[1,100]" },
      },
      {
        wrap: true,
        width: 250,
        prop: "appSecurity",
        readonly: true,
        label: t("api.appAccess.anquan_ma"),
        required: true,
      },
      {
        wrap: true,
        width: 250,
        prop: "appName",
        label: t("api.appAccess.yingyong_mingcheng"),
        clearable: false,
        required: true,
        rules: { valid: "chEnNum_[1,100]" },
      },
      {
        wrap: true,
        width: 250,
        mold: "radio-group",
        prop: "enabled",
        dict: "ACCESS_APP_ENABLED",
        label: t("api.appAccess.yingyong_zhuangtai"),
        options: [
          {
            value: "1",
            label: t("api.appAccess.keyong"),
          },
          {
            value: "0",
            label: t("api.appAccess.jinyong"),
          },
        ],
        required: true,
      },
      {
        wrap: true,
        mold: "select",
        prop: "limitType",
        width: 250,
        label: t("api.appAccess.xianzhi_fangshi"),
        dict: "BLACK_WHITE_LIMIT_TYPE",
        clearable: false,
        required: true,
      },
    ],
  };
  const formProp1 = {
    btns: [
      {
        key: "query",
        text: t("api.general.tianjia"),
        icon: "kui-icon-plus",
        click: addIp,
      },
    ],
    model: {
      appKey: "",
      ipAdress: "",
    },
    labelWidth: 150,
    itemWidth: null,
    items: [
      {
        mold: "input",
        prop: "ipAdress",
        width: 250,
        label: t("api.appAccess.IP_dizhi_huo_dizhiduan"),
        rules: [{ validator: validateIP, trigger: "blur" }],
        placeholder: t("api.appAccess.tip3"),
        clearable: true,
      },
    ],
  };
  const tableProp1 = reactive({
    "is-test": true,
    dataObj: null,
    loading: true,
    class: "config-ip-table",
    items: [
      {
        prop: "ipAdress",
        label: t("api.appAccess.yi_peizhi_IP_dizhi"),
      },
      {
        type: "button",
        width: 120,
        btns: [
          {
            key: "delete",
            text: t("api.general.shanchu"),
            click: deleteIp,
          },
        ],
      },
    ],
  });
  const getPermissions = computed(() => ({
    query: PERMISSIONS["ThirdAppInfoManage:query"],
    add: PERMISSIONS["ThirdAppInfoManage:add"],
    delete: PERMISSIONS["ThirdAppInfoManage:delete"],
    update: PERMISSIONS["ThirdAppInfoManage:update"],
  }));

  const instance = getCurrentInstance()?.proxy;
  const { $http, $confirm, $message } = instance;
  const getApiList = computed(() => apiList(instance));

  const page1 = ref();
  function closeDialog() {
    tableProp1.dataObj = { data: [] };
    page1.value.formPage.formEl.resetFields();
    configureVisible.value = false;
  }
  async function configureIp(val) {
    configureVisible.value = true;
    formProp1.model.appKey = val.appKey;
    const { data } = await $http.post(getApiList.value.getIpAdressList, {
      appKey: val.appKey,
    });
    tableProp1.dataObj = { data: data };
    tableProp1.loading = false;
  }
  async function addIp() {
    page1.value.formPage.formEl.validate(async (valid) => {
      if (valid) {
        try {
          await $http.post(getApiList.value.delIpAdress, {
            appKey: formProp1.model.appKey,
            ipAdress: formProp1.model.ipAdress,
          });
          const { data } = await $http.post(getApiList.value.getIpAdressList, {
            appKey: formProp1.model.appKey,
          });
          tableProp1.dataObj = { data: data };
          $message.success(t("api.general.xinzeng_chenggong") as any);
          formProp1.model.ipAdress = "";
          tableProp1.loading = false;
        } catch (e) {
          console.log(e);
        }
      } else {
        $message.warning(t("api.appAccess.tip4") as any);
      }
    });
  }
  function deleteIp(row) {
    $confirm(
      `${t("api.appAccess.tip5")}${row.ipAdress}?`,
      t("api.appAccess.shanchu_IP_dizhi") as any,
      {
        type: "warning",
      },
    )
      .then(() => {
        $http.delete(getApiList.value.delIpAdress, { id: row.id }).then(async () => {
          $message.success(t("api.general.shanchu_chenggong") as any);
          const { data } = await $http.post(getApiList.value.getIpAdressList, {
            appKey: formProp1.model.appKey,
          });
          tableProp1.dataObj = { data: data };
        });
      })
      .catch(() => {});
  }
  function validateIP(rule, value, callback) {
    const reg1 =
      /^(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9])\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[0-9])$/;
    const reg2 =
      // eslint-disable-next-line no-useless-escape
      /^((25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9])\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[0-9]))(\-)((25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9])\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[0-9]))$/;

    if (value) {
      if (value.includes("-")) {
        if (reg2.test(value)) {
          callback();
        } else {
          callback(new Error(t("api.appAccess.tip6") as any));
        }
      } else {
        if (reg1.test(value)) {
          callback();
        } else {
          callback(new Error(t("api.appAccess.tip6") as any));
        }
      }
    }
  }
  function authApp(val) {
    router.push({
      path: "/admin-app-access/views/api/manage/InterfaceAuthManage",
      query: { appKey: val.appKey },
    });
  }
  const page = ref();
  async function addThridApp() {
    dialogProp.items[0].disabled = false;
    const { data } = await $http.post(getApiList.value.getSecurityCode, {});
    dialogProp.addDefault.appSecurity = data.security;
    // dialogProp.model.enabled = ;
    page.value.dialogPage.showAddDialog(
      async () => {
        // 确认按钮的回调;
        await $http.post(getApiList.value.commonAppInterface, dialogProp.model);
        $message({
          type: "success",
          message: t("api.general.xinzeng_chenggong") as any,
        });
        dialogProp.items[0].disabled = true;
        page.value.dialogPage.hideDialog();
        page.value.formQueryPage(1);
      },
      () => {
        // 取消按钮的回调;
        dialogProp.items[0].disabled = true;
        page.value.dialogPage.hideDialog();
        page.value.formQueryPage(1);
      },
    );
  }
</script>
<style lang="scss">
  .kui-table.config-ip-table {
    height: auto !important;
  }
</style>
