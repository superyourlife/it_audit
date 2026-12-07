import { defineComponent, computed, reactive, provide } from "vue";
import styles from "./SettingPane.module.scss";
import { getEditor, SetterItem } from "@szkingdom.koca/lowcode-engine";
import { EventSettingPane } from "./event-setting-pane";
import type { Editor } from "@szkingdom.koca/lowcode-engine";
import SetterGroup from "./setter-group";
export default defineComponent({
  name: "SettingPane",
  components: { SetterItem, SetterGroup, EventSettingPane },
  props: {
    codeModel: {
      type: Object,
      default: () => ({}),
    },
    config: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const editor: Editor = getEditor();
    const designer = editor.get("designer");
    const tempModel = reactive({});

    const tabs = [
      {
        name: "attr",
        label: "属性",
      },
      {
        name: "code",
        label: "编码",
      },
    ];

    const vModel: any = {
      label: "v-model",
      prop: "v-model",
      setter: {
        element: "DataModel",
        props: {
          readOnly: true,
        },
      },
      supportVariable: true,
    };

    const vIf: any = {
      label: "v-if",
      prop: "v-if",
      setter: "Input",
      supportVariable: true,
    };

    const activeTab = ref("attr");
    const activeTab2 = ref([]);

    provide("propsSettingActiveName", activeTab2);

    function handleSetTab(tab) {
      activeTab.value = tab.name;
    }

    const node = computed(() => {
      const dragging = designer.dragon.dragging;
      const doc = designer.project.currentDocument;
      const selection = doc?.selection;
      return dragging ? [] : selection?.getNodes()[0] ?? [];
    });

    const entry = computed<any>(() => {
      return node.value?.settingEntry ?? null;
    });

    const events = computed<any>(() => {
      if (!node.value) return [];
      // const node = node.value;
      const doc = designer.project.currentDocument;
      const comEvents = doc.designData[node.value.id]?.events || [];
      // activeName.value变化时，重新获取动态事件
      void activeTab.value;
      const dynamicEvents =
        node.value?.componentMeta?.configure?.supports?.dynamicEvents?.(node.value) || [];
      return [...(entry.value?.configure?.supports?.events || []), ...comEvents, ...dynamicEvents];
    });

    const COMMON_ATTR_KEYS = ["label", "prop", "tips", "placeholder", "required"];
    const WORKFLOW_ATTR_KEYS = ["_p", "_pl", "_pd"];
    const STYLE_ATTR_KEYS = ["width"];
    const CODE_ATTR_KEYS = ["rules"];

    const commonAttrs = computed(() => {
      return (entry.value?.props ?? []).filter((attr) => COMMON_ATTR_KEYS.includes(attr.prop));
    });

    const workflowAttrs = computed(() => {
      return (entry.value?.props ?? []).filter((attr) => WORKFLOW_ATTR_KEYS.includes(attr.prop));
    });

    // 组件的属性
    const compAttrs = computed(() => {
      return (entry.value?.props ?? []).filter(
        (attr) =>
          ![
            ...COMMON_ATTR_KEYS,
            ...STYLE_ATTR_KEYS,
            ...WORKFLOW_ATTR_KEYS,
            ...CODE_ATTR_KEYS,
          ].includes(attr.prop),
      );
    });

    const styleAttrs = computed(() => {
      return (entry.value?.props ?? []).filter((attr) => STYLE_ATTR_KEYS.includes(attr.prop));
    });

    const codeAttrs = computed(() => {
      return (entry.value?.props ?? []).filter((attr) => CODE_ATTR_KEYS.includes(attr.prop));
    });

    // v-model

    const vModelAttr = computed(() => {
      return entry.value?.configure?.supports?.["v-model"];
    });

    const conditionAttr = computed(() => {
      return entry.value?.configure?.supports?.["v-if"];
    });

    return () => (
      <div class={styles["setting-pane"]}>
        <div class={styles["pane-header"]}>
          <ul class={styles["tabs-list"]}>
            {tabs.map((tab) => (
              <li
                class={[styles["tabs-item"], tab.name === activeTab.value && styles["is-current"]]}
                onClick={() => handleSetTab(tab)}
              >
                {tab.label}
              </li>
            ))}
          </ul>
        </div>
        <div class={styles["comp-name"]}>{entry.value?.propsValue.compName}</div>
        <div class={styles["setter-list"]}>
          <el-collapse v-model={activeTab2.value} style={{ height: "100%" }}>
            <kui-scrollbar>
              {/* 属性相关的设置 */}
              <div v-show={activeTab.value === "attr"}>
                {/* 通用属性 */}
                <div class={styles["common-attr-group"]}>
                  {commonAttrs.value.map((item) => (
                    <setter-item
                      item={item}
                      key={node.value.id}
                      propModel={entry.value?.propsValue}
                      tempModel={tempModel}
                      node={node.value}
                      inline={false}
                    ></setter-item>
                  ))}
                </div>
                {/* 属性分类 */}
                {workflowAttrs.value.length ? (
                  <setter-group
                    key={node.value.id}
                    groupName="工作流属性"
                    setter-list={workflowAttrs.value}
                    temp-model={tempModel}
                    prop-model={entry.value?.propsValue}
                    node={node.value}
                  ></setter-group>
                ) : null}

                {compAttrs.value.length ? (
                  <setter-group
                    key={node.value.id}
                    groupName="组件设置"
                    setter-list={compAttrs.value}
                    temp-model={tempModel}
                    prop-model={entry.value?.propsValue}
                    node={node.value}
                  >
                    {{
                      vModel: vModelAttr.value
                        ? () => (
                            <setter-item
                              item={vModel}
                              propModel={entry.value.code}
                              node={node.value}
                              inline={false}
                            ></setter-item>
                          )
                        : null,
                    }}
                  </setter-group>
                ) : null}

                {styleAttrs.value.length ? (
                  <setter-group
                    key={node.value.id}
                    groupName="样式设置"
                    setter-list={styleAttrs.value}
                    temp-model={tempModel}
                    prop-model={entry.value?.propsValue}
                    node={node.value}
                  ></setter-group>
                ) : null}
              </div>
              {/*  */}
              <div v-show={activeTab.value === "code"}>
                {/* 条件 */}
                {conditionAttr.value ? (
                  <setter-group
                    key={node.value.id}
                    groupName="条件"
                    setter-list={[vIf]}
                    temp-model={tempModel}
                    prop-model={entry.value?.code?.condition}
                    node={node.value}
                  ></setter-group>
                ) : // <SetterItem
                //   item={vIf}
                //   propModel={entry.value?.code?.condition}
                //   inline={false}
                //   node={node.value}
                // />
                null}
                {codeAttrs.value.length ? (
                  <setter-group
                    key={node.value.id}
                    groupName="校验规则"
                    setter-list={codeAttrs.value}
                    temp-model={tempModel}
                    prop-model={entry.value?.propsValue}
                    node={node.value}
                  ></setter-group>
                ) : null}
                <EventSettingPane
                  events={events.value}
                  doc={designer.project.currentDocument}
                  propModel={entry.value?.events || {}}
                  propsValue={entry.value?.propsValue}
                />
              </div>
            </kui-scrollbar>
          </el-collapse>
        </div>
      </div>
    );
  },
});
