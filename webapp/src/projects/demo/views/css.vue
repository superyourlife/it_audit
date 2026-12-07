<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <div class="overflow-y-scroll h-100%">
      <h1 class="text-32px text-#111111">《如何使用unocss》</h1>
      <div class="text-gray text-right mt-20px mb-20px">--前端开发偷懒大法</div>
      <kui-popover
        placement="right-start"
        title="Title"
        :width="260"
        :popper-options="{
          modifiers: [
            { name: 'offset', options: { offset: [0, 12] } },
            {
              name: 'preventOverflow',
              options: {
                padding: {
                  top: 2,
                  bottom: 2,
                  left: 5,
                  right: 5,
                },
              },
            },
            {
              name: 'flip',
              options: {
                padding: 5,
                fallbackPlacements,
              },
            },
          ],
        }"
        trigger="click"
        content="this is content, this is content, this is content"
      >
        <template #reference>
          <kui-button>Hover to activate</kui-button>
        </template>
      </kui-popover>

      <el-descriptions border :column="1" class="m-2">
        <el-descriptions-item label="更多文档参考">
          <a href="https://uno.antfu.me/" target="_blank" class="decoration-underline text-#111"
            >unocss</a
          >
          <a
            href="https://unocss.antfu.me/play/"
            target="_blank"
            class="decoration-underline text-#111 ml-2"
            >在线测试</a
          >
        </el-descriptions-item>
      </el-descriptions>
      <div class="text-25px text-#ff6700 bg-#ccc">
        此div class 名为：text-25px text-#ff6700 bg-#ccc 即：{ font-size: 25px; color: #ff6700;
        background-color: #ccc; }
      </div>
      <div class="m-10 bg-red"> class="m-10 bg-red" </div>
      <div class="p-10 bg-red"> class="p-10 bg-red" </div>
      <div class="bg-purple w-100%" hover="bg-green">
        class="bg-purple w-100%" hover="bg-green" 把鼠标放上去看看
      </div>

      <el-descriptions border :column="1" class="m-20">
        <el-descriptions-item label="margin">
          (可省-) .m-0 .ma .m-1(0.25rem) .m-2(0.2rem) .ml .ml-0 .ml-1(0.25rem) .ml-2(0.5rem) .mr
          .mr-0 .mr-1(0.25rem) .mr-2(0.5rem) .mt .ml-0 .mt-1(0.25rem) .mt-2(0.5rem) .mb .mb-0
          .mb-1(0.25rem) .mb-2(0.5rem)
        </el-descriptions-item>
        <el-descriptions-item label="尺寸"> xs、sm、md、lg、xl </el-descriptions-item>
        <el-descriptions-item label="padding">
          .pl .ml-0 .pl-1(0.25rem) .pl-2(0.5rem) .pr .pr-0 .pr-1(0.25rem) .pr-2(0.5rem) .pt .pt-0
          .pt-1(0.25rem) .pt-2(0.5rem) .pb .pr-0 .pb-1(0.25rem) .pb-2(0.5rem)
        </el-descriptions-item>
        <el-descriptions-item label="top、bottom、left、right">
          .top-0 .top-1(0.25rem) .top-2(0.5rem) .top-4(1rem) .bottom-0 .bottom-1(0.25rem)
          .bottom-2(0.5rem) .bottom-4(1rem) .left-0 .left-1(0.25rem) .left-2(0.5rem) .left-4(1rem)
          .right-0 .right-1(0.25rem) .right-2(0.5rem) .right-4(1rem)
        </el-descriptions-item>
        <el-descriptions-item label="width(height同)">
          .w-0 .w-1(0.25rem) .w-2(0.5rem)
          <br />
          .w-xs(20rem) .w-sm(24rem) .w-md(28rem) .w-md(32rem) .w-xl(36rem)
          <br />
          .-w-xs(20rem) .-w-sm(24rem) .-w-md(28rem) .-w-md(32rem) .-w-xl(36rem)
          <br />
          .w-a .w-screen .w-full
        </el-descriptions-item>
        <el-descriptions-item label="background">
          .bg-black .bg-blue .bg-red .bg-violet
          <br />
          .bg-repeat
        </el-descriptions-item>
        <el-descriptions-item label="opacity"> .op10 .op20 .op100 </el-descriptions-item>
        <el-descriptions-item label="border">
          .b .b-1
          <br />
          .b-none .b-dashed .b-solid .b-dotted .b-double
          <br />
          .b-rd .rd .b-rd-0 .b-rd-1 .b-rd-2
        </el-descriptions-item>
        <el-descriptions-item label="z-index"> .z-10 .z-100 .-z-10 .-z-100 </el-descriptions-item>
        <el-descriptions-item label="flex">
          .flex .flex-col .flex-col-reverse .flex-row .flex-row-reverse .flex-wrap .flex-nowrap
          <br />
          .flex-1 .flex-auto
          <br />
          .justify-start .justify-end .justify-center
          <br />
          items-start .items-end .items-center
        </el-descriptions-item>
        <el-descriptions-item label="text">
          .text-1(0.25rem) .text-4(1rem) .text-8(2rem) .text-start .text-center .text-end .text-left
          .text-right
          <br />
          .text-black .text-blue .text-red .text-violet
          <br />
          .text-1 .text-2xl .text-3xl
        </el-descriptions-item>
        <el-descriptions-item label="font"> .fw-100 .fw-200 .fw-300 </el-descriptions-item>
        <el-descriptions-item label="cursor">
          -none 、-pointer、-wait、-crosshair 、-text
        </el-descriptions-item>
        <el-descriptions-item label="hover"> hover="" </el-descriptions-item>
      </el-descriptions>
      <el-descriptions title="animate" border class="m-20" :column="1">
        <el-descriptions-item label="animate-bounce">
          -in、-out、-alt、-in-left、-in-right、-in-up、-in-down、
          -out-left、-out-right、-out-up、-out-down
        </el-descriptions-item>
        <el-descriptions-item label="animate-back">
          -in-down、-in-up、-in-left、-in-right
        </el-descriptions-item>
        <el-descriptions-item label="animate-rotate">
          -in、-in-down-left、-in-down-right、-in-up-left、-in-up-right
        </el-descriptions-item>
        <el-descriptions-item label="animate-fade-in">
          -bottom-left、-bottom-right
        </el-descriptions-item>
      </el-descriptions>
    </div>
  </page-wrapper>
</template>
