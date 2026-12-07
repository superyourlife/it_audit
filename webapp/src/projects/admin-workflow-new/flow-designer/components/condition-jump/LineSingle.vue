<template>
  <kui-row :gutter="20" :class="`line-wrapper ${isFirst ? 'first' : ''}`">
    <kui-col :span="7">
      <kui-tree-select
        v-model="key"
        :style="{ width: '100%' }"
        :data="formItemsList"
        placeholder="请选择"
        value-key="id"
        label-key="itemName"
        :props="{ label: 'itemName' }"
        @change="(val) => change(val, 'key')"
    /></kui-col>
    <kui-col :span="7">
      <kui-select
        v-model="operator"
        :style="{ width: '100%' }"
        :options="relationList"
        placeholder="请选择"
        @change="(val) => change(val, 'operator')"
    /></kui-col>
    <kui-col
      v-if="item.data.key && item.data.operator !== 'EMPTY' && item.data.operator !== 'NOTEMPTY'"
      :span="7"
    >
      <kui-input
        v-if="item.data.dataType === 'string'"
        v-model="itemValue"
        :style="{ width: '100%' }"
        placeholder="请输入"
        clearable
        @input="(val) => change(val, 'value')"
      />
      <kui-number
        v-if="item.data.dataType === 'number'"
        v-model="itemValue"
        :style="{ width: '100%' }"
        @change="(val) => change(val, 'value')"
      />
    </kui-col>
    <kui-col v-if="!isLastItem" :span="3">
      <kui-button
        :icon="Delete"
        color="#fef0ee"
        :style="{ color: '#F04730' }"
        @click="deleteItem"
      />
    </kui-col>
  </kui-row>
</template>

<script lang="ts" setup>
  import { computed, ref } from "vue";
  import { Delete } from "@szkingdom.koca/icons-vue";
import { findNodeByKey } from "@/projects/admin-workflow-new/form-designer/packages/form-lib/hooks/use-linkage/utils";

  const emit = defineEmits(["delete-item", "update-item"]);
  const props = defineProps({
    formItemsList: {
      type: Array,
      default: () => [],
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
    item: {
      type: Object,
      default: () => ({}),
    },
  });

  const key = ref("");
  const operator = ref("");
  const itemValue = ref("");

  const relationList = computed(() => {
    return props.item.data.dataType === "number"
      ? [
          { value: "EQ", label: "等于" },
          { value: "NE", label: "不等于" },
          { value: "LT", label: "小于" },
          { value: "LE", label: "小于等于" },
          { value: "GT", label: "大于" },
          { value: "GE", label: "大于等于" },
        ]
      : [
          { value: "EQ", label: "等于" },
          { value: "NE", label: "不等于" },
          { value: "CONTAINS", label: "包含" },
          { value: "NOTCONTAINS", label: "不包含" },
          { value: "EMPTY", label: "为空" },
          { value: "NOTEMPTY", label: "不为空" },
        ];
  });

  // const keyRow = ref(); // 选中的表单项对应的整条item的数据

  const deleteItem = () => {
    emit("delete-item", props.item.id);
  };
  const change = (val, name) => {
    let newItem = { ...props.item };
    if (name === "key") {
      const selectedItem: any = findNodeByKey(props.formItemsList, val);
      newItem = {
        ...props.item,
        data: {
          ...props.item.data,
          key: val,
          dataType: selectedItem.itemDataType,
          operator: "",
          value: "",
        },
      };
    } else if (name === "operator") {
      newItem = {
        ...props.item,
        data: { ...props.item.data, operator: val },
      };
    } else {
      newItem = {
        ...props.item,
        data: { ...props.item.data, value: val },
      };
    }
    emit("update-item", props.item.id, newItem);
  };

  // onMounted(() => {
  //   key.value = props.item.data.key;
  //   operator.value = props.item.data.operator;
  //   itemValue.value = props.item.data.value;
  // });

  watch(
    () => props.item,
    (newValue) => {
      key.value = newValue.data.key;
      operator.value = newValue.data.operator;
      itemValue.value = newValue.data.value;
    },
    { immediate: true, deep: true },
  );
</script>

<style scoped lang="scss">
  .line-wrapper {
    margin-top: 20px;
  }
  .line-wrapper::after {
    background-color: #fadeac;
    content: " ";
    display: block;
    height: 1px;
    left: -10px;
    position: absolute;
    top: 16px;
    width: 20px;
  }
  .line-wrapper.first::after {
    background-color: #dbe2eb;
  }
</style>
