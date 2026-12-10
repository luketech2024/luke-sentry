import { defineStore } from 'pinia';
import { store } from '/@/store';

interface CurApp {
  appName: string;
  appType: 'front' | 'back' | 'backConfig' | 'k8sMonitor' |'';
  targetKey?: string;
  apiNote?: string;
  appNote?: string;
  tags?: string;
}

export const useCurAppStore = defineStore({
  id: 'app-curApp',
  state: (): CurApp => ({
    // user info
    appName: '',
    appType: '',
    targetKey: '',
    apiNote: '',
    appNote: '',
    tags: '',
  }),
  getters: {
    getAppName(): string | null {
      return this.appName || sessionStorage.getItem('store_appName');
    },
    getAppType(): string | null {
      return this.appType || sessionStorage.getItem('store_appType');
    },
    getTargetKey(): string | null {
      return this.targetKey || sessionStorage.getItem('store_targetKey');
    },
    getApiNote(): string | null {
      return this.apiNote || sessionStorage.getItem('store_apiNote');
    },
    getAppNote(): string | null {
      return this.appNote || sessionStorage.getItem('store_appNote');
    },
    getTags(): string | null {
      return this.tags || sessionStorage.getItem('store_tags');
    },
  },
  actions: {
    setCurApp(curApp: CurApp) {
      this.appName = curApp.appName;
      this.appType = curApp.appType;

      sessionStorage.setItem('store_appName', curApp.appName);
      sessionStorage.setItem('store_appType', curApp.appType);

      if (curApp.targetKey) {
        this.targetKey = curApp.targetKey;
        sessionStorage.setItem('store_targetKey', curApp.targetKey);
      }

      if (curApp.apiNote) {
        this.apiNote = curApp.apiNote;
        sessionStorage.setItem('store_apiNote', curApp.apiNote);
      }

      if (curApp.appNote) {
        this.appNote = curApp.appNote;
        sessionStorage.setItem('store_appNote', curApp.appNote);
      }

      if (curApp.tags) {
        this.tags = curApp.tags;
        sessionStorage.setItem('store_tags', curApp.tags);
      }
    },

    resetCurApp() {
      this.appName = '';
      this.appType = '';
      sessionStorage.removeItem('store_appName');
      sessionStorage.removeItem('store_appType');
      sessionStorage.removeItem('store_targetKey');
      sessionStorage.removeItem('store_apiNote');
      sessionStorage.removeItem('store_tags');
    },
  },
});

// Need to be used outside the setup
export function useCurAppStoreWithOut() {
  return useCurAppStore(store);
}
