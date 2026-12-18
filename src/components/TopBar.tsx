import React from 'react';
import { ChannelProfile, AppTheme } from '../types';
import { Bell, PlusCircle, Search, Sun, Moon, Smartphone } from 'lucide-react';

interface TopBarProps {
  channel: ChannelProfile;
  theme: AppTheme;
  onOpenChannelModal: () => void;
  onToggleTheme?: () => void;
  onOpenUploadModal?: () => void;
  onOpenSearchModal?: () => void;
  onOpenNotificationsModal?: () => void;
  onOpenInstallModal?: () => void;
}

export const TopBar: React.FC<TopBarProps> = ({
  channel,
  theme,
  onOpenChannelModal,
  onToggleTheme,
  onOpenUploadModal,
  onOpenSearchModal,
  onOpenNotificationsModal,
  onOpenInstallModal,
}) => {
  const isDark = theme === 'dark';

  const getInitials = (name: string) => {
    return (name || 'MC')
      .trim()
      .split(/\s+/)
      .map((w) => w[0] || '')
      .join('')
      .slice(0, 2)
      .toUpperCase() || 'MC';
  };

  return (
    <header
      id="studio-topbar"
      className={`sticky top-0 z-30 flex items-center justify-between px-4 py-2.5 transition-colors select-none ${
        isDark
          ? 'bg-[#0f0f0f] text-white'
          : 'bg-white text-[#0f0f0f]'
      }`}
    >
      {/* Brand: YouTube Red Logo + Studio */}
      <div 
        onClick={onOpenChannelModal}
        className="flex items-center gap-1.5 cursor-pointer select-none"
      >
        <div className="bg-[#ff0000] rounded-[7px] w-[28px] h-[19px] flex items-center justify-center shadow-xs">
          <div className="w-0 h-0 border-t-[4.5px] border-t-transparent border-b-[4.5px] border-b-transparent border-l-[7.5px] border-l-white ml-[2px]" />
        </div>
        <span className="text-[20px] font-bold tracking-tight font-sans text-current">
          Studio
        </span>
      </div>

      {/* Right Controls: Install Button, (+) Plus in circle, Search, Bell, Avatar */}
      <div className="flex items-center gap-2">
        {/* Install on Android Quick Chip Button */}
        {onOpenInstallModal && (
          <button
            onClick={onOpenInstallModal}
            className="flex items-center gap-1 px-2.5 py-1 rounded-full bg-red-600/10 hover:bg-red-600/20 text-red-600 dark:text-red-400 text-xs font-bold transition-all cursor-pointer border border-red-600/20 active:scale-95"
            title="Install on Android"
          >
            <Smartphone size={13} strokeWidth={2.5} />
            <span className="hidden xs:inline">Install</span>
          </button>
        )}

        {/* + Plus in Circle Icon */}
        <button
          id="topbar-create-btn"
          aria-label="Create or upload content"
          className={`p-1 rounded-full transition-colors cursor-pointer ${
            isDark ? 'text-zinc-200 hover:bg-zinc-800' : 'text-[#0f0f0f] hover:bg-zinc-100'
          }`}
          onClick={onOpenUploadModal || onOpenChannelModal}
          title="Create"
        >
          <PlusCircle size={22} strokeWidth={1.9} />
        </button>

        {/* Search button */}
        <button
          id="topbar-search-btn"
          aria-label="Search"
          className={`p-1 rounded-full transition-colors cursor-pointer ${
            isDark ? 'text-zinc-200 hover:bg-zinc-800' : 'text-[#0f0f0f] hover:bg-zinc-100'
          }`}
          onClick={onOpenSearchModal || onOpenChannelModal}
          title="Search"
        >
          <Search size={21} strokeWidth={1.9} />
        </button>

        {/* Notifications Bell */}
        <button
          id="topbar-notif-btn"
          aria-label="Notifications"
          className={`relative p-1 rounded-full transition-colors cursor-pointer ${
            isDark ? 'text-zinc-200 hover:bg-zinc-800' : 'text-[#0f0f0f] hover:bg-zinc-100'
          }`}
          onClick={onOpenNotificationsModal || onOpenChannelModal}
          title="Notifications"
        >
          <Bell size={22} strokeWidth={1.9} />
          {channel.notificationCount > 0 && (
            <span className="absolute top-0.5 right-0.5 min-w-[15px] h-[15px] px-1 bg-[#cc0000] text-white text-[9px] font-bold rounded-full flex items-center justify-center">
              {channel.notificationCount}
            </span>
          )}
        </button>

        {/* Top Channel Avatar */}
        <button
          id="topbar-avatar-btn"
          aria-label="Channel Profile"
          className="w-[28px] h-[28px] rounded-full overflow-hidden cursor-pointer flex-shrink-0 transition-transform active:scale-95 ml-0.5"
          onClick={onOpenChannelModal}
          title="Account & Settings"
        >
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
              className="w-full h-full flex items-center justify-center text-[11px] font-bold text-white"
              style={{ backgroundColor: channel.logoColor || '#2b5c8f' }}
            >
              {getInitials(channel.name)}
            </div>
          )}
        </button>
      </div>
    </header>
  );
};

