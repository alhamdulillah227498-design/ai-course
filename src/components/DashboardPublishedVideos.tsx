import React from 'react';
import { VideoContent, AppTheme } from '../types';
import { ChevronRight, Globe, ThumbsUp, MessageSquare, Eye, DollarSign, Pencil } from 'lucide-react';

interface DashboardPublishedVideosProps {
  videos: VideoContent[];
  theme: AppTheme;
  currencySymbol: string;
  onEditVideo: (video: VideoContent) => void;
  onViewAllContent: () => void;
}

export const DashboardPublishedVideos: React.FC<DashboardPublishedVideosProps> = ({
  videos,
  theme,
  currencySymbol,
  onEditVideo,
  onViewAllContent,
}) => {
  const isDark = theme === 'dark';
  // Take up to 2 or 3 recent videos to display after the latest video
  const displayVideos = videos.slice(0, 3);

  if (displayVideos.length === 0) return null;

  return (
    <section id="dashboard-published-videos-section" className="p-3.5 select-none">
      {/* Header */}
      <div className="flex justify-between items-center mb-2.5">
        <div
          onClick={onViewAllContent}
          className="flex items-center gap-1 cursor-pointer group"
        >
          <h2
            className={`text-[15px] font-bold tracking-tight ${
              isDark ? 'text-white' : 'text-[#0f0f0f]'
            }`}
          >
            Published videos
          </h2>
          <ChevronRight
            size={16}
            className="text-[#606060] group-hover:translate-x-0.5 transition-transform"
          />
        </div>
        <button
          onClick={onViewAllContent}
          className="text-[12px] text-[#1a73e8] dark:text-[#3ea6ff] font-semibold hover:underline cursor-pointer tracking-wide"
        >
          VIEW MORE
        </button>
      </div>

      {/* Videos List Container */}
      <div
        className={`rounded-lg border divide-y overflow-hidden ${
          isDark
            ? 'bg-[#181818] border-[#2c2c2c] divide-[#242424]'
            : 'bg-white border-[#e5e5e5] divide-[#f0f0f0]'
        }`}
      >
        {displayVideos.map((video, idx) => (
          <div
            key={video.id || idx}
            onClick={() => onEditVideo(video)}
            className={`p-3 transition-colors cursor-pointer flex gap-3 group ${
              isDark ? 'hover:bg-[#202020]' : 'hover:bg-[#f9f9f9]'
            }`}
            title="Click to edit video details"
          >
            {/* 16:9 Video Thumbnail */}
            <div className="w-[108px] h-[61px] rounded-[4px] overflow-hidden flex-shrink-0 bg-zinc-800 relative border border-black/10 dark:border-white/10">
              {video.thumbnailUrl ? (
                <img
                  src={video.thumbnailUrl}
                  alt={video.title}
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
                  crossOrigin="anonymous"
                  onError={(e) => {
                    (e.target as HTMLImageElement).src =
                      'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&auto=format&fit=crop&q=80';
                  }}
                />
              ) : (
                <div className="w-full h-full flex items-center justify-center bg-zinc-800 text-zinc-400 text-xs">
                  Video
                </div>
              )}
              {/* Duration Badge */}
              <div className="absolute bottom-1 right-1 bg-black/85 text-white text-[9.5px] px-1 rounded-[2px] font-semibold tracking-tight">
                {idx === 0 ? '11:42' : idx === 1 ? '16:05' : '8:24'}
              </div>
            </div>

            {/* Video Details Column */}
            <div className="flex-1 min-w-0 flex flex-col justify-between">
              <div>
                <h3
                  className={`text-[12.5px] font-medium leading-snug line-clamp-2 ${
                    isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                  }`}
                >
                  {video.title}
                </h3>
                {/* Meta row */}
                <div className="flex items-center gap-1.5 mt-1 text-[11px] text-[#606060] dark:text-[#aaaaaa]">
                  <span className="flex items-center gap-0.5">
                    <Globe size={11} className="text-emerald-600 dark:text-emerald-400" />
                    <span>{video.visibility || 'Public'}</span>
                  </span>
                  <span>•</span>
                  <span className="flex items-center gap-0.5 text-emerald-600 dark:text-emerald-400 font-medium">
                    <span>$</span>
                    <span>{video.monetization || 'On'}</span>
                  </span>
                  <span>•</span>
                  <span>{video.publishedTime || '3 days ago'}</span>
                </div>
              </div>

              {/* Stats Footer Row: Views, Likes, Comments, Revenue */}
              <div className="flex items-center gap-3.5 text-[11px] text-[#606060] dark:text-[#aaaaaa] pt-1.5 border-t border-transparent">
                <span className="flex items-center gap-1 font-medium">
                  <Eye size={12} />
                  <span>{video.views}</span>
                </span>
                <span className="flex items-center gap-1">
                  <ThumbsUp size={11} />
                  <span>{video.likes}</span>
                </span>
                <span className="flex items-center gap-1">
                  <MessageSquare size={11} />
                  <span>{video.comments}</span>
                </span>
                {video.revenue && (
                  <span className="flex items-center text-emerald-600 dark:text-emerald-400 font-semibold ml-auto">
                    {currencySymbol}{video.revenue}
                  </span>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
};
