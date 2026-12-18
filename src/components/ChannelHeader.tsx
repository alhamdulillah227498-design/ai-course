import React from 'react';
import { ChannelProfile, AppTheme } from '../types';
import { BadgeCheck, Edit3 } from 'lucide-react';

interface ChannelHeaderProps {
  channel: ChannelProfile;
  theme: AppTheme;
  onEdit: () => void;
}

export const ChannelHeader: React.FC<ChannelHeaderProps> = ({
  channel,
  theme,
  onEdit,
}) => {
  const isDark = theme === 'dark';

  const getInitials = (name: string) => {
    return (name || 'MA')
      .trim()
      .split(/\s+/)
      .map((w) => w[0] || '')
      .join('')
      .slice(0, 2)
      .toUpperCase() || 'MA';
  };

  return (
    <div
      id="channel-header-section"
      onClick={onEdit}
      className={`px-4 pt-3 pb-3 flex items-center gap-4 cursor-pointer group transition-colors select-none ${
        isDark ? 'hover:bg-zinc-900/60' : 'hover:bg-zinc-50'
      }`}
      title="Click to edit channel details"
    >
      {/* Big Channel Round Avatar */}
      <div className="relative flex-shrink-0">
        <div className="w-[66px] h-[66px] rounded-full overflow-hidden shadow-xs border border-black/5 dark:border-white/5">
          {channel.logoUrl ? (
            <img
              src={channel.logoUrl}
              alt={channel.name}
              className="w-full h-full object-cover"
              crossOrigin="anonymous"
              onError={(e) => {
                (e.target as HTMLElement).style.display = 'none';
              }}
            />
          ) : (
            <div
              className="w-full h-full flex items-center justify-center text-[24px] font-bold text-white shadow-inner"
              style={{ backgroundColor: channel.logoColor || '#2b5c8f' }}
            >
              {getInitials(channel.name)}
            </div>
          )}
        </div>
        <div className="absolute -bottom-0.5 -right-0.5 w-5 h-5 rounded-full bg-zinc-800 text-white flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity text-[10px] shadow-sm">
          <Edit3 size={11} />
        </div>
      </div>

      {/* Channel Text Info */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-1.5">
          <h1
            id="channel-name-display"
            className={`text-[17px] font-bold truncate leading-tight tracking-tight ${
              isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
            }`}
          >
            {channel.name}
          </h1>
          {channel.verified && (
            <span title="Verified Channel">
              <BadgeCheck
                size={16}
                className={isDark ? 'text-zinc-400 fill-zinc-400/20' : 'text-zinc-600 fill-zinc-600/20'}
              />
            </span>
          )}
        </div>

        <div
          id="channel-subs-display"
          className={`text-[25px] font-bold tracking-tight leading-tight my-0.5 ${
            isDark ? 'text-white' : 'text-[#0f0f0f]'
          }`}
          style={{ fontFamily: "'Roboto', 'YouTube Sans', sans-serif" }}
        >
          {channel.subscribers}
        </div>

        <div className="text-[13px] text-[#606060] dark:text-[#aaaaaa] font-normal leading-none">
          {channel.subscribersSubtext || 'Total subscribers'}
        </div>
      </div>
    </div>
  );
};
