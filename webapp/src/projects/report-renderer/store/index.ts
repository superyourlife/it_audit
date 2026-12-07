import { createPinia } from "pinia";
import { createPersistedState } from "pinia-plugin-persistedstate";
import type { App } from "vue";

const store = createPinia();

export async function setupStore(app: App<Element>) {
  store.use(
    createPersistedState({
      storage: sessionStorage,
    }),
  );
  app.use(store);
}

export { store };
export * from "./modules/index";
