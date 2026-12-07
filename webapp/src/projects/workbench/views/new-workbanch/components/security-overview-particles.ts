interface OverviewParticle {
  x: number;
  y: number;
  size: number;
  opacity: number;
}

const CENTER_X = 353;
const CENTER_Y = 394;

function pointOnCircle(radius: number, angle: number) {
  const radians = (angle * Math.PI) / 180;
  return {
    x: CENTER_X + Math.cos(radians) * radius,
    y: CENTER_Y + Math.sin(radians) * radius,
  };
}

// The reference has one evenly spaced track, not three alternating particle radii.
export const outerParticles: readonly OverviewParticle[] = Array.from(
  { length: 35 },
  (_, index) => {
    const angle = -2.7 + (index * 360) / 35;
    return {
      ...pointOnCircle(339, angle),
      size: 2.6,
      opacity: 0.5 + Math.cos((angle * Math.PI) / 180) * 0.055,
    };
  },
);

// A short tail outside the central 150px disc, strongest at the bottom and fading left.
export const coreParticles: readonly OverviewParticle[] = Array.from({ length: 26 }, (_, index) => {
  const progress = index / 25;
  return {
    ...pointOnCircle(170, 90 + progress * 100),
    size: 1.5,
    opacity: 0.02 + 0.86 * (1 - progress) ** 1.6,
  };
});

// The fainter lower-right dotted arc sits just inside the existing 240px rail.
export const orbitTrailParticles: readonly OverviewParticle[] = Array.from(
  { length: 25 },
  (_, index) => {
    const progress = index / 24;
    return {
      ...pointOnCircle(230, progress * 90),
      size: 1.35,
      opacity: 0.04 + 0.5 * (1 - progress) ** 1.4,
    };
  },
);

interface OrbitMarker extends OverviewParticle {
  rotation: number;
}

// A half-disc with the straight edge facing the centre, not a full circular particle.
export const orbitMarkerPath = "M 0 -5 A 5 5 0 0 1 0 5 Z";
export const orbitMarkers: readonly OrbitMarker[] = [-150, -30, 30, 150].map((angle) => ({
  ...pointOnCircle(246, angle),
  size: 5,
  opacity: 0.8,
  rotation: angle,
}));

// The reference only has these outward ticks in the upper-left quadrant.
export const orbitGuideTicks = Array.from({ length: 10 }, (_, index) => {
  const angle = 180 + index * 10;
  const start = pointOnCircle(280, angle);
  const end = pointOnCircle(306, angle);
  return { x1: start.x, y1: start.y, x2: end.x, y2: end.y };
});
