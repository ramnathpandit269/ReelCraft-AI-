import {
  BookOpen,
  Briefcase,
  Music,
  Smartphone,
  Sparkles,
  Trees,
  Wand2,
} from 'lucide-react';
import type { CategoryId, PosterStyle } from '../types/app';

interface PosterTheme {
  bg: string;
  accent: string;
  surface: string;
  ink: string;
  line: string;
}

const POSTER_THEMES: Record<PosterStyle, PosterTheme> = {
  'terracotta-cut': {
    bg: '#C84B2A',
    accent: '#F7E7DF',
    surface: '#9E371D',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.28)',
  },
  'slate-grid': {
    bg: '#2A333D',
    accent: '#DCE3EA',
    surface: '#1F262E',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.2)',
  },
  'charcoal-ledger': {
    bg: '#22211F',
    accent: '#E14D2A',
    surface: '#32302C',
    ink: '#F7F7F5',
    line: 'rgba(247,247,245,0.18)',
  },
  'espresso-focus': {
    bg: '#3B2820',
    accent: '#F0DFD4',
    surface: '#2B1D17',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.2)',
  },
  'forest-calm': {
    bg: '#1F4232',
    accent: '#DCEBE2',
    surface: '#163024',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.22)',
  },
  'ochre-vinyl': {
    bg: '#9C6218',
    accent: '#FAF0DF',
    surface: '#7A4B11',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.25)',
  },
  'deep-teal': {
    bg: '#1D434A',
    accent: '#D8ECEF',
    surface: '#143035',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.22)',
  },
  'warm-brick': {
    bg: '#6E2B24',
    accent: '#F6E4DE',
    surface: '#521F1A',
    ink: '#FFFFFF',
    line: 'rgba(255,255,255,0.24)',
  },
};

function CategoryIcon({ category }: { category: CategoryId }) {
  const cls = 'w-4 h-4 text-white';
  switch (category) {
    case 'business':
      return <Briefcase className={cls} aria-hidden="true" />;
    case 'creator':
      return <Sparkles className={cls} aria-hidden="true" />;
    case 'reels-vfx':
      return <Wand2 className={cls} aria-hidden="true" />;
    case 'nature':
      return <Trees className={cls} aria-hidden="true" />;
    case 'gadget':
      return <Smartphone className={cls} aria-hidden="true" />;
    case 'music':
      return <Music className={cls} aria-hidden="true" />;
    case 'coaching':
      return <BookOpen className={cls} aria-hidden="true" />;
  }
}

interface TemplatePosterProps {
  styleKey: PosterStyle;
  category?: CategoryId;
  tag?: string;
  compact?: boolean;
  fullBleed?: boolean;
  activeSlotIndex?: number;
}

