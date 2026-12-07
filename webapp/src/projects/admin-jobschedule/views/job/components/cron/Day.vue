<template>
  <div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.every" >
        每日
      </kui-radio>
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.noset" >
        不指定
      </kui-radio>
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.cycle" >
        周期从
      </kui-radio>
      <kui-number
        v-model="cycle.start"
        :min="1"
        :max="31"
        style="width: 100px"
        @change="type = TypeEnum.cycle"
      ></kui-number>
      <span style="margin-left: 5px; margin-right: 5px">至</span>
      <kui-number
        v-model="cycle.end"
        :min="2"
        :max="31"
        style="width: 100px"
        @change="type = TypeEnum.cycle"
      ></kui-number>
      日
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.loop" >
        从
      </kui-radio>
      <kui-number
        v-model="loop.start"
        :min="1"
        :max="31"
        style="width: 100px"
        @change="type = TypeEnum.loop"
      ></kui-number>
      <span style="margin-left: 5px; margin-right: 5px">日开始,每</span>
      <kui-number
        v-model="loop.end"
        :min="1"
        :max="31"
        size="default"
        style="width: 100px"
        @change="type = TypeEnum.loop"
      ></kui-number>
      天执行一次
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.workday" >
        每月
      </kui-radio>
      <kui-number
        v-model="work"
        :min="1"
        :max="7"
        size="default"
        style="width: 100px"
        @change="type = TypeEnum.workday"
      ></kui-number>
      日最近的那个工作日
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.last">
        本月最后一天
      </kui-radio>
    </div>
    <div class="select-mode">
      <kui-radio v-model="type" :value="TypeEnum.appoint">
        指定
      </kui-radio>
        <kui-checkbox-group
          v-model="appoint"
          :options="appointOptions"
          @change="type = TypeEnum.appoint"
        ></kui-checkbox-group>
    </div>
  </div>
</template>

<script setup lang="ts" name="Day">
  import { useModeModel, TypeEnum } from './useModeModel'
  const model = defineModel()

  const type = ref(TypeEnum.noset)

  const appoint = ref<string[]>([]);

  const appointOptions = ref<any>([]);

  const cycle = ref<any>({ start: 1, end: 2});
  const loop = ref<any>({ start: 1, end: 1});
  const work = ref<any>(0);



  useModeModel('day', model, { type, appointOptions, appoint,
    cycle, loop, work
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
