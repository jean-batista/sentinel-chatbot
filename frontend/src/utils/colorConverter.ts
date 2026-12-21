import type { PillColor } from '../types/landing';

export const getPillDotColor = (color: PillColor): string => {
  const colorMap: Record<PillColor, string> = {
    green: 'bg-green-500',
    blue: 'bg-blue-500',
    cyan: 'bg-cyan-500',
    indigo: 'bg-indigo-500',
    orange: 'bg-orange-500',
    red: 'bg-red-500',
  };

  return colorMap[color] ?? 'bg-neutral-500';
};