<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout aside-width="200px" is-block main-not-block is-part>
      <template #aside>Aside</template>
      <kui-layout is-block>
        <template #header>Header</template>
        <div>Main</div>
      </kui-layout>
    </kui-layout>
  </page-wrapper>
</template>
