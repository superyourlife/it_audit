<!--
 * @Description:
 * @Author:
 * @Date: 2019-11-21 10:09:32
 * @LastEditors: wuqianyun wuqianyun@szkingdom.com
 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout aside-width="300" is-block main-not-block>
      <template #aside>
        <kui-field :title="t('api.appAccess.xuanze_jieru_yingyong')">
          <kui-input
            v-model="appName"
            clearable
            width="100%"
            :placeholder="t('api.appAccess.shuru_yingyong_mingcheng')"
            data-test-id="searchApp"
            :maxlength="200"
            @change="searchApp"
          />
          <div class="appList">
            <div class="list-title">
              <span>{{ t("api.appAccess.yingyong_mingcheng") + "- appKey" }}</span>
            </div>
            <div class="list-content" data-test-id="list-content">
              <div
                v-for="(item, index) in appList"
                :key="index"
                :class="['list-content-item', selectAppKey == item.appKey ? 'is-current' : '']"
                @click="listClick(item)"
                @mouseleave="handleMouseLeave"
                @mouseenter="handleMouseEnter"
              >
                {{ item.appName }} - {{ item.appKey }}
              </div>
              <kui-tooltip ref="tooltip" />
              <kui-loading :visible="listLoading" />
              <kui-empty v-if="!appList.length" style="margin-top: 30px" />
            </div>
          </div>
        </kui-field>
      </template>
      <kui-page
        ref="page"
        class="main-page"
        remote-pagi
        :title="t('api.app.Access.jiekou_diaoyong_shouquan')"
        :query-url="apiList.queryServiceList"
        :del-url="apiList.deleteAuthedInterface"
        del-type="delete"
        :auto-query="false"
        :form-prop="formProp"
        :table-prop="tableProp"
        :auth="getPermissions"
      />
      <kui-dialog
        v-if="showVisible"
        v-model="showVisible"
        width="50%"
        :title="t('api.Access.shouquan_xinxi')"
        :field-arr="fieldArr"
        :show-ok-btn="false"
        :show-cancel-btn="false"
      >
        <kui-sform :model="sModel" :items="sItems1" />
        <kui-table-page
          ref="tablePage2"
          width="800px"
          style="padding: 0 16px"
          :items="showItems"
          remote-pagi
          :loading="loading1"
          :data-obj="dataObj1"
          :show-small-pagi="false"
          @query-page="queryPage"
        />
      </kui-dialog>
      <!-- 新增应用授权 -->
      <kui-dialog
        v-if="visible"
        v-model="visible"
        width="900px"
        :title="authTitle"
        :ok-callback="okDrawer"
        :cancel-callback="cancelDrawer"
        @close="cancelDrawer"
      >
        <kui-page
          ref="page1"
          remote-pagi
          :query-url="apiList.queryNAuthedInterface"
          :form-prop="authFormProp"
          :table-prop="authTableProp"
        />
        <div>
          <div style="padding: 0 0 10px 16px; font-weight: bold">{{
            t("api.appAccess.yi_xuanze_jiekou")
          }}</div>
          <kui-table-page
            ref="tablePage1"
            style="padding: 0 16px"
            :items="sItems"
            :data-obj="dataObj"
            :show-small-pagi="false"
            :show-pagi="false"
            :is-test="true"
          />
        </div>
      </kui-dialog>
    </kui-layout>
  </page-wrapper>
