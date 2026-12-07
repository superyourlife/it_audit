## Layout Attributes

| 参数      | 说明          | 类型      | 可选值                           | 默认值  |示例  |
|---------- |-------------- |---------- |--------------------------------  |-------- |--- |
| fit | 是否自适应大小，根据父元素的大小自动调整main部分的大小 | boolean | - | true |❌ |
| height | layout组件高度 | string, number | - | - |✅    |
| width | layout组件宽度 | string, number | - | - |✅    |
| min-width | layout组件最小宽度 | string, number | - | - |✅    |
| min-height | layout组件最小高度 | string, number | - | - |✅    |
| aside-width | aside部分宽度 | string, number | - | - |✅    |
| main-width | main部分宽度 | string, number | - | - |✅    |
| main-height | main部分高度 | string, number | - | - |✅    |
| loading | 是否在加载中 | boolean | - | - |✅    |
| is-reverse | main部分是否反方向调整 | boolean | - | false |❌ |
| is-block | 是否block模块，是的话，将给`aside`,`main`,`header`,`footer`加上内边距以及白色底色。| boolean | - | false |✅    |
| main-not-block | main部分不加block | boolean | - | false |✅    |
| aside-not-block | aside部分不加block | boolean | - | false |✅    |
| header-not-block | header部分不加block | boolean | - | false |✅    |
| footer-not-block | footer部分不加block | boolean | - | false |✅    |
| block-margin | block模块之间是否有间距 | boolean | - | true |✅    |
