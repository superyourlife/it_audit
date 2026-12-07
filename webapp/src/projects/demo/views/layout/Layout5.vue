<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout aside-width="200px" is-block main-not-block is-part>
      <template #aside>Aside</template>
      <kui-layout-field content-direction="row">
        <kui-layout-field is-block height="300px">row1 height 500px</kui-layout-field>
        <kui-layout-field is-block>row2</kui-layout-field>
        <kui-layout-field is-block>row3</kui-layout-field>
        <kui-layout-field is-block>row4</kui-layout-field>
      </kui-layout-field>
    </kui-layout>
  </page-wrapper>
</template>
