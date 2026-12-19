import { ICON_STYLES } from '../themes';
import { AppIconStyle } from '../types';

interface AppIconMarkProps {
  styleId: AppIconStyle;
  size?: number;
  className?: string;
}

export function AppIconMark({ styleId, size = 26, className = '' }: AppIconMarkProps) {
  if (styleId === 'obsidian') {
    return (
      <img
        src="/app-icon.jpg"
        alt="TestLogic"
        width={size}
        height={size}
        referrerPolicy="no-referrer"
        className={`shrink-0 rounded-lg border border-[var(--border-strong)] object-cover ${className}`}
        style={{ width: `${size}px`, height: `${size}px` }}
      />
    );
  }

  const icon = ICON_STYLES.find((i) => i.id === styleId) ?? ICON_STYLES[0];
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      aria-hidden="true"
      className={`shrink-0 rounded-lg border border-[var(--border-strong)] ${className}`}
    >
      <rect width="64" height="64" rx="14" fill={icon.bg} />
      <circle
        cx="25"
        cy="32"
        r="11.5"
        fill="none"
        stroke={icon.ring}
        strokeWidth="6.5"
      />
      <circle
        cx="41"
        cy="32"
        r="12"
        fill="none"
        stroke={icon.accent}
        strokeWidth="4"
      />
      <circle cx="41" cy="32" r="8.5" fill={icon.dot} />
    </svg>
  );
}
