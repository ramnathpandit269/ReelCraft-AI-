import { Eye } from 'lucide-react';
import { useLanguage } from '../i18n/LanguageContext';
import type { TemplateItem } from '../types/app';
import { TemplatePoster } from './TemplatePoster';

interface TemplateCardProps {
  template: TemplateItem;
  onPreview: (template: TemplateItem) => void;
  onUse: (template: TemplateItem) => void;
}

export function TemplateCard({
  template,
  onPreview,
  onUse,
}: TemplateCardProps) {
  const { lang, t } = useLanguage();
  const isFree = Boolean(template.isFreeStarter || template.priceCredits === 0);

  return (
    <article className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-2 flex flex-col gap-2 min-w-0">
      {/* Clickable 9:16 Poster Area */}
      <button
        type="button"
        onClick={() => onPreview(template)}
        className="relative w-full aspect-[9/16] rounded-[10px] overflow-hidden text-start focus:outline-none focus-visible:ring-2 focus-visible:ring-[#E14D2A]"
        aria-label={`${t('home.preview_btn')}: ${template.title[lang]}`}
      >
        <TemplatePoster
          styleKey={template.posterStyle}
          category={template.category}
          tag={template.posterTag}
          fullBleed
        />

        {/* Top-left duration pill */}
        <span className="absolute top-2 start-2 px-2 py-0.5 rounded-[6px] bg-[#141413]/75 text-white text-[11px] font-semibold leading-snug">
          {template.durationSec}s
        </span>

        {/* Top-right transparent price or FREE badge */}
        <span
          className={`absolute top-2 end-2 px-2 py-0.5 rounded-[6px] text-[11px] font-bold leading-snug ${
            isFree
              ? 'bg-[#15803D] text-white'
              : 'bg-[#FFFFFF]/95 text-[#141413] border border-[#E5E5E0]'
          }`}
        >
          {isFree ? t('common.free') : `₹${template.priceCredits}`}
        </span>
      </button>

      {/* Bottom Info Below Poster */}
      <div className="flex flex-col gap-1 min-w-0 flex-1 px-0.5">
        <button
          type="button"
          onClick={() => onPreview(template)}
          className="text-start focus:outline-none"
        >
          <h3 className="text-[13px] font-semibold text-[#141413] leading-snug line-clamp-2">
            {template.title[lang]}
          </h3>
        </button>

        <p className="text-[11px] text-[#5F5F5A] leading-snug truncate">
          {template.slotCount} {t('home.slots_label')} · {template.audioBpm}{' '}
          {t('common.bpm')}
        </p>
      </div>

      {/* Action Footer */}
      <div className="flex items-center gap-1.5 pt-0.5">
        <button
          type="button"
          onClick={() => onUse(template)}
          className="flex-1 min-h-[44px] px-3 rounded-[10px] bg-[#E14D2A] text-white text-xs font-semibold leading-snug truncate hover:opacity-95 active:opacity-90"
        >
          {t('home.use_btn')}
        </button>
        <button
          type="button"
          onClick={() => onPreview(template)}
          className="min-h-[44px] w-[44px] shrink-0 rounded-[10px] bg-[#F7F7F5] border border-[#E5E5E0] text-[#141413] flex items-center justify-center hover:bg-[#EFEFEA] active:bg-[#E5E5E0]"
          aria-label={t('home.preview_btn')}
        >
          <Eye className="w-4 h-4" aria-hidden="true" />
        </button>
      </div>
    </article>
  );
}
