import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  Dices,
  LayoutGrid,
  Loader2,
  Settings,
  Trash2,
  Undo2,
} from 'lucide-react';
import { AppIconMark } from './components/AppIconMark';
import { BeadPlateBoard } from './components/BeadPlateBoard';
import { BigRoadBoard } from './components/BigRoadBoard';
import { HistoryBeadStrip } from './components/HistoryBeadStrip';
import { LaunchSplash } from './components/LaunchSplash';
import { ResultStage } from './components/ResultStage';
import { SettingsView } from './components/SettingsView';
import {
  getEffectiveMinSessions,
  LogicConfig,
  Prediction,
  predictWithConfig,
} from './predictionEngine';
import { computeStats, extractValidTokens, splitRawHistory } from './roadLogic';
import { DEFAULT_SETTINGS, THEMES } from './themes';
import {
  AppSettings,
  ButtonHeight,
  LogicMinSessions,
  LogicMode,
  LogicWindow,
  SpacingDensity,
  TabId,
  Token,
} from './types';

const SETTINGS_KEY = 'testlogic_settings_v2';
const HISTORY_KEY = 'testlogic_history_v1';

const THINKING_STEPS_LEGACY = [
  'Đang quét chuỗi phiên L/H...',
  'Đang đối chiếu bệt & đuôi rồng...',
  'Đang tính toán tỷ lệ chia nguyên...',
];

const THINKING_STEPS_FIXED = [
  'Đang quét cửa sổ dữ liệu L/H...',
  'Đang so sánh nguyên l×2 − n (xóa lỗi //)...',
  'Đang làm tròn Banker & phá hòa...',
];

const GAP_BY_DENSITY: Record<SpacingDensity, string> = {
  tight: 'gap-1.5 p-2 sm:gap-1.5 sm:p-2.5',
  normal: 'gap-2 p-2.5 sm:gap-2.5 sm:px-5 sm:py-2.5',
  spacious: 'gap-3 p-3 sm:gap-3.5 sm:px-6 sm:py-3.5',
};

const PRIMARY_BTN_H: Record<ButtonHeight, string> = {
  compact: 'h-[48px]',
  normal: 'h-[58px]',
  tall: 'h-[70px]',
};

const SECONDARY_BTN_H: Record<ButtonHeight, string> = {
  compact: 'h-[42px]',
  normal: 'h-[48px]',
  tall: 'h-[58px]',
};

