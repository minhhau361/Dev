import {
  DEFAULT_LOGIC_CONFIG,
  getActiveConfigKey,
  getEffectiveMinSessions,
  LogicConfig,
  Prediction,
} from '../predictionEngine';
import {
  HistoryStats,
  ResultHeight,
  ResultStyle,
  ThinkingAnimStyle,
} from '../types';
import { ThinkingVisual } from './ThinkingVisual';

interface ResultStageProps {
  prediction: Prediction | null;
  errorText: string | null;
  isThinking: boolean;
  thinkingStep: number;
  thinkingStepText: string;
  thinkingAnimStyle: ThinkingAnimStyle;
  stats: HistoryStats;
  resultStyle: ResultStyle;
  resultHeight: ResultHeight;
  resultKey: number;
  disableGlow: boolean;
  logicConfig?: LogicConfig;
}

const HEIGHT_CLASS: Record<ResultHeight, Record<ResultStyle, string>> = {
  compact: {
    hero: 'h-[104px] sm:h-[114px]',
    spotlight: 'h-[124px] sm:h-[136px]',
    dashboard: 'h-[122px] sm:h-[134px]',
    ring: 'h-[116px] sm:h-[128px]',
    editorial: 'h-[112px] sm:h-[124px]',
    cards: 'h-[104px] sm:h-[114px]',
    split: 'h-[100px] sm:h-[110px]',
    compact: 'h-[64px] sm:h-[70px]',
  },
  normal: {
    hero: 'h-[124px] sm:h-[136px]',
    spotlight: 'h-[148px] sm:h-[164px]',
    dashboard: 'h-[144px] sm:h-[158px]',
    ring: 'h-[138px] sm:h-[152px]',
    editorial: 'h-[132px] sm:h-[146px]',
    cards: 'h-[124px] sm:h-[136px]',
    split: 'h-[118px] sm:h-[128px]',
    compact: 'h-[76px] sm:h-[82px]',
  },
  tall: {
    hero: 'h-[148px] sm:h-[164px]',
    spotlight: 'h-[172px] sm:h-[188px]',
    dashboard: 'h-[168px] sm:h-[184px]',
    ring: 'h-[162px] sm:h-[176px]',
    editorial: 'h-[156px] sm:h-[172px]',
    cards: 'h-[148px] sm:h-[164px]',
    split: 'h-[138px] sm:h-[152px]',
    compact: 'h-[92px] sm:h-[100px]',
  },
};

