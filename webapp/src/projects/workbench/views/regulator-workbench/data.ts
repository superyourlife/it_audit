export const workbenchLinks = {
  indicators: "/audit/views/technology-risk-management/key-metric-detail/index",
  notices: "/warning-notice/regulator/List",
  fill: "/data-fill-management/views/notice-management/index",
};

/** 用户确认的展示清单：只按编码取值，分类、顺序和展示名称以此为准。 */
export const indicatorDefinitions = [
  {
    title: "安全治理",
    metrics: [
      { code: "OV_IT_STAFF_RATIO", label: "IT人员比例" },
      { code: "OV_IT_INVEST_RATIO", label: "信息技术投入占比" },
      { code: "OV_IT_OUTSOURCE_RATIO", label: "信息科技外包人员比例" },
    ],
  },
  {
    title: "关基安全",
    metrics: [
      { code: "OV_CI_SEC_STAFF_RATIO", label: "关基机构网络安全人员比例" },
      { code: "OV_CI_SEC_INVEST_RATIO", label: "关基机构网络安全投入比例" },
      { code: "OV_CI_ASSESSED_ORG_RATIO", label: "通过关基保护评估的机构比例" },
    ],
  },
  {
    title: "运行安全",
    metrics: [
      { code: "OV_SYS_OUTSOURCED_RATIO", label: "外购的重要信息系统比例" },
      { code: "OV_SYS_STRESS_TEST_RATIO", label: "开展过压力测试的重要信息系统比例" },
      { code: "OV_SYS_DR_RATIO", label: "具备同城or异地灾备的重要信息系统比例" },
    ],
  },
  {
    title: "人工智能安全",
    metrics: [
      { code: "1090108_IS_TRUE_SUM_N", label: "涉及交易的人工智能大模型数量" },
      { code: "OV_AI_FILED_RATIO", label: "人工智能模型备案覆盖率" },
      { code: "OV_AI_DOMESTIC_RATIO", label: "人工智能模型国产厂商占比" },
    ],
  },
  {
    title: "网络安全",
    metrics: [
      { code: "AQSJ_SUM", label: "网络安全事件数" },
      { code: "2010104_GTE3_SUM", label: "三级及以上等保系统数量" },
      { code: "OV_DRILL_ORG_RATIO", label: "本年度攻防演练参与机构比例" },
    ],
  },
  {
    title: "数据安全",
    metrics: [
      { code: "OV_CORE_DATA_ORG_COUNT", label: "涉及重要及核心数据机构数量" },
      { code: "OV_DATA_RISK_ASSESSED_ORG_COUNT", label: "通过数据安全风险评估的机构数量" },
      { code: "OV_DATA_EXPORT_ASSESSED_ORG_COUNT", label: "数据出境安全评估机构数量" },
    ],
  },
  {
    title: "供应链安全",
    metrics: [
      { code: "1060109_DISCOUNT_P", label: "行业重要信息系统开发商数量" },
      { code: "OV_DB_GC_RATIO", label: "数据库产品国产化率" },
      { code: "OV_MW_GC_RATIO", label: "中间件产品国产化率" },
      { code: "OV_SERVER_GC_RATIO", label: "服务器国产化率" },
    ],
  },
];

export const indicatorStyles = [
  {
    title: "安全治理",
    color: "#57bc5c",
    background: "linear-gradient(90deg, rgba(87, 188, 92, 0.1) 0%, rgba(87, 188, 92, 0.05) 100%)",
  },
  {
    title: "关基安全",
    color: "#f79749",
    background: "linear-gradient(90deg, rgba(247, 151, 73, 0.1) 0%, rgba(247, 151, 73, 0.05) 100%)",
  },
  {
    title: "网络安全",
    color: "#5bc0eb",
    background: "linear-gradient(90deg, rgba(91, 192, 235, 0.1) 0%, rgba(91, 192, 235, 0.05) 100%)",
  },
  {
    title: "人工智能安全",
    color: "#9f7aea",
    background:
      "linear-gradient(90deg, rgba(159, 122, 234, 0.1) 0%, rgba(159, 122, 234, 0.05) 100%)",
  },
  {
    title: "运行安全",
    color: "#3573f3",
    background: "linear-gradient(90deg, rgba(53, 115, 243, 0.1) 0%, rgba(53, 115, 243, 0.05) 100%)",
  },
  {
    title: "数据安全",
    color: "#f6755c",
    background: "linear-gradient(90deg, rgba(246, 117, 92, 0.1) 0%, rgba(246, 117, 92, 0.05) 100%)",
  },
  {
    title: "供应链安全",
    color: "#26b1b0",
    background: "linear-gradient(90deg, rgba(38, 177, 176, 0.1) 0%, rgba(38, 177, 176, 0.05) 100%)",
  },
];
