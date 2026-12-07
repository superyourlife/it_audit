### 自定义列表项的 key 值

```vue
<template>
  <div>
    <kui-bond
      v-model="scrCode"
      :label-key="labelFunc"
      value-key="scrCode"
      query-key="scrCode"
      :options="options"
      unique-key="mktCode"
      @select-change="handleSelectChange"
      @change="handleChange"
      @clear="handleClear"
    />
    <div style="margin-top: 20px">
      <div>证券代码：{{ scrCode }}</div>
      <div>证券内码：{{ scrId }}</div>
      <div>交易市场：{{ mktCode }} - {{ mktName }}</div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      scrCode: "", // 证券代码
      scrId: "", // 证券内码
      mktCode: "", // 交易市场
      mktName: "", // 交易市场名称
      options: [
        {
          scrCode: "000001",
          scrId: "000001.SH",
          scrName: "上证指数",
          mktCode: "001",
          mktName: "上海",
        },
        {
          scrCode: "000001",
          scrId: "000001.SZ",
          scrName: "平安银行",
          mktCode: "002",
          mktName: "深圳",
        },
        {
          scrCode: "000001",
          scrId: "000001.OF",
          scrName: "华夏成长",
          mktCode: "004",
          mktName: "境内场外",
        },
        {
          scrCode: "000001",
          scrId: "000001.HKSC",
          scrName: "长和",
          mktCode: "015",
          mktName: "沪港通",
        },
        {
          scrCode: "000001",
          scrId: "000001.SZN",
          scrName: "长和",
          mktCode: "016",
          mktName: "深港通",
        },
      ],
    };
  },
  methods: {
    labelFunc(obj) {
      return `${obj.scrName}(${obj.mktName})`;
    },
    handleChange(val) {
      console.log("change事件", val);
      if (!val) {
        this.scrId = "";
        this.mktCode = "";
        this.mktName = "";
      }
    },
    handleSelectChange(val, val2, item) {
      console.log("select-change事件", val, item);
      const { scrId, mktCode, mktName } = item;
      this.scrId = scrId;
      this.mktCode = mktCode;
      this.mktName = mktName;
    },
    handleClear() {
      console.log("clear事件");
    },
  },
};
</script>
```
