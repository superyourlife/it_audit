<template>
  <kui-dialog  class="custom" v-model="visible">
    <template #title>
      <span class="title">{{`将文件${titleMessage}`}}{{type==="copy"?"复制到":"移动到"}}。。。</span>
    </template>
    <div v-loading="loading">
      <div class="border-#979797/50 border-t-1px absolute top-0 height-1 w-full z-50 "></div> 
      <div class="px-24px flex h-full flex-row">
        <div ref="leftContentRef" class="leftContent overflow-y-auto w-200px flex flex-col">
          <div clss="person">
            <div class="person-title mt-5px ml-10px">个人</div>
            <div :class="['flex h-40px items-center pl-10px mt-5px cursor-pointer',currentSpace.spaceType == '0'?'actived-item':'']" @click="handleChange()">
              <span class="flex items-center justify-center w-22px h-22px bg-[#5EBEF6] rounded-4px"><img class="bg-cover" src="../../../assets/images/person.png"></span>  
              <span class="person-content ml-8px">个人空间</span>  
            </div>
          </div>
          <div clss="team">
            <div class="person-title mt-5px ml-10px">团队</div>
            <div class="flex flex-col ">
              <div
              v-for="(team, index) in space.team"
              :key="team.spaceCode"
              :class="['flex h-40px items-center mt-5px pl-10px cursor-pointer',currentSpace.spaceCode == team.spaceCode?'actived-item':'']"
                @click="() => handleChange(team, index)"
                >
                <span class="flex items-center justify-center w-22px h-22px bg-[#5EBEF6] rounded-4px">
                  <div :class="['team-name', `color-${index % 4}`]">{{
                  team.spaceName?.substring(0, 1)
                }}</div></span>  
                <span :title="team.spaceName" class="person-content w-120px ml-8px truncate">{{team.spaceName}}</span>  
              </div>
            </div>
          </div>
        </div>
        <div class="rightContent flex-1 pl-10px  border-l-1px border-l-#979797/50">
          <div class="rightContent-meta pt-10px sticky top-[0px] z-10 bg-#fff">
              <kui-breadcrumb :separatorIcon="ArrowRight">
                <kui-breadcrumb-item
                  v-for="(item,index) in path"
                  :key="index"
                >
                  <span :style="{'opacity':index<path.length-1?'0.4':'0.8'}" class="max-w-120px truncate block h-18px" :title="item" >{{ item }}</span>
                </kui-breadcrumb-item>
              </kui-breadcrumb>
              <div class="flex items-center justify-between  mt-[6px]  bg-[#fff]">
                <kui-button link icon="kui-icon-plus" @click="onNewFolder">新建文件夹</kui-button>
                <kui-input :prefix-icon="Search" fill placeholder="搜索名称" v-model="filterText" />
              </div>
          </div>
            <kui-tree  
             @node-click="nodeClick"
              default-expand-all 
              :data="folderList"
               :filter-node-method="filterNode"
                 node-key="folderCode" ref="folderTreeRef"  
                  :render-content="handleRenderContent">
            </kui-tree>
        </div>
      </div>
    </div>
      <template #footer>
        <div class="flex">
            <kui-button type="plain" @click="visible = false">取消</kui-button>
            <kui-button @click="copyOrMove">{{type==="copy"?"复制":"移动"}}</kui-button>
         </div>
      </template>
    </kui-dialog>
