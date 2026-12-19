import { ThinkingAnimStyle } from '../types';

interface ThinkingVisualProps {
  style: ThinkingAnimStyle;
  stepText: string;
  stepIndex?: number;
  compact?: boolean;
}

/**
 * Six distinct thinking animation visualizations shared by ResultStage and Settings preview.
 * Strictly decorative UI feedback — never claims to be AI.
 */
export function ThinkingVisual({
  style,
  stepText,
  stepIndex = 0,
  compact = false,
}: ThinkingVisualProps) {
  if (style === 'pulse') {
    return (
      <div className="flex w-full items-center justify-center gap-3.5 px-2">
        <div className="relative flex h-10 w-10 shrink-0 items-center justify-center">
          <span
            aria-hidden="true"
            className="anim-thinking-ripple absolute inset-0 rounded-full border-2"
            style={{ borderColor: 'var(--low)' }}
          />
          <span
            aria-hidden="true"
            className="anim-thinking-ripple absolute inset-0 rounded-full border-2"
            style={{ borderColor: 'var(--high)', animationDelay: '460ms' }}
          />
          <span
            aria-hidden="true"
            className="anim-thinking-ripple absolute inset-0 rounded-full border-2"
            style={{ borderColor: 'var(--accent)', animationDelay: '920ms' }}
          />
          <span
            className="h-3 w-3 rounded-full"
            style={{ backgroundColor: 'var(--accent)' }}
          />
        </div>
        <div className="flex min-w-0 flex-col">
          <span className="truncate text-xs font-bold text-[var(--text)] sm:text-sm">
            {stepText}
          </span>
          {!compact && (
            <span className="text-[11px] text-[var(--text-muted)]">
              Đang đồng bộ chuỗi phiên &amp; bệt hiện tại
            </span>
          )}
        </div>
      </div>
    );
  }

  if (style === 'matrix') {
    const heights = [48, 82, 60, 100, 72, 92, 54, 86, 44];
    return (
      <div className="flex w-full items-center justify-center gap-4 px-2">
        <div
          aria-hidden="true"
          className="flex h-9 shrink-0 items-end gap-[3px]"
        >
          {heights.map((h, i) => (
            <span
              key={i}
              className="anim-thinking-matrix w-1.5 rounded-full"
              style={{
                height: `${h}%`,
                backgroundColor:
                  i % 3 === 0
                    ? 'var(--low)'
                    : i % 3 === 1
                      ? 'var(--accent)'
                      : 'var(--high)',
                animationDelay: `${i * 85}ms`,
              }}
            />
          ))}
        </div>
        <div className="flex min-w-0 flex-col">
          <span className="truncate text-xs font-bold text-[var(--text)] sm:text-sm">
            {stepText}
          </span>
          {!compact && (
            <span className="font-mono-num text-[11px] text-[var(--text-muted)]">
              Quét mẫu L/H theo tần suất
            </span>
          )}
        </div>
      </div>
    );
  }

  if (style === 'orbit') {
    return (
      <div className="flex w-full items-center justify-center gap-4 px-2">
        <div
          aria-hidden="true"
          className="relative flex h-10 w-16 shrink-0 items-center justify-center"
        >
          <span
            className="absolute h-6 w-14 rounded-full border border-dashed"
            style={{ borderColor: 'var(--border-strong)' }}
          />
          <span
            className="anim-thinking-orbit-a absolute flex h-5 w-5 items-center justify-center rounded-full text-[9px] font-extrabold"
            style={{ backgroundColor: 'var(--low)', color: 'var(--low-text)' }}
          >
            L
          </span>
          <span
            className="anim-thinking-orbit-b absolute flex h-5 w-5 items-center justify-center rounded-full text-[9px] font-extrabold"
            style={{ backgroundColor: 'var(--high)', color: 'var(--high-text)' }}
          >
            H
          </span>
        </div>
        <div className="flex min-w-0 flex-col">
          <span className="truncate text-xs font-bold text-[var(--text)] sm:text-sm">
            {stepText}
          </span>
          {!compact && (
            <span className="text-[11px] text-[var(--text-muted)]">
              Cân bằng hai nhánh L · H
            </span>
          )}
        </div>
      </div>
    );
  }

  if (style === 'typewriter') {
    const filled = ((stepIndex % 3) + 1) * 3;
    const total = 10;
    const bar = '█'.repeat(Math.min(total, filled)) + '░'.repeat(Math.max(0, total - filled));
    return (
      <div className="flex w-full max-w-md flex-col gap-1.5 rounded-xl border border-[var(--border)] bg-[var(--grid-bg)] px-3.5 py-2 font-mono-num">
        <div className="flex items-center gap-1.5 text-xs font-bold text-[var(--text)] sm:text-[13px]">
          <span style={{ color: 'var(--accent)' }}>&gt;</span>
          <span className="truncate">{stepText}</span>
          <span
            aria-hidden="true"
            className="anim-thinking-cursor inline-block h-3.5 w-2 shrink-0"
            style={{ backgroundColor: 'var(--accent)' }}
          />
        </div>
        {!compact && (
          <div className="flex items-center justify-between text-[11px] text-[var(--text-muted)]">
            <span style={{ color: 'var(--low-top)' }}>[{bar}]</span>
            <span>{Math.min(99, (stepIndex + 1) * 31)}%</span>
          </div>
        )}
      </div>
    );
  }

  if (style === 'shimmer') {
    return (
      <div className="relative flex w-full flex-col items-center justify-center gap-2 overflow-hidden rounded-xl border border-[var(--border)] bg-[var(--grid-bg)]/80 px-4 py-2.5">
        <div
          aria-hidden="true"
          className="anim-thinking-shimmer pointer-events-none absolute inset-y-0 left-0 w-1/3"
          style={{
            background:
              'linear-gradient(90deg, transparent, var(--accent-glow), transparent)',
          }}
        />
        <div className="relative z-10 flex w-full items-center justify-between gap-3">
          <span
            className="font-mono-num text-lg font-extrabold opacity-60 sm:text-xl"
            style={{ color: 'var(--low-top)' }}
          >
            L --%
          </span>
          <span className="truncate text-xs font-bold text-[var(--text)] sm:text-sm">
            {stepText}
          </span>
          <span
            className="font-mono-num text-lg font-extrabold opacity-60 sm:text-xl"
            style={{ color: 'var(--high-top)' }}
          >
            --% H
          </span>
        </div>
        {!compact && (
          <div className="relative z-10 h-1.5 w-full overflow-hidden rounded-full bg-[var(--surface-3)]">
            <div
              className="anim-thinking-bar absolute inset-y-0 left-0 w-2/5 rounded-full"
              style={{
                background: 'linear-gradient(90deg, var(--low), var(--accent), var(--high))',
              }}
            />
          </div>
        )}
      </div>
    );
  }

  // Default: 'scanner'
  return (
    <div className="flex w-full flex-col items-center justify-center gap-2 px-2">
      <div className="flex items-center gap-2 text-xs font-semibold text-[var(--text)] sm:text-sm">
        <span className="flex shrink-0 items-center gap-1" aria-hidden="true">
          <span
            className="anim-thinking-dot h-2 w-2 rounded-full"
            style={{ backgroundColor: 'var(--accent)', animationDelay: '0ms' }}
          />
          <span
            className="anim-thinking-dot h-2 w-2 rounded-full"
            style={{ backgroundColor: 'var(--accent)', animationDelay: '180ms' }}
          />
          <span
            className="anim-thinking-dot h-2 w-2 rounded-full"
            style={{ backgroundColor: 'var(--accent)', animationDelay: '360ms' }}
          />
        </span>
        <span className="truncate whitespace-nowrap">{stepText}</span>
      </div>
      <div className="relative h-3 w-full max-w-lg overflow-hidden rounded-full border border-[var(--border)] bg-[var(--grid-bg)]">
        <div
          className="anim-thinking-bar absolute inset-y-0 left-0 w-1/2 rounded-full"
          style={{
            background: 'linear-gradient(90deg, transparent, var(--accent), transparent)',
          }}
        />
      </div>
    </div>
  );
}
