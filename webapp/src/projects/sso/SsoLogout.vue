<template>
  <div class="sso-logout">正在退出系统...</div>
</template>

<script lang="ts" setup name="SsoLogout">
  import { onMounted } from "vue";
  import { useRouter } from "vue-router";

  const router = useRouter();

  onMounted(() => {
    // CAS 退出地址尚未提供，先回到已加入白名单的普通登录页。
    router.replace("/login");
  });
</script>

<style scoped>
  .sso-logout {
    display: flex;
    min-height: 100vh;
    align-items: center;
    justify-content: center;
  }
</style>
