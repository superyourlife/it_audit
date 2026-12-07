## 基础页签

基础的、简洁的页签。

```vue preview
<template>
  <kui-tabs
    v-model="activeName"
    @tab-click="handleClick"
    :panes="panes"
    panekey="name"
  >
    <template #first>面板一</template>
    <template #second>面板二</template>
    <template #third>面板三</template>
    <template #fourth>面板四</template>
    <template #one>面板五</template>
    <template #two>面板六</template>
  </kui-tabs>
</template>
<script>
export default {
  data() {
    return {
      activeName: "second",
      panes: [
        {
          name: "first",
          label: "标签1",
        },
        {
          name: "second",
          label: "标签2",
        },
        {
          name: "third",
          label: "标签3",
        },
        {
          name: "fourth",
          label: "标签4",
        },
        {
          name: "one",
          label: "标签5",
        },
        {
          name: "two",
          label: "标签6",
        },
      ],
    };
  },
  methods: {
    handleClick(tab, event) {
      console.log(tab, event);
    },
  },
};
</script>
```

## 带图标页签

在每个页签前添加图标，方便用户快速理解

```vue preview
<template>
  <div class="demo-tab-icon-btn2">
    <button
      @click="changeValueBace"
      :class="value ? 'btn11 isActiving' : 'btn11 unActived'"
    >
      基础性
    </button>
    <button
      @click="changeValueCard"
      :class="value ? 'btn22 unActived' : 'btn22 isActiving'"
    >
      卡片型
    </button>
  </div>
  <br />
  <kui-tabs
    v-model="activeName"
    :type="value ? '' : 'card'"
    @tab-click="handleClick"
    :panes="panes"
  >
    <template #first>面板一</template>
    <template #second>面板二</template>
    <template #third>面板三</template>
    <template #fourth>面板四</template>
    <template #one>面板五</template>
  </kui-tabs>
</template>
<script>
export default {
  data() {
    return {
      value: true,
      activeName: "second",
      panes: [
        {
          name: "first",
          label: "用户管理",
          icon: "el-icon-user",
        },
        {
          name: "second",
          label: "配置管理",
          icon: "el-icon-s-operation",
        },
        {
          name: "third",
          label: "角色管理",
          icon: "el-icon-setting",
        },
        {
          name: "fourth",
          label: "标签4",
          icon: "el-icon-s-flag",
        },
        {
          name: "one",
          label: "标签5",
          icon: "el-icon-s-flag",
        },
      ],
    };
  },
  methods: {
    handleClick(tab, event) {
      console.log(tab, event);
    },
    changeValueBace() {
      this.value = true;
    },
    changeValueCard() {
      this.value = false;
    },
  },
};
</script>
<style>
.demo-tab-icon-btn2 {
  display: flex;
  justify-content: center;
  width: 163px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn2 .btn11,
.demo-tab-icon-btn2 .btn22 {
  border-style: none;
  margin: 1px auto;
  width: 80px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```

## 增删页签

用户可添加、删除页签

```vue preview
<template>
  <div>
    <br />
    <div class="demo-tab-icon-btn1">
      <button
        @click="changeValueBace"
        :class="value ? 'btnOne isActiving' : 'btnOne unActived'"
      >
        基础型
      </button>
      <button
        @click="changeValueCard"
        :class="value ? 'btnTwo unActived' : 'btnTwo isActiving'"
      >
        卡片型
      </button>
    </div>
    <br />
    <kui-tabs
      v-model="activeName"
      @tab-click="handleClick"
      :panes="panes"
      :type="value ? '' : 'card'"
      :editable="true"
      @tab-add="addTab(activeName)"
      panekey="name"
      @tab-remove="removeTab"
    >
      <template #1>面板一</template>
      <template #2>面板二</template>
      <template #3>面板三</template>
      <template #4>新面板</template>
    </kui-tabs>
  </div>
</template>
<script>
export default {
  data() {
    return {
      value: true,
      activeName: "2",
      value: true,
      tabIndex: 3,
      panes: [
        {
          name: "1",
          label: "标签1",
          closable: true,
        },
        {
          name: "2",
          label: "标签2",
          disabled: false,
        },
        {
          name: "3",
          label: "标签3",
        },
      ],
    };
  },
  methods: {
    handleClick(tab, event) {
      console.log(tab, event);
    },
    addTab(targetName) {
      let newTabName = ++this.tabIndex + "";
      this.panes.push({
        label: "New Tab",
        name: newTabName,
      });
      this.activeName = newTabName;
    },
    removeTab(targetName) {
      let tabs = this.panes;
      let activeName = this.activeName;
      if (activeName === targetName) {
        tabs.forEach((tab, index) => {
          if (tab.name === targetName) {
            let nextTab = tabs[index + 1] || tabs[index - 1];
            if (nextTab) {
              activeName = nextTab.name;
            }
          }
        });
      }
      this.activeName = activeName;
      this.panes = tabs.filter((tab) => tab.name !== targetName);
    },
    changeValueBace() {
      this.value = true;
    },
    changeValueCard() {
      this.value = false;
    },
  },
};
</script>
<style>
.demo-tab-icon-btn1 {
  display: flex;
  justify-content: center;
  width: 163px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn1 .btnOne,
.demo-tab-icon-btn1 .btnTwo {
  border-style: none;
  margin: 1px auto;
  width: 80px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```

