import { buildMetricTree, flattenMetricTree } from '../src/projects/audit/views/technology-risk-management/model-management/metric-tree';

describe('model metric tree', () => {
  it('hides empty categories and keeps categories with descendant metrics', () => {
    const tree = buildMetricTree(
      [
        { id: 'root', typeName: '根类' },
        { id: 'empty', parentId: 'root', typeName: '空类' },
        { id: 'used', parentId: 'root', typeName: '有指标类' },
        { id: 'nested', parentId: 'used', typeName: '子类' },
      ],
      [{ metricId: 'M1', metricName: '指标一', metricCode: 'M1', typeId: 'nested', metricUsage: 1, rules: [] } as any],
    );

    expect(flattenMetricTree(tree)).toHaveLength(1);
    expect(tree[0].children.map((node) => node.label)).toEqual(['有指标类']);
    expect(tree[0].children[0].children[0].label).toBe('子类');
  });
});
