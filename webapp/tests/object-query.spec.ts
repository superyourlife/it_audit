import { buildActiveObjectPageQuery } from "../src/projects/audit/views/technology-risk-management/model-management/object-query";

describe("active object page query", () => {
  it("uses the domain, trims keyword, and requests only active objects", () => {
    expect(buildActiveObjectPageQuery("domain-1", "  ABC  ", 0, 0)).toEqual({
      domainId: "domain-1",
      keyword: "ABC",
      pageNum: 1,
      pageSize: 1,
      state: "1",
    });
  });

  it("omits an empty keyword for the first page", () => {
    expect(buildActiveObjectPageQuery("domain-1", " ")).toEqual({
      domainId: "domain-1",
      keyword: undefined,
      pageNum: 1,
      pageSize: 50,
      state: "1",
    });
  });
});
