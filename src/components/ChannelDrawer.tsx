import React from 'react';
import { ChannelProfile, StudioPreset, AppTheme } from '../types';
import {
  X,
  Users,
  Moon,
  Sun,
  DollarSign,
  Settings,
  Shield,
  HelpCircle,
  LogOut,
  Check,
  Sparkles,
  Edit3,
} from 'lucide-react';

interface ChannelDrawerProps {
  isOpen: boolean;
  channel: ChannelProfile;
  presets: StudioPreset[];
  activePresetId: string;
  theme: AppTheme;
  currencySymbol: string;
  onClose: () => void;
  onSelectPreset: (preset: StudioPreset) => void;
  onToggleTheme: () => void;
  onChangeCurrency: (symbol: string) => void;
  onOpenEditModal: () => void;
  onOpenLiveSubscribers: () => void;
  onOpenInstallAndroid?: () => void;
}

export const ChannelDrawer: React.FC<ChannelDrawerProps> = ({
  isOpen,
  channel,
  presets,
  activePresetId,
  theme,
  currencySymbol,
  onClose,
  onSelectPreset,
  onToggleTheme,
  onChangeCurrency,
  onOpenEditModal,
  onOpenLiveSubscribers,
  onOpenInstallAndroid,
}) => {
  if (!isOpen) return null;

  const isDark = theme === 'dark';

  const currencies = [
    { label: 'US Dollar ($)', symbol: 'US$' },
    { label: 'Indian Rupee (₹)', symbol: '₹' },
    { label: 'Euro (€)', symbol: '€' },
    { label: 'British Pound (£)', symbol: '£' },
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-end sm:items-center justify-center sm:p-4 bg-black/75 backdrop-blur-xs animate-in fade-in">
      <div
        className={`w-full max-w-md rounded-t-2xl sm:rounded-2xl shadow-2xl overflow-hidden border ${
          isDark
            ? 'bg-[#181818] border-[#333333] text-white'
            : 'bg-white border-[#e5e5e5] text-zinc-900'
        } max-h-[85vh] flex flex-col`}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-zinc-200 dark:border-zinc-800">
          <h2 className="text-base font-bold">Studio Account & Settings</h2>
          <button
            onClick={onClose}
            className="p-1.5 rounded-full hover:bg-zinc-200 dark:hover:bg-zinc-800 transition-colors"
          >
            <X size={18} />
          </button>
        </div>

        <div className="p-5 space-y-5 overflow-y-auto flex-1">
          {/* Current Active Channel Profile Card */}
          <div className="p-4 rounded-xl bg-zinc-100 dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="w-12 h-12 rounded-full overflow-hidden border border-zinc-300 dark:border-zinc-700 relative flex-shrink-0">
                <img
                  src={channel.logoUrl}
                  alt={channel.name}
                  className="w-full h-full object-cover"
                  crossOrigin="anonymous"
                />
              </div>
              <div className="min-w-0">
                <h3 className="text-sm font-bold truncate">{channel.name}</h3>
                <p className="text-xs text-zinc-500 truncate">{channel.handle}</p>
                <p className="text-xs font-semibold text-red-600 dark:text-red-400 mt-0.5">
                  {channel.subscribers} Subscribers
                </p>
              </div>
            </div>
            <button
              onClick={() => {
                onClose();
                onOpenEditModal();
              }}
              className="p-2 rounded-lg bg-zinc-200 dark:bg-zinc-800 hover:bg-zinc-300 dark:hover:bg-zinc-700 text-xs font-semibold flex items-center gap-1 cursor-pointer transition-colors"
              title="Edit channel details"
            >
              <Edit3 size={13} />
              <span>Edit</span>
            </button>
          </div>

          {/* Quick Actions */}
          <div className="grid grid-cols-2 gap-2">
            <button
              onClick={() => {
                onClose();
                onOpenLiveSubscribers();
              }}
              className="flex items-center gap-2 p-3 rounded-xl bg-red-600/10 text-red-600 dark:text-red-400 hover:bg-red-600/20 text-xs font-bold transition-colors cursor-pointer border border-red-600/20"
            >
              <Users size={16} />
              <span>Live Sub Count</span>
            </button>

            <button
              onClick={onToggleTheme}
              className="flex items-center gap-2 p-3 rounded-xl bg-zinc-100 dark:bg-zinc-800/80 hover:bg-zinc-200 dark:hover:bg-zinc-800 text-xs font-bold transition-colors cursor-pointer border border-zinc-200 dark:border-zinc-700"
            >
              {isDark ? <Sun size={16} className="text-amber-400" /> : <Moon size={16} />}
              <span>{isDark ? 'Light Theme' : 'Dark Theme'}</span>
            </button>
          </div>

          {/* Android PWA Install Action Banner */}
          {onOpenInstallAndroid && (
            <button
              onClick={() => {
                onClose();
                onOpenInstallAndroid();
              }}
              className="w-full p-3 rounded-xl bg-gradient-to-r from-red-600 to-red-700 hover:from-red-500 hover:to-red-600 text-white flex items-center justify-between text-xs font-bold shadow-md cursor-pointer transition-all active:scale-[0.98]"
            >
              <div className="flex items-center gap-2.5">
                <span className="text-base">📲</span>
                <div className="text-left">
                  <div>Install App on Android</div>
                  <div className="text-[10.5px] font-normal text-red-100">
                    Add to home screen / Standalone full-screen app
                  </div>
                </div>
              </div>
              <span className="px-2 py-0.5 rounded bg-white/20 text-[11px] font-bold">Install</span>
            </button>
          )}

          {/* Switch Channel Presets */}
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 mb-2">
              Switch Channel
            </label>
            <div className="space-y-1.5">
              {presets.map((preset) => (
                <button
                  key={preset.id}
                  onClick={() => {
                    onSelectPreset(preset);
                    onClose();
                  }}
                  className={`w-full flex items-center justify-between p-3 rounded-xl border text-left transition-all cursor-pointer ${
                    activePresetId === preset.id
                      ? 'border-red-600 bg-red-600/5 dark:bg-red-600/10'
                      : 'border-zinc-200 dark:border-zinc-800 hover:bg-zinc-50 dark:hover:bg-zinc-900'
                  }`}
                >
                  <div className="flex items-center gap-3">
                    <img
                      src={preset.channel.logoUrl}
                      alt={preset.name}
                      className="w-8 h-8 rounded-full object-cover"
                      crossOrigin="anonymous"
                    />
                    <div>
                      <h4 className="text-xs font-bold">{preset.name}</h4>
                      <p className="text-[11px] text-zinc-500">{preset.channel.subscribers} subs</p>
                    </div>
                  </div>
                  {activePresetId === preset.id && (
                    <span className="w-5 h-5 rounded-full bg-red-600 text-white flex items-center justify-center text-xs">
                      <Check size={12} strokeWidth={3} />
                    </span>
                  )}
                </button>
              ))}
            </div>
          </div>

          {/* Currency Selector */}
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 mb-2">
              Studio Currency
            </label>
            <div className="grid grid-cols-2 gap-2">
              {currencies.map((c) => (
                <button
                  key={c.symbol}
                  onClick={() => onChangeCurrency(c.symbol)}
                  className={`p-2.5 rounded-lg border text-xs font-semibold text-left flex items-center justify-between cursor-pointer transition-all ${
                    currencySymbol === c.symbol
                      ? 'border-red-600 bg-red-600/10 text-red-600 dark:text-red-400 font-bold'
                      : 'border-zinc-200 dark:border-zinc-800 hover:bg-zinc-50 dark:hover:bg-zinc-900'
                  }`}
                >
                  <span>{c.label}</span>
                  {currencySymbol === c.symbol && <Check size={13} strokeWidth={3} />}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Footer info */}
        <div className="p-3 text-center border-t border-zinc-200 dark:border-zinc-800 bg-zinc-50 dark:bg-zinc-900/50">
          <p className="text-[11px] text-zinc-500">
            YouTube Studio v24.32 • Google LLC
          </p>
        </div>
      </div>
    </div>
  );
};
