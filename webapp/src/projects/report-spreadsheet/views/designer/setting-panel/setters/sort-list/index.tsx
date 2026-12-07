import { defineComponent } from "vue";
import { VueDraggableNext } from "vue-draggable-next";
import SortItem from "./sort-item";

export const SortSetter = defineComponent({
  name: "SortList",
  props: {
    sort: {
      type: Array,
      default: () => [],
    },
    load: {
      type: Function,
    },
  },
  emits: ["change"],
  setup(props, { emit }) {
    const renderSortItem = () => {
      const { sort } = props;
      return sort.map((item: any, index) => {
        return (
          <SortItem
            data={item}
            load={props.load}
            title={index == 0 ? "主要排序列" : "次要排序列"}
            onRemove={() => {
              props.sort.splice(index, 1);
              emit("change");
            }}
            onChange={() => {
              emit("change");
            }}
          ></SortItem>
        );
      });
    };
    return () => {
      return (
        <div class="sort-list">
          <VueDraggableNext list={props.sort} class="sort">
            {renderSortItem()}
          </VueDraggableNext>
          <div class="add-btn">
            <kui-button
              type="null"
              icon="kui-icon-plus"
              size="small"
              width="100%"
              onClick={() => {
                props.sort.push({
                  field: "",
                  order: "asc",
                });
              }}
            >
              添加排序列
            </kui-button>
          </div>
        </div>
      );
    };
  },
});
