class OpenDialogServie {
  private components = {};

  public registerComponent(name, Com, label?) {
    this.components[name] = {
      ...Com,
      label,
    };
  }

  public getComponent(name) {
    return this.components[name];
  }

  public getComponentList() {
    return Object.keys(this.components).map((key) => {
      return {
        value: key,
        label: this.components[key].label || key,
      };
    });
  }
}

let instance;

export function getOpenDialogServiceIns() {
  if (!instance) {
    instance = new OpenDialogServie();
  }
  return instance;
}
