import { getCustomBtnCallbackServiceIns } from "./callbackService";
import { OpenDialog, action } from "./openDialog";

class ConfigService {
  private components = {};
  private actionList: any = [];

  public registerComponent(name, Com) {
    this.components[name] = Com;
  }

  public getComponent(name) {
    return this.components[name];
  }

  public registerAction(action) {
    this.actionList.push(action);
  }

  public getActionList() {
    return this.actionList;
  }

  public getAction(actionCode) {
    return this.actionList.find((action) => action.value == actionCode);
  }
}

let configServiceIns;

export function getCustomBtnConfigServiceIns() {
  if (!configServiceIns) {
    configServiceIns = new ConfigService();
    configServiceIns.registerComponent("OpenDialog", OpenDialog);
    configServiceIns.registerAction(action);
    getCustomBtnCallbackServiceIns();
  }
  return configServiceIns;
}
