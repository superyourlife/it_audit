<template>
  <div class="_group-comp-wrapper_">
    <div :class="`group-wrapper ${isFirst ? '' : 'line'}`">
      <kui-select v-model="operator" class="relation-selector" :width="60" :options="logicList" />
      <template v-for="item in data.subConditions" :key="item.id">
        <line-single
          v-if="item.type === 'ITEM'"
          :formItemsList="formItemsList"
          :isFirst="isFirst"
          :item="item"
          :isLastItem="data.subConditions.length < 2"
          @delete-item="deleteItem"
          @update-item="updateItem"
        />
        <!-- 递归调用：文件名 -->
        <GroupSingle
          v-else
          :formItemsList="formItemsList"
          :data="item"
          :isFirst="false"
          :isLastItem="data.subConditions.length < 2"
          @delete-item="deleteItem"
          @update-item="updateItem"
          @add-item="addItem"
          @add-group="addGroup"
        />
      </template>
      <div :class="`add-btn-grp ${isFirst ? 'first' : ''}`">
        <kui-button
          :icon="CirclePlus"
          :class="`add-item ${isFirst ? 'first' : ''}`"
          is-text
          @click="addItem(data.id)"
        >
          添加规则
        </kui-button>
        <kui-divider direction="vertical" :margin="6" />
        <kui-button
          :icon="Plus"
          :class="`add-grp ${isFirst ? 'first' : ''}`"
          is-text
          @click="addGroup(data.id)"
        >
          添加组
        </kui-button>
      </div>
      <kui-button
        v-if="!isLastItem"
        :icon="CircleMinusFilled"
        type="danger"
        is-text
        class="del-group-btn"
        @click="deleteItem(data.id)"
      />
    </div>
  </div>
</template>

<script lang="ts" setup>
  import LineSingle from "./LineSingle.vue";
  import { CircleMinusFilled, CirclePlus, Plus } from "@szkingdom.koca/icons-vue";

  const emit = defineEmits(["delete-item", "update-item", "add-item", "add-group"]);
  const props = defineProps({
    formItemsList: {
      type: Array,
      default: () => [],
    },
    data: {
      type: Object,
      default: () => ({}),
    },
    // 是否第一层
    isFirst: {
      type: Boolean,
      default: false,
    },
    // 是否剩下最后一条（不能删, 隐藏删除按钮）
    isLastItem: {
      type: Boolean,
      default: false,
    },
  });

  const logicList = [
    { label: "或", value: "OR" },
    { label: "且", value: "AND" },
  ];

  const operator = computed({
    get() {
      return props.data.operator;
    },
    set(val) {
      emit("update-item", props.data.id, { ...props.data, operator: val });
    },
  });

  const deleteItem = (id) => {
    emit("delete-item", id);
  };
  const updateItem = (id, newItem) => {
    emit("update-item", id, newItem);
  };
  const addItem = (id) => {
    emit("add-item", id);
  };
  const addGroup = (id) => {
    emit("add-group", id);
  };
</script>

<style lang="scss">
  ._group-comp-wrapper_ {
    margin-top: 36px;
    margin-bottom: 12px;
    .group-wrapper {
      border: 1px solid #dbe2eb;
      padding: 12px 20px;
      position: relative;
      overflow: visible;
      .relation-selector {
        position: absolute;
        top: -16px;
        left: 20px;
      }
    }
    .group-wrapper.line {
      border: 1px solid #fadeac;
    }
    .group-wrapper.line::after {
      background-color: #fadeac;
      content: " ";
      display: block;
      width: 20px;
      height: 1px;
      position: absolute;
      left: -21px;
      top: 50%;
      transform: translateY(-50%);
    }
    .add-btn-grp {
      position: relative;
      margin-top: 20px;
      .add-item {
        color: #0066ff;
      }
      .add-item.first {
        border: 1px dotted #0066ff;
      }
      .add-grp {
        color: #f09a03;
      }
      .add-grp.first {
        border: 1px dotted #f09a03;
      }
    }
    .add-btn-grp::after {
      background-color: #fadeac;
      content: " ";
      display: block;
      width: 20px;
      height: 1px;
      position: absolute;
      left: -21px;
      top: 16px;
    }
    .add-btn-grp.first::after {
      background-color: #dbe2eb;
    }
    .del-group-btn {
      position: absolute;
      right: -23px;
      top: 50%;
      transform: translateY(-50%);
    }
  }
</style>
