import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  Dices,
  LayoutGrid,
  Settings,
  Trash2,
  Undo2,
  Wand2,
} from 'lucide-react';
import { BeadPlateBoard } from './components/BeadPlateBoard';
import { BigRoadBoard } from './components/BigRoadBoard';
import { SettingsView } from './components/SettingsView';
import { MIN_SESSIONS, predict, Prediction } from './predictionEngine';
import { computeStats, extractValidTokens, splitRawHistory } from './roadLogic';
import { DEFAULT_SETTINGS, THEMES } from './themes';
import { AppSettings, TabId, Token } from './types';

const SETTINGS_KEY = 'testlogic_settings_v1';
const HISTORY_KEY = 'testlogic_history_v1';
const SAMPLE_SEQUENCE =
  'L,L,L,L,L,L,L,H,H,L,H,H,H,H,L,L,H,L';

function loadSettings(): AppSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<AppSettings>;
    const validTheme = THEMES.some((t) => t.id === parsed.theme)
      ? parsed.theme!
      : DEFAULT_SETTINGS.theme;
    const validSize =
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
      boardSize: validSize,
    };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadHistory(): string {
  try {
    return localStorage.getItem(HISTORY_KEY) ?? '';
  } catch {
    return '';
  }
}

export default function App() {
  const [activeTab, setActiveTab] = useState<TabId>('board');
  const [settings, setSettings] = useState<AppSettings>(loadSettings);
  const [historyInput, setHistoryInput] = useState<string>(loadHistory);
  const [prediction, setPrediction] = useState<Prediction | null>(null);
  const [errorText, setErrorText] = useState<string | null>(null);
  const [resultKey, setResultKey] = useState(0);

  // Apply theme and animation flag to document root
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', settings.theme);
    document.documentElement.setAttribute(
      'data-animations',
      settings.animations ? 'on' : 'off'
    );
    try {
      localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
    } catch {
      // Ignore storage quota issues
    }
  }, [settings]);

  // Persist history sequence locally
  useEffect(() => {
    try {
      localStorage.setItem(HISTORY_KEY, historyInput);
    } catch {
      // Ignore storage quota issues
    }
  }, [historyInput]);

  const rawItems = useMemo(() => splitRawHistory(historyInput), [historyInput]);
  const { tokens, ignoredCount } = useMemo(
    () => extractValidTokens(rawItems),
    [rawItems]
  );
  const stats = useMemo(() => computeStats(tokens), [tokens]);

  const currentTheme = useMemo(
    () => THEMES.find((t) => t.id === settings.theme) ?? THEMES[0],
    [settings.theme]
  );

  const appendToken = useCallback((token: Token) => {
    setHistoryInput((prev) => {
      const current = prev.trim();
      return current === '' ? token : `${current},${token}`;
    });
    setErrorText(null);
  }, []);

  const handleUndo = useCallback(() => {
    setHistoryInput((prev) => {
      const parts = splitRawHistory(prev);
      if (parts.length === 0) return '';
      parts.pop();
      return parts.join(',');
    });
    setErrorText(null);
  }, []);

  const handleClear = useCallback(() => {
    setHistoryInput('');
    setPrediction(null);
    setErrorText(null);
    setResultKey((k) => k + 1);
  }, []);

  const handleLoadSample = useCallback(() => {
    setHistoryInput(SAMPLE_SEQUENCE);
    setErrorText(null);
    const samplePred = predict(splitRawHistory(SAMPLE_SEQUENCE));
    setPrediction(samplePred);
    setResultKey((k) => k + 1);
  }, []);

  const handlePredict = useCallback(() => {
    const items = splitRawHistory(historyInput);
    const nextPred = predict(items);
    if (nextPred === null) {
      setPrediction(null);
      setErrorText(`Cần ít nhất ${MIN_SESSIONS} phiên.`);
    } else {
      setErrorText(null);
      setPrediction(nextPred);
    }
    setResultKey((k) => k + 1);
  }, [historyInput]);

  // Keyboard shortcuts on board tab when not typing inside textarea/input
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

  const progressRatio = Math.min(100, Math.round((rawItems.length / MIN_SESSIONS) * 100));
  const isReady = rawItems.length >= MIN_SESSIONS;

  return (
    <div className="min-h-screen w-full text-[var(--text)]">
      {/* Top Navigation Bar */}
      <header className="sticky top-0 z-30 border-b border-[var(--border)] bg-[var(--bg)]/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-3 sm:px-6">
          <button
            type="button"
            onClick={() => setActiveTab('board')}
            className="font-display cursor-pointer whitespace-nowrap text-lg font-extrabold tracking-tight text-[var(--text)] focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
          >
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
            className="flex items-center gap-1 rounded-lg border border-[var(--border)] bg-[var(--surface)] p-1"
          >
            <button
              type="button"
              onClick={() => setActiveTab('board')}
              aria-current={activeTab === 'board' ? 'page' : undefined}
              className="inline-flex cursor-pointer items-center gap-1.5 whitespace-nowrap rounded-md px-3 py-1.5 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
              style={{
                backgroundColor:
                  activeTab === 'board' ? 'var(--accent)' : 'transparent',
                color:
                  activeTab === 'board'
                    ? 'var(--accent-text)'
                    : 'var(--text-muted)',
              }}
            >
              <LayoutGrid className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Bảng cầu</span>
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('settings')}
              aria-current={activeTab === 'settings' ? 'page' : undefined}
              className="inline-flex cursor-pointer items-center gap-1.5 whitespace-nowrap rounded-md px-3 py-1.5 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
              style={{
                backgroundColor:
                  activeTab === 'settings' ? 'var(--accent)' : 'transparent',
                color:
                  activeTab === 'settings'
                    ? 'var(--accent-text)'
                    : 'var(--text-muted)',
              }}
            >
              <Settings className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Cài đặt</span>
            </button>
          </nav>
        </div>
      </header>

      {/* Main Content */}
      <main className="mx-auto w-full max-w-5xl space-y-5 px-4 py-6 sm:px-6">
        {activeTab === 'settings' ? (
          <SettingsView settings={settings} onChange={setSettings} />
        ) : (
          <div className="anim-panel-in space-y-5">
            {/* Title + Compact Summary Row */}
            <div className="flex flex-wrap items-end justify-between gap-3">
              <div>
                <h1 className="font-display text-2xl font-extrabold tracking-tight text-[var(--text)] sm:text-[28px]">
                  Kiểm chứng thuật toán cục bộ
                </h1>
                <div className="mt-1 flex flex-wrap items-center gap-2 text-xs text-[var(--text-muted)]">
                  <span>Theme: {currentTheme.name}</span>
                  <span aria-hidden="true">·</span>
                  <span className="font-mono-num">
                    {stats.total} phiên (L: {stats.lowCount} / H: {stats.highCount})
                  </span>
                  {stats.currentStreakToken && stats.currentStreakLength >= 2 && (
                    <>
                      <span aria-hidden="true">·</span>
                      <span
                        className="font-mono-num font-semibold"
                        style={{
                          color:
                            stats.currentStreakToken === 'L'
                              ? 'var(--low-top)'
                              : 'var(--high-top)',
                        }}
                      >
                        {stats.currentStreakLength >= 4 ? 'Cầu rồng ' : 'Chuỗi '}
                        {stats.currentStreakToken} ×{stats.currentStreakLength}
                      </span>
                    </>
                  )}
                </div>
              </div>

              <button
                type="button"
                onClick={handleLoadSample}
                className="inline-flex cursor-pointer items-center gap-1.5 whitespace-nowrap text-xs font-medium text-[var(--text-muted)] underline-offset-4 transition-colors hover:text-[var(--accent)] hover:underline focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
              >
                <Wand2 className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Nạp mẫu 18 phiên</span>
              </button>
            </div>

            {/* Prediction Result & 3D Control Deck */}
            <div className="grid grid-cols-1 gap-4 lg:grid-cols-12 lg:items-stretch">
              {/* Left: Prediction Output Panel */}
              <section
                aria-label="Kết quả dự đoán"
                className="surface-card flex flex-col justify-between p-5 lg:col-span-5"
              >
                <div>
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold text-[var(--text-muted)]">
                      Kết quả tỷ lệ
                    </span>
                    <span className="font-mono-num text-xs text-[var(--text-subtle)]">
                      {rawItems.length}/{MIN_SESSIONS} phiên tối thiểu
                    </span>
                  </div>

                  {/* Output Display */}
                  <div
                    key={resultKey}
                    id="resultText"
                    className={`mt-4 ${prediction || errorText ? 'anim-result-pop' : ''}`}
                  >
                    {errorText ? (
                      <div
                        className="font-display text-lg font-bold"
                        style={{ color: 'var(--high-top)' }}
                      >
                        {errorText}
                      </div>
                    ) : prediction ? (
                      <div>
                        <div className="flex items-baseline justify-between gap-3">
                          <div>
                            <div className="text-xs font-medium text-[var(--text-muted)]">
                              Tỷ lệ L
                            </div>
                            <div
                              className="font-mono-num text-4xl font-extrabold tracking-tight"
                              style={{ color: 'var(--low-top)' }}
                            >
                              {prediction.firstText}
                            </div>
                          </div>

                          <div className="font-mono-num text-xl font-bold text-[var(--text-subtle)]">
                            /
                          </div>

                          <div className="text-right">
                            <div className="text-xs font-medium text-[var(--text-muted)]">
                              Tỷ lệ H
                            </div>
                            <div
                              className="font-mono-num text-4xl font-extrabold tracking-tight"
                              style={{ color: 'var(--high-top)' }}
                            >
                              {prediction.secondText}
                            </div>
                          </div>
                        </div>

                        {/* Split percentage bar */}
                        <div className="mt-4 flex h-3 w-full overflow-hidden rounded-full bg-[var(--grid-bg)]">
                          <div
                            className="bar-transition h-full transition-all duration-300"
                            style={{
                              width: `${prediction.firstPercent}%`,
                              backgroundColor: 'var(--low)',
                            }}
                          />
                          <div
                            className="bar-transition h-full transition-all duration-300"
                            style={{
                              width: `${prediction.secondPercent}%`,
                              backgroundColor: 'var(--high)',
                            }}
                          />
                        </div>
                      </div>
                    ) : (
                      <div className="font-mono-num text-3xl font-bold tracking-tight text-[var(--text-subtle)]">
                        Kết quả: --
                      </div>
                    )}
                  </div>
                </div>

                {/* Progress / Stats Footer */}
                <div className="mt-5 border-t border-[var(--border)] pt-3.5">
                  <div className="mb-1.5 flex items-center justify-between text-xs">
                    <span className="text-[var(--text-muted)]">
                      {isReady ? 'Đủ dữ liệu để dự đoán' : 'Cần thêm phiên để dự đoán'}
                    </span>
                    <span className="font-mono-num font-semibold text-[var(--text)]">
                      {stats.dragonRuns} chuỗi rồng
                    </span>
                  </div>
                  <div className="h-1.5 w-full overflow-hidden rounded-full bg-[var(--grid-bg)]">
                    <div
                      className="bar-transition h-full rounded-full transition-all duration-300"
                      style={{
                        width: `${progressRatio}%`,
                        backgroundColor: isReady ? 'var(--accent)' : 'var(--text-subtle)',
                      }}
                    />
                  </div>
                </div>
              </section>

              {/* Right: 3D Tactile Buttons + Synchronized Input */}
              <section
                aria-label="Bảng điều khiển 3D"
                className="surface-card flex flex-col justify-between gap-4 p-5 lg:col-span-7"
              >
                {/* Row 1: Big 3D L & H buttons */}
                <div className="grid grid-cols-2 gap-3 pb-1">
                  <button
                    type="button"
                    onClick={() => appendToken('L')}
                    className="btn-3d btn-3d-low h-16 flex-col gap-0.5 text-lg sm:h-[72px]"
                  >
                    <span className="text-xl font-extrabold leading-none">
                      Thêm L
                    </span>
                    <span className="font-mono-num text-[11px] font-medium opacity-85">
                      Phím L · Low
                    </span>
                  </button>

                  <button
                    type="button"
                    onClick={() => appendToken('H')}
                    className="btn-3d btn-3d-high h-16 flex-col gap-0.5 text-lg sm:h-[72px]"
                  >
                    <span className="text-xl font-extrabold leading-none">
                      Thêm H
                    </span>
                    <span className="font-mono-num text-[11px] font-medium opacity-85">
                      Phím H · High
                    </span>
                  </button>
                </div>

                {/* Row 2: Undo, Clear, and Primary Predict 3D button */}
                <div className="grid grid-cols-12 gap-2.5 pb-1">
                  <button
                    type="button"
                    onClick={handleUndo}
                    disabled={rawItems.length === 0}
                    className="btn-3d btn-3d-neutral col-span-4 h-12 px-2 text-xs sm:col-span-3 sm:text-sm"
                  >
                    <Undo2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                    <span>Hoàn tác</span>
                  </button>

                  <button
                    type="button"
                    onClick={handleClear}
                    disabled={rawItems.length === 0 && !prediction && !errorText}
                    className="btn-3d btn-3d-neutral col-span-3 h-12 px-2 text-xs sm:col-span-3 sm:text-sm"
                  >
                    <Trash2 className="h-4 w-4 shrink-0" aria-hidden="true" />
                    <span>Xóa</span>
                  </button>

                  <button
                    type="button"
                    onClick={handlePredict}
                    className="btn-3d btn-3d-accent col-span-5 h-12 px-3 text-sm sm:col-span-6 sm:text-base"
                  >
                    <Dices className="h-4 w-4 shrink-0" aria-hidden="true" />
                    <span>Dự đoán</span>
                  </button>
                </div>

                {/* Raw history input synced with road boards */}
                <div>
                  <div className="mb-1.5 flex items-center justify-between gap-2 text-xs">
                    <label
                      htmlFor="historyInput"
                      className="font-medium text-[var(--text-muted)]"
                    >
                      Lịch sử phiên (nhập hoặc dán nhanh)
                    </label>
                    {ignoredCount > 0 && (
                      <span style={{ color: 'var(--accent)' }}>
                        Bỏ qua {ignoredCount} ký tự khác L/H trên bảng cầu
                      </span>
                    )}
                  </div>
                  <textarea
                    id="historyInput"
                    value={historyInput}
                    onChange={(e) => {
                      setHistoryInput(e.target.value);
                      setErrorText(null);
                    }}
                    placeholder="Nhập lịch sử, ví dụ: L,H,L,H"
                    rows={2}
                    className="font-mono-num w-full resize-y rounded-lg border border-[var(--border)] bg-[var(--grid-bg)] px-3 py-2 text-sm text-[var(--text)] placeholder:text-[var(--text-subtle)] focus:border-[var(--accent)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-glow)]"
                  />
                </div>
              </section>
            </div>

            {/* Crystal-Clear Dragon Road (Big Road) */}
            <BigRoadBoard
              tokens={tokens}
              boardSize={settings.boardSize}
              animations={settings.animations}
            />

            {/* Crystal-Clear Bead Plate */}
            <BeadPlateBoard
              tokens={tokens}
              boardSize={settings.boardSize}
              showBeadIndex={settings.showBeadIndex}
              animations={settings.animations}
            />

            {/* Stats Row (Tabular figures, single level) */}
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
              <div className="surface-card px-4 py-3">
                <div className="text-xs text-[var(--text-muted)]">Tổng số phiên</div>
                <div className="font-mono-num mt-1 text-xl font-bold text-[var(--text)]">
                  {stats.total}
                </div>
              </div>
              <div className="surface-card px-4 py-3">
                <div className="text-xs text-[var(--text-muted)]">Tỷ lệ L / H</div>
                <div className="font-mono-num mt-1 text-xl font-bold">
                  <span style={{ color: 'var(--low-top)' }}>{stats.lowCount}</span>
                  <span className="mx-1 text-[var(--text-subtle)]">/</span>
                  <span style={{ color: 'var(--high-top)' }}>{stats.highCount}</span>
                </div>
              </div>
              <div className="surface-card px-4 py-3">
                <div className="text-xs text-[var(--text-muted)]">Bệt L dài nhất</div>
                <div
                  className="font-mono-num mt-1 text-xl font-bold"
                  style={{ color: 'var(--low-top)' }}
                >
                  {stats.maxLowStreak}
                </div>
              </div>
              <div className="surface-card px-4 py-3">
                <div className="text-xs text-[var(--text-muted)]">Bệt H dài nhất</div>
                <div
                  className="font-mono-num mt-1 text-xl font-bold"
                  style={{ color: 'var(--high-top)' }}
                >
                  {stats.maxHighStreak}
                </div>
              </div>
            </div>

            {/* Disclaimer */}
            <footer className="pb-4 pt-1 text-center text-xs leading-relaxed text-[var(--text-subtle)]">
              Chỉ dùng để kiểm chứng logic. Không phải AI và không đảm bảo thắng cược.
            </footer>
          </div>
        )}
      </main>
    </div>
  );
}
