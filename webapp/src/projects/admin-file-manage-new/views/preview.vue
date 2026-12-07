<template>
    <iframe :src="iframeSrc" class="iframe-style" />
</template>

<script setup lang="ts">
  import {onMounted, ref } from "vue";
  import { useRouter } from "vue-router";
  const router = useRouter();
  const iframeSrc = ref("")
  onMounted(()=>{
    const currentRoute = router.currentRoute.value;
    iframeSrc.value  = currentRoute?.query?.link;
  })
</script>

<style lang="scss" scoped>
.iframe-style{
  width:100vw;
  height:100vh;
}
</style>
