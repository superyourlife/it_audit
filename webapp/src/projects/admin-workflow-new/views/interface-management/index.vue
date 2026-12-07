<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      title="接口管理"
      :query-url="apiList.beanQuerypage"
      :add-url="apiList.beanAdd"
      :upd-url="apiList.beanUpdate"
      remote-pagi
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
    />
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, ref } from "vue";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { beanList } from "./emum";

  const { proxy } = getCurrentInstance()!;
  const pageRef = ref();

  const formProp = {
    "is-test": true,
    "test-suffix": "form",
    labelWidth: 68,
    model: { createTime: null },
    items: [
      {
        prop: "beanId",
        label: "接口名称",
        labelWidth: 70,
      },
      {
        prop: "beanName",
        label: "中文说明",
        labelWidth: 70,
      },
      {
        mold: "select",
        prop: "beanType",
        clearable: true,
        label: "类型",
        options: beanList,
        labelWidth: 70,
      },
      {
        mold: "date",
        type: "datetimerange",
        prop: "createTime",
        itemWidth: 440,
        inputWidth: 355,
        label: "创建时间",
        format: "YYYY-MM-DD HH:mm:ss",
        valueFormat: "YYYY-MM-DDTHH:mm:ss.sssZ",
        defaultTime: [new Date(), new Date()],
        clearable: true,
        maxlength: 32,
        labelWidth: 70,
      },
    ],
  };

  const tableProp = {
    "is-test": true,
    tableProp: {
      rowKey: "id",
    },
    items: [
      {
        prop: "beanId",
        label: "接口名称",
      },
      {
        prop: "beanName",
        label: "中文说明",
      },
      {
        prop: "type",
        label: "类型",
        mold: "kui-select",
        moldProps: {
          options: beanList,
          opts: beanList,
        },
        opts: beanList,
        options: beanList,
      },
      {
        prop: "description",
        label: "描述",
      },
      {
        prop: "createTime",
        label: "创建时间",
      },
      {
        prop: "updateTime",
        label: "修改时间",
      },
      {
        type: "button",
        btns: [{ key: "delete", text: "删除", click: deleteClick }],
      },
    ],
  };
  async function deleteClick(row) {
    await (proxy as any)?.$http.post(apiList.beanBatchdelete, [row.id]);
    (proxy as any)?.$message.success("删除成功");
    pageRef.value.queryPage();
  }

  const dialogProp = {
    "is-test": true,
    form: {
      colNum: 1,
    },
    items: [
      {
        prop: "id",
        label: "ID",
        itemVisible: false,
        rules: { valid: "numEn_[1,32]" },
      },
      {
        prop: "beanId",
        label: "接口名称",
        required: true,
        rules: { valid: "numEn_[1,64]" },
      },
      {
        prop: "beanName",
        label: "中文说明",
        required: true,
        rules: { valid: "length[1,32]" },
      },
      {
        mold: "select",
        prop: "type",
        label: "类型",
        options: beanList,
      },
      {
        prop: "description",
        label: "描述",
      },
    ],
  };
</script>
