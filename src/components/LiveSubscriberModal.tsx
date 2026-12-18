import React, { useState, useEffect } from 'react';
import { ChannelProfile, AppTheme } from '../types';
import { X, Users, Sparkles, TrendingUp, Trophy, ArrowUp, RefreshCw } from 'lucide-react';
import confetti from 'canvas-confetti';

interface LiveSubscriberModalProps {
  isOpen: boolean;
  channel: ChannelProfile;
  theme: AppTheme;
  onClose: () => void;
  onUpdateSubscribers: (newCount: string) => void;
}

export const LiveSubscriberModal: React.FC<LiveSubscriberModalProps> = ({
  isOpen,
  channel,
  theme,
  onClose,
  onUpdateSubscribers,
}) => {
  const [subscribersStr, setSubscribersStr] = useState(channel.subscribers);
  const [isLivePulsing, setIsLivePulsing] = useState(true);

  useEffect(() => {
    setSubscribersStr(channel.subscribers);
  }, [channel.subscribers]);

  if (!isOpen) return null;

  const isDark = theme === 'dark';

  const triggerCelebration = () => {
    confetti({
      particleCount: 80,
      spread: 70,
      origin: { y: 0.6 },
    });
  };

  const handleQuickAdd = (delta: number) => {
    // Parse numeric value
    let rawNum = parseFloat(subscribersStr.replace(/[^0-9.]/g, '')) || 0;
    if (subscribersStr.toUpperCase().includes('M')) {
      rawNum = rawNum * 1000000;
    } else if (subscribersStr.toUpperCase().includes('K')) {
      rawNum = rawNum * 1000;
    } else {
      rawNum = parseFloat(subscribersStr.replace(/,/g, '')) || 0;
    }

    const nextNum = Math.max(0, Math.round(rawNum + delta));
    let formatted = nextNum.toLocaleString();

    if (nextNum >= 1000000) {
      formatted = (nextNum / 1000000).toFixed(2).replace(/\.00$/, '') + 'M';
    } else if (nextNum >= 10000) {
      formatted = (nextNum / 1000).toFixed(1).replace(/\.0$/, '') + 'K';
    }

    setSubscribersStr(formatted);
    onUpdateSubscribers(formatted);
    triggerCelebration();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-xs animate-in fade-in">
      <div
        className={`w-full max-w-md rounded-2xl shadow-2xl overflow-hidden border ${
          isDark
            ? 'bg-[#181818] border-[#333333] text-white'
            : 'bg-white border-[#e5e5e5] text-zinc-900'
        }`}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-zinc-200 dark:border-zinc-800">
          <div className="flex items-center gap-2">
            <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 animate-pulse" />
            <h2 className="text-sm font-bold tracking-wider uppercase">Live Subscriber Count</h2>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-full hover:bg-zinc-200 dark:hover:bg-zinc-800 transition-colors"
          >
            <X size={18} />
          </button>
        </div>

        {/* Live Display Card */}
        <div className="p-6 text-center space-y-6">
          {/* Avatar & Channel */}
          <div className="flex flex-col items-center">
            <div className="w-16 h-16 rounded-full overflow-hidden border-2 border-red-600 shadow-md mb-2">
              <img
                src={channel.logoUrl}
                alt={channel.name}
                className="w-full h-full object-cover"
                crossOrigin="anonymous"
              />
            </div>
            <h3 className="text-base font-bold">{channel.name}</h3>
            <span className="text-xs text-zinc-500 dark:text-zinc-400">{channel.handle}</span>
          </div>

          {/* Big Live Number */}
          <div className="py-4 px-6 rounded-xl bg-zinc-100 dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800 shadow-inner">
            <div className="flex items-center justify-center gap-2 mb-1">
              <span className="text-xs font-semibold uppercase tracking-widest text-emerald-600 dark:text-emerald-400 flex items-center gap-1">
                <span className="w-2 h-2 rounded-full bg-emerald-500 animate-ping" />
                UPDATING LIVE
              </span>
            </div>
            <div className="text-4xl sm:text-5xl font-black tracking-tight font-mono text-zinc-900 dark:text-white">
              {subscribersStr}
            </div>
            <p className="text-xs text-zinc-500 dark:text-zinc-400 mt-1">Subscribers</p>
          </div>

          {/* Quick Boost & Milestone Actions */}
          <div className="space-y-2">
            <p className="text-xs font-semibold text-zinc-500 uppercase tracking-wider">
              Quick Subscriber Simulation
            </p>
            <div className="grid grid-cols-3 gap-2">
              <button
                onClick={() => handleQuickAdd(100)}
                className="px-3 py-2 rounded-lg bg-zinc-200 dark:bg-zinc-800 hover:bg-zinc-300 dark:hover:bg-zinc-700 text-xs font-bold transition-all active:scale-95 cursor-pointer"
              >
                +100 Subs
              </button>
              <button
                onClick={() => handleQuickAdd(1000)}
                className="px-3 py-2 rounded-lg bg-zinc-200 dark:bg-zinc-800 hover:bg-zinc-300 dark:hover:bg-zinc-700 text-xs font-bold transition-all active:scale-95 cursor-pointer"
              >
                +1,000 Subs
              </button>
              <button
                onClick={() => handleQuickAdd(10000)}
                className="px-3 py-2 rounded-lg bg-red-600/15 text-red-600 dark:text-red-400 hover:bg-red-600/25 text-xs font-bold transition-all active:scale-95 cursor-pointer"
              >
                +10K Viral 🚀
              </button>
            </div>
          </div>

          {/* Celebrate button */}
          <button
            onClick={triggerCelebration}
            className="w-full flex items-center justify-center gap-2 py-2.5 rounded-full bg-gradient-to-r from-red-600 to-amber-600 text-white text-xs font-bold shadow-lg hover:opacity-95 transition-all cursor-pointer"
          >
            <Sparkles size={15} />
            <span>Celebrate Milestone</span>
          </button>
        </div>
      </div>
    </div>
  );
};
