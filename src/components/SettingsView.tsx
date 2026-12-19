import { useState } from 'react';
import { Check, Play, RotateCcw } from 'lucide-react';
import { DEFAULT_SETTINGS, ICON_STYLES, THEMES } from '../themes';
import {
  AnimationStyle,
  AppIconStyle,
  AppSettings,
  BoardRatio,
  BoardSize,
  BoardStyle,
  ButtonHeight,
  ButtonLayout,
  ButtonPosition,
  ButtonStyle,
  LaunchAnimStyle,
  ResultHeight,
  ResultStyle,
  SpacingDensity,
  ThemeId,
  ThinkingAnimStyle,
} from '../types';
import { AppIconMark } from './AppIconMark';
import { ThinkingVisual } from './ThinkingVisual';

interface SettingsViewProps {
  settings: AppSettings;
  onChange: (next: AppSettings) => void;
  onPreviewLaunch: () => void;
}

type SettingsSection = 'themes' | 'layout' | 'styles' | 'launch';

function ToggleRow({
  title,
  description,
  checked,
  onToggle,
}: {
  title: string;
  description: string;
  checked: boolean;
  onToggle: () => void;
}) {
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

function SegmentedRow<T extends string>({
  title,
  description,
  value,
  options,
  onSelect,
}: {
  title: string;
  description?: string;
  value: T;
  options: { value: T; label: string }[];
  onSelect: (val: T) => void;
}) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3 sm:px-5">
      <div className="min-w-0">
        <h3 className="text-sm font-semibold text-[var(--text)]">{title}</h3>
        {description && (
          <p className="mt-0.5 text-xs text-[var(--text-muted)]">{description}</p>
        )}
      </div>

      <div className="flex flex-wrap items-center gap-1 rounded-lg border border-[var(--border)] bg-[var(--grid-bg)] p-1">
        {options.map((opt) => {
          const active = value === opt.value;
          return (
            <button
              key={opt.value}
              type="button"
              onClick={() => onSelect(opt.value)}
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
  );
}

export function SettingsView({
  settings,
  onChange,
  onPreviewLaunch,
}: SettingsViewProps) {
  const [section, setSection] = useState<SettingsSection>('themes');

  const update = <K extends keyof AppSettings>(key: K, val: AppSettings[K]) => {
    onChange({ ...settings, [key]: val });
  };

  const tabs: { id: SettingsSection; label: string }[] = [
    { id: 'themes', label: 'Theme (14)' },
    { id: 'layout', label: 'Bố cục & Kích thước' },
    { id: 'styles', label: 'Style hiển thị' },
    { id: 'launch', label: 'Mở app & Icon' },
  ];

  return (
    <div className="anim-panel-in space-y-4 pb-8">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="font-display text-xl font-bold tracking-tight text-[var(--text)] sm:text-2xl">
            Cá nhân hóa giao diện
          </h1>
          <p className="mt-0.5 text-xs text-[var(--text-muted)] sm:text-sm">
            14 theme, 8 style dự đoán, 6 animation thinking, style nút, bảng và icon APK.
          </p>
        </div>

        <button
          type="button"
          onClick={() => onChange(DEFAULT_SETTINGS)}
          className="btn-3d btn-3d-neutral px-3.5 py-2 text-xs"
        >
          <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
          <span>Mặc định</span>
        </button>
      </div>

      {/* Category Sub-Tabs */}
      <div className="board-scroll flex items-center gap-1.5 overflow-x-auto rounded-xl border border-[var(--border)] bg-[var(--surface)] p-1">
        {tabs.map((tab) => {
          const active = section === tab.id;
          return (
            <button
              key={tab.id}
              type="button"
              onClick={() => setSection(tab.id)}
              className="shrink-0 cursor-pointer whitespace-nowrap rounded-lg px-3.5 py-2 text-xs font-bold transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
              style={{
                backgroundColor: active ? 'var(--accent)' : 'transparent',
                color: active ? 'var(--accent-text)' : 'var(--text-muted)',
              }}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      {/* Section 1: 9 Themes */}
      {section === 'themes' && (
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {THEMES.map((theme) => {
            const isActive = settings.theme === theme.id;
            const p = theme.preview;
            return (
              <button
                key={theme.id}
                type="button"
                onClick={() => update('theme', theme.id as ThemeId)}
                aria-pressed={isActive}
                className="flex h-full cursor-pointer flex-col overflow-hidden text-left focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
                style={{
                  backgroundColor: p.surface,
                  border: `1.5px solid ${isActive ? p.accent : p.border}`,
                  borderRadius: '14px',
                }}
              >
                <div
                  className="p-3"
                  style={{
                    backgroundColor: p.bg,
                    borderBottom: `1px solid ${p.border}`,
                    fontFamily: p.isMono
                      ? '"JetBrains Mono", monospace'
                      : '"Plus Jakarta Sans", sans-serif',
                  }}
                >
                  <div className="mb-2 flex items-center justify-between">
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
                        className="h-3.5 w-3.5 rounded-full"
                        style={{ backgroundColor: p.low }}
                      />
                      <span
                        className="h-3.5 w-3.5 rounded-full"
                        style={{ backgroundColor: p.high }}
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
                          theme.isLight || theme.id === 'atelier' || theme.id === 'claude'
                            ? '#ffffff'
                            : '#0b0e14',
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
                          theme.id === 'codex' ||
                          theme.id === 'claude' ||
                          theme.id === 'forest' ||
                          theme.id === 'dracula' ||
                          theme.id === 'ocean' ||
                          theme.id === 'rosewood'
                            ? '#0b0e14'
                            : '#ffffff',
                      }}
                    >
                      H
                    </div>
                    <div
                      className="rounded-md py-1 text-center text-[10px] font-bold"
                      style={{
                        backgroundColor: p.accent,
                        boxShadow: `0 2.5px 0 ${p.accentLip}`,
                        color: theme.isLight || theme.id === 'cyber' ? '#ffffff' : '#111315',
                      }}
                    >
                      Dự đoán
                    </div>
                  </div>
                </div>

                <div className="flex flex-1 flex-col p-3">
                  <div className="flex items-baseline justify-between gap-2">
                    <h3
                      className="text-sm font-bold"
                      style={{ color: p.text }}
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
      )}

      {/* Section 2: Layout & Sizes */}
      {section === 'layout' && (
        <div className="space-y-4">
          <section className="surface-card divide-y divide-[var(--border)]">
            {/* UI Scale slider */}
            <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3.5 sm:px-5">
              <div>
                <h3 className="text-sm font-semibold text-[var(--text)]">
                  Tỷ lệ kích thước UI/UX
                </h3>
                <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                  Phóng to hoặc thu nhỏ toàn bộ cỡ chữ và thành phần ({Math.round(settings.uiScale * 100)}%).
                </p>
              </div>
              <div className="flex items-center gap-3">
                <input
                  type="range"
                  min={0.85}
                  max={1.15}
                  step={0.05}
                  value={settings.uiScale}
                  onChange={(e) => update('uiScale', parseFloat(e.target.value))}
                  aria-label="Tỷ lệ kích thước UI/UX"
                  className="h-2 w-36 cursor-pointer accent-[var(--accent)]"
                />
                <span className="font-mono-num w-11 text-right text-xs font-bold text-[var(--text)]">
                  {Math.round(settings.uiScale * 100)}%
                </span>
              </div>
            </div>

            <SegmentedRow<SpacingDensity>
              title="Mật độ khoảng cách"
              description="Điều chỉnh khe hở giữa các vùng hiển thị."
              value={settings.spacingDensity}
              options={[
                { value: 'tight', label: 'Gọn' },
                { value: 'normal', label: 'Chuẩn' },
                { value: 'spacious', label: 'Thoáng' },
              ]}
              onSelect={(v) => update('spacingDensity', v)}
            />

            <SegmentedRow<ButtonPosition>
              title="Vị trí cụm nút bấm"
              description="Đặt thanh nút ở dưới đáy hoặc ngay dưới khung kết quả."
              value={settings.buttonPosition}
              options={[
                { value: 'bottom', label: 'Dưới đáy' },
                { value: 'top', label: 'Trên đỉnh' },
              ]}
              onSelect={(v) => update('buttonPosition', v)}
            />

            <SegmentedRow<ButtonLayout>
              title="Bố cục nút bấm"
              description="Tự động theo máy, kiểu điện thoại, kiểu iPad 2 tay, hoặc đảo vị trí H ↔ L."
              value={settings.buttonLayout}
              options={[
                { value: 'auto', label: 'Tự động' },
                { value: 'phone', label: 'Điện thoại' },
                { value: 'tablet', label: 'iPad 2 tay' },
                { value: 'reverse', label: 'Đảo H ↔ L' },
              ]}
              onSelect={(v) => update('buttonLayout', v)}
            />

            <SegmentedRow<ButtonHeight>
              title="Chiều cao nút bấm"
              value={settings.buttonHeight}
              options={[
                { value: 'compact', label: 'Gọn' },
                { value: 'normal', label: 'Chuẩn' },
                { value: 'tall', label: 'Lớn' },
              ]}
              onSelect={(v) => update('buttonHeight', v)}
            />

            <SegmentedRow<ResultHeight>
              title="Chiều cao vùng kết quả"
              value={settings.resultHeight}
              options={[
                { value: 'compact', label: 'Gọn' },
                { value: 'normal', label: 'Chuẩn' },
                { value: 'tall', label: 'Lớn' },
              ]}
              onSelect={(v) => update('resultHeight', v)}
            />

            <SegmentedRow<BoardRatio>
              title="Tỷ lệ không gian hai bảng"
              value={settings.boardRatio}
              options={[
                { value: 'balanced', label: 'Cân bằng 1:1' },
                { value: 'dragon', label: 'Ưu tiên Rồng' },
                { value: 'bead', label: 'Ưu tiên Hạt' },
              ]}
              onSelect={(v) => update('boardRatio', v)}
            />

            <SegmentedRow<BoardSize>
              title="Kích thước ô bảng"
              value={settings.boardSize}
              options={[
                { value: 'auto', label: 'Tự động' },
                { value: 'compact', label: 'Gọn' },
                { value: 'regular', label: 'Chuẩn' },
                { value: 'large', label: 'Lớn' },
              ]}
              onSelect={(v) => update('boardSize', v)}
            />
          </section>

          <section className="surface-card divide-y divide-[var(--border)]">
            <ToggleRow
              title="Hiển thị Bảng Đường Rồng"
              description="Bật hoặc tắt bảng đường rồng (Big Road) trên màn hình chính."
              checked={settings.showBigRoad}
              onToggle={() => update('showBigRoad', !settings.showBigRoad)}
            />
            <ToggleRow
              title="Hiển thị Bảng Hạt"
              description="Bật hoặc tắt bảng hạt (Bead Plate 6 hàng) trên màn hình chính."
              checked={settings.showBeadPlate}
              onToggle={() => update('showBeadPlate', !settings.showBeadPlate)}
            />
            <ToggleRow
              title="Hiển thị số thứ tự trên hạt"
              description="Gắn số phiên nhỏ ở góc mỗi hạt trên dải 15 hạt và bảng hạt."
              checked={settings.showBeadIndex}
              onToggle={() => update('showBeadIndex', !settings.showBeadIndex)}
            />
          </section>
        </div>
      )}

      {/* Section 3: Visual Styles */}
      {section === 'styles' && (
        <div className="space-y-4">
          <section className="surface-card divide-y divide-[var(--border)]">
            <SegmentedRow<ResultStyle>
              title="Style Tỷ lệ dự đoán tiếp theo"
              description="8 kiểu bố trí vùng thông báo / kết quả dự đoán rộng và rõ nét."
              value={settings.resultStyle}
              options={[
                { value: 'hero', label: 'Hero' },
                { value: 'spotlight', label: 'Spotlight' },
                { value: 'dashboard', label: 'Dashboard' },
                { value: 'ring', label: 'Vòng tròn' },
                { value: 'editorial', label: 'Tối giản rộng' },
                { value: 'cards', label: 'Hai thẻ' },
                { value: 'split', label: 'Thanh lớn' },
                { value: 'compact', label: 'Gọn' },
              ]}
              onSelect={(v) => update('resultStyle', v)}
            />

            <SegmentedRow<ButtonStyle>
              title="Style nút bấm"
              description="Chọn nút 3D nổi, phẳng, viền hoặc bo tròn."
              value={settings.buttonStyle}
              options={[
                { value: '3d', label: '3D Nổi' },
                { value: 'flat', label: 'Phẳng' },
                { value: 'outline', label: 'Viền' },
                { value: 'pill', label: 'Bo tròn' },
              ]}
              onSelect={(v) => update('buttonStyle', v)}
            />

            <SegmentedRow<BoardStyle>
              title="Style bảng cầu"
              description="Áp dụng cho cả Bảng Đường Rồng và Bảng Hạt."
              value={settings.boardStyle}
              options={[
                { value: 'classic', label: 'Kinh điển' },
                { value: 'filled', label: 'Khối đầy' },
                { value: 'minimal', label: 'Tối giản' },
                { value: 'bordered', label: 'Viền đậm' },
              ]}
              onSelect={(v) => update('boardStyle', v)}
            />

            <SegmentedRow<AnimationStyle>
              title="Style hiệu ứng animation"
              description="Kiểu rơi hạt, vòng đường rồng và chuyển cảnh."
              value={settings.animationStyle}
              options={[
                { value: 'spring', label: 'Nảy đàn hồi' },
                { value: 'smooth', label: 'Mượt nhẹ' },
                { value: 'zoom', label: 'Phóng to' },
                { value: 'instant', label: 'Tức thì' },
              ]}
              onSelect={(v) => update('animationStyle', v)}
            />
          </section>

          <section className="surface-card divide-y divide-[var(--border)]">
            <ToggleRow
              title="Hiệu ứng chuyển động"
              description="Tự động tắt khi dùng theme Lite 60fps hoặc kiểu Tức thì."
              checked={settings.animations}
              onToggle={() => update('animations', !settings.animations)}
            />
            <ToggleRow
              title="Giả lập thinking (mô phỏng suy nghĩ)"
              description="Chạy hiệu ứng phân tích ngắn trước khi hiện tỷ lệ. Chỉ là hiệu ứng giao diện, không phải AI."
              checked={settings.simulateThinking}
              onToggle={() =>
                update('simulateThinking', !settings.simulateThinking)
              }
            />
            <SegmentedRow<ThinkingAnimStyle>
              title="Style animation thinking (6 kiểu)"
              description="Chọn kiểu hoạt ảnh hiển thị trong vùng thông báo khi đang mô phỏng phân tích."
              value={settings.thinkingAnimStyle}
              options={[
                { value: 'scanner', label: 'Quét tia' },
                { value: 'pulse', label: 'Sóng radar' },
                { value: 'matrix', label: 'Sóng cột' },
                { value: 'orbit', label: 'Quỹ đạo L/H' },
                { value: 'typewriter', label: 'Terminal CLI' },
                { value: 'shimmer', label: 'Ánh quét' },
              ]}
              onSelect={(v) => update('thinkingAnimStyle', v)}
            />
            <div className="px-4 py-3.5 sm:px-5">
              <div className="mb-2 flex items-center justify-between">
                <span className="text-xs font-semibold text-[var(--text-muted)]">
                  Xem trước hiệu ứng thinking đang chọn
                </span>
                <span className="font-mono-num text-[10px] font-semibold uppercase text-[var(--accent)]">
                  {settings.thinkingAnimStyle}
                </span>
              </div>
              <div className="flex min-h-[78px] items-center justify-center rounded-xl border border-[var(--border)] bg-[var(--grid-bg)] px-3 py-3">
                <ThinkingVisual
                  style={settings.thinkingAnimStyle}
                  stepText="Đang đối chiếu bệt & đuôi rồng..."
                  stepIndex={1}
                />
              </div>
            </div>
          </section>
        </div>
      )}

      {/* Section 4: Launch Animation & APK Icon Style */}
      {section === 'launch' && (
        <div className="space-y-4">
          <section className="surface-card divide-y divide-[var(--border)]">
            <SegmentedRow<LaunchAnimStyle>
              title="Animation lúc mở app / APK"
              description="Hiệu ứng splash khi khởi động ứng dụng."
              value={settings.launchAnimStyle}
              options={[
                { value: 'ring', label: 'Vòng rồng' },
                { value: 'pulse', label: 'Nhịp sáng' },
                { value: 'curtain', label: 'Mở màn' },
                { value: 'none', label: 'Tắt' },
              ]}
              onSelect={(v) => update('launchAnimStyle', v)}
            />

            <div className="flex items-center justify-between gap-4 px-4 py-3 sm:px-5">
              <div>
                <h3 className="text-sm font-semibold text-[var(--text)]">
                  Xem thử hiệu ứng mở app
                </h3>
                <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                  Chạy ngay animation đã chọn trên toàn màn hình.
                </p>
              </div>
              <button
                type="button"
                onClick={onPreviewLaunch}
                disabled={settings.launchAnimStyle === 'none'}
                className="btn-3d btn-3d-accent px-4 py-2 text-xs"
              >
                <Play className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Xem thử</span>
              </button>
            </div>
          </section>

          <section className="surface-card p-4 sm:p-5">
            <div className="mb-3">
              <h3 className="text-sm font-semibold text-[var(--text)]">
                Style icon APK
              </h3>
              <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                Bản web đổi logo trực tiếp; bản APK Native Kotlin sẽ đổi icon ngoài màn hình chính Android qua activity-alias.
              </p>
            </div>

            <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
              {ICON_STYLES.map((icon) => {
                const active = settings.appIconStyle === icon.id;
                return (
                  <button
                    key={icon.id}
                    type="button"
                    onClick={() => update('appIconStyle', icon.id as AppIconStyle)}
                    aria-pressed={active}
                    className="flex cursor-pointer flex-col items-center gap-2 rounded-xl border p-3 transition-colors focus-visible:outline-2 focus-visible:outline-[var(--accent)]"
                    style={{
                      backgroundColor: active
                        ? 'var(--surface-2)'
                        : 'var(--grid-bg)',
                      borderColor: active ? 'var(--accent)' : 'var(--border)',
                    }}
                  >
                    <AppIconMark styleId={icon.id} size={52} className="rounded-xl" />
                    <span className="text-xs font-bold text-[var(--text)]">
                      {icon.name}
                    </span>
                    <span
                      className="text-[10px] font-semibold"
                      style={{
                        color: active ? 'var(--accent)' : 'var(--text-subtle)',
                      }}
                    >
                      {active ? 'Đang chọn' : 'Chọn icon'}
                    </span>
                  </button>
                );
              })}
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
