import React, { useState } from 'react';
import { VideoContent, AppTheme } from '../types';
import {
  BarChart2,
  ThumbsUp,
  MessageSquare,
  ChevronDown,
  ChevronUp,
  ChevronRight,
  Info,
} from 'lucide-react';
import { YTStudioIndicator } from './YTStudioIndicator';

interface LatestContentCardProps {
  videos: VideoContent[];
  latestVideo?: VideoContent;
  theme: AppTheme;
  currencySymbol: string;
  onEditVideo: (video: VideoContent) => void;
  onGoToVideoAnalytics?: () => void;
}

export const LatestContentCard: React.FC<LatestContentCardProps> = ({
  videos,
  latestVideo,
  theme,
  onEditVideo,
}) => {
  const isDark = theme === 'dark';

  // Combine latestVideo and videos into a single list
  const allList: VideoContent[] = [];
  if (latestVideo) {
    allList.push(latestVideo);
  }
  if (videos && videos.length > 0) {
    videos.forEach((v) => {
      if (!allList.some((item) => item.id === v.id)) {
        allList.push(v);
      }
    });
  }

  // Expanded video IDs (default expanded on first video matching Screenshot 1)
  const [expandedIds, setExpandedIds] = useState<Record<string, boolean>>({
    [allList[0]?.id || 'v-gemini']: true,
  });

  const toggleExpand = (id: string, e: React.MouseEvent) => {
    e.stopPropagation();
    setExpandedIds((prev) => ({
      ...prev,
      [id]: !prev[id],
    }));
  };

  if (allList.length === 0) return null;

  return (
    <section id="latest-content-section" className="px-4 pt-1 pb-3 select-none">
      {/* Section Header */}
      <h2
        className={`text-[17px] font-bold tracking-tight mb-3 ${
          isDark ? 'text-white' : 'text-[#0f0f0f]'
        }`}
      >
        Latest published content
      </h2>

      {/* List of Published Content Cards */}
      <div className="space-y-3">
        {allList.map((video) => {
          const isExpanded = !!expandedIds[video.id];
          const isVertical = video.isVertical || video.isShort;

          return (
            <div
              key={video.id}
              onClick={() => onEditVideo(video)}
              className={`p-3.5 rounded-[14px] border transition-all cursor-pointer ${
                isDark
                  ? 'bg-[#181818] border-[#2c2c2c] hover:border-[#3e3e3e]'
                  : 'bg-white border-[#e5e5e5] hover:border-[#d0d0d0]'
              }`}
              title="Click to edit video performance details"
            >
              {/* Top Row: Thumbnail + Title & Subtitle */}
              <div className="flex gap-3 items-start">
                {/* Thumbnail */}
                <div
                  className={`rounded-[6px] overflow-hidden flex-shrink-0 bg-zinc-800 border border-black/10 dark:border-white/10 ${
                    isVertical ? 'w-[52px] h-[76px]' : 'w-[104px] h-[59px]'
                  }`}
                >
                  {video.thumbnailUrl ? (
                    <img
                      src={video.thumbnailUrl}
                      alt={video.title}
                      className="w-full h-full object-cover"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                  ) : (
                    <div className="w-full h-full flex items-center justify-center text-white text-xs bg-zinc-700">
                      🎬
                    </div>
                  )}
                </div>

                {/* Details */}
                <div className="flex-1 min-w-0">
                  <h3
                    className={`text-[14px] font-medium leading-snug line-clamp-2 ${
                      isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                    }`}
                  >
                    {video.title}
                  </h3>
                  <div className="text-[12.5px] text-[#606060] dark:text-[#aaaaaa] font-normal mt-1 truncate">
                    {video.durationText || 'First 7 days 14 hours'}
                  </div>
                </div>
              </div>

              {/* Stats Summary Bar: 📊 [views]  👍 [likes]  💬 [comments]   ^/v */}
              <div className="flex items-center justify-between pt-3 mt-1 text-[13px] text-[#0f0f0f] dark:text-zinc-200">
                <div className="flex items-center gap-5">
                  {/* Views */}
                  <div className="flex items-center gap-1.5 font-normal">
                    <BarChart2 size={16} className="text-[#606060] dark:text-[#aaaaaa]" />
                    <span>{video.views}</span>
                  </div>

                  {/* Likes */}
                  <div className="flex items-center gap-1.5 font-normal">
                    <ThumbsUp size={15} className="text-[#606060] dark:text-[#aaaaaa]" />
                    <span>{video.likes}</span>
                  </div>

                  {/* Comments */}
                  <div className="flex items-center gap-1.5 font-normal">
                    <MessageSquare size={15} className="text-[#606060] dark:text-[#aaaaaa]" />
                    <span>{video.comments}</span>
                  </div>
                </div>

                {/* Expand / Collapse Chevron */}
                <button
                  onClick={(e) => toggleExpand(video.id, e)}
                  className="p-1 rounded-full text-[#606060] dark:text-[#aaaaaa] hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer"
                  title={isExpanded ? 'Collapse' : 'Expand details'}
                >
                  {isExpanded ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
                </button>
              </div>

              {/* Expanded Breakdown */}
              {isExpanded && (
                <div className="mt-3 pt-3 border-t border-[#f0f0f0] dark:border-[#262626] space-y-3.5 text-[13.5px]">
                  {/* Ranking by views */}
                  <div className="flex justify-between items-center">
                    <span className="text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      Ranking by views
                    </span>
                    <span className="text-[#606060] dark:text-[#aaaaaa] font-normal flex items-center gap-0.5">
                      {video.rankingByViews || '7 of 10'}
                      <ChevronRight size={16} />
                    </span>
                  </div>

                  {/* Views */}
                  <div className="flex justify-between items-center">
                    <span className="text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      Views
                    </span>
                    <div className="flex items-center gap-2 font-normal">
                      <span className="text-[#0f0f0f] dark:text-white">
                        {video.views}
                      </span>
                      <YTStudioIndicator status={video.viewsStatus || 'down'} size="md" />
                    </div>
                  </div>

                  {/* Thumbnail click-through rate */}
                  <div className="flex justify-between items-center">
                    <div className="flex items-center gap-1">
                      <span className="text-[#0f0f0f] dark:text-zinc-200 font-normal">
                        Thumbnail click-through rate
                      </span>
                      <Info size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                    </div>
                    <div className="flex items-center gap-2 font-normal">
                      <span className="text-[#0f0f0f] dark:text-white">
                        {video.ctr || '9.2%'}
                      </span>
                      <YTStudioIndicator status={video.ctrStatus === 'down' ? 'down' : 'neutral'} size="md" />
                    </div>
                  </div>

                  {/* Average view duration */}
                  <div className="flex justify-between items-center">
                    <span className="text-[#0f0f0f] dark:text-zinc-200 font-normal">
                      Average view duration
                    </span>
                    <div className="flex items-center gap-2 font-normal">
                      <span className="text-[#0f0f0f] dark:text-white">
                        {video.avgViewDuration || '1:55'}
                      </span>
                      <YTStudioIndicator status={video.avgViewDurationStatus || 'down'} size="md" />
                    </div>
                  </div>

                  {/* Subtle Comments Divider */}
                  <div className="pt-2 border-t border-[#f0f0f0] dark:border-[#262626]">
                    <div className="flex justify-between items-center">
                      <span className="text-[#0f0f0f] dark:text-zinc-200 font-normal">
                        Comments
                      </span>
                      <span className="text-[#0f0f0f] dark:text-white font-normal">
                        {video.comments}
                      </span>
                    </div>

                    <div className="text-[12.5px] text-[#606060] dark:text-[#aaaaaa] mt-1 font-normal">
                      {video.unrespondedText || 'No unresponded comments'}
                    </div>
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </section>
  );
};
