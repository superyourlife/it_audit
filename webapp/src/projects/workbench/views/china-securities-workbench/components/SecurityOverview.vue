<template>
  <div class="overview-graphic">
    <div class="overview-decoration" aria-hidden="true">
      <div class="overview-stage">
        <div class="overview-glow"></div>
        <div class="overview-guide overview-guide-outer"></div>
        <div class="overview-guide overview-guide-middle"></div>
        <div class="overview-guide overview-guide-core"></div>
        <div
          v-for="orbit in orbitLayers"
          :key="orbit.kind"
          :class="['orbit-track', `orbit-track-${orbit.kind}`]"
        >
          <div
            :class="['orbit-ring', `orbit-ring-${orbit.kind}`]"
            :style="{
              '--orbit-duration': orbit.duration,
              '--orbit-direction': orbit.direction,
            }"
          >
            <template v-if="orbit.kind === 'dots'">
              <span
                v-for="angle in dotAngles"
                :key="angle"
                class="orbit-dot"
                :style="{ '--dot-angle': `${angle}deg` }"
              ></span>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div class="overview-center">
      <h2 class="overview-title">
        <span>证券期货业</span>
        <span>网络和信息安全</span>
        <span>态势感知平台</span>
      </h2>
    </div>

    <router-link
      v-for="entry in entries"
      :key="entry.position"
      :to="entry.to"
      :class="['overview-entry', `overview-entry-${entry.position}`]"
      :aria-label="`${entry.title}，${entry.description}`"
      :title="`${entry.title}，${entry.description}`"
    >
      <component
        :is="entryIcons[entry.position]"
        class="overview-entry-icon"
        aria-hidden="true"
        focusable="false"
      />
      <span class="overview-entry-title">{{ entry.title }}</span>
      <span class="overview-entry-description">{{ entry.description }}</span>
    </router-link>
  </div>
</template>

<script setup lang="ts">
  import { Alarm, DocumentTxt, Edit, Security } from "@szkingdom.koca/icons-vue";
  import type { OverviewEntry } from "../data";

  defineProps<{ entries: readonly OverviewEntry[] }>();

  const entryIcons = { top: DocumentTxt, left: Edit, right: Security, bottom: Alarm };
  const orbitLayers = [
    { kind: "dots", duration: "72s", direction: "normal" },
    { kind: "dashes", duration: "60s", direction: "reverse" },
    { kind: "arcs", duration: "40s", direction: "normal" },
    { kind: "ticks", duration: "32s", direction: "reverse" },
    { kind: "accents", duration: "24s", direction: "normal" },
  ] as const;
  const dotAngles = Array.from({ length: 64 }, (_, index) => (index * 360) / 64);
</script>

