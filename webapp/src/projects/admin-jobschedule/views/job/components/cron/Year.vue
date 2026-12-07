<template>
  <div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.every">
        每年
      </kui-radio>
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.cycle">
        周期从
      </kui-radio>
      <kui-number
        v-model="cycle.start"
        :min="2000"
        style="width: 150px"
        @change="type = TypeEnum.cycle"
      ></kui-number>
      <span style="margin-left: 5px; margin-right: 5px">至</span>
      <kui-number
        v-model="cycle.end"
        :min="2000"
        style="width: 150px"
        @change="TypeEnum.cycle"
      ></kui-number>
      年
    </div>
  </div>
</template>

<script setup lang="ts" name="Year">
  import { useModeModel, TypeEnum } from './useModeModel'
  const model = defineModel()
  const type = ref(TypeEnum.every)

  const cycle = ref<any>({
    // 周期
    start: new Date().getFullYear(),
    end: new Date().getFullYear(),
  });
  useModeModel('year', model, { type, 
    cycle,
   });
</script>

<style lang="scss" scoped>
  .select-mode {
    padding: 5px 0;
  }
  .check-box-line {
    margin: 10px 0 10px 30px;
  }
  .el-checkbox + .el-checkbox {
    margin-left: 10px;
  }
</style>
