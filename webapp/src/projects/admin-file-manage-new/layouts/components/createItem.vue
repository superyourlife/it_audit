<!-- 创建项目弹窗 -->
<template>
  <kui-dialog :title="dialogTitle" v-model="visible" class="create-item-dlg w-[500px] h-[318px]">
    <template #default v-if="showAddMember">
      <div class="mb-14px flex justify-between">
        <span class="color-#00000099">将授予「{{ "KOCA信创团队" }}」项目中的所有文件权限</span>
        <DropSelect v-model="auth" :options="options" />
      </div>
      <userList />
    </template>
    <template #default v-else>
      <div class="color-#00000099 mb-14px"> 在「{{ "KOCA信创团队" }}」中创建新项目 </div>
      <kui-input v-model="itemName" placeholder="请输入项目名称" width="100%" class="mb-16px" />
      <div class="item-kinds_wrapper">
        <div
          :class="['item-kind', { 'is-active': kind.name == currentKind }]"
          v-for="kind in itemKinds"
          :key="kind.name"
          @click="currentKind = '公开项目'"
        >
          <div>
            <img />
            {{ kind.name }}
          </div>
          <div class="text-12px color-#00000066 mt-10px">
            {{ kind.remark }}
          </div>
        </div>
      </div>
    </template>
    <template #footer> <kui-button-group :btns="btns" /> </template>
  </kui-dialog>
</template>
<script lang="ts" setup>
  import { computed, ref, getCurrentInstance } from "vue";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import { userList } from "./index.ts";
  import DropSelect from  "/@/projects/admin-file-manage-new/components/DropSelect.tsx";
  enum ITEM_KIND {
    公开项目 = 1,
    私密项目 = 0,
  }

  const { createItem } = ApiList;
  const { $http, $message } = getCurrentInstance()?.proxy as any;
  const emit = defineEmits([ "refreshTeam","treeNode","setListData"]);
  const visible = ref(false);
  const showAddMember = ref(false);

  const currentKind = ref("公开项目");
  const dialogTitle = computed(() => (showAddMember.value ? "添加成员" : "创建团队项目"));

  const itemKinds = [
    {
      name: "公开项目",
      remark: "团队成员、被授权访客可访问",
    },
    {
      name: "私密项目(开发中，敬请期待)",
      remark: "指定成员、被授权访客可访问",
    },
  ];

  const itemName = ref("");
  const btns = computed(() => [
    {
      text: "取消",
      type: "default",
      click: () => {
        visible.value = false;
      },
    },
    {
      text: "创建",
      disabled: !itemName.value,
      click: () => handleCreateItem(),
    },
  ]);

  const auth = ref(0);
  const options = [
    {
      label: "可编辑",
      value: 0,
    },
    {
      label: "可查看",
      value: 1,
    },
    {
      label: "可管理",
      value: 2,
    },
  ];

  const spaceInfo = ref({});
  const open = (data) => {
    visible.value = true;
    spaceInfo.value = data;
    itemName.value = "";
  };

  const handleCreateItem = async () => {
    if (currentKind.value == "私密项目") {
      showAddMember.value = true;
    } else {
      await $http.post(createItem, {
        spaceCode: spaceInfo.value.spaceCode,
        projectName: itemName.value,
        projectType: ITEM_KIND[currentKind.value],
      });
      visible.value = false;
      $message.success("创建团队项目成功");
      emit("refreshTeam",true)
    }
  };

  defineExpose({
    open,
  });
</script>
<style lang="scss" scoped>
  .item-kinds_wrapper {
    display: flex;
  }
  .item-kind {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 218px;
    height: 94px;
    background: #ffffff;
    border-radius: 3px;
    border: 1px solid #e0e1e4;
    cursor: pointer;
    & + .item-kind {
      margin-left: 16px;
    }
    &.is-active {
      background: rgba(0, 102, 255, 0.04);
      border: 1px solid var(--kui-color-primary);
    }
  }
</style>
<style lang="scss">
  .create-item-dlg.kui-dialog {
    .el-dialog__header {
      padding-bottom: 0 !important;
    }
    .el-dialog__body {
      padding: 20px 24px 0 24px !important;
    }
    .el-dialog__footer{
      padding: 20px 24px 25px 24px !important;
    }
  }
</style>
