import { useEffect, useMemo, useState } from 'react';
import { Search, X } from 'lucide-react';
import { CategoryStrip } from '../components/CategoryStrip';
import { ReferralBanner } from '../components/ReferralBanner';
import { TemplateCard } from '../components/TemplateCard';
import { TemplatePreviewSheet } from '../components/TemplatePreviewSheet';
import { useLanguage } from '../i18n/LanguageContext';
import { apiGateway } from '../services/apiGateway';
import type { CategoryId, CategoryMeta, TemplateItem } from '../types/app';

interface HomeScreenProps {
  onUseTemplate: (template: TemplateItem) => void;
}

export function HomeScreen({ onUseTemplate }: HomeScreenProps) {
  const { lang, t } = useLanguage();
  const [categories, setCategories] = useState<CategoryMeta[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<CategoryId | 'all'>(
    'all'
  );
  const [searchQuery, setSearchQuery] = useState('');
  const [templates, setTemplates] = useState<TemplateItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [previewTemplate, setPreviewTemplate] = useState<TemplateItem | null>(
    null
  );

  useEffect(() => {
    let active = true;
    async function loadCategories() {
      const res = await apiGateway.getCategories();
      if (active && res.ok && res.data) {
        setCategories(res.data);
      }
    }
    void loadCategories();
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    let active = true;
    setLoading(true);
    async function loadTemplates() {
      const res = await apiGateway.getTemplates(
        selectedCategory === 'all' ? undefined : selectedCategory
      );
      if (!active) return;
      if (res.ok && res.data) {
        setTemplates(res.data);
      } else {
        setTemplates([]);
      }
      setLoading(false);
    }
    void loadTemplates();
    return () => {
      active = false;
    };
  }, [selectedCategory]);

  const filteredTemplates = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    if (!query) return templates;
    return templates.filter((tpl) => {
      const titleMatch = tpl.title[lang].toLowerCase().includes(query);
      const enTitleMatch = tpl.title.en.toLowerCase().includes(query);
      const subtitleMatch = tpl.subtitle[lang].toLowerCase().includes(query);
      const catMatch = tpl.category.toLowerCase().includes(query);
      return titleMatch || enTitleMatch || subtitleMatch || catMatch;
    });
  }, [templates, searchQuery, lang]);

  const handleResetFilter = () => {
    setSearchQuery('');
    setSelectedCategory('all');
  };

  const handleSelectAndUse = (template: TemplateItem) => {
    setPreviewTemplate(null);
    onUseTemplate(template);
  };

  return (
    <div className="flex flex-col gap-3.5">
      {/* Compact Heading */}
      <div className="px-0.5">
        <h1 className="text-lg font-bold text-[#141413] leading-snug">
          {t('home.heading')}
        </h1>
        <p className="text-xs text-[#5F5F5A] leading-snug mt-0.5">
          {t('home.subheading')}
        </p>
      </div>

      {/* Compact Search Bar */}
      <div className="relative flex items-center">
        <Search
          className="w-4 h-4 text-[#5F5F5A] absolute start-3.5 pointer-events-none"
          aria-hidden="true"
        />
        <input
          type="search"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder={t('home.search_placeholder')}
          className="w-full min-h-[48px] ps-10 pe-11 rounded-[10px] bg-[#FFFFFF] border border-[#E5E5E0] text-sm text-[#141413] placeholder:text-[#5F5F5A] focus:outline-none focus:border-[#141413]"
        />
        {searchQuery && (
          <button
            type="button"
            onClick={() => setSearchQuery('')}
            className="absolute end-1 min-h-[40px] min-w-[40px] rounded-[8px] flex items-center justify-center text-[#5F5F5A] hover:bg-[#F7F7F5]"
            aria-label={t('common.close')}
          >
            <X className="w-4 h-4" aria-hidden="true" />
          </button>
        )}
      </div>

      {/* Referral Banner */}
      <ReferralBanner />

      {/* Category Filter Strip */}
      <CategoryStrip
        categories={categories}
        selected={selectedCategory}
        onSelect={setSelectedCategory}
      />

      {/* Template Grid or Loading Skeletons or Empty State */}
      {loading ? (
        <div
          className="grid grid-cols-2 gap-3"
          aria-busy="true"
          aria-label={t('common.loading')}
        >
          {Array.from({ length: 4 }).map((_, idx) => (
            <div
              key={idx}
              className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] p-2 flex flex-col gap-2 animate-pulse"
            >
              <div className="w-full aspect-[9/16] rounded-[10px] bg-[#E5E5E0]" />
              <div className="h-3.5 w-4/5 rounded bg-[#E5E5E0]" />
              <div className="h-3 w-3/5 rounded bg-[#EFEFEA]" />
              <div className="h-[44px] w-full rounded-[10px] bg-[#E5E5E0]" />
            </div>
          ))}
        </div>
      ) : filteredTemplates.length === 0 ? (
        <div className="bg-[#FFFFFF] border border-[#E5E5E0] rounded-[12px] px-4 py-8 text-center flex flex-col items-center gap-3">
          <p className="text-sm font-semibold text-[#141413] leading-snug">
            {t('home.empty_title')}
          </p>
          <button
            type="button"
            onClick={handleResetFilter}
            className="min-h-[48px] px-5 rounded-[10px] bg-[#141413] text-white text-sm font-semibold leading-snug hover:opacity-90"
          >
            {t('home.empty_reset')}
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-2 gap-3">
          {filteredTemplates.map((tpl) => (
            <TemplateCard
              key={tpl.id}
              template={tpl}
              onPreview={setPreviewTemplate}
              onUse={handleSelectAndUse}
            />
          ))}
        </div>
      )}

      {/* Template Preview Bottom Sheet */}
      <TemplatePreviewSheet
        template={previewTemplate}
        onClose={() => setPreviewTemplate(null)}
        onUseTemplate={handleSelectAndUse}
      />
    </div>
  );
}
