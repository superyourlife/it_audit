<template>
  <div class="role-column">
    <kui-page
      ref="pageRef"
      :title="t('user.role.juese_kongzhi_lie')"
      :op-type="false"
      :query-url="queryRoleColumn"
      :add-url="addRoleColumn"
      :upd-url="saveRoleColumn"
      :del-url="deleteRoleColumn"
      del-type="delete"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
    >
    </kui-page>
  </div>
</template>
<script lang="ts" setup>
  import { onMounted, ref, watchEffect } from "vue";
  import getApiList from "./url.config";
  import { useI18n, useGlobal } from "@szkingdom.koca/template/hooks";
  const { $http } = useGlobal();
  const { t } = useI18n();
  const pageRef = ref();

  const addRoleColumn = getApiList.addRoleColumn;
  const deleteRoleColumn = getApiList.deleteRoleColumn;
  const saveRoleColumn = getApiList.saveRoleColumn;
  const queryRoleColumn = getApiList.queryRoleColumn;
  const queryRoleInfo = getApiList.queryRoleInfo;
  const formProp = {
    items: [
      {
        mold: "input",
        prop: "roleNo",
        label: t("user.role.juese_bianhao"),
      },
      {
        mold: "input",
        prop: "roleName",
        label: t("user.role.juese_mingcheng"),
      },
    ],
  };
  const tableProp = {
    showHeader: true,
    items: [
      {
        prop: "roleNo",
        label: t("user.role.juese_bianhao"),
        sortable: true,
      },
      {
        prop: "roleName",
        label: t("user.role.juese_mingcheng"),
      },
      {
        prop: "tableName",
        label: t("user.role.xitong_jiekou"),
      },
      {
        prop: "columnList",
        label: t("user.role.pingbi_ziduan"),
        showOverflowTooltip: true,
      },
      {
        type: "button",
        width: "240px",
        btns: [],
      },
    ],
  };
  const dialogProp = {
    items: [
      {
        mold: "",
        prop: "id",
      },
      {
        mold: "select",
        prop: "roleName",
        label: t("user.role.juese_mingcheng"),
        options: [],
        labelKey: "roleName",
        valueKey: "roleName",
        required: true,
        labelWidth: 125,
        itemWidth: 360,
      },
      {
        mold: "input",
        prop: "roleNo",
        label: t("user.role.juese_bianhao"),
        editFlag: "3",
        required: true,
        labelWidth: 125,
        itemWidth: 360,
      },
      {
        mold: "input",
        prop: "tableName",
        label: t("user.role.xitong_jiekou"),
        required: true,
        labelWidth: 125,
        itemWidth: 360,
      },
      {
        mold: "input",
        prop: "columnList",
        label: t("user.role.pingbi_ziduan"),
        required: true,
        labelWidth: 125,
        itemWidth: 360,
        placeholder: t("user.role.pingbiziduan_placeholder"),
      },
    ],
  };
  watchEffect(() => {
    if (pageRef.value) {
      const { dialogProp } = pageRef.value;
      const index = dialogProp.items.findIndex((item) => {
        return item.prop === "roleName";
      });
      const selectRole = dialogProp.items[index].options.filter((item) => {
        return item.roleName === dialogProp.model.roleName;
      });
      if (selectRole?.length) {
        dialogProp.model.roleNo = selectRole[0].roleNo;
      }
    }
  });
  function getRoleInfo() {
    $http["post"](queryRoleInfo, {}).then((res) => {
      const { dialogProp } = pageRef.value;
      const index = dialogProp.items.findIndex(function (item) {
        return item.prop === "roleName";
      });
      dialogProp.items[index].options = res.data;
    });
  }
  onMounted(() => {
    getRoleInfo();
  });
</script>
<style lang="scss" scoped>
  .role-column {
    padding: 10px;
    background-color: #f1f5f8;
    width: 100%;
    height: 600px;
  }
</style>
