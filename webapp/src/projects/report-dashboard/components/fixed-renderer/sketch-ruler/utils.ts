import { ref, computed } from "vue";
import NP from "number-precision";

const tickWidth = 10; // 最小刻度的实际像素距离
const textToTickMarkOffset = 1; // 文字距刻度线的距离
const textVerticalOffset = 13; // 文字绘制纵向距离

export function drawRuler(
  direction: "left" | "top", // 绘制方向
  canvas: HTMLCanvasElement,
  realScale = 1, // 缩放倍数
  size: number,
  rulerHeight = 18,
) {
  if (!canvas) return;
  const ctx = canvas.getContext("2d") as CanvasRenderingContext2D;
  const realWidth = Math.ceil(size * realScale);
  const step = Math.max(tickWidth / realScale, 1);
  const scaleCount = Math.floor(size / step); // 刻度数量，向下取整

  if (direction == "top") {
    makeItHDCanvas(canvas, realWidth, rulerHeight);
    ctx.clearRect(0, 0, realWidth, rulerHeight);
    ctx.beginPath();
    ctx.strokeStyle = "#D8D8D8";
    ctx.fillStyle = "rgba(0, 0, 0, .6)";
    ctx.font = "8px Arial";
    ctx.lineWidth = 1;

    for (let i = 0; i < scaleCount; i++) {
      const pos = i * tickWidth + 0.5; // 坐标
      const val = (i * step).toFixed(0); // 绘制数值
      // 10的倍数刻度大长度：高度height
      if (i % 10 === 0) {
        ctx.moveTo(pos, 0);
        ctx.lineTo(pos, rulerHeight);
        ctx.fillText(val, pos + textToTickMarkOffset, textVerticalOffset);
      } else if (i % 5 === 0) {
        // 5的倍数刻度中长度：高度height/2
        ctx.moveTo(pos, rulerHeight / 2);
        ctx.lineTo(pos, rulerHeight);
        ctx.fillText(val, pos + textToTickMarkOffset, textVerticalOffset);
      } else {
        // 其他刻度小长度：高度3
        ctx.moveTo(pos, rulerHeight - 3);
        ctx.lineTo(pos, rulerHeight);
      }
    }
  } else if (direction === "left") {
    makeItHDCanvas(canvas, rulerHeight, realWidth);
    ctx.clearRect(0, 0, rulerHeight, realWidth);
    ctx.beginPath();
    ctx.strokeStyle = "#D8D8D8";
    ctx.fillStyle = "rgba(0, 0, 0, .6)";
    ctx.font = "8px Arial";
    ctx.lineWidth = 1;

    for (let i = 0; i < scaleCount; i++) {
      const pos = i * tickWidth + 0.5; // 坐标
      const val = (i * step).toFixed(0); // 绘制数值
      // 10的倍数刻度大长度：高度height
      if (i % 10 === 0) {
        ctx.moveTo(rulerHeight, pos);
        ctx.lineTo(0, pos);
        ctx.fillText(val, textToTickMarkOffset, pos + textVerticalOffset);
      } else if (i % 5 === 0) {
        // 5的倍数刻度中长度：高度height/2
        ctx.moveTo(pos, pos);
        ctx.lineTo(rulerHeight / 2, pos);
        ctx.fillText(val, textToTickMarkOffset, pos + textVerticalOffset);
      } else {
        // 其他刻度小长度：高度3
        ctx.moveTo(rulerHeight, pos);
        ctx.lineTo(rulerHeight - 3, pos);
      }
    }
  }
  ctx.stroke();
}

function makeItHDCanvas(canvas, w, h) {
  const ratio = window.devicePixelRatio || 1;
  canvas.width = w * ratio; // 实际渲染像素
  canvas.height = h * ratio; // 实际渲染像素
  canvas.style.width = `${w}px`; // 控制显示大小
  canvas.style.height = `${h}px`; // 控制显示大小
  const ctx = canvas.getContext("2d");
  ctx.scale(ratio, ratio);
}

// 未缩放尺寸转为缩放尺寸
export function realSizeToScaleSize(size, scale) {
  return Math.ceil(size * scale);
}

// 缩放尺寸转为未缩放尺寸
export function scaleSizeToRealSize(size, scale) {
  return Math.round(size / scale);
}

// 缩放梯度
export function useScale(defaultScale: number) {
  // 缩放梯度0.2-2
  const scaleArr = [
    0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1, 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9, 2,
  ];
  const len = scaleArr.length;
  const defaultScaleIndex = scaleArr.findIndex((x) => x === defaultScale);
  const index = ref(defaultScaleIndex === -1 ? 0 : defaultScaleIndex);
  const scaleLabel = computed(() => {
    return `${NP.times(scaleArr[index.value], 100)}%`;
  });
  return {
    scaleLabel,
    getNextScale() {
      if (index.value >= len - 1) return scaleArr[len - 1];
      return scaleArr[++index.value];
    },
    getPrevScale() {
      if (index.value <= 0) return scaleArr[0];
      return scaleArr[--index.value];
    },
    getScale() {
      return scaleArr[index.value];
    },
  };
}

export function transform(direction: string, dom: HTMLElement, lastE, e, scale = 1) {
  const offsetX = (e.clientX - lastE.clientX) / scale;
  const offsetY = (e.clientY - lastE.clientY) / scale;
  // 初次可能没有dom.style.width
  // domRect.width / scale = dom.clientWidth = parseInt(dom.style.width)
  const { width, height } = dom.getBoundingClientRect();
  const style = {
    width: parseInt(dom.style.width) || width / scale,
    height: parseInt(dom.style.height) || height / scale,
    // kui-image dom 比较奇特，需要获取parentNode
    left: parseInt(dom.style.left || dom.parentNode?.style.left),
    top: parseInt(dom.style.top || dom.parentNode?.style.top),
  };
  const doTransform = (direction) => {
    switch (direction) {
      // 拖拽移动
      case "m":
        style.left += offsetX;
        style.top += offsetY;
        break;
      // 右
      case "e":
        style.width += offsetX;
        break;
      // 左
      case "w":
        style.width -= offsetX;
        style.left += offsetX;
        break;
      // 上
      case "n":
        style.height -= offsetY;
        style.top += offsetY;
        break;
      // 下
      case "s":
        style.height += offsetY;
        break;
    }
  };
  direction.split("").forEach((dir) => doTransform(dir));
  return style;
}
