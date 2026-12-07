<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="apiManager"
      :title="`${t('api.appAccess.sanfang_yingyong')}-${t('api.appAccess.jiekou_guanli')}`"
      :auto-query="true"
      :query-url="getApiList.queryApi"
      :add-url="getApiList.addApi"
      :upd-url="getApiList.updateApi"
      :del-url="getApiList.delApi"
      :form-prop="apiManagerProp.formProp"
      :table-prop="apiManagerProp.tableProp"
      :dialog-prop="apiManagerProp.dialogProp"
      :auth="getPermissions"
      :table-height="tableHeight"
    />
  </page-wrapper>
</template>
<script lang="ts" setup name="ThirdApiManager">
  import { getApiList as apiList } from "./url.config";
  import { PERMISSIONS } from "../../../permissions";
  import { computed, getCurrentInstance } from "vue";

  import { useI18n } from "@szkingdom.koca/template/hooks";
  const { t } = useI18n();

  const instance = getCurrentInstance()?.proxy;

  const getApiList = computed(() => apiList(instance));

  const apiManagerProp = {
    formProp: {
      items: [
        {
          prop: "apiName",
          label: t("api.appAccess.jiekou_mingcheng"),
        },
        {
          prop: "apiCode",
          label: t("api.appAccess.jiekou_daima"),
        },
        {
          prop: "apiUri",
          label: t("api.appAccess.jiekou_uri"),
        },
        {
          mold: "select",
          prop: "apiType",
          label: t("api.appAccess.jiekou_leixin"),
          dict: "API_API_TYPE",
          clearable: true,
        },
      ],
    },
    tableProp: {
      items: [
        {
          prop: "apiName",
          label: t("api.appAccess.jiekou_mingcheng"),
        },
        {
          prop: "apiCode",
          label: t("api.appAccess.jiekou_daima"),
        },
        {
          prop: "apiUri",
          label: t("api.appAccess.jiekou_uri"),
        },
        {
          prop: "apiType",
          label: t("api.appAccess.jiekou_leixin"),
          dict: "API_API_TYPE",
        },
        {
          prop: "apiDesc",
          label: t("api.appAccess.jiekou_miaoshu"),
        },
      ],
    },
    dialogProp: {
      itemWidth: 480,
      labelWidth: 120,
      model: {
        apiId: "",
        apiCode: "",
        apiName: "",
        apiUri: "",
        apiType: "",
        apiDesc: "",
      },
      addDefault: {
        apiType: "2",
      },
      items: [
        {
          prop: "apiId",
          editFlag: "4",
        },
        {
          prop: "apiCode",
          label: t("api.appAccess.jiekou_daima"),
          required: true,
          rules: { valid: "nch[1,100]" },
          width: 360,
        },
        {
          prop: "apiName",
          label: t("api.appAccess.jiekou_mingcheng"),
          rules: { valid: "length[1,50]" },
          required: true,
          width: 360,
        },
        {
          prop: "apiUri",
          label: t("api.appAccess.jiekou_uri"),
          rules: { valid: "length[1,150]" },
          required: true,
          width: 360,
        },
        {
          mold: "select",
          prop: "apiType",
          label: t("api.appAccess.jiekou_leixin"),
          dict: "API_API_TYPE",
          required: true,
          width: 360,
        },
        {
          mold: "textarea",
          prop: "apiDesc",
          label: t("api.appAccess.jiekou_miaoshu"),
          rules: { valid: "length[1,200]" },
          maxlength: 200,
          width: 360,
        },
      ],
    },
  };

  const getPermissions = computed(() => ({
    query: PERMISSIONS["ThirdApiManager:query"],
    update: PERMISSIONS["ThirdApiManager:update"],
    add: PERMISSIONS["ThirdApiManager:add"],
    delete: PERMISSIONS["ThirdApiManager:delete"],
  }));
</script>
