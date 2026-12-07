<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <kui-layout is-block>
      <kui-page ref="Page" :is-block="false" :form-prop="formProp" :table-prop="tableProp" />
    </kui-layout>
  </page-wrapper>
</template>

<script lang="ts" setup name="Formgroups">
  import { useI18n } from "@szkingdom.koca/template/hooks";

  const { t } = useI18n();
  const formProp = {
    simpleGroups: true,
    hideNum: 6,
    items: [
      {
        prop: "userCode",
        label: "客户类型",
      },
      {
        mold: "select",
        prop: "userStatus",
        label: "客户简称",
        options: [
          { value: "0", label: "正常" },
          { value: "1", label: "冻结" },
        ],
      },
      {
        prop: "userName",
        label: "机构简称",
      },
      {
        mold: "select",
        prop: "idType1",
        label: "机构类型",
        options: [{ value: "00", label: "身份证" }],
      },
      {
        mold: "select",
        prop: "idType2",
        label: "投资类型",
        options: [{ value: "00", label: "身份证" }],
      },
      {
        mold: "select",
        prop: "idType3",
        label: "合作状态",
        options: [{ value: "00", label: "身份证" }],
      },
      {
        mold: "select",
        prop: "idType4",
        label: "客户标签",
        options: [{ value: "00", label: "身份证" }],
      },
      {
        prop: "idCode",
        label: "月份",
        mold: "date",
        type: "month",
      },
      {
        prop: "sex",
        mold: "select",
        label: "大行业",
        options: [
          { value: "0", label: "男" },
          { value: "1", label: "女" },
        ],
      },
      {
        prop: "sex2",
        mold: "select",
        label: "小行业",
        options: [
          { value: "0", label: "男" },
          { value: "1", label: "女" },
        ],
      },
      {
        prop: "address",
        label: "地址",
      },
    ],
    fieldArr: [
      {
        title: "",
        propArr: ["userCode", "userStatus", "userName", "idType1", "idType2", "idType3"],
      },
      {
        title: "融资及财顾",
        propArr: ["idType4", "idCode", "sex", "sex2", "address"],
      },
    ],
  };
  const tableProp = {
    items: [
      {
        prop: "userCode",
        label: t("user.role.juese_bianhao"),
        sortable: true,
        required: true,
        editFlag: "1",
        minWidth: 120,
        labelWidth: 108,
        // itemWidth: "280px",
        rules: { valid: "num[1,8]" },
      },
      {
        prop: "userStatus",
        label: t("user.role.juese_mingcheng"),
        required: true,
        minWidth: 120,
        // itemWidth: "280px",
        labelWidth: 108,
        rules: [{ valid: "chEnNum[1,32]" }],
      },
      {
        mold: "select",
        prop: "userName",
        label: t("user.role.juese_leixing"),
        required: true,
        minWidth: 120,
        // itemWidth: "280px",
        labelWidth: 108,
        dict: "ROLE_TYPE",
      },
      {
        mold: "select",
        prop: "idType1",
        label: t("user.role.juese_zhuangtai"),
        required: true,
        sortable: true,
        minWidth: 120,
        // itemWidth: "280px",
        labelWidth: 108,
        dict: "ROLE_STATUS",
      },
      {
        prop: "idType2",
        label: t("user.role.beizhu_xinxi"),
        minWidth: 200,
        mold: "textarea",
        colspan: 2,
        // itemWidth: "280px",
        labelWidth: 108,
        maxlength: 64,
        showWordLimit: true,
        rules: { valid: "length[1,64]" },
      },
    ],
  };
</script>