</template>
<script lang="ts" setup>
  import { getCurrentInstance, ref, reactive, computed, onMounted, nextTick } from "vue";
  import { getApiList } from "./url.config";
  import { intersectionBy } from "lodash-es";
  import { PERMISSIONS } from "../../../permissions";
  import { useRoute } from "vue-router";

  import { useI18n } from "@szkingdom.koca/template/hooks";
  const { t } = useI18n();

  const route = useRoute();

  const instance = getCurrentInstance()?.proxy;

  const { $http, $confirm, $message } = instance;

  const apiList = getApiList(instance);

  const appName = ref();
  const loading1 = ref(false);
  const listLoading = ref(false);
  const appList = ref([]);
  const addList = ref([]);
  const filterList = ref([]);
  const selectAppKey = ref("");
  const visible = ref(false);
  const showVisible = ref(false);

  const fieldArr = [
    {
      title: t("api.appAccess.jiben_xinxi"),
      propArr: ["appName", "appKey", "serviceName"],
    },
  ];

  const formProp = {
    "is-test": true,
    "test-suffix": "form",
    model: {
      appKey: "",
      apiCodeOrName: "",
    },
    labelWidth: null,
    itemWidth: null,
    items: [
      {
        mold: "input",
        prop: "apiCodeOrName",
        label: t("api.appAccess.jiekou_mingcheng_huo_daima"),
        width: 300,
        clearable: true,
      },
    ],
  };

  const authFormProp = {
    "is-test": true,
    "test-suffix": "form",
    resetNum: 8,
    model: {
      appName: "",
      appKey: "",
      apiCodeOrName: "",
      apiUri: "",
      apiType: "",
    },
    labelWidth: 80,
    itemWidth: null,
    items: [
      {
        mold: "input",
        prop: "appName",
        label: t("api.appAccess.yingyong_mingcheng"),
        disabled: true,
      },
      {
        mold: "input",
        prop: "appKey",
        label: "appKey",
        disabled: true,
      },
      {
        mold: "input",
        prop: "apiCodeOrName",
        label: t("api.appAccess.jiekou_xinxi"),
        placeholder: t("api.appAccess.qing_shuru_jiekou_mingcheng"),
        clearable: true,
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
  };

  const sItems1 = [
    {
      prop: "appName",
      label: t("api.appAccess.yingyong_mingcheng") + ":",
    },
    {
      prop: "appKey",
      label: "appKey:",
    },
    {
      prop: "serviceName",
      label: t("api.appAccess.fuwu_mingcheng") + ":",
    },
  ];

  const sModel = reactive({
    appName: "",
    appKey: "",
    serviceName: "",
  });

  const tableProp = {
    "is-test": true,
    deleteKey: ["appKey", "serviceId"],
    btns: [
      {
        key: "add",
        text: t("api.appAccess.yingyong_shouquan"),
        icon: "kui-icon-plus",
        click: authApp,
        "is-test": true,
        "test-id": "authApp",
        auth: PERMISSIONS["InterfaceAuthManage:auth"],
      },
    ],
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
      {
        type: "button",
        fixed: "right",
        minWidth: 140,
        btns: [
          {
            key: "delete",
            text: t("api.general.shanchu"),
            click: deleteTable,
          },
        ],
      },
    ],
  };

  const dataObj = ref({
    data: [],
  });
  const dataObj1 = ref({
    data: [],
  });

  const showItems = [
    {
      prop: "appId",
      label: t("api.appAccess.jiekou_ID"),
    },
    {
      prop: "apiName",
      label: t("api.appAccess.jiekou_mingcheng"),
    },
    {
      prop: "apiCode",
      label: t("api.appAccess.jiekou_daima"),
    },
    {
      prop: "apiVersion",
      label: t("api.appAccess.jiekou_banben"),
    },
    {
      prop: "apiUri",
      label: "URL",
    },
    {
      prop: "apiType",
      label: t("api.appAccess.jiekou_leixin"),
      dict: "API_API_TYPE",
    },
    {
      prop: "apiTokenCat",
      label: t("api.appAccess.TOKEN_fenlei"),
      minWidth: 120,
      dict: "API_TOKEN_CATE",
    },
    {
      prop: "creator",
      label: t("api.general.chuangjian_ren"),
    },
    {
      prop: "createTime",
      label: t("api.general.chuangjian_shijian"),
    },
  ];

  const sItems = [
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
      label: "URL",
    },
    {
      prop: "apiType",
      label: t("api.appAccess.jiekou_leixin"),
      dict: "API_API_TYPE",
    },
    {
      type: "button",
      fixed: "right",
      btns: [
        {
          key: "delete",
          text: t("api.general.shanchu"),
          click: deleteSelectedInter,
        },
      ],
    },
  ];

  const authTableProp = {
    "is-test": true,
    showSmallPagi: false,
    class: "auth-table",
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
        label: "URL",
      },
      {
        prop: "apiType",
        label: t("api.appAccess.jiekou_leixin"),
        dict: "API_API_TYPE",
      },
      {
        type: "button",
        fixed: "right",
        btns: [
          {
            key: "addInterface",
            text: t("api.general.tianjia"),
            click: addInterface,
          },
        ],
      },
    ],
  };

  const getPermissions = computed(() => ({
    query: PERMISSIONS["InterfaceAuthManage:query"],
    delete: PERMISSIONS["InterfaceAuthManage:delete"],
  }));

  onMounted(() => {
    appName.value = "";
    getSelectList();
  });

  const page = ref();

  function deleteTable(row) {
    $confirm(
      `${t("api.appAccess.tip1_pianduan1")}【${row.apiName}】${t(
        "api.appAccess.tip1_pianduan2",
      )}${t("api.appAccess.tip1_pianduan3")}`,
      `${t("api.appAccess.shanchu_shouquan")}`,
      { type: "warning" },
    )
      .then(() => {
        $http
          .delete(apiList.deleteAuthedInterface, {
            appKey: selectAppKey.value,
            apiCode: row.apiCode,
          })
          .then(() => {
            $message.success(t("api.general.shanchu_chenggong") as any);
            page.value.formQueryPage(1);
          });
      })
      .catch(() => {});
  }

  const authTitle = ref("");
  /**
   * 确认新增授权
   */
  async function okDrawer() {
    const list = [];
    filterList.value.forEach((item) => list.push(item.apiCode));
    if (authTitle.value === t("api.appAccess.xinzeng_yingyong_shouquan") && !list.length) {
      $message({
        type: "warning",
        message: t("api.appAccess.tip2") as any,
      });
      return;
    }
    await $http.post(apiList.authApp, {
      appKey: selectAppKey.value,
      apiCodes: list,
    });
    $message({
      type: "success",
      message: t("api.appAccess.yingyong_shouquan_chenggong") as any,
    });
    page.value.formQueryPage(1);
    cancelDrawer();
  }

  const page1 = ref();
  /**
   * 取消新增授权
   */
  function cancelDrawer() {
    nextTick(() => {
      dataObj.value = { data: [] };
      authFormProp.items[2].disabled = false;
      filterList.value = [];
      addList.value = [];
    });
    page1.value.formPage.formEl.resetFields();
    visible.value = false;
  }

  function deleteSelectedInter(row) {
    filterList.value = filterList.value.filter((item) => {
      return item.apiCode !== row.apiCode;
    });
    dataObj.value = {
      data: filterList.value,
    };
  }

  function addInterface(row) {
    addList.value.push(row);
    filterList.value = intersectionBy(addList.value, "apiCode");
    dataObj.value = {
      data: filterList.value,
    };
  }

  function authApp() {
    authTitle.value = t("api.appAccess.xinzeng_yingyong_shouquan") as string;
    visible.value = true;
    appList.value.forEach((item) => {
      if (item.appKey === selectAppKey.value) {
        authFormProp.model.appName = item.appName;
        authFormProp.model.appKey = item.appKey;
      }
    });
  }

  const showServiceId = ref(null);
  const tablePage2 = ref();

  function queryPage(pageNum, pageSize) {
    loading1.value = true;
    $http
      .post(apiList.pageAuthedInterface, {
        pageNum,
        pageSize,
        serviceId: showServiceId,
        appKey: selectAppKey.value,
      })
      .then((res) => {
        tablePage2.value.loadData(res.data, res.total, pageNum, pageSize);
        loading1.value = false;
      })
      .catch((msg) => {
        loading1.value = false;
        $message({
          type: "error",
          message: msg,
        });
      });
  }
  function listClick(item) {
    selectAppKey.value = formProp.model.appKey = item.appKey;
    page.value.formQueryPage(1);
  }

  async function searchApp() {
    listLoading.value = true;
    let res = null;
    try {
      res = await $http.post(apiList.getAllAppList, { appKeyOrName: appName.value });
    } catch (e) {
      listLoading.value = false;
    }
    appList.value = res?.data || [];
    listLoading.value = false;
  }

  async function getSelectList() {
    await searchApp();
    if (route.query.appKey) {
      selectAppKey.value = route.query.appKey;
    } else {
      selectAppKey.value = appList.value.length ? appList.value[0].appKey : "";
    }
    formProp.model.appKey = selectAppKey.value;
    page.value.formQueryPage(1);
  }

  const tooltip = ref();
  function handleMouseEnter(e) {
    if (e.currentTarget.scrollWidth > e.currentTarget.clientWidth) {
      tooltip.value.showTip(e.target);
    }
  }
  function handleMouseLeave() {
    tooltip.value.hideTip();
  }
</script>
<style lang="scss" scoped>
  .drawer :deep(.el-drawer__body) {
    overflow: auto;
  }
  .appList {
    padding: 16px 0;
    .list-title {
      width: 100%;
      padding-bottom: 10px;
      border-bottom: 1px solid #eceef4;
    }
    .list-content {
      .list-content-item {
        position: relative;
        height: 30px;
        line-height: 30px;
        border-radius: 4px;
        width: 100%;
        padding-left: 5px;
        cursor: pointer;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;
        &:first-child {
          margin-top: 5px;
        }
        &:last-child {
          margin-bottom: 5px;
        }
        &:hover {
          background-color: #f5f7fa;
          color: #000;
        }
        .toolTip {
          position: absolute;
          bottom: 10px;
          background-color: #eceef4;
        }
        &.is-current {
          color: var(--primary-color);
          background-color: rgb(240, 247, 255);
        }
      }
    }
  }
</style>
<style>
  .el-table.auth-table {
    height: auto !important;
  }
</style>
