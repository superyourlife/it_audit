<template>
  <div class="overview-graphic">
    <svg
      class="overview-rings"
      viewBox="0 0 706 784"
      fill="none"
      aria-hidden="true"
      focusable="false"
    >
      <defs>
        <pattern :id="paintId('grid')" width="24" height="24" patternUnits="userSpaceOnUse">
          <path d="M 12 10 V 14 M 10 12 H 14" stroke="#dbe9fc" stroke-width="0.7" />
          <circle cx="0" cy="0" r="0.65" fill="#dbe9fc" />
        </pattern>
        <radialGradient :id="paintId('halo')">
          <stop offset="0.35" stop-color="#d9efff" stop-opacity="0" />
          <stop offset="0.66" stop-color="#c5e4ff" stop-opacity="0.64" />
          <stop offset="0.82" stop-color="#dfedff" stop-opacity="0.25" />
          <stop offset="1" stop-color="#fff" stop-opacity="0" />
        </radialGradient>
        <radialGradient :id="paintId('well')" cx="43%" cy="36%" r="70%">
          <stop offset="0" stop-color="#fff" stop-opacity="0.3" />
          <stop offset="0.75" stop-color="#edf8ff" stop-opacity="0.5" />
          <stop offset="1" stop-color="#dcedff" stop-opacity="0.72" />
        </radialGradient>
        <linearGradient :id="paintId('orbit-band')" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="#e8f0ff" stop-opacity="0.12" />
          <stop offset="0.5" stop-color="#e7effe" stop-opacity="0.48" />
          <stop offset="1" stop-color="#e4edfc" stop-opacity="0.65" />
        </linearGradient>
        <filter :id="paintId('entry-shadow')" x="-30%" y="-30%" width="160%" height="160%">
          <feDropShadow dx="0" dy="4" stdDeviation="5" flood-color="#3573f3" flood-opacity="0.2" />
        </filter>
      </defs>

      <rect width="706" height="784" fill="#fff" />
      <rect width="706" height="784" :fill="paint('grid')" opacity="0.7" />

      <!-- Fixed rails anchor the four entry points; only the decorative layers rotate. -->
      <circle cx="353" cy="394" r="332" stroke="#a9caff" stroke-width="1.15" />
      <circle cx="353" cy="394" r="306" :stroke="paint('orbit-band')" stroke-width="15" />
      <circle cx="353" cy="394" r="295" stroke="#e8f0ff" stroke-width="2" />
      <circle cx="353" cy="394" r="283" stroke="#dce8fc" stroke-width="0.8" />
      <circle cx="353" cy="394" r="240" stroke="#aecfff" stroke-width="0.8" />

      <g class="overview-orbit overview-orbit-outer">
        <path
          v-for="segment in outerColorArcs"
          :key="segment.color"
          :d="segment.path"
          :stroke="segment.color"
          stroke-width="0.9"
          stroke-dasharray="3 4"
          opacity="0.8"
        />
        <line
          v-for="(tick, index) in outerTicks"
          :key="index"
          v-bind="tick"
          stroke="#bad3fb"
          stroke-width="0.75"
          :opacity="index % 5 === 0 ? 0.75 : 0.32"
        />
      </g>

      <g class="overview-orbit overview-particles">
        <circle
          v-for="(particle, index) in particles"
          :key="index"
          :cx="particle.x"
          :cy="particle.y"
          :r="particle.size"
          fill="#85b7ff"
          :opacity="particle.opacity"
        />
      </g>

      <circle cx="353" cy="394" r="230" :fill="paint('halo')" />
      <circle cx="353" cy="394" r="150" :fill="paint('well')" stroke="#b8d4ff" />
      <circle cx="353" cy="394" r="144" stroke="#b9d9ff" stroke-width="0.75" />
      <circle cx="353" cy="394" r="120" stroke="#cbdcfc" stroke-width="0.8" />

      <g class="overview-orbit overview-core-trail">
        <circle
          v-for="(particle, index) in coreParticles"
          :key="index"
          :cx="particle.x"
          :cy="particle.y"
          :r="particle.size"
          fill="#6caaff"
          :opacity="particle.opacity"
        />
      </g>
      <g class="overview-orbit overview-ticks">
        <line
          v-for="(tick, index) in innerTicks"
          :key="index"
          v-bind="tick"
          stroke="#9cc7ff"
          stroke-width="0.85"
          :opacity="index % 5 === 0 ? 0.55 : 0.3"
        />
      </g>
      <g class="overview-orbit overview-color-arcs">
        <circle
          v-for="arc in colorArcs"
          :key="arc.color"
          cx="353"
          cy="394"
          r="120"
          pathLength="360"
          :stroke="arc.color"
          stroke-width="6"
          stroke-dasharray="19 341"
          :transform="`rotate(${arc.rotation} 353 394)`"
        />
      </g>
    </svg>

    <!-- A real CSS annulus: the transparent centre never covers the text or inner tracks. -->
    <div class="overview-rim" aria-hidden="true"></div>
    <div class="overview-center">
      <span>证券期货业</span>
      <span>网络和信息安全</span>
      <span>态势感知平台</span>
    </div>

    <router-link
      v-for="entry in entries"
      :key="entry.position"
      :to="entry.to"
      :class="['overview-entry', `overview-entry-${entry.position}`]"
      :aria-label="`${entry.title}，${entry.description}`"
      :title="`${entry.title}，${entry.description}`"
    >
      <!-- Figma: 168px dashed orbit, 148px white disc, 128px tinted centre. -->
      <svg
        class="overview-entry-surface"
        viewBox="0 0 168 168"
        fill="none"
        aria-hidden="true"
        focusable="false"
      >
        <defs>
          <linearGradient :id="paintId(`entry-fill-${entry.position}`)" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" class="overview-entry-tint" stop-opacity="0.04" />
            <stop offset="0.5" stop-color="#fff" stop-opacity="0.1" />
            <stop offset="1" stop-color="#3573f3" stop-opacity="0.04" />
          </linearGradient>
        </defs>
        <circle
          cx="84"
          cy="84"
          r="83.5"
          stroke="#3573f3"
          stroke-opacity="0.3"
          stroke-width="1"
          stroke-dasharray="2 2"
        />
        <circle
          cx="84"
          cy="84"
          r="73.5"
          fill="#fff"
          stroke="#3573f3"
          stroke-opacity="0.2"
          stroke-width="1"
          :filter="paint('entry-shadow')"
        />
        <circle cx="84" cy="84" r="64" :fill="paint(`entry-fill-${entry.position}`)" />
      </svg>
      <img
        class="overview-entry-icon"
        :src="entryIcons[entry.position]"
        alt=""
        aria-hidden="true"
        draggable="false"
      />
      <span class="overview-entry-title">{{ entry.title }}</span>
      <span class="overview-entry-description">{{ entry.description }}</span>
    </router-link>
  </div>
