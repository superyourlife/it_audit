import { defineComponent, computed } from "vue";
import { VueDraggableNext as Draggable } from "vue-draggable-next";
import IconFiledText from "/@/assets/icons/field-text.svg";
import IconFiledValue from "/@/assets/icons/field-value.svg";
import IconFiledFx from "/@/assets/icons/field-fx.svg";
import "./index.scss";

export default defineComponent({
  name: "DatasetFields",
  props: {
    dataset: {
      type: Object,
      default: () => ({}),
    },
    fieldState: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { emit }) {
    const dragList = computed(() => {
      return [...props.fieldState.dimensionList, ...props.fieldState.measureList];
    });

    const switchDataset = () => {
      emit("switchDataset");
    };

    return () => {
      return (
        <div class="dataset-fields">
          <kui-button
            class="dataset-fields-btn"
            size="small"
            type="default"
            onClick={switchDataset}
          >
            {props.dataset.name}
          </kui-button>
          <div class="dataset-fields-list">
            <Draggable
              list={dragList.value}
              group={{ name: "field", pull: "clone", put: true }}
              sort={false}
              filter=".ignore-elements"
            >
              {props.fieldState.dimensionList.map((field) => (
                <div class="dataset-fields-list-item" key={field.id}>
                  <kui-svg-icon class="icon" data={IconFiledText} color="#2e74ff" />
                  <span>{field.fieldName}</span>
                </div>
              ))}
              {props.fieldState.measureList.map((field) => (
                <div class="dataset-fields-list-item" key={field.id}>
                  <kui-svg-icon class="icon" data={IconFiledValue} color="#26bf59" />
                  <span>{field.fieldName}</span>
                </div>
              ))}
              {props.fieldState.paramList.map((param) => (
                <div
                  class="dataset-fields-list-item ignore-elements"
                  key={param.id || param.paramName}
                >
                  <kui-svg-icon class="icon" data={IconFiledFx} color="#8e9095" />
                  <span>{param.description || param.paramName}</span>
                </div>
              ))}
            </Draggable>
          </div>
        </div>
      );
    };
  },
});
