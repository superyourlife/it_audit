<title-com title="何时使用"></title-com>

当数据内容较多，需要分页展示或长时间加载时使用。

<title-com title="组件构成"></title-com>



| <b><span style="color:black">构成元素</span></b>       | <b><span style="color:black">说明</span></b>           |
| :----------------------------------------------------- | :----------------------------------------------------- |
| <span class="add-symbols">➊</span>数字按钮（必有）     | 可快速切换表格内每页数据。                             |
| <span class="add-symbols">➋</span>左右箭头（必有）     | 当分页较多时，箭头可进行左右切换显示数字按钮。         |
| <span class="add-symbols">➌</span>跳转输入框（可选）   | 当数据有快速定位的需求时，通过选择显示快速跳转的分页。 |
| <span class="add-symbols">➍</span>条数选择按钮（可选） | 可根据用户需求对每页展示条目进行调整。                 |
| <span class="add-symbols">➎</span>数据总量（可选）     | 关联表格内数据进行统计。                               |

<img src="./img/zujiangoucheng.svg" title="组件构成" />

<title-com title="场景示例"></title-com>

## 基础分页

最基础的分页控件，仅展示页码（内容少于 10 页）。

```vue preview
<template>
  <kui-pagination
    :total="50"
    layout="prev, pager, next"
    @current-change="currentChange"
    @size-change="sizeChange"
  ></kui-pagination>
</template>
```

## 较多分页

页码数较大时，使用多页码的分页样式（内容超过 10 页以上）。

```vue preview
<template>
  <kui-pagination
    :total="100"
    layout="prev, pager, next"
    @current-change="currentChange"
    @size-change="sizeChange"
  ></kui-pagination>
</template>
```

## 带跳转分页

输入页码，可快速跳转到指定页。

```vue preview
<template>
  <kui-pagination
    :total="125"
    layout="prev, pager, next, jumper"
    @current-change="currentChange"
    @size-change="sizeChange"
  ></kui-pagination>
</template>
```

## 带条数选择

当用户想在当前页看到多条或表格中存在大量数据时可添加条数选择。

```vue preview
<template>
  <kui-pagination
    :total="125"
    layout="prev, pager, next, sizes"
    @current-change="currentChange"
    @size-change="sizeChange"
  ></kui-pagination>
</template>
```

## 带总数分页

关联表格内数据进行统计，让用户一眼能看到当前表格的总数量。

```vue preview
<template>
  <div class="pagination-demo">
    <div class="block">
      <kui-pagination
        :total="50"
        layout="prev, pager, next, total"
        @current-change="currentChange"
        @size-change="sizeChange"
      ></kui-pagination>
    </div>
  </div>
</template>
<script>
  export default {
    data() {
      return {
      };
    },
    methods: {
      sizeChange(val) {
        console.log(val);
      },
      currentChange(val) {
        console.log("当前页", val);
      },
    },
  };
</script>
<style>
  .pagination-demo .block {
    display: block;
  }
</style>
```

## 完整分页展示

显示完整功能。

```vue preview
<template>
  <kui-pagination
    :total="125"
    @current-change="currentChange"
    @size-change="sizeChange"
  ></kui-pagination>
</template>
```

<title-com title="推荐/错误示范"></title-com>

建议分页位于表格的右下角，出于两点考虑：

⦁ 视觉平衡，功能按钮位于表格的左上角，当分页居中对齐，表格整体的视觉重心偏左。分页位于右下角总体分布更均衡；

⦁ 方便扩展，表格的左下角可预留扩展信息。此时分页若与表格居中对齐，左下角的扩展内容空间会受限。

<img src="./img/tuijiancuowushifan1.svg" title="" />
