<template>
  <input-button
    icon="kui-icon-group"
    class="mt-8px"
    :mold-props="{ modelValue: displayValue, showTooltip: true, variant: 'fill' }"
    @btnClick="openDialog"
  />
  <!-- <kui-button :icon="Group" type="default" @click="openDialog" class="mt-8px" /> -->
  <kui-dialog
    v-model="dialogVisible"
    destroy-on-close
    title="选择处理人"
    :width="1302"
    :ok-callback="okCallback"
    @open="dialogOpen"
    @closed="closeDialog"
  >
    <div class="assign-wrap">
      <kui-tabs v-model="paneActive" type="card" :panes="panes" />
      <kui-transfer
        v-if="paneActive === 'u'"
        v-model="assigneeSel"
        class="assignee-transfer"
        :data="assigneeList"
        :titles="['可选人员', '已选人员']"
      >
        <template #default="{ option }">
          <span class="assign-icon" :style="{ background: getColorByFirstChar(option.label) }">
            {{ getFirstCharacter(option.label) }}
          </span>
          <kui-ellipsis :content="option.label"></kui-ellipsis>
        </template>
      </kui-transfer>
      <kui-transfer
        v-if="paneActive === 'r'"
        v-model="roleSel"
        class="assignee-transfer"
        :data="roleList"
        :titles="['可选角色', '已选角色']"
      >
        <template #default="{ option }">
          <span class="assign-icon" :style="{ background: getColorByFirstChar(option.label) }">
            {{ getFirstCharacter(option.label) }}
          </span>
          <kui-ellipsis :content="option.label"></kui-ellipsis>
        </template>
      </kui-transfer>
      <kui-tree
        v-show="paneActive === 'o'"
        ref="treeRef"
        node-key="id"
        show-checkbox
        :data="orgList"
        :props="treeDefaultProps"
        :default-checked-keys="defaultCheckedkeys"
      />
    </div>
  </kui-dialog>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, ref, watch } from "vue";
  import {
    getColorByFirstChar,
    getFirstCharacter,
  } from "/@/projects/admin-workflow-new/utils/common";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { InputButton } from "../index.ts";

  const emit = defineEmits(["set-assignee"]);
  const props = defineProps({
    assigneeData: {
      type: Array,
      default: () => [],
    },
    // 公式中的选人对应的处理人类型的id，只允许选择一人或者一个机构或者一个角色
    singleId: {
      type: String,
      default: "",
    },
    argKey: {
      type: String,
      default: "",
    },
  });

  const { $message, $http } = getCurrentInstance()?.proxy!;
  const dialogVisible = ref(false);
  // tabs
  const panes = ref<any>([]);
  const paneActive = ref("u"); // u:人员  || r： 角色 || o： 机构

  // 完成人-人员
  const assigneeList = ref<any>([]);
  const assigneeSel = ref<any>([]);

  // 完成人-角色
  const roleList = ref<any>([]);
  const roleSel = ref<any>([]);

  // 完成人-机构
  const treeRef = ref();
  const treeDefaultProps = { children: "children", label: "name" };
  const orgList = ref<any>([]);
  const defaultCheckedkeys = ref<any>([]);

  const displayValue = ref("");

  const backFill = (newValue: any) => {
    if (Array.isArray(newValue) && newValue.length > 0) {
      // 回填数据
      assigneeSel.value = newValue
        .filter((item: any) => item.groupType === "u")
        .map((item: any) => item.id);

      roleSel.value = newValue
        .filter((item: any) => item.groupType === "r")
        .map((item: any) => item.id);

      defaultCheckedkeys.value = newValue
        .filter((item: any) => item.groupType === "o")
        .map((item: any) => item.id);

      displayValue.value = newValue.map((item: any) => item.name).join(",");
    } else {
      displayValue.value = "";
    }
  };

  watch(
    () => props.assigneeData,
    (newValue: any) => {
      backFill(newValue);
    },
    { immediate: true, deep: true },
  );

  const okCallback = () => {
    // 人员
    const selUList = assigneeList.value
      .filter((item: any) => assigneeSel.value.indexOf(item.value) !== -1)
      .map((item: any) => ({ id: item.value, name: item.label, groupType: "u" }));

    // 角色
    const selRList = roleList.value
      .filter((item: any) => roleSel.value.indexOf(item.value) !== -1)
      .map((item: any) => ({ id: item.value, name: item.label, groupType: "r" }));

    // 机构
    const checkedList = treeRef.value.getCheckedNodes(true);
    const selOList = checkedList.map((item: any) => ({
      id: item.id,
      name: item.name,
      groupType: item.groupType,
    }));

    // 合并
    const selList = [...selUList, ...selRList, ...selOList];
    // 如果有singleId的时候只允许选择一项
    if (props.singleId && selList.length > 1) {
      $message.warning("只允许选取一个人员/角色/机构");
      return;
    }

    displayValue.value = selList.map((item: any) => item.name).join(",");

    emit("set-assignee", "org", selList, props.singleId, props.argKey);
    closeDialog();
  };

  const closeDialog = () => {
    setTimeout(() => {
      paneActive.value = "u";
      assigneeSel.value = [];
      roleSel.value = [];
      dialogVisible.value = false;
    });
  };
  const openDialog = () => {
    backFill(props.assigneeData);
    dialogVisible.value = true;
  };

  // 获取完成人数据-组织机构选择
  const getOrgList = async () => {
    const res: any = await $http.get(ApiList.groups);
    assigneeList.value = res.data.u.map((item: any) => ({
      value: item.id,
      label: item.name,
    }));
    roleList.value = res.data.r.map((item: any) => ({
      value: item.id,
      label: item.name,
    }));
    orgList.value = res.data.o;
  };

  // 获取用户的类型
  const getGroupTypes = async () => {
    const res: any = await $http.get(ApiList.groupTypes);
    // 图标映射
    const iconMap = {
      u: "kui-icon-user", // 人员
      r: "kui-icon-member-set", // 角色
      o: "kui-icon-office-building", // 机构
    };
    panes.value = res.data.map((item: any) => ({
      name: item.id,
      label: item.name,
      icon: iconMap[item.id],
    }));
  };

  function dialogOpen() {
    getGroupTypes();
    getOrgList();
  }
</script>

<style scoped lang="scss">
  :deep(.assignee-transfer .el-transfer-panel) {
    width: calc(50% - 28px);
  }

  :deep(.assignee-transfer .el-transfer-panel .el-transfer-panel__item) {
    width: 30%;
    margin-top: 10px;
    display: inline-block !important;
  }

  :deep(.assignee-transfer .el-transfer-panel__body .el-checkbox__label) {
    // width: 146px;
    display: flex;
  }

  :deep(.assignee-transfer .el-transfer-panel__body .el-checkbox__label .el-image) {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    vertical-align: middle;
    margin: 0 10px;
  }

  :deep(.assignee-transfer .el-transfer-panel__body .el-checkbox__label .assign-icon) {
    flex: 0 0 32px;
    width: 32px;
    height: 32px;
    text-align: center;
    border-radius: 50%;
    margin: 0 10px;
    color: #fff;
  }

  :deep(.assignee-transfer .el-transfer-panel__body .el-checkbox__label .kui-ellipsis) {
    flex: 1;
    max-width: calc(100% - 52px);
  }

  :deep(
      .assignee-transfer
        .el-transfer-panel__body
        .el-checkbox__input.is-checked
        + .el-checkbox__label
    ) {
    color: var(--el-text-color-regular);
  }
</style>
