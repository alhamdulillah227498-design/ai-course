import React from 'react';
import { DeviceFrameStyle, AppTheme } from '../types';
import { Wifi, Battery, Signal } from 'lucide-react';

interface PhoneFrameProps {
  children: React.ReactNode;
  frameStyle: DeviceFrameStyle;
  theme: AppTheme;
  currentTime: string;
  batteryLevel: number;
  containerRef?: React.RefObject<HTMLDivElement | null>;
}

export const PhoneFrame: React.FC<PhoneFrameProps> = ({
  children,
  frameStyle,
  theme,
  currentTime,
  batteryLevel,
  containerRef,
}) => {
  const isDark = theme === 'dark';

  if (frameStyle === 'full') {
    return (
      <div
        ref={containerRef}
        className={`w-full max-w-[430px] mx-auto min-h-[760px] shadow-2xl transition-colors ${
          isDark ? 'bg-[#0f0f0f] text-white' : 'bg-white text-black'
        }`}
      >
        {children}
      </div>
    );
  }

  if (frameStyle === 'borderless') {
    return (
      <div
        ref={containerRef}
        className={`w-full max-w-[390px] mx-auto rounded-2xl overflow-hidden shadow-2xl border transition-colors ${
          isDark
            ? 'bg-[#0f0f0f] text-white border-zinc-800 shadow-black/80'
            : 'bg-white text-black border-zinc-200 shadow-zinc-400/30'
        }`}
      >
        {children}
      </div>
    );
  }

  // iPhone 16 Pro / Modern Smartphone Frame
  return (
    <div className="relative mx-auto my-1">
      {/* Outer Phone Bezel */}
      <div
        ref={containerRef}
        className={`relative w-[385px] sm:w-[390px] h-[844px] rounded-[50px] p-[10px] shadow-2xl transition-all select-none border-[4px] ${
          isDark
            ? 'bg-[#1e1e1e] border-[#383838] shadow-[0_25px_60px_-15px_rgba(0,0,0,0.9)]'
            : 'bg-[#e5e5e7] border-[#d1d1d6] shadow-[0_25px_60px_-15px_rgba(0,0,0,0.35)]'
        }`}
      >
        {/* Inner Phone Screen */}
        <div
          className={`w-full h-full rounded-[40px] overflow-hidden flex flex-col relative transition-colors ${
            isDark ? 'bg-[#0f0f0f] text-white' : 'bg-white text-black'
          }`}
        >
          {/* iOS Top Status Bar */}
          <div
            className={`flex items-center justify-between px-6 pt-3 pb-1 z-40 select-none text-[13px] font-semibold tracking-tight ${
              isDark ? 'text-white' : 'text-black'
            }`}
          >
            {/* Clock Time */}
            <span className="w-12 text-left font-medium">{currentTime || '9:41'}</span>

            {/* Dynamic Island Pill */}
            <div className="w-[100px] h-[26px] bg-black rounded-full flex items-center justify-between px-2.5 mx-auto -mt-1 shadow-xs border border-white/5">
              <div className="w-2.5 h-2.5 rounded-full bg-[#111] border border-zinc-800" />
              <div className="w-2.5 h-2.5 rounded-full bg-[#0a2540] border border-blue-950/60" />
            </div>

            {/* Status Icons: Signal, WiFi, Battery */}
            <div className="w-12 flex items-center justify-end gap-1.5 text-current">
              <Signal size={13} strokeWidth={2.4} />
              <Wifi size={13} strokeWidth={2.4} />
              <div className="flex items-center gap-0.5">
                <span className="text-[10px] font-bold">{batteryLevel}%</span>
                <div className="w-5 h-2.5 rounded-[3px] border border-current p-[1px] flex items-center">
                  <div
                    className="h-full bg-current rounded-[1px] transition-all"
                    style={{ width: `${Math.min(100, Math.max(10, batteryLevel))}%` }}
                  />
                </div>
              </div>
            </div>
          </div>

          {/* App Scrollable Content */}
          <div className="flex-1 overflow-y-auto custom-scrollbar relative flex flex-col justify-between">
            <div>{children}</div>

            {/* iOS Home Indicator Bar */}
            <div className="w-full flex justify-center py-2 pb-1 bg-transparent sticky bottom-0 pointer-events-none z-40">
              <div
                className={`w-32 h-1 rounded-full ${
                  isDark ? 'bg-zinc-600/70' : 'bg-zinc-400/80'
                }`}
              />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
