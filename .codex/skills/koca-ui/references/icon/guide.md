## Icon 图标

Koca UI 提供了一套常用的图标集合。

### 安装

### 使用包管理器

```shell
# 选择一个你喜欢的包管理器

# NPM
$ npm install @szkingdom.koca/icons-vue
# Yarn
$ yarn add @szkingdom.koca/icons-vue
# pnpm
$ pnpm install @szkingdom.koca/icons-vue
```

## 结合 kui-icon 使用

`kui-icon`为图标提供额外的属性，提供的详细属性请继续阅读

```vue
<template>
  <kui-icon :size="20">
    <Keyboard />
  </kui-icon>
</template>

<script setup lang="ts">
import { Keyboard } from "@szkingdom.koca/icons-vue";
</script>
```

## 直接使用 SVG 图标

由于 SVG 图标默认不携带任何属性

你需要直接提供它们

```vue
<template>
  <div style="font-size: 20px">
    <!-- 由于SVG图标默认不携带任何属性 -->
    <!-- 你需要直接提供它们 -->
    <Keyboard style="width: 1em; height: 1em; margin-right: 8px" />
  </div>
</template>
<script setup lang="ts">
import { Keyboard } from "@szkingdom.koca/icons-vue";
</script>
```

## 直接使用图标类名

通过引入字体文件，构造响应的字体图标

自定义样式写法 kui-icon-iconName

```js
// 需全局引入
import "@szkingdom.koca/icons-vue/dist/font.css";
```

```vue
<template>
  <div>
    <i class="kui-icon-plus"></i>
  </div>
</template>
```

## 图标拓展

除了使用 koca-ui 提供的图标库外，你也可以根据自身的需要去拓展图标库。koca-ui 推荐使用[xicons](https://www.xicons.org)来作为图标库的拓展对象。

```html
<template>
  <kui-icon :size="30">
    <AnimalCat20Filled />
  </kui-icon>
  <kui-icon :size="30">
    <IosSearch />
  </kui-icon>
  <kui-icon :size="30">
    <Bag />
  </kui-icon>
</template>
<script lang="ts" setup>
  import { AnimalCat20Filled } from "@vicons/fluent";
  import { IosSearch } from "@vicons/ionicons4";
  import { Bag } from "@vicons/ionicons5";
</script>
```

## 金证图标

金证内部自己设计的图标:
"Plus",
"Minus",
"CirclePlus",
"CircleMinus",
"SquarePlusSmall",
"SquarePlus",
"SquareMinusSmall",
"SquareMinus",
"Search",
"Home",
"FullScreen",
"FullScreenExit",
"Loading",
"Link",
"Unlink",
"Star",
"Setting",
"Clock",
"View",
"Hide",
"Unlock",
"Lock",
"RefreshRight",
"RefreshLeft",
"Refresh",
"Bell",
"User",
"Register",
"Member",
"MemberSet",
"Group",
"Check",
"CircleCheck",
"Warning",
"Close",
"CircleClose",
"More",
"Filter",
"Edit",
"Delete",
"SwitchButton",
"Operation",
"ZoomOut",
"ZoomIn",
"Info",
"Question",
"Tools",
"ToolsOperation",
"Menu",
"Promotion",
"Broom",
"Theme",
"Chinese",
"English",
"Message",
"Share",
"ThemeFilled",
"CirclePlusFilled",
"CircleMinusFilled",
"SquarePlusFilled",
"SquareMinusFilled",
"LockFilled",
"UnlockFilled",
"BellFilled",
"StarFilled",
"MemberFilled",
"InfoFilled",
"CircleCheckFilled",
"SuccessFilled",
"WarningFilled",
"CircleCloseFilled",
"QuestionFilled",
"MoreFilled",
"HomeFilled",
"PromotionFilled",
"MessageFilled",
"ShareFilled",
"ArrowLeft",
"ArrowUp",
"ArrowRight",
"ArrowDown",
"CircleArrowDown",
"CircleArrowLeft",
"CircleArrowRight",
"CircleArrowUp",
"DArrowRight",
"DArrowLeft",
"DArrowUp",
"DArrowDown",
"Up",
"Down",
"Export",
"Import",
"Download",
"Upload",
"Forward",
"Return",
"Back",
"Right",
"TopRight",
"TopLeft",
"BottomRight",
"BottomLeft",
"Sort",
"SortUp",
"SortDown",
"Swap",
"Rank",
"VerticalLeft",
"VerticalMiddle",
"VerticalRight",
"CaretFilled",
"CaretLeft",
"CaretTop",
"CaretRight",
"CaretBottom",
"DCaret",
"Fold",
"Unfold",
"Offline",
"Online",
"Document",
"DocumentDefault",
"DocumentData",
"DocumentFile",
"DocumentTxt",
"Book",
"ScaleToOriginal",
"Data",
"Database",
"Files",
"Copy",
"Save",
"Excel",
"Project",
"Module",
"TableSet",
"Category",
"Code",
"Task",
"Reports",
"Review",
"Rocketdoc",
"Routine",
"Access",
"Api",
"Apply",
"Attemper",
"Auth",
"Batch",
"Branch",
"Compare",
"Cronfx",
"Designer",
"Engine",
"Flow",
"Fullview",
"Gateway",
"Glide",
"Indicator",
"Integral",
"Run",
"Security",
"Server",
"Version",
"Vision",
"Window",
"AuthFilled",
"Mobile",
"Monitor",
"Monitorpoint",
"Picture",
"Videocall",
"Play",
"Pause",
"PictureFilled",
"MobileFilled",
"OfficeBuilding",
"Items",
"Keyboard",
"Calendar",
"AlarmClock",
"Alarm",
"Key",
"Tags",
"Flag",
"FlagFilled",
"KeyFilled",
"TagsFilled",
"Day",
"Night",
"ArrowLeftPartcircle",
"ArrowRightPartcircle",
"Company",
"Cry",
"Detail",
"DetailFilled",
"DragHor",
"DragVer",
"ExpandPop",
"Face",
"FavorColor",
"Forbidden",
"FourLineCircle",
"History",
"HomeColor",
"HomePage",
"Layout",
"LockScreen",
"Move",
"OrderManagement",
"Paste",
"Rong",
"Smile",
"Toponode",
"Unite",
"Wholescreen"
