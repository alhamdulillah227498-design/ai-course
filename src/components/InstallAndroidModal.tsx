import React, { useState, useEffect } from 'react';
import {
  X,
  Smartphone,
  Download,
  Share2,
  Check,
  Copy,
  ExternalLink,
  QrCode,
  Sparkles,
  ShieldCheck,
  Zap,
  Layers,
  ArrowRight,
  HelpCircle,
} from 'lucide-react';
import { AppTheme } from '../types';

interface InstallAndroidModalProps {
  isOpen: boolean;
  onClose: () => void;
  theme: AppTheme;
  deferredPrompt: any;
  onInstallNative: () => void;
}

export const InstallAndroidModal: React.FC<InstallAndroidModalProps> = ({
  isOpen,
  onClose,
  theme,
  deferredPrompt,
  onInstallNative,
}) => {
  const [copied, setCopied] = useState(false);
  const [activeTab, setActiveTab] = useState<'direct' | 'qr' | 'guide'>('direct');
  const [installedSuccess, setInstalledSuccess] = useState(false);

  if (!isOpen) return null;

  const isDark = theme === 'dark';
  const currentUrl = typeof window !== 'undefined' ? window.location.href : 'https://youtube-studio-mobile.app';
  const qrUrl = `https://api.qrserver.com/v1/create-qr-code/?size=260x260&data=${encodeURIComponent(
    currentUrl
  )}&bgcolor=${isDark ? '181818' : 'ffffff'}&color=${isDark ? 'ffffff' : '0f0f0f'}&margin=2`;

  const handleCopyLink = () => {
    if (navigator.clipboard) {
      navigator.clipboard.writeText(currentUrl);
      setCopied(true);
      setTimeout(() => setCopied(false), 2500);
    }
  };

  const handleNativeInstall = async () => {
    if (deferredPrompt) {
      deferredPrompt.prompt();
      const { outcome } = await deferredPrompt.userChoice;
      if (outcome === 'accepted') {
        setInstalledSuccess(true);
      }
    } else {
      onInstallNative();
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-3 sm:p-4 bg-black/80 backdrop-blur-xs animate-in fade-in select-none">
      <div
        className={`w-full max-w-lg rounded-2xl shadow-2xl overflow-hidden border ${
          isDark
            ? 'bg-[#181818] border-[#303030] text-white'
            : 'bg-white border-[#e0e0e0] text-zinc-900'
        } max-h-[92vh] flex flex-col`}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-black/10 dark:border-white/10">
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-xl bg-gradient-to-br from-red-600 to-red-700 flex items-center justify-center text-white shadow-md">
              <Smartphone size={18} />
            </div>
            <div>
              <h2 className="text-base font-bold leading-tight">Install on Android</h2>
              <p className="text-[11px] text-[#606060] dark:text-[#aaaaaa]">
                YouTube Studio Mobile Web App (PWA)
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-full hover:bg-black/5 dark:hover:bg-white/10 transition-colors cursor-pointer"
          >
            <X size={18} />
          </button>
        </div>

        {/* Navigation sub-tabs */}
        <div className="flex items-center border-b border-black/10 dark:border-white/10 px-5 pt-2 gap-2 text-xs font-semibold">
          <button
            onClick={() => setActiveTab('direct')}
            className={`pb-2.5 px-2 border-b-2 transition-all cursor-pointer ${
              activeTab === 'direct'
                ? 'border-red-600 text-red-600 dark:text-red-400 font-bold'
                : 'border-transparent text-[#606060] dark:text-[#aaaaaa] hover:text-zinc-900 dark:hover:text-white'
            }`}
          >
            🚀 1-Tap Install
          </button>
          <button
            onClick={() => setActiveTab('guide')}
            className={`pb-2.5 px-2 border-b-2 transition-all cursor-pointer ${
              activeTab === 'guide'
                ? 'border-red-600 text-red-600 dark:text-red-400 font-bold'
                : 'border-transparent text-[#606060] dark:text-[#aaaaaa] hover:text-zinc-900 dark:hover:text-white'
            }`}
          >
            📱 Step-by-Step Guide
          </button>
          <button
            onClick={() => setActiveTab('qr')}
            className={`pb-2.5 px-2 border-b-2 transition-all cursor-pointer ${
              activeTab === 'qr'
                ? 'border-red-600 text-red-600 dark:text-red-400 font-bold'
                : 'border-transparent text-[#606060] dark:text-[#aaaaaa] hover:text-zinc-900 dark:hover:text-white'
            }`}
          >
            📷 Scan QR on Phone
          </button>
        </div>

        {/* Content Body */}
        <div className="p-5 space-y-4 overflow-y-auto flex-1 text-sm">
          {/* TAB 1: 1-Tap Direct Install */}
          {activeTab === 'direct' && (
            <div className="space-y-4 animate-in fade-in duration-150">
              {/* App Presentation Badge */}
              <div
                className={`p-4 rounded-xl border flex items-center gap-3.5 ${
                  isDark ? 'bg-[#222222] border-[#333333]' : 'bg-[#f7f7f7] border-[#e2e2e2]'
                }`}
              >
                <div className="w-14 h-14 rounded-2xl bg-gradient-to-br from-[#cc0000] to-[#990000] p-2 flex items-center justify-center flex-shrink-0 shadow-lg border border-red-500/30">
                  <div className="bg-white rounded-[7px] w-8 h-5 flex items-center justify-center shadow-xs">
                    <div className="w-0 h-0 border-t-[4px] border-t-transparent border-b-[4px] border-b-transparent border-l-[7px] border-l-[#cc0000] ml-[2px]" />
                  </div>
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-1.5">
                    <h3 className="font-bold text-sm leading-none">YouTube Studio</h3>
                    <span className="px-1.5 py-0.5 rounded text-[10px] font-bold bg-green-500/10 text-green-600 dark:text-green-400 border border-green-500/20">
                      PWA Verified
                    </span>
                  </div>
                  <p className="text-xs text-[#606060] dark:text-[#aaaaaa] mt-1 truncate">
                    Google LLC • YouTube Creator Suite
                  </p>
                  <div className="flex items-center gap-3 mt-1.5 text-[11px] text-[#606060] dark:text-[#aaaaaa]">
                    <span>⭐ 4.8</span>
                    <span>•</span>
                    <span>Standalone Fullscreen</span>
                    <span>•</span>
                    <span>0 MB APK Size</span>
                  </div>
                </div>
              </div>

              {/* Install Action Button */}
              <div>
                <button
                  onClick={handleNativeInstall}
                  className="w-full py-3.5 px-4 rounded-xl bg-[#cc0000] hover:bg-[#b30000] active:scale-[0.98] text-white font-bold text-sm flex items-center justify-center gap-2.5 shadow-lg shadow-red-950/40 cursor-pointer transition-all"
                >
                  <Download size={18} strokeWidth={2.5} />
                  <span>
                    {deferredPrompt
                      ? 'Install on Android Phone'
                      : 'Add to Android Home Screen'}
                  </span>
                </button>
                <p className="text-center text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mt-2">
                  Opens in full-screen standalone mode without Chrome browser search bar!
                </p>
              </div>

              {/* Native App Features list */}
              <div className="grid grid-cols-2 gap-2 pt-1">
                <div
                  className={`p-3 rounded-xl border ${
                    isDark ? 'bg-[#202020] border-[#2e2e2e]' : 'bg-[#fafafa] border-[#e8e8e8]'
                  }`}
                >
                  <div className="flex items-center gap-2 text-red-500 font-semibold text-xs mb-1">
                    <Zap size={14} />
                    <span>Instant Launch</span>
                  </div>
                  <p className="text-[11.5px] text-[#606060] dark:text-[#888888] leading-tight">
                    Opens directly from your Android phone's App Drawer like an APK.
                  </p>
                </div>

                <div
                  className={`p-3 rounded-xl border ${
                    isDark ? 'bg-[#202020] border-[#2e2e2e]' : 'bg-[#fafafa] border-[#e8e8e8]'
                  }`}
                >
                  <div className="flex items-center gap-2 text-emerald-500 font-semibold text-xs mb-1">
                    <ShieldCheck size={14} />
                    <span>Always Updated</span>
                  </div>
                  <p className="text-[11.5px] text-[#606060] dark:text-[#888888] leading-tight">
                    Never requires manual Play Store APK updates. Automatically stays fresh.
                  </p>
                </div>
              </div>

              {/* Direct Link Share & Copy */}
              <div className="pt-2 border-t border-black/10 dark:border-white/10 space-y-2">
                <div className="flex justify-between items-center text-xs font-semibold">
                  <span>Android Browser URL:</span>
                  <span className="text-[#606060] dark:text-[#aaaaaa] text-[11px]">Open in Chrome</span>
                </div>
                <div className="flex gap-2">
                  <input
                    type="text"
                    readOnly
                    value={currentUrl}
                    className="flex-1 bg-black/5 dark:bg-white/5 border border-black/10 dark:border-white/10 rounded-xl px-3 py-2 text-xs font-mono text-ellipsis overflow-hidden select-all"
                  />
                  <button
                    onClick={handleCopyLink}
                    className="px-3.5 py-2 rounded-xl bg-zinc-800 hover:bg-zinc-700 text-white text-xs font-semibold flex items-center gap-1.5 cursor-pointer transition-colors"
                  >
                    {copied ? <Check size={14} className="text-emerald-400" /> : <Copy size={14} />}
                    <span>{copied ? 'Copied' : 'Copy'}</span>
                  </button>
                </div>
              </div>
            </div>
          )}

          {/* TAB 2: Step-by-Step Android Chrome Guide */}
          {activeTab === 'guide' && (
            <div className="space-y-4 animate-in fade-in duration-150">
              <div className="text-xs text-[#606060] dark:text-[#aaaaaa]">
                Follow these 3 quick steps in Google Chrome on your Android smartphone:
              </div>

              {/* Step 1 */}
              <div
                className={`p-3.5 rounded-xl border flex items-start gap-3 ${
                  isDark ? 'bg-[#202020] border-[#2e2e2e]' : 'bg-[#f9f9f9] border-[#e8e8e8]'
                }`}
              >
                <div className="w-6 h-6 rounded-full bg-red-600 text-white font-bold text-xs flex items-center justify-center flex-shrink-0 mt-0.5">
                  1
                </div>
                <div className="flex-1 min-w-0">
                  <h4 className="font-bold text-xs">Open Chrome Menu</h4>
                  <p className="text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-0.5">
                    Tap the <strong>3 vertical dots (⋮)</strong> in the top-right corner of Google Chrome on your Android device.
                  </p>
                </div>
              </div>

              {/* Step 2 */}
              <div
                className={`p-3.5 rounded-xl border flex items-start gap-3 ${
                  isDark ? 'bg-[#202020] border-[#2e2e2e]' : 'bg-[#f9f9f9] border-[#e8e8e8]'
                }`}
              >
                <div className="w-6 h-6 rounded-full bg-red-600 text-white font-bold text-xs flex items-center justify-center flex-shrink-0 mt-0.5">
                  2
                </div>
                <div className="flex-1 min-w-0">
                  <h4 className="font-bold text-xs">Tap "Install app" or "Add to Home screen"</h4>
                  <p className="text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-0.5">
                    Select <strong>"Install app"</strong> (or <strong>"Add to Home screen"</strong> on Samsung Internet / Firefox).
                  </p>
                </div>
              </div>

              {/* Step 3 */}
              <div
                className={`p-3.5 rounded-xl border flex items-start gap-3 ${
                  isDark ? 'bg-[#202020] border-[#2e2e2e]' : 'bg-[#f9f9f9] border-[#e8e8e8]'
                }`}
              >
                <div className="w-6 h-6 rounded-full bg-red-600 text-white font-bold text-xs flex items-center justify-center flex-shrink-0 mt-0.5">
                  3
                </div>
                <div className="flex-1 min-w-0">
                  <h4 className="font-bold text-xs">Confirm & Launch</h4>
                  <p className="text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-0.5">
                    Tap <strong>"Install"</strong> in the popup. The official YouTube Studio icon will appear on your phone's home screen!
                  </p>
                </div>
              </div>

              {/* Hindi Instruction Summary */}
              <div className="p-3 rounded-xl bg-amber-500/10 border border-amber-500/20 text-amber-700 dark:text-amber-300 text-xs">
                <div className="font-bold flex items-center gap-1.5 mb-1">
                  <span>🇮🇳</span>
                  <span>Android Me Kaise Install Karein (Hindi):</span>
                </div>
                <p className="text-[11.5px] leading-relaxed">
                  1. Apne Android phone ke <strong>Google Chrome</strong> browser me is link ko open karein.<br />
                  2. Top right me <strong>3 dots (⋮)</strong> par click karein.<br />
                  3. <strong>"Install app"</strong> ya <strong>"Add to Home screen"</strong> par click karein.<br />
                  4. YouTube Studio app aapke mobile ki screen par as a standalone app install ho jayega!
                </p>
              </div>
            </div>
          )}

          {/* TAB 3: QR Code Scanner */}
          {activeTab === 'qr' && (
            <div className="space-y-4 text-center animate-in fade-in duration-150">
              <div className="text-xs text-[#606060] dark:text-[#aaaaaa]">
                Scan with your Android phone camera to open and install instantly:
              </div>

              {/* QR Code Frame */}
              <div className="flex justify-center my-2">
                <div className="p-3 rounded-2xl bg-white shadow-xl border border-zinc-300 dark:border-zinc-700 inline-block">
                  <img
                    src={qrUrl}
                    alt="Scan to open on Android"
                    className="w-48 h-48 rounded-lg"
                    crossOrigin="anonymous"
                  />
                </div>
              </div>

              <div className="space-y-1">
                <p className="text-xs font-bold">1. Point Android Camera at QR Code</p>
                <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa]">
                  2. Tap the link popup in Chrome to install to your home screen
                </p>
              </div>

              <button
                onClick={handleCopyLink}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-zinc-800 hover:bg-zinc-700 text-white text-xs font-semibold cursor-pointer transition-colors"
              >
                {copied ? <Check size={14} className="text-emerald-400" /> : <Copy size={14} />}
                <span>{copied ? 'Link Copied!' : 'Copy Direct Web Link'}</span>
              </button>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="px-5 py-3 border-t border-black/10 dark:border-white/10 flex items-center justify-between bg-black/5 dark:bg-white/5">
          <span className="text-[11px] text-[#606060] dark:text-[#888888]">
            Android 8.0+ • Chrome / WebAPK
          </span>
          <button
            onClick={onClose}
            className="px-4 py-1.5 rounded-lg text-xs font-bold bg-zinc-800 hover:bg-zinc-700 text-white cursor-pointer transition-colors"
          >
            Done
          </button>
        </div>
      </div>
    </div>
  );
};