</template>

<script setup lang="ts">
  import { useId } from "vue";
  import collectBaseIcon from "../images/icons/collect-base.svg?url";
  import findVulnerabilityIcon from "../images/icons/find-vulnerability.svg?url";
  import identifyRiskIcon from "../images/icons/identify-risk.svg?url";
  import rectifyIcon from "../images/icons/rectify.svg?url";
  import type { OverviewEntry, OverviewPosition } from "../data";

  defineProps<{ entries: readonly OverviewEntry[] }>();

  const CENTER_X = 353;
  const CENTER_Y = 394;
  const instanceId = useId();
  const paintId = (name: string) => `overview-${instanceId}-${name}`;
  const paint = (name: string) => `url(#${paintId(name)})`;
  const entryIcons: Record<OverviewPosition, string> = {
    top: collectBaseIcon,
    left: rectifyIcon,
    right: identifyRiskIcon,
    bottom: findVulnerabilityIcon,
  };

  function pointOnCircle(radius: number, angle: number) {
    const radians = (angle * Math.PI) / 180;
    return {
      x: CENTER_X + Math.cos(radians) * radius,
      y: CENTER_Y + Math.sin(radians) * radius,
    };
  }

  function makeTicks(count: number, radius: number, length: number) {
    return Array.from({ length: count }, (_, index) => {
      const angle = (index * 360) / count;
      const start = pointOnCircle(radius, angle);
      const end = pointOnCircle(radius + (index % 5 === 0 ? length : length / 2), angle);
      return { x1: start.x, y1: start.y, x2: end.x, y2: end.y };
    });
  }

  const outerTicks = makeTicks(100, 283, 16);
  const innerTicks = makeTicks(60, 92, 9);

  function arcPath(radius: number, startAngle: number, endAngle: number) {
    const start = pointOnCircle(radius, startAngle);
    const end = pointOnCircle(radius, endAngle);
    return `M ${start.x} ${start.y} A ${radius} ${radius} 0 0 1 ${end.x} ${end.y}`;
  }

  const outerColorArcs = [
    { color: "#3573f3", path: arcPath(283, -142, -48) },
    { color: "#f79749", path: arcPath(283, -38, 36) },
    { color: "#57bc5c", path: arcPath(283, 46, 134) },
    { color: "#d91622", path: arcPath(283, 144, 222) },
  ];

  // Deterministic geometry keeps remounts steady and avoids a per-frame JS render loop.
  const particles = Array.from({ length: 56 }, (_, index) => ({
    ...pointOnCircle(338 + (index % 3) * 7, index * (360 / 56) + 2),
    size: index % 7 === 0 ? 2.7 : 1.7 + (index % 3) * 0.35,
    opacity: 0.3 + (index % 4) * 0.12,
  }));
  const coreParticles = Array.from({ length: 26 }, (_, index) => ({
    ...pointOnCircle(169 + (index % 3) * 4, 70 + index * 4.4),
    size: index % 4 === 0 ? 1.8 : 1.25,
    opacity: 0.12 + (index / 25) * 0.55,
  }));
  const colorArcs = [
    { color: "#3573f3", rotation: 216 },
    { color: "#ff9746", rotation: 326 },
    { color: "#57bc5c", rotation: 48 },
    { color: "#e10d25", rotation: 132 },
  ];
