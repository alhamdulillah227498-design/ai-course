import React from 'react';
import { StudioPreset, AppTheme, DeviceFrameStyle } from '../types';
import {
  Download,
  Moon,
  Sun,
  Smartphone,
  Layers,
  Sparkles,
  RefreshCw,
  Copy,
  Check,
  Trophy,
} from 'lucide-react';
import confetti from 'canvas-confetti';

interface ControlPanelProps {
  presets: StudioPreset[];
  activePresetId: string;
  onSelectPreset: (preset: StudioPreset) => void;
  theme: AppTheme;
  onToggleTheme: () => void;
  deviceFrame: DeviceFrameStyle;
  onChangeDeviceFrame: (frame: DeviceFrameStyle) => void;
  currencySymbol: string;
  onChangeCurrency: (symbol: string) => void;
  batteryLevel: number;
  onChangeBattery: (level: number) => void;
  currentTime: string;
  onChangeTime: (time: string) => void;
  onExportImage: () => void;
  onCopyImage: () => void;
  isExporting: boolean;
  copied: boolean;
  onReset: () => void;
  onOpenChannelModal: () => void;
  onOpenVideoModal: () => void;
}

export const ControlPanel: React.FC<ControlPanelProps> = ({
  presets,
  activePresetId,
  onSelectPreset,
  theme,
  onToggleTheme,
  deviceFrame,
  onChangeDeviceFrame,
  currencySymbol,
  onChangeCurrency,
  batteryLevel,
  onChangeBattery,
  currentTime,
  onChangeTime,
  onExportImage,
  onCopyImage,
  isExporting,
  copied,
  onReset,
  onOpenChannelModal,
  onOpenVideoModal,
}) => {
  const isDark = theme === 'dark';

  const triggerCelebration = () => {
    confetti({
      particleCount: 100,
      spread: 70,
      origin: { y: 0.6 },
      colors: ['#ff0000', '#ffffff', '#ffd700', '#2ba640'],
    });
  };

  return (
    <aside className="w-full lg:w-80 bg-zinc-900 border border-zinc-800 rounded-2xl p-4 text-white shadow-xl space-y-4 select-none">
      {/* Header */}
      <div className="flex items-center justify-between pb-3 border-b border-zinc-800">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-red-600 flex items-center justify-center font-black text-xs text-white">
            YT
          </div>
          <div>
            <h2 className="text-sm font-bold leading-none">Studio Studio Mockup</h2>
            <p className="text-[11px] text-zinc-400 mt-0.5">Interactive Creator Studio</p>
          </div>
        </div>

        {/* Dark/Light toggle */}
        <button
          onClick={onToggleTheme}
          className="p-1.5 rounded-lg bg-zinc-800 hover:bg-zinc-700 text-zinc-200 cursor-pointer transition-colors"
          title={`Switch to ${isDark ? 'Light' : 'Dark'} Mode`}
        >
          {isDark ? <Sun size={16} className="text-amber-400" /> : <Moon size={16} />}
        </button>
      </div>

      {/* Primary Actions: Download PNG & Copy */}
      <div className="space-y-2">
        <button
          onClick={onExportImage}
          disabled={isExporting}
          className="w-full py-2.5 px-3 rounded-xl bg-gradient-to-r from-red-600 to-red-700 hover:from-red-500 hover:to-red-600 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg shadow-red-950/40 cursor-pointer transition-all active:scale-[0.98] disabled:opacity-50"
        >
          <Download size={15} />
          <span>{isExporting ? 'Exporting HD PNG...' : 'Download Mockup PNG'}</span>
        </button>

        <div className="flex gap-2">
          <button
            onClick={onCopyImage}
            className="flex-1 py-1.5 px-2.5 rounded-lg bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-semibold flex items-center justify-center gap-1.5 cursor-pointer transition-colors"
          >
            {copied ? <Check size={13} className="text-emerald-400" /> : <Copy size={13} />}
            <span>{copied ? 'Copied!' : 'Copy Image'}</span>
          </button>

          <button
            onClick={triggerCelebration}
            className="py-1.5 px-2.5 rounded-lg bg-amber-500/10 hover:bg-amber-500/20 text-amber-300 text-xs font-semibold flex items-center gap-1 cursor-pointer transition-colors border border-amber-500/20"
            title="Celebrate Milestone!"
          >
            <Trophy size={13} />
            <span>Celebrate</span>
          </button>
        </div>
      </div>

      {/* Quick Edit Buttons */}
      <div className="p-3 bg-zinc-800/60 rounded-xl border border-zinc-700/60 space-y-2">
        <span className="text-[11px] font-bold text-zinc-400 uppercase tracking-wider">Quick Edit</span>
        <div className="grid grid-cols-2 gap-2">
          <button
            onClick={onOpenChannelModal}
            className="py-1.5 px-2 bg-zinc-800 hover:bg-zinc-700 rounded-lg text-xs font-medium text-center truncate cursor-pointer transition-colors"
          >
            ✏️ Channel Data
          </button>
          <button
            onClick={onOpenVideoModal}
            className="py-1.5 px-2 bg-zinc-800 hover:bg-zinc-700 rounded-lg text-xs font-medium text-center truncate cursor-pointer transition-colors"
          >
            🎬 Video Metrics
          </button>
        </div>
      </div>

      {/* Preset Channel Templates */}
      <div className="space-y-1.5">
        <label className="text-[11px] font-bold text-zinc-400 uppercase tracking-wider">
          Channel Presets
        </label>
        <div className="space-y-1 max-h-48 overflow-y-auto custom-scrollbar pr-1">
          {presets.map((preset) => (
            <button
              key={preset.id}
              onClick={() => onSelectPreset(preset)}
              className={`w-full p-2 rounded-xl text-left flex items-center gap-2.5 transition-all cursor-pointer border ${
                activePresetId === preset.id
                  ? 'bg-red-600/15 border-red-500 text-white'
                  : 'bg-zinc-800/40 border-zinc-700/40 hover:bg-zinc-800 text-zinc-300'
              }`}
            >
              <span className="text-base">{preset.icon}</span>
              <div className="flex-1 min-w-0">
                <div className="text-xs font-bold truncate">{preset.name}</div>
                <div className="text-[10px] text-zinc-400 truncate">{preset.description}</div>
              </div>
            </button>
          ))}
        </div>
      </div>

      {/* Frame Style & Currency */}
      <div className="space-y-3 pt-1 border-t border-zinc-800">
        <div>
          <label className="text-[11px] font-bold text-zinc-400 uppercase tracking-wider mb-1.5 block">
            Device Mockup Frame
          </label>
          <div className="grid grid-cols-3 gap-1.5 text-xs">
            {[
              { id: 'iphone16', label: 'iPhone 16' },
              { id: 'borderless', label: 'Card' },
              { id: 'full', label: 'Full App' },
            ].map((f) => (
              <button
                key={f.id}
                onClick={() => onChangeDeviceFrame(f.id as DeviceFrameStyle)}
                className={`py-1.5 rounded-lg font-medium transition-colors cursor-pointer border ${
                  deviceFrame === f.id
                    ? 'bg-white text-black font-bold border-white'
                    : 'bg-zinc-800 border-zinc-700 text-zinc-300 hover:bg-zinc-700'
                }`}
              >
                {f.label}
              </button>
            ))}
          </div>
        </div>

        {/* Currency Selector */}
        <div>
          <label className="text-[11px] font-bold text-zinc-400 uppercase tracking-wider mb-1.5 block">
            Currency Symbol
          </label>
          <div className="flex gap-1.5">
            {['US$', '$', '€', '£', '₹', '¥'].map((curr) => (
              <button
                key={curr}
                onClick={() => onChangeCurrency(curr)}
                className={`flex-1 py-1 rounded-lg text-xs font-bold border transition-colors cursor-pointer ${
                  currencySymbol === curr
                    ? 'bg-red-600 border-red-500 text-white'
                    : 'bg-zinc-800 border-zinc-700 text-zinc-300 hover:bg-zinc-700'
                }`}
              >
                {curr}
              </button>
            ))}
          </div>
        </div>

        {/* Status Bar Customizers */}
        <div className="grid grid-cols-2 gap-2 pt-1">
          <div>
            <label className="text-[10px] text-zinc-400 mb-0.5 block">Status Time</label>
            <input
              type="text"
              value={currentTime}
              onChange={(e) => onChangeTime(e.target.value)}
              className="w-full bg-zinc-800 border border-zinc-700 rounded px-2 py-1 text-xs text-white text-center font-mono"
            />
          </div>

          <div>
            <label className="text-[10px] text-zinc-400 mb-0.5 block">Battery ({batteryLevel}%)</label>
            <input
              type="range"
              min={10}
              max={100}
              value={batteryLevel}
              onChange={(e) => onChangeBattery(parseInt(e.target.value, 10))}
              className="w-full accent-red-500 cursor-pointer mt-1.5"
            />
          </div>
        </div>
      </div>

      {/* Reset */}
      <div className="pt-2 border-t border-zinc-800 flex justify-between items-center text-xs text-zinc-500">
        <button
          onClick={onReset}
          className="flex items-center gap-1 hover:text-zinc-300 cursor-pointer"
        >
          <RefreshCw size={12} /> Reset to Original
        </button>
        <span className="text-[10px]">YouTube Studio UI 2026</span>
      </div>
    </aside>
  );
};
