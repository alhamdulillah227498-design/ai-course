import React from 'react';
import { ChannelProfile, ChannelStat, AppTheme } from '../types';
import {
  DollarSign,
  PlayCircle,
  ShoppingBag,
  HeartHandshake,
  Gift,
  CheckCircle2,
  Lock,
  ChevronRight,
  TrendingUp,
} from 'lucide-react';

interface EarnTabProps {
  channel: ChannelProfile;
  stats: ChannelStat[];
  currencySymbol: string;
  theme: AppTheme;
}

export const EarnTab: React.FC<EarnTabProps> = ({
  channel,
  stats,
  currencySymbol,
  theme,
}) => {
  const isDark = theme === 'dark';
  const revStat = stats.find((s) => s.id === 'revenue') || stats[3];

  return (
    <div className="p-3.5 select-none space-y-3.5">
      {/* Partner Status Banner */}
      <div
        className={`p-3.5 rounded-lg border ${
          isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5]'
        }`}
      >
        <div className="flex items-center gap-2 mb-2">
          <div className="w-8 h-8 rounded-full bg-emerald-500/20 text-emerald-500 flex items-center justify-center">
            <CheckCircle2 size={18} />
          </div>
          <div>
            <div className="text-[13px] font-bold">You're a YouTube Partner</div>
            <div className="text-[11px] text-[#606060] dark:text-[#aaaaaa]">
              Active & in good standing
            </div>
          </div>
        </div>

        {/* Estimated Revenue */}
        <div className="mt-3 pt-3 border-t border-black/5 dark:border-white/5 flex justify-between items-center">
          <div>
            <div className="text-[11px] text-[#606060] dark:text-[#aaaaaa]">
              Estimated revenue (last 28d)
            </div>
            <div className="text-[20px] font-black tracking-tight text-emerald-600 dark:text-emerald-400">
              {revStat?.value}
            </div>
          </div>
          <div className="text-[11px] text-[#00a152] font-semibold flex items-center gap-0.5">
            <TrendingUp size={13} />
            <span>On track</span>
          </div>
        </div>
      </div>

      {/* Ways to Earn Cards */}
      <div className="text-[13px] font-bold px-1">Ways to earn</div>
      <div className="space-y-2.5">
        {[
          {
            icon: <PlayCircle size={18} className="text-red-500" />,
            title: 'Watch Page Ads',
            desc: 'Earn from ads and YouTube Premium on the Watch Page',
            status: 'Active',
            badgeColor: 'text-emerald-500 bg-emerald-500/10',
          },
          {
            icon: <PlayCircle size={18} className="text-orange-500" />,
            title: 'Shorts Feed Ads',
            desc: 'Earn from ads and YouTube Premium in the Shorts Feed',
            status: 'Active',
            badgeColor: 'text-emerald-500 bg-emerald-500/10',
          },
          {
            icon: <HeartHandshake size={18} className="text-purple-500" />,
            title: 'Memberships',
            desc: 'Create a fan club of members paying monthly subscriptions',
            status: 'Active (284 members)',
            badgeColor: 'text-purple-400 bg-purple-500/10',
          },
          {
            icon: <Gift size={18} className="text-pink-500" />,
            title: 'Supers & Super Thanks',
            desc: 'Engage with fans who show support with one-time purchases',
            status: 'Active',
            badgeColor: 'text-emerald-500 bg-emerald-500/10',
          },
          {
            icon: <ShoppingBag size={18} className="text-blue-500" />,
            title: 'Shopping',
            desc: 'Share products from your own store across your videos',
            status: 'Setup',
            badgeColor: 'text-blue-400 bg-blue-500/10',
          },
        ].map((item, i) => (
          <div
            key={i}
            className={`p-3 rounded-lg border flex items-center justify-between ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5]'
            }`}
          >
            <div className="flex items-start gap-3">
              <div className="mt-0.5">{item.icon}</div>
              <div>
                <div className="text-[12.5px] font-bold">{item.title}</div>
                <div className="text-[11px] text-[#606060] dark:text-[#aaaaaa] line-clamp-1 max-w-[200px]">
                  {item.desc}
                </div>
              </div>
            </div>
            <div className="flex items-center gap-1.5">
              <span className={`text-[10.5px] font-bold px-2 py-0.5 rounded-full ${item.badgeColor}`}>
                {item.status}
              </span>
              <ChevronRight size={14} className="text-[#888]" />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
