<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      :title="t('authentication.yingyong_guanli')"
      :height="contentHeight"
      :query-url="getApiList.queryAppList"
      :add-url="getApiList.createApp"
      :del-url="getApiList.deleteApp"
      remote-pagi
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
    />
    <kui-dialog-page
      ref="dialogPageRef"
      title="应用管理详情"
      width="740"
      fullcontent
      label-width="180"
      :form="{ colNum: 1 }"
      :model="detailModel"
      :items="items"
      :add-default="addDefault"
      :field-arr="fieldArr"
    >
      <template #appSecret>
        <kui-input v-model="detailModel.appSecret" disabled>
          <template #append>
            <kui-button :icon="Refresh" type="default" @click="refreshSecret" tip="刷新秘钥" />
          </template>
        </kui-input>
      </template>
    </kui-dialog-page>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, ref } from "vue";
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
  import { Refresh } from "@szkingdom.koca/icons-vue";
  import { ElMessage } from "element-plus";
  import getApiList from "../url.config";

  const { t } = useI18n();
  const { proxy } = getCurrentInstance()!;
  const pageRef = ref();

  const contentHeight = computed(() => usePageContext().contentHeight);

  const formProp = computed(() => ({
    "is-test": true,
    "test-suffix": "form",
    labelWidth: 68,
    items: [
      {
        prop: "identifier",
        label: t("authentication.yingyong_biaoshi"),
        labelWidth: 70,
      },
      {
        prop: "appName",
        label: t("authentication.yingyong_mingcheng"),
        labelWidth: 70,
      },
      {
        mold: "select",
        prop: "protocol",
        clearable: true,
        label: t("authentication.xieyi_leixing"),
        dict: "APP_PROTOCOL_TYPE",
        labelWidth: 70,
      },
    ],
  }));

  const tableProp = computed(() => ({
    "is-test": true,
    items: [
      {
        prop: "identifier",
        label: t("authentication.yingyong_biaoshi"),
        required: true,
        editFlag: "1",
        rules: { valid: "numEn_[1,32]" },
      },
      {
        prop: "appName",
        label: t("authentication.yingyong_mingcheng"),
        required: true,
        rules: { valid: "length[1,32]" },
      },
      {
        prop: "protocol",
        label: t("authentication.xieyi_leixing"),
        required: true,
        mold: "radio",
        options: [{ value: "oauth2", label: "oauth2" }],
      },
      {
        prop: "status",
        label: t("authentication.yingyong_zhuangtai"),
        dict: "AUTH_APP_STATUS",
      },
      {
        prop: "creator",
        label: t("authentication.chuangjian_ren"),
      },
      {
        prop: "createTime",
        label: t("authentication.chuangjian_shijian"),
      },
      {
        type: "button",
        btns: [
          { text: "详情", click: clickDetail },
          { text: "禁用", click: clickDisable, filter: (row) => row.status === "1" },
          { text: "启用", click: clickEnable, filter: (row) => row.status === "0" },
        ],
      },
    ],
  }));

  function validate(rule, value, callback) {
    if (!value) {
      if (rule.required == true) {
        return callback(new Error(rule.error));
      } else {
        return callback();
      }
    }
    const reg = /^[-a-zA-Z0-9]+$/;
    if (value == "" || value == undefined || value == null) {
      callback();
    } else {
      if (!reg.test(value)) {
        callback(new Error("只能输入数字、英文字母或短杠"));
      } else {
        callback();
      }
    }
  }
  const dialogProp = computed(() => {
    return {
      "is-test": true,
      form: {
        colNum: 1,
      },
      model: {
        protocol: "oauth2",
      },
      items: [
        {
          prop: "identifier",
          label: t("authentication.yingyong_biaoshi"),
          required: true,
          editFlag: "1",
          rules: [{ validator: validate, trigger: "blur" }],
        },
        {
          prop: "appName",
          label: t("authentication.yingyong_mingcheng"),
          required: true,
          rules: { valid: "length[1,32]" },
        },
        {
          mold: "radio-group",
          prop: "protocol",
          label: t("authentication.xieyi_leixing"),
          required: true,
          dict: "APP_PROTOCOL_TYPE",
        },
        {
          prop: "redirectUris",
          label: t("authentication.huidiao_dizhi"),
          required: true,
        },
      ],
    };
  });

  const dialogPageRef = ref();
  const detailModel = ref({});
  const items = [
    {
      prop: "identifier",
      label: "应用标识",
      required: true,
      rules: [{ validator: validate, trigger: "blur" }],
    },
    {
      prop: "appName",
      label: "应用名称",
      required: true,
      rules: { valid: "length[1,32]" },
    },

    {
      prop: "appId",
      label: "AppID",
      disabled: true,
    },
    {
      prop: "appSecret",
      label: "AppSecret",
    },
    {
      mold: "radio-group",
      prop: "protocol",
      label: "协议",
      dict: "APP_PROTOCOL_TYPE",
    },
    {
      mold: "checkbox-group",
      prop: "grantTypes",
      label: "授权类型",
      dict: "APP_GRANT_TYPE",
    },
    {
      prop: "scopes",
      label: "作用域",
    },
    {
      prop: "authorities",
      label: "客户端权限",
    },
    {
      mold: "radio-group",
      prop: "clientAuthenticationMethod",
      label: "客户端身份认证方式",
      dict: "CLIENT_AUTHENTICATION_METHOD",
    },
    {
      mold: "textarea",
      prop: "redirectUris",
      label: "回调地址",
      colspan: 2,
    },
    {
      prop: "accessTokenValiditySeconds",
      label: "AccessToken过期时间",
      append: {
        text: "秒",
      },
      colspan: 2,
    },

    {
      prop: "refreshTokenValiditySeconds",
      label: "RefreshToken过期时间",
      append: {
        text: "秒",
      },
      colspan: 2,
    },
  ];
  const fieldArr = [
    {
      title: "基本信息",
      propArr: ["identifier", "appName"],
    },
    {
      title: "端点信息",
      propArr: ["appId", "appSecret"],
    },
    {
      title: "协议信息",
      propArr: [
        "protocol",
        "grantTypes",
        "scopes",
        "authorities",
        "redirectUris",
        "clientAuthenticationMethod",
        "accessTokenValiditySeconds",
        "refreshTokenValiditySeconds",
      ],
    },
  ];

  const clickDisable = async (row) => {
    const res = await (proxy as any)?.$http.post(getApiList.disableApp, { appId: row.appId });
    if (res.code === "0") {
      ElMessage.success(res.msg);
      pageRef.value.queryPage();
      return;
    }
    ElMessage.info(res.msg);
  };
  const clickEnable = async (row) => {
    const res = await (proxy as any)?.$http.post(getApiList.enableApp, { appId: row.appId });
    if (res.code === "0") {
      ElMessage.success(res.msg);
      pageRef.value.queryPage();
      return;
    }
    ElMessage.info(res.msg);
  };

  const clickDetail = async (row) => {
    const res = await (proxy as any)?.$http.post(getApiList.getAppById, { appId: row.appId });
    if (res.code === "0") {
      detailModel.value = res.data;

      dialogPageRef.value.showDialog(
        async () => {
          dialogPageRef.value.form.valid(
            async () => {
              const res1 = await (proxy as any)?.$http.post(getApiList.updataApp, {
                ...detailModel.value,
              });
              if (res1.code === "0") {
                dialogPageRef.value.hideDialog();
                pageRef.value.queryPage();
              }
              ElMessage.success(res1.msg);
            },
            () => {},
          );
        },
        () => {
          dialogPageRef.value.hideDialog();
        },
      );
    }
  };

  const refreshSecret = async () => {
    const res = await (proxy as any)?.$http.post(getApiList.refreshSelect, {
      appId: detailModel.value.appId,
    });
    if (res.code === "0") {
      detailModel.value.appSecret = res.data;
      ElMessage.success(res.msg);
      return;
    }
    ElMessage.info(res.msg);
  };
</script>
