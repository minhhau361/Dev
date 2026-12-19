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

const MIN_VISIBLE_COLS = 14;

export function BeadPlateBoard({
  tokens,
  boardSize,
  showBeadIndex,
  animations,
}: BeadPlateBoardProps) {
  const scrollRef = useRef<HTMLDivElement>(null);
  const [selectedCell, setSelectedCell] = useState<BeadCell | null>(null);

  const cellSize = BOARD_CELL_PX[boardSize];
  const { cells, columns } = useMemo(() => buildBeadPlate(tokens, ROAD_ROWS), [tokens]);
  const totalCols = Math.max(MIN_VISIBLE_COLS, columns + 2);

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

  const activeCell = selectedCell ?? (cells.length > 0 ? cells[cells.length - 1] : null);
  const gridWidth = totalCols * cellSize;
  const gridHeight = ROAD_ROWS * cellSize;
  const beadPx = Math.round(cellSize * 0.78);
  const letterPx = boardSize === 'compact' ? 11 : boardSize === 'regular' ? 13 : 15;

  return (
    <section
      aria-label="Bảng Hạt"
      className="surface-card overflow-hidden p-4 sm:p-5"
    >
      <div className="mb-3 flex flex-wrap items-baseline justify-between gap-2">
        <div className="flex flex-wrap items-baseline gap-x-3 gap-y-1">
          <h2 className="font-display text-base font-bold tracking-tight text-[var(--text)]">
            Bảng Hạt
          </h2>
          <span className="font-mono-num text-xs text-[var(--text-muted)]">
            Bead Plate · Từ trên xuống dưới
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
                {activeCell.token === 'L' ? 'L (Thấp)' : 'H (Cao)'}
              </strong>
            </span>
          ) : (
            <span>0 phiên</span>
          )}
          <span aria-hidden="true" className="text-[var(--text-subtle)]">
            |
          </span>
          <span className="inline-flex items-center gap-1.5">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full"
              style={{ backgroundColor: 'var(--low)' }}
            />
            <span>L</span>
          </span>
          <span className="inline-flex items-center gap-1.5">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full"
              style={{ backgroundColor: 'var(--high)' }}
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
                  className={`relative flex items-center justify-center rounded-full font-display font-extrabold leading-none transition-transform duration-150 hover:scale-110 ${
                    isLow ? 'bead-sphere-low' : 'bead-sphere-high'
                  } ${cell.isLatest ? 'anim-bead-pop' : ''} ${
                    cell.isLatest && animations
                      ? isLow
                        ? 'anim-latest-low'
                        : 'anim-latest-high'
                      : ''
                  } ${isSelected ? 'scale-110 ring-2 ring-[var(--accent)]' : ''}`}
                  style={{
                    width: `${beadPx}px`,
                    height: `${beadPx}px`,
                    fontSize: `${letterPx}px`,
                  }}
                >
                  {/* Specular glossy highlight */}
                  <span
                    aria-hidden="true"
                    className="pointer-events-none absolute top-[12%] left-[18%] h-[22%] w-[36%] rounded-full bg-white/35 blur-[0.5px]"
                  />
                  <span className="relative z-10">{cell.token}</span>
                  {showBeadIndex && boardSize !== 'compact' && (
                    <span
                      className="pointer-events-none absolute -right-0.5 -bottom-0.5 flex h-3.5 min-w-[14px] items-center justify-center rounded-full border border-black/30 bg-[var(--surface)] px-0.5 font-mono-num text-[8px] font-bold leading-none text-[var(--text)]"
                    >
                      {cell.sessionIndex}
                    </span>
                  )}
                </span>
              </button>
            );
          })}
        </div>
      </div>

      {cells.length === 0 && (
        <p className="mt-2.5 text-xs text-[var(--text-subtle)]">
          Bảng hạt xếp lần lượt từng phiên từ trên xuống dưới theo từng cột 6 hàng.
        </p>
      )}
    </section>
  );
}
