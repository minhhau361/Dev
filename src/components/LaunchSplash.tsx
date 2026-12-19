import { useEffect } from 'react';
import { AppIconStyle, LaunchAnimStyle } from '../types';
import { AppIconMark } from './AppIconMark';

interface LaunchSplashProps {
  style: LaunchAnimStyle;
  iconStyle: AppIconStyle;
  onDone: () => void;
}

export function LaunchSplash({ style, iconStyle, onDone }: LaunchSplashProps) {
  useEffect(() => {
    if (style === 'none') {
      onDone();
      return;
    }
    const timer = window.setTimeout(onDone, 1250);
    return () => window.clearTimeout(timer);
  }, [style, onDone]);

  if (style === 'none') return null;

  if (style === 'curtain') {
    return (
      <div
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 z-50 overflow-hidden"
      >
        <div
          className="absolute inset-x-0 top-0 h-1/2 bg-[var(--bg)] border-b border-[var(--border-strong)]"
          style={{
            animation: 'splashCurtainTop 1.2s cubic-bezier(0.22, 1, 0.36, 1) forwards',
          }}
        />
        <div
          className="absolute inset-x-0 bottom-0 h-1/2 bg-[var(--bg)] border-t border-[var(--border-strong)]"
          style={{
            animation: 'splashCurtainBottom 1.2s cubic-bezier(0.22, 1, 0.36, 1) forwards',
          }}
        />
        <div
          className="absolute inset-0 flex flex-col items-center justify-center gap-3"
          style={{ animation: 'splashFadeOut 1.15s ease forwards' }}
        >
          <AppIconMark styleId={iconStyle} size={64} className="rounded-2xl" />
          <span className="font-display text-lg font-extrabold tracking-tight text-[var(--text)]">
            TestLogic
          </span>
        </div>
      </div>
    );
  }

  return (
    <div
      aria-hidden="true"
      className="pointer-events-none fixed inset-0 z-50 flex flex-col items-center justify-center gap-4 bg-[var(--bg)]"
      style={{ animation: 'splashFadeOut 1.22s ease forwards' }}
    >
      {style === 'ring' ? (
        <div className="relative flex h-20 w-32 items-center justify-center">
          <div
            className="h-14 w-14 rounded-full border-[8px]"
            style={{
              borderColor: 'var(--low)',
              animation: 'splashRingLeft 1.2s cubic-bezier(0.22, 1, 0.36, 1) both',
            }}
          />
          <div
            className="-ml-5 h-14 w-14 rounded-full"
            style={{
              backgroundColor: 'var(--high)',
              boxShadow: 'inset 0 0 0 3px var(--accent)',
              animation: 'splashDotRight 1.2s cubic-bezier(0.22, 1, 0.36, 1) both',
            }}
          />
        </div>
      ) : (
        <div style={{ animation: 'splashPulse 1.2s cubic-bezier(0.22, 1, 0.36, 1) both' }}>
          <AppIconMark styleId={iconStyle} size={76} className="rounded-2xl" />
        </div>
      )}

      <span className="font-display text-xl font-extrabold tracking-tight text-[var(--text)]">
        TestLogic
      </span>
    </div>
  );
}
