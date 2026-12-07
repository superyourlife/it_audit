import { defineComponent, toRefs, unref, reactive, watch, computed } from "vue";
import MorePanel from "./MorePanel";
import folderIcon from "/@/assets/images/folderIcon.png";
import { isEmpty} from "lodash-es";
import {getImageUrl} from "/@/projects/admin-file-manage-new/utils";
import { useSystemStoreWithOut } from "/@/store/system";
  const systemStore = useSystemStoreWithOut();
export default defineComponent({
  name: "iconList",
  props: {
    data: {
      type: Array,
      default: () => [],
    },
    items: {
      type: Array,
      default: () => [],
    },
    keyWord:{
      type:String,
      default:() => 'file',
    },
    nofolder:{
      type:Boolean,
      default:() => false
    },
    moreBtns:{
      type: Array,
      default: () => [],
    },
  },  
  emits: ["selectChange","renameFolder","clickFolder"],
  setup(props, { emit, expose }) {
    // 记录每行选中状态
    const clickRows = ref({})
    const inputRef = ref({})
    const clickTimeId = ref();
    const selectRows = reactive<{ [key: number]: boolean }>({});
    watch(
      () => props.data,
      (val: any[]) => {
        // 初始化selectRows
        val.forEach((_, index) => {
          selectRows[index] = false;
        });
      },
      {
        immediate: true,
      }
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
    const blurOperate  = (row) =>{
      row.edit = false;
      emit("renameFolder",row)
    }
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
    const { data,keyWord,nofolder,moreBtns } = toRefs(props) as any;
    return () => (
        <div class={"icon-view-list !cursor-pointer"}>
          <div class={"icon-header "}>
            <kui-checkbox
              class={["check-all","!mr-5px",{ "check-mode": checkMode.value }]}
              v-model={checkAll.value}
              indeterminate={!checkAll.value && checkMode.value}
              onChange={() => handleCheckChange()}
            />
            全部概览
          </div>
          <div class={"flex pl-20px pr-40px flex-wrap"}>
           {unref(data).length>0 && unref(data).map((item,index)=>{
            return(
              <div class={["icon-module flex items-center flex-col justify-center",{ "is-select": selectRows[index] || clickRows.value.highLightIndex ===index }]} onDblclick={()=>handleDbClick(item,index)} onClick={()=>handleClick(item,index)}>
                <div class={["row-check", { "check-mode": checkMode.value }]}>
                  <kui-checkbox v-model={selectRows[index]} onChange={() => handleCheckChange()} />
                </div>
                <div class={"icon-module-image"}>
                  {!unref(nofolder) && item[`${unref(keyWord)}Type`] =='0' &&<img src={folderIcon} width={50} height={48} />}
                  {!unref(nofolder) && item[`${unref(keyWord)}Type`] =='1' &&<img src={getImageUrl(item[`${unref(keyWord)}Type`])} width={50} height={48}  />}
                  {unref(nofolder) && <img src={getImageUrl(item[`${unref(keyWord)}Type`])} width={50} height={48}  />}
                </div>
                <div class={"icon-module-text"} title={item[`${unref(keyWord)}Name`]}>
                {item.edit? <el-input ref={inputRef}  vModel={item[`${unref(keyWord)}Name`]} onBlur={()=>blurOperate(item)} /> :item[`${unref(keyWord)}Name`]}
                </div>
                <div class={"icon-module-size mt-2px"}>
                  {/* {formatSizeUnits(item[`${unref(keyWord)}Size`],"K")} */}
                  {item[`${unref(keyWord)}Size`]}
                </div>
                <div class={"icon-module-more"}>
                  <MorePanel btns={unref(moreBtns)} data={item}/>
                </div>
              </div>
            )
           })} 
          </div>
        </div>
    );
  },
});
