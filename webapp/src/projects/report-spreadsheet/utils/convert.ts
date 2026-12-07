
export function mmToPx(mm, dpi = 96) {
  return mm * (dpi / 25.4);
}

export function ptToPx(pt, dpi = 96) {
  return pt * (dpi / 72);
}

export const cssUnit = 96 / 72;
