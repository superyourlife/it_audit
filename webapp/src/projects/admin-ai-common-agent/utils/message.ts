/**
 * 处理think标签,有\n渲染不出来
 * @param content
 * @returns
 */
export function processThinkTag(content: string) {
  let result = content.replace(/<think>\n/g, "<think>").replace(/\n<\/think>/g, "</think>");

  if (!isThinkEnd(result)) {
    result = result.replace(/\n\n/g, "\n");
  }

  return result;
}

export function hasThinkTag(content: string) {
  return content.includes("<think>");
}

export function isThinkEnd(content: string) {
  return content.includes("</think>");
}