<style scoped lang="scss">
  .overview-graphic {
    position: relative;
    width: 100%;
    max-width: var(--overview-max-width, 760px);
    aspect-ratio: 706 / 784;
    container-type: inline-size;
    isolation: isolate;
  }

  .overview-decoration {
    position: absolute;
    inset: 0;
    overflow: hidden;
    background-image: radial-gradient(circle, #a4c8ff38 0.7px, transparent 0.9px);
    background-position: center;
    background-size: 3.2cqw 3.2cqw;
    pointer-events: none;
  }

  // 定位层负责居中，旋转只作用于内部图层，避免动画覆盖居中变换。
  .overview-stage,
  .orbit-track {
    position: absolute;
    top: 50%;
    left: 50%;
    aspect-ratio: 1;
    transform: translate(-50%, -50%);
  }

  .overview-stage {
    width: 94%;
  }

  .overview-glow {
    position: absolute;
    inset: 18%;
    border-radius: 50%;
    background: radial-gradient(
      circle,
      #c1e0ff8c 0%,
      #d7edff73 46%,
      #eaf5ff40 62%,
      transparent 74%
    );
  }

  .overview-guide {
    position: absolute;
    box-sizing: border-box;
    border: 1px solid #b5d3ff;
    border-radius: 50%;
  }

  .overview-guide-outer {
    inset: 1%;
    border-color: #9fc6ff;
  }

  .overview-guide-middle {
    inset: 12.5%;
  }

  .overview-guide-core {
    inset: 26.5%;
    border-color: #bed8ff;
    box-shadow: 0 0 3cqw #b1d4ff40;
  }

  .orbit-track-dots {
    width: 100%;
  }

  .orbit-track-dashes {
    width: 85.5%;
  }

  .orbit-track-arcs {
    width: 49.5%;
  }

  .orbit-track-ticks {
    width: 39%;
  }

  .orbit-track-accents {
    width: 37.3%;
  }

  .orbit-ring {
    position: absolute;
    box-sizing: border-box;
    inset: 0;
    border-radius: 50%;
    transform-origin: 50% 50%;
    animation: overview-orbit var(--orbit-duration) linear infinite;
    animation-direction: var(--orbit-direction);
  }

  .orbit-dot {
    position: absolute;
    inset: 0;
    transform: rotate(var(--dot-angle));
  }

  .orbit-dot::before,
  .orbit-ring-dots::after {
    position: absolute;
    top: 0;
    left: 50%;
    width: 0.7%;
    aspect-ratio: 1;
    border-radius: 50%;
    background: #a6cdff;
    content: "";
    transform: translate(-50%, -50%);
  }

  .orbit-dot:nth-child(4n) {
    opacity: 0.4;
  }

  .orbit-dot:nth-child(8n + 1)::before {
    width: 1%;
    background: #6ca9ff;
  }

  .orbit-ring-dots::after {
    width: 1.25%;
    background: #468dff;
    box-shadow: 0 0 1.4cqw #67a8ff80;
  }

  .orbit-ring-dashes {
    border: 1px dashed #a7bee2;
    -webkit-mask-image: conic-gradient(
      transparent 0deg 20deg,
      #000 20deg 345deg,
      transparent 345deg
    );
    mask-image: conic-gradient(transparent 0deg 20deg, #000 20deg 345deg, transparent 345deg);
  }

  .orbit-ring-arcs,
  .orbit-ring-ticks,
  .orbit-ring-accents {
    --ring-mask: radial-gradient(
      farthest-side,
      transparent calc(100% - var(--ring-width) - 0.5px),
      #000 calc(100% - var(--ring-width))
    );
    -webkit-mask-image: var(--ring-mask);
    mask-image: var(--ring-mask);
  }

  .orbit-ring-arcs {
    --ring-width: clamp(3px, 1.5cqw, 11px);
    background: conic-gradient(
      from -40deg,
      transparent 0deg 28deg,
      #d9eaff 28deg,
      #8ebdff 90deg,
      #4e94ff 160deg,
      #b9d8ff 215deg,
      transparent 250deg 290deg,
      #d9eaff 340deg,
      transparent
    );
  }

  .orbit-ring-ticks {
    --ring-width: clamp(4px, 1.6cqw, 12px);
    background:
      conic-gradient(from -1deg, #77aeff 0deg 2deg, transparent 2deg),
      repeating-conic-gradient(#b9d3fc 0deg 0.5deg, transparent 0.5deg 15deg);
  }

  .orbit-ring-accents {
    --ring-width: clamp(3px, 0.8cqw, 6px);
    background: conic-gradient(
      from -52deg,
      #3475ff 0deg 18deg,
      transparent 18deg 108deg,
      #ff9843 108deg 126deg,
      transparent 126deg 198deg,
      #4fbd63 198deg 216deg,
      transparent 216deg 288deg,
      #eb223c 288deg 306deg,
      transparent 306deg
    );
  }

  .overview-center {
    position: absolute;
    z-index: 1;
    top: 50%;
    left: 50%;
    display: grid;
    width: 26%;
    aspect-ratio: 1;
    place-items: center;
    border-radius: 50%;
    background: linear-gradient(135deg, #edfbff, #fff 55%, #edf6ff);
    box-shadow: 0 1cqw 4cqw #6ea6ff38;
    transform: translate(-50%, -50%);
  }

  .overview-title {
    margin: 0;
    color: #101820;
    font-size: clamp(11px, 2.7cqw, 20px);
    font-weight: 600;
    line-height: 1.6;
    text-align: center;
    white-space: nowrap;
  }

  .overview-title span {
    display: block;
  }

  .overview-entry {
    --entry-color: #3475ff;
    --entry-tint: #f1f6ff;
    position: absolute;
    z-index: 2;
    display: flex;
    box-sizing: border-box;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    gap: clamp(2px, 0.5cqw, 4px);
    width: 22%;
    padding: 0.8cqw;
    aspect-ratio: 1;
    border: 1px solid #dce9ff;
    border-radius: 50%;
    background: #fff;
    box-shadow: 0 0.6cqw 1.4cqw #6d9fff38;
    color: #333;
    text-align: center;
    text-decoration: none;
    transition: box-shadow 0.2s;
    isolation: isolate;
  }

  .overview-entry::before,
  .overview-entry::after {
    position: absolute;
    z-index: -1;
    border-radius: 50%;
    content: "";
    pointer-events: none;
  }

  .overview-entry::before {
    inset: 6%;
    background: linear-gradient(135deg, var(--entry-tint), #fff 55%, #f3f7ff);
  }

  .overview-entry::after {
    inset: -6%;
    border: 1px dotted #bbd4ff;
  }

  .overview-entry-icon {
    width: clamp(18px, 3.7cqw, 28px);
    height: clamp(18px, 3.7cqw, 28px);
    flex-shrink: 0;
    color: var(--entry-color);
  }

  .overview-entry-title {
    font-size: clamp(12px, 2.1cqw, 16px);
    line-height: 1.3;
    white-space: nowrap;
  }

  .overview-entry-description {
    color: var(--entry-color);
    font-size: clamp(9px, 1.7cqw, 12px);
    line-height: 1.4;
    overflow-wrap: anywhere;
  }

  .overview-entry:hover,
  .overview-entry:focus-visible {
    outline: 2px solid var(--entry-color);
    outline-offset: 2px;
    box-shadow: 0 0 3cqw #3475ff38;
  }

  .overview-entry-top {
    top: 5.3%;
    left: 39%;
  }

  .overview-entry-left {
    --entry-color: #e9233d;
    --entry-tint: #fff1f3;
    top: 40.3%;
    left: 2.5%;
  }

  .overview-entry-right {
    --entry-color: #ed8735;
    --entry-tint: #fff6ed;
    top: 40.3%;
    right: 2%;
  }

  .overview-entry-bottom {
    --entry-color: #4cba60;
    --entry-tint: #f0f9f0;
    bottom: 3.5%;
    left: 39%;
  }

  @keyframes overview-orbit {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .orbit-ring {
      animation: none;
    }

    .overview-entry {
      transition: none;
    }
  }
</style>
