import { useEffect, useRef, useState } from 'react';
import {
  Check,
  Clock,
  Copy,
  Layers,
  Music2,
  Pause,
  Play,
  Volume2,
  X,
} from 'lucide-react';
import { useLanguage } from '../i18n/LanguageContext';
import type { TemplateItem } from '../types/app';
import { TemplatePoster } from './TemplatePoster';

interface TemplatePreviewSheetProps {
  template: TemplateItem | null;
  onClose: () => void;
  onUseTemplate: (template: TemplateItem) => void;
}

function playSoftTick(audioCtxRef: { current: AudioContext | null }) {
  try {
    const AudioCtor =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext })
        .webkitAudioContext;
    if (!AudioCtor) return;
    if (!audioCtxRef.current) {
      audioCtxRef.current = new AudioCtor();
    }
    const ctx = audioCtxRef.current;
    if (ctx.state === 'suspended') {
      void ctx.resume();
    }
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(520, ctx.currentTime);
    gain.gain.setValueAtTime(0.035, ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.0001, ctx.currentTime + 0.06);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start();
    osc.stop(ctx.currentTime + 0.065);
  } catch {
    // Silent fallback when Web Audio is unavailable.
  }
}

export function TemplatePreviewSheet({
  template,
  onClose,
  onUseTemplate,
}: TemplatePreviewSheetProps) {
  const { lang, isRtl, t } = useLanguage();
  const [isPlaying, setIsPlaying] = useState(true);
  const [activeSlot, setActiveSlot] = useState(0);
  const [copied, setCopied] = useState(false);
  const audioCtxRef = useRef<AudioContext | null>(null);

  useEffect(() => {
    setActiveSlot(0);
    setIsPlaying(Boolean(template));
    setCopied(false);
  }, [template?.id]);

  useEffect(() => {
    if (!template || !isPlaying) return;
    const beatMs = Math.max(450, Math.round((60 / template.audioBpm) * 1000 * 2));
    const timer = window.setInterval(() => {
      setActiveSlot((prev) => (prev + 1) % template.slotCount);
      playSoftTick(audioCtxRef);
    }, beatMs);

    return () => window.clearInterval(timer);
  }, [template, isPlaying]);

  useEffect(() => {
    return () => {
      if (audioCtxRef.current) {
        void audioCtxRef.current.close().catch(() => {});
        audioCtxRef.current = null;
      }
    };
  }, []);

  if (!template) return null;

  const isFree = Boolean(template.isFreeStarter || template.priceCredits === 0);

  const handleCopyKeyword = async () => {
    try {
      await navigator.clipboard.writeText(template.audio_search_keyword);
    } catch {
      // Clipboard fallback still confirms visually.
    }
    setCopied(true);
    window.setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center bg-[#141413]/50"
      role="dialog"
      aria-modal="true"
      aria-label={template.title[lang]}
      onClick={onClose}
    >
      <div
        dir={isRtl ? 'rtl' : 'ltr'}
        className="w-full max-w-[430px] max-h-[92dvh] bg-[#FFFFFF] rounded-t-[16px] border-t border-[#E5E5E0] flex flex-col overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Top Grab Handle & Header */}
        <div className="px-4 pt-2.5 pb-3 border-b border-[#E5E5E0] shrink-0">
          <div
            className="w-10 h-1 rounded-full bg-[#E5E5E0] mx-auto mb-2"
            aria-hidden="true"
          />
          <div className="flex items-start justify-between gap-2">
            <div className="min-w-0">
              <h2 className="text-base font-bold text-[#141413] leading-snug">
                {template.title[lang]}
              </h2>
              <p className="text-xs text-[#5F5F5A] leading-snug mt-0.5">
                {template.subtitle[lang]}
              </p>
            </div>
            <button
              type="button"
              onClick={onClose}
              className="min-h-[48px] min-w-[48px] rounded-[10px] inline-flex items-center justify-center text-[#5F5F5A] hover:bg-[#F7F7F5] shrink-0"
              aria-label={t('common.close')}
            >
              <X className="w-5 h-5" aria-hidden="true" />
            </button>
          </div>
        </div>

        {/* Scrollable Body */}
        <div className="flex-1 overflow-y-auto px-4 py-4 flex flex-col gap-4">
          {/* 9:16 Animated Storyboard Preview */}
          <div className="mx-auto w-[196px] max-w-full">
            <div className="relative aspect-[9/16] rounded-[12px] overflow-hidden border border-[#E5E5E0]">
              <TemplatePoster
                styleKey={template.posterStyle}
                category={template.category}
                tag={template.posterTag}
                fullBleed
                activeSlotIndex={activeSlot}
              />

              {/* Slot Beat Progress Bars */}
              <div
                className="absolute top-2.5 inset-x-2.5 flex items-center gap-1"
                aria-label={t('preview.slot_progress')}
              >
                {Array.from({ length: template.slotCount }).map((_, idx) => (
                  <span
                    key={idx}
                    className={`h-1 flex-1 rounded-full transition-colors ${
                      idx <= activeSlot ? 'bg-[#FFFFFF]' : 'bg-[#FFFFFF]/35'
                    }`}
                  />
                ))}
              </div>

              {/* Play/Pause Toggle */}
              <button
                type="button"
                onClick={() => setIsPlaying((prev) => !prev)}
                className="absolute bottom-3 end-3 min-h-[44px] min-w-[44px] rounded-full bg-[#141413]/80 text-white flex items-center justify-center hover:bg-[#141413]"
                aria-label={
                  isPlaying ? t('preview.pause_label') : t('preview.play_label')
                }
              >
                {isPlaying ? (
                  <Pause className="w-4 h-4" aria-hidden="true" />
                ) : (
                  <Play className="w-4 h-4" aria-hidden="true" />
                )}
              </button>
            </div>
          </div>

          {/* Metadata Pills */}
          <div className="flex flex-wrap items-center justify-center gap-2">
            <span
              className={`px-2.5 py-1 rounded-[8px] text-xs font-bold ${
                isFree
                  ? 'bg-[#ECFDF3] border border-[#BBF7D0] text-[#15803D]'
                  : 'bg-[#F7F7F5] border border-[#E5E5E0] text-[#141413]'
              }`}
            >
              {isFree ? t('common.free') : `₹${template.priceCredits}`}
            </span>
            <span className="px-2.5 py-1 rounded-[8px] bg-[#F7F7F5] border border-[#E5E5E0] text-xs font-medium text-[#141413] inline-flex items-center gap-1">
              <Layers className="w-3.5 h-3.5 text-[#5F5F5A]" aria-hidden="true" />
              {template.slotCount} {t('home.slots_label')}
            </span>
            <span className="px-2.5 py-1 rounded-[8px] bg-[#F7F7F5] border border-[#E5E5E0] text-xs font-medium text-[#141413] inline-flex items-center gap-1">
              <Clock className="w-3.5 h-3.5 text-[#5F5F5A]" aria-hidden="true" />
              {template.durationSec} {t('common.sec')}
            </span>
            <span className="px-2.5 py-1 rounded-[8px] bg-[#F7F7F5] border border-[#E5E5E0] text-xs font-medium text-[#141413] inline-flex items-center gap-1">
              <Music2 className="w-3.5 h-3.5 text-[#5F5F5A]" aria-hidden="true" />
              {template.audioBpm} {t('common.bpm')}
            </span>
          </div>

          {/* Audio Deep-Link Metadata Box */}
          <div className="bg-[#F7F7F5] border border-[#E5E5E0] rounded-[12px] p-3 flex flex-col gap-2.5">
            <div className="flex items-start justify-between gap-2">
              <div className="min-w-0">
                <p className="text-xs font-semibold text-[#141413] inline-flex items-center gap-1.5">
                  <Volume2
                    className="w-3.5 h-3.5 text-[#E14D2A] shrink-0"
                    aria-hidden="true"
                  />
                  <span>{t('preview.audio_label')}</span>
                </p>
                <p className="text-[11px] text-[#5F5F5A] mt-0.5 leading-snug">
                  {t('preview.audio_hint')}
                </p>
              </div>
            </div>

            <div className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[10px] px-3 py-2 flex items-center justify-between gap-2">
              <span
                className="text-xs font-semibold text-[#141413] break-words min-w-0"
                dir="ltr"
              >
                {template.audio_search_keyword}
              </span>
              <button
                type="button"
                onClick={() => void handleCopyKeyword()}
                className="min-h-[40px] px-3 rounded-[8px] bg-[#F7F7F5] border border-[#E5E5E0] text-xs font-semibold text-[#141413] inline-flex items-center gap-1.5 shrink-0 hover:bg-[#EFEFEA]"
              >
                {copied ? (
                  <Check
                    className="w-3.5 h-3.5 text-[#15803D] shrink-0"
                    aria-hidden="true"
                  />
                ) : (
                  <Copy className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                )}
                <span>
                  {copied ? t('home.copied_toast') : t('preview.copy_keyword')}
                </span>
              </button>
            </div>

            <div className="flex flex-col gap-1 pt-0.5">
              <p className="text-[11px] text-[#5F5F5A] leading-snug">
                {t('preview.ai_tag_note')}
              </p>
              <div className="flex flex-wrap gap-1.5 pt-1">
                <span className="px-2 py-0.5 rounded-[6px] bg-[#ECFDF3] border border-[#BBF7D0] text-[#15803D] text-[10px] font-semibold">
                  {t('preview.free_beat_ready')}
                </span>
                <span className="px-2 py-0.5 rounded-[6px] bg-[#FFFFFF] border border-[#E5E5E0] text-[#5F5F5A] text-[10px] font-semibold">
                  {t('preview.sfx_voice_only')}
                </span>
              </div>
            </div>
          </div>
        </div>

        {/* Sticky Footer */}
        <div className="px-4 pt-3 pb-3 border-t border-[#E5E5E0] bg-[#FFFFFF] safe-bottom flex items-center gap-2 shrink-0">
          <button
            type="button"
            onClick={onClose}
            className="min-h-[48px] px-4 rounded-[10px] bg-[#F7F7F5] border border-[#E5E5E0] text-[#141413] text-sm font-semibold leading-snug shrink-0 hover:bg-[#EFEFEA]"
          >
            {t('common.close')}
          </button>
          <button
            type="button"
            onClick={() => onUseTemplate(template)}
            className="flex-1 min-h-[48px] px-3 rounded-[10px] bg-[#E14D2A] text-white text-sm font-semibold leading-snug truncate hover:opacity-95 active:opacity-90"
          >
            {t('preview.use_template')}
          </button>
        </div>
      </div>
    </div>
  );
}
