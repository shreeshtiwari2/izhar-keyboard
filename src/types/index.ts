export interface Sticker {
  id: string;
  packId: string;
  fileName: string;
  localPath?: string;
  keywords: string[];
}

export interface StickerPack {
  id: string;
  name: string;
  description: string;
  thumbnailUrl?: string;
  stickers: Sticker[];
  isPremium: boolean;
  price?: number;
}

export interface KeyboardState {
  isActive: boolean;
  currentApp?: string;
}
