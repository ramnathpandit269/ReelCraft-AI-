import {
  DEMO_CATEGORIES,
  DEMO_REELS,
  DEMO_TEMPLATES,
  DEMO_WALLET,
} from '../data/demo';
import type {
  ApiResult,
  CategoryId,
  CategoryMeta,
  ReelDraft,
  TemplateItem,
  UserWallet,
} from '../types/app';

export type GatewayMode = 'demo' | 'live';

/**
 * Single backend proxy adapter.
 * Keep API keys, R2 secrets, and service_role keys strictly on the backend worker.
 */
export const GATEWAY_MODE: GatewayMode = 'demo';

export const BACKEND_GATEWAY_URL =
  'https://api.reelcraft.example/v1';

const DEMO_LATENCY_MS = 180;

function wait(ms: number): Promise<void> {
  return new Promise((resolve) => {
    window.setTimeout(resolve, ms);
  });
}

async function liveRequest<T>(
  path: string,
  init?: RequestInit
): Promise<ApiResult<T>> {
  try {
    const response = await fetch(`${BACKEND_GATEWAY_URL}${path}`, {
      ...init,
      headers: {
        'Content-Type': 'application/json',
        ...(init?.headers ?? {}),
      },
    });
    if (!response.ok) {
      return {
        ok: false,
        data: null,
        error: `Request failed (${response.status})`,
        source: 'live',
      };
    }
    const payload = (await response.json()) as T;
    return { ok: true, data: payload, error: null, source: 'live' };
  } catch (err) {
    const message = err instanceof Error ? err.message : 'Network error';
    return { ok: false, data: null, error: message, source: 'live' };
  }
}

export const apiGateway = {
  mode: GATEWAY_MODE,

  async getCategories(): Promise<ApiResult<CategoryMeta[]>> {
    if (GATEWAY_MODE === 'live') {
      return liveRequest<CategoryMeta[]>('/categories');
    }
    await wait(DEMO_LATENCY_MS);
    return { ok: true, data: DEMO_CATEGORIES, error: null, source: 'demo' };
  },

  async getTemplates(
    category?: CategoryId
  ): Promise<ApiResult<TemplateItem[]>> {
    if (GATEWAY_MODE === 'live') {
      const query = category ? `?category=${encodeURIComponent(category)}` : '';
      return liveRequest<TemplateItem[]>(`/templates${query}`);
    }
    await wait(DEMO_LATENCY_MS);
    const items = category
      ? DEMO_TEMPLATES.filter((item) => item.category === category)
      : DEMO_TEMPLATES;
    return { ok: true, data: items, error: null, source: 'demo' };
  },

  async getWallet(): Promise<ApiResult<UserWallet>> {
    if (GATEWAY_MODE === 'live') {
      return liveRequest<UserWallet>('/wallet');
    }
    await wait(DEMO_LATENCY_MS);
    return { ok: true, data: DEMO_WALLET, error: null, source: 'demo' };
  },

  async getUserReels(): Promise<ApiResult<ReelDraft[]>> {
    if (GATEWAY_MODE === 'live') {
      return liveRequest<ReelDraft[]>('/reels');
    }
    await wait(DEMO_LATENCY_MS);
    return { ok: true, data: DEMO_REELS, error: null, source: 'demo' };
  },

  async createDraft(templateId: string): Promise<ApiResult<ReelDraft>> {
    if (GATEWAY_MODE === 'live') {
      return liveRequest<ReelDraft>('/reels', {
        method: 'POST',
        body: JSON.stringify({ templateId }),
      });
    }
    await wait(DEMO_LATENCY_MS);
    const tpl = DEMO_TEMPLATES.find((item) => item.id === templateId);
    if (!tpl) {
      return {
        ok: false,
        data: null,
        error: 'Template not found',
        source: 'demo',
      };
    }
    const draft: ReelDraft = {
      id: `draft-${Date.now()}`,
      templateId: tpl.id,
      title: tpl.title,
      status: 'draft',
      durationSec: tpl.durationSec,
      priceCredits: tpl.priceCredits,
      createdAt: new Date().toISOString().slice(0, 10),
      posterStyle: tpl.posterStyle,
    };
    return { ok: true, data: draft, error: null, source: 'demo' };
  },
};
