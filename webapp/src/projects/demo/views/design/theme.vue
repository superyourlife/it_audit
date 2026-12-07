<template>
  <page-wrapper contentFullHeight>
    <kui-layout is-block>
      <kui-button>Primary</kui-button>
      <kui-button type="">空</kui-button>
      <kui-button type="default">Default</kui-button>
      <kui-button type="dashed">Dashed</kui-button>
      <kui-button type="outline">Outline</kui-button>
      <kui-row class="header">
        <kui-col :span="8">场景</kui-col>
        <kui-col :span="8">颜色变量名</kui-col>
        <kui-col :span="8">显示</kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">滚动条（全局）</kui-col>
        <kui-col :span="8">（000000 16%）无</kui-col>
        <kui-col :span="8" style="height: 100px; overflow: auto">
          <div style="height: 200px"></div>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">品牌色</kui-col>
        <kui-col :span="8">primary-l9 </kui-col>
        <kui-col :span="8">
          <kui-checkbox :modelValue="true" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">品牌色禁用状态</kui-col>
        <kui-col :span="8">primary-l3</kui-col>
        <kui-col :span="8">
          <kui-checkbox :modelValue="true" disabled />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">菜单栏搜索框背景</kui-col>
        <kui-col :span="8">gray-l2</kui-col>
        <kui-col :span="8">
          <kui-input placeholder="搜索菜单" :suffix-icon="Search" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">输入框前置后置标签的填充色</kui-col>
        <kui-col :span="8">gray-l2</kui-col>
        <kui-col :span="8">
          <kui-input modelValue="1,234,567,800.9" :append="{ text: '元' }" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"> 行移入（树形菜单、下拉菜单、表格、导航菜单） 选项标签的背景快</kui-col>
        <kui-col :span="8">env-l1</kui-col>
        <kui-col :span="8">
          <kui-select
            ref="selectRef"
            modelValue="2"
            :options="selectOptions"
            :teleported="false"
            :automatic-dropdown="true"
          />
          &emsp;
          <kui-select
            :modelValue="['1', '2', '3', '4', '5', '6', '7']"
            :options="selectOptions"
            multiple
            :collapse-tags="true"
            :teleported="false"
          />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">画布背景</kui-col>
        <kui-col :span="8">env-l2</kui-col>
        <kui-col :span="8" />
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">分割线</kui-col>
        <kui-col :span="8">gray-l3</kui-col>
        <kui-col :span="8">
          <kui-divider />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">表头-fill<br />表头文字色</kui-col>
        <kui-col :span="8">env-l1<br />gray-l2,加粗</kui-col>
        <kui-col :span="8">
          <kui-table :data="[]" border :items="items" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"
          >当前菜单背景条 当前页码背景块
          <br />
          表格选中行（仅需要指示行数据时）</kui-col
        >
        <kui-col :span="8">primary-l1</kui-col>
        <kui-col :span="8">
          <kui-pagination layout="prev, pager, next,total" :total="8" background />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"
          >radio、checkbox、输入框的禁用状态-fill<br />radio、checkbox禁用状态-border<br />输入框禁用状态-border</kui-col
        >
        <kui-col :span="8">gray-l2 <br />gray-l4<br />gray-l3</kui-col>
        <kui-col :span="8">
          <kui-radio disabled :modelValue="false" />
          &emsp;
          <kui-checkbox disabled />
          &emsp;
          <kui-input disabled placeholder="请输入" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">描边按钮的禁用态-fill<br />描边按钮的禁用态-border</kui-col>
        <kui-col :span="8">gray-l1<br />gray-l3</kui-col>
        <kui-col :span="8">
          <kui-button type="default" disabled>描边按钮</kui-button>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">
          表格斑马线-fill
          <br />
          表格边框
          <br />
          单元格数据（操作列除外）文字色
        </kui-col>
        <kui-col :span="8">
          gray-l1
          <br />
          gray-l3
          <br />
          gray-l2
        </kui-col>
        <kui-col :span="8">
          <kui-table :data="tableData" border :items="items" stripe />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">输入框、描边按钮-normal</kui-col>
        <kui-col :span="8">gray-l4</kui-col>
        <kui-col :span="8">
          <kui-button type="default">描边按钮</kui-button>
          &emsp;
          <kui-input placeholder="请输入" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">输入框、描边按钮-disabled</kui-col>
        <kui-col :span="8">gray-l3</kui-col>
        <kui-col :span="8">
          <kui-button type="default" disabled>描边按钮</kui-button>
          &emsp;
          <kui-input placeholder="请输入" disabled />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"
          >输入框-hover-border
          <br />
          输入框提示语文字色
          <br />
          输入框只读，禁止修改值文字色
        </kui-col>
        <kui-col :span="8">gray-l6 <br />gray-l5<br />gray-l3</kui-col>
        <kui-col :span="8">
          <kui-input placeholder="请输入" />
          &emsp;
          <kui-input modelValue="已填写的内容" disabled />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"> select选择器只读，禁止修改值文字色 </kui-col>
        <kui-col :span="8">gray-l1</kui-col>
        <kui-col :span="8">
          <kui-select :options="selectOptions" disabled modelValue="1" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">输入框修饰图标（图标不可点击）</kui-col>
        <kui-col :span="8">gray-l4</kui-col>
        <kui-col :span="8" style="flex-direction: column; align-items: baseline">
          <kui-input placeholder="请输入" :prefix-icon="Date" style="margin-bottom: 10px" />
          <kui-input placeholder="请输入" :suffix-icon="Date" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">输入框可点击图标 普通的纯图标按钮</kui-col>
        <kui-col :span="8">gray-l3</kui-col>
        <kui-col :span="8" style="flex-direction: column; align-items: baseline">
          <div style="margin-bottom: 10px">
            <kui-icon-picker modelValue="kui-icon-access" />
            &emsp;
            <kui-button :type="null" :icon="Time" />
            <kui-button type="info" :icon="Plus" />
          </div>
          <kui-input :suffix-icon="View" />
          <kui-pagination layout="prev, pager, next" :total="50" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">弱化场景的图标（可点击）</kui-col>
        <kui-col :span="8">gray-l4</kui-col>
        <kui-col :span="8" style="flex-direction: column; align-items: baseline">
          <kui-pagination
            layout="jumper,sizes"
            :page-sizes="[10, 20, 30, 40]"
            :total="50"
            style="margin-bottom: 10px"
          />
          <kui-select style="margin-bottom: 10px" />
          <kui-input ref="inputRef" v-model="inputStr" clearable />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">图标+边框容器、图标+文字</kui-col>
        <kui-col :span="8">gray-l2</kui-col>
        <kui-col :span="8">
          <kui-button type="default" :icon="Delete">删除</kui-button>
          <kui-button type="text" :icon="PlusCircle">新增</kui-button>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">图标（disabled）</kui-col>
        <kui-col :span="8">gray-l5</kui-col>
        <kui-col :span="8" style="flex-direction: column; align-items: baseline">
          <kui-pagination layout="prev, pager, next,total" :total="8" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"
          >select选择器的箭头图标（normal）<br />
          select选择器的箭头图标（disabled）</kui-col
        >
        <kui-col :span="8">gray-l4<br />gray-l5</kui-col>
        <kui-col :span="8" style="flex-direction: column; align-items: baseline">
          <kui-select style="margin-bottom: 10px" />
          <kui-select :options="selectOptions" modelValue="1" disabled />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">导航菜单、树形菜单、下拉菜单、输入框已填内容、模块标题（加粗）</kui-col>
        <kui-col :span="8">gray-l1</kui-col>
        <kui-col :span="8" />
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">表单label文字色</kui-col>
        <kui-col :span="8">gray-l2</kui-col>
        <kui-col :span="8">
          <kui-form :model="formModel" :items="formItems" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">非当前页码、每页条数文字色<br />数据总条数文字色</kui-col>
        <kui-col :span="8">gray-l2<br />gray-l4</kui-col>
        <kui-col :span="8">
          <kui-pagination layout="prev, pager, next,total" :total="50" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8"
          >弱化的备注说明文本，例如模块的副标题
          <br />
          tabs未选中项
          <br />
          跟随按钮（仅文本）
        </kui-col>
        <kui-col :span="8">gray-l3</kui-col>
        <kui-col :span="8" style="flex-direction: column; align-items: baseline">
          <kui-tabs :panes="tabPanes" modelValue="first" />
          <div>
            <kui-button type="text">取消</kui-button>
            <kui-button>保留</kui-button>
          </div>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">文字按钮（disabled） 穿梭框等禁用按钮（disabled） </kui-col>
        <kui-col :span="8">gray-l5</kui-col>
        <kui-col :span="8">
          <kui-button type="text" disabled>更新上传</kui-button>
          &emsp;
          <kui-select :modelValue="'2'" :options="selectOptions" />
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">环境色标签，用于普通含义的标签</kui-col>
        <kui-col :span="8">
          填充色 env-l1
          <br />
          边框色 env-l5
          <br />
          文字色（图标）env-l9
        </kui-col>
        <kui-col :span="8">
          <kui-tag type="info">标签</kui-tag>
          &emsp;
          <kui-tag type="info" icon="User">男</kui-tag>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">品牌色标签</kui-col>
        <kui-col :span="8">
          填充色 primary-l1
          <br />
          边框色 primary-l5
          <br />
          文字色（图标）primary-l9
        </kui-col>
        <kui-col :span="8">
          <kui-tag>标签</kui-tag>
          &emsp;
          <kui-tag icon="User">进行中</kui-tag>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">成功色标签</kui-col>
        <kui-col :span="8">
          填充色 success-l1
          <br />
          边框色 success-l4
          <br />
          文字色（图标）success-l6
        </kui-col>
        <kui-col :span="8">
          <kui-tag type="success">标签</kui-tag>
          &emsp;
          <kui-tag type="success" icon="User">已完成</kui-tag>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">警告色标签</kui-col>
        <kui-col :span="8">
          填充色 warning-l1
          <br />
          边框色 warning-l4
          <br />
          文字色（图标）warning-l6
        </kui-col>
        <kui-col :span="8">
          <kui-tag type="warning">标签</kui-tag>
          &emsp;
          <kui-tag type="warning" icon="User">未开始</kui-tag>
        </kui-col>
      </kui-row>
      <kui-row class="content-row">
        <kui-col :span="8">错误色标签</kui-col>
        <kui-col :span="8">
          填充色 error-l1
          <br />
          边框色 error-l4
          <br />
          文字色（图标）error-l6
        </kui-col>
        <kui-col :span="8">
          <kui-tag type="danger">标签</kui-tag>
          &emsp;
          <kui-tag type="danger" icon="User">女</kui-tag>
        </kui-col>
      </kui-row>
    </kui-layout>
  </page-wrapper>
