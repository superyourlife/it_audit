import { defineComponent, computed } from "vue";
import { Plus, Delete } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import IconPicker from "./icon-picker";
import "./index.scss";

export default defineComponent({
  name: "IconConfig",
  props: {
    modelValue: {
      type: Object,
      default: () => [],
    },
    model: {
      type: Object,
      default: () => ({}),
    },
    limit: {
      type: Number,
      default: null,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const addIcon = () => {
      val.value.push({});
    };

    const deleteIcon = (index) => {
      val.value.splice(index, 1);
    };

    return () => {
      return (
        <div class="icon-config-setter">
          {val.value.map((_item, index) => {
            return (
              <div class="icon-config-setter-item">
                <el-color-picker size="small" v-model={val.value[index].color} />
                <IconPicker v-model={val.value[index]} model={props.model} />
                <kui-icon class="del-btn" onClick={() => deleteIcon(index)}>
                  <Delete />
                </kui-icon>
              </div>
            );
          })}
          <kui-button
            class="icon-config-add-btn"
            icon={Plus}
            size="small"
            type="text"
            onClick={addIcon}
            disabled={props.limit && val.value.length >= props.limit}
          >
            {t("reportDashboard.manage.rightContainer.add")}
          </kui-button>
        </div>
      );
    };
  },
});
