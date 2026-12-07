<!-- 秒,分钟 -->
<template>
  <div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.every" >
        {{ `每${ModeMap[mode].label}` }}
      </kui-radio>
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.cycle" >
        周期从
      </kui-radio>
      <kui-number
        v-model="cycle.start"
        :min="1"
        :max="59"
        style="width: 100px"
        @change="type = TypeEnum.cycle"
      ></kui-number>
      <span style="margin-left: 5px; margin-right: 5px">至</span>
      <kui-number
        v-model="cycle.end"
        :min="2"
        :max="59"
        style="width: 100px"
        @change="type = TypeEnum.cycle"
      ></kui-number>
      {{ ModeMap[mode].label }}
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.loop" >
        从
      </kui-radio>
      <kui-number
        v-model="loop.start"
        :min="0"
        :max="59"
        style="width: 100px"
        @change="type = TypeEnum.loop"
      ></kui-number>
      <span style="margin-left: 5px; margin-right: 5px">{{ `${ModeMap[mode].label}开始，每` }}</span>
      <kui-number
        v-model="loop.end"
        :min="1"
        :max="59"
        style="width: 100px"
        @change="type = TypeEnum.loop"
      ></kui-number>
      {{ `${ModeMap[mode].label}执行一次` }}
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.appoint">
        指定
      </kui-radio>
        <kui-checkbox-group
          v-model="appoint"
          :options="appointOptions"
        />
    </div>
  </div>
</template>

<script setup lang="ts" name="SecondAndMinute">
  import { ModeMap } from './config'
  import { useModeModel, TypeEnum } from './useModeModel'
   const props = defineProps({
    mode: {
      type: String,
      default: 'second'
    }
  });

  

  const model = defineModel()

  const type = ref(TypeEnum.every)

  const appoint = ref<string[]>([]);

  const appointOptions = ref<any>([]);

  const cycle = ref<any>({
    // 周期
    start: 1,
    end: 2,
  });
  const loop = ref<any>({
    // 循环
    start: 0,
    end: 1,
  });

  useModeModel(props.mode, model, {
    appointOptions,
    appoint,
    cycle,
    loop,
    type,
   });

</script>

<style lang="scss">
 .select-mode .el-checkbox-group{
  background-color: #f9f9fa;
  display: inline-grid;
  grid-template-columns: repeat(10, 1fr);
  padding-left: 8px;
}
.select-mode>.kui-radio.el-radio{
  width: 80px;
}
.select-mode.select-week .kui-radio.el-radio{
  width: 100px;
}
</style>

<style lang="scss" scoped>
  .select-mode {
    padding: 5px 0;
    
  }
  .checkbox-group-block{
    
  }
  .check-box-line {
    margin: 10px 0 10px 30px;
  }
  .el-checkbox + .el-checkbox {
    margin-left: 10px;
  }
</style>
