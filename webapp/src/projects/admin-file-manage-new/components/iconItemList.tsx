import { defineComponent, toRefs, unref, reactive, watch, computed } from "vue";
import { isEmpty} from "lodash-es";
import { useSystemStoreWithOut } from "/@/store/system";
import {getImageUrl} from "/@/projects/admin-file-manage-new/utils";
import secret from "/@/assets/images/secret.png";
import opening from "/@/assets/images/opening.png";
import emptyItem from "/@/assets/images/emptyItem.svg";
  const systemStore = useSystemStoreWithOut();
export default defineComponent({
  name: "iconItemList",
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
    const clickTimeId = ref();
    const inputRef = ref({})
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
          emit("clickFolder",row,true,DoubleClick)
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
    const { data } = toRefs(props) as any;
    return () => (
       <div class={"icon-view-list icon-item  cursor-pointer"}>
          <div class={"icon-header "}>
            <kui-checkbox
              class={["check-all","!mr-5px",{ "check-mode": checkMode.value }]}
              v-model={checkAll.value}
              indeterminate={!checkAll.value && checkMode.value}
              onChange={() => handleCheckChange()}
            />
            全部概览
          </div>
          <div class={"flex flex-col "}>
           {unref(data).length>0 && unref(data).map((item,index)=>{
            return(
              <div class={"icon-item-module px-40px"} onDblclick={()=>handleDbClick(item,index)} onClick={()=>handleClick(item,index)}>
              <div class={"flex  relative  border-1px-[#dae3f7/60] border-1px h-[120px] mt-10px rounded-[10px] "}>
                <div class={"h-full  border-1px-right w-190px border-right-[#dae3f7/60] left-content flex flex-col justify-between p-10px"}>
                    <div class={["row-check", { "check-mode": checkMode.value }]}>
                      <kui-checkbox v-model={selectRows[index]} onChange={() => handleCheckChange()} />
                    </div>
                  <div class={""}>
                    <div class={"text"}>{item.projectName}</div>
                    <div class={"mt-10px"}>
                      <img src={item.projectType=='1'?opening:secret} width={49} height={18} />
                    </div>
                  </div>
                  <div class={"flex"}>
                    <div>{`文件夹`} {item.folderNumber}</div>
                    <div class={"ml-20px"}>{`文件`} {item.fileNumber}</div>
                  </div>
                </div>
                <div class={"right-content flex px-10px flex-1 rounded-[10px] overflow-hidden"} >
                  {
                    unref(item.filesPreviewList).length>0 && unref(item.filesPreviewList).map((file)=>{
                      return (
                        <div class={"flex flex-col w-120px items-center h-full py-20px"}>
                          <img src={getImageUrl(file.fileType)} alt="" width={42} height={46} />
                          <span title={file.fileName} class={"w-120px mt-10px text-center truncate cursor-pointer"}>{file.fileName}</span>
                        </div>
                      )         
                    })
                  }
                  {
                    unref(item.filesPreviewList).length<1 && <div class={"w-full flex flex-col items-center justify-center text-[#cccccc]"}>
                      <img src={emptyItem} width={49} height={36} />
                      暂无文件，点击进入项目创建
                    </div>
                  }
                </div>
              </div>
              </div>
            )
           })} 
          </div>
        </div>
    );
  },
});