export function TemplatePoster({
  styleKey,
  category,
  tag,
  compact = false,
  fullBleed = false,
  activeSlotIndex,
}: TemplatePosterProps) {
  const theme = POSTER_THEMES[styleKey];

  return (
    <div
      className={`relative overflow-hidden select-none ${
        fullBleed
          ? 'w-full h-full'
          : compact
            ? 'w-14 h-20 rounded-[10px] border border-[#E5E5E0] shrink-0'
            : 'w-full aspect-[9/16] rounded-[10px] border border-[#E5E5E0]'
      }`}
      style={{ backgroundColor: theme.bg }}
      aria-hidden="true"
    >
      <svg
        viewBox="0 0 180 320"
        className="w-full h-full block"
        preserveAspectRatio="xMidYMid slice"
      >
        <rect x="0" y="0" width="180" height="320" fill={theme.bg} />
        <rect
          x="14"
          y="14"
          width="152"
          height="292"
          rx="12"
          fill="none"
          stroke={theme.line}
          strokeWidth="1.5"
        />

        {styleKey === 'terracotta-cut' && (
          <>
            <rect x="28" y="64" width="124" height="92" rx="10" fill={theme.surface} />
            <rect x="42" y="88" width="84" height="12" rx="6" fill={theme.accent} />
            <rect x="42" y="110" width="58" height="9" rx="4.5" fill={theme.line} />
            <rect x="28" y="172" width="124" height="30" rx="8" fill={theme.ink} />
            <rect x="46" y="182" width="66" height="10" rx="5" fill={theme.bg} />
            <rect x="28" y="218" width="56" height="50" rx="8" fill={theme.surface} />
            <rect x="96" y="218" width="56" height="50" rx="8" fill={theme.surface} />
          </>
        )}

        {styleKey === 'slate-grid' && (
          <>
            <rect x="28" y="64" width="58" height="68" rx="8" fill={theme.surface} />
            <rect x="94" y="64" width="58" height="68" rx="8" fill={theme.accent} fillOpacity="0.22" />
            <rect x="28" y="146" width="124" height="58" rx="10" fill={theme.surface} />
            <circle cx="52" cy="175" r="12" fill={theme.accent} />
            <rect x="72" y="166" width="68" height="8" rx="4" fill={theme.ink} />
            <rect x="72" y="180" width="44" height="6" rx="3" fill={theme.line} />
            <rect x="28" y="222" width="124" height="10" rx="5" fill={theme.line} />
            <rect x="28" y="242" width="84" height="10" rx="5" fill={theme.accent} fillOpacity="0.45" />
          </>
        )}

        {styleKey === 'charcoal-ledger' && (
          <>
            <rect x="28" y="64" width="42" height="10" rx="5" fill={theme.accent} />
            <rect x="28" y="88" width="124" height="16" rx="4" fill={theme.ink} />
            <rect x="28" y="114" width="96" height="12" rx="4" fill={theme.line} />
            <rect x="28" y="148" width="124" height="34" rx="8" fill={theme.surface} />
            <rect x="28" y="192" width="124" height="34" rx="8" fill={theme.surface} />
            <rect x="28" y="236" width="124" height="30" rx="8" fill={theme.accent} />
          </>
        )}

        {styleKey === 'espresso-focus' && (
          <>
            <rect x="28" y="66" width="124" height="132" rx="12" fill={theme.surface} />
            <polygon points="78,108 114,132 78,156" fill={theme.accent} />
            <rect x="28" y="218" width="12" height="46" rx="3" fill={theme.accent} fillOpacity="0.85" />
            <rect x="46" y="230" width="12" height="34" rx="3" fill={theme.accent} fillOpacity="0.6" />
            <rect x="64" y="212" width="12" height="52" rx="3" fill={theme.accent} />
            <rect x="82" y="234" width="12" height="30" rx="3" fill={theme.accent} fillOpacity="0.5" />
            <rect x="100" y="222" width="12" height="42" rx="3" fill={theme.accent} fillOpacity="0.75" />
            <rect x="118" y="238" width="12" height="26" rx="3" fill={theme.accent} fillOpacity="0.45" />
            <rect x="136" y="216" width="16" height="48" rx="3" fill={theme.accent} fillOpacity="0.9" />
          </>
        )}

        {styleKey === 'forest-calm' && (
          <>
            <circle cx="90" cy="118" r="42" fill={theme.surface} />
            <circle cx="90" cy="118" r="22" fill={theme.accent} fillOpacity="0.32" />
            <rect x="32" y="182" width="116" height="12" rx="6" fill={theme.ink} />
            <rect x="46" y="204" width="88" height="9" rx="4.5" fill={theme.accent} fillOpacity="0.65" />
            <rect x="58" y="236" width="64" height="24" rx="12" fill={theme.surface} />
          </>
        )}

        {styleKey === 'ochre-vinyl' && (
          <>
            <circle cx="90" cy="130" r="52" fill={theme.surface} />
            <circle cx="90" cy="130" r="38" fill="none" stroke={theme.line} strokeWidth="2" />
            <circle cx="90" cy="130" r="16" fill={theme.accent} />
            <circle cx="90" cy="130" r="6" fill={theme.bg} />
            <rect x="34" y="208" width="112" height="10" rx="5" fill={theme.ink} />
            <rect x="50" y="228" width="80" height="8" rx="4" fill={theme.accent} fillOpacity="0.75" />
          </>
        )}

        {styleKey === 'deep-teal' && (
          <>
            <rect x="28" y="64" width="32" height="32" rx="8" fill={theme.accent} fillOpacity="0.25" />
            <rect x="68" y="72" width="84" height="10" rx="5" fill={theme.ink} />
            <rect x="28" y="114" width="124" height="44" rx="8" fill={theme.surface} />
            <rect x="28" y="170" width="124" height="44" rx="8" fill={theme.surface} />
            <rect x="28" y="226" width="124" height="44" rx="8" fill={theme.surface} />
            <rect x="40" y="130" width="68" height="10" rx="5" fill={theme.accent} />
            <rect x="40" y="186" width="88" height="10" rx="5" fill={theme.accent} fillOpacity="0.8" />
            <rect x="40" y="242" width="56" height="10" rx="5" fill={theme.accent} fillOpacity="0.65" />
          </>
        )}

        {styleKey === 'warm-brick' && (
          <>
            <rect x="28" y="64" width="58" height="82" rx="8" fill={theme.surface} />
            <rect x="94" y="64" width="58" height="82" rx="8" fill={theme.surface} />
            <rect x="28" y="156" width="58" height="82" rx="8" fill={theme.surface} />
            <rect x="94" y="156" width="58" height="82" rx="8" fill={theme.accent} fillOpacity="0.24" />
            <rect x="28" y="252" width="124" height="22" rx="6" fill={theme.ink} />
          </>
        )}
      </svg>

      {!compact && typeof activeSlotIndex === 'number' && (
        <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
          <div className="px-4 py-2 rounded-[10px] bg-[#141413]/75 text-white text-sm font-semibold tracking-wide">
            0{activeSlotIndex + 1}
          </div>
        </div>
      )}

      {!compact && category && (
        <div className="absolute bottom-3 start-3 flex items-center gap-2">
          <span className="w-8 h-8 rounded-[8px] bg-[#141413]/65 flex items-center justify-center">
            <CategoryIcon category={category} />
          </span>
          {tag && (
            <span className="px-2 py-1 rounded-[6px] bg-[#141413]/65 text-white text-[10px] font-semibold tracking-wider uppercase">
              {tag}
            </span>
          )}
        </div>
      )}
    </div>
  );
}
