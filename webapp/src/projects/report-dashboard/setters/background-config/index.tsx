import { defineComponent, computed } from "vue";
import { Plus, Delete } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import BackgroundSelect from "../background-select";
import "./index.scss";

export default defineComponent({
  name: "BackgroundConfig",
  props: {
    modelValue: {
      type: Object,
      default: () => [],
    },
    model: {
      type: Object,
      default: () => ({}),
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
        <div class="bg-config-setter">
          {val.value.map((_item, index) => {
            return (
              <div class="bg-config-setter-item">
                <BackgroundSelect needEnable={false} v-model={val.value[index]} />
                <kui-icon class="del-btn" onClick={() => deleteIcon(index)}>
                  <Delete />
                </kui-icon>
              </div>
            );
          })}
          <kui-button
            class="bg-config-add-btn"
            icon={Plus}
            size="small"
            type="text"
            onClick={addIcon}
          >
            {t("reportDashboard.manage.rightContainer.add")}
          </kui-button>
        </div>
      );
    };
  },
});
