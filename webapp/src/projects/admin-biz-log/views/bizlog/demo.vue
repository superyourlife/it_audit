<template>
  <kui-form ref="model" v-model="modelDemo" disabled>
    <kui-form-item label="角色编号" prop="roleNo">
      <div v-if="modelDemo.oldValue.roleNo">
        <kui-input v-model="modelDemo.oldValue.roleNo" />
        <kui-icon color="#333" class="mg-5">
          <Right />
        </kui-icon>
      </div>
      <kui-input v-model="modelDemo.newValue.roleNo" />
    </kui-form-item>
    <kui-form-item label="角色名称" prop="roleName">
      <div v-if="modelDemo.oldValue.roleName">
        <kui-input v-model="modelDemo.oldValue.roleName" />
        <kui-icon color="#333" class="mg-5">
          <Right />
        </kui-icon>
      </div>
      <kui-input v-model="modelDemo.newValue.roleName" />
    </kui-form-item>
    <kui-form-item label="角色类型" prop="roleType">
      <div v-if="modelDemo.oldValue.roleType">
        <kui-select
          v-model="modelDemo.oldValue.roleType"
          :options="[
            { label: '超级管理员', value: '0' },
            { label: '管理员', value: '1' },
          ]"
        />
        <kui-icon class="mg-5">
          <Right />
        </kui-icon>
      </div>
      <kui-select
        v-model="modelDemo.newValue.roleType"
        :options="[
          { label: '超级管理员', value: '0' },
          { label: '管理员', value: '1' },
        ]"
      />
    </kui-form-item>
    <kui-form-item label="角色状态" prop="roleStatus">
      <div v-if="modelDemo.oldValue.roleNo">
        <kui-select
          v-model="modelDemo.oldValue.roleNo"
          :options="[
            { label: '正常', value: '0' },
            { label: '注销', value: '1' },
          ]"
        />
        <kui-icon class="mg-5">
          <Right />
        </kui-icon>
      </div>
      <kui-select
        v-model="modelDemo.newValue.roleNo"
        :options="[
          { label: '正常', value: '0' },
          { label: '注销', value: '1' },
        ]"
      />
    </kui-form-item>
    <kui-form-item label="备注信息" prop="remark">
      <div v-if="modelDemo.oldValue.remark">
        <kui-input v-model="modelDemo.oldValue.remark" />
        <kui-icon class="mg-5">
          <Right />
        </kui-icon>
      </div>
      <kui-input v-model="modelDemo.newValue.remark" />
    </kui-form-item>
  </kui-form>
</template>

<script setup>
  import { Right } from "@szkingdom.koca/icons-vue";
  import { computed } from "vue";

  const props = defineProps(["model"]);
  const modelDemo = computed({
    get() {
      return props.model;
    },
  });
</script>
<style lang="scss" scoped>
  .mg-5 {
    margin: 0 30px;
  }
</style>
