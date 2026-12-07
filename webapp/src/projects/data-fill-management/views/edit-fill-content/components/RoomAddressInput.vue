<template>
  <div class="room-address" role="group" aria-label="机房地址">
    <kui-select
      :id="id"
      :model-value="modelValue.province"
      :options="provinceOptions"
      :disabled="disabled"
      :loading="loading"
      :aria-required="required"
      :aria-invalid="invalid"
      :aria-describedby="describedby"
      aria-label="机房地址省份"
      placeholder="请选择省份"
      filterable
      clearable
      @update:model-value="setProvince"
    />
    <kui-select
      :id="`${id}-city`"
      :model-value="modelValue.city"
      :options="cityOptions"
      :disabled="disabled || !modelValue.province || !cityOptions.length"
      :loading="loading"
      :aria-required="required"
      :aria-invalid="invalid"
      :aria-describedby="describedby"
      aria-label="机房地址城市"
      placeholder="请选择城市"
      filterable
      clearable
      @update:model-value="(value) => update({ ...modelValue, city: textValue(value) })"
    />
    <kui-input
      :id="`${id}-detail`"
      class="room-address-detail"
      :model-value="modelValue.detail"
      :disabled="disabled"
      :maxlength="detailMaxLength"
      :aria-required="required"
      :aria-invalid="invalid"
      :aria-describedby="describedby"
      aria-label="机房详细地址"
      placeholder="请输入详细地址（区县、街道、门牌号）"
      clearable
      @update:model-value="(value) => update({ ...modelValue, detail: textValue(value) })"
    />
  </div>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import type { RegionTreeVo } from "../services/api";
  import type { RoomAddressParts } from "../model/roomAddress";
  import { textValue } from "../model/formData";

  const props = defineProps<{
    id: string;
    modelValue: RoomAddressParts;
    regions: RegionTreeVo[];
    disabled: boolean;
    loading: boolean;
    required: boolean;
    invalid: boolean;
    describedby?: string;
    maxLength: number;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: RoomAddressParts): void;
  }>();
  const provinceOptions = computed(() =>
    props.regions.map(({ regionName }) => ({ label: regionName, value: regionName })),
  );
  const cityOptions = computed(() =>
    (
      props.regions.find((region) => region.regionName === props.modelValue.province)?.children ??
      []
    ).map(({ regionName }) => ({ label: regionName, value: regionName })),
  );
  const detailMaxLength = computed(() =>
    Math.max(0, props.maxLength - props.modelValue.province.length - props.modelValue.city.length),
  );
  const update = (value: RoomAddressParts) => {
    if (!props.disabled) emit("update:modelValue", value);
  };
  const setProvince = (value: unknown) => {
    const province = textValue(value);
    if (province !== props.modelValue.province) update({ ...props.modelValue, province, city: "" });
  };
</script>

<style scoped lang="scss">
  .room-address {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
    min-width: 0;

    :deep(.kui-select),
    :deep(.kui-input),
    :deep(.el-select) {
      width: 100%;
      min-width: 0;
    }
  }
  .room-address-detail {
    grid-column: 1 / -1;
  }
</style>
