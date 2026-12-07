import { defineComponent, toRefs, unref, reactive, watch, computed } from "vue";
import MorePanel from "./MorePanel";
import ItemImage from "/@/assets/images/item.png";

import { isFunction,isEmpty } from "lodash-es";
import { useSystemStoreWithOut } from "/@/store/system";
  const systemStore = useSystemStoreWithOut();
export default defineComponent({
  name: "TableList",
  props: {
    data: {
      type: Array,
      default: () => [],
    },
    items: {
      type: Array,
      default: () => [],
    },
    showBtns:{
      type:Boolean,
      default:()=>false,
    }
    
  },
  emits: ["selectChange","renameFolder","clickFolder"],
  setup(props, { emit, expose }) {
    // 记录每行选中状态
    const selectRows = reactive<{ [key: number]: boolean }>({});
    const clickRows = ref({})
    const inputRef = ref()
    const clickTimeId = ref();
    watch(
      () => props.data,
      (val: any[]) => {
        // 初始化selectRows
        val.forEach((_, index) => {
          selectRows[index] = false;
        });
      },
    );
    // 有一行选中 唤起其他行进入选择模式
    const checkMode = computed(() => Object.values(selectRows).some((item) => !!item));
    // 是否全选
    const checkAll = computed({
      get() {
        return !isEmpty(selectRows) && Object.values(selectRows).every((item) => !!item);
      },
      set(val) {
        Object.values(selectRows).forEach((_, index) => {
          selectRows[index] = val;
        });
      },
    });

    // 选项变化
    const handleCheckChange = () => {
      const selections: any = [];
      Object.values(selectRows).forEach((item, index) => {
        if (item) {
          selections.push((props.data as any)[index]);
        }
      });
      emit("selectChange", selections);
    };

    // 清空所有选项
    const clearSelection = () => {
      Object.values(selectRows).forEach((_, index) => {
        selectRows[index] = false;
      });
    };

    expose({
      clearSelection,
      inputRef
    });
    const handleBtnClick = (btn,row) => {
      if (isFunction(btn?.click)) {
        btn.click(row);
      }
    };
    // 处理单元格内容渲染
    const renderCell = (row, col) => {
      if (row[col.prop] == "") return "-";
      switch (col?.tag) {
        case "fileSize":
          // return formatSizeUnits(row[col.prop],"K");
          return row[col.prop];
        case "projectName":
          return (
            <div class={"flex items-center"}>
              <img src={ItemImage} width={24} class={"mr-12px"} />
              {row.projectName}
            </div>
          );
        default:
          return row[col.prop];
      }
    };
    const blurOperate  = (e,row) =>{
      row.edit = false;
      emit("renameFolder",row)
    }
    const clickHight = (row,index,DoubleClick=false) =>{
      if(DoubleClick){
        if(row.itemType=="0" || row.projectCode){
          // 点击项目或者文件夹需要打开
          emit("clickFolder",row,false,DoubleClick)
          clickRows.value ={};
          return;
        }
      }
      clickRows.value = {
        ...row,
        highLightIndex:index
      }
      systemStore.clickRowContent = clickRows.value;
    }
    const handleClick = (row,index) =>{
      clickTimeId.value = null;
       //执行延时
       clickTimeId.value = setTimeout( ()=> {
         //此处为单击事件要执行的代码
         clickHight(row,index)
       }, 200);
    }
    const handleDbClick = (row,index) =>{
      clickTimeId.value  = null;
      clickHight(row,index,true)
    }
    const { data, items,showBtns } = toRefs(props) as any;
    return () => (
      <div class="table-list">
        <div class="table-header table-row sticky top-[0px] z-10 bg-#fff">
          <div class={["table-row_check", { "check-mode": checkMode.value }]}>
            <kui-checkbox
              v-model={checkAll.value}
              indeterminate={!checkAll.value && checkMode.value}
              onChange={() => handleCheckChange()}
            />
          </div>
          <div class="table-row_wrapper">
            {unref(items).map((th) => (
              <div class={["table-header-item", { operate: th.type == "button" }]}>{th.label}</div>
            ))}
          </div>
        </div>
        {unref(data).map((row, index) => (
          <div class={["table-list-item !cursor-pointer", "table-row", { "is-select": selectRows[index] || clickRows.value.highLightIndex ===index }]} onDblclick={()=>handleDbClick(row,index)} onClick={()=>handleClick(row,index)}>
            <div class={["table-row_check", { "check-mode": checkMode.value }]}>
              <kui-checkbox v-model={selectRows[index]} onChange={() => handleCheckChange()}/>
      
            </div>
            <div class="table-row_wrapper">
              {unref(items).map((col) => {
                switch (col?.type) {
                  case "button":
                    return (
                      <div class="table-list-item-item operate cursor-pointer" style={{ minWidth: col?.minWidth }}>
                        <div class={[{ "!inline-block pr-30px": showBtns.value },"table-list-item-action"]}>
                          {col.btns.map((btn) => (
                            btn.icon?<kui-icon icon={btn.icon}   onClick={() => handleBtnClick(btn,row)}/>:<kui-button type="text"
                            {...btn}
                            isText  onClick={() => handleBtnClick(btn,row)}/>
                          ))}
                          {col.moreBtns && <MorePanel btns={col.moreBtns} data={row}/>}
                        </div>
                      </div>
                    );
                  default:
                    return (
                      <div class={"table-list-item-item"}>
                        {row.edit && col.edit? <el-input ref={inputRef}  vModel={row[col.prop]} onBlur={(e)=>blurOperate(e,row)} /> :
                        (col.slots?.default ? col.slots?.default(row, col) : renderCell(row, col))}
                      </div>
                    );
                }
              })}
            </div>
          </div>
        ))}
      </div>
    );
  },
});
