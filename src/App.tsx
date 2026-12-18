import React, { useState, useRef, useCallback } from 'react';
import {
  ChannelProfile,
  ChannelStat,
  VideoContent,
  CommentItem,
  StudioPreset,
  StudioTab,
  AppTheme,
} from './types';
import { INITIAL_PRESETS, INITIAL_COMMENTS } from './data/presets';
import { TopBar } from './components/TopBar';
import { ChannelHeader } from './components/ChannelHeader';
import { AnalyticsCards } from './components/AnalyticsCards';
import { LatestContentCard } from './components/LatestContentCard';
import { DashboardPublishedVideos } from './components/DashboardPublishedVideos';
import { DashboardCommentsCard } from './components/DashboardCommentsCard';
import { BottomNav } from './components/BottomNav';
import { ContentTab } from './components/ContentTab';
import { AnalyticsTab } from './components/AnalyticsTab';
import { CommentsTab } from './components/CommentsTab';
import { EarnTab } from './components/EarnTab';
import { ChannelEditModal, StatEditModal, VideoEditModal } from './components/EditModals';
import { UploadVideoModal } from './components/UploadVideoModal';
import { LiveSubscriberModal } from './components/LiveSubscriberModal';
import { NotificationDrawer } from './components/NotificationDrawer';
import { ChannelDrawer } from './components/ChannelDrawer';
import { StudioSearchModal } from './components/StudioSearchModal';
import { InstallAndroidModal } from './components/InstallAndroidModal';
import { X, Smartphone } from 'lucide-react';
import { toPng } from 'html-to-image';
import confetti from 'canvas-confetti';

