import { readFileSync } from "node:fs";
import { resolve } from "node:path";

describe("score color picker", () => {
  it("includes the three light system preset colors", () => {
    const colors = readFileSync(
      resolve(__dirname, "../src/projects/audit/views/technology-risk-management/score-color.ts"),
      "utf8",
    );

    expect(colors).toContain('"#FFECEB"');
    expect(colors).toContain('"#FFFAE0"');
    expect(colors).toContain('"#F3FFE6"');
  });

  it("constrains the teleported picker and wraps preset swatches", () => {
    const picker = readFileSync(
      resolve(__dirname, "../src/projects/audit/views/technology-risk-management/components/ScoreColorPicker.vue"),
      "utf8",
    );

    expect(picker).toContain(":global(.score-color-picker-popper)");
    expect(picker).toContain('placement="bottom-end"');
    expect(picker).toContain("width: min(260px, calc(100vw - 16px)) !important");
    expect(picker).toContain(".kui-color-picker__swatches--items");
    expect(picker).toContain("grid-template-columns: repeat(auto-fill, 16px)");
  });
});