</template>
<script lang="ts" setup name="CopyAndMoveDir">
  import { ref, onMounted, nextTick,getCurrentInstance,watch} from "vue";
  import { Search,ArrowRight } from "@szkingdom.koca/icons-vue";
  import { useSystemStore } from "/@/store/system";
  import ApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import {isUndefined} from "lodash-es"
  const { getAllSpace, getSpaceItem,createFolder } = ApiList;
  useSystemStore();
  const { $http,$message } = getCurrentInstance()?.proxy;
  const emit = defineEmits(["copyMoveAction"]);
  interface Space {
    spaceCode: string;
    spaceName: string;
    spaceType: string;
    spaceTotalSize: string;
    spaceUsedSize: string;
  }
  defineProps({
    type: {
      type: String,
      default: "copy",
    },
  });
  const space = reactive<{
    personal: Space;
    team: Space[];
  }>({
    personal: {},
    team: [],
  });
  const loading = ref(false)
  const currentSpace = ref({})
  const path = ref([])
  const currentNode = ref({})
  const filterText = ref('')
  const currentSpaceIndex = ref(-1);
  const folderTreeRef = ref();
  const leftContentRef = ref();
  const folderList = ref([]);
  const visible = ref(false)
  const dirInputRef = ref();
  const operateFile = ref({
    fileList:[],
    folderList:[]
  })
  watch(filterText, (val) => {
    folderTreeRef.value!.filter(val)
})
const titleMessage = ref("")
  const pathRender = (val) =>{
    let result= [];
      const dfs = (node, receiver) => {
      if(node.level>1){
        receiver.push( node.data.folderName)
        dfs(node.parent,receiver);
      }
      if(node.level==1){
        receiver.push(node.data.projectName || node.data.folderName)
        dfs(node.parent,receiver);
      }
      };
      val && dfs(val, result);
      if(currentSpace.value.spaceName){
        result.push(currentSpace.value.spaceName)
      }
      result.reverse();
      path.value = result;
  }
  
  onMounted(() => {
    queryAllSpace();
  });
  const copyOrMove = async () =>{
    emit("copyMoveAction",currentNode.value,operateFile.value)
  }
  const filterNode = (value: string, data: Tree) => {
  if (!value) return true
  return (data.projectName && data.projectName.indexOf(value) !== -1) || (data.folderName && data.folderName.indexOf(value)!==-1)
}
  const nodeClick =(data,node)=>{
    currentNode.value = node;
    pathRender(node)
  }
  const getImageUrl = (node) => {
    const { data, expanded } = node;
    return new URL(
      `../../../assets/icons/${
        data.isItem ? "project" : expanded ? "folder_open" : "folder_close"
      }.svg`,
      import.meta.url,
    ).href;
  };
    // 获取所有空间列表
    const queryAllSpace = async () => {
    const {
      data: { personalSpaceInfo = {}, publicSpacesInfoList = [] },
    } = await $http.post(getAllSpace, {});
    Object.assign(space, {
      personal: personalSpaceInfo,
      team: publicSpacesInfoList,
    });

    if (!currentSpace.value || JSON.stringify(currentSpace.value) == "{}")currentSpace.value = space.personal;
    nextTick(() => {
      querySpaceItem();
    });
  };
    // 获取空间下 项目/文件夹列表
    const querySpaceItem = async () => {
    const { spaceCode, spaceName } = currentSpace.value;
    if(spaceCode){
      const { data } = await $http.post(getSpaceItem, { spaceCode, spaceName });
      Object.assign(currentSpace.value, data);
      let list = [];
      const { spaceType, projectInfoList } = currentSpace.value;
      // 个人空间
      if (spaceType == "0") {
        if(projectInfoList && projectInfoList[0]){
          list = projectInfoList[0].folderInfoList;
        }
      } else {
        if(projectInfoList && projectInfoList.length>0){
          list = projectInfoList.map((item) => ({
            ...item,
            children: item.folderInfoList,
            isItem: true, // 标记是否为项目
          }));
        }
      }
      folderList.value = list;
    }
  };
  const handleChange = (team = null, index) => {
    currentSpaceIndex.value = index;
    const colorIndex = currentSpaceIndex.value % 4;
    const _space = team ? team : space.personal;
    currentSpace.value = _space;
    currentNode.value ={};
    folderTreeRef.value.setCurrentKey(null);
    pathRender()
    nextTick(() => {
      querySpaceItem();
    });
  };
  function defaultSelect() {
    nextTick(() => folderTreeRef.value?.setCurrentKey(folderList.value[0].folderCode));
  }
  function onNewFolder() {
    if(isUndefined(folderList.value) || (folderList.value && folderList.value.length<1)){
      $message.error("请选择文件")
      return;
    }
    let currentKey = folderTreeRef.value.getCurrentKey();
    if (!currentKey) {
      currentKey = folderList.value[0].folderCode;
    }
    const currentNode = folderTreeRef.value.getNode(currentKey);
    nextTick(() => {
      folderTreeRef.value.expandNode(currentNode);
      folderTreeRef.value.setCurrentKey(currentKey);
    });
    const treeEl = folderTreeRef.value.$el;
    const nodeList = treeEl.querySelectorAll(`div[data-key="${currentKey}"]`);
    if (nodeList && nodeList.length) {
      const newDir = { folderCode: Date.now(), folderName: "", editing: true, parentNode:currentNode};
      nextTick(() => {
        // 滚动到可视区域中间
        nodeList[0].scrollIntoView({ block: "center" });
        if (currentNode.childNodes.length > 0) {
          const firstChildNode = currentNode.childNodes[0];
          folderTreeRef.value.insertBefore(newDir, firstChildNode);
        } else {
          folderTreeRef.value.append(newDir, currentNode);
        }
          folderTreeRef.value.setCurrentKey(newDir.folderCode);
      });
    }
  }

  // 自定义树节点渲染内容
  function handleRenderContent(h, { node, data, store }) {
    nextTick(() => {
      if (dirInputRef.value) {
        dirInputRef.value.focus();
      }
    });
    return h("div", { class: "flex items-center" }, [
    data.editing && h("img", { 
      src:new URL("/resource/img/folder_close.svg", import.meta.url).href,
       width: 15,
        height: 15,
         class: "mr-[8px]" }
        ),
      data.editing
        ? h(resolveComponent("kui-input"), {
            ref: dirInputRef,
            size: "small",
            modelValue: data.folderName,
            onInput: (value) => handleInput(node, value),
            onBlur: () => handleBlur(node),
            onClick: (e) => {
              e.stopPropagation();
            },
            onKeydown: (e) => handleKeydown(e, node),
            onFocus: (_, e) => {
              e.stopPropagation();
            },
          })
        : h("div", { 
            class: "flex items-center",
         },[
          h('img',{src:getImageUrl(node),class:"mr-9px"})
         ],
         [
          h(resolveComponent("kui-p"), {
            ellipsis:{
                  rows: 1,
                  showTooltip: true,
                },
          },node.data?.isItem ? node.data.projectName : node.data.folderName),
         ],
         [
          h("span",{
              class:"current-position",
              style:{
                display:node?.isCurrent?"block":"none"
              },
            },"当前位置")
         ]
        ),
    ]);
  }
   // 新增文件夹
   async function addFolder(node: Record<string, any>) {
    if (!node.data.folderName) {
      $message.error("文件夹名不能为空！");
      return Promise.reject(false);
    }
    try {
      loading.value = true;
      const { data } = await $http!.post(createFolder, {
        folderName: node.data.folderName,
        parentFolderCode: node.data.parentNode.data.folderCode||"",
        projectCode:node.data.parentNode.data.projectCode,
        spaceCode:currentSpace.value.spaceCode||"",
      });
      $message.success("新增成功！");
      await querySpaceItem();
      // 选中新增的文件夹
      nextTick(() => {
        folderTreeRef.value?.setCurrentKey(data.folderCode);
        folderTreeRef.value!.filter(filterText.value);
      });
    } catch (err) {
      return Promise.reject(err);
    } finally {
      loading.value = false;
    }
  }
  async function handleBlur(node) {
    if (node.data.editing) {
      try {
        await addFolder(node);
        node.data.editing = false;
      } catch (err) {
        // 新增失败，删除临时文件夹数据，选中默认节点
        nextTick(() => {
          folderTreeRef.value!.remove(node.data.folderCode);
          defaultSelect();
        });
      }
    }
  }
   // 按下回车触发新增操作
   async function handleKeydown(e, node) {
    if (e.key === "Enter") {
      if (!node.data.folderName) {
        $message.error("文件夹名不能为空！");
        return;
      }
      nextTick(() => {
        if (dirInputRef.value) {
          dirInputRef.value.blur();
        }
      });
    }
  }
  function handleInput(node, value) {
    node.data.folderName = value;
  }
  const titleMessageFun = (fileList1,folderList1)=>{
  let msg = "";
  if(fileList1 && fileList1.length>0){
    const a = fileList1[0].fileName?fileList1[0].fileName:fileList1[0].itemName;
    msg = msg + a;
  }
  else if (folderList1 && folderList1?.length){
    const b = folderList1[0].folderName?folderList1[0].folderName:folderList1[0].itemName;
    msg = msg +b
  }
  else {
    msg = msg+""
  }
  msg = (fileList1.length > 1 || folderList1.length > 1) ? `【${msg}】等`:`【${msg}】`;
  titleMessage.value =  msg;
}
  const setVisible = (flag,fileList=[],folderList=[]) =>{
    visible.value = flag;
    operateFile.value.folderList = folderList||[];
    operateFile.value.fileList = fileList||[];
    titleMessageFun(fileList,folderList);
  }
  
  defineExpose({
    setVisible
  });
