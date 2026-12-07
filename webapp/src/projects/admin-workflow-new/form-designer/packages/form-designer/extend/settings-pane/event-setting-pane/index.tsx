import { computed, defineComponent } from "vue";
import {
  Editor,
  getEditor,
  InnerCodePane,
  ConfigureSupportEvent,
} from "@szkingdom.koca/lowcode-engine";
import "./index.scss";
import EmptyHolder from "./empty-holder";
import { isObject } from "lodash-es";

export const EventSettingPane = defineComponent({
  name: "EventSettingPane",
  props: ["events", "doc", "propModel"],
  setup(props) {
    const editor: Editor = getEditor();

    const webEvents = ["click", "mouseenter", "mouseleave", "mouseover"];

    const bindedEvents = computed(() => {
      return Object.keys(props.propModel).filter((key) => !!props.propModel[key]);
    });

    const bindFunc = (e: string) => {
      props.doc.model.show(
        "select",
        {
          prop: e,
          parentModel: props.propModel,
          path: props.propModel[e]?.value,
        },
        ["method"],
      );
    };

    const unbindFunc = (e: string) => {
      const oldvalue = props.propModel[e];
      props.propModel[e] = !isObject(oldvalue) ? oldvalue : (oldvalue as any).mock;
    };

    const getMethodName = (path: string) => {
      const lastIndex = path.lastIndexOf(".");
      return path.substring(lastIndex + 1);
    };

    const getEventArgs = (name) => {
      const event = props.events.find((e) => e?.name === name);
      return event ? event.args : null;
    };

    const createFun = (e: string) => {
      const eventArgs = getEventArgs(e);
      const name = eventArgs ? props.doc.setMethod(e, eventArgs) : props.doc.setMethod(e);

      // eslint-disable-next-line vue/no-mutating-props
      props.propModel[e] = {
        type: "JSExpression",
        value: `$page.method.${name}`,
        mock: "",
      };
      props.doc.model.select({
        path: `method_${name}`,
      });
      editor.emit("pannel-codeEditor", InnerCodePane.LC_SELF_VUE);
    };

    const showCodeEditor = (path: string) => {
      const name = getMethodName(path);
      props.doc.model.select({
        path: `method_${name}`,
      });
      editor.emit("pannel-codeEditor", InnerCodePane.LC_SELF_VUE);
    };

    return () => {
      const { propModel, events } = props;
      return (
        <div class="lc-event-setting-pane">
          <lc-popover
            position="bottom"
            width="260px"
            v-slots={{
              reference() {
                return <lc-button class="bind-btn">绑定自带事件</lc-button>;
              },
              default() {
                return (
                  <div class="lc-event-list">
                    {events.map((e: ConfigureSupportEvent) => {
                      const label = isObject(e) ? e.name : e;
                      return (
                        <div class={["item", bindedEvents.value.includes(label) && "binded"]}>
                          <div class="label">{label}</div>
                          <div class="tools">
                            <lc-button type="text" onClick={() => bindFunc(label)}>
                              绑定
                            </lc-button>
                            <lc-button type="text" onClick={() => createFun(label)}>
                              快速新建
                            </lc-button>
                          </div>
                        </div>
                      );
                    })}
                    <kui-divider>原生事件</kui-divider>
                    {webEvents
                      .filter((e: string) => {
                        return !events.includes(e);
                      })
                      .map((e: string) => {
                        return (
                          <div class={["item", bindedEvents.value.includes(e) && "binded"]}>
                            <div class="label">{e}</div>
                            <div class="tools">
                              <lc-button type="text" onClick={() => bindFunc(e)}>
                                绑定
                              </lc-button>
                              <lc-button type="text" onClick={() => createFun(e)}>
                                快速新建
                              </lc-button>
                            </div>
                          </div>
                        );
                      })}
                  </div>
                );
              },
            }}
          ></lc-popover>
          <div class="bind-events-list">
            {bindedEvents.value.length > 0 ? (
              bindedEvents.value.map((e: string) => {
                return (
                  <div class="card">
                    <div class="left">
                      <div class="event-name">{e}</div>
                      <div class="event-func" onClick={() => showCodeEditor(propModel[e].value)}>
                        <lc-icon name="lc-icon-relation" font-size="16px"></lc-icon>
                        <span class="method-name">{getMethodName(propModel[e].value)}</span>
                      </div>
                    </div>
                    <div class="right">
                      <lc-icon
                        name="lc-icon-edit tool"
                        onClick={() => bindFunc(e)}
                        title="修改"
                      ></lc-icon>
                      <lc-icon
                        name="lc-icon-delete tool"
                        onClick={() => unbindFunc(e)}
                        title="解除绑定"
                      ></lc-icon>
                    </div>
                  </div>
                );
              })
            ) : (
              <EmptyHolder placeHolder="暂未绑定事件"></EmptyHolder>
            )}
          </div>
        </div>
      );
    };
  },
});
