import { useEffect, useMemo, useRef, useState } from 'react';
import { BOARD_CELL_PX } from '../themes';
import { buildBigRoad, ROAD_ROWS } from '../roadLogic';
import { BigRoadCell, BoardSize, Token } from '../types';

interface BigRoadBoardProps {
  tokens: Token[];
  boardSize: BoardSize;
  animations: boolean;
}

const MIN_VISIBLE_COLS = 18;

export function BigRoadBoard({
  tokens,
  boardSize,
  animations,
}: BigRoadBoardProps) {
  const scrollRef = useRef<HTMLDivElement>(null);
  const [selectedCell, setSelectedCell] = useState<BigRoadCell | null>(null);

  const cellSize = BOARD_CELL_PX[boardSize];
  const { cells, columns } = useMemo(() => buildBigRoad(tokens, ROAD_ROWS), [tokens]);

  const totalCols = Math.max(MIN_VISIBLE_COLS, columns + 3);
  const cellMap = useMemo(() => {
    const map = new Map<string, BigRoadCell>();
    for (const cell of cells) {
      map.set(`${cell.col},${cell.row}`, cell);
    }
    return map;
  }, [cells]);

  // Build SVG connector segments linking consecutive cells in runs >= 2
  const connectors = useMemo(() => {
    const segs: {
      key: string;
      x1: number;
      y1: number;
      x2: number;
      y2: number;
      token: Token;
      isDragon: boolean;
    }[] = [];

    for (let i = 1; i < cells.length; i++) {
      const prev = cells[i - 1];
      const curr = cells[i];
      if (curr.token === prev.token && curr.streakLength > 1) {
        segs.push({
          key: `${prev.sessionIndex}-${curr.sessionIndex}`,
          x1: prev.col * cellSize + cellSize / 2,
          y1: prev.row * cellSize + cellSize / 2,
          x2: curr.col * cellSize + cellSize / 2,
          y2: curr.row * cellSize + cellSize / 2,
          token: curr.token,
          isDragon: curr.streakLength >= 4,
        });
      }
    }
    return segs;
  }, [cells, cellSize]);

  // Auto-scroll to the rightmost occupied column when new items arrive
  useEffect(() => {
    const el = scrollRef.current;
    if (!el || cells.length === 0) return;
    const latest = cells[cells.length - 1];
    const targetX = (latest.col + 2) * cellSize - el.clientWidth;
    if (targetX > el.scrollLeft) {
      el.scrollTo({
        left: Math.max(0, targetX),
        behavior: animations ? 'smooth' : 'auto',
      });
    }
  }, [cells, cellSize, animations]);

  // Clear selection if sequence shrinks past selected cell
  useEffect(() => {
    if (selectedCell && selectedCell.sessionIndex > tokens.length) {
      setSelectedCell(null);
    }
  }, [tokens.length, selectedCell]);

  const activeCell = selectedCell ?? (cells.length > 0 ? cells[cells.length - 1] : null);
  const gridWidth = totalCols * cellSize;
  const gridHeight = ROAD_ROWS * cellSize;
  const ringPx = Math.round(cellSize * 0.72);
  const ringFontPx = boardSize === 'compact' ? 10 : boardSize === 'regular' ? 11 : 13;

  return (
    <section
      aria-label="Bảng Đường Rồng"
      className="surface-card overflow-hidden p-4 sm:p-5"
    >
      <div className="mb-3 flex flex-wrap items-baseline justify-between gap-2">
        <div className="flex flex-wrap items-baseline gap-x-3 gap-y-1">
          <h2 className="font-display text-base font-bold tracking-tight text-[var(--text)]">
            Bảng Đường Rồng
          </h2>
          <span className="font-mono-num text-xs text-[var(--text-muted)]">
            Big Road · 6 hàng
          </span>
        </div>

        <div className="flex flex-wrap items-center gap-3 text-xs text-[var(--text-muted)]">
          {activeCell ? (
            <span className="font-mono-num text-[var(--text)]">
              Phiên #{activeCell.sessionIndex} ·{' '}
              <strong
                style={{
                  color:
                    activeCell.token === 'L' ? 'var(--low-top)' : 'var(--high-top)',
                }}
              >
                {activeCell.token}
              </strong>{' '}
              · Chuỗi {activeCell.streakLength}
              {activeCell.isTurn ? ' (Rẽ đuôi rồng)' : ''}
            </span>
          ) : (
            <span>Chưa có phiên nào</span>
          )}
          <span aria-hidden="true" className="text-[var(--text-subtle)]">
            |
          </span>
          <span className="inline-flex items-center gap-1.5">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full border-2"
              style={{ borderColor: 'var(--low)' }}
            />
            <span>L</span>
          </span>
          <span className="inline-flex items-center gap-1.5">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full border-2"
              style={{ borderColor: 'var(--high)' }}
            />
            <span>H</span>
          </span>
        </div>
      </div>

      <div
        ref={scrollRef}
        className="board-scroll relative overflow-x-auto rounded-lg border border-[var(--border)] bg-[var(--grid-bg)]"
      >
        <div
          className="relative"
          style={{
            width: `${gridWidth}px`,
            height: `${gridHeight}px`,
            minWidth: '100%',
            backgroundImage: `
              linear-gradient(to right, var(--grid-line) 1px, transparent 1px),
              linear-gradient(to bottom, var(--grid-line) 1px, transparent 1px)
            `,
            backgroundSize: `${cellSize}px ${cellSize}px`,
          }}
        >
          {/* SVG Dragon-tail connection spine */}
          <svg
            aria-hidden="true"
            width={gridWidth}
            height={gridHeight}
            className="pointer-events-none absolute inset-0"
          >
            {connectors.map((seg) => (
              <line
                key={seg.key}
                x1={seg.x1}
                y1={seg.y1}
                x2={seg.x2}
                y2={seg.y2}
                stroke={seg.token === 'L' ? 'var(--low)' : 'var(--high)'}
                strokeOpacity={seg.isDragon ? 0.65 : 0.3}
                strokeWidth={seg.isDragon ? 3.5 : 2}
                strokeLinecap="round"
              />
            ))}
          </svg>

          {/* Cells */}
          {Array.from({ length: ROAD_ROWS }).map((_, r) =>
            Array.from({ length: totalCols }).map((__, c) => {
              const cell = cellMap.get(`${c},${r}`);
              if (!cell) return null;

              const isSelected = selectedCell?.sessionIndex === cell.sessionIndex;
              const isLow = cell.token === 'L';

              return (
                <button
                  key={`${cell.sessionIndex}-${cell.token}`}
                  type="button"
                  onClick={() =>
                    setSelectedCell((prev) =>
                      prev?.sessionIndex === cell.sessionIndex ? null : cell
                    )
                  }
                  title={`Phiên #${cell.sessionIndex}: ${cell.token} (Chuỗi ${cell.streakLength}${
                    cell.isTurn ? ' · Rẽ đuôi rồng' : ''
                  })`}
                  aria-label={`Phiên ${cell.sessionIndex}, kết quả ${cell.token}, chuỗi ${cell.streakLength}`}
                  className="absolute flex cursor-pointer items-center justify-center focus-visible:z-20 focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                  style={{
                    left: `${c * cellSize}px`,
                    top: `${r * cellSize}px`,
                    width: `${cellSize}px`,
                    height: `${cellSize}px`,
                    zIndex: cell.isLatest || isSelected ? 10 : 5,
                  }}
                >
                  <span
                    className={`flex items-center justify-center rounded-full border-[2.5px] font-mono-num font-bold leading-none transition-transform duration-150 hover:scale-110 ${
                      isLow ? 'road-ring-low' : 'road-ring-high'
                    } ${cell.isLatest ? 'anim-road-drop' : ''} ${
                      cell.isLatest && animations
                        ? isLow
                          ? 'anim-latest-low'
                          : 'anim-latest-high'
                        : ''
                    } ${isSelected ? 'scale-110 ring-2 ring-[var(--accent)]' : ''}`}
                    style={{
                      width: `${ringPx}px`,
                      height: `${ringPx}px`,
                      fontSize: `${ringFontPx}px`,
                    }}
                  >
                    {cell.token}
                  </span>
                </button>
              );
            })
          )}
        </div>
      </div>

      {cells.length === 0 && (
        <p className="mt-2.5 text-xs text-[var(--text-subtle)]">
          Nhấn <strong>Thêm L</strong> hoặc <strong>Thêm H</strong> để bắt đầu vẽ đường rồng. Khi một chuỗi chạm hàng 6, đường cầu sẽ tự động rẽ phải tạo đuôi rồng.
        </p>
      )}
    </section>
  );
}
