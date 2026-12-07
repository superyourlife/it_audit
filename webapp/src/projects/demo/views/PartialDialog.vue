<template>
  <page-wrapper fixedHeight contentFullHeight title="对话框使用示例">
    <kui-space>
      {{ time }}
      <kui-time-range v-model="time" />
      <kui-button @click="reset">重置</kui-button>
      <kui-button @click="dialogVisible = true">内容全屏</kui-button>
      <kui-button @click="dialogVisible5 = true">全屏</kui-button>
      <kui-button @click="dialogVisible2 = true">基础</kui-button>
      <kui-button @click="dialogVisible3 = true">定高对话框</kui-button>
      <kui-button @click="dialogVisible4 = true">no footer对话框</kui-button>
      <kui-button @click="dialogVisible6 = true">嵌套对话框</kui-button>
    </kui-space>
    <kui-dialog v-model="dialogVisible" class="test-full" fullcontent title="我是对话框标题">
      我是一个遮住内容区域的对话框
      <div class="bg-red h-800px"></div>
    </kui-dialog>
    <kui-dialog v-model="dialogVisible2" title="我是一个普通的对话框" append-to-body>
      <kui-form v-model="form">
        <kui-form-item label="模板名称" prop="name" required>
          <kui-input placeholder="请输入模板名称" />
        </kui-form-item>
        <kui-form-item label="name" prop="age" required>
          <kui-input placeholder="请输入模板名称" />
        </kui-form-item>
      </kui-form>
    </kui-dialog>

    <kui-dialog
      v-model="dialogVisible3"
      class="new-page"
      title="组件 - 新增"
      width="1170px"
      height="715px"
    >
      <template #default>
        <div class="h-600px bg-green"></div>
        <div class="h-600px bg-red"></div>
      </template>
    </kui-dialog>

    <kui-dialog v-model="dialogVisible4" :showFooter="false" title="我是对话框标题">
      我是一个没有footer的对话框
      <div class="bg-red h-500px"></div>
      <div class="h-600px bg-green"></div>
    </kui-dialog>

    <kui-dialog v-model="dialogVisible5" fullscreen title="我是对话框标题">
      我是一个全屏的对话框
      <div class="bg-red h-500px"></div>
      <div class="h-600px bg-green"></div>
    </kui-dialog>

    <kui-dialog v-model="dialogVisible6" fullscreen title="我是对话框标题">
      我是一个有嵌套对话框的对话框
      <kui-button @click="dialogVisible7 = true">嵌套对话框</kui-button>

      <kui-dialog v-model="dialogVisible7" title="我是对话框标题">
        我是一个嵌套的对话框
        <kui-form v-model="form">
          <kui-form-item label="模板名称" prop="name" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="name" prop="age" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="模板名称" prop="name" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="name" prop="age" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="模板名称" prop="name" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="name" prop="age" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="模板名称" prop="name" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
          <kui-form-item label="name" prop="age" required>
            <kui-input placeholder="请输入模板名称" />
          </kui-form-item>
        </kui-form>
      </kui-dialog>
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { ref } from "vue";
  const dialogVisible = ref(false);
  const dialogVisible2 = ref(false);
  const dialogVisible3 = ref(false);
  const dialogVisible4 = ref(false);
  const dialogVisible5 = ref(false);
  const dialogVisible6 = ref(false);
  const dialogVisible7 = ref(false);

  const time = ref("");

  const reset = () => {
    time.value = "now-1h";
  };

  const form = ref({
    name: "",
    age: "",
  });
</script>

<style lang="scss" scoped>
  .new-page .el-dialog__body {
    padding: 0 !important;
  }
</style>
