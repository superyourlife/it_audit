import { defineComponent } from "vue";
import DragList from "../drag-list";
import "./index.scss";
export default defineComponent({
  name: "ProcessNameGenerate",
  components: { DragList },
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { emit }) {
    const generateFuncMap = [
      {
        type: "FIXED",
        typeName: "常量",
        defaultVal: "",
      },
      {
        type: "DATE_FORMAT",
        typeName: "日期 / 时间",
        defaultVal: "yyyy年MM月dd日",
        options: [
          { label: "yyyy年MM月dd日（2024年01月18日）", value: "yyyy年MM月dd日" },
          { label: "yyyy/MM/dd（2024/01/18）", value: "yyyy/MM/dd" },
          { label: "yyyyMMdd（20240118）", value: "yyyyMMdd" },
          { label: "yyyy.MM.dd（2024.01.18）", value: "yyyy.MM.dd" },
          { label: "yyyy-MM-dd（2024-01-18）", value: "yyyy-MM-dd" },
          { label: "HH时mm分ss秒（14时03分39秒）", value: "HH时mm分ss秒" },
          { label: "HH:mm:ss（14:03:39）", value: "HH:mm:ss" },
        ],
      },
      {
        type: "USER_NAME",
        typeName: "用户名",
        defaultVal: "STARTER",
        options: [{ label: "发起人", value: "STARTER" }],
      },
      {
        type: "PROC_DEF_INFO",
        typeName: "流程定义信息",
        defaultVal: "PROC_DEF_NAME",
        options: [
          { label: "流程定义名称", value: "PROC_DEF_NAME" },
          { label: "流程定义标识", value: "PROC_DEF_KEY" },
        ],
      },
    ];

    const dialogVisible = ref(false);

    const tableColumns = [
      {
        prop: "dragIcon",
        width: 60,
        align: "center",
        class: "drag-cell",
      },
      {
        prop: "typeName",
        title: "类型",
      },
      {
        prop: "value",
        title: "值",
      },
      {
        prop: "operate",
        title: "操作",
        width: 80,
        align: "center",
      },
    ];

    const functionList = generateFuncMap.map((func) => ({
      label: func.typeName,
      value: func.type,
    }));

    const tableData = ref([]);

    watch(
      () => props.modelValue,
      (val) => {
        if (!Array.isArray(val)) {
          tableData.value = [];
          return;
        }
        tableData.value = val.map((item) => {
          const func = generateFuncMap.find((func) => func.type === item.type)!;
          return {
            typeName: func.typeName,
            type: func.type,
            value: item.value,
          };
        });
      },
      {
        immediate: true,
        deep: true,
      },
    );

    function handleConfirm() {
      const newVal = tableData.value.map((func) => {
        return {
          type: func.type,
          value: func.value,
        };
      });
      emit("update:modelValue", newVal);
      dialogVisible.value = false;
    }

    function getOpts(type) {
      return generateFuncMap.find((item) => item.type === type)?.options;
    }

    function handleAddFunc(type) {
      const func = generateFuncMap.find((func) => func.type === type)!;
      tableData.value.push({
        type: func.type,
        typeName: func.typeName,
        value: func.defaultVal,
      });
    }

    function handleDelFunc({ rowIndex }) {
      tableData.value.splice(rowIndex, 1);
    }

    return () => (
      <div class="process-name-generate">
        <kui-button
          type=""
          text="设置生成规则"
          onClick={() => (dialogVisible.value = true)}
        ></kui-button>
        <kui-dialog
          title="设置流程名称生成规则"
          v-model={dialogVisible.value}
          ok-callback={handleConfirm}
        >
          <kui-dropdown items={functionList} onCommand={handleAddFunc}>
            <kui-button text="添加规则" icon="kui-icon-plus-circle" type="text"></kui-button>
          </kui-dropdown>
          <drag-list columns={tableColumns} data={tableData.value}>
            {{
              dragIcon: () => <span class="kui-icon-drag"></span>,
              operate: ({ row, rowIndex }) => (
                <kui-button
                  icon="kui-icon-minus-circle"
                  type="text"
                  onClick={() => handleDelFunc({ rowIndex })}
                ></kui-button>
              ),
              // operate: ({ row, rowIndex }) => (
              //   <kui-popconfirm
              //     title={`确认删除规则【${row.type}】吗?`}
              //     width="250"
              //     onConfirm={() => handleDelFunc({ rowIndex })}
              //   >
              //     {{
              //       reference: () => <kui-button icon="kui-icon-delete" type="text"></kui-button>,
              //     }}
              //   </kui-popconfirm>
              // ),
              value: ({ row }) => {
                let slotComponent;
                const { type } = row;
                switch (type) {
                  case "FIXED":
                    slotComponent = <kui-input v-model={row.value}></kui-input>;
                    break;
                  case "DATE_FORMAT":
                  case "USER_NAME":
                  case "PROC_DEF_INFO":
                    slotComponent = (
                      <kui-select v-model={row.value} options={getOpts(type)}></kui-select>
                    );
                    break;
                }
                return slotComponent;
              },
            }}
          </drag-list>
        </kui-dialog>
      </div>
    );
  },
});
