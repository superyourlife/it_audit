/**
 * 用户管理页的厂商接口。
 *
 * 厂商维护归专用软件漏洞模块，接口走 it-situation，不挂 it-authcenter 前缀。
 */
const moduleName = "it-situation/api/software-vulnerability/vendor";

const VendorApiList = {
  vendorPage: `${moduleName}/page`, // 厂商分页查询
  assignVendor: `${moduleName}/assign`, // 设置人员厂商
};

export default VendorApiList;
