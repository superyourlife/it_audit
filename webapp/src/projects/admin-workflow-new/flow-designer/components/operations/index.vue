<!-- 节点操作配置器 -->
<template>
  <div style="width: 100%">
    <kui-button icon="kui-icon-setting" type="default" @click="toggleDialog" width="100%">
      {{ selectedData.length ? "设置" : "请设置" }}
    </kui-button>
    <div v-if="selectedData.length" class="operation-control-wrapper">
      <div class="operation-btn-group">
        <kui-button v-for="(btn, index) in selectedData" :key="index + 'selected-btn'" type="">
          {{ btn }}</kui-button
        >
      </div>
    </div>
    <kui-dialog
      v-model="dialogVisible"
      title="节点操作配置"
      class="operation-dialog"
      width="1180px"
      :disabled="!draggable"
      :ok-callback="handleOk"
      @open="initData"
    >
      <div class="operations-tools">
        <kui-dropdown :items="opsOpts" @command="addOp">
          <kui-button type="primary">
            新增<kui-icon><arrow-down /></kui-icon>
          </kui-button>
        </kui-dropdown>
        <!-- <kui-button type="primary" @click="addOp" icon="kui-icon-plus"> 新增 </kui-button> -->
      </div>
      <div class="operations-control--header operations-control--row">
        <div class="operations-control--col !w-40px !flex-none" v-if="draggable"></div>
        <div class="operations-control--col !w-120px">操作名称</div>
        <div class="operations-control--col !w-180px">重命名</div>
        <div class="operations-control--col !w-220px">人员设置</div>
        <div class="operations-control--col flex-1">操作设置</div>
        <div class="operations-control--col !w-240px">审批意见</div>
        <div class="operations-control--col !w-40px !flex-none"></div>
      </div>
      <div class="operations-control--body">
        <kui-draggable :list="model" item-key="prop" @end="onMoveEnd">
          <template #default="{ element, index }">
            <div class="operations-control--row">
              <div class="operations-control--col !w-40px !flex-none drag-col" v-if="draggable">
                <kui-icon class="kui-icon-rank" />
              </div>

              <div class="operations-control--col !w-120px">
                {{ OperationSettingMap[element.type].label }}
              </div>
              <div class="operations-control--col !w-180px">
                <kui-input
                  v-model="element.alias"
                  placeholder="请输入"
                  class="ml-8px"
                  width="120px"
                />
              </div>
              <div class="operations-control--col !w-220px">
                <user-select
                  v-if="element.userScope"
                  v-model="element.userScope"
                  :type="2"
                  :formId="formId"
                  width="200px"
                />
              </div>
              <div class="operations-control--col flex-1">
                <template v-if="element.operation_setting">
                  <div
                    v-for="op in element.operation_setting"
                    :key="op.prop + '-operation-setting'"
                    class="col-inner"
                  >
                    <component
                      v-if="op.render"
                      :key="op.prop"
                      :is="
                        () =>
                          op.render(
                            h,
                            {
                              index,
                              currentNodeId,
                            },
                            model,
                          )
                      "
                    ></component>
                    <!-- <el-select
                        style="width: 160px"
                        v-else-if="!op.show && op.mold === 'select'"
                        v-model="
                          extCfg.additionalOps[element.additionalOpIndex][
                            op.prop
                          ]
                        "
                      >
                        <el-option
                          v-for="item in op.options"
                          :key="item.value"
                          :label="item.label"
                          :value="item.value"
                        >
                        </el-option>
                      </el-select> -->
                    <kui-prop
                      v-else
                      width="160px"
                      :key="op.prop + '-operation-panel'"
                      :tag="'kui-' + op.mold"
                      :prop="omit(op, 'prop')"
                      @change="
                        () => {
                          opSettingChange(op.prop, index);
                        }
                      "
                      v-model="element[op.prop]"
                    />
                  </div>
                </template>
              </div>
              <div
                class="operations-control--col !w-240px"
                v-if="!OperationSettingMap[element.type].hideCommentSetting"
              >
                <kui-select width="80px" v-model="element.msgOp" :options="msgOpOptions" autoWidth>
                </kui-select>
                <kui-input
                  v-model="element.defMsg"
                  class="ml-8px"
                  width="120px"
                  placeholder="默认审批意见"
                />
              </div>
              <div class="operations-control--col !w-40px !flex-none drag-col">
                <kui-icon
                  class="kui-icon-delete delete-btn"
                  v-if="element.type !== 'complete'"
                  @click="() => handleDeleteAdditionalOp(index)"
                />
              </div>
            </div>
          </template>
        </kui-draggable>
      </div>
    </kui-dialog>
  </div>
</template>

