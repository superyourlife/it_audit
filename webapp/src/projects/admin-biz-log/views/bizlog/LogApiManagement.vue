<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      :title="pageTitle"
      :query-url="queryPageLogApi"
      :add-url="addLogApi"
      :upd-url="modifyLogApi"
      :del-url="removeLogApi"
      :form-prop="formProp"
      :remote-pagi="true"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      :trans-del-data="transDelData"
      :trans-upd-data="transUpdData"
    />
  </page-wrapper>
</template>
<script lang="ts" setup name="LogApiManagement">
  import { ref, reactive, getCurrentInstance, computed,onMounted } from "vue";
  import { getApiList } from "./url.config";
  // 保留原有模块初始化和样式副作用。
  import "@szkingdom.koca/template/store";
  import "@szkingdom.koca/template/router";
  const { proxy } = getCurrentInstance()!;
  const pageTitle = "接口管理";
  const ApiList = getApiList();
  const recordFlagOptions = [
    { label: "关闭日志", value: "0" },
    { label: "开启日志", value: "1" },
    { label: "开启日志并记录响应值", value: "2" },
  ];
  const oldValueModeOptions = [
    { label: "接口查询", value: "0" },
    { label: "请求体附带", value: "1" },
  ];
  const pageRef = ref();
  const canBatchDelete = ref(false);
  const { queryPageLogApi, addLogApi, modifyLogApi, removeLogApi, getDict } = ApiList;
  const commonFields = reactive([
    {
      label: "所属模块",
      prop: "moduleCode",
      clearable: true,
      mold: "select",
      options: [],
      labelKey: "dictItemName",
      valueKey: "dictItem",
      minWidth: "130px",
    },
    {
      label: "接口类型",
      prop: "type",
      clearable: true,
      mold: "select",
      options: [],
      labelKey: "dictItemName",
      valueKey: "dictItem",
      minWidth: "130px",
    },
    {
      label: "旧值获取方式",
      prop: "oldValueMode",
      clearable: true,
      labelTooltip: true,
      minWidth: "130px",
      mold: "select",
      options: oldValueModeOptions,
    },
    {
      label: "旧值请求路径",
      prop: "oldValueApi",
      clearable: true,
      labelTooltip: true,
      minWidth: "130px",
    },
    {
      label: "页面路径",
      prop: "detailPagePath",
      labelTooltip: true,
      clearable: true,
      minWidth: "130px",
    },
    {
      label: "描述模板",
      prop: "descriptionTemplate",
    },
    {
      label: "日志开关",
      prop: "recordFlag",
      mold: "select",
      options: recordFlagOptions,
      labelTooltip: true,
    },
  ]);
  const formProp = reactive({
    resetNum: 1,
    items: [
      { label: "接口名称", prop: "apiName", clearable: true },
      { label: "接口编号", prop: "apiPath", clearable: true },
      {
        label: "所属模块",
        prop: "moduleCode",
        clearable: true,
        mold: "select",
        options: [],
        labelKey: "dictItemName",
        valueKey: "dictItem",
        minWidth: "130px",
      },
      {
        label: "接口类型",
        prop: "type",
        clearable: true,
        mold: "select",
        options: [],
        labelKey: "dictItemName",
        valueKey: "dictItem",
        minWidth: "130px",
      },
      {
        label: "业务类型",
        prop: "bizType",
        clearable: true,
        mold: "select",
        dict: "ADMIN_BIZ_LOG_BIZ_TYPE",
        minWidth: "130px",
      },
      { label: "备注1", prop: "remark1", clearable: true },
      { label: "备注2", prop: "remark2", clearable: true },
    ],
  });
  const tableProp = computed(() => ({
    items: [
      { type: "select" },
      { label: "接口名称", prop: "apiName", minWidth: "130px" },
      { label: "接口编号", prop: "apiPath", minWidth: "130px" },
      ...commonFields,
      { label: "修改用户", prop: "updateUser" },
      { label: "修改时间", prop: "updateTime", minWidth: "180px" },
      {
        label: "业务类型",
        prop: "bizType",
        dict: "ADMIN_BIZ_LOG_BIZ_TYPE",
        minWidth: "130px",
      },
      { label: "备注1", prop: "remark1"},
      { label: "备注2", prop: "remark2"},
      {
        type: "button",
        width: "120px",
        fixed: "right",
        btns: [],
      },
    ],
    btns: [
      { text: "批量删除", type: "danger", click: onBatchDelete, disabled: !canBatchDelete.value },
    ],
    onSelectionChange,
  }));

  const dialogProp = reactive({
    width: "780px",
    items: [
      { prop: "id", editFlag: "4" },
      { label: "接口名称", prop: "apiName", required: true, maxlength: 128 },
      { label: "接口路径", prop: "apiPath", required: true, maxlength: 256 },
      {
        label: "所属模块",
        prop: "moduleCode",
        mold: "select",
        options: [],
        labelKey: "dictItemName",
        valueKey: "dictItem",
        required: true,
      },
      {
        label: "接口类型",
        prop: "type",
        clearable: true,
        mold: "select",
        options: [],
        labelKey: "dictItemName",
        valueKey: "dictItem",
      },
      {
        label: "旧值获取方式",
        prop: "oldValueMode",
        labelTooltip: true,
        mold: "select",
        options: oldValueModeOptions,
        required: true,
      },
      {
        label: "旧值请求路径",
        prop: "oldValueApi",
        clearable: true,
        labelTooltip: true,
        maxlength: 256,
      },
      {
        label: "页面路径",
        prop: "detailPagePath",
        colspan: 2,
        labelTooltip: true,
        clearable: true,
        maxlength: 256,
      },
      {
        label: "日志开关",
        prop: "recordFlag",
        mold: "select",
        options: recordFlagOptions,
        labelTooltip: true,
        required: true,
      },
      {
        label: "业务类型",
        prop: "bizType",
        dict: "ADMIN_BIZ_LOG_BIZ_TYPE",
        minWidth: "130px",
        mold:"select",
        clearable: true,
      },
      { label: "备注1", prop: "remark1",clearable: true,},
      { label: "备注2", prop: "remark2",clearable: true,},
      {
        label: "描述模板",
        prop: "descriptionTemplate",
        mold: "textarea",
        colspan: 2,
        rows: 4,
      },
    ],
    addDefault: {
      recordFlag: "1",
    },
  });

  async function onInit() {
    const [p1, p2] = await Promise.all([
      proxy!.$http.post(getDict, {
        dictCode: "ADMIN_BIZ_LOG_MODULE_CODE",
        dictItemName: "",
        dictItem: "",
        pageNum: 0,
        pageSize: 0,
      }),
      proxy!.$http.post(getDict, {
        dictCode: "ADMIN_BIZ_LOG_API_TYPE",
        dictItemName: "",
        dictItem: "",
        pageNum: 0,
        pageSize: 0,
      }),
    ]);
    formProp.items.forEach((item: any) => {
      if (item.prop === "moduleCode") {
        item.options = p1.data;
      }
      if (item.prop === "type") {
        item.options = p2.data;
      }
    });
    tableProp.value.items.forEach((item: any) => {
      if (item.prop === "moduleCode") {
        item.options = p1.data;
      }
      if (item.prop === "type") {
        item.options = p2.data;
      }
    });
    dialogProp.items.forEach((item: any) => {
      if (item.prop === "moduleCode") {
        item.options = p1.data;
      }
      if (item.prop === "type") {
        item.options = p2.data;
      }
    });
  }

  async function onBatchDelete() {
    try {
      const { tableEl, tableProp } = pageRef.value;
      const selectedRows = tableEl.getSelectionRows();
      if (selectedRows.length > 0) {
        await proxy?.$confirm("确定删除吗？", `${pageTitle}-批量删除`, { type: "warning" });
        tableProp.loading = true;
        const idList = selectedRows.map((item) => item.id);
        await proxy?.$http.post(removeLogApi, { idList });
        proxy?.$message.success("删除成功");
        tableProp.loading = false;
        pageRef.value.formQueryPage();
      } else {
        proxy?.$message.warning("请选择要删除的数据");
      }
    } catch (err) {
      console.log(err);
    }
  }

  function transDelData(data) {
    data.idList = [data.id];
  }
  function transUpdData(data) {
      Object.keys(data).forEach(key => {
        if (data[key] === undefined) {
          data[key] = "";
        }
      });
    }

  function onSelectionChange(selectionList) {
    if (selectionList.length > 0) {
      canBatchDelete.value = true;
    } else {
      canBatchDelete.value = false;
    }
  }

  onMounted(()=>{
    onInit();
  })
</script>
