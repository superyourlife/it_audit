<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      :title="pageTitle"
      :query-url="queryPageLogSummary"
      :form-prop="formProp"
      :remote-pagi="true"
      :table-prop="tableProp"
      :trans-query-data="transQueryData"
    />
    <LogDetailView v-model:visible="visible" :model="detail" :loading="loading" />
    <ComparePage v-model:visible="visible1" :model="detail1" :loading="loading1" />
  </page-wrapper>
</template>
<script lang="ts" setup name="LogSummary">
  import { ref, reactive, getCurrentInstance, shallowRef } from "vue";
  import LogDetailView from "./LogDetailView.vue";
  import ComparePage from "./ComparePage.vue";
  import { getApiList } from "./url.config";
  const ApiList = getApiList();
  const operateResultOptions = [
    { label: "失败", value: "0" },
    { label: "成功", value: "1" },
  ];
  const pageTitle = "流水记录";
  const pageRef = ref();
  const { proxy } = getCurrentInstance()!;
  const { queryPageLogSummary, getDict } = ApiList;
  const visible = ref(false);
  const visible1 = ref(false);
  const loading = ref(false);
  const loading1 = ref(false);
  const detail = shallowRef({});
  const detail1 = shallowRef({});
  const formProp = reactive({
    resetNum: 1,
    model: { menuCodeList: [] },
    items: [
      { label: "接口名称", prop: "apiName", clearable: true },
      { label: "接口编号", prop: "apiCode", clearable: true },
      { label: "操作用户", prop: "operateUser", clearable: true },
      {
        label: "操作日期",
        prop: "operateDate",
        clearable: true,
        labelTooltip: true,
        mold: "date",
        type: "datetimerange",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYY-MM-DD HH:mm:ss",
      },
      {
        label: "操作耗时/ms",
        prop: "operateTime",
        clearable: true,
        prepend: { text: "大于" },
        append: { text: "ms" },
      },
      {
        label: "操作结果",
        prop: "operateResult",
        clearable: true,
        mold: "select",
        options: operateResultOptions,
      },
      {
        label: "操作类型",
        prop: "operateType",
        clearable: true,
        options: [],
        labelKey: "dictItemName",
        valueKey: "dictItem",
        mold: "select",
      },
      {
        label: "业务类型",
        prop: "bizType",
        dict: "ADMIN_BIZ_LOG_BIZ_TYPE",
        minWidth: "130px",
        clearable: true,
        mold:"select",
      },
      { label: "备注1", prop: "remark1",clearable: true,},
      { label: "备注2", prop: "remark2",clearable: true,},
    ],
  });
  const tableProp = reactive({
    items: [
      { label: "接口名称", prop: "apiName", minWidth: "130px" },
      { label: "接口编号", prop: "apiCode", minWidth: "130px" },
      { label: "操作用户", prop: "operateUser" },
      { label: "操作日期", prop: "operateDate", minWidth: "180px", labelTooltip: true },
      { label: "操作耗时/ms", prop: "operateTime", minWidth: "180px" },
      { label: "操作结果", prop: "operateResult", mold: "select", options: operateResultOptions },
      {
        label: "操作类型",
        prop: "operateType",
        options: [],
        labelKey: "dictItemName",
        valueKey: "dictItem",
      },
      { label: "IP地址", prop: "operateIp", minWidth: "130px" },
      { label: "MAC地址", prop: "operateMac", minWidth: "130px" },
      { label: "描述文本", prop: "descriptionText", minWidth: "130px" },
      { label: "日志流水号", prop: "logSerialNo", minWidth: "130px" },
      {
        label: "业务类型",
        prop: "bizType",
        dict: "ADMIN_BIZ_LOG_BIZ_TYPE",
        minWidth: "130px",
        mold:"select",
      },
      { label: "备注1", prop: "remark1"},
      { label: "备注2", prop: "remark2"},
      {
        fixed: "right",
        width: "200px",
        type: "button",
        btns: [
          { type: "text", key: "page", text: "查看页面", click: handleViewPage },
          { type: "text", text: "查看明细", click: handleViewDetail },
        ],
        btnFilter: btnFilter,
      },
    ],
  });

  async function handleViewDetail(row) {
    try {
      loading.value = true;
      visible.value = true;
      detail.value = row || {};
    } catch (err) {
      console.log(err);
    } finally {
      loading.value = false;
    }
  }
  function btnFilter(row, btn) {
    if (btn.key === "page") {
      if (row.detailPagePath == "") {
        btn.disabled = true;
      }
    }
    return true;
  }
  async function handleViewPage(row) {
    try {
      loading1.value = true;
      visible1.value = true;
      detail1.value = row || {};
    } catch (err) {
      console.log(err);
    } finally {
      loading1.value = false;
    }
  }

  async function onInit() {
    const [p1] = await Promise.all([
      proxy!.$http.post(getDict, {
        dictCode: "ADMIN_BIZ_LOG_API_TYPE",
        dictItemName: "",
        dictItem: "",
        pageNum: 0,
        pageSize: 0,
      }),
    ]);
    tableProp.items.forEach((item) => {
      if (item.prop === "operateType") {
        item.options = p1.data;
      }
    });
    formProp.items.forEach((item) => {
      if (item.prop === "operateType") {
        item.options = p1.data;
      }
    });
  }

  function transQueryData(data) {
    const [startDate, endDate] = data.operateDate || ["", ""];
    data.startDate = startDate;
    data.endDate = endDate;
    delete data.operateDate;
  }

  onInit();
</script>