## 不同位置页签

提供 上、下、左、右 不同位置的页签

```vue preview
<template>
  <div style="width:50%;">
    <br />
    <div class="demo-tab-icon-btn">
      <button @click="changeTopCard" :class="classList1">上</button>
      <button @click="changeBottomCard" :class="classList2">下</button>
      <button @click="changeLeftCard" :class="classList3">左</button>
      <button @click="changeRightCard" :class="classList4">右</button>
    </div>
    <br />
    <kui-tabs
      v-model="activeName"
      @tab-click="handleClick"
      :panes="panes"
      :tab-position="positions"
    >
      <template
        style="margin-left:50%;transform:translateX(-50%);text-align:center;"
        #1
      >
        面板一
      </template>
      <template
        style="margin-left:50%;transform:translateX(-50%);text-align:center;"
        #2
      >
        面板二
      </template>
      <template
        style="margin-left:50%;transform:translateX(-50%);text-align:center;"
        #3
      >
        面板三
      </template>
      <template
        style="margin-left:50%;transform:translateX(-50%);text-align:center;"
        #4
      >
        面板四
      </template>
      <template
        style="margin-left:50%;transform:translateX(-50%);text-align:center;"
        #5
      >
        面板五
      </template>
      <template
        style="margin-left:50%;transform:translateX(-50%);text-align:center;"
        #6
      >
        面板六
      </template>
    </kui-tabs>
  </div>
</template>
<script>
export default {
  data() {
    return {
      activeName: "2",
      value: true,
      positions: "top",
      classList1: ["btn1"],
      classList2: ["btn2"],
      classList3: ["btn3"],
      classList4: ["btn4"],
      panes: [
        {
          name: "1",
          label: "标签1",
        },
        {
          name: "2",
          label: "标签2",
        },
        {
          name: "3",
          label: "标签3",
        },
        {
          name: "4",
          label: "标签4",
        },
        {
          name: "5",
          label: "标签5",
        },
        {
          name: "6",
          label: "标签6",
        },
      ],
      tabIndex: 3,
    };
  },
  mounted() {
    this.changeTopCard();
  },
  methods: {
    handleClick(tab, event) {
      console.log(tab, event);
    },
    changeTopCard() {
      let btnTop = document.querySelector(".btn1");
      let btnBottom = document.querySelector(".btn2");
      let btnLeft = document.querySelector(".btn3");
      let btnRight = document.querySelector(".btn4");
      this.positions = "top";
      if (this.classList1.indexOf("isActiving") === -1) {
        this.classList1.push("isActiving");
      }
      if (this.classList2[1]) {
        this.classList2.pop();
      }
      if (this.classList3[1]) {
        this.classList3.pop();
      }
      if (this.classList4[1]) {
        this.classList4.pop();
      }
    },
    changeBottomCard() {
      let btnTop = document.querySelector(".btn1");
      let btnBottom = document.querySelector(".btn2");
      let btnLeft = document.querySelector(".btn3");
      let btnRight = document.querySelector(".btn4");
      this.positions = "bottom";
      if (this.classList2.indexOf("isActiving") === -1) {
        this.classList2.push("isActiving");
      }
      if (this.classList1[1]) {
        this.classList1.pop();
      }
      if (this.classList3[1]) {
        this.classList3.pop();
      }
      if (this.classList4[1]) {
        this.classList4.pop();
      }
    },
    changeLeftCard() {
      let btnTop = document.querySelector(".btn1");
      let btnBottom = document.querySelector(".btn2");
      let btnLeft = document.querySelector(".btn3");
      let btnRight = document.querySelector(".btn4");
      this.positions = "left";
      if (this.classList3.indexOf("isActiving") === -1) {
        this.classList3.push("isActiving");
      }
      if (this.classList2[1]) {
        this.classList2.pop();
      }
      if (this.classList1[1]) {
        this.classList1.pop();
      }
      if (this.classList4[1]) {
        this.classList4.pop();
      }
    },
    changeRightCard() {
      let btnTop = document.querySelector(".btn1");
      let btnBottom = document.querySelector(".btn2");
      let btnLeft = document.querySelector(".btn3");
      let btnRight = document.querySelector(".btn4");
      this.positions = "right";
      if (this.classList4.indexOf("isActiving") === -1) {
        this.classList4.push("isActiving");
      }
      if (this.classList2[1]) {
        this.classList2.pop();
      }
      if (this.classList3[1]) {
        this.classList3.pop();
      }
      if (this.classList1[1]) {
        this.classList1.pop();
      }
    },
  },
};
</script>
<style>
.demo-tab-icon-btn {
  display: flex;
  justify-content: center;
  width: 165px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn .btn1,
.demo-tab-icon-btn .btn2,
.demo-tab-icon-btn .btn3,
.demo-tab-icon-btn .btn4 {
  border-style: none;
  margin: 1px auto;
  width: 40px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```

