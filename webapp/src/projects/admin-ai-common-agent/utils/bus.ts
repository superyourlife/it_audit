import mitt from "mitt";

const busRegistry = new Map<string, any>();

export function registerBus(id: string) {
  if (busRegistry.has(id)) {
    return busRegistry.get(id)!;
  }
  const bus = mitt();
  busRegistry.set(id, bus);
  return bus;
}

export function getBus(id: string) {
  return busRegistry.get(id)!;
}

const globalBus = registerBus("global");

export { globalBus };
