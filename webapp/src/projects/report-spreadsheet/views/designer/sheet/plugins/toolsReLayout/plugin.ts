import type { Dependency } from "@univerjs/core";
import { Inject, Injector, Plugin, UniverInstanceType } from "@univerjs/core";
import { StartTabController } from "./controllers/start-tab.controller";
import { ToolsTabController } from "./controllers/tools-tab.controller";
import { PageTabController } from "./controllers/page-tab.controller";
import { InsertTabController } from "./controllers/insert-tab.controller";
import { RowColHeaderController } from "./controllers/row-col-header.controller";
import { SettingTabController } from "./controllers/setting-tab.controller";
import { PreviewTabController } from "./controllers/preview-tab.controller";

const SHEET_TOOLS_RE_LAYOUT_PLUGIN = "SHEET_TOOLS_RE_LAYOUT_PLUGIN";

class ToolsReLayoutPlugin extends Plugin {
  static override type = UniverInstanceType.UNIVER_SHEET;
  static override pluginName = SHEET_TOOLS_RE_LAYOUT_PLUGIN;

  constructor(@Inject(Injector) protected readonly _injector: Injector) {
    super();
  }

  override onStarting(): void {
    (
      [
        [StartTabController],
        [ToolsTabController],
        [PageTabController],
        [RowColHeaderController],
        [InsertTabController],
        [SettingTabController],
        [PreviewTabController],
      ] as unknown as Dependency[]
    ).forEach((d) => this._injector.add(d));
  }

  onReady(): void {
    this._injector.get(StartTabController);
    this._injector.get(ToolsTabController);
    this._injector.get(PageTabController);
    this._injector.get(RowColHeaderController);
    this._injector.get(InsertTabController);
    this._injector.get(SettingTabController);
    this._injector.get(PreviewTabController);
  }
}

export default ToolsReLayoutPlugin;