</script>

<style scoped lang="scss">
  .overview-graphic {
    position: relative;
    width: 100%;
    max-width: var(--overview-max-width, 760px);
    aspect-ratio: 706 / 784;
    isolation: isolate;
    container-type: inline-size;
  }

  .overview-rings {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    overflow: visible;
    pointer-events: none;
  }

  .overview-orbit {
    transform-box: view-box;
    transform-origin: 353px 394px;
    animation: overview-spin 100s linear infinite;
  }

  .overview-particles {
    animation-duration: 120s;
    animation-direction: reverse;
  }

  .overview-core-trail {
    animation-duration: 24s;
  }

  .overview-ticks {
    animation-duration: 60s;
    animation-direction: reverse;
  }

  .overview-color-arcs {
    animation-duration: 48s;
  }

  .overview-rim {
    position: absolute;
    top: 28.9541%;
    left: 26.3456%;
    width: 47.3088%;
    aspect-ratio: 1;
    border-radius: 50%;
    background: conic-gradient(
      from 205deg,
      #79b0ff00 0deg,
      #b6d8ff26 58deg,
      #a0caff80 128deg,
      #81b5ffb3 197deg,
      #5c9aff 242deg,
      #7ab1ff80 286deg,
      #a3caff00 322deg
    );
    -webkit-mask-image: radial-gradient(
      closest-side,
      transparent 89%,
      #000 90%,
      #000 97%,
      transparent 98%
    );
    mask-image: radial-gradient(closest-side, transparent 89%, #000 90%, #000 97%, transparent 98%);
    pointer-events: none;
    animation: overview-spin 24s linear infinite;
  }

  .overview-center {
    position: absolute;
    z-index: 1;
    top: 50.2551%;
    left: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    width: 25.4958%;
    aspect-ratio: 1;
    border-radius: 50%;
    background: linear-gradient(143deg, #ebf8ff 16%, #fff 35%, #fff 71%, #ebf8ff 85%);
    box-shadow:
      0 8px 20px #3573f340,
      inset 0 0 16px #fff9;
    color: #111;
    font-size: clamp(12px, 2.833cqw, 20px);
    font-weight: 600;
    line-height: 1.6;
    text-align: center;
    transform: translate(-50%, -50%);
  }

  .overview-center span {
    display: block;
    white-space: nowrap;
  }

  .overview-entry {
    --entry-color: #3573f3;
    position: absolute;
    z-index: 2;
    display: flex;
    box-sizing: border-box;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    gap: 2px;
    width: 23.796%;
    padding: 8px;
    aspect-ratio: 1;
    border-radius: 50%;
    color: #333;
    text-align: center;
    text-decoration: none;
    transition: transform 0.2s cubic-bezier(0.23, 1, 0.32, 1);
  }

  .overview-entry-surface {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    overflow: visible;
    pointer-events: none;
  }

  .overview-entry-tint {
    stop-color: var(--entry-color);
  }

  .overview-entry > :not(.overview-entry-surface) {
    position: relative;
    z-index: 1;
  }

  .overview-entry-top {
    top: 4.082%;
    left: 38.102%;
  }

  .overview-entry-left {
    --entry-color: #d91622;
    top: 39.031%;
    left: 1.416%;
  }

  .overview-entry-right {
    --entry-color: #f79749;
    top: 39.031%;
    left: 74.788%;
  }

  .overview-entry-bottom {
    --entry-color: #57bc5c;
    top: 75%;
    left: 37.96%;
  }

  .overview-entry-icon {
    flex: none;
    object-fit: contain;
  }

  .overview-entry-top .overview-entry-icon,
  .overview-entry-bottom .overview-entry-icon {
    width: 32px;
    height: 32px;
  }

  .overview-entry-left .overview-entry-icon {
    width: 26px;
    height: 26px;
  }

  .overview-entry-right .overview-entry-icon {
    width: 24px;
    height: 28px;
  }

  .overview-entry-title {
    color: #333;
    font-size: 14px;
    font-weight: 500;
    line-height: 22px;
    white-space: nowrap;
  }

  .overview-entry-description {
    color: var(--entry-color);
    font-size: 12px;
    line-height: 17px;
    white-space: nowrap;
  }

  @media (hover: hover) and (pointer: fine) {
    .overview-entry:hover {
      transform: translateY(-1px) scale(1.015);
    }
  }

  .overview-entry:focus-visible {
    outline: 3px solid #3475ff55;
    outline-offset: 4px;
  }

  @keyframes overview-spin {
    to {
      transform: rotate(360deg);
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .overview-orbit,
    .overview-rim {
      animation: none;
    }

    .overview-entry {
      transition: none;
    }

    .overview-entry:hover {
      transform: none;
    }
  }
</style>
