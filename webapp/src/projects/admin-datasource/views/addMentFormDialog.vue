<template>
  <ui-com-form
    ref="drawer"
    :visible="visibleEdit"
    class="drawer"
    :title="t('datasource.common.add') + t('datasource.common.linkInfo')"
    :form-model="{}"
    :form-items="[]"
    :show-cancel-btn="false"
    :drawer-transition="true"
    :show-ok-btn="false"
    @on-cancel="visibleEdit = false"
  >
    <!-- 新增/修改操作 -->
    <div class="content">
      <ment-form ref="mentFormRef" />
    </div>
    <template #btns>
      <div class="footer">
        <kui-button :type="null" @click="testConnect">{{ t('datasource.dataSource.testConnection') }}</kui-button>
      <kui-button @click="saveNew">{{ t('datasource.common.save') }}</kui-button>
      </div>
    </template>
  </ui-com-form>
</template>

<script setup name="mentFormAdd" lang="ts">
  import { defineEmits, onMounted, ref, watch } from "vue";
  import mentForm from "./sourceMentForm.vue";
  import { useI18n } from '@szkingdom.koca/template/hooks';
  const { t } = useI18n();

  const emit = defineEmits(["saveform"]);

  const visibleEdit = ref(false);
  const mentFormRef = ref(null);

  const testConnect = () => {
    (mentFormRef.value as any).testConnect();
  };

  const saveNew = () => {
    (mentFormRef.value as any).saveForm(() => {
      visibleEdit.value = false;
      emit("saveform");
    });
  };

  const changeShowStatus = (flag = false) => {
    visibleEdit.value = flag;
  };

  // Emit the 'saveform' event when visibleEdit changes to false
  watch(visibleEdit, (newVal) => {
    if (!newVal) {
      emit("saveform");
    }
  });

  // Mount the component
  onMounted(() => {
    if (mentFormRef.value as any) {
      (mentFormRef.value as any).changeShowStatus = changeShowStatus;
    }
  });

  defineExpose({
    changeShowStatus,
  });
</script>

<style lang="scss" scoped>
  .content {
    display: flex;
    justify-content: space-around;
  }
  .footer {
    padding: 10px;
  }
</style>