export function ResultStage({
  prediction,
  errorText,
  isThinking,
  thinkingStep,
  thinkingStepText,
  thinkingAnimStyle,
  stats,
  resultStyle,
  resultHeight,
  resultKey,
  disableGlow,
  logicConfig = DEFAULT_LOGIC_CONFIG,
}: ResultStageProps) {
  const minSessions = getEffectiveMinSessions(logicConfig);
  const isFixedMode = logicConfig.mode === 'fixed';
  const activeConfigKey = getActiveConfigKey(logicConfig);
  const isReady = stats.total >= minSessions;
  const progressRatio = Math.min(100, Math.round((stats.total / minSessions) * 100));
  const boxHeight = HEIGHT_CLASS[resultHeight][resultStyle];

  const lLeads = !!prediction && !isThinking && prediction.firstPercent > prediction.secondPercent;
  const hLeads = !!prediction && !isThinking && prediction.secondPercent > prediction.firstPercent;
  const delta = prediction ? Math.abs(prediction.firstPercent - prediction.secondPercent) : 0;

  const verdictLabel = isThinking
    ? thinkingStepText
    : errorText
      ? errorText
      : prediction
        ? lLeads
          ? `Ưu tiên L · chênh +${delta}%`
          : hLeads
            ? `Ưu tiên H · chênh +${delta}%`
            : 'Cân bằng 50 / 50'
        : isReady
          ? `Đã đủ ${minSessions} phiên · Nhấn Dự đoán`
          : `Cần thêm ${minSessions - stats.total} phiên để dự đoán`;

  const statusText = isThinking
    ? thinkingStepText
    : errorText
      ? errorText
      : prediction
        ? 'Tỷ lệ dự đoán tiếp theo'
        : isReady
          ? `Đủ ${minSessions} phiên · Nhấn Dự đoán`
          : `Cần thêm ${minSessions - stats.total} phiên nữa`;

  const streakText =
    stats.currentStreakToken && stats.currentStreakLength >= 2
      ? `${stats.currentStreakLength >= 4 ? 'Rồng ' : 'Chuỗi '}${stats.currentStreakToken}×${stats.currentStreakLength}`
      : '—';

  const footerStrip = resultStyle !== 'compact' && (
    <div className="relative z-10 flex h-8 shrink-0 items-center justify-between gap-2 overflow-hidden border-t border-[var(--border)] bg-[var(--grid-bg)]/60 px-3.5 font-mono-num text-[11px] text-[var(--text-muted)] sm:px-6">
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
          Bệt max{' '}
          <strong style={{ color: 'var(--low-top)' }}>{stats.maxLowStreak}</strong>/
          <strong style={{ color: 'var(--high-top)' }}>{stats.maxHighStreak}</strong>
        </span>
        {prediction && !isThinking && (
          <>
            <span aria-hidden="true" className="hidden text-[var(--text-subtle)] md:inline">
              ·
            </span>
            <span className="hidden md:inline">
              Độ lệch <strong style={{ color: 'var(--accent)' }}>+{delta}%</strong>
            </span>
          </>
        )}
      </div>
      <div className="flex shrink-0 items-center gap-2.5 whitespace-nowrap sm:gap-3.5">
        {isFixedMode && (
          <span
            className="rounded border px-1.5 py-0.5 text-[9px] font-bold uppercase tracking-wide"
            style={{
              borderColor: 'var(--accent)',
              color: 'var(--accent)',
              backgroundColor: 'var(--surface-2)',
            }}
            title={`Chế độ thử nghiệm: ${activeConfigKey}`}
          >
            EXP · {activeConfigKey}
          </span>
        )}
        <span className="hidden sm:inline">
          Rồng <strong className="text-[var(--text)]">{stats.dragonRuns}</strong>
        </span>
        <span aria-hidden="true" className="hidden text-[var(--text-subtle)] sm:inline">
          ·
        </span>
        <span
          className="min-w-[74px] text-right font-semibold"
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

  const thinkingOverlay = (
    <div className="flex h-full w-full items-center justify-center px-3 sm:px-6">
      <ThinkingVisual
        style={thinkingAnimStyle}
        stepText={thinkingStepText}
        stepIndex={thinkingStep}
        compact={resultStyle === 'compact'}
      />
    </div>
  );

  // 1) Compact strip
  if (resultStyle === 'compact') {
    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 items-center justify-between gap-3 overflow-hidden px-3.5 sm:gap-5 sm:px-6`}
      >
        {isThinking ? (
          thinkingOverlay
        ) : (
          <>
            <div
              key={resultKey}
              id="resultText"
              className={`flex min-w-0 flex-1 items-center gap-3 sm:gap-4 ${
                prediction || errorText ? 'anim-result-pop' : ''
              }`}
            >
              <span
                className="font-mono-num shrink-0 text-2xl font-extrabold leading-none sm:text-3xl"
                style={{ color: prediction ? 'var(--low-top)' : 'var(--text-subtle)' }}
              >
                {prediction ? `L ${prediction.firstText}` : 'L --%'}
              </span>

              <div className="flex min-w-0 flex-1 flex-col gap-1">
                <span className="truncate text-center text-[11px] font-semibold text-[var(--text-muted)] sm:text-xs">
                  {verdictLabel}
                </span>
                <div className="relative h-2.5 w-full overflow-hidden rounded-full bg-[var(--grid-bg)] sm:h-3">
                  {prediction ? (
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
                style={{ color: prediction ? 'var(--high-top)' : 'var(--text-subtle)' }}
              >
                {prediction ? `${prediction.secondText} H` : '--% H'}
              </span>
            </div>

            <div className="hidden shrink-0 items-center gap-2 md:flex">
              {isFixedMode && (
                <span
                  className="rounded border px-1.5 py-0.5 text-[9px] font-bold uppercase tracking-wide"
                  style={{
                    borderColor: 'var(--accent)',
                    color: 'var(--accent)',
                    backgroundColor: 'var(--surface-2)',
                  }}
                >
                  EXP
                </span>
              )}
              <span className="font-mono-num whitespace-nowrap text-xs text-[var(--text-muted)]">
                {stats.total} phiên · {stats.lowCount}L/{stats.highCount}H
              </span>
            </div>
          </>
        )}
      </section>
    );
  }

  // 2) NEW: Spotlight Wide Showcase
  if (resultStyle === 'spotlight') {
    const accentLead = lLeads
      ? 'var(--low)'
      : hLeads
        ? 'var(--high)'
        : 'var(--accent)';
    const leadBg = lLeads
      ? 'var(--low-soft)'
      : hLeads
        ? 'var(--high-soft)'
        : 'var(--surface-2)';

    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card relative flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        {!disableGlow && prediction && !isThinking && (
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-0"
            style={{
              background: lLeads
                ? 'radial-gradient(ellipse 60% 100% at 15% 40%, var(--low-glow), transparent 65%)'
                : hLeads
                  ? 'radial-gradient(ellipse 60% 100% at 85% 40%, var(--high-glow), transparent 65%)'
                  : 'radial-gradient(ellipse 65% 100% at 50% 40%, var(--accent-glow), transparent 65%)',
              opacity: 0.35,
            }}
          />
        )}

        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`relative z-10 flex min-h-0 flex-1 flex-col justify-center gap-2.5 px-4 sm:px-7 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          {isThinking ? (
            thinkingOverlay
          ) : (
            <>
              <div className="flex items-center justify-between gap-3">
                <div className="flex min-w-0 items-baseline gap-2.5 sm:gap-3.5">
                  <span
                    className="font-mono-num text-[34px] font-extrabold leading-none tracking-tight sm:text-[48px]"
                    style={{ color: prediction ? 'var(--low-top)' : 'var(--text-subtle)' }}
                  >
                    {prediction ? prediction.firstText : '--%'}
                  </span>
                  <div className="flex flex-col">
                    <span className="text-[11px] font-bold uppercase tracking-wider text-[var(--low-top)] sm:text-xs">
                      L · Thấp
                    </span>
                    <span className="font-mono-num text-[10px] text-[var(--text-muted)] sm:text-[11px]">
                      {stats.lowCount} lần · bệt {stats.maxLowStreak}
                    </span>
                  </div>
                </div>

                {/* Center spotlight verdict banner */}
                <div
                  className="hidden min-w-[200px] flex-col items-center justify-center rounded-xl border px-4 py-1.5 text-center md:flex"
                  style={{
                    backgroundColor: leadBg,
                    borderColor: prediction || errorText ? accentLead : 'var(--border)',
                  }}
                >
                  <span
                    className="text-xs font-extrabold tracking-wide"
                    style={{
                      color: errorText
                        ? 'var(--high-top)'
                        : prediction
                          ? lLeads
                            ? 'var(--low-top)'
                            : hLeads
                              ? 'var(--high-top)'
                              : 'var(--accent)'
                          : 'var(--text)',
                    }}
                  >
                    {verdictLabel}
                  </span>
                  <span className="font-mono-num mt-0.5 text-[10px] text-[var(--text-muted)]">
                    {prediction
                      ? `Tính từ ${stats.total} phiên lịch sử`
                      : `Tiến độ sẵn sàng ${progressRatio}%`}
                  </span>
                </div>

                <div className="flex min-w-0 items-baseline gap-2.5 sm:gap-3.5">
                  <div className="flex flex-col items-end">
                    <span className="text-[11px] font-bold uppercase tracking-wider text-[var(--high-top)] sm:text-xs">
                      H · Cao
                    </span>
                    <span className="font-mono-num text-[10px] text-[var(--text-muted)] sm:text-[11px]">
                      {stats.highCount} lần · bệt {stats.maxHighStreak}
                    </span>
                  </div>
                  <span
                    className="font-mono-num text-[34px] font-extrabold leading-none tracking-tight sm:text-[48px]"
                    style={{ color: prediction ? 'var(--high-top)' : 'var(--text-subtle)' }}
                  >
                    {prediction ? prediction.secondText : '--%'}
                  </span>
                </div>
              </div>

              {/* Mobile status line */}
              <div className="flex items-center justify-between text-[11px] md:hidden">
                <span
                  className="truncate font-bold"
                  style={{
                    color: errorText
                      ? 'var(--high-top)'
                      : prediction
                        ? lLeads
                          ? 'var(--low-top)'
                          : hLeads
                            ? 'var(--high-top)'
                            : 'var(--accent)'
                        : 'var(--text-muted)',
                  }}
                >
                  {verdictLabel}
                </span>
                <span className="font-mono-num shrink-0 text-[var(--text-muted)]">
                  {prediction ? `n=${stats.total}` : `${progressRatio}%`}
                </span>
              </div>

              {/* Wide calibrated split gauge */}
              <div className="relative h-4 w-full overflow-hidden rounded-full border border-[var(--border)] bg-[var(--grid-bg)] sm:h-5">
                {prediction ? (
                  <div className="flex h-full w-full">
                    <div
                      className="bar-transition flex h-full items-center pl-2.5 font-mono-num text-[10px] font-bold transition-all duration-300"
                      style={{
                        width: `${prediction.firstPercent}%`,
                        backgroundColor: 'var(--low)',
                        color: 'var(--low-text)',
                      }}
                    >
                      {prediction.firstPercent >= 22 ? `L ${prediction.firstText}` : ''}
                    </div>
                    <div
                      className="bar-transition flex h-full items-center justify-end pr-2.5 font-mono-num text-[10px] font-bold transition-all duration-300"
                      style={{
                        width: `${prediction.secondPercent}%`,
                        backgroundColor: 'var(--high)',
                        color: 'var(--high-text)',
                      }}
                    >
                      {prediction.secondPercent >= 22 ? `${prediction.secondText} H` : ''}
                    </div>
                  </div>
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
            </>
          )}
        </div>
        {footerStrip}
      </section>
    );
  }

  // 3) NEW: Detailed 3-Column Dashboard
  if (resultStyle === 'dashboard') {
    const lowShare =
      stats.total > 0 ? Math.round((stats.lowCount / stats.total) * 100) : 0;
    const highShare = stats.total > 0 ? 100 - lowShare : 0;

    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-h-0 flex-1 items-stretch gap-2.5 p-2.5 sm:gap-3.5 sm:p-3.5 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          {isThinking ? (
            thinkingOverlay
          ) : (
            <>
              {/* L Detail Box */}
              <div
                className="flex min-w-0 flex-1 flex-col justify-between rounded-xl border px-3 py-2 sm:px-4"
                style={{
                  backgroundColor: 'var(--low-soft)',
                  borderColor: lLeads ? 'var(--low)' : 'var(--border)',
                }}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[11px] font-bold uppercase tracking-wide text-[var(--low-top)]">
                    L · Thấp
                  </span>
                  <span className="font-mono-num text-[10px] text-[var(--text-muted)]">
                    {stats.lowCount}/{stats.total} ({lowShare}%)
                  </span>
                </div>
                <div
                  className="font-mono-num text-[28px] font-extrabold leading-none sm:text-[38px]"
                  style={{ color: prediction ? 'var(--low-top)' : 'var(--text-subtle)' }}
                >
                  {prediction ? prediction.firstText : '--%'}
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-[var(--grid-bg)]/80">
                  <div
                    className="bar-transition h-full rounded-full transition-all duration-300"
                    style={{
                      width: `${prediction ? prediction.firstPercent : lowShare}%`,
                      backgroundColor: 'var(--low)',
                    }}
                  />
                </div>
              </div>

              {/* Center Verdict & Telemetry Box */}
              <div className="hidden w-[210px] shrink-0 flex-col items-center justify-center rounded-xl border border-[var(--border)] bg-[var(--grid-bg)]/75 px-3 py-2 text-center md:flex">
                <span className="text-[10px] font-semibold uppercase tracking-wider text-[var(--text-subtle)]">
                  Trạng thái thông báo
                </span>
                <span
                  className="mt-1 truncate text-sm font-extrabold"
                  style={{
                    color: errorText
                      ? 'var(--high-top)'
                      : lLeads
                        ? 'var(--low-top)'
                        : hLeads
                          ? 'var(--high-top)'
                          : 'var(--accent)',
                  }}
                >
                  {verdictLabel}
                </span>
                <div className="mt-1.5 flex w-full items-center justify-between border-t border-[var(--border)] pt-1.5 font-mono-num text-[10px] text-[var(--text-muted)]">
                  <span>Bệt: {stats.maxLowStreak}/{stats.maxHighStreak}</span>
                  <span>Rồng: {stats.dragonRuns}</span>
                </div>
              </div>

              {/* H Detail Box */}
              <div
                className="flex min-w-0 flex-1 flex-col justify-between rounded-xl border px-3 py-2 sm:px-4"
                style={{
                  backgroundColor: 'var(--high-soft)',
                  borderColor: hLeads ? 'var(--high)' : 'var(--border)',
                }}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="font-mono-num text-[10px] text-[var(--text-muted)]">
                    {stats.highCount}/{stats.total} ({highShare}%)
                  </span>
                  <span className="text-[11px] font-bold uppercase tracking-wide text-[var(--high-top)]">
                    H · Cao
                  </span>
                </div>
                <div
                  className="font-mono-num text-right text-[28px] font-extrabold leading-none sm:text-[38px]"
                  style={{ color: prediction ? 'var(--high-top)' : 'var(--text-subtle)' }}
                >
                  {prediction ? prediction.secondText : '--%'}
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-[var(--grid-bg)]/80">
                  <div
                    className="bar-transition ml-auto h-full rounded-full transition-all duration-300"
                    style={{
                      width: `${prediction ? prediction.secondPercent : highShare}%`,
                      backgroundColor: 'var(--high)',
                    }}
                  />
                </div>
              </div>
            </>
          )}
        </div>
        {footerStrip}
      </section>
    );
  }

  // 4) NEW: Radial Donut Ring Gauge
  if (resultStyle === 'ring') {
    const r = 34;
    const circ = 2 * Math.PI * r;
    const lowPct = prediction ? prediction.firstPercent : progressRatio;
    const lowLen = (lowPct / 100) * circ;

    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-h-0 flex-1 items-center justify-between gap-3 px-4 sm:gap-6 sm:px-7 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          {isThinking ? (
            thinkingOverlay
          ) : (
            <>
              <div className="flex min-w-0 flex-1 flex-col items-start">
                <div className="flex items-center gap-1.5 text-[11px] font-bold text-[var(--low-top)] sm:text-xs">
                  <span className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: 'var(--low)' }} />
                  <span>L · Thấp</span>
                  {lLeads && <span className="hidden sm:inline">· Cao hơn</span>}
                </div>
                <div
                  className="font-mono-num mt-1 text-[32px] font-extrabold leading-none sm:text-[46px]"
                  style={{ color: prediction ? 'var(--low-top)' : 'var(--text-subtle)' }}
                >
                  {prediction ? prediction.firstText : '--%'}
                </div>
                <span className="mt-1 font-mono-num text-[10px] text-[var(--text-muted)] sm:text-[11px]">
                  {stats.lowCount} phiên · bệt {stats.maxLowStreak}
                </span>
              </div>

              {/* Center SVG Donut */}
              <div className="relative flex h-[84px] w-[84px] shrink-0 items-center justify-center sm:h-[94px] sm:w-[94px]">
                <svg viewBox="0 0 88 88" className="h-full w-full -rotate-90" aria-hidden="true">
                  <circle
                    cx="44"
                    cy="44"
                    r={r}
                    fill="none"
                    stroke={prediction ? 'var(--high)' : 'var(--grid-line-strong)'}
                    strokeWidth="9"
                  />
                  <circle
                    cx="44"
                    cy="44"
                    r={r}
                    fill="none"
                    stroke={prediction ? 'var(--low)' : isReady ? 'var(--accent)' : 'var(--text-subtle)'}
                    strokeWidth="9"
                    strokeDasharray={`${lowLen} ${circ}`}
                    strokeLinecap="round"
                    className="transition-all duration-300"
                  />
                </svg>
                <div className="absolute inset-0 flex flex-col items-center justify-center text-center">
                  <span
                    className="font-mono-num text-xs font-extrabold leading-none sm:text-sm"
                    style={{
                      color: errorText
                        ? 'var(--high-top)'
                        : prediction
                          ? lLeads
                            ? 'var(--low-top)'
                            : hLeads
                              ? 'var(--high-top)'
                              : 'var(--accent)'
                          : 'var(--text)',
                    }}
                  >
                    {errorText ? '!' : prediction ? (delta === 0 ? '50/50' : `+${delta}%`) : `${stats.total}/${minSessions}`}
                  </span>
                  <span className="mt-0.5 text-[9px] font-semibold uppercase text-[var(--text-subtle)]">
                    {prediction ? (lLeads ? 'Nghiêng L' : hLeads ? 'Nghiêng H' : 'Cân bằng') : 'Tiến độ'}
                  </span>
                </div>
              </div>

              <div className="flex min-w-0 flex-1 flex-col items-end">
                <div className="flex items-center gap-1.5 text-[11px] font-bold text-[var(--high-top)] sm:text-xs">
                  {hLeads && <span className="hidden sm:inline">Cao hơn ·</span>}
                  <span>H · Cao</span>
                  <span className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: 'var(--high)' }} />
                </div>
                <div
                  className="font-mono-num mt-1 text-[32px] font-extrabold leading-none sm:text-[46px]"
                  style={{ color: prediction ? 'var(--high-top)' : 'var(--text-subtle)' }}
                >
                  {prediction ? prediction.secondText : '--%'}
                </div>
                <span className="mt-1 font-mono-num text-[10px] text-[var(--text-muted)] sm:text-[11px]">
                  {stats.highCount} phiên · bệt {stats.maxHighStreak}
                </span>
              </div>
            </>
          )}
        </div>
        {footerStrip}
      </section>
    );
  }

  // 5) NEW: Spacious Editorial Wide Typography
  if (resultStyle === 'editorial') {
    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-h-0 flex-1 flex-col justify-center gap-2 px-4 sm:px-7 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          {isThinking ? (
            thinkingOverlay
          ) : (
            <>
              <div className="flex items-center justify-between gap-2 border-b border-[var(--border)] pb-1.5 text-[11px] sm:text-xs">
                <span className="font-bold uppercase tracking-widest text-[var(--text-subtle)]">
                  Thông báo dự đoán
                </span>
                <span
                  className="truncate font-bold"
                  style={{
                    color: errorText
                      ? 'var(--high-top)'
                      : prediction
                        ? lLeads
                          ? 'var(--low-top)'
                          : hLeads
                            ? 'var(--high-top)'
                            : 'var(--accent)'
                        : 'var(--text-muted)',
                  }}
                >
                  {verdictLabel}
                </span>
              </div>

              <div className="grid grid-cols-[1fr_auto_1fr] items-center gap-3 sm:gap-6">
                <div className="flex items-baseline justify-between gap-2">
                  <span className="text-xs font-bold text-[var(--low-top)] sm:text-sm">
                    Thấp (L)
                  </span>
                  <span
                    className="font-mono-num text-[34px] font-extrabold leading-none tracking-tight sm:text-[50px]"
                    style={{ color: prediction ? 'var(--low-top)' : 'var(--text-subtle)' }}
                  >
                    {prediction ? prediction.firstText : '--%'}
                  </span>
                </div>

                <div
                  aria-hidden="true"
                  className="h-10 w-px bg-[var(--border-strong)] sm:h-12"
                />

                <div className="flex items-baseline justify-between gap-2">
                  <span
                    className="font-mono-num text-[34px] font-extrabold leading-none tracking-tight sm:text-[50px]"
                    style={{ color: prediction ? 'var(--high-top)' : 'var(--text-subtle)' }}
                  >
                    {prediction ? prediction.secondText : '--%'}
                  </span>
                  <span className="text-xs font-bold text-[var(--high-top)] sm:text-sm">
                    Cao (H)
                  </span>
                </div>
              </div>
            </>
          )}
        </div>
        {footerStrip}
      </section>
    );
  }

  // 6) Split Full-Width Versus Bar
  if (resultStyle === 'split') {
    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-h-0 flex-1 flex-col justify-center gap-2 px-4 sm:px-6 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          {isThinking ? (
            thinkingOverlay
          ) : (
            <>
              <div className="flex items-center justify-between text-[11px] font-semibold sm:text-xs">
                <span className="text-[var(--low-top)]">L · Thấp ({stats.lowCount})</span>
                <span
                  className="truncate px-2 font-bold"
                  style={{
                    color: errorText ? 'var(--high-top)' : 'var(--text-muted)',
                  }}
                >
                  {verdictLabel}
                </span>
                <span className="text-[var(--high-top)]">({stats.highCount}) H · Cao</span>
              </div>

              <div className="relative flex h-12 w-full overflow-hidden rounded-xl border border-[var(--border)] bg-[var(--grid-bg)] sm:h-14">
                {prediction ? (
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
            </>
          )}
        </div>
        {footerStrip}
      </section>
    );
  }

  // 7) Two Symmetric Elevated Cards
  if (resultStyle === 'cards') {
    return (
      <section
        aria-label="Kết quả dự đoán"
        className={`surface-card flex ${boxHeight} shrink-0 flex-col justify-between overflow-hidden`}
      >
        <div
          key={isThinking ? 'thinking' : resultKey}
          id="resultText"
          className={`flex min-h-0 flex-1 items-stretch gap-2.5 p-2.5 sm:gap-4 sm:px-5 sm:py-3 ${
            !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
          }`}
        >
          {isThinking ? (
            thinkingOverlay
          ) : (
            <>
              <div
                className="flex flex-1 items-center justify-between rounded-xl border px-3.5 sm:px-6"
                style={{
                  backgroundColor: 'var(--low-soft)',
                  borderColor: lLeads ? 'var(--low)' : 'var(--border)',
                }}
              >
                <div className="flex flex-col">
                  <span className="text-xs font-bold text-[var(--low-top)] sm:text-sm">
                    L · Thấp
                  </span>
                  <span className="font-mono-num text-[10px] text-[var(--text-muted)] sm:text-[11px]">
                    {lLeads ? `Cao hơn +${delta}%` : `${stats.lowCount} phiên · bệt ${stats.maxLowStreak}`}
                  </span>
                </div>
                <span
                  className="font-mono-num text-3xl font-extrabold leading-none sm:text-5xl"
                  style={{ color: prediction ? 'var(--low-top)' : 'var(--text-subtle)' }}
                >
                  {prediction ? prediction.firstText : '--%'}
                </span>
              </div>

              <div
                className="flex flex-1 items-center justify-between rounded-xl border px-3.5 sm:px-6"
                style={{
                  backgroundColor: 'var(--high-soft)',
                  borderColor: hLeads ? 'var(--high)' : 'var(--border)',
                }}
              >
                <span
                  className="font-mono-num text-3xl font-extrabold leading-none sm:text-5xl"
                  style={{ color: prediction ? 'var(--high-top)' : 'var(--text-subtle)' }}
                >
                  {prediction ? prediction.secondText : '--%'}
                </span>
                <div className="flex flex-col items-end">
                  <span className="text-xs font-bold text-[var(--high-top)] sm:text-sm">
                    H · Cao
                  </span>
                  <span className="font-mono-num text-[10px] text-[var(--text-muted)] sm:text-[11px]">
                    {errorText ? 'Thiếu phiên' : hLeads ? `Cao hơn +${delta}%` : `${stats.highCount} phiên · bệt ${stats.maxHighStreak}`}
                  </span>
                </div>
              </div>
            </>
          )}
        </div>
        {footerStrip}
      </section>
    );
  }

  // 8) Default: Hero Scoreboard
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
              opacity: lLeads ? 0.42 : prediction.firstPercent === prediction.secondPercent ? 0.18 : 0.08,
            }}
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-y-0 right-0 w-1/2"
            style={{
              background:
                'radial-gradient(ellipse 85% 110% at 85% 45%, var(--high-glow), transparent 68%)',
              opacity: hLeads ? 0.42 : prediction.firstPercent === prediction.secondPercent ? 0.18 : 0.08,
            }}
          />
        </>
      )}

      <div
        key={isThinking ? 'thinking' : resultKey}
        id="resultText"
        className={`relative z-10 flex min-h-0 flex-1 items-center gap-3 px-4 sm:gap-6 sm:px-7 ${
          !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
        }`}
      >
        {isThinking ? (
          thinkingOverlay
        ) : (
          <>
            <div className="flex w-[94px] shrink-0 flex-col items-start justify-center sm:w-[178px]">
              <div className="flex items-center gap-1.5 whitespace-nowrap text-[10px] font-semibold tracking-wide sm:text-xs">
                <span
                  className="inline-block h-2 w-2 rounded-full"
                  style={{ backgroundColor: 'var(--low)' }}
                />
                <span className="text-[var(--text-muted)]">L · Thấp</span>
                {lLeads && (
                  <span className="hidden font-bold sm:inline" style={{ color: 'var(--low-top)' }}>
                    · Cao hơn
                  </span>
                )}
              </div>
              <div
                className="font-mono-num mt-0.5 text-[34px] font-extrabold leading-none tracking-tight sm:text-[48px]"
                style={{
                  color: prediction ? 'var(--low-top)' : 'var(--text-subtle)',
                }}
              >
                {prediction ? prediction.firstText : '--%'}
              </div>
            </div>

            <div className="flex min-w-0 flex-1 flex-col justify-center gap-2">
              <div className="flex h-4 items-center justify-center gap-2 overflow-hidden text-[11px] font-semibold sm:text-xs">
                <span
                  className="truncate whitespace-nowrap"
                  style={{ color: errorText ? 'var(--high-top)' : 'var(--text-muted)' }}
                >
                  {statusText}
                </span>
              </div>

              <div className="relative h-3.5 w-full overflow-hidden rounded-full border border-[var(--border)] bg-[var(--grid-bg)] sm:h-[20px]">
                {prediction ? (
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

            <div className="flex w-[94px] shrink-0 flex-col items-end justify-center sm:w-[178px]">
              <div className="flex items-center gap-1.5 whitespace-nowrap text-[10px] font-semibold tracking-wide sm:text-xs">
                {hLeads && (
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
                className="font-mono-num mt-0.5 text-[34px] font-extrabold leading-none tracking-tight sm:text-[48px]"
                style={{
                  color: prediction ? 'var(--high-top)' : 'var(--text-subtle)',
                }}
              >
                {prediction ? prediction.secondText : '--%'}
              </div>
            </div>
          </>
        )}
      </div>

      {footerStrip}
    </section>
  );
}
