## 基础用法

基础的骨架效果。

```vue preview
<template>
  <kui-skeleton />
</template>
```

## 更多参数

可以配置骨架屏段落数量，以便更接近真实渲染效果。首行会被渲染一个长度 33% 的段首。

```vue preview
<template>
  <kui-skeleton :rows="6" />
</template>
```

## 动画效果

显示动画效果。

```vue preview
<template>
  <kui-skeleton :rows="6" animated />
</template>
```

## 自定义样式

Element 提供的排版模式有时候并不满足要求，当您想要用自己定义的模板时，可以通过一个 具名 Slot 来自己设定模板。<p>我们提供了不同的模板单元可供使用，具体可选值请看 API 详细描述。建议在描述模板的时候，尽量靠近真实的 DOM 结构，这样可以避免 DOM 高度差距引起的抖动。</p>

```vue preview
<template>
  <kui-skeleton style="width: 240px">
    <template #template>
      <kui-skeleton-item variant="image" style="width: 240px; height: 240px;" />
      <div style="padding: 14px;">
        <kui-skeleton-item variant="p" style="width: 50%" />
        <div
          style="display: flex; align-items: center; justify-items: space-between;"
        >
          <kui-skeleton-item variant="text" style="margin-right: 16px;" />
          <kui-skeleton-item variant="text" style="width: 30%;" />
        </div>
      </div>
    </template>
  </kui-skeleton>
</template>
```

## Loading 状态

当 Loading 结束之后，我们往往需要显示真实的 UI，可以通过 loading 的值来控制是否显示真实的 DOM，然后通过 具名 Slot 来设置当 loading 结束之后需要展示的 UI。

```vue preview
<template>
  <div style="width: 240px">
    <p>
      <label style="margin-right: 16px;">切换 Loading</label>
      <kui-switch v-model="loading" />
    </p>
    <kui-skeleton style="width: 240px" :loading="loading" animated>
      <template #template>
        <kui-skeleton-item
          variant="image"
          style="width: 240px; height: 240px;"
        />
        <div style="padding: 14px;">
          <kui-skeleton-item variant="h3" style="width: 50%;" />
          <div
            style="display: flex; align-items: center; justify-items: space-between; margin-top: 16px; height: 16px;"
          >
            <kui-skeleton-item variant="text" style="margin-right: 16px;" />
            <kui-skeleton-item variant="text" style="width: 30%;" />
          </div>
        </div>
      </template>
      <template #default>
        <kui-card :body-style="{ padding: '0px' }">
          <img
            src="https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png"
            class="image"
          />
          <div style="padding: 14px;">
            <span>好吃的汉堡</span>
            <div class="bottom clearfix">
              <time class="time">{{ currentDate }}</time>
              <kui-button type="text" style="margin-left:50px;"
                >操作按钮</kui-button
              >
            </div>
          </div>
        </kui-card>
      </template>
    </kui-skeleton>
  </div>
</template>
<script>
export default {
  data() {
    return {
      loading: true,
      currentDate: "2021-12-07",
    };
  },
};
</script>
```

## 渲染多条数据

大多时候，骨架屏都被用来渲染列表，当我们需要在从服务器获取数据的时候来渲染一个假的 UI，利用 count 这个属性就能控制渲染多少条假的数据在页面上。

```vue preview
<template>
  <div style="width: 400px">
    <p>
      <kui-button :type="null" @click="setLoading">点我重新加载</kui-button>
    </p>
    <kui-skeleton style="width:400px" :loading="loading" animated :count="3">
      <template #template>
        <kui-skeleton-item
          variant="image"
          style="width: 400px; height: 267px;"
        />
        <div style="padding: 14px;">
          <kui-skeleton-item variant="h3" style="width: 50%;" />
          <div
            style="display: flex; align-items: center; justify-items: space-between; margin-top: 16px; height: 16px;"
          >
            <kui-skeleton-item variant="text" style="margin-right: 16px;" />
            <kui-skeleton-item variant="text" style="width: 30%;" />
          </div>
        </div>
      </template>
      <template #default>
        <kui-card
          :body-style="{ padding: '0px', marginBottom: '1px' }"
          v-for="item in lists"
          :key="item.name"
          style="margin-top:10px;"
        >
          <img :src="item.imgUrl" class="image multi-content" />
          <div style="padding: 14px;">
            <span v-text="item.name"></span>
            <div class="bottom card-header">
              <span class="time">{{ currentDate }}</span>
              <kui-button type="text" class="button">操作按钮</kui-button>
            </div>
          </div>
        </kui-card>
      </template>
    </kui-skeleton>
  </div>
</template>
<script>
export default {
  data() {
    return {
      loading: true,
      currentDate: "2021-12-07",
      lists: [],
      listName: ["鹿", "马", "山师"],
    };
  },
  mounted() {
    this.loading = false;
    this.lists = [
      {
        imgUrl:
          "https://fuss10.elemecdn.com/a/3f/3302e58f9a181d2509f3dc0fa68b0jpeg.jpeg",
        name: "鹿",
      },
      {
        imgUrl:
          "https://fuss10.elemecdn.com/1/34/19aa98b1fcb2781c4fba33d850549jpeg.jpeg",
        name: "马",
      },
      {
        imgUrl:
          "https://fuss10.elemecdn.com/0/6f/e35ff375812e6b0020b6b4e8f9583jpeg.jpeg",
        name: "山狮",
      },
    ];
  },
  methods: {
    setLoading() {
      this.loading = true;
      setTimeout(() => (this.loading = false), 2000);
    },
  },
};
</script>
```

## 防止渲染抖动

有的时候，API 的请求回来的特别快，往往骨架占位刚刚被渲染，真实的数据就已经回来了，用户的界面会突然一闪，此时为了避免这种情况，就需要通过 throttle 属性来避免这个问题。

```vue preview
<template>
  <div style="width: 240px">
    <p>
      <label style="margin-right: 16px;">切换 Loading</label>
      <kui-switch v-model="loading" />
    </p>
    <kui-skeleton
      style="width: 240px"
      :loading="loading"
      animated
      :throttle="500"
    >
      <template #template>
        <kui-skeleton-item
          variant="image"
          style="width: 240px; height: 240px;"
        />
        <div style="padding: 14px;">
          <kui-skeleton-item variant="h3" style="width: 50%;" />
          <div
            style="display: flex; align-items: center; justify-items: space-between; margin-top: 16px; height: 16px;"
          >
            <kui-skeleton-item variant="text" style="margin-right: 16px;" />
            <kui-skeleton-item variant="text" style="width: 30%;" />
          </div>
        </div>
      </template>
      <template #default>
        <kui-card :body-style="{ padding: '0px', marginBottom: '1px' }">
          <img
            src="https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png"
            class="image"
          />
          <div style="padding: 14px;">
            <span>好吃的汉堡</span>
            <div class="bottom card-header">
              <span class="time">{{ currentDate }}</span>
              <kui-button type="text" style="margin-left:50px;"
                >操作按钮</kui-button
              >
            </div>
          </div>
        </kui-card>
      </template>
    </kui-skeleton>
  </div>
</template>
<script>
export default {
  data() {
    return {
      loading: false,
      currentDate: "2021-12-07",
    };
  },
};
</script>
```
