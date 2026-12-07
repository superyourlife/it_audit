import type { Dependency } from "@univerjs/core";
import { Inject, Injector, Plugin, touchDependencies, UniverInstanceType } from "@univerjs/core";
import { UpdateCellStyleController } from "./controllers/update-cell-style.controller";

export class ReportThemePlugin extends Plugin {
  static override pluginName: string = "REPORT_THEME_PLUGIN";
  static override type = UniverInstanceType.UNIVER_SHEET;

  constructor(@Inject(Injector) protected readonly _injector: Injector) {
    super();
  }

  override onStarting(): void {
    const dependencies: Dependency[] = [[UpdateCellStyleController]];
    dependencies.forEach((dependency) => this._injector.add(dependency));
  }

  override onReady(): void {
    touchDependencies(this._injector, [[UpdateCellStyleController]]);
  }
}
