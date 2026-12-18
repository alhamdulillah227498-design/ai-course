import React from 'react';
import { StudioTab, AppTheme } from '../types';
import { PlaySquare, BarChart2, Users, DollarSign } from 'lucide-react';

interface BottomNavProps {
  activeTab: StudioTab;
  onChangeTab: (tab: StudioTab) => void;
  theme: AppTheme;
}

export const BottomNav: React.FC<BottomNavProps> = ({
  activeTab,
  onChangeTab,
  theme,
}) => {
  const isDark = theme === 'dark';

  return (
    <nav
      id="studio-bottom-nav"
      className={`sticky bottom-0 z-30 flex items-center justify-around border-t transition-colors select-none ${
        isDark
          ? 'bg-[#0f0f0f] border-[#272727]'
          : 'bg-white border-[#e0e0e0]'
      }`}
    >
      {/* 1. Dashboard */}
      <button
        onClick={() => onChangeTab('dashboard')}
        className={`flex-1 flex flex-col items-center py-2 px-1 cursor-pointer transition-colors ${
          activeTab === 'dashboard'
            ? 'text-[#ff0000]'
            : isDark
            ? 'text-[#aaaaaa] hover:text-zinc-200'
            : 'text-[#606060] hover:text-zinc-800'
        }`}
      >
        <div className="w-5 h-5 flex items-center justify-center">
          <div className="grid grid-cols-2 gap-[2px] w-[18px] h-[18px]">
            <span className={`rounded-[1.5px] ${activeTab === 'dashboard' ? 'bg-[#ff0000]' : isDark ? 'bg-[#aaaaaa]' : 'bg-[#606060]'}`} />
            <span className={`rounded-[1.5px] ${activeTab === 'dashboard' ? 'bg-[#ff0000]' : isDark ? 'bg-[#aaaaaa]' : 'bg-[#606060]'}`} />
            <span className={`rounded-[1.5px] ${activeTab === 'dashboard' ? 'bg-[#ff0000]' : isDark ? 'bg-[#aaaaaa]' : 'bg-[#606060]'}`} />
            <span className={`rounded-[1.5px] ${activeTab === 'dashboard' ? 'bg-[#ff0000]' : isDark ? 'bg-[#aaaaaa]' : 'bg-[#606060]'}`} />
          </div>
        </div>
        <span className="text-[10px] font-medium mt-1 leading-none tracking-tight">
          Dashboard
        </span>
      </button>

      {/* 2. Content */}
      <button
        onClick={() => onChangeTab('content')}
        className={`flex-1 flex flex-col items-center py-2 px-1 cursor-pointer transition-colors ${
          activeTab === 'content'
            ? 'text-[#ff0000]'
            : isDark
            ? 'text-[#aaaaaa] hover:text-zinc-200'
            : 'text-[#606060] hover:text-zinc-800'
        }`}
      >
        <PlaySquare size={19} strokeWidth={activeTab === 'content' ? 2.4 : 1.9} />
        <span className="text-[10px] font-medium mt-1 leading-none tracking-tight">
          Content
        </span>
      </button>

      {/* 3. Analytics */}
      <button
        onClick={() => onChangeTab('analytics')}
        className={`flex-1 flex flex-col items-center py-2 px-1 cursor-pointer transition-colors ${
          activeTab === 'analytics'
            ? 'text-[#ff0000]'
            : isDark
            ? 'text-[#aaaaaa] hover:text-zinc-200'
            : 'text-[#606060] hover:text-zinc-800'
        }`}
      >
        <BarChart2 size={19} strokeWidth={activeTab === 'analytics' ? 2.4 : 1.9} />
        <span className="text-[10px] font-medium mt-1 leading-none tracking-tight">
          Analytics
        </span>
      </button>

      {/* 4. Community / Comments */}
      <button
        onClick={() => onChangeTab('comments')}
        className={`flex-1 flex flex-col items-center py-2 px-1 cursor-pointer transition-colors ${
          activeTab === 'comments'
            ? 'text-[#ff0000]'
            : isDark
            ? 'text-[#aaaaaa] hover:text-zinc-200'
            : 'text-[#606060] hover:text-zinc-800'
        }`}
      >
        <Users size={19} strokeWidth={activeTab === 'comments' ? 2.4 : 1.9} />
        <span className="text-[10px] font-medium mt-1 leading-none tracking-tight">
          Community
        </span>
      </button>

      {/* 5. Earn */}
      <button
        onClick={() => onChangeTab('earn')}
        className={`flex-1 flex flex-col items-center py-2 px-1 cursor-pointer transition-colors ${
          activeTab === 'earn'
            ? 'text-[#ff0000]'
            : isDark
            ? 'text-[#aaaaaa] hover:text-zinc-200'
            : 'text-[#606060] hover:text-zinc-800'
        }`}
      >
        <DollarSign size={19} strokeWidth={activeTab === 'earn' ? 2.4 : 1.9} />
        <span className="text-[10px] font-medium mt-1 leading-none tracking-tight">
          Earn
        </span>
      </button>
    </nav>
  );
};
