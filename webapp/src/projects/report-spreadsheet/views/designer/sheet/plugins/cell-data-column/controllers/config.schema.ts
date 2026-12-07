import type { MenuConfig } from "@univerjs/ui";

export const DATA_COLUMN_PLUGIN_CONFIG_KEY = "data-column.config";

export const configSymbol = Symbol(DATA_COLUMN_PLUGIN_CONFIG_KEY);

export interface IUniverDataColumnConfig {
  menu?: MenuConfig;
}

export const defaultPluginConfig: IUniverDataColumnConfig = {};
