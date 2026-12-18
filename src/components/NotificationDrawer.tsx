import React from 'react';
import { AppTheme, ChannelProfile } from '../types';
import { X, Bell, CheckCircle2, MessageSquare, Trophy, AlertCircle, Sparkles } from 'lucide-react';

interface NotificationDrawerProps {
  isOpen: boolean;
  theme: AppTheme;
  channel: ChannelProfile;
  onClose: () => void;
  onClearAll: () => void;
}

export const NotificationDrawer: React.FC<NotificationDrawerProps> = ({
  isOpen,
  theme,
  channel,
  onClose,
  onClearAll,
}) => {
  if (!isOpen) return null;

  const isDark = theme === 'dark';

  const notifications = [
    {
      id: 'notif-1',
      icon: <Trophy size={16} className="text-amber-500" />,
      title: 'Creator Milestone Achieved! 🎉',
      body: `Congratulations on passing ${channel.subscribers} subscribers on ${channel.name}!`,
      time: '2 hours ago',
      unread: true,
    },
    {
      id: 'notif-2',
      icon: <MessageSquare size={16} className="text-blue-500" />,
      title: 'New Comment on Latest Video',
      body: 'Alex Rivera: "This explanation was so clean! Subscribed!"',
      time: '5 hours ago',
      unread: true,
    },
    {
      id: 'notif-3',
      icon: <CheckCircle2 size={16} className="text-emerald-500" />,
      title: 'Copyright Check Passed',
      body: 'Checks complete. No copyright issues were found on your recent upload.',
      time: '1 day ago',
      unread: false,
    },
    {
      id: 'notif-4',
      icon: <Sparkles size={16} className="text-purple-500" />,
      title: 'Monthly Analytics Summary Ready',
      body: 'Your channel received +48.2% more views this month compared to last period.',
      time: '2 days ago',
      unread: false,
    },
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/75 backdrop-blur-xs animate-in fade-in">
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
            <Bell size={18} className="text-red-600" />
            <h2 className="text-base font-bold">Notifications</h2>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={onClearAll}
              className="text-xs text-[#1a73e8] dark:text-[#3ea6ff] font-semibold hover:underline cursor-pointer"
            >
              Clear all
            </button>
            <button
              onClick={onClose}
              className="p-1 rounded-full hover:bg-zinc-200 dark:hover:bg-zinc-800 transition-colors"
            >
              <X size={18} />
            </button>
          </div>
        </div>

        {/* Notifications List */}
        <div className="divide-y divide-zinc-200 dark:divide-zinc-800 max-h-[60vh] overflow-y-auto">
          {notifications.map((n) => (
            <div
              key={n.id}
              className={`p-4 flex items-start gap-3 transition-colors ${
                n.unread
                  ? isDark
                    ? 'bg-zinc-900/60 hover:bg-zinc-900'
                    : 'bg-red-50/40 hover:bg-red-50/70'
                  : isDark
                  ? 'hover:bg-zinc-900/40'
                  : 'hover:bg-zinc-50'
              }`}
            >
              <div className="w-8 h-8 rounded-full bg-zinc-100 dark:bg-zinc-800 flex items-center justify-center flex-shrink-0 mt-0.5">
                {n.icon}
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between">
                  <h4 className="text-xs font-bold truncate">{n.title}</h4>
                  <span className="text-[10.5px] text-zinc-500">{n.time}</span>
                </div>
                <p className="text-xs text-zinc-600 dark:text-zinc-300 mt-1 leading-snug">
                  {n.body}
                </p>
              </div>
              {n.unread && (
                <span className="w-2 h-2 rounded-full bg-red-600 flex-shrink-0 mt-1.5" />
              )}
            </div>
          ))}
        </div>

        {/* Footer */}
        <div className="p-3 text-center border-t border-zinc-200 dark:border-zinc-800 bg-zinc-50 dark:bg-zinc-900/50">
          <p className="text-[11px] text-zinc-500">
            YouTube Studio notification center • Updates in real-time
          </p>
        </div>
      </div>
    </div>
  );
};
