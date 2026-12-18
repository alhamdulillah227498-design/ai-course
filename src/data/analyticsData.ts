export interface AnalyticsChartPoint {
  date: string;
  dayLabel: string;
  value: number;
  typicalMin: number;
  typicalMax: number;
  publishedVideo?: string;
  publishedVideoThumbnail?: string;
}

export interface RealtimeVideoItem {
  id: string;
  title: string;
  thumbnailUrl: string;
  views48h: number;
  views48hFormatted: string;
  percentage: number;
  duration?: string;
}

export interface RetentionMoment {
  timestamp: string;
  seconds: number;
  percentage: number;
  type: 'intro' | 'continuous' | 'spike' | 'dip';
  note: string;
}

export interface RelatedChannel {
  name: string;
  handle: string;
  avatarUrl: string;
  subscribers: string;
}

export interface RelatedVideo {
  title: string;
  channelName: string;
  views: string;
  publishedTime: string;
  thumbnailUrl: string;
  duration: string;
}

export interface DemographicsData {
  gender: { label: string; percentage: number }[];
  age: { range: string; percentage: number; isTop?: boolean }[];
  geography: { country: string; percentage: number; flag: string }[];
  subtitles: { language: string; percentage: number }[];
  watchTimeSubscribers: { label: string; percentage: number }[];
}

export interface RevenueBreakdownData {
  rpm: string;
  cpm: string;
  monthlyRevenue: { month: string; amount: number; formatted: string }[];
  revenueSources: { source: string; percentage: number; amount: string }[];
  topEarningVideos: {
    id: string;
    title: string;
    thumbnailUrl: string;
    revenue: string;
    views: string;
  }[];
  adTypes: { type: string; percentage: number }[];
}

export const TIME_RANGE_OPTIONS = [
  'Last 7 days',
  'Last 28 days',
  'Last 90 days',
  'Last 365 days',
  'Lifetime',
] as const;

export type TimeRangeType = (typeof TIME_RANGE_OPTIONS)[number];

// Views Chart Points for 28 days (with video publish flags!)
export const VIEWS_CHART_28D: AnalyticsChartPoint[] = [
  { date: 'Aug 4', dayLabel: 'Sun, Aug 4', value: 42, typicalMin: 30, typicalMax: 65 },
  { date: 'Aug 6', dayLabel: 'Tue, Aug 6', value: 48, typicalMin: 32, typicalMax: 70 },
  { date: 'Aug 8', dayLabel: 'Thu, Aug 8', value: 55, typicalMin: 35, typicalMax: 75 },
  { date: 'Aug 10', dayLabel: 'Sat, Aug 10', value: 62, typicalMin: 38, typicalMax: 80 },
  {
    date: 'Aug 12',
    dayLabel: 'Mon, Aug 12',
    value: 145,
    typicalMin: 40,
    typicalMax: 85,
    publishedVideo: 'I Created a Bollywood Action Scen...',
    publishedVideoThumbnail: 'https://images.unsplash.com/photo-1485846234645-a62644f84728?w=200&auto=format&fit=crop&q=80',
  },
  { date: 'Aug 14', dayLabel: 'Wed, Aug 14', value: 110, typicalMin: 42, typicalMax: 85 },
  { date: 'Aug 16', dayLabel: 'Fri, Aug 16', value: 85, typicalMin: 40, typicalMax: 80 },
  { date: 'Aug 18', dayLabel: 'Sun, Aug 18', value: 72, typicalMin: 38, typicalMax: 75 },
  {
    date: 'Aug 20',
    dayLabel: 'Tue, Aug 20',
    value: 160,
    typicalMin: 40,
    typicalMax: 82,
    publishedVideo: 'Create Action Scene with Own Face...',
    publishedVideoThumbnail: 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=200&auto=format&fit=crop&q=80',
  },
  { date: 'Aug 22', dayLabel: 'Thu, Aug 22', value: 125, typicalMin: 42, typicalMax: 85 },
  {
    date: 'Aug 24',
    dayLabel: 'Sat, Aug 24',
    value: 230,
    typicalMin: 45,
    typicalMax: 90,
    publishedVideo: 'Get Gemini Ai Plus 12 Months With...',
    publishedVideoThumbnail: 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=200&auto=format&fit=crop&q=80',
  },
  { date: 'Aug 26', dayLabel: 'Mon, Aug 26', value: 195, typicalMin: 45, typicalMax: 90 },
  { date: 'Aug 28', dayLabel: 'Wed, Aug 28', value: 160, typicalMin: 40, typicalMax: 85 },
  { date: 'Aug 30', dayLabel: 'Fri, Aug 30', value: 140, typicalMin: 38, typicalMax: 80 },
  { date: 'Aug 31', dayLabel: 'Sat, Aug 31', value: 155, typicalMin: 40, typicalMax: 82 },
];

