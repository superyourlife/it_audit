<template>
  <kui-popover
    trigger="click"
    placement="right-start"
    :width="width"
    ref="popRef"
    popper-class="var-popper"
  >
    <template #reference>
      <kui-input
        :type="inputType"
        v-model="model"
        ref="input"
        @focus="showPopper = !showPopper"
        :width="inputWidth"
      />
    </template>
    <div class="notify-side-param">
      <div class="notify-side-param-toolbar">
        <div class="toolbar-title">添加参数</div>
        <div class="toolbar-desc">点击后将在光标处添加相应的字段</div>
        <!-- <div class="toolbar-close" @click="showPopper = !showPopper">
          <i class="kui-icon-close" />
        </div> -->
      </div>
      <div class="notify-side-param-content">
        <div class="notify-side-param-list" v-if="showSys">
          <div class="base-param-title"></div>
          <div class="param-list">
            <div
              class="param-item"
              v-for="item in processSysVars"
              @click="onParamClick(item.value)"
              :key="item.value + '--value'"
            >
              {{ item.label }}
            </div>
            <kui-empty v-if="processSysVars.length === 0" />
          </div>
        </div>
        <div class="notify-side-param-form" v-if="processFormVars.length !== 0">
          <div class="form-param-title"><span class="dot"></span>表单字段</div>
          <div class="param-list">
            <div class="param-list">
              <div
                class="param-item"
                v-for="item in processFormVars"
                @click="onParamClick(item.value)"
                :key="item.value + '--value'"
              >
                {{ item.label }}
              </div>
            </div>
          </div>
        </div>
        <!-- <div class="notify-side-param-extend">
          <div class="extend-param-title">
            <span class="dot"></span>扩展字段<span
              @click="dialogVisible = true"
              class="modal-btn"
              ><i class="kui-icon-plus" />自定义变量</span
            >
          </div>
          <div class="param-list">
            <div class="param-list">
              <div
                class="param-item"
                v-for="item in newVarList"
                @click="onParamClick(item.label)"
                :key="item.value + '--value'"
              >
                {{ item.label }}
              </div>
            </div>
          </div>
        </div> -->
      </div>
    </div>
  </kui-popover>
  <kui-dialog
    title="新增变量"
    v-model="dialogVisible"
    :append-to-body="true"
    :ok-callback="submitCustomAdd"
  >
    <kui-form
      ref="customAddFormRef"
      :items="customAddFormItems"
      :model="customAddFormModel"
      :inline="false"
    >
      <template #value>
        <autoInput v-model="customAddFormModel.value" />
      </template>
    </kui-form>
  </kui-dialog>
</template>

<script lang="ts" setup>
  import { ref, onBeforeUnmount } from "vue";
  import autoInput from "../auto-input.vue";

  const input = ref(null);
  const customAddFormRef = ref(null);

  const popRef = ref(null);

  const props = defineProps({
    width: {
      type: String,
      default: "230px",
    },
    inputWidth: {
      type: String,
      default: "230px",
    },
    popperVisible: {
      type: String,
      default: true,
    },
    inputType: {
      type: String,
      default: "input",
    },
    showSys: {
      type: Boolean,
      default: true,
    },
    processSysVars: {
      type: Array,
      default: [],
    },
    processFormVars: {
      type: Array,
      default: [],
    },
  });

  const model = defineModel();

  const dialogVisible = ref(false);
  const showPopper = ref(false);
  const customAddFormItems = [
    {
      prop: "label",
      label: "变量名称",
      required: true,
    },
    {
      prop: "value",
      label: "变量编码",
      required: true,
    },
  ];

  const customAddFormModel = ref({
    label: "",
    value: "",
  });

  const onParamClick = (label) => {
    const cursorIndex = input.value.$el.querySelector(props.inputType).selectionStart;
    model.value =
      model.value.slice(0, cursorIndex) + "${" + label + "}" + model.value.slice(cursorIndex);
  };

  const submitCustomAdd = () => {
    customAddFormRef.value.validate((valid) => {
      if (valid) {
        newVarList.value.push(customAddFormModel.value);
        dialogVisible.value = false;
      }
    });
  };

  onBeforeUnmount(() => {
    showPopper.value = !showPopper.value;
  });
</script>

<style lang="scss" scoped>
  .notify-side-param {
    // min-width: 230px;
    width: 230px;
    overflow: auto;
    vertical-align: top;
    position: relative;
    &-toolbar {
      font-size: 12px;
      line-height: 20px;
      position: relative;
      .toolbar-title {
        font-weight: 600;
      }
      .toolbar-desc {
        color: #999;
      }
      .toolbar-close {
        color: #999;
        cursor: pointer;
        position: absolute;
        right: 28px;
        top: 0;
      }
    }
    &-extend {
      font-size: 12px;
    }
    .extend-param-title {
      font-weight: 600;
    }
    .modal-btn {
      color: var(--kui-color-primary);
      cursor: pointer;
      margin-left: 50px;
    }
  }
</style>
