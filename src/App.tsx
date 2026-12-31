import { useEffect, useState } from 'react';
import { Sparkles } from 'lucide-react';
import { AppShell } from './components/AppShell';
import { ErrorBoundary } from './components/ErrorBoundary';
import { TemplatePoster } from './components/TemplatePoster';
import { LanguageProvider, useLanguage } from './i18n/LanguageContext';
import { HomeScreen } from './screens/HomeScreen';
import { apiGateway } from './services/apiGateway';
import type {
  ReelDraft,
  TabId,
  TemplateItem,
  UserWallet,
} from './types/app';

function ReelCraftWorkspace() {
  const { lang, isRtl, t } = useLanguage();
  const [activeTab, setActiveTab] = useState<TabId>('home');
  const [selectedTemplate, setSelectedTemplate] =
    useState<TemplateItem | null>(null);
  const [wallet, setWallet] = useState<UserWallet | null>(null);
  const [reels, setReels] = useState<ReelDraft[]>([]);

  useEffect(() => {
    let active = true;
    async function bootstrap() {
      const [walletRes, reelsRes] = await Promise.all([
        apiGateway.getWallet(),
        apiGateway.getUserReels(),
      ]);
      if (!active) return;
      if (walletRes.ok && walletRes.data) setWallet(walletRes.data);
      if (reelsRes.ok && reelsRes.data) setReels(reelsRes.data);
    }
    void bootstrap();
    return () => {
      active = false;
    };
  }, []);

  const handleUseTemplate = (template: TemplateItem) => {
    setSelectedTemplate(template);
    setActiveTab('create');
  };

  return (
    <AppShell
      activeTab={activeTab}
      onTabChange={setActiveTab}
      walletCredits={wallet?.balanceCredits ?? 120}
    >
      {activeTab === 'home' && (
        <HomeScreen onUseTemplate={handleUseTemplate} />
      )}

      {activeTab === 'create' && (
        <section className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-4 flex flex-col gap-4">
          <div>
            <h1 className="text-xl font-bold text-[#141413] leading-snug">
              {t('create.heading')}
            </h1>
            <p className="mt-1 text-sm text-[#5F5F5A] leading-relaxed">
              {t('create.subheading')}
            </p>
          </div>

          {selectedTemplate && (
            <div className="p-3 rounded-[10px] bg-[#F7F7F5] border border-[#E5E5E0] flex items-center gap-3">
              <TemplatePoster
                styleKey={selectedTemplate.posterStyle}
                compact
              />
              <div className="min-w-0 flex-1">
                <p className="text-[11px] font-semibold text-[#15803D] leading-snug">
                  {t('create.selected_label')}
                </p>
                <p className="text-sm font-semibold text-[#141413] leading-snug truncate">
                  {selectedTemplate.title[lang]}
                </p>
                <p className="text-xs text-[#5F5F5A] mt-0.5">
                  {selectedTemplate.slotCount} {t('home.slots_label')} ·{' '}
                  {selectedTemplate.durationSec}s ·{' '}
                  {selectedTemplate.isFreeStarter ||
                  selectedTemplate.priceCredits === 0
                    ? t('common.free')
                    : `₹${selectedTemplate.priceCredits}`}
                </p>
              </div>
            </div>
          )}

          <div className="flex flex-col gap-2">
            {[
              t('create.step_pick'),
              t('create.step_media'),
              t('create.step_export'),
            ].map((step) => (
              <div
                key={step}
                className="px-3 py-3 rounded-[10px] bg-[#F7F7F5] border border-[#E5E5E0] text-sm font-medium text-[#141413] flex items-center gap-2.5 leading-snug"
              >
                <Sparkles
                  className="w-4 h-4 text-[#E14D2A] shrink-0"
                  aria-hidden="true"
                />
                <span>{step}</span>
              </div>
            ))}
          </div>

          <button
            type="button"
            onClick={() => setActiveTab('home')}
            className="w-full min-h-[48px] px-3 rounded-[10px] bg-[#E14D2A] text-white text-sm font-semibold leading-snug"
          >
            {t('create.cta_browse')}
          </button>
        </section>
      )}

      {activeTab === 'reels' && (
        <section className="flex flex-col gap-3">
          <div className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-4">
            <h1 className="text-xl font-bold text-[#141413] leading-snug">
              {t('reels.heading')}
            </h1>
            <p className="mt-1 text-sm text-[#5F5F5A] leading-relaxed">
              {t('reels.subheading')}
            </p>
          </div>

          {reels.length === 0 ? (
            <div className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-6 text-center text-sm text-[#5F5F5A]">
              {t('reels.empty')}
            </div>
          ) : (
            <div className="flex flex-col gap-2.5">
              {reels.map((reel) => (
                <article
                  key={reel.id}
                  className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-3 flex items-center gap-3"
                >
                  <TemplatePoster styleKey={reel.posterStyle} compact />
                  <div className="min-w-0 flex-1">
                    <h2 className="text-sm font-semibold text-[#141413] leading-snug truncate">
                      {reel.title[lang]}
                    </h2>
                    <p className="mt-1 text-xs text-[#5F5F5A]">
                      {reel.durationSec} {t('common.sec')} ·{' '}
                      {reel.priceCredits === 0
                        ? t('common.free')
                        : `₹${reel.priceCredits}`}{' '}
                      · {reel.createdAt}
                    </p>
                  </div>
                  <span
                    className={`px-2.5 py-1 rounded-[8px] text-[11px] font-semibold shrink-0 leading-snug ${
                      reel.status === 'ready'
                        ? 'bg-[#ECFDF3] text-[#15803D]'
                        : 'bg-[#F7F7F5] text-[#5F5F5A] border border-[#E5E5E0]'
                    }`}
                  >
                    {reel.status === 'ready'
                      ? t('reels.status_ready')
                      : reel.status === 'rendering'
                        ? t('reels.status_rendering')
                        : t('reels.status_draft')}
                  </span>
                </article>
              ))}
            </div>
          )}
        </section>
      )}

      {activeTab === 'account' && (
        <section className="flex flex-col gap-3">
          <div className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-4">
            <h1 className="text-xl font-bold text-[#141413] leading-snug">
              {t('account.heading')}
            </h1>
            <p className="mt-1 text-sm text-[#5F5F5A] leading-relaxed">
              {t('account.subheading')}
            </p>
          </div>

          <div className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-4 flex flex-col gap-3">
            <div className="flex items-center justify-between gap-2 pb-3 border-b border-[#E5E5E0]">
              <span className="text-sm text-[#5F5F5A]">
                {t('account.wallet_title')}
              </span>
              <span className="text-lg font-bold text-[#141413]">
                ₹{wallet?.balanceCredits ?? 120}
              </span>
            </div>
            <div className="flex items-center justify-between gap-2">
              <span className="text-sm text-[#5F5F5A]">
                {t('account.free_exports')}
              </span>
              <span className="text-sm font-semibold text-[#15803D]">
                {wallet?.freeExportsLeft ?? 2}
              </span>
            </div>
            <div className="flex items-center justify-between gap-2">
              <span className="text-sm text-[#5F5F5A]">
                {t('account.total_created')}
              </span>
              <span className="text-sm font-semibold text-[#141413]">
                {wallet?.totalCreated ?? 5}
              </span>
            </div>
            <div className="flex items-center justify-between gap-2">
              <span className="text-sm text-[#5F5F5A]">
                {t('account.language_row')}
              </span>
              <span className="text-sm font-semibold text-[#141413] uppercase">
                {lang} ({isRtl ? 'RTL' : 'LTR'})
              </span>
            </div>
            <div className="flex items-center justify-between gap-2">
              <span className="text-sm text-[#5F5F5A]">
                {t('account.gateway_row')}
              </span>
              <span className="px-2 py-0.5 rounded-[6px] bg-[#ECFDF3] text-[#15803D] text-xs font-semibold">
                {apiGateway.mode.toUpperCase()}
              </span>
            </div>
          </div>
        </section>
      )}
    </AppShell>
  );
}

export function App() {
  return (
    <ErrorBoundary>
      <LanguageProvider>
        <ReelCraftWorkspace />
      </LanguageProvider>
    </ErrorBoundary>
  );
}

export default App;
