export default function useSupportLine(scaleRef, layout, deviation = 2.5) {
  // 获取对齐线坐标
  const getReferLinePos = (
    id,
    rect?: { width: number; height: number; left: number; top: number },
  ) => {
    let width, height, left, top;
    if (!rect) {
      const dom = document.getElementById(id);
      if (!dom) {
        return null;
      }
      width = parseInt(dom.style.width);
      height = parseInt(dom.style.height);
      left = parseInt(dom.style.left);
      top = parseInt(dom.style.top);
    } else {
      width = rect.width;
      height = rect.height;
      left = rect.left;
      top = rect.top;
    }
    return {
      l: left, // 左侧对齐线
      r: left + width, // 右侧对齐线
      t: top, // 顶部对齐线
      b: top + height, // 底部对齐线
      tc: top + height / 2, // 水平居中线
      lc: left + width / 2, // 垂直居中线
    };
  };

  // 比对：返回绘制坐标，一个rect最多绘制12根辅助线
  const compare = (rect, selfId) => {
    const ids = layout.value.map((i) => i.i);
    const sourcePos = getReferLinePos(selfId, rect)!;
    const hDirs = ["t", "tc", "b"];
    const vDirs = ["l", "lc", "r"];
    const leftPos: Record<string, any> = {};
    const rightPos: Record<string, any> = {};
    const bottomPos: Record<string, any> = {};
    const topPos: Record<string, any> = {};
    for (const id of ids) {
      if (selfId === id) continue;
      const targetPos: any = getReferLinePos(id);
      // 横向辅助线: 判断绘制左侧还是右侧
      const targetAtRight = targetPos.l > sourcePos.r; // 目标节点完全在当前节点右侧
      const targetAtLeft = targetPos.r < sourcePos.l; // 目标节点完全在当前节点左侧
      const isCloseToRight =
        Math.abs(targetPos.r - sourcePos.r) < Math.abs(targetPos.l - sourcePos.l); // 内部距离右侧更近
      const drawRight = targetAtRight || (!targetAtLeft && isCloseToRight);
      for (let i = 0; i < hDirs.length; i++) {
        for (let j = 0; j < hDirs.length; j++) {
          if (Math.abs(sourcePos[hDirs[i]] - targetPos[hDirs[j]]) <= deviation) {
            const y = targetPos[hDirs[j]];
            if (drawRight) {
              const width = targetAtRight
                ? Math.abs(targetPos.l - sourcePos.r)
                : Math.abs(targetPos.r - sourcePos.r);
              const left = targetAtRight ? sourcePos.r : Math.min(sourcePos.r, targetPos.r);
              if (!rightPos[hDirs[i]] || width < rightPos[hDirs[i]].width) {
                rightPos[hDirs[i]] = {
                  left: left,
                  top: y,
                  width: width,
                };
              }
            } else {
              const width = targetAtLeft
                ? Math.abs(sourcePos.l - targetPos.r)
                : Math.abs(sourcePos.l - targetPos.l);
              const left = targetAtLeft ? targetPos.r : Math.min(targetPos.l, sourcePos.l);
              if (!leftPos[hDirs[i]] || width < leftPos[hDirs[i]].width) {
                leftPos[hDirs[i]] = {
                  left: left,
                  top: y,
                  width: width,
                };
              }
            }
          }
        }
      }
      // 纵向辅助线
      const targetAtTop = targetPos.b < sourcePos.t; // 目标节点完全在当前节点上方
      const targetAtBottom = targetPos.t > sourcePos.b; // 目标节点完全在当前节点上方
      const isCloseToTop =
        Math.abs(targetPos.t - sourcePos.t) < Math.abs(targetPos.b - sourcePos.b); // 内部距离上方更近
      const drawTop = targetAtTop || (!targetAtBottom && isCloseToTop);
      for (let i = 0; i < vDirs.length; i++) {
        for (let j = 0; j < vDirs.length; j++) {
          if (Math.abs(sourcePos[vDirs[i]] - targetPos[vDirs[j]]) <= deviation) {
            const x = targetPos[vDirs[j]];
            if (drawTop) {
              const height = targetAtTop
                ? Math.abs(targetPos.b - sourcePos.t)
                : Math.abs(targetPos.t - sourcePos.t);
              const top = targetAtTop ? targetPos.b : Math.min(targetPos.t, sourcePos.t);
              if (!topPos[vDirs[i]] || height < topPos[vDirs[i]].height) {
                topPos[vDirs[i]] = {
                  top: top,
                  left: x,
                  height: height,
                };
              }
            } else {
              const height = targetAtBottom
                ? Math.abs(sourcePos.b - targetPos.t)
                : Math.abs(targetPos.b - sourcePos.b);
              const top = targetAtBottom ? sourcePos.b : Math.min(targetPos.b, sourcePos.b);
              if (!bottomPos[vDirs[i]] || height < bottomPos[vDirs[i]].height) {
                bottomPos[vDirs[i]] = {
                  top: top,
                  left: x,
                  height: height,
                };
              }
            }
          }
        }
      }
    }
    return [
      ...Object.values(leftPos),
      ...Object.values(rightPos),
      ...Object.values(bottomPos),
      ...Object.values(topPos),
    ];
  };
  // 辅助线吸附
  const attach = ({ left, top, width, height }, leftLines, topLines, deviation = 20) => {
    // 实际吸附误差受缩放比例影响，例如缩放20%时，误差调整到50px
    const realDeviation = deviation / scaleRef.value;
    let newTop = top;
    for (const targetY of leftLines) {
      const diffTop = Math.abs(top - targetY);
      const diffBottom = Math.abs(top + height - targetY);
      if (diffTop <= realDeviation) {
        newTop = targetY;
      }
      if (diffBottom <= realDeviation && diffBottom < diffTop) {
        newTop = targetY - height;
      }
    }
    let newLeft = left;
    for (const targetX of topLines) {
      const diffLeft = Math.abs(left - targetX);
      const diffRight = Math.abs(left + width - targetX);
      if (diffLeft <= realDeviation) {
        newLeft = targetX;
      }
      if (diffRight <= realDeviation && diffRight < diffLeft) {
        newLeft = targetX - width;
      }
    }
    return {
      top: newTop,
      left: newLeft,
      width,
      height,
    };
  };

  return {
    compare,
    attach,
  };
}
