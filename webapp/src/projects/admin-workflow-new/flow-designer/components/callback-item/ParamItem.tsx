import { getCurrentInstance, defineComponent, type RendererNode } from "vue";
import DragList from "../drag-list";
import { omit, cloneDeep, isEqual } from "lodash-es";
import { Default_Param_Field_Value, Param_Type_Opions } from "./const";
export default defineComponent({
  name: "ParamItem",
  components: { DragList },
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { emit, expose }) {
    const paramTableColumns = [
      {
        prop: "dragIcon",
        width: 50,
        minWidth: 50,
        align: "center",
        class: "drag-cell",
      },
      {
        prop: "paramName",
        title: "参数名称",
      },
      {
        prop: "paramValue",
        title: "参数值",
      },
      {
        prop: "paramType",
        title: "参数类型",
        width: 120,
      },
      {
        prop: "button",
        title: "操作",
        width: 100,
        minWidth: 100,
        btns: [
          {
            icon: "kui-icon-minus-circle",
            type: "text",
            shape: "circle",
            useWave: false,
            click: handleDelParam,
          },
          {
            icon: "kui-icon-plus-circle",
            type: "text",
            shape: "circle",
            useWave: false,
            click: handleAddParam,
          },
        ],
      },
    ];

    const { $message } = getCurrentInstance()?.proxy!;

    const paramArr = ref([]);

    watch(
      () => props.modelValue,
      (val, oldVal) => {
        if (!props.modelValue) {
          paramArr.value = [];
          return;
        }
        if (isEqual(val, oldVal)) return;
        paramArr.value = Object.keys(props.modelValue).map((key) => {
          return {
            paramName: key,
            paramValue: props.modelValue[key],
            paramType: typeof props.modelValue[key],
          };
        });
      },
      {
        immediate: true,
      },
    );

    watch(
      () => paramArr.value,
      (val) => {
        const obj = val.reduce((acc, cur) => {
          acc[cur.paramName] = cur.paramValue;
          return acc;
        }, {});
        emit("update:modelValue", obj);
      },
      {
        deep: true,
      },
    );

    function handleDelParam({ rowIndex }) {
      paramArr.value = paramArr.value.filter((item, ind) => ind !== rowIndex);
    }

    function handleAddParam(param = null) {
      const newParamItem = cloneDeep(Default_Param_Field_Value);
      if (!param) {
        paramArr.value = [newParamItem];
      } else {
        const { rowIndex } = param;
        const temp = [...paramArr.value];
        temp.splice(rowIndex + 1, 0, newParamItem);
        paramArr.value = temp;
      }
    }

    function validate() {
      return new Promise((resolve, reject) => {
        const res = paramArr.value.every((item) => {
          return item.paramName && item.paramValue;
        });
        if (res) {
          resolve(true);
        } else {
          $message.warning("请填写完整参数信息");
          reject(false);
        }
      });
    }

    expose({
      validate,
    });

    return () => (
      <drag-list columns={paramTableColumns} data={paramArr.value}>
        {{
          dragIcon: () => <span class="kui-icon-drag"></span>,
          paramType: ({ row, column }) => (
            <kui-select v-model={row.paramType} options={Param_Type_Opions}></kui-select>
          ),
          paramName: ({ row }) => {
            return <kui-input v-model={row.paramName} placeholder="请输入参数名称"></kui-input>;
          },
          paramValue: ({ row, column }) => {
            let el: RendererNode | null = null;
            switch (row.paramType) {
              case "string":
                el = <kui-input v-model={row.paramValue}></kui-input>;
                break;
              case "boolean":
                el = <kui-switch v-model={row.paramValue}></kui-switch>;
                break;
              case "number":
                el = <kui-number v-model={row.paramValue}></kui-number>;
                break;
            }
            return el;
          },
          button: ({ column, rowIndex }) =>
            column.btns.map((btn) => (
              <kui-button
                {...omit(btn, "click")}
                onClick={() => {
                  btn.click({ rowIndex });
                }}
              ></kui-button>
            )),
          empty: () => (
            <>
              <span>暂无数据</span>
              <kui-button type="text" onClick={() => handleAddParam()}>
                「新增」
              </kui-button>
              ,
            </>
          ),
        }}
      </drag-list>
    );
  },
});
