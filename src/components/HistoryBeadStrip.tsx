import { useEffect, useRef, useState } from 'react';
import { Token } from '../types';

export const MAX_HISTORY_BEADS = 15;

interface HistoryBeadStripProps {
  tokens: Token[];
  showBeadIndex: boolean;
  animations: boolean;
  compact?: boolean;
}

export function HistoryBeadStrip({
  tokens,
  showBeadIndex,
  animations,
  compact = false,
}: HistoryBeadStripProps) {
  const scrollRef = useRef<HTMLDivElement>(null);
  const [selectedSession, setSelectedSession] = useState<number | null>(null);

  // Only keep the 15 most recent beads, preserving their real 1-based session numbers
  const startOffset = Math.max(0, tokens.length - MAX_HISTORY_BEADS);
  const visibleTokens = tokens.slice(startOffset);

  useEffect(() => {
    const el = scrollRef.current;
    if (!el || visibleTokens.length === 0) return;
    el.scrollTo({
      left: el.scrollWidth,
      behavior: animations ? 'smooth' : 'auto',
    });
  }, [tokens.length, animations, visibleTokens.length]);

  useEffect(() => {
    if (
      selectedSession !== null &&
      (selectedSession <= startOffset || selectedSession > tokens.length)
    ) {
      setSelectedSession(null);
    }
  }, [tokens.length, startOffset, selectedSession]);

  const activeSession =
    selectedSession ?? (tokens.length > 0 ? tokens.length : null);
  const activeToken =
    activeSession !== null ? tokens[activeSession - 1] ?? null : null;

  const beadSize = compact ? 28 : 34;
  const fontSize = compact ? 11 : 13;
  const trackHeight = compact ? 48 : 54;

  return (
    <section
      aria-label="15 hạt lịch sử gần nhất"
      className="surface-card flex shrink-0 flex-col gap-1.5 px-3 py-2 sm:px-4"
    >
      <div className="flex h-5 items-center justify-between gap-2 overflow-hidden">
        <div className="flex min-w-0 items-center gap-2 overflow-hidden">
          <h2 className="font-display shrink-0 whitespace-nowrap text-xs font-bold text-[var(--text)] sm:text-[13px]">
            Lịch sử hạt
          </h2>
          <span className="font-mono-num truncate whitespace-nowrap text-[11px] text-[var(--text-muted)]">
            {visibleTokens.length}/{MAX_HISTORY_BEADS} hạt gần nhất
          </span>
        </div>

        <span className="font-mono-num w-[68px] shrink-0 whitespace-nowrap text-right text-[11px] text-[var(--text-muted)]">
          {activeSession !== null && activeToken ? (
            <>
              #{activeSession}{' '}
              <strong
                style={{
                  color: activeToken === 'L' ? 'var(--low-top)' : 'var(--high-top)',
                }}
              >
                {activeToken}
              </strong>
            </>
          ) : (
            '—'
          )}
        </span>
      </div>

      <div
        ref={scrollRef}
        className="board-scroll flex items-center gap-1.5 overflow-x-scroll overflow-y-hidden rounded-lg border border-[var(--border)] bg-[var(--grid-bg)] px-2.5"
        style={{ height: `${trackHeight}px` }}
      >
        {visibleTokens.length === 0 ? (
          <span className="whitespace-nowrap text-[11px] text-[var(--text-subtle)]">
            Chưa có phiên nào · Tối đa {MAX_HISTORY_BEADS} hạt gần nhất hiển thị tại đây
          </span>
        ) : (
          visibleTokens.map((token, idx) => {
            const sessionNumber = startOffset + idx + 1;
            const isLow = token === 'L';
            const isLatest = sessionNumber === tokens.length;
            const isSelected = selectedSession === sessionNumber;

            return (
              <button
                key={`${sessionNumber}-${token}`}
                type="button"
                onClick={() =>
                  setSelectedSession((prev) =>
                    prev === sessionNumber ? null : sessionNumber
                  )
                }
                title={`Phiên #${sessionNumber}: ${token}`}
                aria-label={`Phiên ${sessionNumber}, ${token}`}
                className="relative flex shrink-0 cursor-pointer items-center justify-center rounded-full focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                style={{
                  width: `${beadSize}px`,
                  height: `${beadSize}px`,
                }}
              >
                <span
                  className={`relative flex h-full w-full items-center justify-center rounded-full font-display font-extrabold leading-none ${
                    isLow ? 'bead-sphere-low' : 'bead-sphere-high'
                  } ${isLatest ? 'anim-bead-pop' : ''} ${
                    isLatest && animations
                      ? isLow
                        ? 'anim-latest-low'
                        : 'anim-latest-high'
                      : ''
                  } ${isSelected ? 'ring-2 ring-[var(--accent)]' : ''}`}
                  style={{ fontSize: `${fontSize}px` }}
                >
                  <span
                    aria-hidden="true"
                    className="pointer-events-none absolute top-[12%] left-[18%] h-[22%] w-[36%] rounded-full bg-white/35 blur-[0.5px]"
                  />
                  <span className="relative z-10">{token}</span>
                  {showBeadIndex && (
                    <span className="pointer-events-none absolute right-0 bottom-0 flex h-3 min-w-[12px] items-center justify-center rounded-full border border-black/35 bg-[var(--surface)] px-0.5 font-mono-num text-[7px] font-bold leading-none text-[var(--text)]">
                      {sessionNumber}
                    </span>
                  )}
                </span>
              </button>
            );
          })
        )}
      </div>
    </section>
  );
}
