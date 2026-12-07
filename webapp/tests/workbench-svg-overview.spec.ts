/** @jest-environment node */

import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { compileScript, compileTemplate, parse } from "@vue/compiler-sfc";
import { angularGradientSegments } from "../src/projects/workbench/views/new-workbanch/components/security-overview-gradient";

import {
  coreParticles,
  orbitTrailParticles,
  outerParticles,
  orbitMarkers,
  orbitMarkerPath,
  orbitGuideTicks,
} from "../src/projects/workbench/views/new-workbanch/components/security-overview-particles";

const directory = "src/projects/workbench/views/new-workbanch";
const component = readFileSync(
  resolve(process.cwd(), directory, "components/SecurityOverviewSvg.vue"),
  "utf8",
);
const page = readFileSync(resolve(process.cwd(), directory, "index.vue"), "utf8");

describe("SVG-based security overview variant", () => {
  test("uses a separate component and retains the previous implementation", () => {
    expect(page).toContain('<SecurityOverviewSvg :entries="overviewEntries" />');
    expect(page).toContain('from "./components/SecurityOverviewSvg.vue"');
    const legacy = readFileSync(
      resolve(process.cwd(), directory, "components/SecurityOverview.vue"),
      "utf8",
    );
    expect(legacy).toContain("defineProps<{ entries: readonly OverviewEntry[] }>()");
    expect(legacy).not.toContain("SecurityOverviewSvg");
  });

  test("compiles the actual Vue script and SVG template", () => {
    const filename = "SecurityOverviewSvg.vue";
    const { descriptor, errors } = parse(component, { filename });
    expect(errors).toEqual([]);
    const script = compileScript(descriptor, { id: "svg-overview-test" });
    const template = compileTemplate({
      id: "svg-overview-test",
      filename,
      source: descriptor.template!.content,
      compilerOptions: { bindingMetadata: script.bindings },
    });
    expect(template.errors).toEqual([]);
  });

  test("retains the supplied SVG coordinate systems, original dashes and four arc paths", () => {
    expect(component).toContain('viewBox="0 0 706 788"');
    expect(component).toContain('viewBox="0 0 590 590"');
    expect(component).toContain('viewBox="0 0 400 440"');
    expect(component).toContain("M577.993 293.005C577.998 293.67 578 294.335 578 295");
    for (const arc of [
      "M297.845 150.53C305.809 161.746 311.784 174.247 315.511 187.487",
      "M119.626 309.106C109.412 299.893 100.858 288.993 94.3383 276.882",
      "M282.355 307.28C272.35 316.72 260.798 324.369 248.201 329.894",
      "M101.804 151.03C109.71 139.774 119.493 129.961 130.724 122.021",
    ]) {
      expect(component).toContain(arc);
    }
  });

  test("does not reintroduce the embedded PNG or rasterize the animation", () => {
    expect(component).not.toMatch(/<image\b|data:image\/|<canvas\b|v-html=/i);
    expect(component).toContain('patternUnits="userSpaceOnUse"');
    expect(component).toContain('class="svg-orbit-rotation"');
    expect(component).toContain('class="svg-core-arcs"');
  });

  test("namespaces paint servers per instance and preserves accessible business links", () => {
    expect(component).toContain("const instanceId = useId()");
    expect(component).not.toMatch(/(?<!:)\bid="/);
    expect(component).toContain(':to="entry.to"');
    expect(component).toContain(':aria-label="`${entry.title}，${entry.description}`"');
    expect(component).toContain('aria-label="证券期货业网络和信息安全态势感知平台"');
    expect(component).toContain('stroke-dasharray="2 2"');
    expect(component).toContain('r="83.5"');
    expect(component).toContain('r="73.5"');
    expect(component).toContain('r="64"');
  });

  test("keeps the original centre fixed and provides a reduced-motion variant", () => {
    const styles = component.slice(component.indexOf("<style"));
    expect(styles).toContain("transform-origin: 353px 394px");
    expect(styles).toContain("transform-origin: 200px 220px");
    expect(styles).not.toMatch(/\.svg-core\s*\{/);
    const reduced = styles.slice(styles.indexOf("@media (prefers-reduced-motion: reduce)"));
    for (const layer of [
      ".svg-orbit-rotation",
      ".svg-orbit-particles",
      ".svg-inner-ticks",
      ".svg-core-arcs",
      ".overview-rim",
    ]) {
      expect(reduced).toContain(layer);
    }
    expect(reduced).toContain("animation: none");
  });
  test("bounds animated paint and does not size the page from animated overflow", () => {
    expect(component.match(/<foreignObject\b/g) ?? []).toHaveLength(0);
    expect(component).toContain("contain: layout paint");
    expect(page).toContain("canvasRef.value?.offsetHeight");
    expect(page).not.toContain("canvasRef.value?.scrollHeight");
    expect(page).toContain("scrollbar-gutter: stable");
    expect(page).toContain("requestAnimationFrame");
    expect(page).toContain("cancelAnimationFrame");
  });
  test("keeps every gradient sector inside a fixed unit paint box", () => {
    expect(angularGradientSegments).toHaveLength(180);
    for (const segment of angularGradientSegments) {
      expect(segment.path).toMatch(/^M 0 0 L .+ A 1\.05 1\.05 0 0 1 .+ Z$/);
      const coordinates = segment.path.match(/-?\d+(?:\.\d+)?/g)!.map(Number);
      expect(coordinates.every((value) => Number.isFinite(value) && Math.abs(value) <= 1.05)).toBe(
        true,
      );
    }
  });

  test("blends the four supplied colours continuously without HTML paint layers", () => {
    const channels = angularGradientSegments.map((segment) =>
      segment.color.match(/\d+/g)!.map(Number),
    );
    expect(channels[0]).toEqual([55, 115, 241]);
    for (let index = 0; index < channels.length; index++) {
      const current = channels[index];
      const next = channels[(index + 1) % channels.length];
      expect(current.every((value) => Number.isInteger(value) && value >= 0 && value <= 255)).toBe(
        true,
      );
      expect(current.every((value, channel) => Math.abs(value - next[channel]) <= 5)).toBe(true);
    }
    expect(component.match(/<use\b/g) ?? []).toHaveLength(3);
    expect(component).toContain('maskUnits="userSpaceOnUse"');
  });
  test("does not draw the extra complete second outer rail", () => {
    expect(component.match(/<circle[^>]+r="308"[^>]*>/g) ?? []).toHaveLength(0);
  });

  test("draws separate fading particle arcs beside the core and inner orbit", () => {
    expect(component.match(/class="svg-core-particles"/g) ?? []).toHaveLength(1);
    expect(component.match(/class="svg-orbit-trail"/g) ?? []).toHaveLength(1);
    const reduced = component.slice(component.indexOf("@media (prefers-reduced-motion: reduce)"));
    expect(reduced.includes(".svg-core-particles")).toBe(true);
    expect(reduced.includes(".svg-orbit-trail")).toBe(true);
  });
  test("places 35 equally spaced outer dots on one radius, not three staggered radii", () => {
    expect(outerParticles).toHaveLength(35);
    for (let index = 0; index < outerParticles.length; index++) {
      const particle = outerParticles[index];
      const next = outerParticles[(index + 1) % outerParticles.length];
      expect(Math.hypot(particle.x - 353, particle.y - 394)).toBeCloseTo(339, 8);
      expect(particle.size).toBe(2.6);
      const angle = Math.atan2(particle.y - 394, particle.x - 353);
      const nextAngle = Math.atan2(next.y - 394, next.x - 353);
      const step = (nextAngle - angle + Math.PI * 2) % (Math.PI * 2);
      expect(step).toBeCloseTo((Math.PI * 2) / 35, 8);
    }
  });

  test("fades the inner particle arcs while keeping them on their own fixed tracks", () => {
    expect(coreParticles).toHaveLength(26);
    expect(orbitTrailParticles).toHaveLength(25);
    expect(coreParticles[0].x).toBeCloseTo(353, 8);
    expect(coreParticles[0].y).toBeCloseTo(564, 8);
    for (const [particles, radius] of [
      [coreParticles, 170],
      [orbitTrailParticles, 230],
    ] as const) {
      for (let index = 0; index < particles.length; index++) {
        const particle = particles[index];
        expect(Math.hypot(particle.x - 353, particle.y - 394)).toBeCloseTo(radius, 8);
        if (index > 0) expect(particle.opacity).toBeLessThan(particles[index - 1].opacity);
      }
      expect(particles[particles.length - 1].opacity).toBeLessThan(0.05);
    }
  });

  test("contains all particle geometry within the fixed graphic bounds", () => {
    for (const particle of [
      ...outerParticles,
      ...coreParticles,
      ...orbitTrailParticles,
      ...orbitMarkers,
    ]) {
      expect(particle.x - particle.size).toBeGreaterThanOrEqual(0);
      expect(particle.x + particle.size).toBeLessThanOrEqual(706);
      expect(particle.y - particle.size).toBeGreaterThanOrEqual(0);
      expect(particle.y + particle.size).toBeLessThanOrEqual(788);
      expect(particle.opacity).toBeGreaterThanOrEqual(0);
      expect(particle.opacity).toBeLessThanOrEqual(1);
    }
  });
  test("adds four visible blue markers to the existing third rail", () => {
    expect(orbitMarkers).toHaveLength(4);
    expect(component).toContain('class="svg-orbit-markers"');
    expect(component).toContain('v-for="(marker, index) in orbitMarkers"');
    for (const marker of orbitMarkers) {
      expect(Math.hypot(marker.x - 353, marker.y - 394)).toBeCloseTo(246, 8);
      expect(marker.size).toBe(5);
      expect(Math.hypot(marker.x - 353, marker.y - 394) - 240).toBeCloseTo(6, 8);
    }
    expect(orbitMarkers.filter((marker) => marker.x < 353)).toHaveLength(2);
    expect(orbitMarkers.filter((marker) => marker.y < 394)).toHaveLength(2);
  });

  test("enlarges only the soft blue halo without expanding the third rail", () => {
    const halo = component.match(/<circle[^>]+class="svg-core-halo"[^>]*>/)?.[0];
    expect(halo).toBeDefined();
    expect(halo).toContain('r="235"');
    expect(halo).toContain(`:fill="paint('ambient')"`);
    expect(component).toContain('<circle cx="353" cy="394" r="240"');
  });
  test("uses outward-facing half-disc markers instead of circular dots", () => {
    const group = component.match(/<g class="svg-orbit-markers">([\s\S]*?)<\/g>/)?.[1] ?? "";
    expect(group.includes("<path")).toBe(true);
    expect(group.includes("<circle")).toBe(false);
    expect(group.includes("marker.rotation")).toBe(true);
  });

  test("distinguishes the upper-left guide arc from the broad lower-right fading sector", () => {
    expect(component.includes('class="svg-orbit-guides"')).toBe(true);
    expect(component.includes('class="svg-orbit-guide-ticks"')).toBe(true);
    expect(component.includes('class="svg-upper-left-trail"')).toBe(true);
    expect(component.includes('class="svg-lower-right-trail"')).toBe(true);
  });

  test("orients each marker's flat edge toward the central disc", () => {
    expect(orbitMarkerPath).toBe("M 0 -5 A 5 5 0 0 1 0 5 Z");
    for (const marker of orbitMarkers) {
      const direction = (Math.atan2(marker.y - 394, marker.x - 353) * 180) / Math.PI;
      expect(marker.rotation).toBeCloseTo(direction, 8);
      expect(Math.hypot(marker.x - 353, marker.y - 394) - marker.size).toBeGreaterThan(240);
    }
  });

  test("starts the long outer guide ticks in the upper-left quadrant", () => {
    expect(orbitGuideTicks).toHaveLength(10);
    for (const tick of orbitGuideTicks) {
      expect(Math.hypot(tick.x1 - 353, tick.y1 - 394)).toBeCloseTo(280, 8);
      expect(Math.hypot(tick.x2 - 353, tick.y2 - 394)).toBeCloseTo(306, 8);
      expect(tick.x1).toBeLessThanOrEqual(353 + 1e-8);
      expect(tick.y1).toBeLessThanOrEqual(394 + 1e-8);
      expect(tick.x2).toBeGreaterThanOrEqual(0);
      expect(tick.y2).toBeGreaterThanOrEqual(0);
    }
  });
  test("keeps the two guide details fixed without stopping other orbit animations", () => {
    const styles = component.slice(component.indexOf("<style"));
    const sharedRule = styles.match(/\.svg-orbit-rotation,[^{]*\{([^}]+)\}/);
    expect(sharedRule?.[0]).not.toContain(".svg-orbit-guides");
    expect(sharedRule?.[1]).toContain("animation: overview-svg-spin 100s linear infinite");
    expect(styles).not.toMatch(/\.svg-orbit-guides\s*\{/);
    expect(component).toContain('class="svg-orbit-guides"');
    expect(component).toContain('class="svg-upper-left-trail"');
    expect(component).toContain('class="svg-lower-right-trail"');
  });
});
