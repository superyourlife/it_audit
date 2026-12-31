<template>
  <div class="rich-editor">
    <!-- 按下按钮时不移走焦点，否则会丢失选中的文字 -->
    <div class="tools" role="toolbar" aria-label="正文格式">
      <button
        v-for="tool in tools"
        :key="tool.title"
        type="button"
        :title="tool.title"
        :aria-label="tool.title"
        :style="tool.style"
        @mousedown.prevent
        @click="run(tool.command, tool.value)"
        >{{ tool.text }}</button
      >
      <select
        v-for="select in selects"
        :key="select.title"
        :title="select.title"
        :aria-label="select.title"
        value=""
        @mousedown="remember"
        @change="choose(select.command, $event)"
      >
        <option value="" disabled>{{ select.title }}</option>
        <option v-for="[label, value] in select.options" :key="value" :value="value">{{
          label
        }}</option>
      </select>
    </div>
    <div
      ref="editor"
      class="body rich-text"
      contenteditable="true"
      role="textbox"
      aria-multiline="true"
      aria-label="通报正文"
      :data-placeholder="empty ? placeholder : undefined"
      @input="sync"
      @blur="remember"
      @paste="paste"
    ></div>
  </div>
</template>

<script lang="ts" setup>
  import { onMounted, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  const props = withDefaults(defineProps<{ modelValue: string; placeholder?: string }>(), {
    placeholder: "请输入通报正文",
  });
  const emit = defineEmits<{ (event: "update:modelValue", value: string): void }>();

  interface Tool {
    title: string;
    text: string;
    command: string;
    value?: string;
    style?: string;
  }

  const tools: Tool[] = [
    { title: "加粗", text: "B", command: "bold", style: "font-weight: 700" },
    { title: "斜体", text: "I", command: "italic", style: "font-style: italic" },
    { title: "下划线", text: "U", command: "underline", style: "text-decoration: underline" },
    {
      title: "删除线",
      text: "S",
      command: "strikeThrough",
      style: "text-decoration: line-through",
    },
    { title: "一级标题", text: "H1", command: "formatBlock", value: "h1" },
    { title: "二级标题", text: "H2", command: "formatBlock", value: "h2" },
    { title: "普通段落", text: "正文", command: "formatBlock", value: "p" },
    { title: "引用", text: "引用", command: "formatBlock", value: "blockquote" },
    { title: "编号列表", text: "1. 列表", command: "insertOrderedList" },
    { title: "项目列表", text: "• 列表", command: "insertUnorderedList" },
    { title: "下标", text: "x₂", command: "subscript" },
    { title: "上标", text: "x²", command: "superscript" },
    { title: "减少缩进", text: "⇤", command: "outdent" },
    { title: "增加缩进", text: "⇥", command: "indent" },
    { title: "清除格式", text: "清除格式", command: "removeFormat" },
  ];
  const selects: { title: string; command: string; options: [string, string][] }[] = [
    {
      title: "字号",
      command: "fontSize",
      options: [
        ["小号", "2"],
        ["正常", "3"],
        ["大号", "4"],
        ["特大", "5"],
      ],
    },
    {
      title: "字体",
      command: "fontName",
      options: [
        ["微软雅黑", "Microsoft YaHei"],
        ["宋体", "SimSun"],
        ["黑体", "SimHei"],
        ["仿宋", "FangSong"],
        ["楷体", "KaiTi"],
      ],
    },
    {
      title: "字色",
      command: "foreColor",
      options: [
        ["黑色", "#303133"],
        ["蓝色", "#174ea6"],
        ["红色", "#c5221f"],
        ["绿色", "#137333"],
        ["紫色", "#674ea7"],
      ],
    },
    {
      title: "底色",
      command: "hiliteColor",
      options: [
        ["无底色", "transparent"],
        ["浅黄", "#fce8b2"],
        ["浅蓝", "#d2e3fc"],
        ["浅绿", "#ceead6"],
        ["浅红", "#fce8e6"],
      ],
    },
    {
      title: "对齐",
      command: "align",
      options: [
        ["左对齐", "justifyLeft"],
        ["居中", "justifyCenter"],
        ["右对齐", "justifyRight"],
        ["两端对齐", "justifyFull"],
      ],
    },
  ];

  const MAX_IMAGE = 1024 * 1024;
  const editor = ref<HTMLElement>();
  const empty = ref(true);
  let emitted: string | undefined;
  let saved: Range | undefined;

  const isEmpty = (el: HTMLElement) =>
    !el.textContent?.trim() && !el.querySelector("img, table, li");

  function sync() {
    const el = editor.value!;
    empty.value = isEmpty(el);
    emitted = empty.value ? "" : el.innerHTML;
    emit("update:modelValue", emitted);
  }

  function selectionInside() {
    const selection = window.getSelection();
    if (!selection?.rangeCount) return undefined;
    const range = selection.getRangeAt(0);
    return editor.value?.contains(range.commonAncestorContainer) ? range : undefined;
  }

  /** 下拉框会抢走焦点，先记下选区，选完后恢复。 */
  function remember() {
    saved = selectionInside()?.cloneRange() ?? saved;
  }

  function run(command: string, value?: string) {
    const el = editor.value!;
    if (!selectionInside()) {
      el.focus();
      if (saved) {
        const selection = window.getSelection()!;
        selection.removeAllRanges();
        selection.addRange(saved);
      }
    }
    document.execCommand("styleWithCSS", false, "true");
    if (command === "indent" || command === "outdent") indent(command);
    else document.execCommand(command, false, value);
    remember();
    sync();
  }

  /** 浏览器自带的缩进会生成引用块，这里改为调整段落左边距；列表仍用自带的层级缩进。 */
  function indent(command: string) {
    const start = selectionInside()?.startContainer;
    const element = start instanceof Element ? start : start?.parentElement;
    if (element?.closest("li") && editor.value!.contains(element.closest("li"))) {
      document.execCommand(command);
      return;
    }
    if (start === editor.value || start?.parentNode === editor.value) {
      document.execCommand("formatBlock", false, "p");
    }
    const range = selectionInside();
    if (!range) return;
    for (const block of Array.from(editor.value!.children) as HTMLElement[]) {
      if (!range.intersectsNode(block)) continue;
      const next = (parseFloat(block.style.marginLeft) || 0) + (command === "indent" ? 2 : -2);
      block.style.marginLeft = next > 0 ? `${Math.min(next, 20)}em` : "";
    }
  }

  function choose(command: string, event: Event) {
    const select = event.target as HTMLSelectElement;
    const value = select.value;
    select.value = "";
    if (command === "align") run(value);
    else run(command, value);
  }

  function paste(event: ClipboardEvent) {
    const image = Array.from(event.clipboardData?.files || []).find((f) =>
      /^image\/(png|jpe?g|gif|webp)$/.test(f.type),
    );
    // 从 Word、网页复制时剪贴板里同时有文字，按文字粘贴
    if (!image || event.clipboardData?.getData("text/html")) return;
    event.preventDefault();
    if (image.size > MAX_IMAGE) {
      ElMessage.warning("正文里的图片不能超过 1MB，请改用附件上传");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => run("insertImage", String(reader.result));
    reader.readAsDataURL(image);
  }

  function show(value: string) {
    const el = editor.value;
    if (!el || value === emitted) return;
    emitted = value;
    el.innerHTML = value || "";
    empty.value = isEmpty(el);
  }

  watch(
    () => props.modelValue,
    (value) => show(value || ""),
  );
  onMounted(() => {
    document.execCommand("defaultParagraphSeparator", false, "p");
    show(props.modelValue || "");
  });
</script>

<style lang="scss" scoped>
  @import "../styles/rich-text.scss";

  .rich-editor {
    border: 1px solid #dcdfe6;
    border-radius: 4px;

    &:focus-within {
      border-color: #3573f3;
    }
  }

  .tools {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
    padding: 6px 8px;
    border-bottom: 1px solid #e4e9f2;
    background: #fafbfd;

    button,
    select {
      min-width: 28px;
      height: 28px;
      padding: 0 6px;
      border: 1px solid transparent;
      border-radius: 3px;
      background: transparent;
      color: #303133;
      font-size: 13px;
      cursor: pointer;

      &:hover {
        border-color: #c9d5ea;
        background: #fff;
      }
    }
  }

  .body {
    min-height: 280px;
    max-height: 600px;
    padding: 12px 16px;
    overflow: auto;
    outline: none;

    &[data-placeholder]::before {
      float: left;
      height: 0;
      color: #a8abb2;
      content: attr(data-placeholder);
      pointer-events: none;
    }
  }
</style>
