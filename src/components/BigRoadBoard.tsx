import { useEffect, useMemo, useRef, useState } from 'react';
import { BOARD_CELL_PX } from '../themes';
import { buildBigRoad, ROAD_ROWS } from '../roadLogic';
import { BigRoadCell, BoardSize, BoardStyle, Token } from '../types';

interface BigRoadBoardProps {
  tokens: Token[];
  boardSize: BoardSize;
  boardStyle: BoardStyle;
  animations: boolean;
  flexGrow?: number;
}

const MIN_VISIBLE_COLS = 18;
const RESERVED_SCROLLBAR_PX = 10;

export function BigRoadBoard({
  tokens,
  boardSize,
  boardStyle,
  animations,
  flexGrow = 1,
}: BigRoadBoardProps) {
  const scrollRef = useRef<HTMLDivElement>(null);
  const [selectedCell, setSelectedCell] = useState<BigRoadCell | null>(null);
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

  const { cells, columns } = useMemo(() => buildBigRoad(tokens, ROAD_ROWS), [tokens]);

  const minColsForWidth = useMemo(() => {
    if (containerWidth <= 0 || cellSize <= 0) return MIN_VISIBLE_COLS;
    return Math.max(MIN_VISIBLE_COLS, Math.floor(containerWidth / cellSize));
  }, [containerWidth, cellSize]);

  const totalCols = Math.max(minColsForWidth, columns + 3);
  const cellMap = useMemo(() => {
    const map = new Map<string, BigRoadCell>();
    for (const cell of cells) {
      map.set(`${cell.col},${cell.row}`, cell);
    }
    return map;
  }, [cells]);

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
  const nodePx =
    boardStyle === 'filled'
      ? Math.max(15, Math.round(cellSize * 0.8))
      : Math.max(14, Math.round(cellSize * 0.72));
  const nodeFontPx = cellSize < 26 ? 9 : cellSize < 34 ? 10 : cellSize < 42 ? 12 : 13;

  const gridLineColor =
    boardStyle === 'minimal'
      ? 'transparent'
      : boardStyle === 'bordered'
        ? 'var(--grid-line-strong)'
        : 'var(--grid-line)';

  return (
    <section
      aria-label="Bảng Đường Rồng"
      className="surface-card flex min-h-0 flex-col overflow-hidden px-3 py-2 sm:px-4"
      style={{ flex: `${flexGrow} 1 0%` }}
    >
      <div className="mb-1.5 flex h-5 shrink-0 items-center justify-between gap-2 overflow-hidden">
        <div className="flex min-w-0 items-center gap-2 overflow-hidden">
          <h2 className="font-display shrink-0 whitespace-nowrap text-xs font-bold tracking-tight text-[var(--text)] sm:text-sm">
            Bảng Đường Rồng
          </h2>
          <span className="font-mono-num hidden truncate whitespace-nowrap text-[11px] text-[var(--text-muted)] sm:inline">
            Big Road · 6 hàng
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
                  {activeCell.token}
                </strong>{' '}
                · ×{activeCell.streakLength}
                {activeCell.isTurn ? ' ↳' : ''}
              </>
            ) : (
              'Chờ phiên'
            )}
          </span>
          <span aria-hidden="true" className="hidden text-[var(--text-subtle)] sm:inline">
            |
          </span>
          <span className="hidden items-center gap-1 sm:inline-flex">
            <span
              className="inline-block h-2.5 w-2.5 rounded-full border-2"
              style={{ borderColor: 'var(--low)' }}
            />
            <span>L</span>
          </span>
          <span className="hidden items-center gap-1 sm:inline-flex">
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
        className="board-scroll relative flex min-h-0 flex-1 items-center overflow-x-scroll overflow-y-hidden rounded-lg border bg-[var(--grid-bg)]"
        style={{
          borderColor:
            boardStyle === 'bordered' ? 'var(--border-strong)' : 'var(--border)',
        }}
      >
        <div
          className="relative shrink-0"
          style={{
            width: `${gridWidth}px`,
            height: `${gridHeight}px`,
            backgroundImage:
              boardStyle === 'minimal'
                ? 'none'
                : `linear-gradient(to right, ${gridLineColor} 1px, transparent 1px),
                   linear-gradient(to bottom, ${gridLineColor} 1px, transparent 1px)`,
            backgroundSize: `${cellSize}px ${cellSize}px`,
          }}
        >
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
                strokeOpacity={seg.isDragon ? 0.72 : 0.34}
                strokeWidth={seg.isDragon ? Math.max(2.5, cellSize * 0.1) : 2}
                strokeLinecap="round"
              />
            ))}
          </svg>

          {Array.from({ length: ROAD_ROWS }).map((_, r) =>
            Array.from({ length: totalCols }).map((__, c) => {
              const cell = cellMap.get(`${c},${r}`);
              if (!cell) return null;

              const isSelected = selectedCell?.sessionIndex === cell.sessionIndex;
              const isLow = cell.token === 'L';

              const nodeClass =
                boardStyle === 'filled'
                  ? isLow
                    ? 'rounded-md bg-[var(--low)] text-[var(--low-text)] border-0'
                    : 'rounded-md bg-[var(--high)] text-[var(--high-text)] border-0'
                  : boardStyle === 'minimal'
                    ? isLow
                      ? 'rounded-full bg-[var(--low-soft)] text-[var(--low-top)] border-0'
                      : 'rounded-full bg-[var(--high-soft)] text-[var(--high-top)] border-0'
                    : isLow
                      ? 'rounded-full border-2 road-ring-low'
                      : 'rounded-full border-2 road-ring-high';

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
                  aria-label={`Phiên ${cell.sessionIndex}, ${cell.token}, chuỗi ${cell.streakLength}`}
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
                    className={`flex items-center justify-center font-mono-num font-bold leading-none ${nodeClass} ${
                      cell.isLatest ? 'anim-road-drop' : ''
                    } ${
                      cell.isLatest && animations
                        ? isLow
                          ? 'anim-latest-low'
                          : 'anim-latest-high'
                        : ''
                    } ${isSelected ? 'ring-2 ring-[var(--accent)]' : ''}`}
                    style={{
                      width: `${nodePx}px`,
                      height: `${nodePx}px`,
                      fontSize: `${nodeFontPx}px`,
                      borderWidth:
                        boardStyle === 'classic' || boardStyle === 'bordered'
                          ? cellSize < 26
                            ? '2px'
                            : '2.5px'
                          : undefined,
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
    </section>
  );
}
