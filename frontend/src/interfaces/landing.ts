import type { LucideIcon } from 'lucide-react';
import type { PillColor } from '../types/landing';

export interface FeatureItem {
  icon: LucideIcon;
  title: string;
  description: string;
}

export interface TechStackItem {
  content: string;
  color: PillColor;
}

export interface SectionHeaderProps {
  badge: string;
  title: string;
  highlight?: string;
  description: string;
  badgeIcon?: LucideIcon;
}