function loadSettings(): AppSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<AppSettings>;
    const logicMode: LogicMode =
      parsed.logicMode === 'fixed' || parsed.logicMode === 'legacy'
        ? parsed.logicMode
        : DEFAULT_SETTINGS.logicMode;
    const logicWindow: LogicWindow =
      parsed.logicWindow === 'expanding' || parsed.logicWindow === 'sliding'
        ? parsed.logicWindow
        : DEFAULT_SETTINGS.logicWindow;
    const logicMinSessions: LogicMinSessions =
      parsed.logicMinSessions === 10 || parsed.logicMinSessions === 15
        ? parsed.logicMinSessions
        : DEFAULT_SETTINGS.logicMinSessions;
    const logicDeterministicTie =
      typeof parsed.logicDeterministicTie === 'boolean'
        ? parsed.logicDeterministicTie
        : DEFAULT_SETTINGS.logicDeterministicTie;

    return {
      ...DEFAULT_SETTINGS,
      ...parsed,
      theme: THEMES.some((t) => t.id === parsed.theme)
        ? parsed.theme!
        : DEFAULT_SETTINGS.theme,
      uiScale:
        typeof parsed.uiScale === 'number' &&
        parsed.uiScale >= 0.85 &&
        parsed.uiScale <= 1.15
          ? parsed.uiScale
          : DEFAULT_SETTINGS.uiScale,
      logicMode,
      logicWindow,
      logicMinSessions,
      logicDeterministicTie,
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
  const [showSplash, setShowSplash] = useState(
    () => loadSettings().launchAnimStyle !== 'none'
  );
  const [splashKey, setSplashKey] = useState(0);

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

  const logicConfig = useMemo<LogicConfig>(
    () => ({
      mode: settings.logicMode,
      window: settings.logicWindow,
      minSessions: settings.logicMinSessions,
      deterministicTie: settings.logicDeterministicTie,
    }),
    [
      settings.logicMode,
      settings.logicWindow,
      settings.logicMinSessions,
      settings.logicDeterministicTie,
    ]
  );

  const effectiveMinSessions = getEffectiveMinSessions(logicConfig);
  const thinkingSteps =
    logicConfig.mode === 'fixed' ? THINKING_STEPS_FIXED : THINKING_STEPS_LEGACY;

  const effectiveAnimations =
    settings.animations &&
    !currentTheme.forceNoMotion &&
    settings.animationStyle !== 'instant';

  const handleSettingsChange = useCallback(
    (next: AppSettings) => {
      const logicChanged =
        next.logicMode !== settings.logicMode ||
        next.logicWindow !== settings.logicWindow ||
        next.logicMinSessions !== settings.logicMinSessions ||
        next.logicDeterministicTie !== settings.logicDeterministicTie;
      setSettings(next);
      if (logicChanged) {
        clearThinkingTimers();
        setIsThinking(false);
        setPrediction(null);
        setErrorText(null);
        setResultKey((k) => k + 1);
      }
    },
    [
      settings.logicMode,
      settings.logicWindow,
      settings.logicMinSessions,
      settings.logicDeterministicTie,
      clearThinkingTimers,
    ]
  );

  // Apply root theme, button style, animation style, UI scale, and Android theme-color
  useEffect(() => {
    const root = document.documentElement;
    root.setAttribute('data-theme', settings.theme);
    root.setAttribute('data-animations', effectiveAnimations ? 'on' : 'off');
    root.setAttribute('data-anim-style', settings.animationStyle);
    root.setAttribute('data-btn-style', settings.buttonStyle);
    root.style.fontSize = `${Math.round(settings.uiScale * 16)}px`;

    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', currentTheme.preview.bg);

    try {
      localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // Ignore quota errors
    }
  }, [settings, currentTheme, effectiveAnimations]);

  useEffect(() => {
    try {
      localStorage.setItem(HISTORY_KEY, tokens.join(','));
    } catch {
      // Ignore quota errors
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

    if (tokens.length < effectiveMinSessions) {
      setPrediction(null);
      setErrorText(`Cần ít nhất ${effectiveMinSessions} phiên.`);
      setResultKey((k) => k + 1);
      return;
    }

    const executePrediction = () => {
      setErrorText(null);
      setPrediction(predictWithConfig(tokens, logicConfig));
      setIsThinking(false);
      setResultKey((k) => k + 1);
    };

    if (settings.simulateThinking) {
      setIsThinking(true);
      setErrorText(null);
      setThinkingStep(0);
      stepIntervalRef.current = window.setInterval(() => {
        setThinkingStep((s) => (s + 1) % thinkingSteps.length);
      }, 500);
      thinkingTimerRef.current = window.setTimeout(() => {
        clearThinkingTimers();
        executePrediction();
      }, 1500);
    } else {
      executePrediction();
    }
  }, [
    isThinking,
    clearThinkingTimers,
    tokens,
    effectiveMinSessions,
    logicConfig,
    settings.simulateThinking,
    thinkingSteps.length,
  ]);

  const triggerPreviewLaunch = useCallback(() => {
    setSplashKey((k) => k + 1);
    setShowSplash(true);
  }, []);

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

  const bothBoardsHidden = !settings.showBigRoad && !settings.showBeadPlate;
  const bigRoadGrow =
    settings.boardRatio === 'dragon' ? 2 : settings.boardRatio === 'bead' ? 1 : 1;
  const beadPlateGrow =
    settings.boardRatio === 'bead' ? 2 : settings.boardRatio === 'dragon' ? 1 : 1;

  const isReversed = settings.buttonLayout === 'reverse';
  const primaryBtnH = PRIMARY_BTN_H[settings.buttonHeight];
  const secondaryBtnH = SECONDARY_BTN_H[settings.buttonHeight];

  const renderPrimaryL = (cls: string, sub?: string) => (
    <button
      type="button"
      onClick={() => appendToken('L')}
      disabled={isThinking}
      className={`btn-3d btn-3d-low flex-col gap-0.5 whitespace-nowrap ${cls}`}
    >
      <span className="text-lg font-extrabold leading-none sm:text-xl">Thêm L</span>
      {sub && (
        <span className="font-mono-num text-[10px] font-semibold opacity-80">
          {sub}
        </span>
      )}
    </button>
  );

  const renderPrimaryH = (cls: string, sub?: string) => (
    <button
      type="button"
      onClick={() => appendToken('H')}
      disabled={isThinking}
      className={`btn-3d btn-3d-high flex-col gap-0.5 whitespace-nowrap ${cls}`}
    >
      <span className="text-lg font-extrabold leading-none sm:text-xl">Thêm H</span>
      {sub && (
        <span className="font-mono-num text-[10px] font-semibold opacity-80">
          {sub}
        </span>
      )}
    </button>
  );

  const renderUndo = (cls: string, col?: boolean) => (
    <button
      type="button"
      onClick={handleUndo}
      disabled={tokens.length === 0 || isThinking}
      className={`btn-3d btn-3d-neutral whitespace-nowrap px-2 text-xs ${col ? 'flex-col gap-0.5' : ''} ${cls}`}
    >
      <Undo2 className="h-4 w-4 shrink-0" aria-hidden="true" />
      <span>Hoàn tác</span>
    </button>
  );

  const renderClear = (cls: string, label: string, col?: boolean) => (
    <button
      type="button"
      onClick={handleClear}
      disabled={tokens.length === 0 && !prediction && !errorText}
      className={`btn-3d btn-3d-neutral whitespace-nowrap px-2 text-xs ${col ? 'flex-col gap-0.5' : ''} ${cls}`}
      title="Xóa toàn bộ phiên"
      aria-label="Xóa toàn bộ phiên"
    >
      <Trash2 className="h-4 w-4 shrink-0" aria-hidden="true" />
      <span>{label}</span>
    </button>
  );

  const renderPredict = (cls: string, col?: boolean) => (
    <button
      type="button"
      onClick={handlePredict}
      disabled={isThinking}
      className={`btn-3d btn-3d-accent whitespace-nowrap px-2 text-sm sm:text-base ${col ? 'flex-col gap-0.5' : ''} ${cls}`}
    >
      {isThinking ? (
        <>
          <Loader2 className="h-4 w-4 shrink-0 animate-spin" aria-hidden="true" />
          <span className="text-xs">Đang nghĩ</span>
        </>
      ) : (
        <>
          <Dices className="h-4 w-4 shrink-0" aria-hidden="true" />
          <span>Dự đoán</span>
        </>
      )}
    </button>
  );

  const controlDock = (
    <section
      aria-label="Bảng điều khiển nút bấm"
      className="surface-card shrink-0 px-3 py-2.5 sm:px-4 sm:py-3"
    >
      {settings.buttonLayout === 'phone' ? (
        <div className="flex flex-col gap-2.5 pb-1">
          <div className="grid grid-cols-2 gap-3">
            {renderPrimaryL(primaryBtnH, 'Thấp')}
            {renderPrimaryH(primaryBtnH, 'Cao')}
          </div>
          <div className="grid grid-cols-12 gap-2.5">
            {renderUndo(`col-span-4 ${secondaryBtnH}`)}
            {renderClear(`col-span-3 ${secondaryBtnH}`, 'Xóa')}
            {renderPredict(`col-span-5 ${secondaryBtnH}`)}
          </div>
        </div>
      ) : settings.buttonLayout === 'tablet' || settings.buttonLayout === 'reverse' ? (
        <div className="grid grid-cols-12 items-stretch gap-2.5 pb-1 sm:gap-3">
          {isReversed
            ? renderPrimaryH(`col-span-3 ${primaryBtnH}`, 'Cao')
            : renderPrimaryL(`col-span-3 ${primaryBtnH}`, 'Thấp')}
          {renderUndo(`col-span-2 ${primaryBtnH}`, true)}
          {renderPredict(`col-span-2 ${primaryBtnH}`, true)}
          {renderClear(`col-span-2 ${primaryBtnH}`, 'Xóa hết', true)}
          {isReversed
            ? renderPrimaryL(`col-span-3 ${primaryBtnH}`, 'Thấp')
            : renderPrimaryH(`col-span-3 ${primaryBtnH}`, 'Cao')}
        </div>
      ) : (
        <>
          {/* Auto: phone layout on < sm, iPad 2-thumb layout on >= sm */}
          <div className="flex flex-col gap-2.5 pb-1 sm:hidden">
            <div className="grid grid-cols-2 gap-3">
              {renderPrimaryL(primaryBtnH, 'Thấp')}
              {renderPrimaryH(primaryBtnH, 'Cao')}
            </div>
            <div className="grid grid-cols-12 gap-2.5">
              {renderUndo(`col-span-4 ${secondaryBtnH}`)}
              {renderClear(`col-span-3 ${secondaryBtnH}`, 'Xóa')}
              {renderPredict(`col-span-5 ${secondaryBtnH}`)}
            </div>
          </div>

          <div className="hidden grid-cols-12 items-stretch gap-3 pb-1 sm:grid">
            {renderPrimaryL(`col-span-3 ${primaryBtnH}`, 'Thấp · Phím L')}
            {renderUndo(`col-span-2 ${primaryBtnH}`, true)}
            {renderPredict(`col-span-2 ${primaryBtnH}`, true)}
            {renderClear(`col-span-2 ${primaryBtnH}`, 'Xóa tất cả', true)}
            {renderPrimaryH(`col-span-3 ${primaryBtnH}`, 'Cao · Phím H')}
          </div>
        </>
      )}
    </section>
  );

  return (
    <div className="flex h-dvh w-full flex-col overflow-hidden text-[var(--text)]">
      {showSplash && (
        <LaunchSplash
          key={splashKey}
          style={settings.launchAnimStyle}
          iconStyle={settings.appIconStyle}
          onDone={() => setShowSplash(false)}
        />
      )}

      {/* Top Bar */}
      <header className="safe-top shrink-0 border-b border-[var(--border)] bg-[var(--bg)]/95 backdrop-blur-md">
        <div className="mx-auto flex h-12 max-w-6xl items-center justify-between gap-3 px-3 sm:h-[52px] sm:px-5">
          <button
            type="button"
            onClick={() => setActiveTab('board')}
            className="font-display inline-flex shrink-0 cursor-pointer items-center gap-2 whitespace-nowrap text-base font-extrabold tracking-tight text-[var(--text)] focus-visible:outline-2 focus-visible:outline-[var(--accent)] sm:text-lg"
          >
            <AppIconMark styleId={settings.appIconStyle} size={26} />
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
      </header>

      {/* Main Content */}
      {activeTab === 'settings' ? (
        <main className="board-scroll safe-bottom min-h-0 flex-1 overflow-y-auto overflow-x-hidden">
          <div className="mx-auto w-full max-w-5xl px-3 py-4 sm:px-5 sm:py-5">
            <SettingsView
              settings={settings}
              onChange={handleSettingsChange}
              onPreviewLaunch={triggerPreviewLaunch}
            />
          </div>
        </main>
      ) : (
        <main
          className={`safe-bottom mx-auto flex min-h-0 w-full max-w-6xl flex-1 flex-col overflow-hidden ${GAP_BY_DENSITY[settings.spacingDensity]}`}
        >
          {/* Result Stage */}
          <ResultStage
            prediction={prediction}
            errorText={errorText}
            isThinking={isThinking}
            thinkingStep={thinkingStep}
            thinkingStepText={thinkingSteps[thinkingStep] ?? thinkingSteps[0]}
            thinkingAnimStyle={settings.thinkingAnimStyle}
            stats={stats}
            resultStyle={settings.resultStyle}
            resultHeight={settings.resultHeight}
            resultKey={resultKey}
            disableGlow={settings.theme === 'lite'}
            logicConfig={logicConfig}
          />

          {settings.buttonPosition === 'top' && controlDock}

          {/* Horizontal History Bead Strip (latest 15 beads only) */}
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
                boardStyle={settings.boardStyle}
                animations={effectiveAnimations}
                flexGrow={bigRoadGrow}
              />
            )}

            {settings.showBeadPlate && (
              <BeadPlateBoard
                tokens={tokens}
                boardSize={settings.boardSize}
                boardStyle={settings.boardStyle}
                showBeadIndex={settings.showBeadIndex}
                animations={effectiveAnimations}
                flexGrow={beadPlateGrow}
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

          {settings.buttonPosition === 'bottom' && controlDock}

          <footer className="h-4 shrink-0 truncate text-center text-[10px] leading-4 text-[var(--text-subtle)] sm:text-[11px]">
            Chỉ dùng để kiểm chứng logic · Không phải AI · Không đảm bảo thắng cược
          </footer>
        </main>
      )}
    </div>
  );
}
