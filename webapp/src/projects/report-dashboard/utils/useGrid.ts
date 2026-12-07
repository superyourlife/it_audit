/**
 * 网格布局工具函数
 *
 * 用于计算和管理响应式网格布局，支持自适应卡片大小、滚动条处理等功能
 *
 * @example
 * ```typescript
 * import { useGrid } from '@/projects/report-dashboard/utils/useGrid';
 *
 * // 在组件中使用
 * const { containerStyle, gridStyle, cardStyle } = useGrid(
 *   props, // 包含 width, height, config 的 props
 *   computed(() => data.value.rows?.length || 0) // 数据项数量
 * );
 *
 * // 在模板中应用样式
 * // 容器: style={containerStyle.value}
 * // 网格: style={gridStyle.value}
 * // 卡片: style={cardStyle.value}
 * ```
 *
 * @param props 组件属性，需包含：
 *   - width: 容器宽度
 *   - height: 容器高度
 *   - config: 配置对象
 *     - colNum?: 列数，默认 3
 *     - minHeight?: 最小卡片高度，默认 120px
 *     - gap?: 卡片间隙，默认 12px
 *     - divider?: 分割线类型，'border' 时间隙为 0
 * @param dataCount 数据项数量的响应式引用
 * @returns 返回布局相关的样式和配置
 */
import { computed } from "vue";
import { processBackground } from "./setterPropsProcess";

export function useGrid(props, dataCount: ComputedRef<number>) {
  // 布局算法计算
  const layoutConfig = computed(() => {
    const baseCardHeight = props.config.minHeight || 120; // 默认120px
    const colNum = props.config.colNum || 3; // 默认3列
    const gap = props.config.divider === "border" ? 0 : (props.config.gap ?? 12); // 卡片间隙12px

    // 计算理想的网格宽度：列数 * 卡片宽度 + (列数-1) * 间隙
    const minCardWidth = 100; // 最小卡片宽度

    // 计算实际卡片宽度
    const cardWidth = Math.max(minCardWidth, (props.width - (colNum - 1) * gap) / colNum);

    // 计算实际网格宽度
    const actualGridWidth = colNum * cardWidth + (colNum - 1) * gap;

    // 计算网格行数
    const totalItems = dataCount.value || 0;
    const rowNum = Math.ceil(totalItems / colNum);

    // 计算基础网格高度
    const baseGridHeight = rowNum * baseCardHeight + (rowNum - 1) * gap;

    // 判断是否需要纵向滚动
    const needsVerticalScroll = baseGridHeight > props.height;

    // 计算最终卡片高度：如果没有纵向滚动条，将剩余空间分配给卡片
    let finalCardHeight = baseCardHeight;
    if (!needsVerticalScroll && rowNum > 0) {
      // 计算可用于卡片的总高度（减去间隙）
      const availableHeightForCards = props.height - (rowNum - 1) * gap;
      finalCardHeight = Math.max(baseCardHeight, availableHeightForCards / rowNum);
    }

    // 重新计算实际网格高度
    const actualGridHeight = rowNum * finalCardHeight + (rowNum - 1) * gap;

    return {
      cardWidth,
      minHeight: finalCardHeight,
      colNum,
      gap,
      actualGridWidth,
      actualGridHeight,
      needsHorizontalScroll: actualGridWidth > props.width,
      needsVerticalScroll,
    };
  });

  // 容器样式
  const containerStyle = computed(() => ({
    width: `${props.width}px`,
    height: `${props.height}px`,
    overflowX: layoutConfig.value.needsHorizontalScroll ? "auto" : "hidden",
    overflowY: layoutConfig.value.needsVerticalScroll ? "auto" : "hidden",
  }));

  // 网格样式
  const gridStyle = computed(() => ({
    display: "grid",
    gridTemplateColumns: `repeat(${layoutConfig.value.colNum}, ${layoutConfig.value.cardWidth}px)`,
    gap: `${layoutConfig.value.gap}px`,
    width: `${layoutConfig.value.actualGridWidth}px`,
    minWidth: `${layoutConfig.value.actualGridWidth}px`,
  }));

  // 获取卡片样式函数（支持border和background处理）
  const getCardStyle = (index: number, colors = []) => {
    const colNum = layoutConfig.value.colNum;
    const totalItems = dataCount.value;
    const isLastInRow = (index + 1) % colNum === 0;
    const isLastRow = index >= totalItems - (totalItems % colNum || colNum);

    const o: any = {
      height: `${layoutConfig.value.minHeight}px`,
    };

    if (props.config.divider === "none" || props.config.divider === "border") {
      o.backgroundColor = "unset";
    }

    if (props.config.divider === "border") {
      o.borderRadius = "0";
      // 添加边框处理
      if (!isLastInRow) {
        o.borderRight = "1px solid var(--bi-border-color)";
      }
      if (!isLastRow) {
        o.borderBottom = "1px solid var(--bi-border-color)";
      }
    }

    if (props.config.divider === "background") {
      let colorIndex = index;
      if (index >= colors.length) {
        colorIndex = index % colors.length;
      }
      o.backgroundColor = colors?.[colorIndex];
      Object.assign(o, processBackground(props.config.bg, index));
    }

    return o;
  };

  return {
    layoutConfig,
    containerStyle,
    gridStyle,
    getCardStyle,
  };
}
