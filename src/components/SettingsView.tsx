import { Check, RotateCcw } from 'lucide-react';
import { DEFAULT_SETTINGS, THEMES } from '../themes';
import { AppSettings, BoardSize, ThemeId } from '../types';

interface SettingsViewProps {
  settings: AppSettings;
  onChange: (next: AppSettings) => void;
}

const SIZE_OPTIONS: { value: BoardSize; label: string }[] = [
  { value: 'compact', label: 'Gọn' },
  { value: 'regular', label: 'Chuẩn' },
  { value: 'large', label: 'Lớn' },
];

export function SettingsView({ settings, onChange }: SettingsViewProps) {
  const selectTheme = (theme: ThemeId) => {
    onChange({ ...settings, theme });
  };

  const resetDefaults = () => {
    onChange(DEFAULT_SETTINGS);
  };

  return (
    <div className="anim-panel-in space-y-6">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-xl font-bold tracking-tight text-[var(--text)] sm:text-2xl">
            Cài đặt giao diện
          </h1>
          <p className="mt-1 text-sm text-[var(--text-muted)]">
            Chọn theme và tùy chỉnh hiển thị cho bảng đường rồng và bảng hạt.
          </p>
        </div>

        <button
          type="button"
          onClick={resetDefaults}
          className="btn-3d btn-3d-neutral px-3.5 py-2 text-xs"
        >
          <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
          <span>Khôi phục mặc định</span>
        </button>
      </div>

      {/* Theme Selector */}
      <section aria-label="Chọn theme" className="space-y-3">
        <div className="flex items-baseline justify-between">
          <h2 className="font-display text-sm font-bold text-[var(--text)]">
            Giao diện (3 theme)
          </h2>
          <span className="font-mono-num text-xs text-[var(--text-muted)]">
            Tự động lưu trên trình duyệt
          </span>
        </div>

        <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
          {THEMES.map((theme) => {
            const isActive = settings.theme === theme.id;
            const p = theme.preview;

            return (
              <button
                key={theme.id}
                type="button"
                onClick={() => selectTheme(theme.id)}
                aria-pressed={isActive}
                className="group relative flex h-full cursor-pointer flex-col overflow-hidden text-left transition-transform duration-150 hover:-translate-y-0.5 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
                style={{
                  backgroundColor: p.surface,
                  border: `1.5px solid ${isActive ? p.accent : p.border}`,
                  borderRadius: '14px',
                  boxShadow: isActive
                    ? `0 12px 28px -10px ${p.accent}55`
                    : '0 6px 18px -10px rgba(0,0,0,0.5)',
                }}
              >
                {/* Live mini-preview canvas */}
                <div
                  className="relative p-3.5"
                  style={{
                    backgroundColor: p.bg,
                    borderBottom: `1px solid ${p.border}`,
                    fontFamily: p.isMono
                      ? '"JetBrains Mono", monospace'
                      : '"Plus Jakarta Sans", sans-serif',
                  }}
                >
                  <div className="mb-3 flex items-center justify-between">
                    <span
                      className="text-[11px] font-semibold"
                      style={{ color: p.muted }}
                    >
                      {theme.promptLabel ? `${theme.promptLabel} testlogic` : 'TestLogic'}
                    </span>
                    <span
                      className="flex h-5 w-5 items-center justify-center rounded-full transition-opacity"
                      style={{
                        backgroundColor: isActive ? p.accent : 'transparent',
                        border: isActive ? 'none' : `1px solid ${p.border}`,
                        color: p.bg,
                      }}
                    >
                      {isActive && <Check className="h-3 w-3 stroke-[3]" />}
                    </span>
                  </div>

                  {/* Mini beads + rings preview */}
                  <div className="mb-3 flex items-center justify-between gap-2">
                    <div className="flex items-center gap-1.5">
                      {(['L', 'L', 'L', 'H', 'H', 'L'] as const).map((tok, i) => (
                        <span
                          key={i}
                          className="flex h-5 w-5 items-center justify-center rounded-full text-[9px] font-bold"
                          style={{
                            border: `2px solid ${tok === 'L' ? p.low : p.high}`,
                            color: tok === 'L' ? p.low : p.high,
                          }}
                        >
                          {tok}
                        </span>
                      ))}
                    </div>
                    <div className="flex items-center gap-1">
                      <span
                        className="h-4 w-4 rounded-full"
                        style={{
                          background: `radial-gradient(circle at 30% 30%, #fff4, ${p.low} 60%, ${p.lowLip})`,
                        }}
                      />
                      <span
                        className="h-4 w-4 rounded-full"
                        style={{
                          background: `radial-gradient(circle at 30% 30%, #fff4, ${p.high} 60%, ${p.highLip})`,
                        }}
                      />
                    </div>
                  </div>

                  {/* Mini 3D buttons preview */}
                  <div className="grid grid-cols-3 gap-1.5">
                    <div
                      className="rounded-md py-1 text-center text-[10px] font-bold text-white"
                      style={{
                        backgroundColor: p.low,
                        boxShadow: `0 2.5px 0 ${p.lowLip}`,
                        color: theme.id === 'codex' ? '#051621' : '#ffffff',
                      }}
                    >
                      L
                    </div>
                    <div
                      className="rounded-md py-1 text-center text-[10px] font-bold"
                      style={{
                        backgroundColor: p.high,
                        boxShadow: `0 2.5px 0 ${p.highLip}`,
                        color:
                          theme.id === 'atelier' ? '#ffffff' : '#081b15',
                      }}
                    >
                      H
                    </div>
                    <div
                      className="rounded-md py-1 text-center text-[10px] font-bold"
                      style={{
                        backgroundColor: p.accent,
                        boxShadow: `0 2.5px 0 ${p.accentLip}`,
                        color: '#111111',
                      }}
                    >
                      Dự đoán
                    </div>
                  </div>
                </div>

                {/* Theme copy */}
                <div className="flex flex-1 flex-col p-4">
                  <div className="flex items-baseline justify-between gap-2">
                    <h3
                      className="text-sm font-bold"
                      style={{
                        color: p.text,
                        fontFamily: p.isMono
                          ? '"JetBrains Mono", monospace'
                          : 'var(--font-display)',
                      }}
                    >
                      {theme.name}
                    </h3>
                    <span
                      className="text-[11px] font-medium whitespace-nowrap"
                      style={{ color: isActive ? p.accent : p.muted }}
                    >
                      {isActive ? 'Đang dùng' : theme.subtitle}
                    </span>
                  </div>
                  <p
                    className="mt-1.5 text-xs leading-relaxed"
                    style={{ color: p.muted }}
                  >
                    {theme.description}
                  </p>
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {/* Display preferences */}
      <section className="surface-card divide-y divide-[var(--border)] p-0">
        {/* Animations toggle */}
        <div className="flex items-center justify-between gap-4 p-4 sm:px-5">
          <div>
            <h3 className="text-sm font-semibold text-[var(--text)]">
              Hiệu ứng chuyển động
            </h3>
            <p className="mt-0.5 text-xs text-[var(--text-muted)]">
              Bật hiệu ứng rơi hạt, nối đường rồng và chuyển cảnh mượt mà.
            </p>
          </div>
          <button
            type="button"
            role="switch"
            aria-checked={settings.animations}
            onClick={() =>
              onChange({ ...settings, animations: !settings.animations })
            }
            className="relative h-7 w-12 shrink-0 cursor-pointer rounded-full border border-[var(--border-strong)] transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
            style={{
              backgroundColor: settings.animations
                ? 'var(--accent)'
                : 'var(--surface-3)',
            }}
          >
            <span
              className="block h-5 w-5 rounded-full bg-white shadow transition-transform duration-200"
              style={{
                transform: settings.animations
                  ? 'translateX(22px)'
                  : 'translateX(3px)',
              }}
            />
          </button>
        </div>

        {/* Bead index toggle */}
        <div className="flex items-center justify-between gap-4 p-4 sm:px-5">
          <div>
            <h3 className="text-sm font-semibold text-[var(--text)]">
              Hiển thị số thứ tự trên Bảng Hạt
            </h3>
            <p className="mt-0.5 text-xs text-[var(--text-muted)]">
              Gắn số phiên nhỏ ở góc mỗi hạt để đối chiếu nhanh với lịch sử.
            </p>
          </div>
          <button
            type="button"
            role="switch"
            aria-checked={settings.showBeadIndex}
            onClick={() =>
              onChange({ ...settings, showBeadIndex: !settings.showBeadIndex })
            }
            className="relative h-7 w-12 shrink-0 cursor-pointer rounded-full border border-[var(--border-strong)] transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
            style={{
              backgroundColor: settings.showBeadIndex
                ? 'var(--accent)'
                : 'var(--surface-3)',
            }}
          >
            <span
              className="block h-5 w-5 rounded-full bg-white shadow transition-transform duration-200"
              style={{
                transform: settings.showBeadIndex
                  ? 'translateX(22px)'
                  : 'translateX(3px)',
              }}
            />
          </button>
        </div>

        {/* Board cell size */}
        <div className="flex flex-wrap items-center justify-between gap-4 p-4 sm:px-5">
          <div>
            <h3 className="text-sm font-semibold text-[var(--text)]">
              Kích thước ô bảng
            </h3>
            <p className="mt-0.5 text-xs text-[var(--text-muted)]">
              Điều chỉnh độ lớn của ô trên cả Bảng Đường Rồng và Bảng Hạt.
            </p>
          </div>

          <div className="flex items-center gap-1 rounded-lg border border-[var(--border)] bg-[var(--grid-bg)] p-1">
            {SIZE_OPTIONS.map((opt) => {
              const active = settings.boardSize === opt.value;
              return (
                <button
                  key={opt.value}
                  type="button"
                  onClick={() =>
                    onChange({ ...settings, boardSize: opt.value })
                  }
                  className="cursor-pointer whitespace-nowrap rounded-md px-3 py-1.5 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                  style={{
                    backgroundColor: active ? 'var(--accent)' : 'transparent',
                    color: active ? 'var(--accent-text)' : 'var(--text-muted)',
                  }}
                >
                  {opt.label}
                </button>
              );
            })}
          </div>
        </div>
      </section>
    </div>
  );
}
