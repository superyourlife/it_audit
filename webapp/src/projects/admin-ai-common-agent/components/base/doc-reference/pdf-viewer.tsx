import { defineComponent } from "vue";
import { GlobalWorkerOptions, getDocument } from "pdfjs-dist";
import { EventBus, PDFFindController, PDFLinkService, PDFViewer } from "pdfjs-dist/web/pdf_viewer";
import "pdfjs-dist/web/pdf_viewer.css";
import PDF from "@/projects/admin-ai-common-agent/images/pdf.svg";
import BigNumber from "bignumber.js";
import {
  CaretLeft,
  CaretRight,
  ZoomOut,
  ZoomIn,
} from "@element-plus/icons-vue";
import "./pdf-viewer.scss";

export default defineComponent({
  name: "PdfViewer",
  props: ["config"],
  setup(props) {
    const cmaps = new URL("/cmaps", import.meta.url).href;
    const pdfContainerRef = ref();
    const pdfViewerViewerRef = ref();
    const pdfUrl = ref();
    const defaultCurrentPageNo = 1;
    const pageNumInputRef = ref();
    const cMapUrl = `${cmaps}/`;
    const scale = ref("page-fit");
    const currentPageNo = ref(1);
    const pdfPageViewer = ref();
    const pdfDocument = ref();
    const pdfLinkService = ref();
    const pageCount = ref(0);
    const isInitial = ref(true);
    const showSpin = ref(false);
    const filename = ref("");

    const scaleOptions = [
      { label: "自动缩放", value: "auto" },
      { label: "适合页面", value: "page-fit" },
      { label: "适合页宽", value: "page-width" },
      { label: "50%", value: "50%" },
      { label: "75%", value: "75%" },
      { label: "100%", value: "100%" },
      { label: "125%", value: "125%" },
      { label: "150%", value: "150%" },
      { label: "200%", value: "200%" },
      { label: "300%", value: "300%" },
    ];

    onMounted(async () => {
      // eslint-disable-next-line @typescript-eslint/ban-ts-comment
      const pdfjsWorker = await import("pdfjs-dist/build/pdf.worker.entry");
      GlobalWorkerOptions.workerSrc = pdfjsWorker;
      // 第一次渲染，由于pdfjsWorker需要动态加载，所以第一次只能等pdfjsWorker加载完毕后才能执行
      nextTick(() => {
        onAfterEnter();
      });
    });

    // 监听config变化，重新渲染pdf
    watch(
      () => props.config,
      () => {
        nextTick(() => {
          onAfterEnter();
        });
      },
      { deep: true },
    );

    function init() {
      const linkService = new PDFLinkService();
      const eventBus = new EventBus();
      const findController = new PDFFindController({
        linkService,
        eventBus,
      });

      const viewer = new PDFViewer({
        container: pdfContainerRef.value,
        linkService,
        findController,
        eventBus,
        textLayerMode: 1,
        useOnlyCssZoom: false,
      });
      eventBus.on("pagechanging", ({ pageNumber }: any) => {
        currentPageNo.value = pageNumber;
      });
      eventBus.on("pagerendered", (data: any) => {
        if (!toRaw(pdfPageViewer.value).currentScaleValue) updateCurrentScaleValue("page-fit");
        setTimeout(() => {
          const ctx = data.source.canvas.getContext("2d");
          ctx.fillStyle = "rgba(255, 255, 0, 0.4)";
          const rects = props.config?.rects?.[data.pageNumber];
          const validValue = Number.isNaN(parseFloat(scale.value))
            ? parseFloat(toRaw(pdfPageViewer.value).currentScale).toFixed(2) * 100
            : parseFloat(scale.value);

          const xRatio = (793 / 595.32) * window.devicePixelRatio * (validValue / 100);
          const yRatio = (1122 / 841.92) * window.devicePixelRatio * (validValue / 100);
          if (rects && rects.length > 0) {
            rects.forEach((item: any) => {
              const [x0, y0, x1, y1] = item;
              ctx.fillRect(
                x0 * xRatio,
                (y0 - 8) * yRatio,
                (x1 - x0) * xRatio,
                (y1 - y0 + 12) * yRatio,
              );
            });
          }

          if (isInitial.value) {
            const pageNums = Object.keys(props.config.rects ?? []);
            isInitial.value = false;
            if (pageNums && pageNums.length) {
              jumpPage(+pageNums[0]);
              nextTick(() => {
                const y0s = props.config?.rects?.[pageNums[0]].map((item: any) => item[1]);
                const min = Math.min(...(y0s ?? []));
                pdfContainerRef.value.scrollTo({
                  top:
                    pdfContainerRef.value.scrollTop +
                    ((min * (1122 / 841.92)) / window.devicePixelRatio) * (validValue / 100),
                  behavior: "smooth",
                });
              });
            } else {
              jumpPage(1);
            }
            showSpin.value = false;
          }
        }, 100);
      });
      linkService.setViewer(viewer);

      pdfPageViewer.value = viewer;
      pdfLinkService.value = linkService;
    }

    async function load() {
      const { sourceId } = props.config;
      isInitial.value = true;

      pdfUrl.value = URL.createObjectURL(props.config.blob);
      const viewer = toRaw(pdfPageViewer.value);
      const linkService = toRaw(pdfLinkService.value);
      const loadingTask = getDocument({
        url: pdfUrl.value,
        cMapUrl,
        cMapPacked: true,
      });
      loadingTask.promise.then((pdf: any) => {
        if (!pdf) return;
        pdfDocument.value = pdf;
        pageCount.value = pdf.numPages;
        viewer.setDocument(pdf);

        linkService.setDocument(pdf);
      });
    }

    function onAfterEnter() {
      init();
      load();
    }

    const handleChangePageNo = (e: FocusEvent) => {
      let newPageNo = parseInt((e.target as HTMLInputElement)?.value);
      if (isNaN(newPageNo)) {
        currentPageNo.value = defaultCurrentPageNo;
        return;
      }
      if (newPageNo < 1) newPageNo = 1;
      if (newPageNo > pageCount.value) newPageNo = pageCount.value;
      currentPageNo.value = newPageNo;
      jumpPage(newPageNo);
    };

    function prev() {
      if (currentPageNo.value < 2) return;
      currentPageNo.value = currentPageNo.value - 1;
      toRaw(pdfPageViewer.value).currentPageNumber = currentPageNo.value;
    }

    function next() {
      if (currentPageNo.value >= pageCount.value) return;
      currentPageNo.value = currentPageNo.value + 1;
      toRaw(pdfPageViewer.value).currentPageNumber = currentPageNo.value;
    }

    function jumpPage(val: number) {
      currentPageNo.value = val;
      toRaw(pdfPageViewer.value).currentPageNumber = val;
    }

    // 放大
    function handleZoomIn() {
      // const sca = scale.value + 10
      // scale.value = sca < 300 ? sca : 300
      // toRaw(pdfPageViewer.value).currentScaleValue = scale.value / 100
      const validValue = Number.isNaN(parseFloat(scale.value))
        ? parseFloat(toRaw(pdfPageViewer.value).currentScale).toFixed(2) * 100
        : parseFloat(scale.value);
      let value = new BigNumber(validValue / 100);
      const sca = value.plus(0.1);
      value = sca.toNumber() < 3 ? sca : new BigNumber(3);
      scale.value = `${value.multipliedBy(100).toNumber()}%`;
      toRaw(pdfPageViewer.value).currentScaleValue = value.toNumber();
    }

    // 缩小
    function handleZoomOut() {
      // const sca = scale.value - 10
      // scale.value = sca > 10 ? sca : 10
      // toRaw(pdfPageViewer.value).currentScaleValue = scale.value / 100
      const validValue = Number.isNaN(parseFloat(scale.value))
        ? parseFloat(toRaw(pdfPageViewer.value).currentScale).toFixed(2) * 100
        : parseFloat(scale.value);
      let value = new BigNumber(validValue / 100);
      const sca = value.minus(0.1);
      value = sca.toNumber() > 0.1 ? sca : new BigNumber(0.1);
      scale.value = `${value.multipliedBy(100).toNumber()}%`;
      toRaw(pdfPageViewer.value).currentScaleValue = value.toNumber();
    }

    function updateCurrentScaleValue(val: string) {
      if (Number.isNaN(parseFloat(val))) {
        scale.value = val;
        toRaw(pdfPageViewer.value).currentScaleValue = val;
      } else {
        const value = new BigNumber(parseFloat(val) / 100);
        scale.value = `${value.multipliedBy(100).toNumber()}%`;
        toRaw(pdfPageViewer.value).currentScaleValue = value.toNumber();
      }
    }

    function handleKeydown(event: KeyboardEvent) {
      if (event.code === "Enter") pageNumInputRef.value.blur();
    }

    onBeforeUnmount(() => {
      window.URL.revokeObjectURL(pdfUrl.value);
    });
    return () => {
      return (
        <div class="pdf-viewer w-full h-full relative">
          <div class="pdf-viewer-control z-[2] px-[4px] !h-[50px]">
            <div class="left flex flex-1 items-center mr-[40px]">
              {props.config.filename && (
                <>
                  <img src={PDF} alt="pdf" />
                  <div class="break-all font-bold text-[16px]">{props.config.filename}</div>
                </>
              )}
            </div>
            <div class="right">
              <el-icon size={20} class="cursor-pointer" onClick={prev}>
                <CaretLeft />
              </el-icon>
              <div class="page-no mr-4 ml-4">
                <el-input
                  ref="pageNumInputRef"
                  value={currentPageNo.value}
                  onKeyDown={handleKeydown}
                  onBlur={handleChangePageNo}
                />
                <span class="split">/</span>
                <span>{pageCount.value}</span>
              </div>
              <el-icon size={20} class="cursor-pointer" onClick={next}>
                <CaretRight />
              </el-icon>
              <span class="vertical-split" />
              <el-icon size={20} class="cursor-pointer" onClick={handleZoomOut}>
                <ZoomOut />
              </el-icon>
              <el-select
                v-model={scale.value}
                class="mx-1 !w-[100px] scale-select ml-1"
                size="small"
                onChange={updateCurrentScaleValue}
              >
                {scaleOptions.map((item) => (
                  <el-option key={item.value} label={item.label} value={item.value} />
                ))}
              </el-select>
              <el-icon size={20} class="ml-1 cursor-pointer" onClick={handleZoomIn}>
                <ZoomIn />
              </el-icon>
            </div>
          </div>
          <div ref={pdfContainerRef} class="pdf-viewer-container">
            <div
              ref={pdfViewerViewerRef}
              class="pdf-viewer-viewer"
              style="grid-template-columns: 1fr"
            />
          </div>
        </div>
      );
    };
  },
});