</script>
<style lang="scss" scoped>
  // 关闭动画
  :deep(.el-collapse-transition-enter-active),
  :deep(.el-collapse-transition-leave-active) {
    transition: none;
  }
  .title {
    font-size: 16px;
    font-family: PingFang SC, PingFang SC-Medium;
    font-weight: Medium;
    text-align: left;
    color: rgba(0,0,0,0.94);
  }
  .person-title{
    font-size: 12px;
    font-family: PingFang SC, PingFang SC-Regular;
    font-weight: Regular;
    text-align: left;
    color: rgba(0,0,0,0.40);
  }
  .person-content{
    font-size: 14px;
    font-family: PingFang SC, PingFang SC-Regular;
    font-weight: Regular;
    text-align: left;
    color: rgba(0,0,0,0.80);
  }
  @mixin name-block {
    width: 28px;
    height: 28px;
    border-radius: 4px;
    text-align: center;
    line-height: 28px;
    color: #fff;
    font-weight: 500;
  }
  .team-name {
    @include name-block;
    &.color-0 {
      background: #7e4aeb;
    }
    &.color-1 {
      background: #4471f7;
    }
    &.color-2 {
      background: #4dac99;
    }
    &.color-3 {
      background: #8bae4e;
    }
  }
  .actived-item{
    width: 180px;
    background: #ebf3ff;
    border-radius: 4px;
    color: #0066ff;
  }
  .treeHeight {
    height:calc(100% - 110px);
    overflow-y:auto;
  }
</style>
<style lang="scss">
  .custom {
    .el-dialog__footer{
      width: max-content;
      position: absolute;
      bottom: 0;
      right:0;
    }
    .el-dialog__body{
      height: 60vh;
      min-height:300px;
      flex:0;
    }
    .el-scrollbar__view,{
      height:100%;
    }
    .el-scrollbar {
      height: unset !important;
    }
    .leftContent,.rigthContent{
      height: calc(100% - 20px);
    }
    .current-position {
    width: 48px;
    height: 12px;
    background: #e2f5f5;
    font-size: 12px;
    font-family: PingFang SC, PingFang SC-Regular;
    font-weight: Regular;
    text-align: left;
    color: #4da9db;
    line-height: 12px;
    margin-left:2px;
  }
  }
</style>
