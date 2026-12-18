import React from 'react';
import { ArrowUp, ArrowDown, Check } from 'lucide-react';

interface YTStudioIndicatorProps {
  status: 'up' | 'down' | 'neutral' | 'check' | 'none';
  size?: 'sm' | 'md';
}

export const YTStudioIndicator: React.FC<YTStudioIndicatorProps> = ({
  status,
  size = 'md',
}) => {
  if (status === 'none') return null;

  const isSmall = size === 'sm';
  const circleSize = isSmall ? 'w-[16px] h-[16px]' : 'w-[18px] h-[18px]';
  const iconSize = isSmall ? 10 : 11;

  if (status === 'up') {
    return (
      <div
        className={`${circleSize} rounded-full bg-[#00a152] dark:bg-[#2ba640] text-white flex items-center justify-center flex-shrink-0`}
        title="Higher than usual"
      >
        <ArrowUp size={iconSize} strokeWidth={3.2} />
      </div>
    );
  }

  if (status === 'down') {
    return (
      <div
        className={`${circleSize} rounded-full bg-[#5f6368] dark:bg-[#717171] text-white flex items-center justify-center flex-shrink-0`}
        title="Lower than usual"
      >
        <ArrowDown size={iconSize} strokeWidth={3.2} />
      </div>
    );
  }

  // Checkmark circle (Green check)
  return (
    <div
      className={`${circleSize} rounded-full bg-[#00a152] dark:bg-[#2ba640] text-white flex items-center justify-center flex-shrink-0`}
      title="Typical / On track"
    >
      <Check size={iconSize} strokeWidth={3.2} />
    </div>
  );
};
