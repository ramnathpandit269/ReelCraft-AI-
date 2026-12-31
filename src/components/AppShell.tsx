import { useState, type ReactNode } from 'react';
import {
  Check,
  Film,
  Globe,
  Home,
  Plus,
  User,
  Wallet,
  X,
} from 'lucide-react';
import { useLanguage } from '../i18n/LanguageContext';
import { LANGUAGE_OPTIONS } from '../i18n/translations';
import type { LanguageCode, TabId } from '../types/app';

interface AppShellProps {
  activeTab: TabId;
  onTabChange: (tab: TabId) => void;
  walletCredits: number;
  children: ReactNode;
}

export function AppShell({
  activeTab,
  onTabChange,
  walletCredits,
  children,
}: AppShellProps) {
  const { lang, setLang, isRtl, t } = useLanguage();
  const [langSheetOpen, setLangSheetOpen] = useState(false);

  const currentLangLabel =
    LANGUAGE_OPTIONS.find((opt) => opt.code === lang)?.nativeLabel ?? 'हिन्दी';

  const handleSelectLanguage = (code: LanguageCode) => {
    setLang(code);
    setLangSheetOpen(false);
  };

  const navItems: Array<{ id: TabId; labelKey: string }> = [
    { id: 'home', labelKey: 'nav.home' },
    { id: 'create', labelKey: 'nav.create' },
    { id: 'reels', labelKey: 'nav.reels' },
    { id: 'account', labelKey: 'nav.account' },
  ];

  return (
    <div
      dir={isRtl ? 'rtl' : 'ltr'}
      className="max-w-[430px] mx-auto min-h-[100dvh] bg-[#F7F7F5] shadow-sm relative flex flex-col overflow-x-clip"
    >
      {/* Sticky Top Header */}
      <header className="sticky top-0 z-30 bg-[#FFFFFF] border-b border-[#E5E5E0] safe-top">
        <div className="px-3 py-2 flex items-center justify-between gap-2 min-h-[60px]">
          <div className="flex items-center gap-2 min-w-0">
            <span
              className="w-8 h-8 rounded-[8px] bg-[#E14D2A] text-white font-bold text-sm flex items-center justify-center shrink-0"
              aria-hidden="true"
            >
              R
            </span>
            <span className="text-[17px] font-bold tracking-tight text-[#141413] truncate leading-snug">
              {t('common.app_title')}
            </span>
          </div>

          <div className="flex items-center gap-1.5 shrink-0">
            <button
              type="button"
              onClick={() => onTabChange('account')}
              className="min-h-[48px] px-3 rounded-[10px] bg-[#F7F7F5] border border-[#E5E5E0] text-[#141413] text-xs font-semibold leading-snug inline-flex items-center gap-1.5 hover:bg-[#EFEFEA] active:bg-[#E5E5E0]"
              aria-label={`${walletCredits} ${t('common.credits')}`}
            >
              <Wallet
                className="w-3.5 h-3.5 text-[#15803D] shrink-0"
                aria-hidden="true"
              />
              <span>₹{walletCredits}</span>
            </button>

            <button
              type="button"
              onClick={() => setLangSheetOpen(true)}
              className="min-h-[48px] px-3 rounded-[10px] bg-[#FFFFFF] border border-[#E5E5E0] text-[#141413] text-xs font-semibold leading-snug inline-flex items-center gap-1.5 max-w-[116px] hover:bg-[#F7F7F5] active:bg-[#EFEFEA]"
              aria-label={t('common.language')}
            >
              <Globe
                className="w-3.5 h-3.5 text-[#5F5F5A] shrink-0"
                aria-hidden="true"
              />
              <span className="truncate">{currentLangLabel}</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 w-full px-3 py-4 pb-6">{children}</main>

      {/* Sticky 4-Tab Bottom Navigation */}
      <nav
        aria-label="Primary navigation"
        className="sticky bottom-0 z-30 bg-[#FFFFFF] border-t border-[#E5E5E0] safe-bottom"
      >
        <div className="grid grid-cols-4 gap-1 px-1.5 py-1">
          {navItems.map((item) => {
            const isActive = activeTab === item.id;
            const isCreate = item.id === 'create';

            if (isCreate) {
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onTabChange(item.id)}
                  className="min-h-[56px] px-2 rounded-[10px] flex flex-col items-center justify-center gap-1 leading-snug min-w-0"
                  aria-current={isActive ? 'page' : undefined}
                >
                  <span
                    className={`w-9 h-9 rounded-[10px] bg-[#E14D2A] text-white flex items-center justify-center shrink-0 ${
                      isActive ? 'ring-2 ring-[#E14D2A]/30' : ''
                    }`}
                  >
                    <Plus className="w-5 h-5" aria-hidden="true" />
                  </span>
                  <span className="text-[11px] font-semibold text-[#E14D2A] truncate max-w-full">
                    {t(item.labelKey)}
                  </span>
                </button>
              );
            }

            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onTabChange(item.id)}
                className={`min-h-[56px] px-2 rounded-[10px] flex flex-col items-center justify-center gap-1 leading-snug min-w-0 transition-colors ${
                  isActive
                    ? 'text-[#141413] bg-[#F7F7F5]'
                    : 'text-[#5F5F5A] hover:text-[#141413]'
                }`}
                aria-current={isActive ? 'page' : undefined}
              >
                {item.id === 'home' && (
                  <Home
                    className={`w-5 h-5 shrink-0 ${
                      isActive ? 'text-[#E14D2A]' : 'text-[#5F5F5A]'
                    }`}
                    aria-hidden="true"
                  />
                )}
                {item.id === 'reels' && (
                  <Film
                    className={`w-5 h-5 shrink-0 ${
                      isActive ? 'text-[#E14D2A]' : 'text-[#5F5F5A]'
                    }`}
                    aria-hidden="true"
                  />
                )}
                {item.id === 'account' && (
                  <User
                    className={`w-5 h-5 shrink-0 ${
                      isActive ? 'text-[#E14D2A]' : 'text-[#5F5F5A]'
                    }`}
                    aria-hidden="true"
                  />
                )}
                <span className="text-[11px] font-semibold truncate max-w-full">
                  {t(item.labelKey)}
                </span>
              </button>
            );
          })}
        </div>
      </nav>

      {/* Language Picker Bottom Sheet */}
      {langSheetOpen && (
        <div
          className="fixed inset-0 z-50 flex items-end justify-center bg-[#141413]/40"
          role="dialog"
          aria-modal="true"
          aria-label={t('common.language')}
          onClick={() => setLangSheetOpen(false)}
        >
          <div
            className="w-full max-w-[430px] bg-[#FFFFFF] rounded-t-[16px] border-t border-[#E5E5E0] p-4 safe-bottom"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between gap-2 pb-3 border-b border-[#E5E5E0]">
              <h2 className="text-base font-semibold text-[#141413] leading-snug">
                {t('common.language')}
              </h2>
              <button
                type="button"
                onClick={() => setLangSheetOpen(false)}
                className="min-h-[48px] min-w-[48px] px-3 rounded-[10px] inline-flex items-center justify-center text-[#5F5F5A] hover:bg-[#F7F7F5]"
                aria-label={t('common.close')}
              >
                <X className="w-5 h-5" aria-hidden="true" />
              </button>
            </div>

            <div className="mt-3 flex flex-col gap-2">
              {LANGUAGE_OPTIONS.map((option) => {
                const selected = option.code === lang;
                return (
                  <button
                    key={option.code}
                    type="button"
                    onClick={() => handleSelectLanguage(option.code)}
                    className={`w-full min-h-[48px] px-3 rounded-[10px] border text-start flex items-center justify-between gap-3 leading-snug ${
                      selected
                        ? 'bg-[#FFF5F2] border-[#E14D2A] text-[#141413]'
                        : 'bg-[#FFFFFF] border-[#E5E5E0] text-[#141413] hover:bg-[#F7F7F5]'
                    }`}
                  >
                    <div className="min-w-0">
                      <span
                        className="text-sm font-semibold block leading-snug"
                        dir={option.dir}
                      >
                        {option.nativeLabel}
                      </span>
                      <span className="text-xs text-[#5F5F5A] block">
                        {option.englishLabel} · {option.dir.toUpperCase()}
                      </span>
                    </div>
                    {selected && (
                      <Check
                        className="w-4 h-4 text-[#E14D2A] shrink-0"
                        aria-hidden="true"
                      />
                    )}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
