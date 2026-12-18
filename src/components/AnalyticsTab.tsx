import React, { useState } from 'react';
import { ChannelStat, VideoContent, AppTheme, ChannelProfile } from '../types';
import { YTStudioIndicator } from './YTStudioIndicator';
import {
  VIEWS_CHART_28D,
  WATCH_TIME_CHART_28D,
  SUBSCRIBERS_CHART_28D,
  REVENUE_CHART_28D,
  RETENTION_POINTS,
  REALTIME_TOP_VIDEOS,
  DEMOGRAPHICS_DATA,
  REVENUE_DATA,
  RELATED_CHANNELS,
  RELATED_VIDEOS,
  VIEWER_HEATMAP_GRID,
  TIME_RANGE_OPTIONS,
  TimeRangeType,
  AnalyticsChartPoint,
} from '../data/analyticsData';
import {
  TrendingUp,
  Activity,
  ChevronRight,
  ChevronDown,
  Info,
  Play,
  Flame,
  Globe,
  Users,
  Clock,
  DollarSign,
  Search,
  Sparkles,
  BarChart2,
  Calendar,
  Layers,
  ArrowUpRight,
  ShieldCheck,
  CheckCircle2,
  Tv,
  Film,
  Radio,
  FileText,
} from 'lucide-react';

interface AnalyticsTabProps {
  stats: ChannelStat[];
  videos: VideoContent[];
  latestVideo: VideoContent;
  theme: AppTheme;
  currencySymbol: string;
  channel?: ChannelProfile;
  onOpenLiveSubscribers?: () => void;
  onEditStat?: (index: number) => void;
}

export type AnalyticsSubTab = 'Overview' | 'Content' | 'Audience' | 'Revenue' | 'Research';

