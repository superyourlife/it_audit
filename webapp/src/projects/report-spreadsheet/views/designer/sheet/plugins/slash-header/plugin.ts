import type { Dependency } from "@univerjs/core";
import { Inject, Injector, Plugin, touchDependencies, UniverInstanceType } from "@univerjs/core";
import { UpdateSlashHeaderController } from "./controller/update-slash-header.controller";

export class SlashHeaderPlugin extends Plugin {
  static override pluginName: string = "SLASH_HEADER_PLUGIN";
  static override type = UniverInstanceType.UNIVER_SHEET;

  constructor(@Inject(Injector) protected readonly _injector: Injector) {
    super();
  }

  override onStarting(): void {
    const dependencies: Dependency[] = [[UpdateSlashHeaderController]];
    dependencies.forEach((dependency) => this._injector.add(dependency));
  }

  override onReady(): void {
    touchDependencies(this._injector, [[UpdateSlashHeaderController]]);
  }
}
