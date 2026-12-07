<template>
  <aside class="side-nav" :style="{ width: `${navWidth}px` }">
    <template v-for="node in navigation" :key="node.key">
      <div v-if="'children' in node" class="nav-group">
        <button
          type="button"
          class="group-title"
          :title="node.label"
          :aria-expanded="expandedGroups[node.key]"
          @click="toggleGroup(node.key)"
        >
          <span class="collapse-icon" :class="{ collapsed: !expandedGroups[node.key] }"></span>
          <span class="group-label">{{ node.label }}</span>
        </button>
        <div v-show="expandedGroups[node.key]" class="group-children">
          <button
            v-for="item in node.children"
            :key="item.key"
            type="button"
            class="nav-item"
            :class="{ active: modelValue === item.key }"
            :title="item.label"
            :aria-current="modelValue === item.key ? 'page' : undefined"
            @click="selectItem(item)"
            >{{ item.label }}</button
          >
        </div>
      </div>
      <button
        v-else
        type="button"
        class="nav-item top-level"
        :class="{ active: modelValue === node.key }"
        :title="node.label"
        :aria-current="modelValue === node.key ? 'page' : undefined"
        @click="selectItem(node)"
        >{{ node.label }}</button
      >
    </template>
    <div
      class="resize-handle"
      role="separator"
      aria-label="调整侧边导航宽度"
      aria-orientation="vertical"
      :aria-valuenow="navWidth"
      :aria-valuemin="MIN_NAV_WIDTH"
      :aria-valuemax="MAX_NAV_WIDTH"
      tabindex="0"
      @pointerdown="startResize"
      @keydown.left.prevent="resizeByKeyboard(-10)"
      @keydown.right.prevent="resizeByKeyboard(10)"
    ></div>
  </aside>
</template>

<script lang="ts" setup>
  import { onBeforeUnmount, reactive, ref } from "vue";
  import { reportNavigation, type NavigationGroup, type ReportCategory } from "../model/categories";

  withDefaults(
    defineProps<{
      modelValue: string;
      navigation?: (ReportCategory | NavigationGroup)[];
    }>(),
    { navigation: () => reportNavigation },
  );

  const emit = defineEmits<{
    (event: "update:modelValue", value: string): void;
  }>();

  const MIN_NAV_WIDTH = 160;
  const MAX_NAV_WIDTH = 420;
  const navWidth = ref(210);
  let resizeStartX = 0;
  let resizeStartWidth = navWidth.value;

  const clampNavWidth = (width: number) => Math.min(MAX_NAV_WIDTH, Math.max(MIN_NAV_WIDTH, width));

  const handleResize = (event: PointerEvent) => {
    navWidth.value = clampNavWidth(resizeStartWidth + event.clientX - resizeStartX);
  };

  const stopResize = () => {
    document.body.classList.remove("resizing-side-nav");
    window.removeEventListener("pointermove", handleResize);
    window.removeEventListener("pointerup", stopResize);
    window.removeEventListener("pointercancel", stopResize);
  };

  const startResize = (event: PointerEvent) => {
    event.preventDefault();
    resizeStartX = event.clientX;
    resizeStartWidth = navWidth.value;
    document.body.classList.add("resizing-side-nav");
    window.addEventListener("pointermove", handleResize);
    window.addEventListener("pointerup", stopResize);
    window.addEventListener("pointercancel", stopResize);
  };

  const resizeByKeyboard = (offset: number) => {
    navWidth.value = clampNavWidth(navWidth.value + offset);
  };

  onBeforeUnmount(stopResize);

  const expandedGroups = reactive<Record<string, boolean>>(
    Object.fromEntries(
      reportNavigation.filter((node) => "children" in node).map((node) => [node.key, true]),
    ),
  );
  const toggleGroup = (key: string) => {
    expandedGroups[key] = !expandedGroups[key];
  };

  const selectItem = (item: ReportCategory) => emit("update:modelValue", item.key);
</script>

<style lang="scss" scoped>
  .side-nav {
    position: relative;
    flex: none;
    overflow: auto;
    border-right: 1px solid #edf1f7;
    background: #fff;
  }

  .resize-handle {
    position: absolute;
    z-index: 2;
    top: 0;
    right: 0;
    bottom: 0;
    width: 7px;
    cursor: col-resize;
    outline: none;
  }

  .resize-handle::after {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    width: 1px;
    background: transparent;
    content: "";
    transition: background 0.15s ease;
  }

  .resize-handle:hover::after,
  .resize-handle:focus-visible::after {
    background: #3573f3;
  }

  :global(body.resizing-side-nav) {
    cursor: col-resize;
    user-select: none;
  }

  .nav-group {
    padding: 4px 0;
  }

  .group-title {
    display: flex;
    align-items: center;
    width: 100%;
    height: 38px;
    padding: 8px 18px 8px 2px;
    border: 0;
    background: transparent;
    color: #102033;
    font-size: 14px;
    font-weight: 700;
    line-height: 22px;
    text-align: left;
    cursor: pointer;
  }

  .collapse-icon {
    position: relative;
    width: 10px;
    height: 10px;
    margin-right: 6px;
    flex: none;
  }

  .collapse-icon::before {
    position: absolute;
    top: 2px;
    left: 1px;
    width: 6px;
    height: 6px;
    border-right: 1px solid #606266;
    border-bottom: 1px solid #606266;
    transform: rotate(45deg);
    transition: transform 0.16s ease;
    content: "";
  }

  .collapse-icon.collapsed::before {
    top: 1px;
    transform: rotate(-45deg);
  }

  .group-label {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .nav-item.top-level {
    padding-left: 18px;
    font-weight: 600;
    color: #102033;
  }

  .nav-item.top-level.active {
    padding-left: 15px;
  }

  .group-children {
    display: block;
  }

  .nav-item {
    display: block;
    width: 100%;
    height: 34px;
    padding: 0 18px 0 34px;
    overflow: hidden;
    border: 0;
    background: transparent;
    box-sizing: border-box;
    color: #40566f;
    font-size: 14px;
    line-height: 34px;
    text-align: left;
    text-overflow: ellipsis;
    white-space: nowrap;
    cursor: pointer;
  }

  .nav-item.active {
    border-left: 3px solid #3573f3;
    padding-left: 31px;
    background: #fff;
    color: #3573f3;
    font-weight: 700;
  }
</style>
