import { defineComponent } from "vue";
import draggable from "vuedraggable";
import "./index.scss";
export default defineComponent({
  name: "DragList",
  components: { draggable },
  props: {
    columns: {
      type: Array,
      required: true,
    },
    data: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { slots }) {
    function getStyle(obj) {
      const styleObj: any = {};
      if (obj.width) {
        styleObj.width = obj.width + "px";
        styleObj.maxWidth = obj.width + "px";
        styleObj.minWidth = obj.width + "px";
      }
      if (obj.align) {
        styleObj.textAlign = obj.align;
      }
      return styleObj;
    }

    function getCellClass(column) {
      return column.class ?? "";
    }

    return () => (
      <ul class={"drag-list"}>
        <li class={"drag-list-header"}>
          {props.columns.map((col) => (
            <div class="cell" style={getStyle(col)}>
              {col.title}
            </div>
          ))}
        </li>
        {props.data.length ? (
          <draggable list={props.data} animation="300" handle=".drag-cell">
            {{
              item: ({ element, index }) => (
                <li class="drag-list-item">
                  {props.columns.map((col) => (
                    <div class="cell" style={getStyle(col)} class={getCellClass(col)}>
                      {slots?.[col.prop]
                        ? slots[col.prop]({ column: col, row: element, rowIndex: index })
                        : element[col.prop]}
                    </div>
                  ))}
                </li>
              ),
            }}
          </draggable>
        ) : (
          <div class="empty">{slots.empty ? slots.empty() : `暂无数据`}</div>
        )}
      </ul>
    );
  },
});
