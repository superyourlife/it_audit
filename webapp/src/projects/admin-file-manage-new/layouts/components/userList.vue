<template>
  <div class="user-list_wrapper">
    <kui-input
      v-model="searchStr"
      :prefix-icon="Search"
      placeholder="搜索成员"
      width="100%"
      class="mb-6px"
    />
    <div class="user-list">
      <kui-checkbox v-model="checkAll" label="全部成员" class="color-#6C7481FF" />
      <kui-checkbox v-for="(user, index) in userList" :key="user.name">
        <div :class="['user-avatar', `color-${index % 3}`]">{{ user.name.substring(0, 1) }}</div>
        <div>{{ user.name }}</div>
      </kui-checkbox>
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { ref } from "vue";
  import { Search } from "@szkingdom.koca/icons-vue";

  const searchStr = ref("");
  const userList = [
    {
      name: "李林",
    },
    {
      name: "王飞",
    },
    {
      name: "刘香",
    },
    {
      name: "王飞",
    },
  ];
</script>
<style lang="scss" setup>
  .user-list {
    display: flex;
    flex-direction: column;
    .kui-checkbox {
      height: 28px;
      margin: 7px 0;
    }
    .el-checkbox__label {
      display: flex;
      align-items: center;
    }
    .user-avatar {
      width: 28px;
      height: 28px;
      margin-right: 10px;
      line-height: 28px;
      border-radius: 50%;
      text-align: center;
      color: #ffffff;
      font-weight: 500;
      &.color-0 {
        background: linear-gradient(270deg, #9a89ff, #b3a5ff 100%);
      }
      &.color-1 {
        background: linear-gradient(270deg, #a2b1d7, #b0bee0 100%);
      }
      &.color-2 {
        background: linear-gradient(270deg, #2ecae4 0%, #8cdce9);
      }
    }
  }
</style>