<!-- ## 不同尺寸页签
提供 小、中“默认”、大三种尺寸，小尺寸常用在对话框等狭小的容器内，中尺寸常用于表格、表单等区，大尺寸常用于页头区。

:::up-down
```vue preview
<template>
  <h3 style="color:green;">代码片段(这是一个h3 标签)</h3>
</template>
```
::: -->

## 滑动页签

当标签数量超出最大宽度，可通过滑动展示标签

```vue preview
<template>
  <div style="width:50%;">
    <div class="demo-tab-icon-btn2">
      <button
        @click="changeValueBace"
        :class="value ? 'btn11 isActiving' : 'btn11 unActived'"
      >
        基础性
      </button>
      <button
        @click="changeValueCard"
        :class="value ? 'btn22 unActived' : 'btn22 isActiving'"
      >
        卡片型
      </button>
    </div>
    <br />
    <kui-tabs
      v-model="activeName"
      :type="value ? '' : 'card'"
      @tab-click="handleClick"
      :panes="panes"
    >
      <template #first>面板一</template>
      <template #second>面板二</template>
      <template #third>面板三</template>
      <template #fourth>面板四</template>
      <template #one>面板五</template>
    </kui-tabs>
  </div>
</template>
<script>
export default {
  data() {
    return {
      value: true,
      activeName: "second",
      panes: [
        {
          name: "first",
          label: "标签1",
        },
        {
          name: "second",
          label: "标签2",
        },
        {
          name: "third",
          label: "标签3",
        },
        {
          name: "fourth",
          label: "标签4",
        },
        {
          name: "one",
          label: "标签5",
        },
        {
          name: "1",
          label: "标签6",
        },
        {
          name: "2",
          label: "标签7",
        },
        {
          name: "3",
          label: "标签8",
        },
        {
          name: "4",
          label: "标签9",
        },
        {
          name: "5",
          label: "标签10",
        },
      ],
    };
  },
  methods: {
    handleClick(tab, event) {
      console.log(tab, event);
    },
    changeValueBace() {
      this.value = true;
    },
    changeValueCard() {
      this.value = false;
    },
  },
};
</script>
<style>
.demo-tab-icon-btn2 {
  display: flex;
  justify-content: center;
  width: 163px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn2 .btn11,
.demo-tab-icon-btn2 .btn22 {
  border-style: none;
  margin: 1px auto;
  width: 80px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```

## 带禁用页签

可禁用某个标签

```vue preview
<template>
  <div style="width:50%;">
    <div class="demo-tab-icon-btn2">
      <button
        @click="changeValueBace"
        :class="value ? 'btn11 isActiving' : 'btn11 unActived'"
      >
        基础性
      </button>
      <button
        @click="changeValueCard"
        :class="value ? 'btn22 unActived' : 'btn22 isActiving'"
      >
        卡片型
      </button>
    </div>
    <br />
    <kui-tabs
      v-model="activeName"
      :type="value ? '' : 'card'"
      @tab-click="handleClick"
      :panes="panes"
    >
      <template #first>面板一</template>
      <template #second>面板二</template>
      <template #third>面板三</template>
      <template #fourth>面板四</template>
      <template #one>面板五</template>
    </kui-tabs>
  </div>
</template>
<script>
export default {
  data() {
    return {
      value: false,
      activeName: "second",
      panes: [
        {
          name: "first",
          label: "标签1",
        },
        {
          name: "second",
          label: "标签2",
        },
        {
          name: "third",
          label: "标签3",
        },
        {
          name: "fourth",
          label: "标签4",
          disabled: true,
        },
        {
          name: "one",
          label: "标签5",
        },
      ],
    };
  },
  methods: {
    handleClick(tab, event) {
      console.log(tab, event);
    },
    changeValueBace() {
      this.value = true;
    },
    changeValueCard() {
      this.value = false;
    },
  },
};
</script>
<style>
.demo-tab-icon-btn2 {
  display: flex;
  justify-content: center;
  width: 163px;
  height: 28px;
  border-radius: 4px;
  background: #e2e2e2;
}
.demo-tab-icon-btn2 .btn11,
.demo-tab-icon-btn2 .btn22 {
  border-style: none;
  margin: 1px auto;
  width: 80px;
  height: 26px;
  border-radius: 4px;
}
.isActiving {
  background: #ffffff;
}
.unActived {
  background: #e2e2e2;
}
</style>
```
