<template>
  <kui-drawer v-model="showBtnDrawer" :title="t('param.menuManager.anniu_quanxian')" size="640px">
    <kui-table :data="tableData" class="btn-table" :border="false">
      <kui-table-column :label="t('param.menuManager.quanxian_bianhao')" prop="menuId">
        <template #default="{ scope }">
          <span style="padding-left: 20px">{{ scope.row.menuId }}</span>
        </template>
      </kui-table-column>
      <kui-table-column :label="t('param.menuManager.anniu_mingcheng')" prop="menuName">
        <template #default="{ scope }">
          <span v-if="!scope.row.isEdit" style="padding-left: 20px">{{ scope.row.menuName }}</span>
          <kui-input v-else v-model="scope.row.menuName" width="140" style="padding-left: 10px" />
        </template>
      </kui-table-column>
      <kui-table-column :label="t('param.menuManager.quanxian_code')" prop="permissionAlias">
        <template #default="{ scope }">
          <span v-if="!scope.row.isEdit" style="padding-left: 20px">{{
            scope.row.permissionAlias
          }}</span>
          <kui-input
            v-else
            v-model="scope.row.permissionAlias"
            width="140"
            style="padding-left: 10px"
          />
        </template>
      </kui-table-column>
      <kui-table-column width="92">
        <template #default="{ scope }">
          <div v-if="!scope.row.isEdit">
            <kui-button
              :class="[scope.row.menuStatus === '0' ? 'kui-icon-unlock' : 'kui-icon-lock']"
              type="text"
              :title="
                scope.row.menuStatus === '0'
                  ? t('param.menuManager.qi_yong')
                  : t('param.menuManager.jin_yong')
              "
              @click="handleActive(scope.row)"
            />
            <kui-button
              class="kui-icon-edit"
              type="text"
              @click="handleEdit(scope.$index, scope.row)"
            />
          </div>
          <div v-else>
            <kui-button type="text" @click="handleSave(scope.$index)">{{
              t("param.menuManager.bao_cun")
            }}</kui-button>
            <kui-button
              type="text"
              icon="kui-icon-close"
              @click="handleCancel(scope.$index, scope.row)"
            />
          </div>
        </template>
      </kui-table-column>
    </kui-table>
    <div
      v-if="!addBtn"
      class="btn-footer"
      @click="
        addBtn = true;
        btnForm = { permissionAlias: '', menuName: '', menuId: '' };
      "
      ><i class="kui-icon-plus"></i>{{ t("param.menuManager.tianjia_anniu_quanxian") }}</div
    >
    <div v-else class="btn-form">
      <kui-form :model="btnForm">
        <kui-form-item prop="menuId">
          <kui-input v-model="btnForm.menuId" width="130" />
        </kui-form-item>
        <kui-form-item prop="menuName">
          <kui-input v-model="btnForm.menuName" width="130" />
        </kui-form-item>
        <kui-form-item prop="permissionAlias">
          <kui-input v-model="btnForm.permissionAlias" width="130" />
        </kui-form-item>
        <kui-form-item style="padding-left: 0">
          <kui-button type="text" @click="handleAdd">{{
            t("param.menuManager.ti_jiao")
          }}</kui-button>
          <kui-button class="kui-icon-close" type="text" width="28" @click="addBtn = false" />
        </kui-form-item>
      </kui-form>
    </div>
  </kui-drawer>
</template>
<script setup lang="ts">
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { computed, getCurrentInstance, ref } from "vue";

  import getApiList from "../url.config";
  const { t } = useI18n();
  const { proxy } = getCurrentInstance()!;
  const props = defineProps({
    modelValue: {
      type: Array,
      default: () => [],
    },
    curNode: {
      type: Object,
      default: () => ({}),
    },
  });
  const emit = defineEmits(["update:modelValue", "refreshData"]);
  const tableData = computed({
    get() {
      return props.modelValue;
    },
    set(val) {
      emit("update:modelValue", val);
    },
  });
  const showBtnDrawer = ref(false);

  const btnForm = ref({
    permissionAlias: "",
    menuName: "",
    menuId: "",
  });

  const handleActive = (row) => {
    row.menuStatus = row.menuStatus === "0" ? "1" : "0";
    const {
      loadType,
      menuIcon,
      menuId,
      menuName,
      menuStatus,
      menuType,
      menuUrl,
      parentMenu,
      permissionAlias,
      prevMenu,
      remark,
    } = row;
    const param = {
      loadType,
      menuIcon,
      menuId,
      menuName,
      menuStatus,
      menuType,
      menuUrl,
      parentMenu,
      permissionAlias,
      prevMenu,
      remark,
    };
    proxy?.$http.post(getApiList.updateMenuInfo, param).then(() => {
      emit("refreshData");
    });
  };
  const handleEdit = (index, row) => {
    row.oldPermissionAlias = row.permissionAlias;
    row.oldMenuName = row.menuName;
    (tableData.value as Array<Recordable>)[index].isEdit = true;
  };
  const handleCancel = (index, row) => {
    row.permissionAlias = row.oldPermissionAlias;
    row.menuName = row.oldMenuName;
    (tableData.value as Array<Recordable>)[index].isEdit = false;
  };
  const handleSave = (index) => {
    (tableData.value as Array<Recordable>)[index].isEdit = false;
    const {
      loadType,
      menuIcon,
      menuId,
      menuName,
      menuStatus,
      menuType,
      menuUrl,
      parentMenu,
      permissionAlias,
      prevMenu,
      remark,
    } = (tableData.value as Array<Recordable>)[index];
    const param = {
      loadType,
      menuIcon,
      menuId,
      menuName,
      menuStatus,
      menuType,
      menuUrl,
      parentMenu,
      permissionAlias,
      prevMenu,
      remark,
    };
    proxy?.$http.post(getApiList.updateMenuInfo, param).then(() => {
      emit("refreshData");
    });
  };
  const addBtn = ref(false);
  const handleAdd = () => {
    const defaultForm = {
      loadType: "0",
      menuIcon: "",
      menuStatus: "0",
      menuType: "2",
      menuUrl: "",
      parentMenu: props.curNode.menuId,
      prevMenu: "",
      remark: "",
    };
    proxy?.$http
      .post(getApiList.addMenuInfo, Object.assign({}, defaultForm, btnForm.value))
      .then(() => {
        addBtn.value = false;
        emit("refreshData");
      });
  };
  defineExpose({
    showBtnDrawer,
  });
</script>
<style lang="scss" scoped>
  :deep(.btn-table) {
    & .kui-table.el-table.el-table--mini.kui-table--easy .kui-button.kui-button--easy {
      width: 28px;
      .kui-icon-close {
        color: #66686c;
      }
    }
    &.el-table td.el-table__cell,
    &.el-table th.el-table__cell.is-leaf {
      border: none;
    }
    .el-table__inner-wrapper::before {
      background-color: transparent;
    }
  }

  .btn-footer {
    height: 32px;
    line-height: 32px;
    text-align: center;
    border: 1px dashed #b6babe;
    border-radius: 4px;
    & > i {
      color: #66686c;
      padding-right: 2px;
    }
  }
  .btn-form {
    .kui-form--easy.el-form--inline .el-form-item {
      margin: 8px 0px 8px 0px;
      padding: 0 23px 0 10px;
      .kui-button.kui-button--easy {
        padding: 4px 0px;
      }
    }
    .kui-icon-close {
      color: #66686c;
    }
  }
</style>
