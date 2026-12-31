import { useLanguage } from '../i18n/LanguageContext';
import type { CategoryId, CategoryMeta } from '../types/app';

interface CategoryStripProps {
  categories: CategoryMeta[];
  selected: CategoryId | 'all';
  onSelect: (category: CategoryId | 'all') => void;
}

export function CategoryStrip({
  categories,
  selected,
  onSelect,
}: CategoryStripProps) {
  const { t } = useLanguage();

  return (
    <div
      className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-0.5 -mx-3 px-3"
      role="tablist"
      aria-label={t('home.categories_title')}
    >
      <button
        type="button"
        role="tab"
        aria-selected={selected === 'all'}
        onClick={() => onSelect('all')}
        className={`min-h-[40px] px-4 rounded-full border text-xs font-semibold leading-snug whitespace-nowrap shrink-0 transition-colors ${
          selected === 'all'
            ? 'bg-[#141413] border-[#141413] text-white'
            : 'bg-[#FFFFFF] border-[#E5E5E0] text-[#141413] hover:bg-[#F7F7F5]'
        }`}
      >
        {t('home.all_categories')}
      </button>

      {categories.map((cat) => {
        const isActive = selected === cat.id;
        return (
          <button
            key={cat.id}
            type="button"
            role="tab"
            aria-selected={isActive}
            onClick={() => onSelect(cat.id)}
            className={`min-h-[40px] px-4 rounded-full border text-xs font-semibold leading-snug whitespace-nowrap shrink-0 transition-colors ${
              isActive
                ? 'bg-[#141413] border-[#141413] text-white'
                : 'bg-[#FFFFFF] border-[#E5E5E0] text-[#141413] hover:bg-[#F7F7F5]'
            }`}
          >
            {t(cat.labelKey)}
          </button>
        );
      })}
    </div>
  );
}
