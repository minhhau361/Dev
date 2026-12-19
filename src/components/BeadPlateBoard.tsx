import { useEffect, useMemo, useRef, useState } from 'react';
import { BOARD_CELL_PX } from '../themes';
import { buildBeadPlate, ROAD_ROWS } from '../roadLogic';
import { BeadCell, BoardSize, Token } from '../types';

interface BeadPlateBoardProps {
  tokens: Token[];
  boardSize: BoardSize;
  showBeadIndex: boolean;
  animations: boolean;
}

const MIN_VISIBLE_COLS = 18;
const RESERVED_SCROLLBAR_PX = 10;

export function BeadPlateBoard({
  tokens,
  boardSize,
  showBeadIndex,
  animations,
}: BeadPlateBoardProps) {
  const scrollRef = useRef<HTMLDivElement>(null);
  const [selectedCell, setSelectedCell] = useState<BeadCell | null>(null);
  const [autoCellSize, setAutoCellSize] = useState<number>(28);
  const [containerWidth, setContainerWidth] = useState<number>(0);

  useEffect(() => {
    const el = scrollRef.current;
    if (!el) return;

    const updateSize = () => {
      const w = el.clientWidth;
      if (w > 0) setContainerWidth(w);
      if (boardSize !== 'auto') return;
      const availableH = el.clientHeight - RESERVED_SCROLLBAR_PX;
      if (availableH <= 0) return;
      const byHeight = Math.floor(availableH / ROAD_ROWS);
      const clamped = Math.max(20, Math.min(46, byHeight));
      setAutoCellSize(clamped);
    };

    updateSize();
    const observer = new ResizeObserver(updateSize);
    observer.observe(el);
    return () => observer.disconnect();
  }, [boardSize]);

  const cellSize =
    boardSize === 'auto' ? autoCellSize : BOARD_CELL_PX[boardSize];

  const { cells, columns } = useMemo(() => buildBeadPlate(tokens, ROAD_ROWS), [tokens]);

  const minColsForWidth = useMemo(() => {
    if (containerWidth <= 0 || cellSize <= 0) return MIN_VISIBLE_COLS;
    return Math.max(MIN_VISIBLE_COLS, Math.floor(containerWidth / cellSize));
  }, [containerWidth, cellSize]);

  const totalCols = Math.max(minColsForWidth, columns + 2);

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

  useEffect(() => {
    if (selectedCell && selectedCell.sessionIndex > tokens.length) {
      setSelectedCell(null);
    }
  }, [tokens.length, selectedCell]);

  const activeCell =
    selectedCell ?? (cells.length > 0 ? cells[cells.length - 1] : null);
  const gridWidth = totalCols * cellSize;
  const gridHeight = ROAD_ROWS * cellSize;
  const beadPx = Math.max(15, Math.round(cellSize * 0.78));
  const letterPx = cellSize < 26 ? 9 : cellSize < 34 ? 11 : cellSize < 42 ? 13 : 15;
  const showIndexNow = showBeadIndex && cellSize >= 28;

  return (
    <section
      aria-label="Bảng Hạt"
      className="surface-card flex min-h-0 flex-1 flex-col overflow-hidden px-3 py-2 sm:px-4"
    >
      {/* Fixed 20px header row */}
      <div className="mb-1.5 flex h-5 shrink-0 items-center justify-between gap-2 overflow-hidden">
        <div className="flex min-w-0 items-center gap-2 overflow-hidden">
          <h2 className="font-display shrink-0 whitespace-nowrap text-xs font-bold tracking-tight text-[var(--text)] sm:text-sm">
            Bảng Hạt
          </h2>
          <span className="font-mono-num hidden truncate whitespace-nowrap text-[11px] text-[var(--text-muted)] sm:inline">
            Bead Plate · Cột 6 hàng
          </span>
        </div>

        <div className="flex shrink-0 items-center gap-2.5 text-[11px] text-[var(--text-muted)]">
          <span className="font-mono-num min-w-[96px] whitespace-nowrap text-right text-[var(--text)]">
            {activeCell ? (
              <>
                #{activeCell.sessionIndex}{' '}
                <strong
                  style={{
                    color:
                      activeCell.token === 'L' ? 'var(--low-top)' : 'var(--high-top)',
                  }}
                >
                  {activeCell.token === 'L' ? 'L (Thấp)' : 'H (Cao)'}
                </strong>
              </>
            ) : (
              '0 phiên'
            )}
          </span>
          <span aria-hidden="true" className="hidden text-[var(--text-subtle)] sm:inline">
            |
          </span>
          <span className="hidden items-center gap-1 sm:inline-flex">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full"
              style={{ backgroundColor: 'var(--low)' }}
            />
            <span>L</span>
          </span>
          <span className="hidden items-center gap-1 sm:inline-flex">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full"
              style={{ backgroundColor: 'var(--high)' }}
            />
            <span>H</span>
          </span>
        </div>
      </div>

      {/* Scroll track with permanent horizontal scrollbar slot to prevent height shift */}
      <div
        ref={scrollRef}
        className="board-scroll relative flex min-h-0 flex-1 items-center overflow-x-scroll overflow-y-hidden rounded-lg border border-[var(--border)] bg-[var(--grid-bg)]"
      >
        <div
          className="relative shrink-0"
          style={{
            width: `${gridWidth}px`,
            height: `${gridHeight}px`,
            backgroundImage: `
              linear-gradient(to right, var(--grid-line) 1px, transparent 1px),
              linear-gradient(to bottom, var(--grid-line) 1px, transparent 1px)
            `,
            backgroundSize: `${cellSize}px ${cellSize}px`,
          }}
        >
          {cells.map((cell) => {
            const isLow = cell.token === 'L';
            const isSelected = selectedCell?.sessionIndex === cell.sessionIndex;

            return (
              <button
                key={`${cell.sessionIndex}-${cell.token}`}
                type="button"
                onClick={() =>
                  setSelectedCell((prev) =>
                    prev?.sessionIndex === cell.sessionIndex ? null : cell
                  )
                }
                title={`Phiên #${cell.sessionIndex}: ${cell.token}`}
                aria-label={`Phiên ${cell.sessionIndex}, kết quả ${cell.token}`}
                className="absolute flex cursor-pointer items-center justify-center focus-visible:z-20 focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                style={{
                  left: `${cell.col * cellSize}px`,
                  top: `${cell.row * cellSize}px`,
                  width: `${cellSize}px`,
                  height: `${cellSize}px`,
                  zIndex: cell.isLatest || isSelected ? 10 : 5,
                }}
              >
                <span
                  className={`relative flex items-center justify-center rounded-full font-display font-extrabold leading-none transition-transform duration-150 ${
                    isLow ? 'bead-sphere-low' : 'bead-sphere-high'
                  } ${cell.isLatest ? 'anim-bead-pop' : ''} ${
                    cell.isLatest && animations
                      ? isLow
                        ? 'anim-latest-low'
                        : 'anim-latest-high'
                      : ''
                  } ${isSelected ? 'ring-2 ring-[var(--accent)]' : ''}`}
                  style={{
                    width: `${beadPx}px`,
                    height: `${beadPx}px`,
                    fontSize: `${letterPx}px`,
                  }}
                >
                  <span
                    aria-hidden="true"
                    className="pointer-events-none absolute top-[12%] left-[18%] h-[22%] w-[36%] rounded-full bg-white/35 blur-[0.5px]"
                  />
                  <span className="relative z-10">{cell.token}</span>
                  {showIndexNow && (
                    <span className="pointer-events-none absolute right-0 bottom-0 flex h-3 min-w-[12px] items-center justify-center rounded-full border border-black/35 bg-[var(--surface)] px-0.5 font-mono-num text-[7px] font-bold leading-none text-[var(--text)]">
                      {cell.sessionIndex}
                    </span>
                  )}
                </span>
              </button>
            );
          })}
        </div>
      </div>
    </section>
  );
}
