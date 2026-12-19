import { Prediction, MIN_SESSIONS } from '../predictionEngine';
import { HistoryStats, ResultHeight, ResultStyle } from '../types';

interface ResultStageProps {
  prediction: Prediction | null;
  errorText: string | null;
  isThinking: boolean;
  thinkingStepText: string;
  stats: HistoryStats;
  resultStyle: ResultStyle;
  resultHeight: ResultHeight;
  resultKey: number;
  disableGlow: boolean;
}

const HEIGHT_CLASS: Record<ResultHeight, Record<ResultStyle, string>> = {
  compact: {
    hero: 'h-[98px] sm:h-[106px]',
    cards: 'h-[98px] sm:h-[108px]',
    split: 'h-[94px] sm:h-[102px]',
    compact: 'h-[62px] sm:h-[66px]',
  },
  normal: {
    hero: 'h-[114px] sm:h-[126px]',
    cards: 'h-[114px] sm:h-[126px]',
    split: 'h-[108px] sm:h-[118px]',
    compact: 'h-[72px] sm:h-[78px]',
  },
  tall: {
    hero: 'h-[136px] sm:h-[150px]',
    cards: 'h-[136px] sm:h-[150px]',
    split: 'h-[126px] sm:h-[140px]',
    compact: 'h-[86px] sm:h-[94px]',
  },
};