export const WATCH_TIME_CHART_28D: AnalyticsChartPoint[] = [
  { date: 'Aug 4', dayLabel: 'Sun, Aug 4', value: 0.8, typicalMin: 0.5, typicalMax: 1.2 },
  { date: 'Aug 8', dayLabel: 'Thu, Aug 8', value: 1.1, typicalMin: 0.6, typicalMax: 1.4 },
  { date: 'Aug 12', dayLabel: 'Mon, Aug 12', value: 3.2, typicalMin: 0.8, typicalMax: 1.8 },
  { date: 'Aug 16', dayLabel: 'Fri, Aug 16', value: 1.8, typicalMin: 0.7, typicalMax: 1.5 },
  { date: 'Aug 20', dayLabel: 'Tue, Aug 20', value: 2.9, typicalMin: 0.8, typicalMax: 1.6 },
  { date: 'Aug 24', dayLabel: 'Sat, Aug 24', value: 4.8, typicalMin: 0.9, typicalMax: 1.9 },
  { date: 'Aug 28', dayLabel: 'Wed, Aug 28', value: 3.1, typicalMin: 0.8, typicalMax: 1.7 },
  { date: 'Aug 31', dayLabel: 'Sat, Aug 31', value: 2.9, typicalMin: 0.8, typicalMax: 1.6 },
];

export const SUBSCRIBERS_CHART_28D: AnalyticsChartPoint[] = [
  { date: 'Aug 4', dayLabel: 'Sun, Aug 4', value: -1, typicalMin: -2, typicalMax: 3 },
  { date: 'Aug 8', dayLabel: 'Thu, Aug 8', value: 0, typicalMin: -1, typicalMax: 4 },
  { date: 'Aug 12', dayLabel: 'Mon, Aug 12', value: 4, typicalMin: 0, typicalMax: 5 },
  { date: 'Aug 16', dayLabel: 'Fri, Aug 16', value: -2, typicalMin: -2, typicalMax: 3 },
  { date: 'Aug 20', dayLabel: 'Tue, Aug 20', value: 3, typicalMin: -1, typicalMax: 4 },
  { date: 'Aug 24', dayLabel: 'Sat, Aug 24', value: 8, typicalMin: 0, typicalMax: 6 },
  { date: 'Aug 28', dayLabel: 'Wed, Aug 28', value: 2, typicalMin: -1, typicalMax: 4 },
  { date: 'Aug 31', dayLabel: 'Sat, Aug 31', value: -1, typicalMin: -2, typicalMax: 3 },
];

export const REVENUE_CHART_28D: AnalyticsChartPoint[] = [
  { date: 'Aug 4', dayLabel: 'Sun, Aug 4', value: 0.02, typicalMin: 0.01, typicalMax: 0.05 },
  { date: 'Aug 8', dayLabel: 'Thu, Aug 8', value: 0.03, typicalMin: 0.02, typicalMax: 0.06 },
  { date: 'Aug 12', dayLabel: 'Mon, Aug 12', value: 0.12, typicalMin: 0.03, typicalMax: 0.08 },
  { date: 'Aug 16', dayLabel: 'Fri, Aug 16', value: 0.06, typicalMin: 0.02, typicalMax: 0.07 },
  { date: 'Aug 20', dayLabel: 'Tue, Aug 20', value: 0.09, typicalMin: 0.03, typicalMax: 0.09 },
  { date: 'Aug 24', dayLabel: 'Sat, Aug 24', value: 0.28, typicalMin: 0.04, typicalMax: 0.11 },
  { date: 'Aug 28', dayLabel: 'Wed, Aug 28', value: 0.14, typicalMin: 0.03, typicalMax: 0.09 },
  { date: 'Aug 31', dayLabel: 'Sat, Aug 31', value: 0.10, typicalMin: 0.02, typicalMax: 0.08 },
];

