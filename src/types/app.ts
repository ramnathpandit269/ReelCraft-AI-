export type LanguageCode = 'hi' | 'en' | 'ur' | 'bn' | 'te';

export type TabId = 'home' | 'create' | 'reels' | 'account';

export type CategoryId =
  | 'business'
  | 'creator'
  | 'reels-vfx'
  | 'nature'
  | 'gadget'
  | 'music'
  | 'coaching';

export interface CategoryMeta {
  id: CategoryId;
  labelKey: string;
}

export type PosterStyle =
  | 'charcoal-ledger'
  | 'terracotta-cut'
  | 'forest-calm'
  | 'slate-grid'
  | 'ochre-vinyl'
  | 'espresso-focus'
  | 'deep-teal'
  | 'warm-brick';

export interface TemplateItem {
  id: string;
  title: Record<LanguageCode, string>;
  subtitle: Record<LanguageCode, string>;
  category: CategoryId;
  durationSec: number;
  slotCount: number;
  audioBpm: number;
  audio_search_keyword: string;
  priceCredits: 0 | 15 | 29 | 69;
  isFreeStarter?: boolean;
  aspectRatio: '9:16';
  isWatermarkFree: boolean;
  isNew?: boolean;
  posterStyle: PosterStyle;
  posterTag: string;
}

export type ReelStatus = 'draft' | 'rendering' | 'ready';

export interface ReelDraft {
  id: string;
  templateId: string;
  title: Record<LanguageCode, string>;
  status: ReelStatus;
  durationSec: number;
  priceCredits: number;
  createdAt: string;
  posterStyle: PosterStyle;
}

export interface UserWallet {
  balanceCredits: number;
  currency: 'INR';
  freeExportsLeft: number;
  totalCreated: number;
  tierLabel: Record<LanguageCode, string>;
}

export interface ApiResult<T> {
  ok: boolean;
  data: T | null;
  error: string | null;
  source?: 'demo' | 'live';
}
