import React, { useState } from 'react';
import { VideoContent, CommentItem, AppTheme } from '../types';
import { X, Search, Video, MessageSquare, Play, Eye } from 'lucide-react';

interface StudioSearchModalProps {
  isOpen: boolean;
  theme: AppTheme;
  videos: VideoContent[];
  comments: CommentItem[];
  onClose: () => void;
  onSelectVideo: (video: VideoContent) => void;
}

export const StudioSearchModal: React.FC<StudioSearchModalProps> = ({
  isOpen,
  theme,
  videos,
  comments,
  onClose,
  onSelectVideo,
}) => {
  const [query, setQuery] = useState('');

  if (!isOpen) return null;

  const isDark = theme === 'dark';

  const filteredVideos = videos.filter((v) =>
    v.title.toLowerCase().includes(query.toLowerCase())
  );

  const filteredComments = comments.filter(
    (c) =>
      c.text.toLowerCase().includes(query.toLowerCase()) ||
      c.authorName.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <div className="fixed inset-0 z-50 flex items-start justify-center p-4 pt-12 sm:pt-20 bg-black/75 backdrop-blur-xs animate-in fade-in">
      <div
        className={`w-full max-w-lg rounded-2xl shadow-2xl overflow-hidden border ${
          isDark
            ? 'bg-[#181818] border-[#333333] text-white'
            : 'bg-white border-[#e5e5e5] text-zinc-900'
        }`}
      >
        {/* Search Input Header */}
        <div className="flex items-center px-4 py-3 border-b border-zinc-200 dark:border-zinc-800 gap-3">
          <Search size={18} className="text-zinc-400 flex-shrink-0" />
          <input
            type="text"
            autoFocus
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search videos, comments, analytics..."
            className="flex-1 bg-transparent text-sm focus:outline-none placeholder-zinc-400"
          />
          {query && (
            <button
              onClick={() => setQuery('')}
              className="text-xs text-zinc-400 hover:text-zinc-200"
            >
              Clear
            </button>
          )}
          <button
            onClick={onClose}
            className="p-1 rounded-full hover:bg-zinc-200 dark:hover:bg-zinc-800"
          >
            <X size={18} />
          </button>
        </div>

        {/* Results Body */}
        <div className="max-h-[60vh] overflow-y-auto p-4 space-y-4">
          {/* Videos Section */}
          <div>
            <h4 className="text-xs font-bold uppercase tracking-wider text-zinc-500 mb-2 flex items-center gap-1.5">
              <Video size={13} />
              <span>Videos ({filteredVideos.length})</span>
            </h4>
            <div className="space-y-1.5">
              {filteredVideos.length === 0 ? (
                <p className="text-xs text-zinc-400 py-2">No videos matching "{query}"</p>
              ) : (
                filteredVideos.map((video) => (
                  <div
                    key={video.id}
                    onClick={() => {
                      onSelectVideo(video);
                      onClose();
                    }}
                    className="flex items-center gap-3 p-2 rounded-lg hover:bg-zinc-100 dark:hover:bg-zinc-850 cursor-pointer transition-colors"
                  >
                    <div className="w-12 h-7 rounded bg-zinc-800 overflow-hidden flex-shrink-0">
                      <img
                        src={video.thumbnailUrl}
                        alt=""
                        className="w-full h-full object-cover"
                      />
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="text-xs font-semibold truncate">{video.title}</p>
                      <p className="text-[10.5px] text-zinc-400 flex items-center gap-2">
                        <span>{video.views} views</span>
                        <span>•</span>
                        <span>{video.publishedTime}</span>
                      </p>
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>

          {/* Comments Section */}
          {query && (
            <div>
              <h4 className="text-xs font-bold uppercase tracking-wider text-zinc-500 mb-2 flex items-center gap-1.5">
                <MessageSquare size={13} />
                <span>Comments ({filteredComments.length})</span>
              </h4>
              <div className="space-y-1.5">
                {filteredComments.length === 0 ? (
                  <p className="text-xs text-zinc-400 py-2">No comments found</p>
                ) : (
                  filteredComments.slice(0, 3).map((c) => (
                    <div
                      key={c.id}
                      className="p-2 rounded-lg bg-zinc-50 dark:bg-zinc-900 border border-zinc-200 dark:border-zinc-800"
                    >
                      <div className="flex items-center justify-between text-xs font-semibold">
                        <span>{c.authorName}</span>
                        <span className="text-[10px] text-zinc-400">{c.timeAgo}</span>
                      </div>
                      <p className="text-xs text-zinc-600 dark:text-zinc-300 line-clamp-1 mt-0.5">
                        {c.text}
                      </p>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
