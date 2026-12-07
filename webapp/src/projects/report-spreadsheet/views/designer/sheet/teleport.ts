import { Fragment, reactive, Teleport, markRaw } from "vue";

/**
 * 解决univer内部的vue组件，拿不到appContext的问题。
 * 参考x6的vue shape实现
 */

const pageCache = new WeakMap();
// let active = false;
// const items = reactive<{ [key: string]: any }>({});

export function connect(
  id: string | number,
  component: any,
  container: HTMLDivElement,
  props: Record<string, any>,
  reportId: string,
) {
  if (pageCache[reportId].active) {
    const items = pageCache[reportId].items;
    items[id] = markRaw(
      defineComponent({
        render: () => h(Teleport, { to: container } as any, [h(component, props)]),
      }),
    );
  }
}

export function disconnect(id: string | number, reportId) {
  if (pageCache[reportId].active) {
    delete pageCache[reportId].items[id];
  }
}

export function getTeleport(reportId): any {
  pageCache[reportId] = {
    active: true,
    items: reactive<{ [key: string]: any }>({}),
  };

  return defineComponent({
    setup() {
      const items = pageCache[reportId].items;
      return () =>
        h(
          Fragment,
          {},
          Object.keys(items).map((id) => h(items[id])),
        );
    },
  });
}
