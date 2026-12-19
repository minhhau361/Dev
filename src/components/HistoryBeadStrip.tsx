import { useEffect, useRef, useState } from 'react';
import { Token } from '../types';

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
  const [selectedIndex, setSelectedIndex] = useState<number | null>(null);

  useEffect(() => {
    const el = scrollRef.current;
    if (!el || tokens.length === 0) return;
    el.scrollTo({
      left: el.scrollWidth,
      behavior: animations ? 'smooth' : 'auto',
    });
  }, [tokens.length, animations]);

  useEffect(() => {
    if (selectedIndex !== null && selectedIndex >= tokens.length) {
      setSelectedIndex(null);
    }
  }, [tokens.length, selectedIndex]);

  const activeIdx =
    selectedIndex !== null ? selectedIndex : tokens.length > 0 ? tokens.length - 1 : null;
  const activeToken = activeIdx !== null ? tokens[activeIdx] : null;

  const beadSize = compact ? 28 : 34;
  const fontSize = compact ? 11 : 13;
  const trackHeight = compact ? 48 : 54;

  return (
    <section
      aria-label="Bảng hạt lịch sử ngang"
      className="surface-card flex shrink-0 flex-col gap-1.5 px-3 py-2 sm:px-4"
    >
      {/* Fixed 20px header row so nothing ever wraps or jumps */}
      <div className="flex h-5 items-center justify-between gap-2 overflow-hidden">
        <div className="flex min-w-0 items-center gap-2 overflow-hidden">
          <h2 className="font-display shrink-0 whitespace-nowrap text-xs font-bold text-[var(--text)] sm:text-[13px]">
            Lịch sử hạt
          </h2>
          <span className="font-mono-num truncate whitespace-nowrap text-[11px] text-[var(--text-muted)]">
            {tokens.length} phiên · Trái → Phải
          </span>
        </div>

        <span className="font-mono-num w-[62px] shrink-0 whitespace-nowrap text-right text-[11px] text-[var(--text-muted)]">
          {activeIdx !== null && activeToken ? (
            <>
              #{activeIdx + 1}{' '}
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

      {/* Exact fixed-height horizontal scroll track (scrollbar always reserved to prevent 7px shift) */}
      <div
        ref={scrollRef}
        className="board-scroll flex items-center gap-1.5 overflow-x-scroll overflow-y-hidden rounded-lg border border-[var(--border)] bg-[var(--grid-bg)] px-2.5"
        style={{ height: `${trackHeight}px` }}
      >
        {tokens.length === 0 ? (
          <span className="whitespace-nowrap text-[11px] text-[var(--text-subtle)]">
            Chưa có phiên nào · Nhấn Thêm L hoặc Thêm H bên dưới
          </span>
        ) : (
          tokens.map((token, idx) => {
            const isLow = token === 'L';
            const isLatest = idx === tokens.length - 1;
            const isSelected = selectedIndex === idx;

            return (
              <button
                key={`${idx}-${token}`}
                type="button"
                onClick={() =>
                  setSelectedIndex((prev) => (prev === idx ? null : idx))
                }
                title={`Phiên #${idx + 1}: ${token}`}
                aria-label={`Phiên ${idx + 1}, ${token}`}
                className="relative flex shrink-0 cursor-pointer items-center justify-center rounded-full focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                style={{
                  width: `${beadSize}px`,
                  height: `${beadSize}px`,
                }}
              >
                <span
                  className={`relative flex h-full w-full items-center justify-center rounded-full font-display font-extrabold leading-none transition-transform duration-150 ${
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
                      {idx + 1}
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
