import React from 'react';
import { ChannelStat, AppTheme } from '../types';
import { YTStudioIndicator } from './YTStudioIndicator';

interface AnalyticsCardsProps {
  stats: ChannelStat[];
  timeRange: string;
  theme: AppTheme;
  onEditStat: (index: number) => void;
  onOpenAnalyticsTab?: () => void;
}

export const AnalyticsCards: React.FC<AnalyticsCardsProps> = ({
  stats,
  timeRange,
  theme,
  onEditStat,
  onOpenAnalyticsTab,
}) => {
  const isDark = theme === 'dark';

  return (
    <section id="analytics-overview-section" className="px-4 pt-1 pb-3 select-none">
      {/* Header */}
      <div className="flex justify-between items-center mb-3">
        <span
          onClick={onOpenAnalyticsTab}
          className={`text-[17px] font-bold tracking-tight cursor-pointer ${
            isDark ? 'text-white' : 'text-[#0f0f0f]'
          }`}
        >
          Channel analytics
        </span>
        <span className="text-[13px] text-[#606060] dark:text-[#aaaaaa] font-normal">
          {timeRange || 'Last 28 days'}
        </span>
      </div>

      {/* 2x2 Grid */}
      <div className="grid grid-cols-2 gap-3">
        {stats.map((stat, idx) => {
          // In screenshot:
          // idx 0 (Views): 1.3K with down arrow
          // idx 1 (Watch time): 24.9 with checkmark
          // idx 2 (Subscribers): -21 with no arrow
          // idx 3 (Estimated revenue): $0.84 with no arrow
          const showIndicator = idx === 0 || idx === 1 || (stat.arrow !== 'neutral' && stat.arrow !== undefined);
          const indicatorStatus = idx === 1 ? 'neutral' : stat.arrow;

          return (
            <div
              key={stat.id || idx}
              id={`stat-card-${idx}`}
              onClick={() => onEditStat(idx)}
              className={`p-3.5 rounded-[14px] border transition-all cursor-pointer group ${
                isDark
                  ? 'bg-[#181818] border-[#2c2c2c] hover:border-[#3e3e3e]'
                  : 'bg-white border-[#e5e5e5] hover:border-[#d0d0d0]'
              }`}
              title="Click to edit value & indicator"
            >
              {/* Label */}
              <div className="text-[13px] text-[#606060] dark:text-[#aaaaaa] font-normal truncate mb-1">
                {stat.label}
              </div>

              {/* Value + Optional Indicator */}
              <div className="flex items-center gap-1.5 mt-0.5">
                <span
                  id={`stat-value-${idx}`}
                  className={`text-[21px] font-bold tracking-tight leading-tight ${
                    isDark ? 'text-white' : 'text-[#0f0f0f]'
                  }`}
                  style={{ fontFamily: "'Roboto', sans-serif" }}
                >
                  {stat.value}
                </span>
                {showIndicator && (
                  <div className="flex-shrink-0 flex items-center">
                    <YTStudioIndicator status={indicatorStatus as any} size="md" />
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
};
