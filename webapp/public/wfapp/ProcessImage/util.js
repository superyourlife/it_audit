//创建子元素
//参数说明：元素类型，父节点，元素属性，是否是svg节点
export function createElement(type, parentNode, attr = {}, isSvg = false) {
  let element = null;
  if (isSvg) {
    element = document.createElementNS('http://www.w3.org/2000/svg', type);
  } else {
    element = document.createElement(type);
  }

  //设置属性
  for (const key of Object.keys(attr)) {
    element.setAttribute(key, attr[key]);
  }

  parentNode.appendChild(element);
  return element;
}

//去掉区域热点数据中的重复数据
export function filterSameData(arr) {
  let obj = {};
  for (const item of arr) {
    obj[item.flowNodeId] = item;
  }
  return obj;
}
