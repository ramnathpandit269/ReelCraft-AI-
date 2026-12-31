import { useState } from 'react';
import { Check, Gift, Share2 } from 'lucide-react';
import { useLanguage } from '../i18n/LanguageContext';

export function ReferralBanner() {
  const { t } = useLanguage();
  const [showToast, setShowToast] = useState(false);

  const triggerToast = () => {
    setShowToast(true);
    window.setTimeout(() => setShowToast(false), 2000);
  };

  const handleShare = async () => {
    const text = t('home.referral_share_text');
    const url =
      typeof window !== 'undefined' ? window.location.origin : 'https://reelcraft.app';

    if (typeof navigator !== 'undefined' && typeof navigator.share === 'function') {
      try {
        await navigator.share({
          title: t('common.app_title'),
          text,
          url,
        });
        return;
      } catch {
        // User cancelled or share failed; fall through to clipboard fallback.
      }
    }

    try {
      await navigator.clipboard.writeText(`${text} ${url}`);
      triggerToast();
    } catch {
      triggerToast();
    }
  };

  return (
    <div className="relative bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-3 flex items-center justify-between gap-3">
      <div className="flex items-start gap-2.5 min-w-0">
        <span
          className="w-9 h-9 rounded-[10px] bg-[#ECFDF3] border border-[#BBF7D0] text-[#15803D] flex items-center justify-center shrink-0 mt-0.5"
          aria-hidden="true"
        >
          <Gift className="w-4 h-4" />
        </span>
        <div className="min-w-0">
          <p className="text-[13px] font-semibold text-[#141413] leading-snug">
            {t('home.referral_title')}
          </p>
          <p className="text-[11px] text-[#5F5F5A] leading-snug mt-0.5">
            {t('home.referral_subtitle')}
          </p>
        </div>
      </div>

      <button
        type="button"
        onClick={() => void handleShare()}
        className="min-h-[48px] px-3 rounded-[10px] bg-[#F7F7F5] border border-[#E5E5E0] text-[#141413] text-xs font-semibold leading-snug inline-flex items-center justify-center gap-1.5 shrink-0 hover:bg-[#EFEFEA] active:bg-[#E5E5E0]"
      >
        <Share2 className="w-3.5 h-3.5 text-[#15803D] shrink-0" aria-hidden="true" />
        <span>{t('home.referral_cta')}</span>
      </button>

      {showToast && (
        <div
          role="status"
          className="absolute -bottom-9 end-2 z-20 px-3 py-1.5 rounded-[8px] bg-[#141413] text-white text-xs font-medium inline-flex items-center gap-1.5 shadow-sm"
        >
          <Check className="w-3.5 h-3.5 text-[#4ADE80] shrink-0" aria-hidden="true" />
          <span>{t('home.copied_toast')}</span>
        </div>
      )}
    </div>
  );
}
