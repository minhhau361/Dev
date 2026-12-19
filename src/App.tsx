import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  Dices,
  LayoutGrid,
  Loader2,
  Settings,
  Trash2,
  Undo2,
} from 'lucide-react';
import { BeadPlateBoard } from './components/BeadPlateBoard';
import { BigRoadBoard } from './components/BigRoadBoard';
import { HistoryBeadStrip } from './components/HistoryBeadStrip';
import { SettingsView } from './components/SettingsView';
import { MIN_SESSIONS, predict, Prediction } from './predictionEngine';
import { computeStats, extractValidTokens, splitRawHistory } from './roadLogic';
import { DEFAULT_SETTINGS, THEMES } from './themes';
import { AppSettings, TabId, Token } from './types';

const SETTINGS_KEY = 'testlogic_settings_v1';
const HISTORY_KEY = 'testlogic_history_v1';

const THINKING_STEPS = [
  'Đang quét chuỗi phiên L/H...',
  'Đang đối chiếu bệt & đuôi rồng...',
  'Đang tính toán tỷ lệ chia nguyên...',
];

function loadSettings(): AppSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<AppSettings>;
    const validTheme = THEMES.some((t) => t.id === parsed.theme)
      ? parsed.theme!
      : DEFAULT_SETTINGS.theme;
    const validSize =
      parsed.boardSize === 'auto' ||
      parsed.boardSize === 'compact' ||
      parsed.boardSize === 'regular' ||
      parsed.boardSize === 'large'
        ? parsed.boardSize
        : DEFAULT_SETTINGS.boardSize;
    return {
      theme: validTheme,
      animations:
        typeof parsed.animations === 'boolean'
          ? parsed.animations
          : DEFAULT_SETTINGS.animations,
      showBeadIndex:
        typeof parsed.showBeadIndex === 'boolean'
          ? parsed.showBeadIndex
          : DEFAULT_SETTINGS.showBeadIndex,
      showBigRoad:
        typeof parsed.showBigRoad === 'boolean'
          ? parsed.showBigRoad
          : DEFAULT_SETTINGS.showBigRoad,
      showBeadPlate:
        typeof parsed.showBeadPlate === 'boolean'
          ? parsed.showBeadPlate
          : DEFAULT_SETTINGS.showBeadPlate,
      simulateThinking:
        typeof parsed.simulateThinking === 'boolean'
          ? parsed.simulateThinking
          : DEFAULT_SETTINGS.simulateThinking,
      boardSize: validSize,
    };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadTokens(): Token[] {
  try {
    const raw = localStorage.getItem(HISTORY_KEY);
    if (!raw) return [];
    const { tokens } = extractValidTokens(splitRawHistory(raw));
    return tokens;
  } catch {
    return [];
  }
}