export const AnalyticsTab: React.FC<AnalyticsTabProps> = ({
  stats,
  videos,
  latestVideo,
  theme,
  currencySymbol,
  channel,
  onOpenLiveSubscribers,
  onEditStat,
}) => {
  const isDark = theme === 'dark';

  // Active Sub-Tab: Overview | Content | Audience | Revenue | Research
  const [activeSubTab, setActiveSubTab] = useState<AnalyticsSubTab>('Overview');

  // Time Range Selector
  const [selectedTimeRange, setSelectedTimeRange] = useState<TimeRangeType>('Last 28 days');
  const [isTimeRangeModalOpen, setIsTimeRangeModalOpen] = useState(false);

  // Overview Active Metric Card Carousel Index (0: Views, 1: Watch time, 2: Subs, 3: Revenue)
  const [activeOverviewMetric, setActiveOverviewMetric] = useState<number>(0);

  // Content Sub-Filter (All | Videos | Shorts | Live | Posts)
  const [contentFilter, setContentFilter] = useState<'All' | 'Videos' | 'Shorts' | 'Live' | 'Posts'>('All');
  const [activeRetentionTab, setActiveRetentionTab] = useState<'intro' | 'continuous' | 'spike' | 'dip'>('intro');

  // Interactive Chart Hover / Scrubbing State
  const [hoveredPoint, setHoveredPoint] = useState<AnalyticsChartPoint | null>(null);
  const [hoveredIndex, setHoveredIndex] = useState<number | null>(null);

  // Stats References
  const viewsStat = stats.find((s) => s.id === 'views') || stats[0] || { label: 'Views', value: '1.3K', arrow: 'down' };
  const watchTimeStat = stats.find((s) => s.id === 'watch-time') || stats[1] || { label: 'Watch time (hours)', value: '24.9', arrow: 'neutral' };
  const subsStat = stats.find((s) => s.id === 'subs') || stats[2] || { label: 'Subscribers', value: '-21', arrow: 'neutral' };
  const revStat = stats.find((s) => s.id === 'revenue') || stats[3] || { label: 'Estimated revenue', value: '$0.84', arrow: 'neutral' };

  // Dynamic values depending on active metric
  const getMetricData = (index: number) => {
    switch (index) {
      case 0:
        return {
          title: 'Views',
          value: viewsStat.value,
          unit: 'views',
          changeText: viewsStat.changeText || '84% more than usual',
          status: viewsStat.arrow,
          chartData: VIEWS_CHART_28D,
          color: '#1a73e8',
          darkColor: '#3ea6ff',
          summaryTitle: 'Your channel got 1,348 views in the last 28 days',
        };
      case 1:
        return {
          title: 'Watch time (hours)',
          value: watchTimeStat.value,
          unit: 'hours',
          changeText: watchTimeStat.changeText || 'Typical: 15.0 - 30.0',
          status: watchTimeStat.arrow,
          chartData: WATCH_TIME_CHART_28D,
          color: '#1a73e8',
          darkColor: '#3ea6ff',
          summaryTitle: 'Your watch time is on track with typical performance',
        };
      case 2:
        return {
          title: 'Subscribers',
          value: subsStat.value,
          unit: '',
          changeText: subsStat.changeText || '12 fewer than usual',
          status: subsStat.arrow,
          chartData: SUBSCRIBERS_CHART_28D,
          color: '#1a73e8',
          darkColor: '#3ea6ff',
          summaryTitle: 'Subscribers count adjusted for inactive accounts',
        };
      case 3:
      default:
        return {
          title: 'Estimated revenue',
          value: revStat.value.startsWith('$') ? revStat.value : `${currencySymbol}${revStat.value}`,
          unit: '',
          changeText: revStat.changeText || '24% higher than previous 28 days',
          status: revStat.arrow,
          chartData: REVENUE_CHART_28D,
          color: '#00a152',
          darkColor: '#2ba640',
          summaryTitle: 'Estimated revenue based on monetized playbacks',
        };
    }
  };

  const currentMetric = getMetricData(activeOverviewMetric);

  // SVG Chart path calculation helper
  const renderSplinePath = (data: AnalyticsChartPoint[], width = 320, height = 120) => {
    if (!data || data.length === 0) return { line: '', area: '', typical: '' };

    const maxVal = Math.max(...data.map((d) => Math.max(d.value, d.typicalMax))) * 1.15 || 1;
    const minVal = Math.min(0, ...data.map((d) => Math.min(d.value, d.typicalMin)));
    const range = maxVal - minVal || 1;

    const points = data.map((d, i) => {
      const x = (i / (data.length - 1)) * width;
      const y = height - ((d.value - minVal) / range) * (height - 24) - 12;
      const typMinY = height - ((d.typicalMin - minVal) / range) * (height - 24) - 12;
      const typMaxY = height - ((d.typicalMax - minVal) / range) * (height - 24) - 12;
      return { x, y, typMinY, typMaxY, point: d };
    });

    // Spline curve through points
    let linePath = `M ${points[0].x} ${points[0].y}`;
    for (let i = 0; i < points.length - 1; i++) {
      const p0 = points[i];
      const p1 = points[i + 1];
      const cpX = (p0.x + p1.x) / 2;
      linePath += ` C ${cpX} ${p0.y}, ${cpX} ${p1.y}, ${p1.x} ${p1.y}`;
    }

    const areaPath = `${linePath} L ${width} ${height} L 0 ${height} Z`;

    // Typical band path
    let topBand = `M ${points[0].x} ${points[0].typMaxY}`;
    for (let i = 0; i < points.length - 1; i++) {
      const p0 = points[i];
      const p1 = points[i + 1];
      const cpX = (p0.x + p1.x) / 2;
      topBand += ` C ${cpX} ${p0.typMaxY}, ${cpX} ${p1.typMaxY}, ${p1.x} ${p1.typMaxY}`;
    }
    let bottomBand = `L ${points[points.length - 1].x} ${points[points.length - 1].typMinY}`;
    for (let i = points.length - 1; i > 0; i--) {
      const p0 = points[i];
      const p1 = points[i - 1];
      const cpX = (p0.x + p1.x) / 2;
      bottomBand += ` C ${cpX} ${p0.typMinY}, ${cpX} ${p1.typMinY}, ${p1.x} ${p1.typMinY}`;
    }
    const typicalPath = `${topBand} ${bottomBand} Z`;

    return { line: linePath, area: areaPath, typical: typicalPath, points };
  };

  const chartPaths = renderSplinePath(currentMetric.chartData);

  return (
    <div className="select-none space-y-3 pb-8">
      {/* 1. TOP SUB-NAVIGATION TABS (Exact YouTube Studio: Overview, Content, Audience, Revenue, Research) */}
      <div className="px-4 pt-1 flex items-center justify-between gap-2 border-b border-black/5 dark:border-white/5 pb-2">
        <div className="flex items-center gap-1.5 overflow-x-auto scrollbar-none py-1">
          {(['Overview', 'Content', 'Audience', 'Revenue', 'Research'] as const).map((tab) => {
            const isActive = activeSubTab === tab;
            return (
              <button
                key={tab}
                onClick={() => setActiveSubTab(tab)}
                className={`px-3.5 py-1.5 rounded-full text-[13px] font-semibold transition-all whitespace-nowrap cursor-pointer ${
                  isActive
                    ? isDark
                      ? 'bg-white text-[#0f0f0f] shadow-xs font-bold'
                      : 'bg-[#0f0f0f] text-white shadow-xs font-bold'
                    : isDark
                    ? 'bg-[#222222] text-zinc-300 hover:bg-[#2e2e2e]'
                    : 'bg-[#f2f2f2] text-[#282828] hover:bg-[#e8e8e8]'
                }`}
              >
                {tab}
              </button>
            );
          })}
        </div>
      </div>

      {/* 2. TIME RANGE CHIP BAR (Clickable to switch period) */}
      <div className="px-4 flex items-center justify-between">
        <button
          onClick={() => setIsTimeRangeModalOpen(true)}
          className={`flex items-center gap-1.5 px-3 py-1 rounded-full border text-[12px] font-medium transition-colors cursor-pointer ${
            isDark
              ? 'border-[#333333] bg-[#1a1a1a] text-zinc-200 hover:bg-[#252525]'
              : 'border-[#e0e0e0] bg-[#f9f9f9] text-[#0f0f0f] hover:bg-[#f0f0f0]'
          }`}
        >
          <Calendar size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
          <span>{selectedTimeRange}</span>
          <ChevronDown size={13} className="text-[#606060] dark:text-[#aaaaaa]" />
        </button>

        <span className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa]">
          {activeSubTab === 'Overview' && 'Channel performance'}
          {activeSubTab === 'Content' && 'How viewers watch'}
          {activeSubTab === 'Audience' && 'Who is watching'}
          {activeSubTab === 'Revenue' && 'Monetization metrics'}
          {activeSubTab === 'Research' && 'Discover creator trends'}
        </span>
      </div>

      {/* ========================================================================= */}
      {/* --------------------------- A. OVERVIEW TAB ----------------------------- */}
      {/* ========================================================================= */}
      {activeSubTab === 'Overview' && (
        <div className="px-4 space-y-3.5 animate-in fade-in duration-150">
          {/* 1. HERO SWIPEABLE ANALYTICS CAROUSEL (Views, Watch time, Subscribers, Revenue) */}
          <div
            className={`rounded-[16px] border p-4 transition-all relative overflow-hidden ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            {/* Metric Selector Pills (Views | Watch time | Subs | Revenue) */}
            <div className="flex items-center justify-between gap-1 pb-3 border-b border-black/5 dark:border-white/5 overflow-x-auto scrollbar-none">
              {[
                { label: 'Views', idx: 0, val: viewsStat.value },
                { label: 'Watch time', idx: 1, val: watchTimeStat.value },
                { label: 'Subscribers', idx: 2, val: subsStat.value },
                { label: 'Revenue', idx: 3, val: revStat.value },
              ].map((m) => {
                const isSelected = activeOverviewMetric === m.idx;
                return (
                  <button
                    key={m.idx}
                    onClick={() => {
                      setActiveOverviewMetric(m.idx);
                      setHoveredPoint(null);
                    }}
                    className={`flex-1 py-1 px-1.5 rounded-lg text-center cursor-pointer transition-all ${
                      isSelected
                        ? isDark
                          ? 'bg-[#2a2a2a] text-white'
                          : 'bg-zinc-100 text-[#0f0f0f]'
                        : 'opacity-65 hover:opacity-100'
                    }`}
                  >
                    <div className="text-[10.5px] truncate font-medium">{m.label}</div>
                    <div className="text-[12.5px] font-bold tracking-tight">{m.val}</div>
                  </button>
                );
              })}
            </div>

            {/* Metric Value & Performance Badge */}
            <div className="pt-3">
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa] font-medium flex items-center justify-between">
                <span>{selectedTimeRange}</span>
                <span className="text-[11px] text-[#606060] dark:text-[#888888]">Tap chart to inspect</span>
              </div>

              <div className="flex items-baseline gap-2 mt-1">
                <span className="text-[26px] font-black tracking-tight leading-none">
                  {hoveredPoint ? (
                    activeOverviewMetric === 3 ? (
                      `$${hoveredPoint.value.toFixed(2)}`
                    ) : (
                      hoveredPoint.value
                    )
                  ) : (
                    currentMetric.value
                  )}
                </span>
                <span className="text-[14px] font-normal text-[#606060] dark:text-[#aaaaaa]">
                  {hoveredPoint ? hoveredPoint.dayLabel : currentMetric.unit}
                </span>
              </div>

              {/* Status Change Indicator Badge */}
              <div className="flex items-center gap-1.5 mt-1.5">
                <YTStudioIndicator status={currentMetric.status as any} size="sm" />
                <span
                  className={`text-[12px] font-medium ${
                    currentMetric.status === 'up'
                      ? 'text-[#00a152] dark:text-[#2ba640]'
                      : currentMetric.status === 'down'
                      ? 'text-[#606060] dark:text-[#aaaaaa]'
                      : 'text-[#606060] dark:text-[#aaaaaa]'
                  }`}
                >
                  {currentMetric.changeText}
                </span>
              </div>
            </div>

            {/* Interactive SVG Chart Canvas with Typical Band, Spline curve, and Publish Flags */}
            <div className="h-36 w-full relative mt-3 select-none">
              <svg
                className="w-full h-full overflow-visible"
                viewBox="0 0 320 120"
                preserveAspectRatio="none"
                onMouseLeave={() => {
                  setHoveredPoint(null);
                  setHoveredIndex(null);
                }}
              >
                <defs>
                  <linearGradient id="metricGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop
                      offset="0%"
                      stopColor={isDark ? currentMetric.darkColor : currentMetric.color}
                      stopOpacity="0.35"
                    />
                    <stop
                      offset="100%"
                      stopColor={isDark ? currentMetric.darkColor : currentMetric.color}
                      stopOpacity="0.0"
                    />
                  </linearGradient>
                </defs>

                {/* Shaded Typical Performance Range Band */}
                <path
                  d={chartPaths.typical}
                  fill={isDark ? '#262626' : '#ebebeb'}
                  opacity="0.85"
                />

                {/* Shaded Spline Gradient Area */}
                <path d={chartPaths.area} fill="url(#metricGrad)" />

                {/* Spline Stroke Line */}
                <path
                  d={chartPaths.line}
                  fill="none"
                  stroke={isDark ? currentMetric.darkColor : currentMetric.color}
                  strokeWidth="2.5"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />

                {/* Interactive Points & Video Publish Flags */}
                {chartPaths.points &&
                  chartPaths.points.map((pt, idx) => {
                    const isHovered = hoveredIndex === idx;
                    const hasVideo = !!pt.point.publishedVideo;

                    return (
                      <g
                        key={idx}
                        className="cursor-pointer"
                        onMouseEnter={() => {
                          setHoveredPoint(pt.point);
                          setHoveredIndex(idx);
                        }}
                        onClick={() => {
                          setHoveredPoint(pt.point);
                          setHoveredIndex(idx);
                        }}
                      >
                        {/* Invisible touch target column */}
                        <rect
                          x={pt.x - 12}
                          y="0"
                          width="24"
                          height="120"
                          fill="transparent"
                        />

                        {/* Video Upload Marker Flag (Play Icon Pin) on bottom timeline */}
                        {hasVideo && (
                          <g transform={`translate(${pt.x - 7}, ${104})`}>
                            <rect
                              width="14"
                              height="14"
                              rx="3"
                              fill="#ff0000"
                              className="animate-bounce"
                              style={{ animationDuration: '2s' }}
                            />
                            <polygon points="5,4 10,7 5,10" fill="#ffffff" />
                          </g>
                        )}

                        {/* Point circle */}
                        {(isHovered || idx === chartPaths.points.length - 1) && (
                          <>
                            <circle
                              cx={pt.x}
                              cy={pt.y}
                              r={isHovered ? 6 : 4}
                              fill={isDark ? currentMetric.darkColor : currentMetric.color}
                              className={isHovered ? 'animate-ping opacity-75' : ''}
                            />
                            <circle
                              cx={pt.x}
                              cy={pt.y}
                              r={isHovered ? 5 : 3.5}
                              fill={isDark ? '#181818' : '#ffffff'}
                              stroke={isDark ? currentMetric.darkColor : currentMetric.color}
                              strokeWidth="2"
                            />
                          </>
                        )}

                        {/* Hover vertical dashed guide line */}
                        {isHovered && (
                          <line
                            x1={pt.x}
                            y1={0}
                            x2={pt.x}
                            y2={100}
                            stroke={isDark ? '#666666' : '#999999'}
                            strokeDasharray="2,2"
                            strokeWidth="1"
                          />
                        )}
                      </g>
                    );
                  })}
              </svg>

              {/* Hover Tooltip Popup with Video Upload details */}
              {hoveredPoint && (
                <div
                  className={`absolute -top-1 left-1/2 -translate-x-1/2 px-2.5 py-1.5 rounded-lg border text-xs shadow-lg z-20 pointer-events-none flex flex-col items-center max-w-[220px] text-center ${
                    isDark
                      ? 'bg-[#222222] border-[#383838] text-white'
                      : 'bg-white border-[#dcdcdc] text-[#0f0f0f]'
                  }`}
                >
                  <div className="font-semibold text-[11px] text-[#888888]">{hoveredPoint.dayLabel}</div>
                  <div className="font-bold text-[13px] text-blue-500 dark:text-blue-400">
                    {activeOverviewMetric === 3 ? `$${hoveredPoint.value.toFixed(2)}` : `${hoveredPoint.value} ${currentMetric.unit}`}
                  </div>
                  {hoveredPoint.publishedVideo && (
                    <div className="mt-1 pt-1 border-t border-black/10 dark:border-white/10 text-[10px] text-red-500 font-medium flex items-center gap-1">
                      <Play size={9} fill="currentColor" />
                      <span className="truncate">{hoveredPoint.publishedVideo}</span>
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Timeline X-Axis Dates */}
            <div className="flex justify-between text-[11px] text-[#888888] pt-2 border-t border-black/5 dark:border-white/5">
              <span>Aug 4, 2026</span>
              <span>Aug 18</span>
              <span>Aug 31, 2026</span>
            </div>
          </div>

          {/* 2. REALTIME 48-HOURS CARD (With animated live bars & top realtime videos) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <div className="flex justify-between items-center mb-1.5">
              <div className="flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse" />
                <span className="text-[14px] font-bold tracking-tight">Realtime</span>
              </div>
              <span className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa]">Updating live</span>
            </div>

            {/* 48-Hour Live Views Count & Live Sub Link */}
            <div className="flex justify-between items-baseline">
              <div>
                <span className="text-[24px] font-black tracking-tight leading-none">
                  {parseInt(viewsStat.value.replace(/[^0-9]/g, '') || '1348', 10) > 1000 ? '4,892' : '482'}
                </span>
                <span className="text-[12.5px] font-normal text-[#606060] dark:text-[#aaaaaa] ml-1.5">
                  views · Last 48 hours
                </span>
              </div>

              {onOpenLiveSubscribers && (
                <button
                  onClick={onOpenLiveSubscribers}
                  className="text-[12px] text-[#1a73e8] dark:text-[#3ea6ff] font-medium hover:underline flex items-center gap-0.5 cursor-pointer"
                >
                  <span>See live count</span>
                  <ChevronRight size={13} />
                </button>
              )}
            </div>

            {/* Realtime 48h Equalizer Bar Chart */}
            <div className="grid grid-cols-24 gap-1 items-end h-10 mt-3 pt-1 border-t border-black/5 dark:border-white/5">
              {[
                15, 20, 35, 45, 30, 25, 40, 60, 80, 50, 90, 75, 100, 65, 85, 45, 60, 70, 85, 95, 60, 75, 90,
                100,
              ].map((h, i) => (
                <div
                  key={i}
                  className={`rounded-t-[2px] transition-all ${
                    i === 23
                      ? 'bg-blue-600 dark:bg-blue-400 animate-pulse'
                      : 'bg-[#1a73e8]/75 dark:bg-[#3ea6ff]/75 hover:opacity-100'
                  }`}
                  style={{ height: `${h}%` }}
                  title={`Hour ${i + 1}`}
                />
              ))}
            </div>
            <div className="flex justify-between text-[10px] text-[#888888] mt-1">
              <span>-48h</span>
              <span>-24h</span>
              <span>Now</span>
            </div>

            {/* Top Content in Realtime (Last 48 hours list) */}
            <div className="mt-4 pt-3 border-t border-black/5 dark:border-white/5 space-y-3">
              <div className="text-[12.5px] font-bold text-[#606060] dark:text-[#aaaaaa]">
                Top content · Last 48 hours
              </div>

              <div className="space-y-2.5">
                {REALTIME_TOP_VIDEOS.map((item) => (
                  <div key={item.id} className="flex items-center gap-2.5">
                    {/* Thumbnail */}
                    <div className="w-12 h-7 rounded-[4px] overflow-hidden bg-zinc-800 flex-shrink-0 relative border border-black/10 dark:border-white/10">
                      <img
                        src={item.thumbnailUrl}
                        alt={item.title}
                        className="w-full h-full object-cover"
                        crossOrigin="anonymous"
                      />
                    </div>

                    {/* Title and views */}
                    <div className="flex-1 min-w-0">
                      <div className="text-[12px] font-medium truncate leading-tight">{item.title}</div>
                      <div className="w-full bg-zinc-200 dark:bg-zinc-800 h-1 rounded-full mt-1.5 overflow-hidden">
                        <div
                          className="bg-[#1a73e8] dark:bg-[#3ea6ff] h-full rounded-full"
                          style={{ width: `${item.percentage}%` }}
                        />
                      </div>
                    </div>

                    {/* Count */}
                    <div className="text-[12px] font-semibold text-right flex-shrink-0 text-[#0f0f0f] dark:text-zinc-200">
                      {item.views48hFormatted}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* 3. TOP CONTENT (Last 28 days) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <div className="flex justify-between items-center mb-3">
              <div>
                <h3 className="text-[14.5px] font-bold tracking-tight">Top content</h3>
                <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa]">
                  Videos with highest views in this period
                </p>
              </div>
            </div>

            <div className="space-y-3">
              {videos.slice(0, 4).map((v, i) => (
                <div key={v.id || i} className="flex items-center gap-3">
                  <span className="text-[13px] font-bold text-[#888888] w-3">{i + 1}</span>

                  <div className="w-16 h-9 rounded-[6px] overflow-hidden bg-zinc-800 flex-shrink-0 relative border border-black/10 dark:border-white/10">
                    <img
                      src={v.thumbnailUrl}
                      alt={v.title}
                      className="w-full h-full object-cover"
                      crossOrigin="anonymous"
                    />
                    <span className="absolute bottom-0.5 right-0.5 bg-black/80 text-white text-[9px] px-1 rounded-[2px]">
                      {v.videoLength || '6:59'}
                    </span>
                  </div>

                  <div className="flex-1 min-w-0">
                    <div className="text-[12.5px] font-medium truncate">{v.title}</div>
                    <div className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mt-0.5">
                      Avg duration: {v.avgViewDuration || '2:14'} ({v.avgPercentageViewed || '54%'})
                    </div>
                  </div>

                  <div className="text-right flex-shrink-0">
                    <div className="text-[13px] font-bold">{v.views}</div>
                    <div className="text-[10px] text-[#00a152] dark:text-[#2ba640] font-medium">
                      {v.viewsStatus === 'up' ? '▲ High' : '● Normal'}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* 4. HOW VIEWERS FIND YOUR VIDEOS (Traffic Sources) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">How viewers find your videos</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">Traffic sources in last 28 days</p>

            <div className="space-y-2.5 text-[12.5px]">
              {[
                { label: 'YouTube search', pct: '48.2%', width: '48.2%' },
                { label: 'Browse features (Home, Feed)', pct: '28.6%', width: '28.6%' },
                { label: 'Suggested videos', pct: '14.1%', width: '14.1%' },
                { label: 'External (Google, WhatsApp)', pct: '5.2%', width: '5.2%' },
                { label: 'Channel pages', pct: '3.9%', width: '3.9%' },
              ].map((item, i) => (
                <div key={i} className="space-y-1">
                  <div className="flex justify-between text-[#333333] dark:text-[#d0d0d0]">
                    <span>{item.label}</span>
                    <span className="font-bold">{item.pct}</span>
                  </div>
                  <div className="w-full bg-zinc-200 dark:bg-zinc-800 h-1.5 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-[#1a73e8] dark:bg-[#3ea6ff] rounded-full"
                      style={{ width: item.width }}
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* --------------------------- B. CONTENT TAB ------------------------------ */}
      {/* ========================================================================= */}
      {activeSubTab === 'Content' && (
        <div className="px-4 space-y-3.5 animate-in fade-in duration-150">
          {/* Format Chips: All | Videos | Shorts | Live | Posts */}
          <div className="flex items-center gap-2 overflow-x-auto scrollbar-none pb-1">
            {(['All', 'Videos', 'Shorts', 'Live', 'Posts'] as const).map((fmt) => (
              <button
                key={fmt}
                onClick={() => setContentFilter(fmt)}
                className={`px-3 py-1 rounded-full text-[12px] font-medium transition-colors whitespace-nowrap cursor-pointer ${
                  contentFilter === fmt
                    ? isDark
                      ? 'bg-zinc-200 text-black font-bold'
                      : 'bg-black text-white font-bold'
                    : isDark
                    ? 'bg-[#222] text-zinc-300 hover:bg-[#2e2e2e]'
                    : 'bg-zinc-100 text-zinc-700 hover:bg-zinc-200'
                }`}
              >
                {fmt}
              </button>
            ))}
          </div>

          {/* Content Performance Metrics Carousel (Views, Impressions, CTR, Avg Duration) */}
          <div className="grid grid-cols-2 gap-2.5">
            <div
              className={`p-3 rounded-[14px] border ${
                isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
              }`}
            >
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa]">Views</div>
              <div className="text-[20px] font-bold tracking-tight mt-0.5">{viewsStat.value}</div>
              <div className="text-[11px] text-[#00a152] dark:text-[#2ba640] font-medium mt-0.5">
                ▲ 84% vs previous
              </div>
            </div>

            <div
              className={`p-3 rounded-[14px] border ${
                isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
              }`}
            >
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa]">Impressions</div>
              <div className="text-[20px] font-bold tracking-tight mt-0.5">18.4K</div>
              <div className="text-[11px] text-[#00a152] dark:text-[#2ba640] font-medium mt-0.5">
                ▲ 12% more
              </div>
            </div>

            <div
              className={`p-3 rounded-[14px] border ${
                isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
              }`}
            >
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa]">Impressions CTR</div>
              <div className="text-[20px] font-bold tracking-tight mt-0.5">9.2%</div>
              <div className="text-[11px] text-[#606060] dark:text-[#aaaaaa] font-medium mt-0.5">
                ● Typical: 7.0% - 10.0%
              </div>
            </div>

            <div
              className={`p-3 rounded-[14px] border ${
                isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
              }`}
            >
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa]">Avg view duration</div>
              <div className="text-[20px] font-bold tracking-tight mt-0.5">2:14</div>
              <div className="text-[11px] text-[#00a152] dark:text-[#2ba640] font-medium mt-0.5">
                ▲ +0:22 higher
              </div>
            </div>
          </div>

          {/* KEY MOMENTS FOR AUDIENCE RETENTION */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <div className="flex justify-between items-center mb-1">
              <h3 className="text-[14.5px] font-bold tracking-tight">Key moments for audience retention</h3>
            </div>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">
              Performance compared to your channel average
            </p>

            {/* Retention Category Filter Tabs */}
            <div className="flex items-center gap-2 mb-3">
              {(['intro', 'continuous', 'spike', 'dip'] as const).map((t) => (
                <button
                  key={t}
                  onClick={() => setActiveRetentionTab(t)}
                  className={`px-2.5 py-1 rounded-[6px] text-[11.5px] font-semibold capitalize cursor-pointer transition-all ${
                    activeRetentionTab === t
                      ? 'bg-blue-600 text-white'
                      : isDark
                      ? 'bg-[#252525] text-zinc-400'
                      : 'bg-zinc-100 text-zinc-600'
                  }`}
                >
                  {t === 'intro' && 'Intro (68%)'}
                  {t === 'continuous' && 'Continuous (2)'}
                  {t === 'spike' && 'Spikes (1)'}
                  {t === 'dip' && 'Dips (1)'}
                </button>
              ))}
            </div>

            {/* Retention Interactive Curve */}
            <div className="h-32 w-full relative pt-2">
              <svg className="w-full h-full overflow-visible" viewBox="0 0 300 100" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="retentionGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor="#3ea6ff" stopOpacity="0.3" />
                    <stop offset="100%" stopColor="#3ea6ff" stopOpacity="0.0" />
                  </linearGradient>
                </defs>

                {/* Shaded area */}
                <path
                  d="M0,0 Q30,32 60,40 T150,46 T220,52 T300,62 L300,100 L0,100 Z"
                  fill="url(#retentionGrad)"
                />

                {/* Retention curve */}
                <path
                  d="M0,0 Q30,32 60,40 T150,46 T220,52 T300,62"
                  fill="none"
                  stroke="#1a73e8"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />

                {/* 0:30 Intro Marker Line */}
                <line x1="30" y1="0" x2="30" y2="100" stroke="#ff9800" strokeDasharray="2,2" strokeWidth="1.5" />
                <circle cx="30" cy="32" r="4" fill="#ff9800" />

                {/* Spike marker at 2:40 */}
                <circle cx="150" cy="46" r="4" fill="#00a152" />
              </svg>
            </div>

            <div className="flex justify-between text-[10px] text-[#888888] pt-1 border-t border-black/5 dark:border-white/5">
              <span>0:00</span>
              <span>0:30 (68%)</span>
              <span>3:00</span>
              <span>6:00</span>
            </div>

            {/* Retention Note */}
            <div className="mt-3 p-2.5 rounded-lg bg-blue-500/10 border border-blue-500/20 text-[11.5px] text-blue-600 dark:text-blue-400 font-medium">
              ✨ 68% of viewers are still watching at the 0:30 mark, which is above typical for similar videos.
            </div>
          </div>

          {/* TOP YOUTUBE SEARCH TERMS */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">Top YouTube search terms</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">
              Keywords viewers typed to find your channel
            </p>

            <div className="space-y-2 text-[12.5px]">
              {[
                { term: 'gemini ai 12 months free', pct: '28.4%' },
                { term: 'bollywood action scene ai face swap', pct: '18.2%' },
                { term: 'google gemini promo code', pct: '14.5%' },
                { term: 'how to use ai for youtube shorts', pct: '9.8%' },
                { term: 'mraarif youtube tricks', pct: '6.2%' },
              ].map((k, i) => (
                <div key={i} className="flex justify-between py-1 border-b border-black/5 dark:border-white/5">
                  <span className="truncate pr-2">{k.term}</span>
                  <span className="font-bold flex-shrink-0">{k.pct}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* --------------------------- C. AUDIENCE TAB ----------------------------- */}
      {/* ========================================================================= */}
      {activeSubTab === 'Audience' && (
        <div className="px-4 space-y-3.5 animate-in fade-in duration-150">
          {/* Returning Viewers vs New Viewers (Dual line graph) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <div className="flex justify-between items-start">
              <div>
                <h3 className="text-[14.5px] font-bold tracking-tight">Returning vs New Viewers</h3>
                <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa]">Last 28 days</p>
              </div>
            </div>

            <div className="flex items-center gap-4 mt-2 text-[12px] font-semibold">
              <div className="flex items-center gap-1.5">
                <span className="w-2.5 h-2.5 rounded-full bg-[#9c27b0]" />
                <span>Returning (340)</span>
              </div>
              <div className="flex items-center gap-1.5">
                <span className="w-2.5 h-2.5 rounded-full bg-[#00bcd4]" />
                <span>New (1,008)</span>
              </div>
            </div>

            {/* Dual Line SVG */}
            <div className="h-28 w-full relative mt-2 pt-2">
              <svg className="w-full h-full overflow-visible" viewBox="0 0 300 80" preserveAspectRatio="none">
                {/* New Viewers line (Cyan) */}
                <path
                  d="M0,60 Q50,40 100,25 T200,20 T300,10"
                  fill="none"
                  stroke="#00bcd4"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />
                {/* Returning Viewers line (Purple) */}
                <path
                  d="M0,70 Q50,65 100,55 T200,50 T300,45"
                  fill="none"
                  stroke="#9c27b0"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />
              </svg>
            </div>
            <div className="flex justify-between text-[10px] text-[#888888] pt-1 border-t border-black/5 dark:border-white/5">
              <span>Aug 4</span>
              <span>Aug 18</span>
              <span>Aug 31</span>
            </div>
          </div>

          {/* WHEN YOUR VIEWERS ARE ON YOUTUBE (7-Day Heatmap Matrix) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-0.5">When your viewers are on YouTube</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">
              Your local time (GMT+05:30) · Last 28 days
            </p>

            {/* Heatmap Grid */}
            <div className="space-y-1">
              <div className="flex text-[9.5px] text-[#888888] pl-7 justify-between pr-1">
                <span>12 AM</span>
                <span>6 AM</span>
                <span>12 PM</span>
                <span>6 PM</span>
              </div>

              {VIEWER_HEATMAP_GRID.map((row) => (
                <div key={row.day} className="flex items-center gap-1.5">
                  <span className="text-[11px] font-medium text-[#888888] w-6">{row.day}</span>
                  <div className="flex-1 grid grid-cols-24 gap-[2px]">
                    {row.hours.map((val, hIdx) => {
                      const bgClass =
                        val === 0
                          ? isDark
                            ? 'bg-[#222]'
                            : 'bg-zinc-100'
                          : val === 1
                          ? 'bg-purple-300/40 dark:bg-purple-900/40'
                          : val === 2
                          ? 'bg-purple-500/70 dark:bg-purple-600/70'
                          : 'bg-purple-600 dark:bg-purple-400';

                      return (
                        <div
                          key={hIdx}
                          className={`h-4 rounded-[2px] transition-transform hover:scale-125 ${bgClass}`}
                          title={`${row.day} ${hIdx}:00 - Intensity ${val}`}
                        />
                      );
                    })}
                  </div>
                </div>
              ))}
            </div>

            {/* Legend */}
            <div className="flex justify-between items-center text-[10.5px] text-[#888888] mt-3 pt-2 border-t border-black/5 dark:border-white/5">
              <span>Very few viewers</span>
              <div className="flex gap-1 items-center">
                <span className="w-3 h-3 rounded-[2px] bg-zinc-200 dark:bg-zinc-800" />
                <span className="w-3 h-3 rounded-[2px] bg-purple-300/50" />
                <span className="w-3 h-3 rounded-[2px] bg-purple-500" />
                <span className="w-3 h-3 rounded-[2px] bg-purple-700 dark:bg-purple-400" />
              </div>
              <span>Many viewers</span>
            </div>
          </div>

          {/* AGE & GENDER BREAKDOWN */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">Age & Gender</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">Viewer demographics</p>

            {/* Gender split */}
            <div className="mb-4">
              <div className="text-[12px] font-semibold mb-1.5">Gender</div>
              <div className="space-y-1.5 text-[12px]">
                {DEMOGRAPHICS_DATA.gender.map((g) => (
                  <div key={g.label} className="flex items-center justify-between">
                    <span className="text-[#606060] dark:text-[#aaaaaa]">{g.label}</span>
                    <span className="font-bold">{g.percentage}%</span>
                  </div>
                ))}
              </div>
            </div>

            {/* Age split horizontal bars */}
            <div>
              <div className="text-[12px] font-semibold mb-2">Age</div>
              <div className="space-y-2 text-[12px]">
                {DEMOGRAPHICS_DATA.age.map((a) => (
                  <div key={a.range} className="space-y-1">
                    <div className="flex justify-between">
                      <span className={a.isTop ? 'font-bold text-blue-500' : 'text-[#606060] dark:text-[#aaaaaa]'}>
                        {a.range}
                      </span>
                      <span className="font-bold">{a.percentage}%</span>
                    </div>
                    <div className="w-full bg-zinc-200 dark:bg-zinc-800 h-1.5 rounded-full overflow-hidden">
                      <div
                        className={`h-full rounded-full ${
                          a.isTop ? 'bg-blue-600 dark:bg-blue-400' : 'bg-zinc-400 dark:bg-zinc-600'
                        }`}
                        style={{ width: `${a.percentage}%` }}
                      />
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* TOP GEOGRAPHIES / COUNTRIES */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">Top geographies</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">Where your viewers reside</p>

            <div className="space-y-2.5 text-[12.5px]">
              {DEMOGRAPHICS_DATA.geography.map((geo) => (
                <div key={geo.country} className="space-y-1">
                  <div className="flex justify-between items-center">
                    <span className="flex items-center gap-1.5">
                      <span>{geo.flag}</span>
                      <span>{geo.country}</span>
                    </span>
                    <span className="font-bold">{geo.percentage}%</span>
                  </div>
                  <div className="w-full bg-zinc-200 dark:bg-zinc-800 h-1.5 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-[#1a73e8] dark:bg-[#3ea6ff] rounded-full"
                      style={{ width: `${geo.percentage}%` }}
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* CHANNELS YOUR AUDIENCE WATCHES */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">Channels your audience watches</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">
              Other creators popular with your audience
            </p>

            <div className="space-y-3">
              {RELATED_CHANNELS.map((ch) => (
                <div key={ch.handle} className="flex items-center gap-3">
                  <img
                    src={ch.avatarUrl}
                    alt={ch.name}
                    className="w-9 h-9 rounded-full object-cover border border-black/10 dark:border-white/10"
                    crossOrigin="anonymous"
                  />
                  <div className="flex-1 min-w-0">
                    <div className="text-[13px] font-semibold truncate leading-tight">{ch.name}</div>
                    <div className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa]">{ch.subscribers} subscribers</div>
                  </div>
                  <ChevronRight size={16} className="text-[#888888]" />
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* --------------------------- D. REVENUE TAB ------------------------------ */}
      {/* ========================================================================= */}
      {activeSubTab === 'Revenue' && (
        <div className="px-4 space-y-3.5 animate-in fade-in duration-150">
          {/* Estimated Revenue Hero Card */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa] font-medium">
              Estimated revenue · Last 28 days
            </div>
            <div className="text-[28px] font-black tracking-tight mt-1">
              {revStat.value.startsWith('$') ? revStat.value : `${currencySymbol}${revStat.value}`}
            </div>
            <div className="text-[12px] text-[#00a152] dark:text-[#2ba640] font-medium flex items-center gap-1 mt-0.5">
              <TrendingUp size={14} />
              <span>24% higher than previous 28 days</span>
            </div>

            {/* Revenue Trend SVG */}
            <div className="h-24 w-full relative mt-2">
              <svg className="w-full h-full overflow-visible" viewBox="0 0 300 70" preserveAspectRatio="none">
                <path
                  d="M0,60 Q60,50 120,40 T220,20 T300,10"
                  fill="none"
                  stroke="#00a152"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                />
              </svg>
            </div>
          </div>

          {/* RPM & CPM 2-Card Grid */}
          <div className="grid grid-cols-2 gap-2.5">
            <div
              className={`p-3.5 rounded-[14px] border ${
                isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
              }`}
            >
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa]">RPM (Per 1K views)</div>
              <div className="text-[20px] font-bold tracking-tight mt-0.5">{REVENUE_DATA.rpm}</div>
              <div className="text-[11px] text-[#00a152] dark:text-[#2ba640] font-medium mt-0.5">
                ▲ $0.24 vs last month
              </div>
            </div>

            <div
              className={`p-3.5 rounded-[14px] border ${
                isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
              }`}
            >
              <div className="text-[12px] text-[#606060] dark:text-[#aaaaaa]">Playback-based CPM</div>
              <div className="text-[20px] font-bold tracking-tight mt-0.5">{REVENUE_DATA.cpm}</div>
              <div className="text-[11px] text-[#606060] dark:text-[#aaaaaa] font-medium mt-0.5">
                ● Normal advertisers
              </div>
            </div>
          </div>

          {/* MONTHLY ESTIMATED REVENUE (6 Month Bar Visualizer) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">Monthly estimated revenue</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-4">Past 6 months payout summary</p>

            <div className="grid grid-cols-6 gap-2 items-end h-24 pt-2 border-b border-black/5 dark:border-white/5 pb-2">
              {REVENUE_DATA.monthlyRevenue.map((m, idx) => (
                <div key={m.month} className="flex flex-col items-center gap-1 h-full justify-end">
                  <span className="text-[10px] font-bold text-emerald-600 dark:text-emerald-400">
                    {m.formatted}
                  </span>
                  <div
                    className={`w-full rounded-t-[4px] ${
                      idx === 0 ? 'bg-emerald-500' : 'bg-emerald-500/40'
                    }`}
                    style={{ height: `${(m.amount / 2.5) * 100}%` }}
                  />
                  <span className="text-[9.5px] text-[#888888] truncate w-full text-center">
                    {m.month.split(' ')[0]}
                  </span>
                </div>
              ))}
            </div>
          </div>

          {/* HOW YOU MAKE MONEY (Revenue Sources) */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-1">How you make money</h3>
            <p className="text-[11.5px] text-[#606060] dark:text-[#aaaaaa] mb-3">Revenue sources breakdown</p>

            <div className="space-y-2.5 text-[12.5px]">
              {REVENUE_DATA.revenueSources.map((rs) => (
                <div key={rs.source} className="space-y-1">
                  <div className="flex justify-between">
                    <span>{rs.source}</span>
                    <span className="font-bold">
                      {rs.amount} ({rs.percentage}%)
                    </span>
                  </div>
                  <div className="w-full bg-zinc-200 dark:bg-zinc-800 h-1.5 rounded-full overflow-hidden">
                    <div
                      className="h-full bg-emerald-500 rounded-full"
                      style={{ width: `${rs.percentage}%` }}
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* --------------------------- E. RESEARCH TAB ----------------------------- */}
      {/* ========================================================================= */}
      {activeSubTab === 'Research' && (
        <div className="px-4 space-y-3.5 animate-in fade-in duration-150">
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <div className="flex items-center gap-2 mb-2">
              <Sparkles size={18} className="text-purple-500" />
              <h3 className="text-[14.5px] font-bold tracking-tight">Explore topic inspiration</h3>
            </div>
            <p className="text-[12px] text-[#606060] dark:text-[#aaaaaa] mb-3">
              Find out what your audience and viewers across YouTube are searching for.
            </p>

            <div className="relative flex items-center">
              <input
                type="text"
                placeholder="Search across YouTube topics..."
                className={`w-full px-3.5 py-2 pl-9 rounded-full border text-[13px] outline-none ${
                  isDark
                    ? 'bg-[#222222] border-[#383838] text-white placeholder-zinc-500'
                    : 'bg-[#f4f4f4] border-[#d8d8d8] text-black placeholder-zinc-400'
                }`}
              />
              <Search size={16} className="absolute left-3 text-zinc-400" />
            </div>
          </div>

          {/* Top Breakout Searches */}
          <div
            className={`rounded-[16px] border p-4 transition-all ${
              isDark ? 'bg-[#181818] border-[#2c2c2c]' : 'bg-white border-[#e5e5e5] shadow-xs'
            }`}
          >
            <h3 className="text-[14.5px] font-bold tracking-tight mb-2 flex items-center gap-1.5">
              <Flame size={16} className="text-red-500" />
              <span>Trending searches for your viewers</span>
            </h3>

            <div className="space-y-2 text-[12.5px]">
              {[
                { tag: 'Gemini 2.0 Flash features', vol: 'High search volume' },
                { tag: 'DeepSeek vs ChatGPT coding test', vol: 'Breakout +450%' },
                { tag: 'AI video generation free tools 2026', vol: 'High search volume' },
                { tag: 'How to make viral Shorts with voiceover', vol: 'Medium search volume' },
              ].map((t, i) => (
                <div
                  key={i}
                  className="flex items-center justify-between p-2 rounded-lg bg-black/5 dark:bg-white/5 cursor-pointer hover:opacity-85"
                >
                  <span className="font-medium truncate">{t.tag}</span>
                  <span className="text-[11px] text-blue-500 font-semibold flex-shrink-0">{t.vol}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ========================================================================= */}
      {/* ----------------- TIME RANGE SELECTION MODAL / DRAWER ------------------ */}
      {/* ========================================================================= */}
      {isTimeRangeModalOpen && (
        <div
          className="fixed inset-0 z-50 bg-black/60 backdrop-blur-xs flex items-end sm:items-center justify-center p-0 sm:p-4 animate-in fade-in duration-150"
          onClick={() => setIsTimeRangeModalOpen(false)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className={`w-full sm:max-w-[380px] rounded-t-[20px] sm:rounded-[20px] border p-5 shadow-2xl transition-all ${
              isDark ? 'bg-[#1e1e1e] border-[#333333] text-white' : 'bg-white border-[#e0e0e0] text-[#0f0f0f]'
            }`}
          >
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-[16px] font-bold">Select time period</h3>
              <button
                onClick={() => setIsTimeRangeModalOpen(false)}
                className="p-1 text-[#888888] hover:text-black dark:hover:text-white cursor-pointer"
              >
                ✕
              </button>
            </div>

            <div className="space-y-1">
              {TIME_RANGE_OPTIONS.map((opt) => (
                <button
                  key={opt}
                  onClick={() => {
                    setSelectedTimeRange(opt);
                    setIsTimeRangeModalOpen(false);
                  }}
                  className={`w-full text-left px-3.5 py-2.5 rounded-xl text-[13.5px] font-medium flex items-center justify-between transition-colors cursor-pointer ${
                    selectedTimeRange === opt
                      ? 'bg-blue-600 text-white font-bold'
                      : isDark
                      ? 'hover:bg-white/5 text-zinc-200'
                      : 'hover:bg-black/5 text-[#0f0f0f]'
                  }`}
                >
                  <span>{opt}</span>
                  {selectedTimeRange === opt && <CheckCircle2 size={16} />}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
