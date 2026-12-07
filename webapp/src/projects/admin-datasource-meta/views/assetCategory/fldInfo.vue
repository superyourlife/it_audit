<template>
  <ui-com-collapse :title="t('datasourceMeta.fieldInfo.title')">
    <!-- <div style="height: 300px"> -->
    <ui-com-table
      ref="tableRef"
      class="editClass"
      :data="theme.form.metaDataColumnEntities"
      :columns="columns"
      :height="300"
      :createButtonText="t('datasourceMeta.kace.xinzenyihang')"
      :create-button="theme.action !== 'V'"
      @on-create-click="handleAddRow"
    />
    <!-- </div> -->
    <ui-com-form
      v-if="contentVisible"
      ref="orderFormRef"
      :visible="contentVisible"
      :title="t('datasourceMeta.fieldInfo.title')"
      :form-model="form"
      :form-items="formItems"
      :action="theme.action"
      @on-submit="handleConfirm"
      @on-cancel="handleCancel"
    />
  </ui-com-collapse>
</template>

<script setup name="fldInfo" lang="ts">
  import { inject, onMounted, reactive, ref, resolveComponent } from "vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import { cloneDeep } from "lodash-es";
  import { SYS_PAGE_CONST } from "@/projects/admin-datasource-meta/config/system_const";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { getApiList } from "../../api/url.config";

  const theme: any = inject("theme");
  const { t } = useI18n();

  const contentVisible = ref(false);
  const tableRef = ref();
  const orderFormRef = ref();
  const dictOptions = ref([]);
  const flag = ref("A");
  const idx = ref(0);

  const form = reactive({
    name: "",
    type: "",
    chineseName: "",
    columnLength: "",
    columnPrecision: "",
    lengthNecessary: "2",
    precisionNecessary: "2",
    allowNull: "1",
  });

  const formItems = computed(() => {
    return [
      {
        type: "kui-input",
        prop: "name",
        label: t("datasourceMeta.fieldInfo.name"),
        required: true,
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          placeholder: t("datasourceMeta.fieldInfo.placeholderName"),
          maxlength: 128,
          "show-word-limit": true,
          "chchar-unit": 4,
        },
      },
      {
        type: "kui-select",
        prop: "type",
        label: t("datasourceMeta.fieldInfo.type"),
        required: true,
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          options: theme.value.fltTypeOps,
          labelKey: "columnType",
          valueKey: "columnType",
          placeholder: t("datasourceMeta.basicInfo.selectPlaceholder"),
        },
        event: {
          "select-change": (val, item) => {
            form.lengthNecessary = item.lengthNecessary;
            form.precisionNecessary = item.precisionNecessary;
          },
        },
      },
      {
        type: "kui-input",
        prop: "chineseName",
        label: t("datasourceMeta.fieldInfo.chineseName"),
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          placeholder: t("datasourceMeta.fieldInfo.placeholderChineseName"),
          maxlength: 128,
          "show-word-limit": true,
          "chchar-unit": 4,
        },
      },
      {
        type: "kui-input",
        prop: "columnLength",
        label: t("datasourceMeta.fieldInfo.columnLength"),
        required: form.lengthNecessary === "1",
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          type: "Number",
          placeholder: t("datasourceMeta.fieldInfo.placeholderLength"),
          maxlength: 32,
        },
      },
      {
        type: "kui-input",
        prop: "columnPrecision",
        label: t("datasourceMeta.fieldInfo.columnPrecision"),
        required: form.precisionNecessary === "1",
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          type: "Number",
          placeholder: t("datasourceMeta.fieldInfo.placeholderPrecision"),
          maxlength: 32,
        },
      },
      {
        type: "kui-switch",
        prop: "allowNull",
        label: t("datasourceMeta.fieldInfo.allowNull"),
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          "active-text": t("datasourceMeta.fieldInfo.yes"),
          "inactive-text": t("datasourceMeta.fieldInfo.no"),
          "active-value": "1",
          "inactive-value": "2",
        },
      },
    ];
  });

  const handleAddRow = () => {
    const temp = {
      name: "",
      type: "",
      chineseName: "",
      columnLength: "",
      columnPrecision: "",
      lengthNecessary: "2",
      precisionNecessary: "2",
      allowNull: "1",
    };
    for (const key in temp) {
      form[key] = temp[key];
    }
    contentVisible.value = true;
    flag.value = "A";
    idx.value = 0;
  };

  const handleDelete = (row, index) => {
    theme.value.form.metaDataColumnEntities.splice(index, 1);
  };
  const renderDicCode = (h, { row }) => {
    return h(resolveComponent("kui-select"), {
      modelValue: row.dictCode,
      labelKey: "dictName",
      valueKey: "dictCode",
      options: dictOptions.value,
      // 'remote-options-url': this.ApiUrl.metadataDictList,
      // remote: true,
      "use-virtual": true,
      style: {
        width: "100%",
      },
      clearable: true,
      ["onUpdate:modelValue"]: (val) => {
        row.dictCode = val;
      },
    });
  };
  onMounted(() => {
    // console.log(theme.value.form.name);
    queryDictOptions();
  });
  const queryDictOptions = (query) => {
    if (query) return;
    httpClient.post(getApiList().metadataDictList, { dictName: query }).then((res) => {
      dictOptions.value = res.data;
    });
  };
  const handleUpdate = (row, index) => {
    for (const key in form) {
      form[key] = row[key];
    }
    contentVisible.value = true;
    flag.value = "U";
    idx.value = index;
  };

  const handleConfirm = () => {
    (orderFormRef.value as any).validate((valid) => {
      if (valid) {
        if (flag.value === "A") {
          theme.value.form.metaDataColumnEntities.push(cloneDeep(form));
        }
        if (flag.value === "U") {
          theme.value.form.metaDataColumnEntities.splice(idx.value, 1, cloneDeep(form));
        }
        contentVisible.value = false;
      } else {
        ElMessage({
          message: t("datasourceMeta.fieldInfo.checkData"),
          type: "info",
        });
      }
    });
  };

  const handleCancel = () => {
    contentVisible.value = false;
  };

  const getValid = async () => {
    let flag0 = false;
    if (theme.value.form.metaDataColumnEntities.length === 0) {
      ElMessage.info(t("datasourceMeta.fieldInfo.fieldNotEmpty"));
      return flag0;
    }
    // const tableEl = tableRef.value as any;
    // const { result } = await tableEl.validate;
    if (!flag0) {
      flag0 = true;
    } else {
      ElMessage.info(t("datasourceMeta.fieldInfo.partitionInfoRequired"));
    }
    return flag0;
  };

  const renderallowNull = (h, { row }) => {
    return h(resolveComponent("kui-switch"), {
      modelValue: row.allowNull,
      "active-text": t("datasourceMeta.fieldInfo.yes"),
      "inactive-text": t("datasourceMeta.fieldInfo.no"),
      "active-value": "1",
      "inactive-value": "2",
      style: {
        height: "1rem",
      },
      disabled: theme.value.action === "V",
      // props: {
      //   'inner-active-text': '是',
      //   'inner-inactive-text': '否',
      //   'active-value': '1',
      //   'inactive-value': '2',
      // },
      onChange: (val) => {
        row.allowNull = val;
      },
    });
  };

  const renderTableBtns = (h, { row, $index }) => {
    return [
      h(resolveComponent("kui-button"), {
        type: "text",
        icon: "kui-icon-edit",
        tip: t("datasourceMeta.catalogue.edit"),
        disabled: theme.value.action === "V",
        style: {
          "font-size": "14px",
        },
        onClick: () => {
          handleUpdate(row, $index);
        },
      }),
      h(resolveComponent("kui-button"), {
        type: "text",
        icon: SYS_PAGE_CONST.STYLE.BTN_DEL_CIRCLE_ICON,
        tip: t("datasourceMeta.catalogue.delete"),
        disabled: theme.value.action === "V",
        color: "red",
        style: {
          "font-size": "16px",
        },
        onClick: () => {
          handleDelete(row, $index);
        },
      }),
    ];
  };

  const columns = computed(() => {
    return [
      {
        type: "index",
        align: "center",
        label: t("datasourceMeta.fieldInfo.index"),
        width: "90",
      },
      {
        prop: "name",
        label: t("datasourceMeta.fieldInfo.name"),
        align: "center",
        minWidth: "150",
      },
      {
        prop: "chineseName",
        label: t("datasourceMeta.fieldInfo.chineseName"),
        align: "center",
        minWidth: "160",
      },
      {
        prop: "type",
        label: t("datasourceMeta.fieldInfo.type"),
        align: "center",
        minWidth: "150",
      },
      {
        prop: "allowNull",
        label: t("datasourceMeta.fieldInfo.allowNull"),
        align: "center",
        minWidth: "180",
        render: renderallowNull,
      },

      {
        prop: "dictCode",
        label: t("datasourceMeta.fieldInfo.dictCode"),
        align: "center",
        minWidth: "180",
        visible: theme.value.form.name.substring(0, 4).toLowerCase() === "dwd_",
        render: renderDicCode,
      },
      {
        prop: "columnLength",
        label: t("datasourceMeta.fieldInfo.columnLength"),
        align: "center",
        minWidth: "120",
      },
      {
        prop: "columnPrecision",
        label: t("datasourceMeta.fieldInfo.columnPrecisionFull"),
        align: "center",
        minWidth: "180",
      },
      {
        prop: "operation",
        label: t("datasourceMeta.catalogue.operation"),
        width: "90",
        fixed: "right",
        align: "center",
        visible: theme.value.action !== "V",
        render: renderTableBtns,
      },
    ];
  });
  defineExpose({
    getValid,
  });
</script>

<style lang="scss" scoped>
  .editClass {
    margin-bottom: 10px;
  }
</style>
