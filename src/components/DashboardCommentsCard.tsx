import React from 'react';
import { CommentItem, ChannelProfile, AppTheme } from '../types';
import { FileText } from 'lucide-react';

interface DashboardCommentsCardProps {
  comments: CommentItem[];
  channel: ChannelProfile;
  theme: AppTheme;
  onToggleHeart: (commentId: string) => void;
  onViewAllComments: () => void;
}

export const DashboardCommentsCard: React.FC<DashboardCommentsCardProps> = ({
  comments,
  theme,
  onViewAllComments,
}) => {
  const isDark = theme === 'dark';
  const displayComments = comments.slice(0, 3);

  return (
    <section id="dashboard-latest-comments" className="px-4 pt-1 pb-6 select-none">
      {/* Section Title */}
      <h2
        onClick={onViewAllComments}
        className={`text-[17px] font-bold tracking-tight mb-3 cursor-pointer ${
          isDark ? 'text-white' : 'text-[#0f0f0f]'
        }`}
      >
        Comments
      </h2>

      {/* List of Individual Comment Cards */}
      <div className="space-y-3">
        {displayComments.map((comment) => (
          <div
            key={comment.id}
            onClick={onViewAllComments}
            className={`p-3.5 rounded-[14px] border transition-all cursor-pointer ${
              isDark
                ? 'bg-[#181818] border-[#2c2c2c] hover:border-[#3e3e3e]'
                : 'bg-white border-[#e5e5e5] hover:border-[#d0d0d0]'
            }`}
          >
            {/* Top Row: Video Title + Thumbnail or Post Badge */}
            <div className="flex items-start justify-between gap-3 mb-2.5">
              <span
                className={`text-[13px] font-normal leading-snug line-clamp-2 flex-1 ${
                  isDark ? 'text-zinc-200' : 'text-[#0f0f0f]'
                }`}
              >
                {comment.videoTitle}
              </span>

              {comment.isPost ? (
                <div
                  className={`flex items-center gap-1 px-2 py-0.5 rounded border text-[11px] font-medium flex-shrink-0 ${
                    isDark
                      ? 'border-[#383838] text-zinc-400 bg-zinc-900'
                      : 'border-[#e0e0e0] text-[#606060] bg-[#fafafa]'
                  }`}
                >
                  <FileText size={11} />
                  <span>Post</span>
                </div>
              ) : (
                <div className="w-[42px] h-[42px] rounded-[6px] overflow-hidden flex-shrink-0 bg-zinc-800 border border-black/10 dark:border-white/10">
                  {comment.videoThumbnail ? (
                    <img
                      src={comment.videoThumbnail}
                      alt=""
                      className="w-full h-full object-cover"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                  ) : (
                    <div className="w-full h-full flex items-center justify-center bg-purple-900 text-white text-[10px]">
                      AI
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Bottom Row: Author info + Comment text */}
            <div>
              {/* Author Handle / Name + Badge + Time */}
              <div className="flex items-center gap-1.5 text-[12.5px] text-[#606060] dark:text-[#aaaaaa]">
                {/* Author Avatar */}
                <div className="w-5 h-5 rounded-full overflow-hidden bg-zinc-700 flex-shrink-0 flex items-center justify-center text-white text-[9px] font-bold">
                  {comment.authorAvatar ? (
                    <img
                      src={comment.authorAvatar}
                      alt=""
                      className="w-full h-full object-cover"
                      crossOrigin="anonymous"
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                  ) : (
                    <span>{(comment.authorHandle || comment.authorName || 'U').slice(1, 2).toUpperCase() || 'U'}</span>
                  )}
                </div>

                <span className="font-normal text-[#0f0f0f] dark:text-zinc-200">
                  {comment.authorHandle || comment.authorName}
                </span>

                {/* Red YouTube Play Icon if applicable */}
                {comment.hasRedPlayBadge && (
                  <div className="w-3.5 h-2.5 bg-[#ff0000] rounded-[2px] flex items-center justify-center flex-shrink-0 ml-0.5">
                    <div className="w-0 h-0 border-t-[2px] border-t-transparent border-b-[2px] border-b-transparent border-l-[3.5px] border-l-white ml-[0.5px]" />
                  </div>
                )}

                <span>•</span>
                <span className="text-[12px]">{comment.timeAgo}</span>
              </div>

              {/* Comment Body */}
              <p
                className={`text-[13px] font-normal mt-1 leading-snug ${
                  isDark ? 'text-zinc-100' : 'text-[#0f0f0f]'
                }`}
              >
                {comment.text}
              </p>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
};