export const RETENTION_POINTS: RetentionMoment[] = [
  { timestamp: '0:00', seconds: 0, percentage: 100, type: 'intro', note: 'Video start' },
  { timestamp: '0:30', seconds: 30, percentage: 68, type: 'intro', note: '68% of viewers still watching (Above typical)' },
  { timestamp: '1:00', seconds: 60, percentage: 60, type: 'continuous', note: 'Consistent engagement' },
  { timestamp: '1:55', seconds: 115, percentage: 54, type: 'continuous', note: 'Core explanation' },
  { timestamp: '2:40', seconds: 160, percentage: 64, type: 'spike', note: 'Spike: 10% re-watched the prompt setup!' },
  { timestamp: '3:30', seconds: 210, percentage: 48, type: 'dip', note: 'Dip: brief transition skip' },
  { timestamp: '4:50', seconds: 290, percentage: 42, type: 'continuous', note: 'Final demo output' },
  { timestamp: '6:00', seconds: 360, percentage: 38, type: 'continuous', note: 'End screen recommendations' },
];

export const REALTIME_TOP_VIDEOS: RealtimeVideoItem[] = [
  {
    id: 'rt-1',
    title: 'Get Gemini Ai Plus 12 Months With...',
    thumbnailUrl: 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=200&auto=format&fit=crop&q=80',
    views48h: 248,
    views48hFormatted: '248',
    percentage: 85,
    duration: '6:59',
  },
  {
    id: 'rt-2',
    title: 'I Created a Bollywood Action Scen...',
    thumbnailUrl: 'https://images.unsplash.com/photo-1485846234645-a62644f84728?w=200&auto=format&fit=crop&q=80',
    views48h: 142,
    views48hFormatted: '142',
    percentage: 55,
    duration: '8:12',
  },
  {
    id: 'rt-3',
    title: 'Create Action Scene with Own Face...',
    thumbnailUrl: 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=200&auto=format&fit=crop&q=80',
    views48h: 68,
    views48hFormatted: '68',
    percentage: 28,
    duration: '0:35',
  },
  {
    id: 'rt-4',
    title: 'How to monetize YouTube channel 2026',
    thumbnailUrl: 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=200&auto=format&fit=crop&q=80',
    views48h: 24,
    views48hFormatted: '24',
    percentage: 12,
    duration: '11:40',
  },
];

export const DEMOGRAPHICS_DATA: DemographicsData = {
  gender: [
    { label: 'Male', percentage: 76.4 },
    { label: 'Female', percentage: 22.8 },
    { label: 'User-specified', percentage: 0.8 },
  ],
  age: [
    { range: '13–17 years', percentage: 4.2 },
    { range: '18–24 years', percentage: 38.6, isTop: true },
    { range: '25–34 years', percentage: 41.5, isTop: true },
    { range: '35–44 years', percentage: 11.2 },
    { range: '45–54 years', percentage: 3.4 },
    { range: '55–64 years', percentage: 0.8 },
    { range: '65+ years', percentage: 0.3 },
  ],
  geography: [
    { country: 'India', percentage: 54.8, flag: '🇮🇳' },
    { country: 'United States', percentage: 16.4, flag: '🇺🇸' },
    { country: 'Pakistan', percentage: 8.2, flag: '🇵🇰' },
    { country: 'United Kingdom', percentage: 5.1, flag: '🇬🇧' },
    { country: 'Bangladesh', percentage: 4.6, flag: '🇧🇩' },
    { country: 'Indonesia', percentage: 3.2, flag: '🇮🇩' },
  ],
  subtitles: [
    { language: 'English', percentage: 56.4 },
    { language: 'Hindi', percentage: 36.2 },
    { language: 'Spanish', percentage: 4.1 },
    { language: 'No subtitles', percentage: 3.3 },
  ],
  watchTimeSubscribers: [
    { label: 'Not subscribed', percentage: 84.6 },
    { label: 'Subscribed', percentage: 15.4 },
  ],
};