export default function App() {
  const [activeTab, setActiveTab] = useState<TabId>('board');
  const [settings, setSettings] = useState<AppSettings>(loadSettings);
  const [tokens, setTokens] = useState<Token[]>(loadTokens);
  const [prediction, setPrediction] = useState<Prediction | null>(null);
  const [errorText, setErrorText] = useState<string | null>(null);
  const [isThinking, setIsThinking] = useState(false);
  const [thinkingStep, setThinkingStep] = useState(0);
  const [resultKey, setResultKey] = useState(0);

  const thinkingTimerRef = useRef<number | null>(null);
  const stepIntervalRef = useRef<number | null>(null);

  const clearThinkingTimers = useCallback(() => {
    if (thinkingTimerRef.current !== null) {
      window.clearTimeout(thinkingTimerRef.current);
      thinkingTimerRef.current = null;
    }
    if (stepIntervalRef.current !== null) {
      window.clearInterval(stepIntervalRef.current);
      stepIntervalRef.current = null;
    }
  }, []);

  useEffect(() => () => clearThinkingTimers(), [clearThinkingTimers]);

  const currentTheme = useMemo(
    () => THEMES.find((t) => t.id === settings.theme) ?? THEMES[0],
    [settings.theme]
  );

  const effectiveAnimations = settings.animations && !currentTheme.forceNoMotion;

  // Sync theme, animation flag, and Android status-bar theme-color meta
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', settings.theme);
    document.documentElement.setAttribute(
      'data-animations',
      effectiveAnimations ? 'on' : 'off'
    );
    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', currentTheme.preview.bg);
    try {
      localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage quota issues
    }
  }, [settings, currentTheme, effectiveAnimations]);

  useEffect(() => {
    try {
      localStorage.setItem(HISTORY_KEY, tokens.join(','));
    } catch {
      // Ignore storage quota issues
    }
  }, [tokens]);

  const stats = useMemo(() => computeStats(tokens), [tokens]);

  const appendToken = useCallback(
    (token: Token) => {
      if (isThinking) return;
      setTokens((prev) => [...prev, token]);
      setErrorText(null);
    },
    [isThinking]
  );

  const handleUndo = useCallback(() => {
    if (isThinking) return;
    setTokens((prev) => (prev.length === 0 ? prev : prev.slice(0, -1)));
    setErrorText(null);
  }, [isThinking]);

  const handleClear = useCallback(() => {
    clearThinkingTimers();
    setIsThinking(false);
    setTokens([]);
    setPrediction(null);
    setErrorText(null);
    setResultKey((k) => k + 1);
  }, [clearThinkingTimers]);

  const handlePredict = useCallback(() => {
    if (isThinking) return;
    clearThinkingTimers();

    if (tokens.length < MIN_SESSIONS) {
      setPrediction(null);
      setErrorText(`Cần ít nhất ${MIN_SESSIONS} phiên.`);
      setResultKey((k) => k + 1);
      return;
    }

    const executePrediction = () => {
      const nextPred = predict(tokens);
      setErrorText(null);
      setPrediction(nextPred);
      setIsThinking(false);
      setResultKey((k) => k + 1);
    };

    if (settings.simulateThinking) {
      setIsThinking(true);
      setErrorText(null);
      setThinkingStep(0);
      stepIntervalRef.current = window.setInterval(() => {
        setThinkingStep((s) => (s + 1) % THINKING_STEPS.length);
      }, 480);
      thinkingTimerRef.current = window.setTimeout(() => {
        clearThinkingTimers();
        executePrediction();
      }, 1450);
    } else {
      executePrediction();
    }
  }, [isThinking, clearThinkingTimers, tokens, settings.simulateThinking]);

  useEffect(() => {
    if (activeTab !== 'board') return;
    const onKeyDown = (e: KeyboardEvent) => {
      const target = e.target as HTMLElement | null;
      if (
        target &&
        (target.tagName === 'TEXTAREA' ||
          target.tagName === 'INPUT' ||
          target.isContentEditable)
      ) {
        return;
      }
      if (e.metaKey || e.ctrlKey || e.altKey) return;

      const key = e.key.toLowerCase();
      if (key === 'l') {
        e.preventDefault();
        appendToken('L');
      } else if (key === 'h') {
        e.preventDefault();
        appendToken('H');
      } else if (key === 'backspace') {
        e.preventDefault();
        handleUndo();
      } else if (key === 'enter') {
        e.preventDefault();
        handlePredict();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [activeTab, appendToken, handleUndo, handlePredict]);

  const progressRatio = Math.min(100, Math.round((tokens.length / MIN_SESSIONS) * 100));
  const isReady = tokens.length >= MIN_SESSIONS;
  const bothBoardsHidden = !settings.showBigRoad && !settings.showBeadPlate;

  return (
    <div className="flex h-dvh w-full flex-col overflow-hidden text-[var(--text)]">
      {/* Compact Top Bar with App Icon & Android safe-area support */}
      <header className="safe-top shrink-0 border-b border-[var(--border)] bg-[var(--bg)]/95 backdrop-blur-md">
        <div className="mx-auto flex h-12 max-w-6xl items-center justify-between gap-3 px-3 sm:h-[52px] sm:px-5">
          <button
            type="button"
            onClick={() => setActiveTab('board')}
            className="font-display inline-flex shrink-0 cursor-pointer items-center gap-2 whitespace-nowrap text-base font-extrabold tracking-tight text-[var(--text)] focus-visible:outline-2 focus-visible:outline-[var(--accent)] sm:text-lg"
          >
            <img
              src="/app-icon.jpg"
              alt=""
              width={26}
              height={26}
              referrerPolicy="no-referrer"
              className="h-[26px] w-[26px] shrink-0 rounded-lg border border-[var(--border-strong)] object-cover"
            />
            {currentTheme.promptLabel ? (
              <span>
                <span style={{ color: 'var(--accent)' }}>
                  {currentTheme.promptLabel}{' '}
                </span>
                TestLogic
              </span>
            ) : (
              'TestLogic'
            )}
          </button>

          <div className="flex shrink-0 items-center gap-2 sm:gap-3">
            <nav
              aria-label="Điều hướng chính"
              className="flex shrink-0 items-center gap-0.5 rounded-lg border border-[var(--border)] bg-[var(--surface)] p-0.5"
            >
              <button
                type="button"
                onClick={() => setActiveTab('board')}
                aria-current={activeTab === 'board' ? 'page' : undefined}
                className="inline-flex cursor-pointer items-center gap-1 whitespace-nowrap rounded-md px-2.5 py-1 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                style={{
                  backgroundColor:
                    activeTab === 'board' ? 'var(--accent)' : 'transparent',
                  color:
                    activeTab === 'board'
                      ? 'var(--accent-text)'
                      : 'var(--text-muted)',
                }}
              >
                <LayoutGrid className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                <span>Bảng cầu</span>
              </button>
              <button
                type="button"
                onClick={() => setActiveTab('settings')}
                aria-current={activeTab === 'settings' ? 'page' : undefined}
                className="inline-flex cursor-pointer items-center gap-1 whitespace-nowrap rounded-md px-2.5 py-1 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                style={{
                  backgroundColor:
                    activeTab === 'settings' ? 'var(--accent)' : 'transparent',
                  color:
                    activeTab === 'settings'
                      ? 'var(--accent-text)'
                      : 'var(--text-muted)',
                }}
              >
                <Settings className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                <span>Cài đặt</span>
              </button>
            </nav>
          </div>
        </div>
      </header>

      {/* Main Content */}
      {activeTab === 'settings' ? (
        <main className="board-scroll safe-bottom min-h-0 flex-1 overflow-y-auto overflow-x-hidden">
          <div className="mx-auto w-full max-w-5xl px-3 py-4 sm:px-5 sm:py-5">
            <SettingsView settings={settings} onChange={setSettings} />
          </div>
        </main>
      ) : (
        <main className="safe-bottom mx-auto flex min-h-0 w-full max-w-6xl flex-1 flex-col gap-2 overflow-hidden px-3 py-2 sm:gap-2.5 sm:px-5 sm:py-2.5">
          {/* Prominent Full-Width Fixed-Height Hero Result Stage (zero layout shift) */}
          <section
            aria-label="Kết quả dự đoán"
            className="surface-card relative flex h-[112px] shrink-0 flex-col justify-between overflow-hidden sm:h-[124px]"
          >
            {/* Subtle directional ambient glow behind the leading side (hidden in Lite 60fps) */}
            {prediction && !isThinking && settings.theme !== 'lite' && (
              <>
                <div
                  aria-hidden="true"
                  className="pointer-events-none absolute inset-y-0 left-0 w-1/2 transition-opacity duration-300"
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
                  className="pointer-events-none absolute inset-y-0 right-0 w-1/2 transition-opacity duration-300"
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

            {/* Main Scoreboard Row */}
            <div
              key={isThinking ? 'thinking' : resultKey}
              id="resultText"
              className={`relative z-10 flex min-h-0 flex-1 items-center gap-3 px-3.5 sm:gap-6 sm:px-6 ${
                !isThinking && (prediction || errorText) ? 'anim-result-pop' : ''
              }`}
            >
              {/* Left Hero Readout: L */}
              <div className="flex w-[88px] shrink-0 flex-col items-start justify-center sm:w-[172px]">
                <div className="flex items-center gap-1.5 text-[10px] font-semibold tracking-wide sm:text-xs">
                  <span
                    className="inline-block h-2 w-2 rounded-full"
                    style={{ backgroundColor: 'var(--low)' }}
                  />
                  <span className="text-[var(--text-muted)]">L · Thấp</span>
                  {prediction &&
                    !isThinking &&
                    prediction.firstPercent > prediction.secondPercent && (
                      <span
                        className="hidden font-bold sm:inline"
                        style={{ color: 'var(--low-top)' }}
                      >
                        · Cao hơn
                      </span>
                    )}
                </div>
                <div
                  className="font-mono-num mt-0.5 text-[32px] font-extrabold leading-none tracking-tight sm:text-[46px]"
                  style={{
                    color:
                      prediction && !isThinking
                        ? 'var(--low-top)'
                        : 'var(--text-subtle)',
                  }}
                >
                  {prediction && !isThinking ? prediction.firstText : '--%'}
                </div>
              </div>

              {/* Center Wide Gauge / Status / Thinking Stage */}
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
                      <span className="truncate whitespace-nowrap">
                        {THINKING_STEPS[thinkingStep]}
                      </span>
                    </div>
                  ) : errorText ? (
                    <span
                      className="truncate whitespace-nowrap font-bold"
                      style={{ color: 'var(--high-top)' }}
                    >
                      {errorText}
                    </span>
                  ) : prediction ? (
                    <span className="truncate whitespace-nowrap text-[var(--text-muted)]">
                      Tỷ lệ dự đoán tiếp theo
                    </span>
                  ) : (
                    <span className="truncate whitespace-nowrap text-[var(--text-muted)]">
                      {isReady
                        ? 'Đủ 10 phiên · Nhấn Dự đoán'
                        : `Cần thêm ${MIN_SESSIONS - tokens.length} phiên nữa`}
                    </span>
                  )}
                </div>

                {/* Sculpted Full-Width Gauge Track */}
                <div className="relative h-3.5 w-full overflow-hidden rounded-full border border-[var(--border)] bg-[var(--grid-bg)] sm:h-[18px]">
                  {isThinking ? (
                    <div
                      className="anim-thinking-bar absolute inset-y-0 left-0 w-1/2 rounded-full"
                      style={{
                        background:
                          'linear-gradient(90deg, transparent, var(--accent), transparent)',
                      }}
                    />
                  ) : prediction ? (
                    <>
                      <div className="flex h-full w-full">
                        <div
                          className="bar-transition relative h-full transition-all duration-300"
                          style={{
                            width: `${prediction.firstPercent}%`,
                            background:
                              'linear-gradient(180deg, var(--low-top) 0%, var(--low) 65%, var(--low-lip) 100%)',
                          }}
                        />
                        <div
                          className="bar-transition relative h-full transition-all duration-300"
                          style={{
                            width: `${prediction.secondPercent}%`,
                            background:
                              'linear-gradient(180deg, var(--high-top) 0%, var(--high) 65%, var(--high-lip) 100%)',
                          }}
                        />
                      </div>
                      {/* Subtle specular highlight stripe */}
                      <div
                        aria-hidden="true"
                        className="pointer-events-none absolute inset-x-0 top-0 h-[35%] bg-white/18"
                      />
                    </>
                  ) : (
                    <div
                      className="bar-transition h-full rounded-full transition-all duration-300"
                      style={{
                        width: `${progressRatio}%`,
                        backgroundColor: isReady
                          ? 'var(--accent)'
                          : 'var(--text-subtle)',
                        opacity: isReady ? 0.9 : 0.45,
                      }}
                    />
                  )}
                  {/* Crisp center 50% marker notch */}
                  <div
                    aria-hidden="true"
                    className="pointer-events-none absolute inset-y-0 left-1/2 w-[2px] -translate-x-1/2 bg-black/55"
                  />
                </div>
              </div>

              {/* Right Hero Readout: H */}
              <div className="flex w-[88px] shrink-0 flex-col items-end justify-center sm:w-[172px]">
                <div className="flex items-center gap-1.5 text-[10px] font-semibold tracking-wide sm:text-xs">
                  {prediction &&
                    !isThinking &&
                    prediction.secondPercent > prediction.firstPercent && (
                      <span
                        className="hidden font-bold sm:inline"
                        style={{ color: 'var(--high-top)' }}
                      >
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
                    color:
                      prediction && !isThinking
                        ? 'var(--high-top)'
                        : 'var(--text-subtle)',
                  }}
                >
                  {prediction && !isThinking ? prediction.secondText : '--%'}
                </div>
              </div>
            </div>

            {/* Bottom Hairline Stats Strip (full width, fixed 28px height, zero shift) */}
            <div className="relative z-10 flex h-7 shrink-0 items-center justify-between gap-2 overflow-hidden border-t border-[var(--border)] bg-[var(--grid-bg)]/55 px-3.5 font-mono-num text-[11px] text-[var(--text-muted)] sm:px-6">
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
                  <strong style={{ color: 'var(--low-top)' }}>{stats.maxLowStreak}</strong>
                  {' / '}
                  <strong style={{ color: 'var(--high-top)' }}>{stats.maxHighStreak}</strong>
                </span>
              </div>

              <div className="flex shrink-0 items-center gap-2.5 whitespace-nowrap sm:gap-4">
                <span className="hidden sm:inline">
                  Cầu rồng <strong className="text-[var(--text)]">{stats.dragonRuns}</strong>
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
                  {stats.currentStreakToken && stats.currentStreakLength >= 2
                    ? `${stats.currentStreakLength >= 4 ? 'Rồng ' : 'Chuỗi '}${stats.currentStreakToken}×${stats.currentStreakLength}`
                    : '—'}
                </span>
              </div>
            </div>
          </section>

          {/* Fixed-Height Horizontal Bead History Strip */}
          <HistoryBeadStrip
            tokens={tokens}
            showBeadIndex={settings.showBeadIndex}
            animations={effectiveAnimations}
            compact={!bothBoardsHidden && settings.showBigRoad && settings.showBeadPlate}
          />

          {/* Auto-Scaling Boards Stage */}
          <div className="flex min-h-0 flex-1 flex-col gap-2 overflow-hidden sm:gap-2.5">
            {settings.showBigRoad && (
              <BigRoadBoard
                tokens={tokens}
                boardSize={settings.boardSize}
                animations={effectiveAnimations}
              />
            )}

            {settings.showBeadPlate && (
              <BeadPlateBoard
                tokens={tokens}
                boardSize={settings.boardSize}
                showBeadIndex={settings.showBeadIndex}
                animations={effectiveAnimations}
              />
            )}

            {bothBoardsHidden && (
              <div className="surface-card flex flex-1 flex-col items-center justify-center gap-2.5 px-4 text-center">
                <p className="text-sm font-medium text-[var(--text-muted)]">
                  Cả Bảng Đường Rồng và Bảng Hạt đang được tắt trong Cài đặt.
                </p>
                <button
                  type="button"
                  onClick={() => setActiveTab('settings')}
                  className="btn-3d btn-3d-neutral px-4 py-2 text-xs"
                >
                  <Settings className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Mở Cài đặt</span>
                </button>
              </div>
            )}
          </div>

          {/* Ergonomic Phone & iPad 3D Control Dock
              - Phone (< sm): Tall L | H primary row + Undo | Clear | Predict bottom row
              - iPad / Desktop (>= sm): Two-thumb layout — [Thêm L] [Hoàn tác] [Dự đoán] [Xóa] [Thêm H] */}
          <section
            aria-label="Bảng điều khiển 3D"
            className="surface-card shrink-0 px-3 py-2.5 sm:px-4 sm:py-3"
          >
            {/* Mobile thumb layout */}
            <div className="flex flex-col gap-2.5 pb-1 sm:hidden">
              <div className="grid grid-cols-2 gap-3">
                <button
                  type="button"
                  onClick={() => appendToken('L')}
                  disabled={isThinking}
                  className="btn-3d btn-3d-low h-[60px] flex-col gap-0.5 whitespace-nowrap"
                >
                  <span className="text-xl font-extrabold leading-none">Thêm L</span>
                  <span className="font-mono-num text-[10px] font-semibold opacity-80">
                    Thấp
                  </span>
                </button>

                <button
                  type="button"
                  onClick={() => appendToken('H')}
                  disabled={isThinking}
                  className="btn-3d btn-3d-high h-[60px] flex-col gap-0.5 whitespace-nowrap"
                >
                  <span className="text-xl font-extrabold leading-none">Thêm H</span>
                  <span className="font-mono-num text-[10px] font-semibold opacity-80">
                    Cao
                  </span>
                </button>
              </div>

              <div className="grid grid-cols-12 gap-2.5">
                <button
                  type="button"
                  onClick={handleUndo}
                  disabled={tokens.length === 0 || isThinking}
                  className="btn-3d btn-3d-neutral col-span-4 h-[48px] whitespace-nowrap px-2 text-xs"
                >
                  <Undo2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                  <span>Hoàn tác</span>
                </button>

                <button
                  type="button"
                  onClick={handleClear}
                  disabled={tokens.length === 0 && !prediction && !errorText}
                  className="btn-3d btn-3d-neutral col-span-3 h-[48px] whitespace-nowrap px-2 text-xs"
                  title="Xóa toàn bộ phiên"
                  aria-label="Xóa toàn bộ phiên"
                >
                  <Trash2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                  <span>Xóa</span>
                </button>

                <button
                  type="button"
                  onClick={handlePredict}
                  disabled={isThinking}
                  className="btn-3d btn-3d-accent col-span-5 h-[48px] whitespace-nowrap px-2 text-sm"
                >
                  {isThinking ? (
                    <>
                      <Loader2 className="h-4 w-4 shrink-0 animate-spin" aria-hidden="true" />
                      <span>Đang nghĩ...</span>
                    </>
                  ) : (
                    <>
                      <Dices className="h-4 w-4 shrink-0" aria-hidden="true" />
                      <span>Dự đoán</span>
                    </>
                  )}
                </button>
              </div>
            </div>

            {/* iPad & Desktop ergonomic two-thumb layout: L on left edge, H on right edge, actions centered */}
            <div className="hidden grid-cols-12 items-stretch gap-3 pb-1 sm:grid">
              <button
                type="button"
                onClick={() => appendToken('L')}
                disabled={isThinking}
                className="btn-3d btn-3d-low col-span-3 h-[64px] flex-col gap-0.5 whitespace-nowrap"
              >
                <span className="text-xl font-extrabold leading-none">Thêm L</span>
                <span className="font-mono-num text-[11px] font-semibold opacity-80">
                  Thấp · Phím L
                </span>
              </button>

              <button
                type="button"
                onClick={handleUndo}
                disabled={tokens.length === 0 || isThinking}
                className="btn-3d btn-3d-neutral col-span-2 h-[64px] flex-col gap-0.5 whitespace-nowrap px-2 text-xs"
              >
                <Undo2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                <span>Hoàn tác</span>
              </button>

              <button
                type="button"
                onClick={handlePredict}
                disabled={isThinking}
                className="btn-3d btn-3d-accent col-span-2 h-[64px] flex-col gap-0.5 whitespace-nowrap px-2 text-sm md:text-base"
              >
                {isThinking ? (
                  <>
                    <Loader2 className="h-4 w-4 shrink-0 animate-spin" aria-hidden="true" />
                    <span className="text-xs">Đang nghĩ</span>
                  </>
                ) : (
                  <>
                    <Dices className="h-5 w-5 shrink-0" aria-hidden="true" />
                    <span>Dự đoán</span>
                  </>
                )}
              </button>

              <button
                type="button"
                onClick={handleClear}
                disabled={tokens.length === 0 && !prediction && !errorText}
                className="btn-3d btn-3d-neutral col-span-2 h-[64px] flex-col gap-0.5 whitespace-nowrap px-2 text-xs"
                title="Xóa toàn bộ phiên"
                aria-label="Xóa toàn bộ phiên"
              >
                <Trash2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                <span>Xóa tất cả</span>
              </button>

              <button
                type="button"
                onClick={() => appendToken('H')}
                disabled={isThinking}
                className="btn-3d btn-3d-high col-span-3 h-[64px] flex-col gap-0.5 whitespace-nowrap"
              >
                <span className="text-xl font-extrabold leading-none">Thêm H</span>
                <span className="font-mono-num text-[11px] font-semibold opacity-80">
                  Cao · Phím H
                </span>
              </button>
            </div>
          </section>

          {/* Compact single-line disclaimer */}
          <footer className="h-4 shrink-0 truncate text-center text-[10px] leading-4 text-[var(--text-subtle)] sm:text-[11px]">
            Chỉ dùng để kiểm chứng logic · Không phải AI · Không đảm bảo thắng cược
          </footer>
        </main>
      )}
    </div>
  );
}
