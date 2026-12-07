import { defineComponent, reactive, ref } from "vue";
import { cloneDeep, isEmpty } from "lodash-es";
import { CirclePlus, Close } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import Draggable from "vuedraggable";
import ListItem from "./list-item";
import SettingsPane from "/@/projects/report-dashboard/components/settings-pane";
import "./index.scss";

export default defineComponent({
  name: "List",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "",
    },
    params: {
      type: Array,
      default: () => [],
    },
    defaultVal: {
      type: Object,
      default: () => ({}),
    },
    type: {
      type: String,
      default: "",
    },
    canAdd: {
      type: Boolean,
      default: true,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const listSetter = ref();
    const state = reactive({
      editItem: null,
      editIndex: -1,
      visible: false,
    });

    const handleRemove = (label: string) => {
      const index = props.modelValue.findIndex((a: any) => a[props.labelKey] == label);
      props.modelValue.splice(index, 1);
      state.editIndex = -1;
    };

    const addArg = () => {
      let obj: Record<string, any> = {};
      if (props.labelKey) {
        obj[props.labelKey] = "label";
      }
      //判断是否设置有默认值
      if (props.defaultVal) {
        obj = {
          ...obj,
          ...cloneDeep(props.defaultVal),
        };
      }
      if (isEmpty(props.modelValue)) {
        emit("update:modelValue", [obj]);
      } else {
        props.modelValue.push(obj);
      }
    };

    const handleItemClick = (item: any, index: number) => {
      state.editItem = item;
      state.editIndex = index;
      state.visible = true;
    };

    const item = ({ element, index }: any) => {
      return (
        <ListItem
          key={element?.[props.valueKey]}
          item={element}
          labelKey={props.labelKey}
          onRemove={(label: string) => handleRemove(label)}
          onClick={(item: any) => handleItemClick(item, index)}
        />
      );
    };

    return () => {
      return (
        <div ref={listSetter} class="rd-list-setter">
          <Draggable
            list={props.modelValue}
            class="list-group"
            ghost-class="ghost"
            v-slots={{ item }}
          />
          {props.canAdd && (
            <div class="toolbar">
              <kui-button icon={CirclePlus} type="text" onClick={addArg}>
                {t("reportDashboard.manage.rightContainer.add")}
              </kui-button>
            </div>
          )}
          <el-popover
            visible={state.visible}
            virtual-ref={listSetter}
            placement="left"
            show-arrow={false}
            popper-class="rd-list-setter-popper"
            width="300px"
            offset={20}
            key={state.editIndex}
          >
            <div class="title">
              <div class="txt">{`${t("reportDashboard.setters.list.subItem")}${state.editIndex}`}</div>
              <kui-icon onClick={() => (state.visible = false)} style={{ cursor: "pointer" }}>
                <Close />
              </kui-icon>
            </div>
            <div class="content">
              <SettingsPane config={props.params} modelValue={state.editItem} isRoot={false} />
            </div>
          </el-popover>
        </div>
      );
    };
  },
});
