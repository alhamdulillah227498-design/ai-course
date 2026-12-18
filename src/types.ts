export type ArrowType = 'up' | 'down' | 'neutral';

export interface ChannelStat {
  id: string;
  label: string;
  value: string;
  arrow: ArrowType;
  changeText?: string;
  isPositive?: boolean;
  history?: number[]; // for mini sparkline chart
}

export interface VideoContent {
  id: string;
  title: string;
  thumbnailUrl: string;
  durationText: string;
  videoLength?: string;
  publishedTime: string;
  revenue: string;
  views: string;
  likes: string;
  comments: string;
  rankingByViews: string;
  rankingTotal: string;
  viewsStatus: ArrowType;
  ctr: string;
  ctrStatus: ArrowType;
  avgViewDuration: string;
  avgViewDurationStatus: ArrowType;
  avgPercentageViewed: string;
  avgPctStatus: ArrowType;
  likesStatus: ArrowType;
  visibility: 'Public' | 'Unlisted' | 'Private' | 'Scheduled';
  monetization: 'On' | 'Off' | 'Limited';
  isShort?: boolean;
  isVertical?: boolean;
  isLive?: boolean;
  collaborators?: string;
  noUnrespondedComments?: boolean;
  unrespondedText?: string;
}

export interface ShortContent {
  id: string;
  title: string;
  thumbnailUrl: string;
  duration?: string;
  views: string;
  likes: string;
  comments?: string;
  hasRemixLink?: boolean;
  visibility?: 'Public' | 'Unlisted' | 'Private';
  publishedTime?: string;
  collaborators?: string;
}

export interface LiveContent {
  id: string;
  title: string;
  thumbnailUrl: string;
  duration: string;
  views: string;
  likes: string;
  comments?: string;
  isLive?: boolean;
  visibility: 'Public' | 'Unlisted' | 'Private';
  publishedTime?: string;
}

export interface CollabContent {
  id: string;
  title: string;
  thumbnailUrl: string;
  duration: string;
  collaborators: string;
  views: string;
  likes: string;
  comments?: string;
  visibility?: 'Public' | 'Unlisted' | 'Private';
  publishedTime?: string;
}

export interface PlaylistContent {
  id: string;
  title: string;
  thumbnailUrl: string;
  videoCount: number;
  views: string;
  updatedTime?: string;
  visibility?: 'Public' | 'Unlisted' | 'Private';
}

export interface ChannelProfile {
  name: string;
  handle: string;
  subscribers: string;
  subscribersSubtext: string;
  logoUrl: string;
  logoColor: string;
  bannerUrl?: string;
  verified: boolean;
  notificationCount: number;
}

export interface CommentItem {
  id: string;
  authorName: string;
  authorHandle?: string;
  authorAvatar: string;
  timeAgo: string;
  text: string;
  likesCount: string;
  isHearted: boolean;
  isPinned: boolean;
  videoTitle: string;
  videoThumbnail?: string;
  isVideoVertical?: boolean;
  isPost?: boolean;
  hasRedPlayBadge?: boolean;
  hasTranslate?: boolean;
  smartReplies?: string[];
  replyCount?: number;
}

export interface CommunitySpotlightMember {
  id: string;
  name: string;
  handle: string;
  avatarUrl: string;
  commentCount: number;
  hasRedPlayBadge?: boolean;
}

export interface StudioPreset {
  id: string;
  name: string;
  description: string;
  icon: string;
  channel: ChannelProfile;
  stats: ChannelStat[];
  latestVideo: VideoContent;
  recentVideos: VideoContent[];
}

export type StudioTab = 'dashboard' | 'content' | 'analytics' | 'comments' | 'earn';

export type AppTheme = 'light' | 'dark' | 'system';
export type DeviceFrameStyle = 'iphone16' | 'android' | 'borderless' | 'full';

export interface StudioState {
  channel: ChannelProfile;
  stats: ChannelStat[];
  latestVideo: VideoContent;
  recentVideos: VideoContent[];
  comments: CommentItem[];
  currencySymbol: string;
  timeRange: string;
  theme: AppTheme;
  deviceFrame: DeviceFrameStyle;
  activeTab: StudioTab;
  batteryLevel: number;
  currentTime: string;
  showWatermark: boolean;
}
