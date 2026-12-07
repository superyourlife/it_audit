## 单选级联选择器

提供单选的级联选择器，选取后展示每一层级所选的内容。

```vue preview
<template>
  <div>
    <kui-cascader
      v-model="value"
      :options="orgInfo"
      value-key="orgCode"
      label-key="orgName"
      @change="handleChange"
    >
    </kui-cascader>
  </div>
</template>

<script>
export default {
  data() {
    return {
      value: [],
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 多选级联选择器

提供多选的级联选择器，使用标签展示多选内容。空间有限，会折叠部分选中选项。

```vue preview
<template>
  <div>
    <kui-cascader
      v-model="value"
      :options="orgInfo"
      value-key="orgCode"
      label-key="orgName"
      multiple="true"
      @change="handleChange"
    >
    </kui-cascader>
  </div>
</template>

<script>
export default {
  data() {
    return {
      value: [],
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 可清空

与清空图标组合使用，快捷清空结果，恢复到初始状态。

```vue preview
<template>
  <kui-cascader
    v-model="value"
    :options="orgInfo"
    value-key="orgCode"
    label-key="orgName"
    clearable
    @change="handleChange"
  >
  </kui-cascader>
</template>

<script>
export default {
  data() {
    return {
      value: [],
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 有禁用选项

```vue preview
<template>
  <kui-cascader
    v-model="value"
    :options="orgInfo"
    value-key="orgCode"
    label-key="orgName"
    @change="handleChange"
  >
  </kui-cascader>
</template>

<script>
export default {
  data() {
    return {
      value: [],
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              disabled: true,
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 可搜索

当用户对选项数据较为熟悉时，可使用搜索功能快速定位目标选项。

```vue preview
<template>
  <kui-cascader
    v-model="value"
    :options="orgInfo"
    value-key="orgCode"
    filterable="true"
    label-key="orgName"
    @change="handleChange"
  >
  </kui-cascader>
</template>
<script>
export default {
  data() {
    return {
      value: [],
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 禁用状态

```vue preview
<template>
  <kui-cascader
    v-model="value"
    :options="[]"
    disabled="true"
    value-key="orgCode"
    label-key="orgName"
    @change="handleChange"
  >
  </kui-cascader>
</template>
```

## 仅展示最后一级

显示选中项最后一级的标签，而不是选中项所在的完整路径。

```vue preview
<template>
  <kui-cascader
    v-model="value"
    :options="orgInfo"
    value-key="orgCode"
    label-key="orgName"
    :show-all-levels="false"
    @change="handleChange"
  >
  </kui-cascader>
</template>

<script>
export default {
  data() {
    return {
      value: [],
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 可选择任意一级

启用该功能后，可以选择任意一级选项。

```vue preview
<template>
  <div class="block">
    <kui-cascader
      :options="orgInfo"
      value-key="orgCode"
      label-key="orgName"
      check-strictly
      @change="handleChange"
    >
    </kui-cascader>
  </div>
</template>
<script>
export default {
  data() {
    return {
      orgInfo: [
        {
          orgCode: "1",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "-1",
          orgName: "金证股份",
          orgFullName: "金证股份",
          prevOrg: "",
          children: [
            {
              orgCode: "100000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "子公司",
              orgFullName: "子公司",
              prevOrg: "",
              children: [
                {
                  orgCode: "110001",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证引擎",
                  orgFullName: "深圳金证引擎科技有限公司",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "111000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "110001",
                      orgName: "金证引擎研发中心",
                      orgFullName: "金证引擎研发中心",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "120000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金证财富",
                  orgFullName: "金证财富",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "121000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富深圳研发中心",
                      orgFullName: "金证财富深圳研发中心",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "121001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发一部",
                          orgFullName: "金证财富深圳研发中心研发一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "121002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "121000",
                          orgName: "金证财富深圳研发中心研发二部",
                          orgFullName: "金证财富深圳研发中心研发二",
                          prevOrg: "",
                        },
                      ],
                    },
                    {
                      orgCode: "122000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "120000",
                      orgName: "金证财富成都产品事业部",
                      orgFullName: "金证财富成都产品事业部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "130000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "融汇通金",
                  orgFullName: "融汇通金",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "131000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "130000",
                      orgName: "融汇通金基础研发部",
                      orgFullName: "融汇通金基础研发部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "140000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "100000",
                  orgName: "金微蓝",
                  orgFullName: "金微蓝",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "141000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "140000",
                      orgName: "金微蓝综合产品部",
                      orgFullName: "金微蓝综合产品部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
            {
              orgCode: "200000",
              orgStatus: "0",
              orgType: "0",
              parentOrg: "1",
              orgName: "金证科技06",
              orgFullName: "金证科技06",
              prevOrg: "",
              children: [
                {
                  orgCode: "210000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "研发中心",
                  orgFullName: "研发中心",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "211001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心测试部",
                      orgFullName: "研发中心测试部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212001",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台三部",
                      orgFullName: "研发中心平台三部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212002",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台二部",
                      orgFullName: "研发中心平台二部",
                      prevOrg: "",
                    },
                    {
                      orgCode: "212003",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "210000",
                      orgName: "研发中心平台一部",
                      orgFullName: "研发中心平台一部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "220000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "证券软件总部",
                  orgFullName: "证券软件总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "221000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "220000",
                      orgName: "证券软件总部创新产品群",
                      orgFullName: "证券软件总部创新产品群",
                      prevOrg: "",
                      children: [
                        {
                          orgCode: "221001",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品一部",
                          orgFullName: "产品一部",
                          prevOrg: "",
                        },
                        {
                          orgCode: "221002",
                          orgStatus: "0",
                          orgType: "0",
                          parentOrg: "221000",
                          orgName: "产品二部",
                          orgFullName: "产品二部",
                          prevOrg: "",
                        },
                      ],
                    },
                  ],
                },
                {
                  orgCode: "230000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "信息技术部",
                  orgFullName: "信息技术部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "231000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "230000",
                      orgName: "信息技术信息安全部",
                      orgFullName: "信息技术信息安全部",
                      prevOrg: "",
                    },
                  ],
                },
                {
                  orgCode: "240000",
                  orgStatus: "0",
                  orgType: "0",
                  parentOrg: "200000",
                  orgName: "质量管理总部",
                  orgFullName: "质量管理总部",
                  prevOrg: "",
                  children: [
                    {
                      orgCode: "241000",
                      orgStatus: "0",
                      orgType: "0",
                      parentOrg: "240000",
                      orgName: "质量保证部",
                      orgFullName: "质量保证部",
                      prevOrg: "",
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    };
  },
  mounted() {},
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

## 动态加载

当选中某一级时，动态加载该级下的选项。

```vue preview
<template>
  <kui-cascader :lazy="lazy" :lazy-load="lazyLoad" @change="handleChange">
  </kui-cascader>
</template>
<script>
let id = 0;
export default {
  data() {
    return {
      lazy: true,
      lazyLoad(node, resolve) {
        const { level } = node;
        setTimeout(() => {
          const nodes = Array.from({ length: level + 1 }).map((item) => ({
            value: ++id,
            label: `选项${id}`,
            leaf: level >= 2,
          }));
          // 通过调用resolve将子节点数据返回，通知组件数据加载完成
          resolve(nodes);
        }, 1000);
      },
    };
  },
  methods: {
    handleChange() {
      console.log(arguments);
    },
  },
};
</script>
```

<!-- ## 带 Tabs 展示

直观展示同一级别的所有选项。

```vue preview
<template>
  <kui-cascader
    v-model="value"
    :options="[]"
    value-key="orgCode"
    label-key="orgName"
    @change="handleChange"
  >
  </kui-cascader>
</template>
```

::: -->