export const REVENUE_DATA: RevenueBreakdownData = {
  rpm: '$1.84',
  cpm: '$4.12',
  monthlyRevenue: [
    { month: 'Aug 2026', amount: 0.84, formatted: '$0.84' },
    { month: 'Jul 2026', amount: 1.45, formatted: '$1.45' },
    { month: 'Jun 2026', amount: 2.10, formatted: '$2.10' },
    { month: 'May 2026', amount: 1.95, formatted: '$1.95' },
    { month: 'Apr 2026', amount: 1.20, formatted: '$1.20' },
    { month: 'Mar 2026', amount: 0.90, formatted: '$0.90' },
  ],
  revenueSources: [
    { source: 'Watch page ads', percentage: 76.5, amount: '$0.64' },
    { source: 'Shorts Feed ads', percentage: 14.2, amount: '$0.12' },
    { source: 'Channel Memberships', percentage: 5.8, amount: '$0.05' },
    { source: 'Super Thanks & Chats', percentage: 3.5, amount: '$0.03' },
  ],
  topEarningVideos: [
    {
      id: 'v-gemini',
      title: 'Get Gemini Ai Plus 12 Months With...',
      thumbnailUrl: 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=200&auto=format&fit=crop&q=80',
      revenue: '$0.45',
      views: '65',
    },
    {
      id: 'v-bollywood',
      title: 'I Created a Bollywood Action Scen...',
      thumbnailUrl: 'https://images.unsplash.com/photo-1485846234645-a62644f84728?w=200&auto=format&fit=crop&q=80',
      revenue: '$0.27',
      views: '57',
    },
    {
      id: 'v-action-short',
      title: 'Create Action Scene with Own Face...',
      thumbnailUrl: 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=200&auto=format&fit=crop&q=80',
      revenue: '$0.12',
      views: '13',
    },
  ],
  adTypes: [
    { type: 'Skippable video ads (auction)', percentage: 62.4 },
    { type: 'Non-skippable video ads', percentage: 24.8 },
    { type: 'Bumper ads', percentage: 8.5 },
    { type: 'Display ads', percentage: 4.3 },
  ],
};

export const RELATED_CHANNELS: RelatedChannel[] = [
  {
    name: 'Technical Guruji',
    handle: '@technicalguruji',
    avatarUrl: 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100&auto=format&fit=crop&q=80',
    subscribers: '23.4M',
  },
  {
    name: 'Manoj Dey',
    handle: '@manojdey',
    avatarUrl: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&auto=format&fit=crop&q=80',
    subscribers: '5.8M',
  },
  {
    name: 'Tech Burner',
    handle: '@techburner',
    avatarUrl: 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100&auto=format&fit=crop&q=80',
    subscribers: '11.2M',
  },
  {
    name: 'Fireship',
    handle: '@fireship',
    avatarUrl: 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=100&auto=format&fit=crop&q=80',
    subscribers: '3.1M',
  },
];

export const RELATED_VIDEOS: RelatedVideo[] = [
  {
    title: 'How to use Google Gemini AI Pro 1.5 for Free in 2026',
    channelName: 'AI Explorer',
    views: '184K',
    publishedTime: '4 days ago',
    thumbnailUrl: 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=200&auto=format&fit=crop&q=80',
    duration: '14:20',
  },
  {
    title: 'Top 5 AI Face Swap & Action Scene Generators Tested',
    channelName: 'VFX Master Hindi',
    views: '92K',
    publishedTime: '1 week ago',
    thumbnailUrl: 'https://images.unsplash.com/photo-1485846234645-a62644f84728?w=200&auto=format&fit=crop&q=80',
    duration: '9:45',
  },
  {
    title: 'YouTube Algorithm Secret: Get 100K Views in 30 Days',
    channelName: 'Creator Insider Hub',
    views: '320K',
    publishedTime: '2 weeks ago',
    thumbnailUrl: 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=200&auto=format&fit=crop&q=80',
    duration: '18:10',
  },
];

export const VIEWER_HEATMAP_GRID = [
  // 7 days (Sun to Sat), each with 24 hours intensity (0 = empty, 1 = low, 2 = medium, 3 = high)
  // 12am, 3am, 6am, 9am, 12pm, 3pm, 6pm, 9pm, 11pm
  { day: 'Sun', hours: [0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 3, 3, 3, 3, 2, 2, 3, 3, 3, 3, 2, 1, 1, 0] },
  { day: 'Mon', hours: [0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1, 0, 0] },
  { day: 'Tue', hours: [0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1, 0, 0] },
  { day: 'Wed', hours: [0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1, 0, 0] },
  { day: 'Thu', hours: [0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1, 0, 0] },
  { day: 'Fri', hours: [0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 2, 1, 0] },
  { day: 'Sat', hours: [0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 2, 1, 0] },
];
