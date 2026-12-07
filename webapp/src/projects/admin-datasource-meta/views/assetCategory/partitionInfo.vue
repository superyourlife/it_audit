<template>
  <ui-com-collapse :title="t('datasourceMeta.partitionInfo.title')">
    <ui-com-table
      ref="tableRef"
      style="width: 100%"
      class="editClass"
      :data="theme.form.metaDataPartitionEntities"
      :columns="columns"
      use-virtual
      table-edit
      :edit-rules="rules"
      :edit-config="{ trigger: 'click', mode: 'cell', showIcon: true }"
      :create-button="theme.action !== 'V'"
      :createButtonText="t('datasourceMeta.kace.xinzenyihang')"
      @on-create-click="handleAddRow"
    />
  </ui-com-collapse>
</template>

<script setup name="partitionInfo" lang="ts">
  import { inject, ref, resolveComponent } from "vue";
import { useI18n } from '@szkingdom.koca/template/hooks';
  import { ElMessage } from "element-plus";
  import { SYS_PAGE_CONST } from "@/projects/admin-datasource-meta/config/system_const";

  const theme: any = inject("theme");
  const { t } = useI18n();

  const rules = ref({
    columns: [{ required: true, message: t('datasourceMeta.partitionInfo.required') }],
  });

  const tableRef = ref();

  const handleAddRow = () => {
    const temp = { columns: "", partitionDesc: "" };
    theme.value.form.metaDataPartitionEntities.push(temp);
  };

  const renderTableBtns = (h, { row, $index }) => {
    return [
      h(resolveComponent("kui-button"), {
        type: "text",
        icon: SYS_PAGE_CONST.STYLE.BTN_DEL_CIRCLE_ICON,
        tip: t('datasourceMeta.catalogue.delete'),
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

  const handleDelete = (row, index) => {
    theme.value.form.metaDataPartitionEntities.splice(index, 1);
  };

  const renderName = (h, { row }) => {
    if (theme.value.category === "16") {
      return h(resolveComponent("kui-input"), {
        modelValue: row.columns,
        disabled: theme.value.action === "V",
        style: {
          width: "100%",
        },
        onInput: (value) => {
          row.columns = value;
        },
      });
    } else {
      return h(resolveComponent("kui-select"), {
        // props: {
        modelValue: row.columns,
        options: theme.value.form.metaDataColumnEntities,
        valueKey: "name",
        labelKey: "name",
        disabled: theme.value.action === "V",
        // },
        style: {
          width: "100%",
        },
        onInput: (value) => {
          row.columns = value;
        },
        onSelectChange: (value) => {
          row.columns = value;
        },
      });
    }
  };

  const renderValue = (h, { row }) => {
    return h(resolveComponent("kui-input"), {
      // props: {
      autofocus: true,
      modelValue: row.partitionDesc,
      // },
      style: {
        width: "100%",
      },
      onInput: (value) => {
        row.partitionDesc = value;
      },
    });
  };

  const getValid = async () => {
    let flag = true;
    // const tableEl = tableRef.value;
    await theme.value.form.metaDataPartitionEntities.map((item) => {
      if (!item.columns) flag = false;
    });
    // const { result } = await tableEl.validate;
    if (flag) {
      // flag = true;
    } else {
      // console.log(flag, theme.value.form.metaDataPartitionEntities);
      ElMessage.info(t('datasourceMeta.partitionInfo.requiredInfo'));
    }

    return flag;
  };

  const columns = ref([
    {
      type: "index",
      align: "center",
      label: t('datasourceMeta.indicatorDict.number'),
      width: 100,
    },
    {
      prop: "columns",
      label: t('datasourceMeta.partitionInfo.columns'),
      align: "center",
      minWidth: "200",
      formItem: theme.value.action === "V" ? null : {},
      editRender: { autofocus: "el-input__inner" },
      render: renderName,
    },
    {
      prop: "partitionDesc",
      label: t('datasourceMeta.partitionInfo.partitionDesc'),
      align: "center",
      minWidth: "120",
      formItem: theme.value.action === "V" ? null : {},
      editRender: { autofocus: "el-input__inner" },
      render: renderValue,
    },
    {
      prop: "operation",
      label: t('datasourceMeta.catalogue.operation'),
      width: "90",
      align: "center",
      formItem: theme.value.action === "V" ? null : {},
      editRender: { autofocus: "el-input__inner" },
      render: theme.value.action === "V" ? null : renderTableBtns,
    },
  ]);

  defineExpose({
    getValid,
  });
</script>

<style lang="scss" scoped>
  .editClass {
    margin-bottom: 10px;
  }
</style>
