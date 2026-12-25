import { create } from 'zustand';

export type WorkspaceId = 'wms' | 'studio' | 'admin' | 'portal';

interface AppState {
  activeWorkspace: WorkspaceId;
  activeOwnerAccount: string;
  setWorkspace: (ws: WorkspaceId) => void;
  setOwnerAccount: (owner: string) => void;
}

export const useAppStore = create<AppState>((set) => ({
  activeWorkspace: 'wms',
  activeOwnerAccount: 'All Authorized Owners',
  setWorkspace: (activeWorkspace) => set({ activeWorkspace }),
  setOwnerAccount: (activeOwnerAccount) => set({ activeOwnerAccount }),
}));