</template>
<script setup>
  import { Date, Delete, Plus, PlusCircle, Search, Time, View } from "@szkingdom.koca/icons-vue";
  import { onMounted, reactive, ref } from "vue";
  const selectRef = ref();
  const inputRef = ref();
  const inputStr = ref("已填写的内容");
  const selectOptions = [
    {
      value: "1",
      text: "选项一",
    },
    {
      value: "2",
      text: "选项二",
    },
    {
      value: "3",
      text: "选项三",
      disabled: true,
    },
    {
      value: "4",
      label: "选项四",
    },
    {
      value: "5",
      label: "选项五",
    },
    {
      value: "6",
      label: "选项六",
    },
    {
      value: "7",
      label: "选项七",
    },
  ];
  const formModel = reactive({
    orgCode: "21000",
  });
  const formItems = [
    {
      prop: "orgCOde",
      label: "机构代码",
    },
  ];
  const tabPanes = [
    {
      name: "first",
      label: "当前项",
    },
    {
      name: "second",
      label: "未选中项",
    },
    {
      name: "third",
      label: "未选中项",
    },
  ];
  const tableData = [
    {
      date: "2016-05-02",
      name: "王小虎",
      address: "上海市普陀区金沙江路 1518 弄",
    },
    {
      date: "2016-05-04",
      name: "王小虎",
      address: "上海市普陀区金沙江路 1517 弄",
    },
    {
      date: "2016-05-01",
      name: "王小虎",
      address: "上海市普陀区金沙江路 1519 弄",
    },
    {
      date: "2016-05-03",
      name: "王小虎",
      address: "上海市普陀区金沙江路 1516 弄",
    },
  ];
  const items = [
    {
      prop: "date",
      label: "日期",
    },
    {
      prop: "name",
      label: "姓名",
      sortable: true,
    },
    {
      prop: "address",
      label: "地址",
    },
    {
      type: "button",
      btns: [
        {
          key: "edit",
          text: "编辑",
        },
        {
          key: "delete",
          text: "删除",
        },
      ],
    },
  ];
  onMounted(() => {
    inputRef.value.focus();
  });
</script>
<style scoped lang="scss">
  .header {
    height: 36px;
    padding: 0 10px;
    line-height: 36px;
    border-radius: 4px;
    color: var(--el-text-color-primary);
    background: var(--el-fill-color-extra-lighter);
  }
  .content-row {
    color: var(--el-text-color-regular);
    padding: 10px 10px;
    .el-col {
      display: flex;
      align-items: center;
    }
    border-bottom: 1px solid var(--el-border-color-lighter);
  }
  .color-box {
    width: 20px;
    height: 20px;
  }
</style>
