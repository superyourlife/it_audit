import { defineComponent, ref, computed, watch } from "vue";
import { ElDrawer, ElMessage, ElContainer, ElAside, ElMain, ElHeader } from "element-plus";
import { useComponentTreeStore } from "../../store";
import { getEditor, Editor } from "@szkingdom.koca/lowcode-engine";
import MappingForm from "./components/mapping-form";
import DataInput from "./components/data-input";
import PreviewPane from "./components/preview-pane";
import styles from "./table-form-mapping.module.scss";
import { cloneDeep } from "lodash-es";
import { $hooks } from "../../utils";

export default defineComponent({
  name: "TableFormMapping",

  setup(props, { emit }) {
    const componentTreeStore = useComponentTreeStore();

    const visible = ref(false);
    const mappingFormRef = ref();
    const dataInputRef = ref();
    const jsonArr = ref<Array<any> | null>(null);
    const mapRule = ref<Record<string, any>>({});

    const componentTree = computed(() => componentTreeStore.getComponentTree);

    watch(
      () => componentTreeStore.isMappingVisible,
      (val) => {
        visible.value = val;
      },
    );

    const applyTable = ref<Array<any>>([]);
    const applyForm = ref<Array<any>>([]);

    const areAllComponentsEmpty = (obj: Record<string, any> | null) => {
      if (!obj) {
        return true;
      }
      for (const key in obj) {
        if (Array.isArray(obj[key])) {
          // 检查数组是否为空
          if (obj[key].length !== 0) {
            return false;
          }
        } else {
          // 虽然不知道为何会有不是array的情况 但为了严谨这里还是直接返回true
          return true;
        }
      }
      return true;
    };

    const toggleVisible = () => {
      if (!visible.value && areAllComponentsEmpty(componentTree.value)) {
        ElMessage.warning("当前模板中没有需要映射的组件");
        return;
      }
      if (visible.value) {
        // 清除数据
        jsonArr.value = [];
        applyTable.value = [];
        applyForm.value = [];
      }
      componentTreeStore.setMappingVisible(!visible.value);
    };

    const handleDataMapping = () => {
      const editor: Editor = getEditor();
      const { project } = editor.get("designer");
      const schema = project.currentDocument.schema;
      const { state } = schema;
      const transformedModel = transformComponents(
        state,
        [...applyTable.value, ...applyForm.value],
        mapRule.value,
      );
      let newSchema = Object.assign(schema, { state: { ...transformedModel.state } });
      newSchema = $hooks.replaceComponents(newSchema, [...transformedModel.components]);
      project?.load(newSchema);
      toggleVisible();
    };

    const handleApplyJson = (arr: any[]) => {
      jsonArr.value = $hooks.transformKeys(arr, mapRule.value);
    };

    const handleAcceptMap = (map: Record<string, any>) => {
      mapRule.value = map;
    };

    /**
     * 按照所选规则映射组件属性的方法
     * @param {*} state 元数据中的state变量
     * @param {*} components  当前模板页面中，可被映射的组件数组
     * @param {*} map  映射规则（有可选的既定规则和自定义）
     **/

    function transformComponents(state, components, map) {
      const newState = cloneDeep(state);
      const newComponents = components.map((component) => {
        if (component.children && component.children.length) {
          delete component.children;
        }
        const newComponent = cloneDeep(component);
        if (newComponent?.tagList && Array.isArray(newComponent?.tagList)) {
          newComponent.props.items = [...newComponent.tagList];
          delete newComponent.tagList; // 删掉tagList避免给元数据里面塞太多东西
          return newComponent;
        }

        const propsItems = newComponent.props.items;

        if (typeof propsItems === "object") {
          if (Array.isArray(propsItems)) {
            const transformedItems = $hooks.transformKeys(propsItems, map);
            newComponent.props.items = transformedItems;
          } else if (propsItems.type.toLowerCase() === "jsexpression") {
            // 提取嵌套路径并获取值
            const path = propsItems.value.replace(/^state\.|^page\./, "").split(".");
            let stateValue = newState;
            for (const key of path) {
              if (stateValue && stateValue.hasOwnProperty(key)) {
                stateValue = stateValue[key];
              } else {
                stateValue = undefined;
                break;
              }
            }

            // 如果 state 的对应值是数组，进行转换
            if (Array.isArray(stateValue.defaultValue)) {
              const transformedStateV = $hooks.transformKeys(stateValue.defaultValue, map);

              // 同时生成value的嵌套结构
              const generatedValue = transformedStateV.map((item) => {
                const nestedValue = {};
                for (const key in item) {
                  if (item.hasOwnProperty(key)) {
                    nestedValue[key] = {
                      type: typeof item[key] === "object" ? "infer" : typeof item[key],
                      value: item[key] ? item[key] : "",
                    };
                  }
                }
                return {
                  type: "object",
                  value: nestedValue,
                };
              });

              let updatedState = newState;
              for (let i = 0; i < path.length - 1; i++) {
                updatedState = updatedState[path[i]];
              }

              // 更新 state 的 defaultValue 和 value
              const lastKey = path[path.length - 1];
              updatedState[lastKey].defaultValue = transformedStateV; // 更新 defaultValue
              updatedState[lastKey].value = generatedValue; // 更新 value，确保结构对应
            }
          }
        }

        return newComponent;
      });

      return { state: newState, components: newComponents };
    }

    const handleReceiveTable = (table: any[]) => {
      applyTable.value = [...table];
    };

    const handleReceiveForm = (form: any[]) => {
      applyForm.value = [...form];
    };

    return () => {
      return (
        <div key="component-manager" class="ltfr-code-item">
          <div onClick={toggleVisible}>数据映射</div>
          <ElDrawer
            v-model={visible.value}
            size="100%"
            custom-class="components-manager-modal"
            direction="ltr"
            append-to-body
            onClose={() => {
              componentTreeStore.setMappingVisible(false);
            }}
            v-slots={{
              header: () => <h2>数据映射</h2>,
              default: () => (
                <ElContainer class={styles.tableFormMappingContainer}>
                  <ElHeader height="40px">
                    <div class={styles.infoBanner}>
                      <span>映射规则</span>
                      <p>
                        支持输入自定义json数组，根据左侧边栏的映射规则，注入选中的组件，会覆盖原属性；若无数据输入，则会自动获取schema中选中组件的属性，按照映射规则修改属性值/属性变量值
                      </p>
                    </div>
                  </ElHeader>
                  <ElContainer class={styles.bodyContainer}>
                    <ElAside>
                      <MappingForm
                        ref={mappingFormRef}
                        onProvideMap={handleAcceptMap}
                      ></MappingForm>
                    </ElAside>
                    <ElMain>
                      <ElContainer>
                        <ElHeader height="180px">
                          <DataInput ref={dataInputRef} onApplyJson={handleApplyJson}></DataInput>
                        </ElHeader>
                        <ElMain>
                          <PreviewPane
                            inputJson={jsonArr.value}
                            onApplyToForm={handleReceiveForm}
                            onApplyToTable={handleReceiveTable}
                          ></PreviewPane>
                        </ElMain>
                      </ElContainer>
                    </ElMain>
                  </ElContainer>
                </ElContainer>
              ),
              footer: () => (
                <div class="ltfr-code-item-footer">
                  <ElButton type="default" onClick={toggleVisible}>
                    取消
                  </ElButton>
                  <ElButton type="primary" onClick={handleDataMapping}>
                    应用
                  </ElButton>
                </div>
              ),
            }}
          ></ElDrawer>
        </div>
      );
    };
  },
});