<script lang="ts" setup>
  import { ArrowDown } from "@szkingdom.koca/icons-vue";
  import userSelect from "../user-select";
  import { max, omit } from "lodash-es";
  import { computed, ref, onMounted, h } from "vue";
  import { msgOpOptions, OperationSettingMap } from "./config";
  import type { OpItem } from "./config";
  import { useSelectOp } from "./use-select-op";
  defineProps({
    draggable: {
      type: Boolean,
      default: true,
    },
    mode: {
      type: String,
      default: "edit",
    },
    formId: String,
    currentNodeId: {
      type: String,
      required: true,
    },
  });

  const emit = defineEmits(["confirm"]);

  const model = defineModel({ type: Array<OpItem>, default: () => [] });

  const { opsOpts, updateOpSetings, initRejectSetting, initCountersignSetting } =
    useSelectOp(model);

  function initData() {
    // 每次点开都需要初始化数据
    model.value.forEach((op, index) => {
      const operation = OperationSettingMap[op.type];
      const userScopeSetting = operation.operation_setting?.find(
        (item) => item.prop === "user_scope",
      );
      switch (op.type) {
        case "countersign":
          initCountersignSetting(op.countersign);
          break;
        case "reject":
          initRejectSetting(index);
          break;
        case "cc": // 处理抄送操作
          if (userScopeSetting) {
            op.userScope = userScopeSetting;
          }
          op.operation_setting = operation.operation_setting?.filter(
            (item) => item.mold !== "user_scope",
          );
          // 设置默认抄送模式
          if (!op.ccMode) {
            op.ccMode = 'manual';
          }
          break;
        default:
          if (userScopeSetting) {
            op.userScope = userScopeSetting;
          }
          op.operation_setting = operation.operation_setting?.filter(
            (item) => item.mold !== "user_scope",
          );
          break;
      }
    });
  }

  const selectedData = computed(() => {
    return model.value.map((item) => item.alias || OperationSettingMap[item.type]?.label);
  });

  // 处理新增操作项为驳回时，调整驳回设置
  function opSettingChange(prop, index) {
    if (prop === "rejectTo" || prop === "enableReturn") {
      initRejectSetting(index);
    } else if (prop === "countersign") {
      initCountersignSetting(model.value[index].countersign);
    }
  }

  function addOp(val) {
    const maxOrder = max(model.value.map((item) => item.order));
    const newOp = {
      type: val,
      alias: "",
      defMsg: "",
      msgOp: "required",
      order: maxOrder + 1,
    };
    // 为抄送操作设置默认模式
    if (val === 'cc') {
      newOp.ccMode = 'auto'; // 默认设置为自动
    }
    model.value.push(newOp);
    updateOpSetings(val, model.value.length - 1);
  }

  const dialogVisible = ref(false);

  function onMoveEnd(e) {
    const { newIndex, oldIndex } = e;
    let startIndex, endIndex;
    if (newIndex > oldIndex) {
      // 移动到后面
      startIndex = oldIndex - 1;
      endIndex = newIndex;
    } else {
      // 移动到前面
      startIndex = newIndex;
      endIndex = oldIndex;
    }
    for (let i = startIndex; i <= endIndex; i++) {
      model.value[i].order = i + 1;
    }
  }

  const toggleDialog = () => {
    dialogVisible.value = !dialogVisible.value;
  };

  const handleOk = () => {
    // 清理不需要的数据
    model.value = model.value.map((item) => {
      const itRaw = omit(item, [
        "operation_setting",
        "user_scope",
        "hideCommentSetting",
        "enableReturn",
      ]);
      if (!item.enableReturn && item.type === "reject") {
        itRaw.reject = "";
        itRaw.specificActivityIds = [];
      }
      return itRaw;
    });
    emit("confirm");
    toggleDialog();
  };

  const handleDeleteAdditionalOp = (index) => {
    model.value.splice(index, 1);
    // 每次删除后order 需要重新赋值
    model.value.forEach((item, index) => {
      item.order = index + 1;
    });
  };

  onMounted(() => {
    initData();
  });
</script>
<style lang="scss" scoped>
  .operations-tips.kui-alert.el-alert {
    padding: 4px 8px;

    :deep(.el-alert__content) {
      line-height: 20px;
    }
  }

  .operation-control-wrapper {
    background: #edeff3;
    width: 100%;
    padding: 8px 4px;
    border-radius: 3px;
    margin-top: 8px;
  }

  .operation-dialog {
    min-width: 840px;
  }

  .operation-btn-group {
    .el-button + .el-button {
      margin-left: 0;
    }

    .el-button {
      margin-right: 4px;

      &:last-child {
        margin-right: 0;
      }
    }
  }

  .delete-btn {
    cursor: pointer;
  }

  .operations-control {
    &--header {
      background-color: #f7f9fb;
      font-weight: bold;
      color: rgba($color: #000000, $alpha: 0.8);

      .operations-control--col {
        position: relative;
      }

      .operations-control--col::after {
        content: "";
        height: calc(100% - 16px);
        width: 1px;
        position: absolute;
        right: 0;
        top: 8px;
        background-color: #edf0f6;
      }
    }

    &--row {
      display: flex;
      flex-flow: row nowrap;
      width: 100%;
      padding: 4px 0;
      border-bottom: 1px solid #ebeef5;
    }

    &--col {
      // flex: 1;
      // flex-flow: row wrap;
      padding: 0 8px;
      .col-inner {
        // display: flex;
        align-items: center;

        > *:not(:last-child) {
          margin-right: 8px;
        }
      }
    }
  }
  .operations-tools {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 16px;
  }
  .drag-col {
    cursor: move;
  }
</style>
<style lang="scss">
  .comment-opt-radio.kui-radio-group {
    margin-left: 10px;
    .el-radio {
      margin-right: 8px;
    }
  }
</style>
