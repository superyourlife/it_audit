<template>
  <div class="menu-tree-header mb-1 px-2 py-1.5">
    <span>菜单分配</span>
    <kui-dropdown :items="items" @command="handleCommand">
      <kui-icon><MoreFilled /></kui-icon>
    </kui-dropdown>
  </div>
  <kui-tree
    ref="treeRef"
    :loading="menuLoading"
    :data="menuData"
    :label-width="300"
    node-key="menuId"
    :props="{ label: (data) => `${data.menuId}-${data.menuName}` }"
    show-checkbox
    :cascade="false"
    :default-expanded-keys="['root']"
    test-id="menuTree"
    :is-test="true"
    :check-strictly="checkStrictly"
  />
</template>
<script lang="ts" setup>
  import { MoreFilled } from "@szkingdom.koca/icons-vue";
  import { ref } from "vue";

  defineProps({
    menuData: {
      type: Array,
      default: () => [],
    },
    menuLoading: {
      type: Boolean,
      default: false,
    },
  });

  const items = [
    {
      label: "选择全部",
      value: "选择全部",
    },
    {
      label: "取消选择",
      value: "取消选择",
    },
    {
      label: "展开全部",
      value: "展开全部",
      divided: true,
    },
    {
      label: "折叠全部",
      value: "折叠全部",
    },
    {
      label: "层级关联",
      value: "层级关联",
      divided: true,
    },
    {
      label: "层级独立",
      value: "层级独立",
    },
  ];

  const treeRef = ref();
  const checkStrictly = ref(false);
  const handleCommand = (command) => {
    switch (command) {
      case "选择全部":
        treeRef.value.checkedAll();
        break;
      case "取消选择":
        treeRef.value.setCheckedKeys([], false);
        break;
      case "展开全部":
        Object.values(treeRef.value.nodesMap.value).forEach((node) => (node.expanded = true));
        break;
      case "折叠全部":
        Object.values(treeRef.value.nodesMap.value).forEach((node) => (node.expanded = false));
        break;
      case "层级关联":
        checkStrictly.value = false;
        break;
      case "层级独立":
        checkStrictly.value = true;
        break;
    }
  };

  defineExpose({
    treeRef,
  });
</script>
<style lang="scss" scoped>
  .menu-tree-header {
    display: flex;
    align-items: center;
    color: rgba(0 0 0 / 85%);
    font-size: 16px;
    font-weight: 500;
    cursor: pointer;
    border-bottom: 1px solid #eee;
    i {
      transform: rotate(90deg);
    }
  }
</style>
