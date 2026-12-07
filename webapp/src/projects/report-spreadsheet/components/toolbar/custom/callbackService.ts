import { action } from "./openDialog/action";

class CallbackService {
  private callbackList: any = [];

  public registerAction(action) {
    this.callbackList.push(action);
  }

  public getActionList() {
    return this.callbackList;
  }

  public getAction(actionCode) {
    return this.callbackList.find((action) => action.value == actionCode);
  }
}

let callbackServiceIns;

export function getCustomBtnCallbackServiceIns() {
  if (!callbackServiceIns) {
    callbackServiceIns = new CallbackService();
    callbackServiceIns.registerAction(action);
  }
  return callbackServiceIns;
}
