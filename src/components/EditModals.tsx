import React, { useState, useEffect } from 'react';
import { ChannelProfile, ChannelStat, VideoContent, ArrowType } from '../types';
import { X, Upload, Image as ImageIcon, Sparkles, Check, DollarSign } from 'lucide-react';

/* =========================================================
   1. CHANNEL EDIT MODAL
========================================================= */
interface ChannelEditModalProps {
  isOpen: boolean;
  channel: ChannelProfile;
  onClose: () => void;
  onSave: (updated: ChannelProfile) => void;
}

export const ChannelEditModal: React.FC<ChannelEditModalProps> = ({
  isOpen,
  channel,
  onClose,
  onSave,
}) => {
  const [name, setName] = useState(channel.name);
  const [subscribers, setSubscribers] = useState(channel.subscribers);
  const [subscribersSubtext, setSubscribersSubtext] = useState(channel.subscribersSubtext || 'Total subscribers');
  const [logoUrl, setLogoUrl] = useState(channel.logoUrl || '');
  const [logoColor, setLogoColor] = useState(channel.logoColor || '#9c27b0');
  const [verified, setVerified] = useState(channel.verified);
  const [notificationCount, setNotificationCount] = useState(channel.notificationCount || 0);

  useEffect(() => {
    setName(channel.name);
    setSubscribers(channel.subscribers);
    setSubscribersSubtext(channel.subscribersSubtext || 'Total subscribers');
    setLogoUrl(channel.logoUrl || '');
    setLogoColor(channel.logoColor || '#9c27b0');
    setVerified(channel.verified);
    setNotificationCount(channel.notificationCount || 0);
  }, [channel, isOpen]);

  if (!isOpen) return null;

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        if (reader.result) setLogoUrl(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  const getInitials = (n: string) => {
    return (n || 'MC').trim().split(/\s+/).map((w) => w[0] || '').join('').slice(0, 2).toUpperCase() || 'MC';
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-xs overflow-y-auto">
      <div className="bg-zinc-900 border border-zinc-700 rounded-2xl w-full max-w-md p-5 text-white shadow-2xl animate-in fade-in zoom-in-95 duration-150">
        {/* Header */}
        <div className="flex justify-between items-center pb-3 border-b border-zinc-800">
          <h3 className="text-lg font-bold">Edit Channel Details</h3>
          <button onClick={onClose} className="p-1 rounded-lg text-zinc-400 hover:text-white hover:bg-zinc-800 cursor-pointer">
            <X size={20} />
          </button>
        </div>

        <div className="space-y-4 py-4 max-h-[70vh] overflow-y-auto custom-scrollbar px-1">
          {/* Avatar Preview + Color */}
          <div className="flex items-center gap-4 p-3 bg-zinc-800/60 rounded-xl border border-zinc-700/50">
            <div className="w-16 h-16 rounded-full overflow-hidden flex-shrink-0 border-2 border-red-500 shadow-md">
              {logoUrl ? (
                <img src={logoUrl} alt="" className="w-full h-full object-cover" />
              ) : (
                <div
                  className="w-full h-full flex items-center justify-center text-xl font-bold text-white"
                  style={{ backgroundColor: logoColor }}
                >
                  {getInitials(name)}
                </div>
              )}
            </div>

            <div className="flex-1 space-y-1.5">
              <label className="text-xs font-semibold text-zinc-300">Channel Avatar</label>
              <div className="flex items-center gap-2">
                <label className="px-3 py-1.5 text-xs font-semibold bg-zinc-700 hover:bg-zinc-600 rounded-lg cursor-pointer flex items-center gap-1.5 transition-colors">
                  <Upload size={12} /> Upload Photo
                  <input type="file" accept="image/*" onChange={handleFileUpload} className="hidden" />
                </label>
                {logoUrl && (
                  <button
                    onClick={() => setLogoUrl('')}
                    className="text-xs text-red-400 hover:underline cursor-pointer"
                  >
                    Clear URL
                  </button>
                )}
              </div>
            </div>
          </div>

          {/* Logo URL Input */}
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Image URL (or Unsplash)</label>
            <input
              type="text"
              value={logoUrl}
              onChange={(e) => setLogoUrl(e.target.value)}
              placeholder="https://images.unsplash.com/..."
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-red-500"
            />
          </div>

          {/* Color Presets */}
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Avatar Fallback Color</label>
            <div className="flex gap-2">
              {['#9c27b0', '#e11d48', '#2563eb', '#059669', '#d97706', '#4f46e5'].map((color) => (
                <button
                  key={color}
                  type="button"
                  onClick={() => setLogoColor(color)}
                  className={`w-7 h-7 rounded-full border-2 transition-transform cursor-pointer ${
                    logoColor === color ? 'scale-110 border-white' : 'border-transparent'
                  }`}
                  style={{ backgroundColor: color }}
                />
              ))}
            </div>
          </div>

          {/* Channel Name */}
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Channel Name</label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g. My Channel"
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-red-500 font-semibold"
            />
          </div>

          {/* Total Subscribers */}
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Total Subscribers</label>
            <input
              type="text"
              value={subscribers}
              onChange={(e) => setSubscribers(e.target.value)}
              placeholder="e.g. 167,346 or 1.2M"
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-red-500 font-mono"
            />
          </div>

          {/* Verified Badge & Notifications */}
          <div className="grid grid-cols-2 gap-3 pt-1">
            <label className="flex items-center gap-2 p-2.5 bg-zinc-800/80 rounded-lg border border-zinc-700 cursor-pointer">
              <input
                type="checkbox"
                checked={verified}
                onChange={(e) => setVerified(e.target.checked)}
                className="rounded accent-red-600 w-4 h-4 cursor-pointer"
              />
              <span className="text-xs font-medium">Verified Badge ✓</span>
            </label>

            <div className="p-2.5 bg-zinc-800/80 rounded-lg border border-zinc-700 flex items-center justify-between">
              <span className="text-xs font-medium">Notif Badge</span>
              <input
                type="number"
                min={0}
                max={999}
                value={notificationCount}
                onChange={(e) => setNotificationCount(parseInt(e.target.value, 10) || 0)}
                className="w-14 bg-zinc-900 border border-zinc-600 rounded px-1.5 py-0.5 text-xs text-center font-bold"
              />
            </div>
          </div>
        </div>

        {/* Action Buttons */}
        <div className="flex gap-2 pt-4 border-t border-zinc-800">
          <button
            onClick={onClose}
            className="flex-1 py-2.5 rounded-xl border border-zinc-700 text-sm font-semibold hover:bg-zinc-800 cursor-pointer transition-colors"
          >
            Cancel
          </button>
          <button
            onClick={() => {
              onSave({
                ...channel,
                name: name.trim() || 'My Channel',
                subscribers: subscribers.trim() || '167,346',
                subscribersSubtext,
                logoUrl,
                logoColor,
                verified,
                notificationCount,
              });
              onClose();
            }}
            className="flex-1 py-2.5 rounded-xl bg-red-600 hover:bg-red-700 text-white text-sm font-bold cursor-pointer transition-colors shadow-md"
          >
            Save Channel
          </button>
        </div>
      </div>
    </div>
  );
};

/* =========================================================
   2. STAT BOX EDIT MODAL
========================================================= */
interface StatEditModalProps {
  isOpen: boolean;
  statIndex: number | null;
  stats: ChannelStat[];
  onClose: () => void;
  onSave: (index: number, updated: ChannelStat) => void;
}

export const StatEditModal: React.FC<StatEditModalProps> = ({
  isOpen,
  statIndex,
  stats,
  onClose,
  onSave,
}) => {
  if (!isOpen || statIndex === null || !stats[statIndex]) return null;

  const current = stats[statIndex];
  const [label, setLabel] = useState(current.label);
  const [value, setValue] = useState(current.value);
  const [arrow, setArrow] = useState<ArrowType>(current.arrow);
  const [changeText, setChangeText] = useState(current.changeText || '');

  useEffect(() => {
    if (current) {
      setLabel(current.label);
      setValue(current.value);
      setArrow(current.arrow);
      setChangeText(current.changeText || '');
    }
  }, [statIndex, isOpen]);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-xs">
      <div className="bg-zinc-900 border border-zinc-700 rounded-2xl w-full max-w-sm p-5 text-white shadow-2xl animate-in fade-in zoom-in-95">
        <div className="flex justify-between items-center pb-3 border-b border-zinc-800">
          <h3 className="text-base font-bold">Edit Stat: {current.label}</h3>
          <button onClick={onClose} className="p-1 rounded-lg text-zinc-400 hover:text-white hover:bg-zinc-800 cursor-pointer">
            <X size={18} />
          </button>
        </div>

        <div className="space-y-3.5 py-4">
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Metric Label</label>
            <input
              type="text"
              value={label}
              onChange={(e) => setLabel(e.target.value)}
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-red-500"
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Display Value</label>
            <input
              type="text"
              value={value}
              onChange={(e) => setValue(e.target.value)}
              placeholder="e.g. 3,465 or US$780.28"
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-sm text-white font-mono font-bold focus:outline-none focus:border-red-500"
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Trend Status Indicator</label>
            <div className="grid grid-cols-3 gap-2">
              <button
                type="button"
                onClick={() => setArrow('up')}
                className={`py-2 px-2 rounded-lg text-xs font-bold flex items-center justify-center gap-1 border transition-colors cursor-pointer ${
                  arrow === 'up'
                    ? 'bg-emerald-950/80 border-emerald-500 text-emerald-400'
                    : 'bg-zinc-800 border-zinc-700 text-zinc-400 hover:bg-zinc-700'
                }`}
              >
                <Check size={14} /> Up (Green)
              </button>

              <button
                type="button"
                onClick={() => setArrow('down')}
                className={`py-2 px-2 rounded-lg text-xs font-bold flex items-center justify-center gap-1 border transition-colors cursor-pointer ${
                  arrow === 'down'
                    ? 'bg-red-950/80 border-red-500 text-red-400'
                    : 'bg-zinc-800 border-zinc-700 text-zinc-400 hover:bg-zinc-700'
                }`}
              >
                <span>↓</span> Down (Red)
              </button>

              <button
                type="button"
                onClick={() => setArrow('neutral')}
                className={`py-2 px-2 rounded-lg text-xs font-bold flex items-center justify-center gap-1 border transition-colors cursor-pointer ${
                  arrow === 'neutral'
                    ? 'bg-zinc-700 border-zinc-400 text-white'
                    : 'bg-zinc-800 border-zinc-700 text-zinc-400 hover:bg-zinc-700'
                }`}
              >
                <span>↓</span> Neutral
              </button>
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Subtext / Comparison Note</label>
            <input
              type="text"
              value={changeText}
              onChange={(e) => setChangeText(e.target.value)}
              placeholder="e.g. 84% more than usual"
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-red-500"
            />
          </div>
        </div>

        <div className="flex gap-2 pt-3 border-t border-zinc-800">
          <button
            onClick={onClose}
            className="flex-1 py-2 rounded-xl border border-zinc-700 text-xs font-semibold hover:bg-zinc-800 cursor-pointer"
          >
            Cancel
          </button>
          <button
            onClick={() => {
              onSave(statIndex, {
                ...current,
                label: label.trim() || current.label,
                value: value.trim() || current.value,
                arrow,
                changeText,
              });
              onClose();
            }}
            className="flex-1 py-2 rounded-xl bg-red-600 hover:bg-red-700 text-white text-xs font-bold cursor-pointer"
          >
            Save Stat
          </button>
        </div>
      </div>
    </div>
  );
};