export const App: React.FC = () => {
  const defaultPreset = INITIAL_PRESETS[0];

  // Studio State
  const [activePresetId, setActivePresetId] = useState<string>(defaultPreset.id);
  const [channel, setChannel] = useState<ChannelProfile>(defaultPreset.channel);
  const [stats, setStats] = useState<ChannelStat[]>(defaultPreset.stats);
  const [latestVideo, setLatestVideo] = useState<VideoContent>(defaultPreset.latestVideo);
  const [recentVideos, setRecentVideos] = useState<VideoContent[]>(defaultPreset.recentVideos);
  const [comments, setComments] = useState<CommentItem[]>(INITIAL_COMMENTS);

  // App UI Configuration
  const [activeTab, setActiveTab] = useState<StudioTab>('dashboard');
  const [theme, setTheme] = useState<AppTheme>(() => {
    try {
      const saved = localStorage.getItem('yt_studio_theme');
      return saved === 'light' || saved === 'dark' ? saved : 'light';
    } catch {
      return 'light';
    }
  });
  const [currencySymbol, setCurrencySymbol] = useState<string>('$');
  const [timeRange, setTimeRange] = useState<string>('Last 28 days');

  // Android PWA Install state
  const [deferredPrompt, setDeferredPrompt] = useState<any>(null);
  const [isInstallModalOpen, setIsInstallModalOpen] = useState(false);
  const [showInstallBanner, setShowInstallBanner] = useState(true);

  React.useEffect(() => {
    const handleBeforeInstallPrompt = (e: Event) => {
      e.preventDefault();
      setDeferredPrompt(e);
    };

    window.addEventListener('beforeinstallprompt', handleBeforeInstallPrompt);

    return () => {
      window.removeEventListener('beforeinstallprompt', handleBeforeInstallPrompt);
    };
  }, []);

  const toggleTheme = () => {
    setTheme((prev) => {
      const next = prev === 'dark' ? 'light' : 'dark';
      try {
        localStorage.setItem('yt_studio_theme', next);
      } catch {}
      showToast(next === 'dark' ? '🌙 Dark Mode activated' : '☀️ Light Mode activated');
      return next;
    });
  };

  // Modals & Drawers
  const [isUploadModalOpen, setIsUploadModalOpen] = useState(false);
  const [isLiveSubModalOpen, setIsLiveSubModalOpen] = useState(false);
  const [isNotificationDrawerOpen, setIsNotificationDrawerOpen] = useState(false);
  const [isChannelDrawerOpen, setIsChannelDrawerOpen] = useState(false);
  const [isSearchModalOpen, setIsSearchModalOpen] = useState(false);

  // In-place item edit modals
  const [isChannelEditModalOpen, setIsChannelEditModalOpen] = useState(false);
  const [editingStatIndex, setEditingStatIndex] = useState<number | null>(null);
  const [isVideoModalOpen, setIsVideoModalOpen] = useState(false);
  const [editingVideoItem, setEditingVideoItem] = useState<VideoContent | null>(null);

  // Toast & Export
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const appContainerRef = useRef<HTMLDivElement | null>(null);

  const showToast = (msg: string) => {
    setToastMessage(msg);
    setTimeout(() => {
      setToastMessage(null);
    }, 2500);
  };

  // Switch Channel
  const handleSelectPreset = (preset: StudioPreset) => {
    setActivePresetId(preset.id);
    setChannel(preset.channel);
    setStats(preset.stats);
    setLatestVideo(preset.latestVideo);
    setRecentVideos(preset.recentVideos);
    showToast(`Switched to channel: ${preset.name}`);
  };

  // Upload New Video Action
  const handleUploadVideo = (newVideo: VideoContent) => {
    // Current latest video moves to recentVideos
    setRecentVideos((prev) => [latestVideo, ...prev]);
    setLatestVideo(newVideo);
    confetti({
      particleCount: 70,
      spread: 60,
      origin: { y: 0.5 },
    });
    showToast('Video published to channel! 🚀');
    setActiveTab('dashboard');
  };

  // Update Subscriber Count
  const handleUpdateSubscribers = (newCount: string) => {
    setChannel((prev) => ({ ...prev, subscribers: newCount }));
  };

  // Channel Profile Save
  const handleSaveChannel = (updated: ChannelProfile) => {
    setChannel(updated);
    showToast('Channel profile updated');
  };

  // Stat Save
  const handleSaveStat = (index: number, updated: ChannelStat) => {
    setStats((prev) => {
      const next = [...prev];
      next[index] = updated;
      return next;
    });
    showToast('Metric updated');
  };

  // Video Save
  const handleSaveVideo = (updated: VideoContent) => {
    if (editingVideoItem && editingVideoItem.id !== latestVideo.id) {
      setRecentVideos((prev) =>
        prev.map((v) => (v.id === updated.id ? updated : v))
      );
    } else {
      setLatestVideo(updated);
    }
    showToast('Video performance details saved');
  };

  // Comment Interactions
  const handleToggleHeart = (commentId: string) => {
    setComments((prev) =>
      prev.map((c) =>
        c.id === commentId ? { ...c, isHearted: !c.isHearted } : c
      )
    );
    showToast('Updated heart reaction');
  };

  const handleAddComment = (newComment: CommentItem) => {
    setComments((prev) => [newComment, ...prev]);
    showToast('Comment posted');
  };

  const allVideos = [latestVideo, ...recentVideos];

  return (
    <div
      className={`min-h-screen transition-colors ${
        theme === 'dark' ? 'bg-[#000000] text-white' : 'bg-[#f1f1f1] text-[#0f0f0f]'
      } flex flex-col items-center justify-start`}
    >
      {/* Toast Notification */}
      {toastMessage && (
        <div className="fixed top-4 z-50 px-4 py-2 bg-zinc-900 border border-zinc-700 text-white text-xs font-semibold rounded-full shadow-2xl flex items-center gap-2 animate-in fade-in slide-in-from-top-2 duration-200">
          <div className="w-2 h-2 rounded-full bg-red-500 animate-pulse" />
          <span>{toastMessage}</span>
        </div>
      )}

      {/* Main YouTube Studio App Container */}
      <div className="w-full sm:max-w-[440px] md:max-w-[460px] min-h-screen flex flex-col justify-between shadow-2xl relative">
        {/* App Frame Inner */}
        <div
          ref={appContainerRef}
          className={`flex-1 flex flex-col transition-colors min-h-screen pb-16 ${
            theme === 'dark' ? 'bg-[#0f0f0f] text-white' : 'bg-white text-[#0f0f0f]'
          }`}
        >
          {/* Top Bar with Brand, + Create, Search, Theme Toggle, Notifications, Avatar */}
          <TopBar
            channel={channel}
            theme={theme}
            onOpenChannelModal={() => setIsChannelDrawerOpen(true)}
            onToggleTheme={toggleTheme}
            onOpenUploadModal={() => setIsUploadModalOpen(true)}
            onOpenSearchModal={() => setIsSearchModalOpen(true)}
            onOpenNotificationsModal={() => setIsNotificationDrawerOpen(true)}
            onOpenInstallModal={() => setIsInstallModalOpen(true)}
          />

          {/* Dynamic Tab Views */}
          <main className="flex-1">
            {/* 1. DASHBOARD TAB */}
            {activeTab === 'dashboard' && (
              <div className="animate-in fade-in duration-150 pb-2">
                {/* Channel Profile Header */}
                <ChannelHeader
                  channel={channel}
                  theme={theme}
                  onEdit={() => setIsLiveSubModalOpen(true)}
                />

                {/* Analytics 4-Grid Metrics */}
                <AnalyticsCards
                  stats={stats}
                  timeRange={timeRange}
                  theme={theme}
                  onEditStat={(idx) => setEditingStatIndex(idx)}
                  onOpenAnalyticsTab={() => setActiveTab('analytics')}
                />

                {/* Latest Published Content (Expandable Cards from Screenshots 1, 2, 3) */}
                <LatestContentCard
                  latestVideo={latestVideo}
                  videos={recentVideos}
                  currencySymbol={currencySymbol}
                  theme={theme}
                  onEditVideo={(vid) => {
                    setEditingVideoItem(vid);
                    setIsVideoModalOpen(true);
                  }}
                  onGoToVideoAnalytics={() => setActiveTab('analytics')}
                />

                {/* Latest Comments on Dashboard */}
                <DashboardCommentsCard
                  comments={comments}
                  channel={channel}
                  theme={theme}
                  onToggleHeart={handleToggleHeart}
                  onViewAllComments={() => setActiveTab('comments')}
                />
              </div>
            )}

            {/* 2. CONTENT TAB */}
            {activeTab === 'content' && (
              <div className="animate-in fade-in duration-150">
                <ContentTab
                  videos={allVideos}
                  latestVideo={latestVideo}
                  theme={theme}
                  currencySymbol={currencySymbol}
                  onEditVideo={(video: VideoContent) => {
                    setEditingVideoItem(video);
                    setIsVideoModalOpen(true);
                  }}
                  onAddNewVideo={() => setIsUploadModalOpen(true)}
                />
              </div>
            )}

            {/* 3. ANALYTICS TAB */}
            {activeTab === 'analytics' && (
              <div className="animate-in fade-in duration-150">
                <AnalyticsTab
                  stats={stats}
                  videos={allVideos}
                  latestVideo={latestVideo}
                  theme={theme}
                  currencySymbol={currencySymbol}
                  channel={channel}
                  onOpenLiveSubscribers={() => setIsLiveSubModalOpen(true)}
                  onEditStat={(idx) => setEditingStatIndex(idx)}
                />
              </div>
            )}

            {/* 4. COMMENTS TAB */}
            {activeTab === 'comments' && (
              <div className="animate-in fade-in duration-150">
                <CommentsTab
                  comments={comments}
                  channel={channel}
                  theme={theme}
                  onToggleHeart={handleToggleHeart}
                  onAddComment={handleAddComment}
                />
              </div>
            )}

            {/* 5. EARN TAB */}
            {activeTab === 'earn' && (
              <div className="animate-in fade-in duration-150">
                <EarnTab
                  channel={channel}
                  stats={stats}
                  currencySymbol={currencySymbol}
                  theme={theme}
                />
              </div>
            )}
          </main>

          {/* Android PWA Install Quick Banner */}
          {showInstallBanner && (
            <div
              className={`mx-3 mb-2 p-2.5 rounded-xl border flex items-center justify-between shadow-md select-none transition-all animate-in fade-in ${
                theme === 'dark'
                  ? 'bg-[#1f1f1f] border-[#333333] text-white'
                  : 'bg-red-50/90 border-red-200 text-zinc-900'
              }`}
            >
              <div
                className="flex items-center gap-2.5 min-w-0 cursor-pointer flex-1"
                onClick={() => setIsInstallModalOpen(true)}
              >
                <div className="w-7 h-7 rounded-lg bg-red-600 flex items-center justify-center text-white flex-shrink-0">
                  <Smartphone size={15} />
                </div>
                <div className="min-w-0">
                  <div className="text-xs font-bold truncate">Install YouTube Studio</div>
                  <div className="text-[10px] text-zinc-500 dark:text-zinc-400 truncate">
                    Tap for Android App • 0 MB Storage
                  </div>
                </div>
              </div>
              <div className="flex items-center gap-1.5 ml-2">
                <button
                  onClick={() => setIsInstallModalOpen(true)}
                  className="px-2.5 py-1 rounded-lg bg-red-600 hover:bg-red-700 active:scale-95 text-white text-[11px] font-bold cursor-pointer transition-all shadow-xs"
                >
                  Install
                </button>
                <button
                  onClick={() => setShowInstallBanner(false)}
                  className="p-1 rounded-md text-zinc-400 hover:text-zinc-600 dark:hover:text-zinc-200 cursor-pointer"
                  title="Dismiss banner"
                >
                  <X size={14} />
                </button>
              </div>
            </div>
          )}

          {/* Sticky Bottom Navigation Bar */}
          <BottomNav
            activeTab={activeTab}
            onChangeTab={setActiveTab}
            theme={theme}
          />
        </div>
      </div>

      {/* MODALS & DRAWERS */}

      {/* 1. Upload Video Modal */}
      <UploadVideoModal
        isOpen={isUploadModalOpen}
        theme={theme}
        onClose={() => setIsUploadModalOpen(false)}
        onUpload={handleUploadVideo}
      />

      {/* 2. Live Subscriber Tracker Modal */}
      <LiveSubscriberModal
        isOpen={isLiveSubModalOpen}
        channel={channel}
        theme={theme}
        onClose={() => setIsLiveSubModalOpen(false)}
        onUpdateSubscribers={handleUpdateSubscribers}
      />

      {/* 3. Notification Drawer */}
      <NotificationDrawer
        isOpen={isNotificationDrawerOpen}
        theme={theme}
        channel={channel}
        onClose={() => setIsNotificationDrawerOpen(false)}
        onClearAll={() => {
          setChannel((prev) => ({ ...prev, notificationCount: 0 }));
          showToast('Cleared notifications');
        }}
      />

      {/* 4. Channel Switcher & Settings Drawer */}
      <ChannelDrawer
        isOpen={isChannelDrawerOpen}
        channel={channel}
        presets={INITIAL_PRESETS}
        activePresetId={activePresetId}
        theme={theme}
        currencySymbol={currencySymbol}
        onClose={() => setIsChannelDrawerOpen(false)}
        onSelectPreset={handleSelectPreset}
        onToggleTheme={toggleTheme}
        onChangeCurrency={(sym) => {
          setCurrencySymbol(sym);
          showToast(`Currency set to ${sym}`);
        }}
        onOpenEditModal={() => setIsChannelEditModalOpen(true)}
        onOpenLiveSubscribers={() => setIsLiveSubModalOpen(true)}
        onOpenInstallAndroid={() => setIsInstallModalOpen(true)}
      />

      {/* 5. Search Studio Modal */}
      <StudioSearchModal
        isOpen={isSearchModalOpen}
        theme={theme}
        videos={allVideos}
        comments={comments}
        onClose={() => setIsSearchModalOpen(false)}
        onSelectVideo={(v) => {
          setEditingVideoItem(v);
          setIsVideoModalOpen(true);
        }}
      />

      {/* 6. Channel Profile Edit Modal */}
      <ChannelEditModal
        isOpen={isChannelEditModalOpen}
        channel={channel}
        onClose={() => setIsChannelEditModalOpen(false)}
        onSave={handleSaveChannel}
      />

      {/* 7. Stat Edit Modal */}
      <StatEditModal
        isOpen={editingStatIndex !== null}
        statIndex={editingStatIndex}
        stats={stats}
        onClose={() => setEditingStatIndex(null)}
        onSave={(idx, updated) => {
          handleSaveStat(idx, updated);
          setEditingStatIndex(null);
        }}
      />

      {/* 8. Video Performance Edit Modal */}
      {isVideoModalOpen && editingVideoItem && (
        <VideoEditModal
          isOpen={true}
          video={editingVideoItem}
          currencySymbol={currencySymbol}
          onClose={() => {
            setIsVideoModalOpen(false);
            setEditingVideoItem(null);
          }}
          onSave={(updated) => {
            handleSaveVideo(updated);
            setIsVideoModalOpen(false);
            setEditingVideoItem(null);
          }}
        />
      )}

      {/* 9. Android PWA Install Modal */}
      <InstallAndroidModal
        isOpen={isInstallModalOpen}
        onClose={() => setIsInstallModalOpen(false)}
        theme={theme}
        deferredPrompt={deferredPrompt}
        onInstallNative={() => {
          showToast('Tap Chrome 3-dots (⋮) -> Install app');
        }}
      />
    </div>
  );
};
