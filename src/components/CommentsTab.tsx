import React, { useState } from 'react';
import { CommentItem, ChannelProfile, AppTheme, CommunitySpotlightMember } from '../types';
import { INITIAL_COMMUNITY_SPOTLIGHT } from '../data/presets';
import {
  Heart,
  ThumbsUp,
  ThumbsDown,
  MessageSquare,
  Pin,
  MoreVertical,
  Plus,
  Sliders,
  Info,
  FileText,
  Search,
  ArrowLeft,
  X,
  Check,
  Send,
  Sparkles,
  SlidersHorizontal,
  Edit2,
  Trash2,
} from 'lucide-react';

interface CommentsTabProps {
  comments: CommentItem[];
  channel: ChannelProfile;
  theme: AppTheme;
  onToggleHeart: (commentId: string) => void;
  onAddComment: (comment: CommentItem) => void;
}

export const CommentsTab: React.FC<CommentsTabProps> = ({
  comments,
  channel,
  theme,
  onToggleHeart,
  onAddComment,
}) => {
  const isDark = theme === 'dark';

  // Metrics State (from Screenshot: Comments 28D: 9, Monthly audience 28D: 829)
  const [comments28D, setComments28D] = useState('9');
  const [monthlyAudience28D, setMonthlyAudience28D] = useState('829');
  const [isEditingMetrics, setIsEditingMetrics] = useState(false);
  const [tempComments28D, setTempComments28D] = useState('9');
  const [tempMonthlyAudience, setTempMonthlyAudience] = useState('829');

  // Full Comments View Mode
  const [isFullCommentsView, setIsFullCommentsView] = useState(false);
  const [isSearchOpen, setIsSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedFilter, setSelectedFilter] = useState('Published');

  // Interactive Reactions & States
  const [likedComments, setLikedComments] = useState<Record<string, boolean>>({});
  const [dislikedComments, setDislikedComments] = useState<Record<string, boolean>>({});
  const [activeMenuCommentId, setActiveMenuCommentId] = useState<string | null>(null);
  const [activeReplyCommentId, setActiveReplyCommentId] = useState<string | null>(null);
  const [replyInputs, setReplyInputs] = useState<Record<string, string>>({});
  const [postedReplies, setPostedReplies] = useState<Record<string, string[]>>({});
  const [translatedMap, setTranslatedMap] = useState<Record<string, boolean>>({});

  // Spotlight members
  const [spotlightMembers] = useState<CommunitySpotlightMember[]>(INITIAL_COMMUNITY_SPOTLIGHT);

  // Modals
  const [showAddModal, setShowAddModal] = useState(false);
  const [showControlsModal, setShowControlsModal] = useState(false);
  const [showSettingsInfoModal, setShowSettingsInfoModal] = useState(false);
  const [showPostCreatorModal, setShowPostCreatorModal] = useState(false);
  const [userPosts, setUserPosts] = useState<string[]>([]);
  const [newPostText, setNewPostText] = useState('');

  // Add comment form
  const [newAuthor, setNewAuthor] = useState('');
  const [newHandle, setNewHandle] = useState('');
  const [newText, setNewText] = useState('');
  const [newVideoTitle, setNewVideoTitle] = useState('');
  const [isNewPostType, setIsNewPostType] = useState(false);

  // Controls settings state
  const [holdReviewLevel, setHoldReviewLevel] = useState<'Basic' | 'Strict' | 'Off'>('Basic');
  const [blockLinks, setBlockLinks] = useState(true);
  const [blockedWords, setBlockedWords] = useState('');

  // Like & Dislike Handlers
  const handleToggleLike = (id: string) => {
    setLikedComments((prev) => {
      const current = !!prev[id];
      if (!current && dislikedComments[id]) {
        setDislikedComments((d) => ({ ...d, [id]: false }));
      }
      return { ...prev, [id]: !current };
    });
  };

  const handleToggleDislike = (id: string) => {
    setDislikedComments((prev) => {
      const current = !!prev[id];
      if (!current && likedComments[id]) {
        setLikedComments((l) => ({ ...l, [id]: false }));
      }
      return { ...prev, [id]: !current };
    });
  };

  // Reply Handler
  const handleSendReply = (commentId: string, textToReply?: string) => {
    const replyText = textToReply || replyInputs[commentId];
    if (!replyText || !replyText.trim()) return;

    setPostedReplies((prev) => ({
      ...prev,
      [commentId]: [...(prev[commentId] || []), replyText.trim()],
    }));
    setReplyInputs((prev) => ({ ...prev, [commentId]: '' }));
    setActiveReplyCommentId(null);
  };

  // Add Comment Handler
  const handleCreateComment = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newText.trim()) return;

    const newComment: CommentItem = {
      id: 'c_' + Date.now(),
      authorName: newAuthor.trim() || 'Viewer',
      authorHandle: newHandle.trim() ? (newHandle.startsWith('@') ? newHandle : `@${newHandle}`) : '@viewer' + Math.floor(Math.random() * 1000),
      authorAvatar: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&auto=format&fit=crop&q=80',
      timeAgo: 'Just now',
      text: newText.trim(),
      likesCount: '',
      isHearted: false,
      isPinned: false,
      videoTitle: newVideoTitle.trim() || 'Latest Upload',
      isPost: isNewPostType,
      hasRedPlayBadge: true,
      replyCount: 0,
    };

    onAddComment(newComment);
    setNewAuthor('');
    setNewHandle('');
    setNewText('');
    setNewVideoTitle('');
    setIsNewPostType(false);
    setShowAddModal(false);
  };

  // Add User Post
  const handleCreatePost = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newPostText.trim()) return;
    setUserPosts((prev) => [newPostText.trim(), ...prev]);
    setNewPostText('');
    setShowPostCreatorModal(false);
  };

  // Filtered comments for Full View
  const filteredComments = comments.filter((c) => {
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      const matchText = c.text.toLowerCase().includes(q);
      const matchAuthor = c.authorName.toLowerCase().includes(q) || (c.authorHandle && c.authorHandle.toLowerCase().includes(q));
      const matchTitle = c.videoTitle.toLowerCase().includes(q);
      if (!matchText && !matchAuthor && !matchTitle) return false;
    }

    if (selectedFilter === "I haven't responded") {
      const hasReplies = (postedReplies[c.id] && postedReplies[c.id].length > 0) || (c.replyCount && c.replyCount > 0);
      return !hasReplies && !c.isHearted;
    }
    if (selectedFilter === 'Contains questions') {
      return c.text.includes('?') || c.text.toLowerCase().includes('kaise') || c.text.toLowerCase().includes('kyu') || c.text.toLowerCase().includes('how');
    }
    if (selectedFilter === 'Held for review') {
      return false;
    }
    return true;
  });

  const renderCommentCard = (comment: CommentItem) => {
    return (
      <div
        key={comment.id}
        className={`p-3.5 rounded-[16px] border space-y-2.5 transition-all ${
          isDark ? 'bg-[#181818] border-white/10' : 'bg-white border-black/10 shadow-xs'
        }`}
      >
        {/* Header context */}
        <div className="flex items-start justify-between gap-3">
          <div className="text-[12.5px] font-medium leading-snug line-clamp-2 text-[#0f0f0f] dark:text-zinc-200">
            {comment.videoTitle}
          </div>
          {comment.isPost ? (
            <div className="flex-shrink-0 flex items-center gap-1 border border-black/15 dark:border-white/15 px-2 py-0.5 rounded-[5px] text-[11px] font-medium">
              <FileText size={11} />
              <span>Post</span>
            </div>
          ) : comment.videoThumbnail ? (
            <div className="w-[50px] h-[30px] rounded-[4px] overflow-hidden bg-zinc-800 flex-shrink-0 border border-black/10 dark:border-white/10">
              <img
                src={comment.videoThumbnail}
                alt=""
                className="w-full h-full object-cover"
                crossOrigin="anonymous"
              />
            </div>
          ) : null}
        </div>

        {/* Author and Content */}
        <div className="flex items-start gap-3">
          {comment.authorAvatar ? (
            <img
              src={comment.authorAvatar}
              alt={comment.authorName}
              className="w-8 h-8 rounded-full object-cover flex-shrink-0"
              crossOrigin="anonymous"
            />
          ) : (
            <div className="w-8 h-8 rounded-full bg-[#212121] text-white font-semibold text-[13px] flex items-center justify-center flex-shrink-0">
              {comment.authorName.charAt(0).toUpperCase()}
            </div>
          )}

          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-1.5 text-[12px]">
              <span className="font-normal text-[#0f0f0f] dark:text-zinc-200">
                {comment.authorHandle || `@${comment.authorName.toLowerCase().replace(/\s+/g, '')}`}
              </span>
              {comment.hasRedPlayBadge && (
                <div className="bg-[#ff0000] text-white px-1 py-0.5 rounded-[2.5px] flex items-center justify-center">
                  <span className="text-[7.5px] leading-none font-black">▶</span>
                </div>
              )}
              <span className="text-[#606060] dark:text-[#aaaaaa]">•</span>
              <span className="text-[#606060] dark:text-[#aaaaaa] text-[11.5px]">
                {comment.timeAgo}
              </span>
            </div>

            <p className="text-[13px] mt-1 text-[#0f0f0f] dark:text-zinc-200">
              {translatedMap[comment.id] ? `[अनुवाद]: ${comment.text}` : comment.text}
            </p>

            {comment.hasTranslate && (
              <button
                onClick={() =>
                  setTranslatedMap((prev) => ({
                    ...prev,
                    [comment.id]: !prev[comment.id],
                  }))
                }
                className="text-[11.5px] text-zinc-500 hover:underline mt-1 block cursor-pointer"
              >
                {translatedMap[comment.id] ? 'Show original' : 'Translate to Hindi'}
              </button>
            )}

            {/* Actions */}
            <div className="flex items-center gap-5 mt-2 text-[#606060] dark:text-[#aaaaaa]">
              <button
                onClick={() => handleToggleLike(comment.id)}
                className={`cursor-pointer hover:text-black dark:hover:text-white ${
                  likedComments[comment.id] ? 'text-black dark:text-white' : ''
                }`}
              >
                <ThumbsUp
                  size={15}
                  className={likedComments[comment.id] ? 'fill-current' : ''}
                />
              </button>
              <button
                onClick={() => handleToggleDislike(comment.id)}
                className={`cursor-pointer hover:text-black dark:hover:text-white ${
                  dislikedComments[comment.id] ? 'text-black dark:text-white' : ''
                }`}
              >
                <ThumbsDown
                  size={15}
                  className={dislikedComments[comment.id] ? 'fill-current' : ''}
                />
              </button>
              <button
                onClick={() =>
                  setActiveReplyCommentId(
                    activeReplyCommentId === comment.id ? null : comment.id
                  )
                }
                className="cursor-pointer hover:text-black dark:hover:text-white"
              >
                <MessageSquare size={15} />
              </button>
              <button
                onClick={() => onToggleHeart(comment.id)}
                className={`cursor-pointer ${
                  comment.isHearted ? 'text-[#ff0000]' : 'hover:text-[#ff0000]'
                }`}
              >
                <Heart
                  size={16}
                  className={comment.isHearted ? 'fill-[#ff0000] text-[#ff0000]' : ''}
                />
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  };

  return (
    <div
      className="p-3.5 select-none space-y-4 pb-12 font-sans"
      onClick={() => setActiveMenuCommentId(null)}
    >
      {/* ============================================================ */}
      {/* FULL VIEW HEADER (When "View all" is clicked)               */}
      {/* ============================================================ */}
      {isFullCommentsView ? (
        <div className="space-y-3">
          {/* Header Bar */}
          <div className="flex items-center justify-between pb-1">
            <div className="flex items-center gap-3">
              <button
                onClick={() => setIsFullCommentsView(false)}
                className="p-2 -ml-2 rounded-full hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer text-[#0f0f0f] dark:text-white"
              >
                <ArrowLeft size={22} />
              </button>
              <h2 className="text-[19px] font-bold tracking-tight text-[#0f0f0f] dark:text-white">
                Comments
              </h2>
            </div>

            <div className="flex items-center gap-1">
              <button
                onClick={() => setIsSearchOpen(!isSearchOpen)}
                className="p-2 rounded-full hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer text-[#0f0f0f] dark:text-white"
                title="Search comments"
              >
                <Search size={20} />
              </button>
              <button
                onClick={() => setShowAddModal(true)}
                className="p-2 rounded-full hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer text-[#1a73e8] dark:text-[#3ea6ff]"
                title="Add simulated comment"
              >
                <Plus size={20} />
              </button>
            </div>
          </div>

          {/* Search bar */}
          {isSearchOpen && (
            <div className="relative animate-in fade-in duration-150">
              <input
                type="text"
                placeholder="Search comments, viewers, or videos..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                autoFocus
                className="w-full text-[13px] py-2 pl-9 pr-8 rounded-full border border-black/15 dark:border-white/15 bg-black/5 dark:bg-white/5 focus:outline-none focus:border-red-500 text-[#0f0f0f] dark:text-white"
              />
              <Search size={15} className="absolute left-3.5 top-3 text-zinc-400" />
              {searchQuery && (
                <button
                  onClick={() => setSearchQuery('')}
                  className="absolute right-3 top-2.5 text-zinc-400 hover:text-zinc-600"
                >
                  <X size={15} />
                </button>
              )}
            </div>
          )}

          {/* Filter Chips Bar */}
          <div className="flex items-center gap-2 overflow-x-auto pb-1 scrollbar-none">
            {['Published', "I haven't responded", 'Contains questions', 'Held for review'].map((f) => (
              <button
                key={f}
                onClick={() => setSelectedFilter(f)}
                className={`px-3 py-1.5 rounded-full text-[12px] font-semibold transition-colors whitespace-nowrap cursor-pointer ${
                  selectedFilter === f
                    ? isDark
                      ? 'bg-white text-black'
                      : 'bg-[#0f0f0f] text-white'
                    : isDark
                    ? 'bg-[#272727] text-zinc-300 hover:bg-[#333]'
                    : 'bg-[#f2f2f2] text-zinc-800 hover:bg-zinc-200'
                }`}
              >
                {f}
              </button>
            ))}
          </div>

          {/* List of comments */}
          <div className="space-y-3 pt-1">
            {filteredComments.length === 0 ? (
              <div className="text-center py-12 text-zinc-500 text-[13.5px]">
                No comments found for this filter
              </div>
            ) : (
              filteredComments.map((c) => renderCommentCard(c))
            )}
          </div>
        </div>
      ) : (
        /* ============================================================ */
        /* DEFAULT OVERVIEW (Exact replica of User Screenshot)         */
        /* ============================================================ */
        <>
          {/* 1. TOP METRICS ROW: Comments 28D & Monthly audience 28D */}
          <div className="grid grid-cols-2 gap-3">
            {/* Card 1: Comments 28D */}
            <div
              onClick={() => {
                setTempComments28D(comments28D);
                setTempMonthlyAudience(monthlyAudience28D);
                setIsEditingMetrics(true);
              }}
              className={`p-4 rounded-[16px] border cursor-pointer group transition-all duration-150 ${
                isDark
                  ? 'bg-[#181818] border-white/10 hover:border-white/20'
                  : 'bg-white border-black/10 hover:border-black/20 shadow-xs'
              }`}
            >
              <div className="text-[12.5px] font-normal text-[#606060] dark:text-[#aaaaaa] flex items-center justify-between">
                <span>Comments 28D</span>
                <Edit2 size={11} className="opacity-0 group-hover:opacity-60 transition-opacity" />
              </div>
              <div className="text-[20px] font-bold text-[#0f0f0f] dark:text-white mt-1.5 leading-none">
                {comments28D}
              </div>
            </div>

            {/* Card 2: Monthly audience 28D */}
            <div
              onClick={() => {
                setTempComments28D(comments28D);
                setTempMonthlyAudience(monthlyAudience28D);
                setIsEditingMetrics(true);
              }}
              className={`p-4 rounded-[16px] border cursor-pointer group transition-all duration-150 ${
                isDark
                  ? 'bg-[#181818] border-white/10 hover:border-white/20'
                  : 'bg-white border-black/10 hover:border-black/20 shadow-xs'
              }`}
            >
              <div className="text-[12.5px] font-normal text-[#606060] dark:text-[#aaaaaa] flex items-center justify-between">
                <span>Monthly audience 28D</span>
                <Edit2 size={11} className="opacity-0 group-hover:opacity-60 transition-opacity" />
              </div>
              <div className="text-[20px] font-bold text-[#0f0f0f] dark:text-white mt-1.5 leading-none">
                {monthlyAudience28D}
              </div>
            </div>
          </div>

          {/* 2. COMMENTS SECTION */}
          <div className="space-y-2.5">
            {/* Section Header */}
            <div className="flex items-center justify-between px-0.5">
              <h2 className="text-[19px] font-bold tracking-tight text-[#0f0f0f] dark:text-white">
                Comments
              </h2>
              <button
                onClick={() => setIsFullCommentsView(true)}
                className={`px-3.5 py-1 rounded-full text-[12.5px] font-medium border cursor-pointer transition-colors ${
                  isDark
                    ? 'border-white/15 text-white hover:bg-white/10'
                    : 'border-black/15 text-[#0f0f0f] hover:bg-black/5'
                }`}
              >
                View all
              </button>
            </div>

            {/* Comments Card Container with items from screenshot */}
            <div
              className={`rounded-[18px] border overflow-hidden divide-y ${
                isDark
                  ? 'bg-[#181818] border-white/10 divide-white/5'
                  : 'bg-white border-black/10 divide-black/5 shadow-xs'
              }`}
            >
              {comments.slice(0, 3).map((comment) => (
                <div key={comment.id} className="p-4 space-y-2.5">
                  {/* Context Header: Video Title + Thumbnail or Post Tag */}
                  <div className="flex items-start justify-between gap-3">
                    <div className="text-[13px] font-medium leading-snug line-clamp-2 text-[#0f0f0f] dark:text-zinc-200">
                      {comment.videoTitle}
                    </div>

                    {comment.isPost ? (
                      <div className="flex-shrink-0 flex items-center gap-1 border border-black/15 dark:border-white/15 px-2 py-0.5 rounded-[5px] text-[11px] font-medium text-zinc-700 dark:text-zinc-300">
                        <FileText size={11} />
                        <span>Post</span>
                      </div>
                    ) : comment.videoThumbnail ? (
                      comment.isVideoVertical ? (
                        /* Vertical Short Thumbnail */
                        <div className="w-[36px] h-[48px] rounded-[5px] overflow-hidden bg-zinc-800 flex-shrink-0 border border-black/10 dark:border-white/10">
                          <img
                            src={comment.videoThumbnail}
                            alt=""
                            className="w-full h-full object-cover"
                            crossOrigin="anonymous"
                          />
                        </div>
                      ) : (
                        /* 16:9 Video Thumbnail */
                        <div className="w-[58px] h-[34px] rounded-[4px] overflow-hidden bg-zinc-800 flex-shrink-0 border border-black/10 dark:border-white/10">
                          <img
                            src={comment.videoThumbnail}
                            alt=""
                            className="w-full h-full object-cover"
                            crossOrigin="anonymous"
                          />
                        </div>
                      )
                    ) : null}
                  </div>

                  {/* Comment Author Row */}
                  <div className="flex items-start gap-3">
                    {/* Author Avatar */}
                    {comment.authorAvatar ? (
                      <img
                        src={comment.authorAvatar}
                        alt={comment.authorName}
                        className="w-8 h-8 rounded-full object-cover flex-shrink-0 border border-black/10 dark:border-white/10"
                        crossOrigin="anonymous"
                        onError={(e) => {
                          (e.target as HTMLElement).style.display = 'none';
                        }}
                      />
                    ) : (
                      <div className="w-8 h-8 rounded-full bg-[#212121] text-white font-semibold text-[13px] flex items-center justify-center flex-shrink-0">
                        {comment.authorName.charAt(0).toUpperCase()}
                      </div>
                    )}

                    <div className="flex-1 min-w-0">
                      {/* Author Name / Handle + Red Play Badge + Time Ago */}
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-1.5 text-[12px] flex-wrap">
                          <span className="font-normal text-[#0f0f0f] dark:text-zinc-200">
                            {comment.authorHandle || `@${comment.authorName.toLowerCase().replace(/\s+/g, '')}`}
                          </span>

                          {/* YouTube Red Play Badge */}
                          {comment.hasRedPlayBadge && (
                            <div className="bg-[#ff0000] text-white px-1 py-0.5 rounded-[2.5px] flex items-center justify-center">
                              <span className="text-[7.5px] leading-none font-black">▶</span>
                            </div>
                          )}

                          <span className="text-[#606060] dark:text-[#aaaaaa]">•</span>
                          <span className="text-[#606060] dark:text-[#aaaaaa] text-[11.5px]">
                            {comment.timeAgo}
                          </span>
                        </div>

                        {/* 3-Dots Menu */}
                        <div className="relative">
                          <button
                            onClick={(e) => {
                              e.stopPropagation();
                              setActiveMenuCommentId(
                                activeMenuCommentId === comment.id ? null : comment.id
                              );
                            }}
                            className="p-1 -mr-1 text-[#606060] dark:text-[#aaaaaa] hover:text-black dark:hover:text-white cursor-pointer"
                          >
                            <MoreVertical size={16} />
                          </button>

                          {/* Dropdown Menu */}
                          {activeMenuCommentId === comment.id && (
                            <div
                              onClick={(e) => e.stopPropagation()}
                              className={`absolute right-0 top-6 z-30 w-44 rounded-xl border shadow-xl py-1 text-[13px] ${
                                isDark ? 'bg-[#282828] border-white/10 text-white' : 'bg-white border-black/10 text-black'
                              }`}
                            >
                              <button
                                onClick={() => {
                                  onToggleHeart(comment.id);
                                  setActiveMenuCommentId(null);
                                }}
                                className="w-full px-3 py-2 text-left hover:bg-black/5 dark:hover:bg-white/5 flex items-center gap-2 cursor-pointer"
                              >
                                <Heart size={14} />
                                <span>{comment.isHearted ? 'Remove heart' : 'Heart comment'}</span>
                              </button>
                              <button
                                onClick={() => {
                                  setActiveReplyCommentId(comment.id);
                                  setActiveMenuCommentId(null);
                                }}
                                className="w-full px-3 py-2 text-left hover:bg-black/5 dark:hover:bg-white/5 flex items-center gap-2 cursor-pointer"
                              >
                                <MessageSquare size={14} />
                                <span>Reply to comment</span>
                              </button>
                              <button
                                onClick={() => {
                                  handleToggleLike(comment.id);
                                  setActiveMenuCommentId(null);
                                }}
                                className="w-full px-3 py-2 text-left hover:bg-black/5 dark:hover:bg-white/5 flex items-center gap-2 cursor-pointer"
                              >
                                <ThumbsUp size={14} />
                                <span>Like comment</span>
                              </button>
                            </div>
                          )}
                        </div>
                      </div>

                      {/* Comment Body Text */}
                      <p className="text-[13.5px] mt-1 leading-snug text-[#0f0f0f] dark:text-zinc-200">
                        {translatedMap[comment.id]
                          ? comment.text === 'Massa I use that particular vpn but still not received credits thanks'
                            ? 'मासा मैंने उस विशेष वीपीएन का उपयोग किया लेकिन अभी तक क्रेडिट नहीं मिला धन्यवाद'
                            : `[अनुवाद]: ${comment.text}`
                          : comment.text}
                      </p>

                      {/* Translate Link (e.g. Translate to Hindi) */}
                      {comment.hasTranslate && (
                        <div className="mt-1.5">
                          <button
                            onClick={() =>
                              setTranslatedMap((prev) => ({
                                ...prev,
                                [comment.id]: !prev[comment.id],
                              }))
                            }
                            className="text-[12px] text-[#606060] dark:text-[#aaaaaa] hover:underline cursor-pointer font-normal"
                          >
                            {translatedMap[comment.id] ? 'Show original' : 'Translate to Hindi'}
                          </button>
                        </div>
                      )}

                      {/* Reactions Bar: 👍 👎 💬 🤍 */}
                      <div className="flex items-center gap-6 mt-2.5 text-[#606060] dark:text-[#aaaaaa]">
                        {/* Thumbs Up */}
                        <button
                          onClick={() => handleToggleLike(comment.id)}
                          className={`cursor-pointer hover:text-black dark:hover:text-white transition-transform active:scale-125 flex items-center gap-1 ${
                            likedComments[comment.id] ? 'text-black dark:text-white' : ''
                          }`}
                          title="Like"
                        >
                          <ThumbsUp
                            size={16}
                            className={likedComments[comment.id] ? 'fill-current' : ''}
                          />
                        </button>

                        {/* Thumbs Down */}
                        <button
                          onClick={() => handleToggleDislike(comment.id)}
                          className={`cursor-pointer hover:text-black dark:hover:text-white transition-transform active:scale-125 ${
                            dislikedComments[comment.id] ? 'text-black dark:text-white' : ''
                          }`}
                          title="Dislike"
                        >
                          <ThumbsDown
                            size={16}
                            className={dislikedComments[comment.id] ? 'fill-current' : ''}
                          />
                        </button>

                        {/* Reply Bubble */}
                        <button
                          onClick={() =>
                            setActiveReplyCommentId(
                              activeReplyCommentId === comment.id ? null : comment.id
                            )
                          }
                          className="cursor-pointer hover:text-black dark:hover:text-white transition-transform active:scale-125"
                          title="Reply"
                        >
                          <MessageSquare size={16} />
                        </button>

                        {/* Creator Heart */}
                        <button
                          onClick={() => onToggleHeart(comment.id)}
                          className={`relative cursor-pointer transition-transform active:scale-125 ${
                            comment.isHearted ? 'text-[#ff0000]' : 'hover:text-[#ff0000]'
                          }`}
                          title={comment.isHearted ? 'Hearted' : 'Give heart'}
                        >
                          <Heart
                            size={17}
                            className={comment.isHearted ? 'fill-[#ff0000] text-[#ff0000]' : ''}
                          />
                          {comment.isHearted && (
                            <div className="absolute -bottom-1 -right-1.5 w-3.5 h-3.5 rounded-full overflow-hidden border border-white dark:border-black">
                              {channel.logoUrl ? (
                                <img
                                  src={channel.logoUrl}
                                  alt=""
                                  className="w-full h-full object-cover"
                                />
                              ) : (
                                <div className="w-full h-full bg-purple-600" />
                              )}
                            </div>
                          )}
                        </button>
                      </div>

                      {/* Smart Response Pills (e.g. Try again, Check now, Working) */}
                      {comment.smartReplies && comment.smartReplies.length > 0 && (
                        <div className="flex items-center gap-2 mt-3 flex-wrap">
                          {comment.smartReplies.map((replyChip) => (
                            <button
                              key={replyChip}
                              onClick={() => handleSendReply(comment.id, replyChip)}
                              className={`px-3 py-1.5 rounded-[8px] text-[12px] font-normal border cursor-pointer transition-all active:scale-95 ${
                                isDark
                                  ? 'border-white/15 text-zinc-200 hover:bg-white/10'
                                  : 'border-black/15 text-zinc-800 hover:bg-black/5'
                              }`}
                            >
                              {replyChip}
                            </button>
                          ))}
                        </div>
                      )}

                      {/* Inline Replies Stream */}
                      {postedReplies[comment.id] && postedReplies[comment.id].length > 0 && (
                        <div className="mt-3 pl-3 border-l-2 border-red-500/40 space-y-2">
                          {postedReplies[comment.id].map((rep, idx) => (
                            <div key={idx} className="flex items-start gap-2 text-[12.5px]">
                              {channel.logoUrl ? (
                                <img
                                  src={channel.logoUrl}
                                  alt=""
                                  className="w-5 h-5 rounded-full object-cover mt-0.5"
                                />
                              ) : (
                                <div className="w-5 h-5 rounded-full bg-purple-600 text-[10px] text-white flex items-center justify-center font-bold">
                                  {channel.name.charAt(0)}
                                </div>
                              )}
                              <div>
                                <span className="font-semibold text-[11.5px] mr-1 text-[#0f0f0f] dark:text-white">
                                  {channel.name}
                                </span>
                                <span className="text-[#606060] dark:text-[#aaaaaa] text-[10.5px]">
                                  Just now
                                </span>
                                <p className="text-zinc-800 dark:text-zinc-200">{rep}</p>
                              </div>
                            </div>
                          ))}
                        </div>
                      )}

                      {/* Inline Reply Input Field */}
                      {activeReplyCommentId === comment.id && (
                        <div className="mt-3 flex items-center gap-2 animate-in fade-in duration-150">
                          <input
                            type="text"
                            placeholder="Add a reply..."
                            value={replyInputs[comment.id] || ''}
                            onChange={(e) =>
                              setReplyInputs((prev) => ({
                                ...prev,
                                [comment.id]: e.target.value,
                              }))
                            }
                            onKeyDown={(e) => {
                              if (e.key === 'Enter') handleSendReply(comment.id);
                            }}
                            className={`flex-1 text-[12.5px] px-3 py-1.5 rounded-full border outline-none ${
                              isDark
                                ? 'bg-[#222] border-white/15 text-white focus:border-red-500'
                                : 'bg-zinc-100 border-black/15 text-black focus:border-red-500'
                            }`}
                            autoFocus
                          />
                          <button
                            onClick={() => handleSendReply(comment.id)}
                            className="p-1.5 rounded-full bg-red-600 text-white hover:bg-red-700 cursor-pointer"
                          >
                            <Send size={13} />
                          </button>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* 3. VIEWER POSTS SECTION */}
          <div className="space-y-2.5 pt-1">
            <div className="flex items-center justify-between px-0.5">
              <h2 className="text-[19px] font-bold tracking-tight text-[#0f0f0f] dark:text-white">
                Viewer posts
              </h2>
              <button
                onClick={() => setShowPostCreatorModal(true)}
                className={`px-3.5 py-1 rounded-full text-[12.5px] font-medium border cursor-pointer transition-colors ${
                  isDark
                    ? 'border-white/15 text-white hover:bg-white/10'
                    : 'border-black/15 text-[#0f0f0f] hover:bg-black/5'
                }`}
              >
                View all
              </button>
            </div>

            {/* Viewer posts container */}
            <div
              className={`rounded-[18px] border p-3.5 ${
                isDark ? 'bg-[#181818] border-white/10' : 'bg-white border-black/10 shadow-xs'
              }`}
            >
              {userPosts.length === 0 ? (
                <div
                  onClick={() => setShowPostCreatorModal(true)}
                  className={`rounded-[12px] py-4 px-4 text-center text-[13px] cursor-pointer hover:opacity-80 transition-opacity ${
                    isDark ? 'bg-[#242424] text-[#aaaaaa]' : 'bg-[#f2f2f2] text-[#606060]'
                  }`}
                >
                  No published posts yet
                </div>
              ) : (
                <div className="space-y-2">
                  {userPosts.map((post, i) => (
                    <div
                      key={i}
                      className={`p-3 rounded-xl border text-[13px] ${
                        isDark ? 'bg-[#222] border-white/5' : 'bg-zinc-50 border-black/5'
                      }`}
                    >
                      <p className="text-[#0f0f0f] dark:text-white">{post}</p>
                      <span className="text-[11px] text-zinc-500 mt-1 block">Just now</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>

          {/* 4. COMMUNITY SPOTLIGHT SECTION */}
          <div className="space-y-1.5 pt-1">
            <h2 className="text-[19px] font-bold tracking-tight text-[#0f0f0f] dark:text-white px-0.5">
              Community Spotlight
            </h2>
            <p className="text-[12px] text-[#606060] dark:text-[#aaaaaa] leading-tight px-0.5">
              Weekly highlight of your most engaged audience members, including your top commenters
            </p>

            {/* Horizontal Cards Carousel */}
            <div className="flex items-stretch gap-3 overflow-x-auto pt-2 pb-1 scrollbar-none">
              {spotlightMembers.map((member) => (
                <div
                  key={member.id}
                  className={`min-w-[155px] flex-1 max-w-[180px] rounded-[18px] border p-4 flex flex-col items-center justify-center text-center transition-all ${
                    isDark
                      ? 'bg-[#181818] border-white/10 hover:border-white/20'
                      : 'bg-white border-black/10 hover:border-black/20 shadow-xs'
                  }`}
                >
                  {/* Avatar */}
                  <div className="w-[60px] h-[60px] rounded-full overflow-hidden mb-3 border-2 border-black/5 dark:border-white/10 shadow-sm flex items-center justify-center bg-zinc-800 flex-shrink-0">
                    {member.avatarUrl ? (
                      <img
                        src={member.avatarUrl}
                        alt={member.name}
                        className="w-full h-full object-cover"
                        crossOrigin="anonymous"
                      />
                    ) : (
                      <span className="text-white font-bold text-[18px]">
                        {member.name.charAt(0).toUpperCase()}
                      </span>
                    )}
                  </div>

                  {/* Name + Red Play Badge */}
                  <div className="flex items-center justify-center gap-1.5 w-full">
                    <span className="font-semibold text-[13.5px] text-[#0f0f0f] dark:text-white truncate">
                      {member.name}
                    </span>
                    {member.hasRedPlayBadge && (
                      <div className="bg-[#ff0000] text-white px-1 py-0.5 rounded-[2.5px] flex items-center justify-center flex-shrink-0">
                        <span className="text-[7.5px] leading-none font-black">▶</span>
                      </div>
                    )}
                  </div>

                  {/* Handle */}
                  <div className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mt-0.5 truncate w-full">
                    {member.handle}
                  </div>

                  {/* Comment Count Metric */}
                  <div className="flex items-center gap-1.5 text-[12.5px] font-medium text-[#0f0f0f] dark:text-zinc-200 mt-2.5 pt-0.5">
                    <MessageSquare size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
                    <span>{member.commentCount}</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* 5. MODERATION SECTION */}
          <div className="space-y-2.5 pt-1">
            <h2 className="text-[19px] font-bold tracking-tight text-[#0f0f0f] dark:text-white px-0.5">
              Moderation
            </h2>

            {/* Moderation Controls Card */}
            <div
              className={`rounded-[18px] border overflow-hidden divide-y ${
                isDark
                  ? 'bg-[#181818] border-white/10 divide-white/5'
                  : 'bg-white border-black/10 divide-black/5 shadow-xs'
              }`}
            >
              {/* Row 1: Content controls */}
              <button
                onClick={() => setShowControlsModal(true)}
                className="w-full px-4 py-3.5 flex items-center gap-3.5 text-left hover:bg-black/5 dark:hover:bg-white/5 transition-colors cursor-pointer"
              >
                <SlidersHorizontal size={18} className="text-[#0f0f0f] dark:text-white" />
                <span className="text-[14px] font-normal text-[#0f0f0f] dark:text-white">
                  Content controls
                </span>
              </button>

              {/* Row 2: Learn about comment settings */}
              <button
                onClick={() => setShowSettingsInfoModal(true)}
                className="w-full px-4 py-3.5 flex items-center gap-3.5 text-left hover:bg-black/5 dark:hover:bg-white/5 transition-colors cursor-pointer"
              >
                <Info size={18} className="text-[#0f0f0f] dark:text-white" />
                <span className="text-[14px] font-normal text-[#0f0f0f] dark:text-white">
                  Learn about comment settings
                </span>
              </button>
            </div>
          </div>
        </>
      )}

      {/* ============================================================ */}
      {/* MODALS & DRAWERS                                             */}
      {/* ============================================================ */}

      {/* 1. Edit Metrics Modal (Comments 28D & Monthly audience 28D) */}
      {isEditingMetrics && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-in fade-in">
          <div
            className={`w-full max-w-sm rounded-[20px] p-5 space-y-4 shadow-2xl ${
              isDark ? 'bg-[#212121] text-white border border-white/10' : 'bg-white text-black border border-black/10'
            }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[16px] font-bold">Edit 28D Community Metrics</h3>
              <button
                onClick={() => setIsEditingMetrics(false)}
                className="p-1 rounded-full hover:bg-black/10 dark:hover:bg-white/10"
              >
                <X size={18} />
              </button>
            </div>

            <div className="space-y-3">
              <div>
                <label className="text-[12px] text-zinc-500 font-medium block mb-1">
                  Comments 28D
                </label>
                <input
                  type="text"
                  value={tempComments28D}
                  onChange={(e) => setTempComments28D(e.target.value)}
                  className="w-full text-[14px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none font-semibold"
                />
              </div>

              <div>
                <label className="text-[12px] text-zinc-500 font-medium block mb-1">
                  Monthly audience 28D
                </label>
                <input
                  type="text"
                  value={tempMonthlyAudience}
                  onChange={(e) => setTempMonthlyAudience(e.target.value)}
                  className="w-full text-[14px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none font-semibold"
                />
              </div>
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <button
                onClick={() => setIsEditingMetrics(false)}
                className="px-4 py-2 text-[13px] font-medium rounded-full hover:bg-black/5 dark:hover:bg-white/5"
              >
                Cancel
              </button>
              <button
                onClick={() => {
                  setComments28D(tempComments28D);
                  setMonthlyAudience28D(tempMonthlyAudience);
                  setIsEditingMetrics(false);
                }}
                className="px-5 py-2 text-[13px] font-semibold rounded-full bg-red-600 text-white hover:bg-red-700"
              >
                Save
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 2. Add Simulated Comment Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-in fade-in">
          <form
            onSubmit={handleCreateComment}
            className={`w-full max-w-sm rounded-[20px] p-5 space-y-3 shadow-2xl ${
              isDark ? 'bg-[#212121] text-white border border-white/10' : 'bg-white text-black border border-black/10'
            }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[16px] font-bold">Add Test Comment</h3>
              <button
                type="button"
                onClick={() => setShowAddModal(false)}
                className="p-1 rounded-full hover:bg-black/10 dark:hover:bg-white/10"
              >
                <X size={18} />
              </button>
            </div>

            <input
              type="text"
              placeholder="Author Name (e.g. Bheja Fry Ai)"
              value={newAuthor}
              onChange={(e) => setNewAuthor(e.target.value)}
              className="w-full text-[13px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none"
            />

            <input
              type="text"
              placeholder="Handle (e.g. @bhejafry22)"
              value={newHandle}
              onChange={(e) => setNewHandle(e.target.value)}
              className="w-full text-[13px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none"
            />

            <input
              type="text"
              placeholder="Video / Post Title"
              value={newVideoTitle}
              onChange={(e) => setNewVideoTitle(e.target.value)}
              className="w-full text-[13px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none"
            />

            <textarea
              rows={3}
              placeholder="Comment text (e.g. Vidio nhi bnate tum ab kyu)"
              value={newText}
              onChange={(e) => setNewText(e.target.value)}
              className="w-full text-[13px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none resize-none"
            />

            <div className="flex items-center gap-2">
              <input
                type="checkbox"
                id="isPostType"
                checked={isNewPostType}
                onChange={(e) => setIsNewPostType(e.target.checked)}
                className="rounded text-red-600"
              />
              <label htmlFor="isPostType" className="text-[12.5px] text-zinc-600 dark:text-zinc-400">
                Show as Community Post Comment
              </label>
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setShowAddModal(false)}
                className="px-4 py-2 text-[13px] font-medium rounded-full hover:bg-black/5 dark:hover:bg-white/5"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-5 py-2 text-[13px] font-semibold rounded-full bg-red-600 text-white hover:bg-red-700"
              >
                Post Comment
              </button>
            </div>
          </form>
        </div>
      )}

      {/* 3. Content Controls Modal */}
      {showControlsModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-in fade-in">
          <div
            className={`w-full max-w-sm rounded-[20px] p-5 space-y-4 shadow-2xl ${
              isDark ? 'bg-[#212121] text-white border border-white/10' : 'bg-white text-black border border-black/10'
            }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[16px] font-bold">Content Controls</h3>
              <button
                onClick={() => setShowControlsModal(false)}
                className="p-1 rounded-full hover:bg-black/10 dark:hover:bg-white/10"
              >
                <X size={18} />
              </button>
            </div>

            <div className="space-y-3 text-[13px]">
              <div>
                <label className="text-[12px] text-zinc-500 font-medium block mb-1">
                  Hold potentially inappropriate comments for review
                </label>
                <div className="grid grid-cols-3 gap-1.5 p-1 rounded-xl bg-black/5 dark:bg-white/5">
                  {(['Basic', 'Strict', 'Off'] as const).map((lvl) => (
                    <button
                      key={lvl}
                      type="button"
                      onClick={() => setHoldReviewLevel(lvl)}
                      className={`py-1.5 rounded-lg text-[12px] font-medium transition-all ${
                        holdReviewLevel === lvl
                          ? 'bg-red-600 text-white shadow-xs'
                          : 'text-zinc-500 hover:text-zinc-900 dark:hover:text-white'
                      }`}
                    >
                      {lvl}
                    </button>
                  ))}
                </div>
              </div>

              <div className="flex items-center justify-between py-1">
                <span className="text-zinc-700 dark:text-zinc-300">Block links in comments</span>
                <input
                  type="checkbox"
                  checked={blockLinks}
                  onChange={(e) => setBlockLinks(e.target.checked)}
                  className="rounded text-red-600 scale-125"
                />
              </div>

              <div>
                <label className="text-[12px] text-zinc-500 font-medium block mb-1">
                  Blocked words (comma separated)
                </label>
                <input
                  type="text"
                  placeholder="spam, promotion, scam..."
                  value={blockedWords}
                  onChange={(e) => setBlockedWords(e.target.value)}
                  className="w-full text-[13px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none"
                />
              </div>
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <button
                onClick={() => setShowControlsModal(false)}
                className="px-5 py-2 text-[13px] font-semibold rounded-full bg-red-600 text-white hover:bg-red-700"
              >
                Done
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 4. Learn About Comment Settings Modal */}
      {showSettingsInfoModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-in fade-in">
          <div
            className={`w-full max-w-sm rounded-[20px] p-5 space-y-3 shadow-2xl ${
              isDark ? 'bg-[#212121] text-white border border-white/10' : 'bg-white text-black border border-black/10'
            }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[16px] font-bold">Comment Settings Guide</h3>
              <button
                onClick={() => setShowSettingsInfoModal(false)}
                className="p-1 rounded-full hover:bg-black/10 dark:hover:bg-white/10"
              >
                <X size={18} />
              </button>
            </div>

            <div className="space-y-2.5 text-[12.5px] text-zinc-600 dark:text-zinc-300">
              <p>
                <strong>Automatic Moderation:</strong> YouTube Studio scans comments and holds spam, offensive remarks, or unauthorized promotions for review.
              </p>
              <p>
                <strong>Heart & Pin:</strong> Highlighting comments with a heart gives the author a notification and shows your channel badge.
              </p>
              <p>
                <strong>Community Spotlight:</strong> Displays your top engaged commenters from the past 7 days to celebrate active viewers.
              </p>
            </div>

            <div className="flex justify-end pt-2">
              <button
                onClick={() => setShowSettingsInfoModal(false)}
                className="px-5 py-2 text-[13px] font-semibold rounded-full bg-red-600 text-white hover:bg-red-700"
              >
                Got it
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 5. Create Viewer Post Modal */}
      {showPostCreatorModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-in fade-in">
          <form
            onSubmit={handleCreatePost}
            className={`w-full max-w-sm rounded-[20px] p-5 space-y-3 shadow-2xl ${
              isDark ? 'bg-[#212121] text-white border border-white/10' : 'bg-white text-black border border-black/10'
            }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-[16px] font-bold">Create Community Post</h3>
              <button
                type="button"
                onClick={() => setShowPostCreatorModal(false)}
                className="p-1 rounded-full hover:bg-black/10 dark:hover:bg-white/10"
              >
                <X size={18} />
              </button>
            </div>

            <textarea
              rows={4}
              placeholder="Ask a question, share an update, or run a poll with your viewers..."
              value={newPostText}
              onChange={(e) => setNewPostText(e.target.value)}
              className="w-full text-[13px] p-2.5 rounded-xl border border-zinc-300 dark:border-zinc-700 bg-black/5 dark:bg-white/5 outline-none resize-none"
              autoFocus
            />

            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setShowPostCreatorModal(false)}
                className="px-4 py-2 text-[13px] font-medium rounded-full hover:bg-black/5 dark:hover:bg-white/5"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-5 py-2 text-[13px] font-semibold rounded-full bg-red-600 text-white hover:bg-red-700"
              >
                Publish Post
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
