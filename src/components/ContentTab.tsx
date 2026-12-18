import React, { useState, useMemo } from 'react';
import {
  VideoContent,
  ShortContent,
  LiveContent,
  CollabContent,
  PlaylistContent,
  AppTheme,
} from '../types';
import {
  INITIAL_VIDEOS_LIST,
  INITIAL_SHORTS_LIST,
  INITIAL_LIVE_LIST,
  INITIAL_COLLABS_LIST,
  INITIAL_PLAYLISTS_LIST,
} from '../data/contentData';
import {
  SlidersHorizontal,
  ChevronDown,
  ChevronLeft,
  Search,
  MoreVertical,
  BarChart2,
  ThumbsUp,
  MessageSquare,
  Globe,
  Lock,
  Link2,
  ListMusic,
  Plus,
  X,
  Pencil,
  Eye,
  Share2,
} from 'lucide-react';

interface ContentTabProps {
  videos?: VideoContent[];
  latestVideo?: VideoContent;
  theme: AppTheme;
  currencySymbol: string;
  onEditVideo: (video: VideoContent) => void;
  onAddNewVideo: () => void;
}

export type ContentViewMode = 'overview' | 'videos_all' | 'shorts_all' | 'live_all' | 'collabs_all' | 'playlists_all';

export const ContentTab: React.FC<ContentTabProps> = ({
  videos: propVideos,
  latestVideo,
  theme,
  currencySymbol,
  onEditVideo,
  onAddNewVideo,
}) => {
  const isDark = theme === 'dark';

  // Master list of videos combining props and rich defaults
  const [videoList, setVideoList] = useState<VideoContent[]>(() => {
    const list = [...INITIAL_VIDEOS_LIST];
    if (latestVideo && !list.some((v) => v.id === latestVideo.id)) {
      list.unshift(latestVideo);
    }
    if (propVideos && propVideos.length > 0) {
      propVideos.forEach((pv) => {
        if (!list.some((v) => v.id === pv.id)) {
          list.push(pv);
        }
      });
    }
    return list;
  });

  const [shortsList, setShortsList] = useState<ShortContent[]>(INITIAL_SHORTS_LIST);
  const [liveList] = useState<LiveContent[]>(INITIAL_LIVE_LIST);
  const [collabsList] = useState<CollabContent[]>(INITIAL_COLLABS_LIST);
  const [playlistsList] = useState<PlaylistContent[]>(INITIAL_PLAYLISTS_LIST);

  // View mode: 'overview' (Screenshot 1) vs 'videos_all' vs 'shorts_all' (Screenshot 3) etc.
  const [viewMode, setViewMode] = useState<ContentViewMode>('overview');

  // Search query & filter state
  const [isSearchOpen, setIsSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [activeFilterType, setActiveFilterType] = useState<string>('All');
  const [activeVisibility, setActiveVisibility] = useState<string>('All');
  const [activeSort, setActiveSort] = useState<'Most recent' | 'Most viewed'>('Most recent');
  const [activeMenuId, setActiveMenuId] = useState<string | null>(null);

  // Active dropdown open
  const [openDropdown, setOpenDropdown] = useState<string | null>(null);

  const toggleDropdown = (name: string) => {
    setOpenDropdown((prev) => (prev === name ? null : name));
  };

  // Filtered and sorted videos for the "View All" page
  const filteredVideos = useMemo(() => {
    let result = [...videoList];

    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      result = result.filter((v) => v.title.toLowerCase().includes(q));
    }

    if (activeVisibility !== 'All') {
      result = result.filter((v) => v.visibility === activeVisibility);
    }

    if (activeSort === 'Most viewed') {
      result.sort((a, b) => {
        const parseNum = (str: string) => {
          if (str.endsWith('K') || str.endsWith('k')) return parseFloat(str) * 1000;
          if (str.endsWith('M') || str.endsWith('m')) return parseFloat(str) * 1000000;
          return parseInt(str.replace(/[^0-9.]/g, ''), 10) || 0;
        };
        return parseNum(b.views) - parseNum(a.views);
      });
    }

    return result;
  }, [videoList, searchQuery, activeVisibility, activeSort]);

  // Filtered and sorted shorts for the "View All Shorts" page (Matching user screenshot)
  const filteredShorts = useMemo(() => {
    let result = [...shortsList];

    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      result = result.filter((s) => s.title.toLowerCase().includes(q));
    }

    if (activeVisibility !== 'All') {
      result = result.filter((s) => (s.visibility || 'Public') === activeVisibility);
    }

    if (activeSort === 'Most viewed') {
      result.sort((a, b) => {
        const parseNum = (str: string) => {
          if (str.endsWith('K') || str.endsWith('k')) return parseFloat(str) * 1000;
          if (str.endsWith('M') || str.endsWith('m')) return parseFloat(str) * 1000000;
          return parseInt(str.replace(/[^0-9.]/g, ''), 10) || 0;
        };
        return parseNum(b.views) - parseNum(a.views);
      });
    }

    return result;
  }, [shortsList, searchQuery, activeVisibility, activeSort]);

  // Helper for clicking video item
  const handleItemClick = (video: VideoContent) => {
    onEditVideo(video);
  };

  // Helper for clicking short item to edit
  const handleShortClick = (short: ShortContent) => {
    onEditVideo({
      id: short.id,
      title: short.title,
      thumbnailUrl: short.thumbnailUrl,
      durationText: 'Short',
      videoLength: short.duration || '0:30',
      publishedTime: short.publishedTime || 'Recently',
      revenue: '0.00',
      views: short.views,
      likes: short.likes,
      comments: short.comments || '0',
      rankingByViews: '1 of 10',
      rankingTotal: '10',
      viewsStatus: 'up',
      ctr: '8.0%',
      ctrStatus: 'neutral',
      avgViewDuration: short.duration || '0:30',
      avgViewDurationStatus: 'up',
      avgPercentageViewed: '85%',
      avgPctStatus: 'up',
      likesStatus: 'up',
      visibility: short.visibility || 'Public',
      collaborators: short.collaborators,
      monetization: 'On',
      isShort: true,
    });
  };

  return (
    <div className="select-none pb-8" onClick={() => { setOpenDropdown(null); setActiveMenuId(null); }}>
      {/* ============================================================ */}
      {/* 1. OVERVIEW VIEW (Matching Screenshot 1: Videos, Shorts, Live, Collabs, Playlists) */}
      {/* ============================================================ */}
      {viewMode === 'overview' && (
        <div className="space-y-4">
          {/* Top Filter Chips Row */}
          <div className="px-4 pt-1 flex items-center gap-2 overflow-x-auto scrollbar-none">
            {/* Filter icon button */}
            <button
              onClick={(e) => {
                e.stopPropagation();
                toggleDropdown('filter_main');
              }}
              className={`p-2 rounded-full border flex items-center justify-center flex-shrink-0 cursor-pointer transition-colors ${
                isDark
                  ? 'border-[#383838] bg-[#1f1f1f] text-zinc-300 hover:bg-[#2a2a2a]'
                  : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
              }`}
              title="Filters"
            >
              <SlidersHorizontal size={15} />
            </button>

            {/* Type Dropdown Chip */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('type');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Type</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>

              {openDropdown === 'type' && (
                <div
                  className={`absolute left-0 top-full mt-1.5 w-36 rounded-xl border shadow-xl z-30 py-1 ${
                    isDark ? 'bg-[#212121] border-[#383838] text-white' : 'bg-white border-[#e5e5e5] text-[#0f0f0f]'
                  }`}
                >
                  {['Videos', 'Shorts', 'Live', 'Collaborations', 'Playlists'].map((t) => (
                    <button
                      key={t}
                      onClick={() => {
                        if (t === 'Videos') setViewMode('videos_all');
                        if (t === 'Shorts') setViewMode('shorts_all');
                        if (t === 'Live') setViewMode('live_all');
                        if (t === 'Collaborations') setViewMode('collabs_all');
                        if (t === 'Playlists') setViewMode('playlists_all');
                      }}
                      className={`w-full text-left px-3.5 py-2 text-[13px] hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer`}
                    >
                      {t}
                    </button>
                  ))}
                </div>
              )}
            </div>

            {/* Visibility Dropdown Chip */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('visibility');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Visibility</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>

              {openDropdown === 'visibility' && (
                <div
                  className={`absolute left-0 top-full mt-1.5 w-32 rounded-xl border shadow-xl z-30 py-1 ${
                    isDark ? 'bg-[#212121] border-[#383838] text-white' : 'bg-white border-[#e5e5e5] text-[#0f0f0f]'
                  }`}
                >
                  {['All', 'Public', 'Unlisted', 'Private'].map((v) => (
                    <button
                      key={v}
                      onClick={() => setActiveVisibility(v)}
                      className={`w-full text-left px-3.5 py-2 text-[13px] hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer ${
                        activeVisibility === v ? 'font-bold text-red-600' : ''
                      }`}
                    >
                      {v}
                    </button>
                  ))}
                </div>
              )}
            </div>

            {/* Views Dropdown Chip */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('views');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Views</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>
            </div>

            {/* Monetization Dropdown Chip */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('monetization');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Monetization</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>
            </div>
          </div>

          {/* ---------------- SECTION 1: VIDEOS ---------------- */}
          <section className="px-4">
            <div className="flex justify-between items-center mb-3">
              <h2 className={`text-[19px] font-bold tracking-tight ${isDark ? 'text-white' : 'text-[#0f0f0f]'}`}>
                Videos
              </h2>
              <button
                onClick={() => setViewMode('videos_all')}
                className={`px-3 py-1 rounded-full border text-[13px] font-medium cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] text-zinc-300 hover:bg-[#252525]'
                    : 'border-[#d0d0d0] text-[#0f0f0f] hover:bg-[#f0f0f0]'
                }`}
              >
                View all
              </button>
            </div>

            {/* Horizontal Video Cards Carousel */}
            <div className="flex gap-3.5 overflow-x-auto pb-1 scrollbar-none">
              {videoList.slice(0, 5).map((v) => (
                <div
                  key={v.id}
                  onClick={() => handleItemClick(v)}
                  className="w-[200px] flex-shrink-0 cursor-pointer group"
                >
                  {/* Thumbnail */}
                  <div className="w-[200px] h-[112px] rounded-[10px] overflow-hidden bg-zinc-800 relative border border-black/10 dark:border-white/10">
                    <img
                      src={v.thumbnailUrl}
                      alt={v.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                    <div className="absolute bottom-1.5 right-1.5 bg-black/85 text-white text-[11px] font-medium px-1.5 py-0.5 rounded-[4px]">
                      {v.videoLength || '6:59'}
                    </div>
                  </div>

                  {/* Details */}
                  <div className="mt-2 flex items-start justify-between gap-1">
                    <h3
                      className={`text-[13.5px] font-normal leading-snug line-clamp-2 flex-1 ${
                        isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                      }`}
                    >
                      {v.title}
                    </h3>
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveMenuId(activeMenuId === v.id ? null : v.id);
                      }}
                      className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer"
                    >
                      <MoreVertical size={16} />
                    </button>
                  </div>

                  {/* Stats line: 📊 [views]  👍 [likes] */}
                  <div className="flex items-center gap-3 mt-1 text-[12.5px] text-[#606060] dark:text-[#aaaaaa] font-normal">
                    <div className="flex items-center gap-1">
                      <BarChart2 size={14} />
                      <span>{v.views}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <ThumbsUp size={13} />
                      <span>{v.likes}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ---------------- SECTION 2: SHORTS ---------------- */}
          <section className="px-4 pt-1">
            <div className="flex justify-between items-center mb-3">
              <h2 className={`text-[19px] font-bold tracking-tight ${isDark ? 'text-white' : 'text-[#0f0f0f]'}`}>
                Shorts
              </h2>
              <button
                onClick={() => setViewMode('shorts_all')}
                className={`px-3 py-1 rounded-full border text-[13px] font-medium cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] text-zinc-300 hover:bg-[#252525]'
                    : 'border-[#d0d0d0] text-[#0f0f0f] hover:bg-[#f0f0f0]'
                }`}
              >
                View all
              </button>
            </div>

            {/* Horizontal Shorts Carousel (Vertical cards) */}
            <div className="flex gap-3 overflow-x-auto pb-1 scrollbar-none">
              {shortsList.map((short) => (
                <div
                  key={short.id}
                  onClick={() => {
                    // Open edit for short
                    onEditVideo({
                      id: short.id,
                      title: short.title,
                      thumbnailUrl: short.thumbnailUrl,
                      durationText: 'Short',
                      publishedTime: short.publishedTime || 'Recently',
                      revenue: '0.00',
                      views: short.views,
                      likes: short.likes,
                      comments: short.comments || '0',
                      rankingByViews: '1 of 10',
                      rankingTotal: '10',
                      viewsStatus: 'up',
                      ctr: '8.0%',
                      ctrStatus: 'neutral',
                      avgViewDuration: '0:30',
                      avgViewDurationStatus: 'up',
                      avgPercentageViewed: '85%',
                      avgPctStatus: 'up',
                      likesStatus: 'up',
                      visibility: 'Public',
                      monetization: 'On',
                      isShort: true,
                    });
                  }}
                  className="w-[124px] flex-shrink-0 cursor-pointer group"
                >
                  {/* Vertical Thumbnail */}
                  <div className="w-[124px] h-[196px] rounded-[12px] overflow-hidden bg-zinc-800 relative border border-black/10 dark:border-white/10">
                    <img
                      src={short.thumbnailUrl}
                      alt={short.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />

                    {/* 3-dots on top right inside card */}
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveMenuId(activeMenuId === short.id ? null : short.id);
                      }}
                      className="absolute top-2 right-1.5 p-1 rounded-full bg-black/40 text-white hover:bg-black/60 cursor-pointer"
                    >
                      <MoreVertical size={14} />
                    </button>
                  </div>

                  {/* Title */}
                  <h3
                    className={`text-[13px] font-normal leading-snug line-clamp-1 mt-1.5 ${
                      isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                    }`}
                  >
                    {short.title}
                  </h3>

                  {/* Stats line */}
                  <div className="flex items-center gap-2.5 mt-0.5 text-[12px] text-[#606060] dark:text-[#aaaaaa] font-normal">
                    {short.hasRemixLink && <Link2 size={13} className="text-[#606060] dark:text-[#aaaaaa]" />}
                    <div className="flex items-center gap-1">
                      <BarChart2 size={13} />
                      <span>{short.views}</span>
                    </div>
                    <div className="flex items-center gap-0.5">
                      <ThumbsUp size={12} />
                      <span>{short.likes}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ---------------- SECTION 3: LIVE ---------------- */}
          <section className="px-4 pt-1">
            <div className="flex justify-between items-center mb-3">
              <h2 className={`text-[19px] font-bold tracking-tight ${isDark ? 'text-white' : 'text-[#0f0f0f]'}`}>
                Live
              </h2>
              <button
                onClick={() => setViewMode('live_all')}
                className={`px-3 py-1 rounded-full border text-[13px] font-medium cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] text-zinc-300 hover:bg-[#252525]'
                    : 'border-[#d0d0d0] text-[#0f0f0f] hover:bg-[#f0f0f0]'
                }`}
              >
                View all
              </button>
            </div>

            {/* Live Cards Carousel */}
            <div className="flex gap-3.5 overflow-x-auto pb-1 scrollbar-none">
              {liveList.map((live) => (
                <div
                  key={live.id}
                  onClick={() => {
                    onEditVideo({
                      id: live.id,
                      title: live.title,
                      thumbnailUrl: live.thumbnailUrl,
                      durationText: 'Live Stream',
                      videoLength: live.duration,
                      publishedTime: live.publishedTime || 'Streamed',
                      revenue: '0.00',
                      views: live.views,
                      likes: live.likes,
                      comments: live.comments || '0',
                      rankingByViews: '1 of 10',
                      rankingTotal: '10',
                      viewsStatus: 'neutral',
                      ctr: '5.0%',
                      ctrStatus: 'neutral',
                      avgViewDuration: '10:15',
                      avgViewDurationStatus: 'neutral',
                      avgPercentageViewed: '40%',
                      avgPctStatus: 'neutral',
                      likesStatus: 'up',
                      visibility: live.visibility || 'Unlisted',
                      monetization: 'Off',
                      isLive: true,
                    });
                  }}
                  className="w-[200px] flex-shrink-0 cursor-pointer group"
                >
                  {/* Thumbnail */}
                  <div className="w-[200px] h-[112px] rounded-[10px] overflow-hidden bg-zinc-800 relative border border-black/10 dark:border-white/10">
                    <img
                      src={live.thumbnailUrl}
                      alt={live.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200 opacity-90"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                    {/* Red LIVE Badge */}
                    <div className="absolute top-1.5 left-1.5 bg-[#ff0000] text-white text-[10px] font-bold px-1.5 py-0.5 rounded-[3px] tracking-wider uppercase">
                      Live
                    </div>
                    {/* Duration */}
                    <div className="absolute bottom-1.5 right-1.5 bg-black/85 text-white text-[11px] font-medium px-1.5 py-0.5 rounded-[4px]">
                      {live.duration}
                    </div>
                  </div>

                  {/* Title & 3-dots */}
                  <div className="mt-2 flex items-start justify-between gap-1">
                    <h3
                      className={`text-[13.5px] font-normal leading-snug line-clamp-2 flex-1 ${
                        isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                      }`}
                    >
                      {live.title}
                    </h3>
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveMenuId(activeMenuId === live.id ? null : live.id);
                      }}
                      className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer"
                    >
                      <MoreVertical size={16} />
                    </button>
                  </div>

                  {/* Stats line with Lock icon for unlisted */}
                  <div className="flex items-center gap-2.5 mt-1 text-[12.5px] text-[#606060] dark:text-[#aaaaaa] font-normal">
                    <Lock size={13} />
                    <div className="flex items-center gap-1">
                      <BarChart2 size={14} />
                      <span>{live.views}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <ThumbsUp size={13} />
                      <span>{live.likes}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ---------------- SECTION 4: COLLABORATIONS ---------------- */}
          <section className="px-4 pt-1">
            <div className="flex justify-between items-center mb-3">
              <h2 className={`text-[19px] font-bold tracking-tight ${isDark ? 'text-white' : 'text-[#0f0f0f]'}`}>
                Collaborations
              </h2>
              <button
                onClick={() => setViewMode('collabs_all')}
                className={`px-3 py-1 rounded-full border text-[13px] font-medium cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] text-zinc-300 hover:bg-[#252525]'
                    : 'border-[#d0d0d0] text-[#0f0f0f] hover:bg-[#f0f0f0]'
                }`}
              >
                View all
              </button>
            </div>

            {/* Collab Cards Carousel */}
            <div className="flex gap-3.5 overflow-x-auto pb-1 scrollbar-none">
              {collabsList.map((collab) => (
                <div
                  key={collab.id}
                  onClick={() => {
                    onEditVideo({
                      id: collab.id,
                      title: collab.title,
                      thumbnailUrl: collab.thumbnailUrl,
                      durationText: 'Collaboration',
                      videoLength: collab.duration,
                      publishedTime: collab.publishedTime || 'Recently',
                      collaborators: collab.collaborators,
                      revenue: '12.40',
                      views: collab.views,
                      likes: collab.likes,
                      comments: '42',
                      rankingByViews: '1 of 10',
                      rankingTotal: '10',
                      viewsStatus: 'up',
                      ctr: '14.5%',
                      ctrStatus: 'up',
                      avgViewDuration: '0:14',
                      avgViewDurationStatus: 'up',
                      avgPercentageViewed: '92%',
                      avgPctStatus: 'up',
                      likesStatus: 'up',
                      visibility: 'Public',
                      monetization: 'On',
                    });
                  }}
                  className="w-[200px] flex-shrink-0 cursor-pointer group"
                >
                  {/* Thumbnail */}
                  <div className="w-[200px] h-[112px] rounded-[10px] overflow-hidden bg-zinc-800 relative border border-black/10 dark:border-white/10">
                    <img
                      src={collab.thumbnailUrl}
                      alt={collab.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                    <div className="absolute bottom-1.5 right-1.5 bg-black/85 text-white text-[11px] font-medium px-1.5 py-0.5 rounded-[4px]">
                      {collab.duration}
                    </div>
                  </div>

                  {/* Title & 3-dots */}
                  <div className="mt-2 flex items-start justify-between gap-1">
                    <h3
                      className={`text-[13.5px] font-normal leading-snug line-clamp-2 flex-1 ${
                        isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                      }`}
                    >
                      {collab.title}
                    </h3>
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveMenuId(activeMenuId === collab.id ? null : collab.id);
                      }}
                      className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer"
                    >
                      <MoreVertical size={16} />
                    </button>
                  </div>

                  {/* Collaborators Subtitle */}
                  <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa] truncate mt-0.5">
                    {collab.collaborators}
                  </div>

                  {/* Stats line */}
                  <div className="flex items-center gap-3 mt-1 text-[12.5px] text-[#606060] dark:text-[#aaaaaa] font-normal">
                    <div className="flex items-center gap-1">
                      <BarChart2 size={14} />
                      <span>{collab.views}</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <ThumbsUp size={13} />
                      <span>{collab.likes}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>

          {/* ---------------- SECTION 5: PLAYLISTS ---------------- */}
          <section className="px-4 pt-1">
            <div className="flex justify-between items-center mb-3">
              <h2 className={`text-[19px] font-bold tracking-tight ${isDark ? 'text-white' : 'text-[#0f0f0f]'}`}>
                Playlists
              </h2>
              <button
                onClick={() => setViewMode('playlists_all')}
                className={`px-3 py-1 rounded-full border text-[13px] font-medium cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] text-zinc-300 hover:bg-[#252525]'
                    : 'border-[#d0d0d0] text-[#0f0f0f] hover:bg-[#f0f0f0]'
                }`}
              >
                View all
              </button>
            </div>

            {/* Playlists Cards Carousel */}
            <div className="flex gap-3.5 overflow-x-auto pb-1 scrollbar-none">
              {playlistsList.map((pl) => (
                <div
                  key={pl.id}
                  className="w-[200px] flex-shrink-0 cursor-pointer group"
                >
                  {/* Thumbnail with overlay icon */}
                  <div className="w-[200px] h-[112px] rounded-[10px] overflow-hidden bg-zinc-800 relative border border-black/10 dark:border-white/10">
                    <img
                      src={pl.thumbnailUrl}
                      alt={pl.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                    {/* Playlist items badge on bottom right */}
                    <div className="absolute bottom-1.5 right-1.5 bg-black/85 text-white text-[11px] font-semibold px-2 py-0.5 rounded-[4px] flex items-center gap-1">
                      <ListMusic size={13} />
                      <span>{pl.videoCount}</span>
                    </div>
                  </div>

                  {/* Title & 3-dots */}
                  <div className="mt-2 flex items-start justify-between gap-1">
                    <h3
                      className={`text-[13.5px] font-normal leading-snug line-clamp-2 flex-1 ${
                        isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                      }`}
                    >
                      {pl.title}
                    </h3>
                    <button
                      onClick={(e) => {
                        e.stopPropagation();
                        setActiveMenuId(activeMenuId === pl.id ? null : pl.id);
                      }}
                      className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer"
                    >
                      <MoreVertical size={16} />
                    </button>
                  </div>

                  {/* Stats line */}
                  <div className="flex items-center gap-3 mt-1 text-[12.5px] text-[#606060] dark:text-[#aaaaaa] font-normal">
                    <div className="flex items-center gap-1">
                      <BarChart2 size={14} />
                      <span>{pl.views}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </section>
        </div>
      )}

      {/* ============================================================ */}
      {/* 2. DETAILED LIST VIEW (Matching Screenshot 2: "← Videos" Full List) */}
      {/* ============================================================ */}
      {viewMode !== 'overview' && (
        <div className="space-y-3">
          {/* Sub Navigation Bar: ← Videos / Shorts & Search */}
          <div className="px-4 py-1 flex items-center justify-between">
            <div className="flex items-center gap-4">
              <button
                onClick={() => setViewMode('overview')}
                className="p-1 rounded-full hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer text-[#0f0f0f] dark:text-white"
                title="Back to Overview"
              >
                <ChevronLeft size={24} />
              </button>
              <h1 className={`text-[20px] font-bold tracking-tight ${isDark ? 'text-white' : 'text-[#0f0f0f]'}`}>
                {viewMode === 'videos_all' && 'Videos'}
                {viewMode === 'shorts_all' && 'Shorts'}
                {viewMode === 'live_all' && 'Live'}
                {viewMode === 'collabs_all' && 'Collaborations'}
                {viewMode === 'playlists_all' && 'Playlists'}
              </h1>
            </div>

            <div className="flex items-center gap-2">
              <button
                onClick={() => setIsSearchOpen(!isSearchOpen)}
                className="p-2 rounded-full hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer text-[#0f0f0f] dark:text-white"
                title="Search"
              >
                <Search size={20} />
              </button>
              {viewMode === 'videos_all' && (
                <button
                  onClick={onAddNewVideo}
                  className="p-2 rounded-full hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer text-[#1a73e8] dark:text-[#3ea6ff]"
                  title="Add new video"
                >
                  <Plus size={20} />
                </button>
              )}
            </div>
          </div>

          {/* Search bar if open */}
          {isSearchOpen && (
            <div className="px-4 animate-in fade-in duration-150">
              <div className="relative flex items-center">
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Search titles..."
                  className={`w-full px-3.5 py-2 pl-9 rounded-full border text-[13px] outline-none focus:ring-1 focus:ring-red-500 ${
                    isDark
                      ? 'bg-[#222222] border-[#383838] text-white placeholder-zinc-500'
                      : 'bg-[#f4f4f4] border-[#d8d8d8] text-black placeholder-zinc-400'
                  }`}
                  autoFocus
                />
                <Search size={16} className="absolute left-3 text-zinc-400" />
                {searchQuery && (
                  <button
                    onClick={() => setSearchQuery('')}
                    className="absolute right-3 text-zinc-400 hover:text-zinc-600"
                  >
                    <X size={15} />
                  </button>
                )}
              </div>
            </div>
          )}

          {/* Filter Chips Bar: [Filter Icon]  Sort by ▾  Visibility ▾  Views ▾  Monetization ▾ */}
          <div className="px-4 flex items-center gap-2 overflow-x-auto scrollbar-none">
            {/* Filter icon */}
            <button
              onClick={(e) => {
                e.stopPropagation();
                toggleDropdown('filter_sub');
              }}
              className={`p-2 rounded-full border flex items-center justify-center flex-shrink-0 cursor-pointer transition-colors ${
                isDark
                  ? 'border-[#383838] bg-[#1f1f1f] text-zinc-300 hover:bg-[#2a2a2a]'
                  : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
              }`}
            >
              <SlidersHorizontal size={15} />
            </button>

            {/* Sort by Dropdown */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('sortby');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Sort by</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>

              {openDropdown === 'sortby' && (
                <div
                  className={`absolute left-0 top-full mt-1.5 w-36 rounded-xl border shadow-xl z-30 py-1 ${
                    isDark ? 'bg-[#212121] border-[#383838] text-white' : 'bg-white border-[#e5e5e5] text-[#0f0f0f]'
                  }`}
                >
                  {(['Most recent', 'Most viewed'] as const).map((s) => (
                    <button
                      key={s}
                      onClick={() => setActiveSort(s)}
                      className={`w-full text-left px-3.5 py-2 text-[13px] hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer ${
                        activeSort === s ? 'font-bold text-red-600' : ''
                      }`}
                    >
                      {s}
                    </button>
                  ))}
                </div>
              )}
            </div>

            {/* Visibility Dropdown */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('visibility_sub');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Visibility</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>

              {openDropdown === 'visibility_sub' && (
                <div
                  className={`absolute left-0 top-full mt-1.5 w-32 rounded-xl border shadow-xl z-30 py-1 ${
                    isDark ? 'bg-[#212121] border-[#383838] text-white' : 'bg-white border-[#e5e5e5] text-[#0f0f0f]'
                  }`}
                >
                  {['All', 'Public', 'Unlisted', 'Private'].map((v) => (
                    <button
                      key={v}
                      onClick={() => setActiveVisibility(v)}
                      className={`w-full text-left px-3.5 py-2 text-[13px] hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer ${
                        activeVisibility === v ? 'font-bold text-red-600' : ''
                      }`}
                    >
                      {v}
                    </button>
                  ))}
                </div>
              )}
            </div>

            {/* Views Dropdown */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('views_sub');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Views</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>
            </div>

            {/* Monetization Dropdown */}
            <div className="relative flex-shrink-0">
              <button
                onClick={(e) => {
                  e.stopPropagation();
                  toggleDropdown('monetization_sub');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-full border text-[13px] font-normal cursor-pointer transition-colors ${
                  isDark
                    ? 'border-[#383838] bg-[#1f1f1f] text-zinc-200 hover:bg-[#2a2a2a]'
                    : 'border-[#e0e0e0] bg-[#f8f8f8] text-[#0f0f0f] hover:bg-[#eaeaea]'
                }`}
              >
                <span>Monetization</span>
                <ChevronDown size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
              </button>
            </div>
          </div>

          {/* ---------------- SHORTS ALL LIST (Exact layout from Screenshot) ---------------- */}
          {viewMode === 'shorts_all' && (
            <div className="px-4 space-y-4 pt-1">
              {filteredShorts.map((short) => (
                <div
                  key={short.id}
                  onClick={() => handleShortClick(short)}
                  className="flex items-start gap-3.5 cursor-pointer group"
                >
                  {/* 16:9 Thumbnail container with centered 9:16 vertical short and duration pill */}
                  <div className="w-[126px] h-[72px] rounded-[8px] overflow-hidden relative flex-shrink-0 flex items-center justify-center bg-zinc-900 border border-black/10 dark:border-white/10">
                    {/* Blurred / shaded background frame */}
                    <img
                      src={short.thumbnailUrl}
                      alt=""
                      className="absolute inset-0 w-full h-full object-cover blur-sm scale-125 opacity-35"
                      crossOrigin="anonymous"
                    />
                    <div className="absolute inset-0 bg-black/25" />

                    {/* Centered vertical 9:16 short thumbnail */}
                    <img
                      src={short.thumbnailUrl}
                      alt={short.title}
                      className="h-full w-[41px] object-cover relative z-10 shadow-md group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />

                    {/* Duration badge at bottom right */}
                    <div className="absolute bottom-1 right-1 bg-black/85 text-white text-[10px] font-semibold px-1.5 py-0.5 rounded-[3.5px] z-20">
                      {short.duration || '0:30'}
                    </div>
                  </div>

                  {/* Info details */}
                  <div className="flex-1 min-w-0">
                    {/* Title & 3-dots */}
                    <div className="flex items-start justify-between gap-1">
                      <h3
                        className={`text-[13.5px] font-normal leading-tight line-clamp-2 ${
                          isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                        }`}
                      >
                        {short.title}
                      </h3>
                      <button
                        onClick={(e) => {
                          e.stopPropagation();
                          setActiveMenuId(activeMenuId === short.id ? null : short.id);
                        }}
                        className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer -mr-1"
                      >
                        <MoreVertical size={16} />
                      </button>
                    </div>

                    {/* Visibility & Published time or Collaborator: 🌐 / 🔗 • 11 days ago */}
                    <div className="flex items-center gap-1.5 text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-1">
                      {short.hasRemixLink ? (
                        <Link2 size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                      ) : (
                        <Globe size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                      )}
                      <span>•</span>
                      <span>{short.collaborators || short.publishedTime || 'Recently'}</span>
                    </div>

                    {/* Stats Bar: 📊 [views]  👍 [likes]  💬 [comments] */}
                    <div className="flex items-center gap-4 mt-1 text-[12px] text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      <div className="flex items-center gap-1">
                        <BarChart2 size={13.5} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{short.views}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <ThumbsUp size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{short.likes}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <MessageSquare size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{short.comments || '0'}</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* ---------------- VIDEOS ALL LIST ---------------- */}
          {viewMode === 'videos_all' && (
            <div className="px-4 space-y-4 pt-1">
              {filteredVideos.map((video) => (
                <div
                  key={video.id}
                  onClick={() => handleItemClick(video)}
                  className="flex items-start gap-3.5 cursor-pointer group"
                >
                  {/* 16:9 Thumbnail with timestamp badge */}
                  <div className="w-[124px] h-[70px] rounded-[8px] overflow-hidden bg-zinc-800 flex-shrink-0 relative border border-black/10 dark:border-white/10">
                    <img
                      src={video.thumbnailUrl}
                      alt={video.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                    <div className="absolute bottom-1 right-1 bg-black/85 text-white text-[10px] font-medium px-1 py-0.2 rounded-[3px]">
                      {video.videoLength || '10:00'}
                    </div>
                  </div>

                  {/* Video Info */}
                  <div className="flex-1 min-w-0">
                    {/* Title & 3-dots */}
                    <div className="flex items-start justify-between gap-1">
                      <h3
                        className={`text-[13.5px] font-medium leading-tight line-clamp-2 ${
                          isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                        }`}
                      >
                        {video.title}
                      </h3>
                      <button
                        onClick={(e) => {
                          e.stopPropagation();
                          setActiveMenuId(activeMenuId === video.id ? null : video.id);
                        }}
                        className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer"
                      >
                        <MoreVertical size={16} />
                      </button>
                    </div>

                    {/* Visibility & Published time or Collaborator: 🌐 • 7 days ago */}
                    <div className="flex items-center gap-1.5 text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-1">
                      {video.visibility === 'Public' ? (
                        <Globe size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                      ) : (
                        <Lock size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                      )}
                      <span>•</span>
                      <span>{video.collaborators || video.publishedTime || 'Recently'}</span>
                    </div>

                    {/* Stats Bar: 📊 [views]  👍 [likes]  💬 [comments] */}
                    <div className="flex items-center gap-4 mt-1.5 text-[12px] text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      <div className="flex items-center gap-1">
                        <BarChart2 size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{video.views}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <ThumbsUp size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{video.likes}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <MessageSquare size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{video.comments}</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* ---------------- LIVE ALL LIST ---------------- */}
          {viewMode === 'live_all' && (
            <div className="px-4 space-y-4 pt-1">
              {liveList.map((live) => (
                <div
                  key={live.id}
                  onClick={() => {
                    onEditVideo({
                      id: live.id,
                      title: live.title,
                      thumbnailUrl: live.thumbnailUrl,
                      durationText: 'Live Stream',
                      videoLength: live.duration,
                      publishedTime: live.publishedTime || 'Streamed',
                      revenue: '0.00',
                      views: live.views,
                      likes: live.likes,
                      comments: live.comments || '0',
                      rankingByViews: '1 of 10',
                      rankingTotal: '10',
                      viewsStatus: 'neutral',
                      ctr: '5.0%',
                      ctrStatus: 'neutral',
                      avgViewDuration: '10:15',
                      avgViewDurationStatus: 'neutral',
                      avgPercentageViewed: '40%',
                      avgPctStatus: 'neutral',
                      likesStatus: 'up',
                      visibility: live.visibility || 'Unlisted',
                      monetization: 'Off',
                      isLive: true,
                    });
                  }}
                  className="flex items-start gap-3.5 cursor-pointer group"
                >
                  <div className="w-[124px] h-[70px] rounded-[8px] overflow-hidden bg-zinc-800 flex-shrink-0 relative border border-black/10 dark:border-white/10">
                    <img
                      src={live.thumbnailUrl}
                      alt={live.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                    />
                    <div className="absolute top-1 left-1 bg-[#ff0000] text-white text-[9px] font-bold px-1.5 py-0.2 rounded-[2px] tracking-wider uppercase">
                      Live
                    </div>
                    <div className="absolute bottom-1 right-1 bg-black/85 text-white text-[10px] font-medium px-1 py-0.2 rounded-[3px]">
                      {live.duration}
                    </div>
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-1">
                      <h3 className={`text-[13.5px] font-medium leading-tight line-clamp-2 ${isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'}`}>
                        {live.title}
                      </h3>
                      <button onClick={(e) => { e.stopPropagation(); setActiveMenuId(live.id); }} className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white">
                        <MoreVertical size={16} />
                      </button>
                    </div>
                    <div className="flex items-center gap-1.5 text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-1">
                      <Lock size={13} />
                      <span>•</span>
                      <span>{live.publishedTime}</span>
                    </div>
                    <div className="flex items-center gap-4 mt-1.5 text-[12px] text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      <div className="flex items-center gap-1">
                        <BarChart2 size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{live.views}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <ThumbsUp size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{live.likes}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <MessageSquare size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{live.comments}</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* ---------------- COLLABS ALL LIST ---------------- */}
          {viewMode === 'collabs_all' && (
            <div className="px-4 space-y-4 pt-1">
              {collabsList.map((collab) => (
                <div
                  key={collab.id}
                  className="flex items-start gap-3.5 cursor-pointer group"
                >
                  <div className="w-[124px] h-[70px] rounded-[8px] overflow-hidden bg-zinc-800 flex-shrink-0 relative border border-black/10 dark:border-white/10">
                    <img
                      src={collab.thumbnailUrl}
                      alt={collab.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                    />
                    <div className="absolute bottom-1 right-1 bg-black/85 text-white text-[10px] font-medium px-1 py-0.2 rounded-[3px]">
                      {collab.duration}
                    </div>
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-1">
                      <h3 className={`text-[13.5px] font-medium leading-tight line-clamp-2 ${isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'}`}>
                        {collab.title}
                      </h3>
                      <button onClick={(e) => { e.stopPropagation(); setActiveMenuId(collab.id); }} className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white">
                        <MoreVertical size={16} />
                      </button>
                    </div>
                    <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-0.5">
                      {collab.collaborators}
                    </div>
                    <div className="flex items-center gap-4 mt-1.5 text-[12px] text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      <div className="flex items-center gap-1">
                        <BarChart2 size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{collab.views}</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <ThumbsUp size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{collab.likes}</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* ---------------- PLAYLISTS ALL LIST ---------------- */}
          {viewMode === 'playlists_all' && (
            <div className="px-4 space-y-4 pt-1">
              {playlistsList.map((pl) => (
                <div
                  key={pl.id}
                  className="flex items-start gap-3.5 cursor-pointer group"
                >
                  <div className="w-[124px] h-[70px] rounded-[8px] overflow-hidden bg-zinc-800 flex-shrink-0 relative border border-black/10 dark:border-white/10">
                    <img
                      src={pl.thumbnailUrl}
                      alt={pl.title}
                      className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                      crossOrigin="anonymous"
                    />
                    <div className="absolute bottom-1 right-1 bg-black/85 text-white text-[10px] font-medium px-1.5 py-0.2 rounded-[3px] flex items-center gap-1">
                      <ListMusic size={11} />
                      <span>{pl.videoCount}</span>
                    </div>
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-1">
                      <h3 className={`text-[13.5px] font-medium leading-tight line-clamp-2 ${isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'}`}>
                        {pl.title}
                      </h3>
                      <button onClick={(e) => { e.stopPropagation(); setActiveMenuId(pl.id); }} className="p-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white">
                        <MoreVertical size={16} />
                      </button>
                    </div>
                    <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa] mt-0.5">
                      {pl.updatedTime || 'Updated recently'}
                    </div>
                    <div className="flex items-center gap-4 mt-1.5 text-[12px] text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      <div className="flex items-center gap-1">
                        <BarChart2 size={14} className="text-[#606060] dark:text-[#aaaaaa]" />
                        <span>{pl.views} views</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Item Action Sheet / Context Modal if activeMenuId is selected */}
      {activeMenuId && (
        <div
          onClick={() => setActiveMenuId(null)}
          className="fixed inset-0 bg-black/40 z-50 flex items-end justify-center animate-in fade-in duration-100"
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className={`w-full max-w-md rounded-t-[20px] p-4 space-y-2 shadow-2xl animate-in slide-in-from-bottom duration-150 ${
              isDark ? 'bg-[#212121] text-white' : 'bg-white text-[#0f0f0f]'
            }`}
          >
            <div className="w-10 h-1 bg-zinc-400/40 rounded-full mx-auto mb-3" />
            <h4 className="text-[14px] font-semibold px-2 text-zinc-500">Actions</h4>

            <button
              onClick={() => {
                const targetV = videoList.find((v) => v.id === activeMenuId);
                if (targetV) {
                  onEditVideo(targetV);
                } else {
                  const targetS = shortsList.find((s) => s.id === activeMenuId);
                  if (targetS) handleShortClick(targetS);
                }
                setActiveMenuId(null);
              }}
              className="w-full flex items-center gap-3 px-3 py-3 rounded-xl hover:bg-black/5 dark:hover:bg-white/5 text-[14px] font-medium cursor-pointer"
            >
              <Pencil size={18} />
              <span>Edit details & stats</span>
            </button>

            <button
              onClick={() => setActiveMenuId(null)}
              className="w-full flex items-center gap-3 px-3 py-3 rounded-xl hover:bg-black/5 dark:hover:bg-white/5 text-[14px] font-medium cursor-pointer"
            >
              <BarChart2 size={18} />
              <span>Go to analytics</span>
            </button>

            <button
              onClick={() => setActiveMenuId(null)}
              className="w-full flex items-center gap-3 px-3 py-3 rounded-xl hover:bg-black/5 dark:hover:bg-white/5 text-[14px] font-medium cursor-pointer"
            >
              <Share2 size={18} />
              <span>Share link</span>
            </button>

            <button
              onClick={() => setActiveMenuId(null)}
              className="w-full flex items-center justify-center py-2.5 mt-2 rounded-full border border-zinc-300 dark:border-zinc-700 text-[14px] font-semibold cursor-pointer"
            >
              Close
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
