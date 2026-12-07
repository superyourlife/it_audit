<template>
  <ui-com-collapse :title="t('datasourceMeta.basicInfo.title')">
    <ui-com-meta-form
      ref="formRef"
      :form-model="theme.form"
      :form-items="basicFormItems"
      :form-disabled="theme.action === 'V'"
      :select-readonly="theme.action === 'V'"
    />
  </ui-com-collapse>
</template>

<script setup lang="ts">
  import { inject, ref, watch } from "vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import * as api from "@/projects/admin-datasource-meta/api/api.js";

  const theme: any = inject("theme");
  const { t } = useI18n();
  const category = ref("");

  const basicFormItems = computed(() => {
    // console.log(theme)
    return [
      {
        type: "kui-select",
        prop: "connectionId",
        label: t("datasourceMeta.basicInfo.connectionId"),
        required: true,
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          options: theme.value.conlist,
          filterable: true,
          placeholder: t("datasourceMeta.basicInfo.selectPlaceholder"),
          labelKey: "name",
          valueKey: "id",
        },
        event: {
          "select-change": (val, item) => {
            theme.value.form["metaDataPartitionEntities"] = [];
            theme.value.form["metaDataKeyEntities"] = [];
            theme.value.form["metaDataColumnEntities"] = [];
            category.value = item.category;
            theme.value.form["location"] = "";
            if (item.category === "16")
              theme.value.form["location"] = "hdfs://ip:8020/user/hive/warehouse/库名.db/表名";
            theme.value.form["category"] = item.category;
          },
        },
      },
      {
        type: "kui-input",
        prop: "name",
        label: t("datasourceMeta.basicInfo.name"),
        required: true,
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          maxlength: 128,
          "show-word-limit": true,
          "chchar-unit": 4,
          placeholder: t("datasourceMeta.basicInfo.placeholderName"),
        },
      },
      {
        type: "kui-input",
        label: t("datasourceMeta.basicInfo.chineseName"),
        prop: "chineseName",
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          maxlength: 128,
          "show-word-limit": true,
          "chchar-unit": 4,
          placeholder: t("datasourceMeta.basicInfo.placeholderChineseName"),
        },
      },
      {
        type: "kui-select",
        label: t("datasourceMeta.basicInfo.type"),
        required: true,
        prop: "type",
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          placeholder: t("datasourceMeta.basicInfo.selectTypePlaceholder"),
          dict: "DATASOURCE_STORAGE_TYPE",
        },
      },
      {
        type: "kui-input",
        prop: "schemaName",
        label: t("datasourceMeta.basicInfo.schemaName"),
        required: true,
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          placeholder: t("datasourceMeta.basicInfo.placeholderSchemaName"),
        },
      },
      {
        type: "kui-input",
        prop: "location",
        label: t("datasourceMeta.basicInfo.location"),
        required: category.value === "16",
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          placeholder: t("datasourceMeta.basicInfo.placeholderLocation"),
          // tips: 'hdfs://ip:8020/user/hive/warehouse/库名.db/表名'
        },
      },
      {
        type: "kui-select",
        prop: "fieldDelim",
        label: t("datasourceMeta.basicInfo.fieldDelim"),
        required: category.value === "16",
        labelEllipsis: true,
        labelTooltip: true,
        props: {
          dict: "SEPARATOR",
          placeholder: t("datasourceMeta.basicInfo.placeholderFieldDelim"),
          // labelKey: 'dictItemName',
          // valueKey: 'dictItemName',
          "label-separater": null,
          filterable: true,
          "allow-create": true,
          //'fetch-suggestions': querySearchAsync,
        },
      },
    ];
  });

  const formRef = ref();

  watch(
    () => category.value,
    () => {
      queryTypes();
    },
  );

  const queryTypes = () => {
    if (category.value === "") {
      theme.value.fltTypeOps = [];
    } else {
      httpClient
        .post(api.dataTypeConfigQueryAll, { category: category.value })
        .then((res) => {
          theme.value.fltTypeOps = [...res.data];
        })
        .catch(() => {
          theme.value.fltTypeOps = [];
        });
    }
  };

  const getValid = async () => {
    let result = false;
    await (formRef.value as any).validate((valid) => {
      result = valid;
    });
    return result;
  };

  defineExpose({
    category,
    getValid,
  });
</script>

<style lang="scss" scoped></style>
