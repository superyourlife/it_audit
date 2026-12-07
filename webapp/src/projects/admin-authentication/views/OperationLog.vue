<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      :title="t('authentication.caozuo_rizhi')"
      :height="contentHeight"
      :query-url="getApiList.eventlogList"
      remote-pagi
      :form-prop="formProp"
      :table-prop="tableProp"
    >
      <template #expand="{ row }">
        <kui-sform
          :sub-title="getTitle(row)"
          :style-sub-title="{ color: '#000000', fontSize: '15px' }"
          :style-item="{ textAlign: 'center' }"
          label-suffix=":"
          :col-num="3"
          :items="items"
          :model="row"
        />
      </template>
    </kui-page>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { ref } from "vue";
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
  import { useDictStoreWithOut } from "@szkingdom.koca/template/store/modules";
  import getApiList from "./url.config";

  const dictStore = useDictStoreWithOut();
  const { t } = useI18n();
  const pageRef = ref();
  const queryParams = ref({
    eventType: "manager",
    operateType: "",
    resultType: "",
    // eventTime: [],
    startTime: "",
    endTime: "",
    resourceType: "",
    resourceId: "",
  });

  const getTitle = (row) => {
    const operate = dictStore.translate("EVENT_OPERATE_TYPE", row.operateType);
    const resource = dictStore.translate("EVENT_RESOURCE_TYPE", row.resourceType);
    const result = dictStore.translate("EVENT_OPERATE_RESULT_TYPE", row.resultType);
    return `${operate}${resource}${result}`;
  };

  const contentHeight = computed(() => usePageContext().contentHeight);

  const formProp = computed(() => ({
    "is-test": true,
    "test-suffix": "form",
    labelWidth: 68,
    resetNum: 10,
    model: queryParams,
    items: [
      {
        mold: "select",
        prop: "eventType",
        label: t("authentication.shijian_leixing"),
        dict: "EVENT_TYPE",
        labelWidth: 70,
      },
      {
        mold: "select",
        prop: "operateType",
        clearable: true,
        label: t("authentication.caozuo_leixing"),
        dict: "EVENT_OPERATE_TYPE",
        labelWidth: 70,
      },
      {
        mold: "select",
        prop: "resultType",
        clearable: true,
        label: t("authentication.caozuo_jieguo"),
        dict: "EVENT_OPERATE_RESULT_TYPE",
        labelWidth: 70,
      },
      {
        mold: "select",
        prop: "resourceType",
        clearable: true,
        label: t("authentication.ziyuan_leixing"),
        dict: "EVENT_RESOURCE_TYPE",
        labelWidth: 70,
      },
      {
        prop: "resourceId",
        clearable: true,
        label: t("authentication.ziyuan_ID"),
        labelWidth: 70,
      },
      {
        mold: "date",
        type: "datetimerange",
        itemWidth: 440,
        inputWidth: 355,
        startPlaceholder: t("authentication.kaishi_shijian"),
        endPlaceholder: t("authentication.jieshu_shijian"),
        label: t("authentication.caozuo_shijian"),
        prop: "eventTime",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYY-MM-DD HH:mm:ss",
        defaultTime: [new Date(), new Date()],
        clearable: true,
        maxlength: 32,
        labelWidth: 70,
        onChange: dateTimeRangeChange,
      },
    ],
  }));

  const tableProp = computed(() => ({
    "is-test": true,
    items: [
      { type: "expand" },
      {
        prop: "operateType",
        label: t("authentication.caozuo_leixing"),
        dict: "EVENT_OPERATE_TYPE",
      },
      {
        prop: "resourceType",
        label: t("authentication.ziyuan_leixing"),
        dict: "EVENT_RESOURCE_TYPE",
      },
      {
        prop: "resourceId",
        label: t("authentication.ziyuan_ID"),
      },
      {
        prop: "username",
        label: t("authentication.caozuo_yonghu"),
      },
      {
        prop: "clientIp",
        label: "IP",
      },
      {
        prop: "eventTime",
        label: t("authentication.shijian"),
      },
      {
        prop: "resultType",
        label: t("authentication.caozuo_jieguo"),
        dict: "EVENT_OPERATE_RESULT_TYPE",
      },
    ],
  }));

  const items = [
    { prop: "userNo", label: "用户ID" },
    { prop: "username", label: "用户名" },
    { prop: "clientIp", label: "用户IP" },
    { prop: "operateType", label: "操作类型", dict: "EVENT_OPERATE_TYPE" },
    { prop: "operateMode", label: "操作模式" },
    { prop: "resourceId", label: "资源ID" },
    { prop: "resourceName", label: "资源名称" },
    { prop: "resourceType", label: "资源类型", dict: "EVENT_RESOURCE_TYPE" },
    { prop: "eventTime", label: "时间" },
    { prop: "resultType", label: "结果", dict: "EVENT_OPERATE_RESULT_TYPE" },
    { prop: "resultMessage", label: "结果信息" },
    { prop: "userAgent", label: "User-Agent" },
  ];

  const dateTimeRangeChange = (data) => {
    queryParams.value.startTime = data[0];
    queryParams.value.endTime = data[1];
  };
</script>
