import { defineComponent, reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { Close, Edit } from "@element-plus/icons-vue";
import { Calendar, Clock, Copy, Paste } from "@szkingdom.koca/icons-vue";
import { merge } from "lodash-es";
import { VueDraggableNext as Draggable } from "vue-draggable-next";
import { useI18n } from "@szkingdom.koca/template/hooks";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import PageHeaderRender from "../PageHeaderRender";
import PageHeaderItemSetting from "../PageHeaderItemSetting";
import "./index.scss";

let sid = 1;

const defaultStructFactory = () => ({
  left: {
    elements: [],
  },
  center: {
    elements: [],
  },
  right: {
    elements: [],
  },
});

const typeToIcon = {
  text: "ab",
  formula: "fx",
  cur_page: "yema",
  total_page: "yeshu",
  date: "date",
  time: "time",
  br: "insert_br",
};

export default defineComponent({
  props: {
    defaultEnable: {
      type: Boolean,
      default: false,
    },
    modelValue: {
      type: Object,
      default: defaultStructFactory,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const selectItem = ref("left");
    const dialog = ref();
    const initState = () => {
      const res = merge(defaultStructFactory(), props.modelValue || {});
      if (res.enable === undefined) {
        res.enable = props.defaultEnable;
      }
      return res;
    };
    const state = reactive<any>(initState());
    const toolBtnList = [
      { type: "text" },
      { type: "formula", showDivider: true },
      { type: "cur_page" },
      { type: "total_page", showDivider: true },
      { type: "date" },
      { type: "time", showDivider: true },
      { type: "br", showDivider: true },
    ];

    watch(
      state,
      () => {
        emit("update:modelValue", state);
      },
      { deep: true },
    );

    const dispatchToolbar = (data) => {
      if (data.type === "br") {
        onSubmit(data);
        return;
      }
      dialog.value.open(data);
    };

    const editItem = (key, data) => {
      selectItem.value = key;
      dispatchToolbar(data);
    };

    const onSubmit = (data) => {
      if (data.id) {
        const index = state[selectItem.value]?.elements?.findIndex?.((i) => i.id === data.id);
        if (index > -1) {
          state[selectItem.value].elements[index] = data;
        }
      } else {
        state[selectItem.value].elements.push({
          ...data,
          id: sid++,
        });
      }
    };

    const deleteItem = (key, id) => {
      if (state[key]?.elements) {
        state[key].elements = state[key].elements.filter((i) => i.id !== id);
      }
    };
    const renderIcon = (type) => {
      const iconKey = typeToIcon[type];
      if (iconKey === "date") {
        return (
          <kui-icon>
            <Calendar />
          </kui-icon>
        );
      } else if (iconKey === "time") {
        return (
          <kui-icon>
            <Clock />
          </kui-icon>
        );
      } else {
        return <SvgIcon name={iconKey} />;
      }
    };

    const copySetting = async () => {
      try {
        const v = JSON.stringify(state);
        if (navigator.clipboard) {
          await navigator.clipboard.writeText(v);
        } else {
          localStorage.setItem("RS_COPY_KEY", v);
        }
        ElMessage.success(t("menu.page.pageHeader.copySuccess"));
      } catch (e) {
        ElMessage.error(`${t("menu.page.pageHeader.copyError")}: ${e}`);
      }
    };

    const pasteSetting = async () => {
      try {
        let text: any = "";
        if (navigator.clipboard) {
          text = await navigator.clipboard.readText();
        } else {
          text = localStorage.getItem("RS_COPY_KEY");
        }
        const newState = JSON.parse(text);
        if (newState.left && newState.center && newState.right) {
          Object.assign(state, newState);
          ElMessage.success(t("menu.page.pageHeader.pasteSuccess"));
        } else {
          throw new Error("not valid JSON");
        }
      } catch (e: any) {
        if (e.message?.indexOf("not valid JSON") > -1) {
          e.message = t("menu.page.pageHeader.wrongStruct");
        }
        ElMessage.error(`${t("menu.page.pageHeader.pasteError")}: ${e.message}`);
      }
    };

    const renderDragList = (key) => {
      const list = state[key]?.elements || [];
      // const r: any[] = [];
      // let i = 0;
      // let j = 0;
      // while (i < list.length) {
      //   if (list[i].type === "br") {
      //     r.push(list.slice(j, i + 1));
      //     j = i + 1;
      //   }
      //   i++;
      // }
      // if (j < i) {
      //   r.push(list.slice(j, i));
      // }
      return (
        <div class="container">
          {/* {r.map((subList) => {
            return (
              
            );
          })} */}
          <Draggable class="container-row" list={list}>
            {list.map((item) => {
              return (
                <span class="drag-item toolbar-item">
                  {renderIcon(item.type)}
                  <kui-icon class="btn" size={12} onClick={() => editItem(key, item)}>
                    <Edit />
                  </kui-icon>
                  <kui-icon class="btn" size={12} onClick={() => deleteItem(key, item.id)}>
                    <Close />
                  </kui-icon>
                </span>
              );
            })}
          </Draggable>
        </div>
      );
    };

    return () => {
      return (
        <div class="page-header-item">
          <div class="page-header-item-cv">
            <kui-icon onClick={copySetting}>
              <Copy />
            </kui-icon>
            <kui-divider direction="vertical" margin={6} />
            <kui-icon onClick={pasteSetting}>
              <Paste />
            </kui-icon>
          </div>
          <div class="enable-btn">
            <kui-checkbox v-model={state.enable} disabled={props.defaultEnable}>
              {t("menu.page.pageHeader.enable")}
            </kui-checkbox>
          </div>
          <div class="toolbar">
            {toolBtnList.map((item) => (
              <>
                <kui-tooltip
                  content={t(`menu.page.pageHeader.iconTooltip.${typeToIcon[item.type]}`)}
                  key={item.type}
                >
                  <span class="toolbar-item" onClick={() => dispatchToolbar({ type: item.type })}>
                    {renderIcon(item.type)}
                  </span>
                </kui-tooltip>
                {!!item.showDivider && <kui-divider direction="vertical" margin={6} />}
              </>
            ))}
            <div class="toolbar-height">
              <span style="margin-right: 4px">{t("menu.page.pageHeader.height")}:</span>
              <el-input-number
                size="small"
                style="width: 80px;"
                v-model={state.height}
                controls-position="right"
              />
              <span style="margin-left: 4px">px</span>
            </div>
          </div>
          <div class="content">
            <div
              class={["left-area", selectItem.value === "left" && "checked"]}
              onClick={() => (selectItem.value = "left")}
            >
              <span class="title">{t("menu.page.pageHeader.leftArea")}:</span>
              {renderDragList("left")}
            </div>
            <div
              class={["center-area", selectItem.value === "center" && "checked"]}
              onClick={() => (selectItem.value = "center")}
            >
              <span class="title">{t("menu.page.pageHeader.centerArea")}:</span>
              {renderDragList("center")}
            </div>
            <div
              class={["right-area", selectItem.value === "right" && "checked"]}
              onClick={() => (selectItem.value = "right")}
            >
              <span class="title">{t("menu.page.pageHeader.rightArea")}:</span>
              {renderDragList("right")}
            </div>
          </div>
          <div class="preview-area">
            <span class="title">{t("menu.page.pageHeader.previewArea")}:</span>
            <div class="container">
              <PageHeaderRender config={state} />
            </div>
          </div>
          <PageHeaderItemSetting ref={dialog} onSubmit={onSubmit} />
        </div>
      );
    };
  },
});
