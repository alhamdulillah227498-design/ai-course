import React, { useState } from 'react';
import { VideoContent, AppTheme } from '../types';
import { X, Upload, Image, DollarSign, Globe, Lock, Eye, Sparkles, Check } from 'lucide-react';

interface UploadVideoModalProps {
  isOpen: boolean;
  theme: AppTheme;
  onClose: () => void;
  onUpload: (newVideo: VideoContent) => void;
}

export const UploadVideoModal: React.FC<UploadVideoModalProps> = ({
  isOpen,
  theme,
  onClose,
  onUpload,
}) => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [visibility, setVisibility] = useState<'Public' | 'Unlisted' | 'Private'>('Public');
  const [monetization, setMonetization] = useState<'On' | 'Off'>('On');
  const [thumbnailUrl, setThumbnailUrl] = useState(
    'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop&q=80'
  );
  const [isProcessing, setIsProcessing] = useState(false);

  if (!isOpen) return null;

  const isDark = theme === 'dark';

  const sampleThumbnails = [
    'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop&q=80',
    'https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=800&auto=format&fit=crop&q=80',
    'https://images.unsplash.com/photo-1511512578047-dfb367046420?w=800&auto=format&fit=crop&q=80',
    'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=800&auto=format&fit=crop&q=80',
    'https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=800&auto=format&fit=crop&q=80',
  ];

  const handleCustomImageUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        if (typeof reader.result === 'string') {
          setThumbnailUrl(reader.result);
        }
      };
      reader.readAsDataURL(file);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) return;

    setIsProcessing(true);

    setTimeout(() => {
      const newVideo: VideoContent = {
        id: `vid-${Date.now()}`,
        title: title.trim(),
        thumbnailUrl: thumbnailUrl,
        durationText: 'Just now',
        publishedTime: 'Just now',
        revenue: monetization === 'On' ? '12.50' : '0.00',
        views: '1',
        likes: '1',
        comments: '0',
        rankingByViews: '1 of 10',
        rankingTotal: '10',
        viewsStatus: 'up',
        ctr: '14.2%',
        ctrStatus: 'up',
        avgViewDuration: '0:45',
        avgViewDurationStatus: 'up',
        avgPercentageViewed: '88.0%',
        avgPctStatus: 'up',
        likesStatus: 'up',
        visibility: visibility,
        monetization: monetization,
      };

      onUpload(newVideo);
      setIsProcessing(false);
      setTitle('');
      setDescription('');
      onClose();
    }, 600);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/75 backdrop-blur-xs animate-in fade-in">
      <div
        className={`w-full max-w-lg rounded-2xl shadow-2xl overflow-hidden border ${
          isDark
            ? 'bg-[#1e1e1e] border-[#333333] text-white'
            : 'bg-white border-[#e5e5e5] text-zinc-900'
        }`}
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-zinc-200 dark:border-zinc-800">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-full bg-red-600/10 text-red-600 flex items-center justify-center">
              <Upload size={18} />
            </div>
            <div>
              <h2 className="text-base font-bold">Upload Video</h2>
              <p className="text-xs text-zinc-500 dark:text-zinc-400">Publish new content to your YouTube channel</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-full hover:bg-zinc-200 dark:hover:bg-zinc-800 transition-colors"
          >
            <X size={18} />
          </button>
        </div>

        {/* Form Body */}
        <form onSubmit={handleSubmit} className="p-5 space-y-4 max-h-[75vh] overflow-y-auto">
          {/* Thumbnail preview & Selector */}
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 dark:text-zinc-400 mb-1.5">
              Video Thumbnail
            </label>
            <div className="flex gap-3 items-start">
              <div className="w-36 h-20 rounded-lg overflow-hidden bg-zinc-800 flex-shrink-0 border border-zinc-300 dark:border-zinc-700 relative">
                <img
                  src={thumbnailUrl}
                  alt="Thumbnail Preview"
                  className="w-full h-full object-cover"
                />
              </div>

              <div className="flex-1 space-y-2">
                <label className="flex items-center gap-2 px-3 py-1.5 bg-zinc-100 dark:bg-zinc-800 hover:bg-zinc-200 dark:hover:bg-zinc-700 rounded-lg text-xs font-medium cursor-pointer border border-zinc-300 dark:border-zinc-700 transition-colors w-fit">
                  <Image size={14} />
                  <span>Upload custom image</span>
                  <input
                    type="file"
                    accept="image/*"
                    onChange={handleCustomImageUpload}
                    className="hidden"
                  />
                </label>
                <div className="flex items-center gap-1.5 overflow-x-auto py-1">
                  {sampleThumbnails.map((thumb, idx) => (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => setThumbnailUrl(thumb)}
                      className={`w-10 h-7 rounded overflow-hidden flex-shrink-0 border ${
                        thumbnailUrl === thumb ? 'ring-2 ring-red-600' : 'opacity-70 hover:opacity-100'
                      }`}
                    >
                      <img src={thumb} alt="" className="w-full h-full object-cover" />
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* Title */}
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 dark:text-zinc-400 mb-1">
              Title (required)
            </label>
            <input
              type="text"
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g., How I Built a Million Dollar App in 30 Days"
              className={`w-full px-3.5 py-2.5 rounded-lg text-sm border focus:outline-none focus:ring-2 focus:ring-red-600 ${
                isDark
                  ? 'bg-zinc-900 border-zinc-700 text-white placeholder-zinc-500'
                  : 'bg-zinc-50 border-zinc-300 text-zinc-900 placeholder-zinc-400'
              }`}
            />
          </div>

          {/* Description */}
          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 dark:text-zinc-400 mb-1">
              Description
            </label>
            <textarea
              rows={2}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Tell viewers about your video..."
              className={`w-full px-3.5 py-2 rounded-lg text-sm border focus:outline-none focus:ring-2 focus:ring-red-600 ${
                isDark
                  ? 'bg-zinc-900 border-zinc-700 text-white placeholder-zinc-500'
                  : 'bg-zinc-50 border-zinc-300 text-zinc-900 placeholder-zinc-400'
              }`}
            />
          </div>

          {/* Visibility & Monetization Grid */}
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 dark:text-zinc-400 mb-1">
                Visibility
              </label>
              <select
                value={visibility}
                onChange={(e) => setVisibility(e.target.value as any)}
                className={`w-full px-3 py-2 rounded-lg text-sm border focus:outline-none focus:ring-2 focus:ring-red-600 ${
                  isDark
                    ? 'bg-zinc-900 border-zinc-700 text-white'
                    : 'bg-zinc-50 border-zinc-300 text-zinc-900'
                }`}
              >
                <option value="Public">Public (Everyone)</option>
                <option value="Unlisted">Unlisted (Link only)</option>
                <option value="Private">Private (Only you)</option>
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-500 dark:text-zinc-400 mb-1">
                Monetization
              </label>
              <select
                value={monetization}
                onChange={(e) => setMonetization(e.target.value as any)}
                className={`w-full px-3 py-2 rounded-lg text-sm border focus:outline-none focus:ring-2 focus:ring-red-600 ${
                  isDark
                    ? 'bg-zinc-900 border-zinc-700 text-white'
                    : 'bg-zinc-50 border-zinc-300 text-zinc-900'
                }`}
              >
                <option value="On">Monetized ($ On)</option>
                <option value="Off">Off ($ Disabled)</option>
              </select>
            </div>
          </div>

          {/* Submit Buttons */}
          <div className="flex items-center justify-end gap-3 pt-3 border-t border-zinc-200 dark:border-zinc-800">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-sm font-medium text-zinc-600 dark:text-zinc-400 hover:text-zinc-900 dark:hover:text-white"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isProcessing || !title.trim()}
              className="flex items-center gap-2 px-5 py-2 rounded-full bg-red-600 hover:bg-red-700 text-white text-sm font-semibold transition-all disabled:opacity-50 disabled:cursor-not-allowed shadow-md cursor-pointer"
            >
              {isProcessing ? (
                <>
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  <span>Processing...</span>
                </>
              ) : (
                <>
                  <Check size={16} />
                  <span>Publish Video</span>
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
