### 作为form表单元素使用

```vue
<template>
  <div class="demo">
    <kui-form
      ref="form"
      :model="model"
      :items="items"
      :inline="false"
      item-width="auto"
    >
    </kui-form>
  </div>
</template>
<script>
export default {
  name: 'Demo',
  data() {
    return {
      items: [
        {
          prop: 'proName',
          label: '项目名称',
        },
        {
          prop: 'proList',
          label: '项目成员',
          mold: 'editlist',
          required: true,
          width: '500px',
          btnsAlgin: 'left',
          items: [
            {
              prop: 'name',
              label: '成员名称',
            },
            {
              prop: 'role',
              label: '成员角色',
              mold: 'select',
              props: {
                options: [
                  { value: '1', label: '角色1' },
                  { value: '2', label: '角色2' },
                ],
              },
            },
          ],
        },
      ],
      model: {
        proName: '我是项目名称',
        proList: [
          {
            name: 'mack',
            role: '1',
          },
          {
            name: 'json',
            role: '2',
          },
        ],
      },
    }
  },
}
</script>

```