/* =========================================================
   3. VIDEO EDIT MODAL
========================================================= */
interface VideoEditModalProps {
  isOpen: boolean;
  video: VideoContent;
  currencySymbol: string;
  onClose: () => void;
  onSave: (updated: VideoContent) => void;
}

export const VideoEditModal: React.FC<VideoEditModalProps> = ({
  isOpen,
  video,
  currencySymbol,
  onClose,
  onSave,
}) => {
  const [title, setTitle] = useState(video.title);
  const [thumbnailUrl, setThumbnailUrl] = useState(video.thumbnailUrl || '');
  const [durationText, setDurationText] = useState(video.durationText || 'First 12 hours, 41 minutes');
  const [views, setViews] = useState(video.views);
  const [likes, setLikes] = useState(video.likes);
  const [comments, setComments] = useState(video.comments);
  const [revenue, setRevenue] = useState(video.revenue);
  const [rankingByViews, setRankingByViews] = useState(video.rankingByViews || '6 of 10');
  const [avgPercentageViewed, setAvgPercentageViewed] = useState(video.avgPercentageViewed || '62.2%');
  const [viewsStatus, setViewsStatus] = useState<ArrowType>(video.viewsStatus || 'up');
  const [avgPctStatus, setAvgPctStatus] = useState<ArrowType>(video.avgPctStatus || 'down');
  const [likesStatus, setLikesStatus] = useState<ArrowType>(video.likesStatus || 'up');

  useEffect(() => {
    setTitle(video.title);
    setThumbnailUrl(video.thumbnailUrl || '');
    setDurationText(video.durationText || 'First 12 hours, 41 minutes');
    setViews(video.views);
    setLikes(video.likes);
    setComments(video.comments);
    setRevenue(video.revenue);
    setRankingByViews(video.rankingByViews || '6 of 10');
    setAvgPercentageViewed(video.avgPercentageViewed || '62.2%');
    setViewsStatus(video.viewsStatus || 'up');
    setAvgPctStatus(video.avgPctStatus || 'down');
    setLikesStatus(video.likesStatus || 'up');
  }, [video, isOpen]);

  if (!isOpen) return null;

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        if (reader.result) setThumbnailUrl(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-xs overflow-y-auto">
      <div className="bg-zinc-900 border border-zinc-700 rounded-2xl w-full max-w-md p-5 text-white shadow-2xl animate-in fade-in zoom-in-95 my-6">
        <div className="flex justify-between items-center pb-3 border-b border-zinc-800">
          <h3 className="text-base font-bold">Edit Video Performance</h3>
          <button onClick={onClose} className="p-1 rounded-lg text-zinc-400 hover:text-white hover:bg-zinc-800 cursor-pointer">
            <X size={20} />
          </button>
        </div>

        <div className="space-y-3.5 py-4 max-h-[70vh] overflow-y-auto custom-scrollbar px-1">
          {/* Thumbnail Preview + File Upload */}
          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-zinc-400">Thumbnail Preview</label>
            <div className="h-36 rounded-lg overflow-hidden bg-zinc-800 border border-zinc-700 relative flex items-center justify-center group">
              {thumbnailUrl ? (
                <img src={thumbnailUrl} alt="" className="w-full h-full object-cover" />
              ) : (
                <div className="text-zinc-500 flex flex-col items-center gap-1">
                  <ImageIcon size={32} />
                  <span className="text-xs">No thumbnail selected</span>
                </div>
              )}
            </div>

            <div className="flex items-center gap-2 pt-1">
              <label className="flex-1 py-1.5 text-xs font-semibold bg-zinc-800 hover:bg-zinc-700 rounded-lg cursor-pointer flex items-center justify-center gap-1.5 border border-zinc-700">
                <Upload size={12} /> Upload Custom Image
                <input type="file" accept="image/*" onChange={handleFileUpload} className="hidden" />
              </label>
              {thumbnailUrl && (
                <button
                  type="button"
                  onClick={() => setThumbnailUrl('')}
                  className="text-xs text-red-400 hover:underline px-2"
                >
                  Clear
                </button>
              )}
            </div>

            <input
              type="text"
              value={thumbnailUrl}
              onChange={(e) => setThumbnailUrl(e.target.value)}
              placeholder="Or paste direct image URL..."
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-1.5 text-xs text-white focus:outline-none focus:border-red-500"
            />
          </div>

          {/* Video Title */}
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Video Title</label>
            <textarea
              rows={2}
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Video title"
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-red-500 resize-none font-medium"
            />
          </div>

          {/* Duration text */}
          <div>
            <label className="block text-xs font-medium text-zinc-400 mb-1">Duration Text</label>
            <input
              type="text"
              value={durationText}
              onChange={(e) => setDurationText(e.target.value)}
              placeholder="e.g. First 12 hours, 41 minutes"
              className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-red-500"
            />
          </div>

          {/* 4 Stats Grid: Rev, Views, Likes, Comments */}
          <div className="grid grid-cols-2 gap-2.5">
            <div>
              <label className="block text-xs font-medium text-zinc-400 mb-1">
                Revenue ({currencySymbol || '$'})
              </label>
              <input
                type="text"
                value={revenue}
                onChange={(e) => setRevenue(e.target.value)}
                placeholder="e.g. 95 or 1,240"
                className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-2.5 py-1.5 text-xs text-white font-mono"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-zinc-400 mb-1">Views</label>
              <input
                type="text"
                value={views}
                onChange={(e) => setViews(e.target.value)}
                placeholder="e.g. 89 or 542.8K"
                className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-2.5 py-1.5 text-xs text-white font-mono"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-zinc-400 mb-1">Likes</label>
              <input
                type="text"
                value={likes}
                onChange={(e) => setLikes(e.target.value)}
                placeholder="e.g. 57 or 48.2K"
                className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-2.5 py-1.5 text-xs text-white font-mono"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-zinc-400 mb-1">Comments</label>
              <input
                type="text"
                value={comments}
                onChange={(e) => setComments(e.target.value)}
                placeholder="e.g. 95 or 3,840"
                className="w-full bg-zinc-800 border border-zinc-700 rounded-lg px-2.5 py-1.5 text-xs text-white font-mono"
              />
            </div>
          </div>

          {/* Ranking Section */}
          <div className="p-3 bg-zinc-800/60 rounded-xl border border-zinc-700 space-y-2.5">
            <div className="text-xs font-bold text-zinc-300">Performance Breakdown Ranking</div>

            <div className="grid grid-cols-2 gap-2">
              <div>
                <label className="block text-[11px] text-zinc-400 mb-0.5">Ranking by views</label>
                <input
                  type="text"
                  value={rankingByViews}
                  onChange={(e) => setRankingByViews(e.target.value)}
                  placeholder="e.g. 1 of 10 or 6 of 10"
                  className="w-full bg-zinc-900 border border-zinc-700 rounded px-2 py-1 text-xs text-blue-400 font-bold"
                />
              </div>

              <div>
                <label className="block text-[11px] text-zinc-400 mb-0.5">Avg % viewed</label>
                <input
                  type="text"
                  value={avgPercentageViewed}
                  onChange={(e) => setAvgPercentageViewed(e.target.value)}
                  placeholder="e.g. 62.2%"
                  className="w-full bg-zinc-900 border border-zinc-700 rounded px-2 py-1 text-xs font-bold"
                />
              </div>
            </div>

            <div className="grid grid-cols-2 gap-2 pt-1 text-xs">
              <div>
                <label className="block text-[11px] text-zinc-400 mb-0.5">Avg % Trend</label>
                <select
                  value={avgPctStatus}
                  onChange={(e) => setAvgPctStatus(e.target.value as ArrowType)}
                  className="w-full bg-zinc-900 border border-zinc-700 rounded px-2 py-1 text-xs cursor-pointer"
                >
                  <option value="down">↓ Down (Red)</option>
                  <option value="up">✓ Up (Green)</option>
                  <option value="neutral">↓ Neutral (Grey)</option>
                </select>
              </div>

              <div>
                <label className="block text-[11px] text-zinc-400 mb-0.5">Views Trend</label>
                <select
                  value={viewsStatus}
                  onChange={(e) => setViewsStatus(e.target.value as ArrowType)}
                  className="w-full bg-zinc-900 border border-zinc-700 rounded px-2 py-1 text-xs cursor-pointer"
                >
                  <option value="up">✓ Up (Green)</option>
                  <option value="down">↓ Down (Red)</option>
                  <option value="neutral">↓ Neutral (Grey)</option>
                </select>
              </div>
            </div>
          </div>
        </div>

        {/* Buttons */}
        <div className="flex gap-2 pt-3 border-t border-zinc-800">
          <button
            onClick={onClose}
            className="flex-1 py-2.5 rounded-xl border border-zinc-700 text-xs font-semibold hover:bg-zinc-800 cursor-pointer"
          >
            Cancel
          </button>
          <button
            onClick={() => {
              onSave({
                ...video,
                title: title.trim() || 'Latest Video',
                thumbnailUrl,
                durationText,
                views,
                likes,
                comments,
                revenue,
                rankingByViews,
                avgPercentageViewed,
                viewsStatus,
                avgPctStatus,
                likesStatus,
              });
              onClose();
            }}
            className="flex-1 py-2.5 rounded-xl bg-red-600 hover:bg-red-700 text-white text-xs font-bold cursor-pointer shadow-md"
          >
            Save Changes
          </button>
        </div>
      </div>
    </div>
  );
};
