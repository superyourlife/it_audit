interface AngularGradientSegment {
  path: string;
  color: string;
}

const colorStops: readonly (readonly [number, number, number])[] = [
  [53, 115, 243],
  [247, 151, 73],
  [87, 188, 92],
  [217, 22, 34],
  [53, 115, 243],
];
const SEGMENT_COUNT = 180;
const RADIUS = 1.05;

function point(angle: number) {
  const radians = ((angle - 90) * Math.PI) / 180;
  return `${(Math.cos(radians) * RADIUS).toFixed(6)} ${(Math.sin(radians) * RADIUS).toFixed(6)}`;
}

// One bounded, immutable paint server replaces the exported HTML conic gradients.
// Geometry is computed once, not during animation; the existing SVG masks shape the rings.
export const angularGradientSegments: readonly AngularGradientSegment[] = Array.from(
  { length: SEGMENT_COUNT },
  (_, index) => {
    const startAngle = (index * 360) / SEGMENT_COUNT;
    const endAngle = ((index + 1) * 360) / SEGMENT_COUNT;
    const position = (startAngle + endAngle) / 2 / 90;
    const quadrant = Math.floor(position);
    const progress = position - quadrant;
    const startColor = colorStops[quadrant];
    const endColor = colorStops[quadrant + 1];
    const channels = startColor.map((channel, i) =>
      Math.round(channel + (endColor[i] - channel) * progress),
    );
    return {
      // A slight overlap prevents anti-aliased seams between adjacent wedges.
      path: `M 0 0 L ${point(startAngle - 0.02)} A ${RADIUS} ${RADIUS} 0 0 1 ${point(endAngle + 0.02)} Z`,
      color: `rgb(${channels.join(", ")})`,
    };
  },
);
