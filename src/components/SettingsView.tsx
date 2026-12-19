import { Check, RotateCcw } from 'lucide-react';
import { DEFAULT_SETTINGS, THEMES } from '../themes';
import { AppSettings, BoardSize, ThemeId } from '../types';

interface SettingsViewProps {
  settings: AppSettings;
  onChange: (next: AppSettings) => void;
}

const SIZE_OPTIONS: { value: BoardSize; label: string }[] = [
  { value: 'auto', label: 'Tự động' },
  { value: 'compact', label: 'Gọn' },
  { value: 'regular', label: 'Chuẩn' },
  { value: 'large', label: 'Lớn' },
];

interface ToggleRowProps {
  title: string;
  description: string;
  checked: boolean;
  onToggle: () => void;
}

function ToggleRow({ title, description, checked, onToggle }: ToggleRowProps) {
  return (
    <div className="flex items-center justify-between gap-4 px-4 py-3 sm:px-5">
      <div>
        <h3 className="text-sm font-semibold text-[var(--text)]">{title}</h3>
        <p className="mt-0.5 text-xs text-[var(--text-muted)]">{description}</p>
      </div>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        onClick={onToggle}
        className="relative h-7 w-12 shrink-0 cursor-pointer rounded-full border border-[var(--border-strong)] transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
        style={{
          backgroundColor: checked ? 'var(--accent)' : 'var(--surface-3)',
        }}
      >
        <span
          className="block h-5 w-5 rounded-full bg-white shadow transition-transform duration-200"
          style={{
            transform: checked ? 'translateX(22px)' : 'translateX(3px)',
          }}
        />
      </button>
    </div>
  );
}

export function SettingsView({ settings, onChange }: SettingsViewProps) {
  const selectTheme = (theme: ThemeId) => {
    onChange({ ...settings, theme });
  };

  return (
    <div className="anim-panel-in space-y-5 pb-6">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-xl font-bold tracking-tight text-[var(--text)] sm:text-2xl">
            Cài đặt giao diện
          </h1>
          <p className="mt-0.5 text-xs text-[var(--text-muted)] sm:text-sm">
            Chọn theme, bật/tắt bảng cầu và tùy chỉnh hiệu ứng giả lập suy nghĩ.
          </p>
        </div>

        <button
          type="button"
          onClick={() => onChange(DEFAULT_SETTINGS)}
          className="btn-3d btn-3d-neutral px-3.5 py-2 text-xs"
        >
          <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
          <span>Khôi phục mặc định</span>
        </button>
      </div>

      {/* 4 Theme Selector */}
      <section aria-label="Chọn theme" className="space-y-2.5">
        <div className="flex items-baseline justify-between">
          <h2 className="font-display text-sm font-bold text-[var(--text)]">
            Giao diện (4 theme)
          </h2>
          <span className="font-mono-num text-xs text-[var(--text-muted)]">
            Tự động lưu trên trình duyệt
          </span>
        </div>

        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-4">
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
                <div
                  className="relative p-3"
                  style={{
                    backgroundColor: p.bg,
                    borderBottom: `1px solid ${p.border}`,
                    fontFamily: p.isMono
                      ? '"JetBrains Mono", monospace'
                      : '"Plus Jakarta Sans", sans-serif',
                  }}
                >
                  <div className="mb-2.5 flex items-center justify-between">
                    <span
                      className="text-[11px] font-semibold"
                      style={{ color: p.muted }}
                    >
                      {theme.promptLabel ? `${theme.promptLabel} testlogic` : 'TestLogic'}
                    </span>
                    <span
                      className="flex h-5 w-5 items-center justify-center rounded-full"
                      style={{
                        backgroundColor: isActive ? p.accent : 'transparent',
                        border: isActive ? 'none' : `1px solid ${p.border}`,
                        color: p.bg,
                      }}
                    >
                      {isActive && <Check className="h-3 w-3 stroke-[3]" />}
                    </span>
                  </div>

                  <div className="mb-2.5 flex items-center justify-between gap-2">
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

                  <div className="grid grid-cols-3 gap-1.5">
                    <div
                      className="rounded-md py-1 text-center text-[10px] font-bold"
                      style={{
                        backgroundColor: p.low,
                        boxShadow: `0 2.5px 0 ${p.lowLip}`,
                        color:
                          theme.id === 'codex' || theme.id === 'lite'
                            ? '#051621'
                            : '#ffffff',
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
                          theme.id === 'atelier' || theme.id === 'lite'
                            ? '#ffffff'
                            : '#081b15',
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

                <div className="flex flex-1 flex-col p-3.5">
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
                      className="whitespace-nowrap text-[11px] font-medium"
                      style={{ color: isActive ? p.accent : p.muted }}
                    >
                      {isActive ? 'Đang dùng' : theme.subtitle}
                    </span>
                  </div>
                  <p
                    className="mt-1 text-xs leading-relaxed"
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

      {/* Boards & Thinking Simulation */}
      <section className="surface-card divide-y divide-[var(--border)] p-0">
        <ToggleRow
          title="Hiển thị Bảng Đường Rồng"
          description="Bật hoặc tắt bảng đường rồng (Big Road) trên màn hình chính."
          checked={settings.showBigRoad}
          onToggle={() =>
            onChange({ ...settings, showBigRoad: !settings.showBigRoad })
          }
        />
        <ToggleRow
          title="Hiển thị Bảng Hạt"
          description="Bật hoặc tắt bảng hạt (Bead Plate 6 hàng) trên màn hình chính."
          checked={settings.showBeadPlate}
          onToggle={() =>
            onChange({ ...settings, showBeadPlate: !settings.showBeadPlate })
          }
        />
        <ToggleRow
          title="Giả lập thinking (mô phỏng suy nghĩ)"
          description="Khi nhấn Dự đoán sẽ chạy hiệu ứng phân tích ngắn trước khi hiện tỷ lệ. Chỉ là hiệu ứng giao diện, không phải AI."
          checked={settings.simulateThinking}
          onToggle={() =>
            onChange({
              ...settings,
              simulateThinking: !settings.simulateThinking,
            })
          }
        />
      </section>

      {/* Display preferences */}
      <section className="surface-card divide-y divide-[var(--border)] p-0">
        <ToggleRow
          title="Hiệu ứng chuyển động"
          description="Bật hiệu ứng rơi hạt, nối đường rồng và chuyển cảnh mượt mà."
          checked={settings.animations}
          onToggle={() =>
            onChange({ ...settings, animations: !settings.animations })
          }
        />
        <ToggleRow
          title="Hiển thị số thứ tự trên hạt"
          description="Gắn số phiên nhỏ ở góc mỗi hạt trên dải lịch sử ngang và bảng hạt."
          checked={settings.showBeadIndex}
          onToggle={() =>
            onChange({ ...settings, showBeadIndex: !settings.showBeadIndex })
          }
        />

        <div className="flex flex-wrap items-center justify-between gap-4 px-4 py-3 sm:px-5">
          <div>
            <h3 className="text-sm font-semibold text-[var(--text)]">
              Kích thước ô bảng
            </h3>
            <p className="mt-0.5 text-xs text-[var(--text-muted)]">
              Chế độ Tự động giúp toàn bộ trang vừa khít màn hình mà không cần cuộn.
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
                  className="cursor-pointer whitespace-nowrap rounded-md px-2.5 py-1.5 text-xs font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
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
