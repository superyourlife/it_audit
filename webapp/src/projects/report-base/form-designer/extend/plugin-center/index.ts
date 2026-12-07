/**
 * 表单设计器插件中心
 * 提供统一的接口来注册和获取组件、材料和设置器
 */

interface ComponentItem {
  [key: string]: any;
}

interface MaterialItem {
  [key: string]: any;
}

interface SetterItem {
  [key: string]: any;
}

class PluginCenter {
  private static instance: PluginCenter;
  private components: Record<string, ComponentItem>;
  private materials: Record<string, MaterialItem>;
  private setters: Record<string, SetterItem>;

  private constructor() {
    this.components = {};
    this.materials = {};
    this.setters = {};
  }

  /**
   * 获取插件中心单例
   */
  public static getInstance(): PluginCenter {
    if (!PluginCenter.instance) {
      PluginCenter.instance = new PluginCenter();
    }
    return PluginCenter.instance;
  }

  /**
   * 注册组件
   * @param name 组件名称
   * @param component 组件定义
   * @param override 是否覆盖已存在的组件
   */
  public registerComponent(name: string, component: ComponentItem, override = false): void {
    if (this.components[name] && !override) {
      console.warn(`Component ${name} already exists. Set override to true to force register.`);
      return;
    }
    this.components[name] = component;
  }

  /**
   * 批量注册组件
   * @param components 组件映射表
   * @param override 是否覆盖已存在的组件
   */
  public registerComponents(components: Record<string, ComponentItem>, override = false): void {
    Object.entries(components).forEach(([name, component]) => {
      this.registerComponent(name, component, override);
    });
  }

  /**
   * 获取所有注册的组件
   */
  public getComponents(): Record<string, ComponentItem> {
    Object.values(
      import.meta.glob("/src/projects/*/report-extend.(tsx|ts)", { eager: true }),
    ).forEach((module: any) => {
      if (typeof module.extendFormDesigner === "function") {
        module.extendFormDesigner(PluginCenter.getInstance());
      }
    });
    return { ...this.components };
  }

  /**
   * 注册材料
   * @param name 材料名称
   * @param material 材料定义
   * @param override 是否覆盖已存在的材料
   */
  public registerMaterial(name: string, material: MaterialItem, override = false): void {
    if (this.materials[name] && !override) {
      console.warn(`Material ${name} already exists. Set override to true to force register.`);
      return;
    }
    this.materials[name] = material;
  }

  /**
   * 批量注册材料
   * @param materials 材料映射表
   * @param override 是否覆盖已存在的材料
   */
  public registerMaterials(materials: Record<string, MaterialItem>, override = false): void {
    Object.entries(materials).forEach(([name, material]) => {
      this.registerMaterial(name, material, override);
    });
  }

  /**
   * 获取所有注册的材料
   */
  public getMaterials(): Record<string, MaterialItem> {
    return { ...this.materials };
  }

  /**
   * 注册设置器
   * @param name 设置器名称
   * @param setter 设置器定义
   * @param override 是否覆盖已存在的设置器
   */
  public registerSetter(name: string, setter: SetterItem, override = false): void {
    if (this.setters[name] && !override) {
      console.warn(`Setter ${name} already exists. Set override to true to force register.`);
      return;
    }
    this.setters[name] = setter;
  }

  /**
   * 批量注册设置器
   * @param setters 设置器映射表
   * @param override 是否覆盖已存在的设置器
   */
  public registerSetters(setters: Record<string, SetterItem>, override = false): void {
    Object.entries(setters).forEach(([name, setter]) => {
      this.registerSetter(name, setter, override);
    });
  }

  /**
   * 获取所有注册的设置器
   */
  public getSetters(): Record<string, SetterItem> {
    return { ...this.setters };
  }

  /**
   * 清空所有注册的组件、材料和设置器
   */
  public clear(): void {
    this.components = {};
    this.materials = {};
    this.setters = {};
  }
}

export default PluginCenter.getInstance();