export function ResultStage({
  prediction,
  errorText,
  isThinking,
  thinkingStepText,
  stats,
  resultStyle,
  resultHeight,
  resultKey,
  disableGlow,
}: ResultStageProps) {
  const isReady = stats.total >= MIN_SESSIONS;
  const progressRatio = Math.min(100, Math.round((stats.total / MIN_SESSIONS) * 100));
  const boxHeight = HEIGHT_CLASS[resultHeight][resultStyle];

  const statusText = isThinking
    ? thinkingStepText
    : errorText
      ? errorText
      : prediction
        ? 'Tỷ lệ dự đoán tiếp theo'
        : isReady
          ? 'Đủ 10 phiên · Nhấn Dự đoán'
          : `Cần thêm ${MIN_SESSIONS - stats.total} phiên nữa`;

  const streakText =
    stats.currentStreakToken && stats.currentStreakLength >= 2
      ? `${stats.currentStreakLength >= 4 ? 'Rồng ' : 'Chuỗi '}${stats.currentStreakToken}×${stats.currentStreakLength}`
      : '—';

  const footerStrip = resultStyle !== 'compact' && (
    <div className="relative z-10 flex h-7 shrink-0 items-center justify-between gap-2 overflow-hidden border-t border-[var(--border)] bg-[var(--grid-bg)]/55 px-3.5 font-mono-num text-[11px] text-[var(--text-muted)] sm:px-5">
      <div className="flex min-w-0 items-center gap-2.5 whitespace-nowrap sm:gap-4">
        <span>
          Tổng <strong className="text-[var(--text)]">{stats.total}</strong> phiên
        </span>
        <span aria-hidden="true" className="text-[var(--text-subtle)]">
          ·
        </span>
        <span>
          <strong style={{ color: 'var(--low-top)' }}>{stats.lowCount}L</strong>
          {' / '}
          <strong style={{ color: 'var(--high-top)' }}>{stats.highCount}H</strong>
        </span>
        <span aria-hidden="true" className="hidden text-[var(--text-subtle)] sm:inline">
          ·
        </span>
        <span className="hidden sm:inline">
          Bệt{' '}
          <strong style={{ color: 'var(--low-top)' }}>{stats.maxLowStreak}</strong>/
          <strong style={{ color: 'var(--high-top)' }}>{stats.maxHighStreak}</strong>
        </span>
      </div>
      <div className="flex shrink-0 items-center gap-2.5 whitespace-nowrap sm:gap-4">
        <span className="hidden sm:inline">
          Rồng <strong className="text-[var(--text)]">{stats.dragonRuns}</strong>
        </span>
        <span aria-hidden="true" className="hidden text-[var(--text-subtle)] sm:inline">
          ·
        </span>
        <span
          className="min-w-[68px] text-right font-semibold"
          style={{
            color:
              stats.currentStreakToken && stats.currentStreakLength >= 2
                ? stats.currentStreakToken === 'L'
                  ? 'var(--low-top)'
                  : 'var(--high-top)'
                : 'var(--text-subtle)',
          }}
        >
          {streakText}
        </span>
      </div>
    </div>
  );

  // Style 4: Compact instrument readout
  if (resultStyle === 'compact') {
    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 items-center justify-between gap-3 overflow-hidden px-3.5 sm:gap-5 sm:px-5`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-w-0 flex-1 items-center gap-3 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          <span
            className="font-mono-num shrink-0 text-2xl font-extrabold leading-none sm:text-3xl"
            style={{ color: prediction && !isThinking ? 'var(--low-top)' : 'var(--text-subtle)' }}
          >
            {prediction && !isThinking ? `L ${prediction.firstText}` : 'L --%'}
          </span>

          <div className="flex min-w-0 flex-1 flex-col gap-1">
            <span className="truncate text-center text-[11px] font-semibold text-[var(--text-muted)]">
              {statusText}
            </span>
            <div className="relative h-2.5 w-full overflow-hidden rounded-full bg-[var(--grid-bg)]">
              {isThinking ? (
                <div
                  className="anim-thinking-bar absolute inset-y-0 left-0 w-1/2 rounded-full"
                  style={{
                    background: 'linear-gradient(90deg, transparent, var(--accent), transparent)',
                  }}
                />
              ) : prediction ? (
                <div className="flex h-full w-full">
                  <div
                    className="bar-transition h-full transition-all duration-300"
                    style={{ width: `${prediction.firstPercent}%`, backgroundColor: 'var(--low)' }}
                  />
                  <div
                    className="bar-transition h-full transition-all duration-300"
                    style={{ width: `${prediction.secondPercent}%`, backgroundColor: 'var(--high)' }}
                  />
                </div>
              ) : (
                <div
                  className="bar-transition h-full rounded-full transition-all duration-300"
                  style={{
                    width: `${progressRatio}%`,
                    backgroundColor: isReady ? 'var(--accent)' : 'var(--text-subtle)',
                  }}
                />
              )}
            </div>
          </div>

          <span
            className="font-mono-num shrink-0 text-2xl font-extrabold leading-none sm:text-3xl"
            style={{ color: prediction && !isThinking ? 'var(--high-top)' : 'var(--text-subtle)' }}
          >
            {prediction && !isThinking ? `${prediction.secondText} H` : '--% H'}
          </span>
        </div>

        <span className="font-mono-num hidden shrink-0 whitespace-nowrap text-xs text-[var(--text-muted)] md:inline">
          {stats.total} phiên · {stats.lowCount}L/{stats.highCount}H
        </span>
      </section>
    );
  }

  // Style 2: Split Full-Width Versus Bar
  if (resultStyle === 'split') {
    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-h-0 flex-1 flex-col justify-center gap-2 px-3.5 sm:px-5 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          <div className="flex items-center justify-between text-[11px] font-semibold sm:text-xs">
            <span className="text-[var(--low-top)]">L · Thấp</span>
            <span
              className="truncate px-2"
              style={{
                color: isThinking
                  ? 'var(--accent)'
                  : errorText
                    ? 'var(--high-top)'
                    : 'var(--text-muted)',
              }}
            >
              {statusText}
            </span>
            <span className="text-[var(--high-top)]">H · Cao</span>
          </div>

          <div className="relative flex h-12 w-full overflow-hidden rounded-xl border border-[var(--border)] bg-[var(--grid-bg)] sm:h-14">
            {isThinking ? (
              <div
                className="anim-thinking-bar absolute inset-y-0 left-0 w-1/2"
                style={{
                  background: 'linear-gradient(90deg, transparent, var(--accent), transparent)',
                }}
              />
            ) : prediction ? (
              <>
                <div
                  className="bar-transition flex h-full items-center justify-start px-3 font-mono-num text-xl font-extrabold transition-all duration-300 sm:px-5 sm:text-2xl"
                  style={{
                    width: `${prediction.firstPercent}%`,
                    backgroundColor: 'var(--low)',
                    color: 'var(--low-text)',
                  }}
                >
                  {prediction.firstText}
                </div>
                <div
                  className="bar-transition flex h-full items-center justify-end px-3 font-mono-num text-xl font-extrabold transition-all duration-300 sm:px-5 sm:text-2xl"
                  style={{
                    width: `${prediction.secondPercent}%`,
                    backgroundColor: 'var(--high)',
                    color: 'var(--high-text)',
                  }}
                >
                  {prediction.secondText}
                </div>
              </>
            ) : (
              <div className="flex w-full items-center justify-between px-4 font-mono-num text-lg font-bold text-[var(--text-subtle)]">
                <span>L --%</span>
                <span className="text-xs">{progressRatio}% sẵn sàng</span>
                <span>--% H</span>
              </div>
            )}
            <div
              aria-hidden="true"
              className="pointer-events-none absolute inset-y-0 left-1/2 w-[2px] -translate-x-1/2 bg-black/45"
            />
          </div>
        </div>
        {footerStrip}
      </section>
    );
  }

  // Style 3: Two Symmetric Elevated Cards
  if (resultStyle === 'cards') {
    const lLeads = prediction && !isThinking && prediction.firstPercent > prediction.secondPercent;
    const hLeads = prediction && !isThinking && prediction.secondPercent > prediction.firstPercent;

    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`grid min-h-0 flex-1 grid-cols-2 gap-2.5 p-2.5 sm:gap-4 sm:px-5 sm:py-3 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          <div
            className="flex items-center justify-between rounded-xl border px-3 sm:px-5"
            style={{
              backgroundColor: 'var(--low-soft)',
              borderColor: lLeads ? 'var(--low)' : 'var(--border)',
            }}
          >
            <div className="flex flex-col">
              <span className="text-[11px] font-bold text-[var(--low-top)] sm:text-xs">
                L · Thấp
              </span>
              <span className="text-[10px] text-[var(--text-muted)]">
                {isThinking ? thinkingStepText.slice(0, 14) : lLeads ? 'Cao hơn' : ' '}
              </span>
            </div>
            <span
              className="font-mono-num text-3xl font-extrabold leading-none sm:text-4xl"
              style={{ color: prediction && !isThinking ? 'var(--low-top)' : 'var(--text-subtle)' }}
            >
              {prediction && !isThinking ? prediction.firstText : '--%'}
            </span>
          </div>

          <div
            className="flex items-center justify-between rounded-xl border px-3 sm:px-5"
            style={{
              backgroundColor: 'var(--high-soft)',
              borderColor: hLeads ? 'var(--high)' : 'var(--border)',
            }}
          >
            <span
              className="font-mono-num text-3xl font-extrabold leading-none sm:text-4xl"
              style={{ color: prediction && !isThinking ? 'var(--high-top)' : 'var(--text-subtle)' }}
            >
              {prediction && !isThinking ? prediction.secondText : '--%'}
            </span>
            <div className="flex flex-col items-end">
              <span className="text-[11px] font-bold text-[var(--high-top)] sm:text-xs">
                H · Cao
              </span>
              <span className="text-[10px] text-[var(--text-muted)]">
                {errorText ? 'Thiếu phiên' : hLeads ? 'Cao hơn' : ' '}
              </span>
            </div>
          </div>
        </div>
        {footerStrip}
      </section>
    );
  }

  // Style 1 (default): Hero Scoreboard
  return (
    <section
      aria-label="Kết quả dự đoán"
      className={`surface-card relative flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
    >
      {prediction && !isThinking && !disableGlow && (
        <>
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-y-0 left-0 w-1/2"
            style={{
              background:
                'radial-gradient(ellipse 85% 110% at 15% 45%, var(--low-glow), transparent 68%)',
              opacity:
                prediction.firstPercent > prediction.secondPercent
                  ? 0.42
                  : prediction.firstPercent === prediction.secondPercent
                    ? 0.18
                    : 0.08,
            }}
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-y-0 right-0 w-1/2"
            style={{
              background:
                'radial-gradient(ellipse 85% 110% at 85% 45%, var(--high-glow), transparent 68%)',
              opacity:
                prediction.secondPercent > prediction.firstPercent
                  ? 0.42
                  : prediction.firstPercent === prediction.secondPercent
                    ? 0.18
                    : 0.08,
            }}
          />
        </>
      )}

      <div
        key={isThinking ? 'thinking' : resultKey}
        id="resultText"
        className={`relative z-10 flex min-h-0 flex-1 items-center gap-3 px-3.5 sm:gap-6 sm:px-6 ${
          !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
        }`}
      >
        <div className="flex w-[88px] shrink-0 flex-col items-start justify-center sm:w-[172px]">
          <div className="flex items-center gap-1.5 whitespace-nowrap text-[10px] font-semibold tracking-wide sm:text-xs">
            <span
              className="inline-block h-2 w-2 rounded-full"
              style={{ backgroundColor: 'var(--low)' }}
            />
            <span className="text-[var(--text-muted)]">L · Thấp</span>
            {prediction &&
              !isThinking &&
              prediction.firstPercent > prediction.secondPercent && (
                <span className="hidden font-bold sm:inline" style={{ color: 'var(--low-top)' }}>
                  · Cao hơn
                </span>
              )}
          </div>
          <div
            className="font-mono-num mt-0.5 text-[32px] font-extrabold leading-none tracking-tight sm:text-[46px]"
            style={{
              color: prediction && !isThinking ? 'var(--low-top)' : 'var(--text-subtle)',
            }}
          >
            {prediction && !isThinking ? prediction.firstText : '--%'}
          </div>
        </div>

        <div className="flex min-w-0 flex-1 flex-col justify-center gap-2">
          <div className="flex h-4 items-center justify-center gap-2 overflow-hidden text-[11px] font-semibold sm:text-xs">
            {isThinking ? (
              <div className="flex items-center gap-2 text-[var(--text)]">
                <span className="flex shrink-0 items-center gap-1" aria-hidden="true">
                  <span
                    className="anim-thinking-dot h-1.5 w-1.5 rounded-full"
                    style={{ backgroundColor: 'var(--accent)', animationDelay: '0ms' }}
                  />
                  <span
                    className="anim-thinking-dot h-1.5 w-1.5 rounded-full"
                    style={{ backgroundColor: 'var(--accent)', animationDelay: '180ms' }}
                  />
                  <span
                    className="anim-thinking-dot h-1.5 w-1.5 rounded-full"
                    style={{ backgroundColor: 'var(--accent)', animationDelay: '360ms' }}
                  />
                </span>
                <span className="truncate whitespace-nowrap">{statusText}</span>
              </div>
            ) : (
              <span
                className="truncate whitespace-nowrap"
                style={{ color: errorText ? 'var(--high-top)' : 'var(--text-muted)' }}
              >
                {statusText}
              </span>
            )}
          </div>

          <div className="relative h-3.5 w-full overflow-hidden rounded-full border border-[var(--border)] bg-[var(--grid-bg)] sm:h-[18px]">
            {isThinking ? (
              <div
                className="anim-thinking-bar absolute inset-y-0 left-0 w-1/2 rounded-full"
                style={{
                  background: 'linear-gradient(90deg, transparent, var(--accent), transparent)',
                }}
              />
            ) : prediction ? (
              <>
                <div className="flex h-full w-full">
                  <div
                    className="bar-transition h-full transition-all duration-300"
                    style={{ width: `${prediction.firstPercent}%`, backgroundColor: 'var(--low)' }}
                  />
                  <div
                    className="bar-transition h-full transition-all duration-300"
                    style={{ width: `${prediction.secondPercent}%`, backgroundColor: 'var(--high)' }}
                  />
                </div>
                {!disableGlow && (
                  <div
                    aria-hidden="true"
                    className="pointer-events-none absolute inset-x-0 top-0 h-[35%] bg-white/18"
                  />
                )}
              </>
            ) : (
              <div
                className="bar-transition h-full rounded-full transition-all duration-300"
                style={{
                  width: `${progressRatio}%`,
                  backgroundColor: isReady ? 'var(--accent)' : 'var(--text-subtle)',
                  opacity: isReady ? 0.9 : 0.45,
                }}
              />
            )}
            <div
              aria-hidden="true"
              className="pointer-events-none absolute inset-y-0 left-1/2 w-[2px] -translate-x-1/2 bg-black/55"
            />
          </div>
        </div>

        <div className="flex w-[88px] shrink-0 flex-col items-end justify-center sm:w-[172px]">
          <div className="flex items-center gap-1.5 whitespace-nowrap text-[10px] font-semibold tracking-wide sm:text-xs">
            {prediction &&
              !isThinking &&
              prediction.secondPercent > prediction.firstPercent && (
                <span className="hidden font-bold sm:inline" style={{ color: 'var(--high-top)' }}>
                  Cao hơn ·
                </span>
              )}
            <span className="text-[var(--text-muted)]">H · Cao</span>
            <span
              className="inline-block h-2 w-2 rounded-full"
              style={{ backgroundColor: 'var(--high)' }}
            />
          </div>
          <div
            className="font-mono-num mt-0.5 text-[32px] font-extrabold leading-none tracking-tight sm:text-[46px]"
            style={{
              color: prediction && !isThinking ? 'var(--high-top)' : 'var(--text-subtle)',
            }}
          >
            {prediction && !isThinking ? prediction.secondText : '--%'}
          </div>
        </div>
      </div>

      {footerStrip}
    </section>
  );
}
