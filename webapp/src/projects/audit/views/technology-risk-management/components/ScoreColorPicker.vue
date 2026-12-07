<template>
  <kui-popover
    ref="popoverRef"
    trigger="click"
    placement="bottom-end"
    :disabled="disabled"
    :width="260"
    popper-class="score-color-picker-popper"
    @show="beginEdit"
  >
    <template #reference>
      <button
        type="button"
        class="score-color-trigger"
        :class="{ disabled }"
        :disabled="disabled"
        :aria-label="label"
        :title="label"
        @click="beginEdit"
      >
        <span class="score-color-swatch" :style="{ backgroundColor: displayColor }" />
      </button>
    </template>

    <div class="picker-head">
      <strong>选择颜色</strong>
      <div class="picker-head-actions">
        <kui-button
          type="text"
          size="small"
          :disabled="!canPickScreenColor"
          :title="canPickScreenColor ? '从屏幕取色' : '当前浏览器不支持吸管取色'"
          @click="pickScreenColor"
        >吸管取色</kui-button>
        <button type="button" class="close-button" aria-label="关闭颜色选择器" @click="cancel">×</button>
      </div>
    </div>
    <KuiColorPanel
      v-model="draftColor"
      format="HEX"
      :color-modes="['monochrome']"
      :swatch-colors="swatchColors"
      :recent-colors="sharedRecentScoreColors"
      @change="handlePickerChange"
      @recent-colors-change="handleRecentColorsChange"
    />
    <div class="picker-footer">
      <kui-button size="small" @click="cancel">取消</kui-button>
      <kui-button size="small" type="primary" @click="confirm">确定</kui-button>
    </div>
  </kui-popover>
</template>

<script setup lang="ts">
import { computed, ref, watch } from "vue";
import { KuiColorPanel } from "@szkingdom.koca/ui";

import {
  DEFAULT_SCORE_COLORS,
  normalizeScoreColor,
  rememberScoreColor,
  resolvePickerHexColor,
} from "../score-color";
import { sharedRecentScoreColors } from "../score-color-recent";

interface PickerChangeContext {
  color?: { hex?: string };
}

interface EyeDropperConstructor {
  new (): { open: () => Promise<{ sRGBHex: string }> };
}

const props = withDefaults(
  defineProps<{
    modelValue?: string;
    disabled?: boolean;
    label?: string;
    swatchColors?: string[];
  }>(),
  {
    disabled: false,
    label: "选择颜色",
    swatchColors: () => DEFAULT_SCORE_COLORS,
  },
);
const emit = defineEmits<{
  (event: "update:modelValue", value: string): void;
  (event: "change", value: string): void;
}>();

const popoverRef = ref<{ hide: () => void }>();
const draftColor = ref(normalizeScoreColor(props.modelValue) || DEFAULT_SCORE_COLORS[0]);
const displayColor = computed(
  () => normalizeScoreColor(props.modelValue) || DEFAULT_SCORE_COLORS[0],
);
const canPickScreenColor = computed(
  () => typeof window !== "undefined" && "EyeDropper" in window,
);

function beginEdit(): void {
  draftColor.value = displayColor.value;
}

function handlePickerChange(value: string, context?: PickerChangeContext): void {
  draftColor.value = resolvePickerHexColor(value, context) || draftColor.value;
}

function handleRecentColorsChange(values: string[]): void {
  sharedRecentScoreColors.value = values.reduceRight(
    (colors, value) => rememberScoreColor(colors, value),
    [] as string[],
  );
}

async function pickScreenColor(): Promise<void> {
  const EyeDropper = (
    window as typeof window & { EyeDropper?: EyeDropperConstructor }
  ).EyeDropper;
  if (!EyeDropper) return;
  try {
    const result = await new EyeDropper().open();
    draftColor.value = normalizeScoreColor(result.sRGBHex) || draftColor.value;
  } catch {
    // Closing the native eyedropper is an intentional cancellation.
  }
}

function confirm(): void {
  const color = normalizeScoreColor(draftColor.value) || displayColor.value;
  sharedRecentScoreColors.value = rememberScoreColor(
    sharedRecentScoreColors.value,
    color,
  );
  emit("update:modelValue", color);
  emit("change", color);
  popoverRef.value?.hide();
}

function cancel(): void {
  draftColor.value = displayColor.value;
  popoverRef.value?.hide();
}

watch(
  () => props.modelValue,
  () => {
    draftColor.value = displayColor.value;
  },
);
</script>

<style scoped>
.score-color-trigger {
  display: inline-flex;
  width: 34px;
  height: 30px;
  padding: 3px;
  border: 1px solid #c8d0da;
  border-radius: 4px;
  align-items: center;
  justify-content: center;
  background: #fff;
  cursor: pointer;
}
.score-color-trigger:hover { border-color: #0066ff; }
.score-color-trigger.disabled { cursor: not-allowed; opacity: 0.55; }
.score-color-swatch {
  display: block;
  width: 100%;
  height: 100%;
  border-radius: 2px;
}
.picker-head,
.picker-footer {
  display: flex;
  align-items: center;
}
.picker-head {
  justify-content: space-between;
  padding-bottom: 8px;
  border-bottom: 1px solid #e5e9ef;
}
.picker-head-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}
.close-button {
  width: 24px;
  height: 24px;
  padding: 0;
  border: 0;
  color: #667085;
  font-size: 20px;
  line-height: 22px;
  background: transparent;
  cursor: pointer;
}
.picker-footer {
  justify-content: flex-end;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid #e5e9ef;
}

/* The popover is teleported out of this scoped component, so constrain it globally. */
:global(.score-color-picker-popper) {
  box-sizing: border-box;
  width: min(260px, calc(100vw - 16px)) !important;
  max-width: calc(100vw - 16px);
  overflow-x: hidden;
}
:global(.score-color-picker-popper .kui-color-picker__panel) {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}
:global(.score-color-picker-popper .kui-color-picker__swatches--items) {
  max-width: 100%;
  box-sizing: border-box;
  grid-template-columns: repeat(auto-fill, 16px);
}
</style>
