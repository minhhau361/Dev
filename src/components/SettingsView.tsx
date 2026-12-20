import { useState } from 'react';
import {
  AlertTriangle,
  Check,
  FlaskConical,
  Maximize2,
  Play,
  RotateCcw,
  ShieldCheck,
  X,
} from 'lucide-react';
import {
  BENCHMARK_ROWS,
  findBenchmarkRow,
  getActiveConfigKey,
  LogicConfig,
} from '../predictionEngine';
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
  LogicMinSessions,
  LogicWindow,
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

type SettingsSection = 'themes' | 'layout' | 'styles' | 'launch' | 'logic';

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
  const [chartZoomOpen, setChartZoomOpen] = useState(false);

  const update = <K extends keyof AppSettings>(key: K, val: AppSettings[K]) => {
    onChange({ ...settings, [key]: val });
  };

  const logicConfig: LogicConfig = {
    mode: settings.logicMode,
    window: settings.logicWindow,
    minSessions: settings.logicMinSessions,
    deterministicTie: settings.logicDeterministicTie,
  };
  const activeBenchmark = findBenchmarkRow(logicConfig);
  const activeConfigKey = getActiveConfigKey(logicConfig);
  const isOddSliding =
    settings.logicMode === 'fixed' &&
    settings.logicWindow === 'sliding' &&
    settings.logicMinSessions === 15;

  const tabs: { id: SettingsSection; label: string }[] = [
    { id: 'themes', label: 'Theme (14)' },
    { id: 'layout', label: 'Bố cục & Kích thước' },
    { id: 'styles', label: 'Style hiển thị' },
    { id: 'launch', label: 'Mở app & Icon' },
    { id: 'logic', label: 'Logic (Thử nghiệm)' },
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
            14 theme, 8 style dự đoán, 6 animation thinking, style nút, icon APK và 2 chế độ logic dự đoán.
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

      {/* Section 5: Prediction Logic Selector & Expert Benchmark */}
      {section === 'logic' && (
        <div className="space-y-4">
          {/* 2 Primary Switchable Mode Cards */}
          <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
            {/* Mode 1: Legacy (Default / Recommended) */}
            <button
              type="button"
              onClick={() => update('logicMode', 'legacy')}
              aria-pressed={settings.logicMode === 'legacy'}
              className="flex h-full cursor-pointer flex-col justify-between rounded-2xl border p-4 text-left transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
              style={{
                backgroundColor:
                  settings.logicMode === 'legacy'
                    ? 'var(--surface-2)'
                    : 'var(--surface)',
                borderColor:
                  settings.logicMode === 'legacy'
                    ? 'var(--accent)'
                    : 'var(--border)',
                borderWidth: settings.logicMode === 'legacy' ? '2px' : '1px',
              }}
            >
              <div>
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span
                      className="flex h-8 w-8 items-center justify-center rounded-lg"
                      style={{
                        backgroundColor: 'var(--low-soft)',
                        color: 'var(--low-top)',
                      }}
                    >
                      <ShieldCheck className="h-4 w-4" aria-hidden="true" />
                    </span>
                    <div>
                      <h3 className="text-sm font-bold text-[var(--text)]">
                        Logic gốc (Exp-10)
                      </h3>
                      <p className="font-mono-num text-[11px] text-[var(--text-muted)]">
                        Mặc định · Chia nguyên //
                      </p>
                    </div>
                  </div>
                  <span
                    className="rounded px-2 py-0.5 text-[10px] font-bold uppercase tracking-wide"
                    style={{
                      backgroundColor: 'var(--low-soft)',
                      color: 'var(--low-top)',
                      border: '1px solid var(--low)',
                    }}
                  >
                    Khuyên dùng
                  </span>
                </div>

                <p className="mt-3 text-xs leading-relaxed text-[var(--text-muted)]">
                  Giữ nguyên công thức ban đầu: dùng toàn bộ lịch sử từ 10 phiên, chia nguyên{' '}
                  <code className="font-mono-num rounded bg-[var(--grid-bg)] px-1 py-0.5 text-[11px] text-[var(--text)]">
                    trunc(L × 100 / n)
                  </code>
                  , nếu ra 50 sẽ tung đồng xu 53/47. Đảm bảo khớp 100% với bản đối chiếu cũ.
                </p>
              </div>

              <div className="mt-3 flex items-center justify-between border-t border-[var(--border)] pt-2.5 text-[11px]">
                <span className="font-mono-num text-[var(--text-muted)]">
                  Gãy ≥6: <strong className="text-[var(--text)]">2,17%</strong> · Chọn L: 44,69%
                </span>
                <span
                  className="inline-flex items-center gap-1 font-bold"
                  style={{
                    color:
                      settings.logicMode === 'legacy'
                        ? 'var(--accent)'
                        : 'var(--text-subtle)',
                  }}
                >
                  {settings.logicMode === 'legacy' && (
                    <Check className="h-3.5 w-3.5 stroke-[3]" />
                  )}
                  {settings.logicMode === 'legacy' ? 'Đang dùng' : 'Chọn'}
                </span>
              </div>
            </button>

            {/* Mode 2: Expert Fixed (Experiment) */}
            <button
              type="button"
              onClick={() => update('logicMode', 'fixed')}
              aria-pressed={settings.logicMode === 'fixed'}
              className="flex h-full cursor-pointer flex-col justify-between rounded-2xl border p-4 text-left transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--accent)]"
              style={{
                backgroundColor:
                  settings.logicMode === 'fixed'
                    ? 'var(--surface-2)'
                    : 'var(--surface)',
                borderColor:
                  settings.logicMode === 'fixed'
                    ? 'var(--accent)'
                    : 'var(--border)',
                borderWidth: settings.logicMode === 'fixed' ? '2px' : '1px',
              }}
            >
              <div>
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span
                      className="flex h-8 w-8 items-center justify-center rounded-lg"
                      style={{
                        backgroundColor: 'var(--high-soft)',
                        color: 'var(--accent)',
                      }}
                    >
                      <FlaskConical className="h-4 w-4" aria-hidden="true" />
                    </span>
                    <div>
                      <h3 className="text-sm font-bold text-[var(--text)]">
                        Logic chuyên gia đã fix
                      </h3>
                      <p className="font-mono-num text-[11px] text-[var(--text-muted)]">
                        {settings.logicMode === 'fixed'
                          ? activeConfigKey
                          : 'Mặc định: S10 (Fix Full)'}
                      </p>
                    </div>
                  </div>
                  <span
                    className="rounded px-2 py-0.5 text-[10px] font-bold uppercase tracking-wide"
                    style={{
                      backgroundColor: 'var(--surface-3)',
                      color: 'var(--accent)',
                      border: '1px solid var(--accent)',
                    }}
                  >
                    Experiment
                  </span>
                </div>

                <p className="mt-3 text-xs leading-relaxed text-[var(--text-muted)]">
                  Thay chia nguyên bằng so sánh nguyên chính xác{' '}
                  <code className="font-mono-num rounded bg-[var(--grid-bg)] px-1 py-0.5 text-[11px] text-[var(--text)]">
                    L×2 − n
                  </code>{' '}
                  (xóa 143 lỗi lệch −5,6% Tài), làm tròn Banker&apos;s và tùy chọn phá hòa tất định
                  bám phiên cuối.
                </p>
              </div>

              <div className="mt-3 flex items-center justify-between border-t border-[var(--border)] pt-2.5 text-[11px]">
                <span className="font-mono-num text-[var(--text-muted)]">
                  Tốt nhất (S10 Full):{' '}
                  <strong style={{ color: 'var(--low-top)' }}>1,16%</strong> gãy
                </span>
                <span
                  className="inline-flex items-center gap-1 font-bold"
                  style={{
                    color:
                      settings.logicMode === 'fixed'
                        ? 'var(--accent)'
                        : 'var(--text-subtle)',
                  }}
                >
                  {settings.logicMode === 'fixed' && (
                    <Check className="h-3.5 w-3.5 stroke-[3]" />
                  )}
                  {settings.logicMode === 'fixed' ? 'Đang dùng' : 'Thử nghiệm'}
                </span>
              </div>
            </button>
          </div>

          {/* Sub-options when Experiment / Fixed Mode is active */}
          {settings.logicMode === 'fixed' && (
            <section className="surface-card divide-y divide-[var(--border)]">
              <div className="flex flex-wrap items-center justify-between gap-2 px-4 py-3 sm:px-5">
                <div>
                  <h3 className="text-sm font-semibold text-[var(--text)]">
                    Preset nhanh theo benchmark
                  </h3>
                  <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                    Chọn cấu hình tối ưu đã kiểm chứng trên 6 bàn × 316 phiên.
                  </p>
                </div>
                <div className="flex flex-wrap gap-1.5">
                  <button
                    type="button"
                    onClick={() =>
                      onChange({
                        ...settings,
                        logicMode: 'fixed',
                        logicWindow: 'sliding',
                        logicMinSessions: 10,
                        logicDeterministicTie: true,
                      })
                    }
                    className="btn-3d btn-3d-neutral px-2.5 py-1.5 text-[11px]"
                    style={{
                      borderColor:
                        activeConfigKey === 'S10 (Fix Full)'
                          ? 'var(--accent)'
                          : undefined,
                    }}
                  >
                    S10 Fix Full (1,16%)
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      onChange({
                        ...settings,
                        logicMode: 'fixed',
                        logicWindow: 'expanding',
                        logicMinSessions: 10,
                        logicDeterministicTie: false,
                      })
                    }
                    className="btn-3d btn-3d-neutral px-2.5 py-1.5 text-[11px]"
                    style={{
                      borderColor:
                        activeConfigKey === 'Exp-10 (Fix //)'
                          ? 'var(--accent)'
                          : undefined,
                    }}
                  >
                    Exp-10 Fix // (2,02%)
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      onChange({
                        ...settings,
                        logicMode: 'fixed',
                        logicWindow: 'sliding',
                        logicMinSessions: 15,
                        logicDeterministicTie: true,
                      })
                    }
                    className="btn-3d btn-3d-neutral px-2.5 py-1.5 text-[11px]"
                    style={{
                      borderColor:
                        activeConfigKey === 'S15 (Gốc = Fix)'
                          ? 'var(--accent)'
                          : undefined,
                    }}
                  >
                    S15 Tự sạch (1,30%)
                  </button>
                </div>
              </div>

              <SegmentedRow<LogicWindow>
                title="Cửa sổ dữ liệu"
                description="Tích lũy lấy toàn bộ lịch sử; Cửa sổ trượt chỉ xét N phiên gần nhất."
                value={settings.logicWindow}
                options={[
                  { value: 'sliding', label: 'Cửa sổ trượt (Sliding)' },
                  { value: 'expanding', label: 'Tích lũy (Expanding)' },
                ]}
                onSelect={(v) => update('logicWindow', v)}
              />

              <SegmentedRow<'10' | '15'>
                title="Số phiên tối thiểu (MIN_SESSIONS)"
                description="Cần đủ số phiên này mới bắt đầu dự đoán; với Sliding-15 (số lẻ) không bao giờ hòa 50/50."
                value={String(settings.logicMinSessions) as '10' | '15'}
                options={[
                  { value: '10', label: '10 phiên' },
                  { value: '15', label: '15 phiên' },
                ]}
                onSelect={(v) =>
                  update('logicMinSessions', Number(v) as LogicMinSessions)
                }
              />

              <div className="flex items-center justify-between gap-4 px-4 py-3 sm:px-5">
                <div>
                  <h3 className="text-sm font-semibold text-[var(--text)]">
                    Phá hòa tất định (Fix Full)
                  </h3>
                  <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                    {isOddSliding
                      ? 'Cửa sổ trượt 15 phiên là số lẻ nên luôn có 0% phiên hòa — tùy chọn này không ảnh hưởng.'
                      : settings.logicWindow === 'expanding'
                        ? 'Lưu ý benchmark: trên Tích lũy (Expanding), Fix Full làm tăng xác suất gãy (2,33%–2,36%). Nên tắt để dùng Fix //.'
                        : 'Bật: khi hòa 5-5 (24,56%), bám phiên cuối thay vì tung xu → giảm gãy từ 1,41% xuống 1,16%.'}
                  </p>
                </div>
                <button
                  type="button"
                  role="switch"
                  disabled={isOddSliding}
                  aria-checked={settings.logicDeterministicTie && !isOddSliding}
                  onClick={() =>
                    update(
                      'logicDeterministicTie',
                      !settings.logicDeterministicTie
                    )
                  }
                  className="relative h-7 w-12 shrink-0 cursor-pointer rounded-full border border-[var(--border-strong)] transition-colors duration-200 disabled:cursor-not-allowed disabled:opacity-45"
                  style={{
                    backgroundColor:
                      settings.logicDeterministicTie && !isOddSliding
                        ? 'var(--accent)'
                        : 'var(--surface-3)',
                  }}
                >
                  <span
                    className="block h-5 w-5 rounded-full bg-white shadow transition-transform duration-200"
                    style={{
                      transform:
                        settings.logicDeterministicTie && !isOddSliding
                          ? 'translateX(22px)'
                          : 'translateX(3px)',
                    }}
                  />
                </button>
              </div>
            </section>
          )}

          {/* Active Config Metrics Strip */}
          {activeBenchmark && (
            <section className="surface-card p-4 sm:px-5">
              <div className="mb-2.5 flex flex-wrap items-center justify-between gap-2">
                <span className="text-xs font-bold text-[var(--text)]">
                  Chỉ số thực tế cấu hình đang chọn:{' '}
                  <span style={{ color: 'var(--accent)' }}>
                    {activeBenchmark.label}
                  </span>
                </span>
                <span className="font-mono-num text-[11px] text-[var(--text-muted)]">
                  p-value = {activeBenchmark.pValue} (so với 50/50)
                </span>
              </div>
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-3 lg:grid-cols-6">
                {[
                  { label: 'Tỷ lệ hòa', value: activeBenchmark.tiesPct },
                  {
                    label: 'Lỗi chia //',
                    value: String(activeBenchmark.asymBugs),
                    warn: activeBenchmark.asymBugs > 0,
                  },
                  { label: 'Chọn L', value: activeBenchmark.predLPct },
                  {
                    label: 'Gãy ≥6 thua',
                    value: activeBenchmark.fail6Pct,
                    good: activeBenchmark.isBestFail,
                  },
                  { label: 'MaxL TB', value: activeBenchmark.maxLoseAvg },
                  { label: 'Gãy / 28 lần', value: activeBenchmark.bust28Pct },
                ].map((stat) => (
                  <div
                    key={stat.label}
                    className="rounded-xl border border-[var(--border)] bg-[var(--grid-bg)] px-3 py-2"
                  >
                    <div className="text-[10px] font-semibold uppercase tracking-wide text-[var(--text-subtle)]">
                      {stat.label}
                    </div>
                    <div
                      className="font-mono-num mt-0.5 text-sm font-extrabold"
                      style={{
                        color: stat.warn
                          ? 'var(--high-top)'
                          : stat.good
                            ? 'var(--low-top)'
                            : 'var(--text)',
                      }}
                    >
                      {stat.value}
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* Full 10-Row Benchmark Table */}
          <section className="surface-card overflow-hidden">
            <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[var(--border)] px-4 py-3 sm:px-5">
              <div>
                <h3 className="text-sm font-semibold text-[var(--text)]">
                  Bảng benchmark 9 cấu hình vs Chuẩn 50/50
                </h3>
                <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                  Dữ liệu taixiu_300k.csv (6 bàn × 316 phiên · 2.000 lượt Monte Carlo). Chạm dòng để chuyển nhanh.
                </p>
              </div>
            </div>

            <div className="board-scroll overflow-x-auto">
              <table className="w-full min-w-[720px] border-collapse text-left font-mono-num text-[11px]">
                <thead>
                  <tr className="border-b border-[var(--border)] bg-[var(--grid-bg)] text-[10px] uppercase tracking-wide text-[var(--text-subtle)]">
                    <th className="px-3.5 py-2.5 font-semibold">Cấu hình</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">Hòa</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">Lỗi //</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">Chọn L</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">Đúng</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">p-val</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">Gãy ≥6</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">MaxL TB</th>
                    <th className="px-2.5 py-2.5 text-right font-semibold">Gãy 28</th>
                    <th className="px-3.5 py-2.5 text-right font-semibold">Gãy 100</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[var(--border)]">
                  {BENCHMARK_ROWS.map((row) => {
                    const isSelected = activeBenchmark?.id === row.id;
                    const clickable = Boolean(row.match);
                    return (
                      <tr
                        key={row.id}
                        onClick={() => {
                          if (!row.match) return;
                          if (row.match.mode === 'legacy') {
                            update('logicMode', 'legacy');
                          } else {
                            onChange({
                              ...settings,
                              logicMode: 'fixed',
                              logicWindow:
                                row.match.window ?? settings.logicWindow,
                              logicMinSessions:
                                row.match.minSessions ??
                                settings.logicMinSessions,
                              logicDeterministicTie:
                                row.match.deterministicTie ??
                                settings.logicDeterministicTie,
                            });
                          }
                        }}
                        className={`transition-colors ${
                          clickable
                            ? 'cursor-pointer hover:bg-[var(--surface-2)]'
                            : 'opacity-80'
                        }`}
                        style={{
                          backgroundColor: isSelected
                            ? 'var(--surface-2)'
                            : row.isBaseline
                              ? 'var(--grid-bg)'
                              : undefined,
                        }}
                      >
                        <td className="px-3.5 py-2.5 font-sans font-semibold text-[var(--text)]">
                          <div className="flex items-center gap-1.5 whitespace-nowrap">
                            {isSelected && (
                              <span
                                className="inline-block h-2 w-2 rounded-full"
                                style={{ backgroundColor: 'var(--accent)' }}
                              />
                            )}
                            <span>{row.label}</span>
                            {row.isRecommended && (
                              <span className="rounded bg-[var(--low-soft)] px-1.5 py-0.5 text-[9px] font-bold uppercase text-[var(--low-top)]">
                                Mặc định
                              </span>
                            )}
                            {row.isBestFail && (
                              <span className="rounded bg-[var(--high-soft)] px-1.5 py-0.5 text-[9px] font-bold uppercase text-[var(--accent)]">
                                Thấp nhất
                              </span>
                            )}
                          </div>
                        </td>
                        <td className="px-2.5 py-2.5 text-right text-[var(--text-muted)]">
                          {row.tiesPct}
                        </td>
                        <td
                          className="px-2.5 py-2.5 text-right font-semibold"
                          style={{
                            color:
                              row.asymBugs > 0
                                ? 'var(--high-top)'
                                : 'var(--text-subtle)',
                          }}
                        >
                          {row.asymBugs}
                        </td>
                        <td className="px-2.5 py-2.5 text-right text-[var(--text)]">
                          {row.predLPct}
                        </td>
                        <td className="px-2.5 py-2.5 text-right text-[var(--text-muted)]">
                          {row.accPct}
                        </td>
                        <td className="px-2.5 py-2.5 text-right text-[var(--text-muted)]">
                          {row.pValue}
                        </td>
                        <td
                          className="px-2.5 py-2.5 text-right font-bold"
                          style={{
                            color: row.isBestFail
                              ? 'var(--low-top)'
                              : row.isBaseline
                                ? 'var(--accent)'
                                : 'var(--text)',
                          }}
                        >
                          {row.fail6Pct}
                        </td>
                        <td className="px-2.5 py-2.5 text-right text-[var(--text-muted)]">
                          {row.maxLoseAvg}
                        </td>
                        <td className="px-2.5 py-2.5 text-right text-[var(--text-muted)]">
                          {row.bust28Pct}
                        </td>
                        <td className="px-3.5 py-2.5 text-right text-[var(--text-muted)]">
                          {row.bust100Pct}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </section>

          {/* Embedded Expert Benchmark Chart */}
          <section className="surface-card overflow-hidden">
            <div className="flex items-center justify-between gap-2 border-b border-[var(--border)] px-4 py-3 sm:px-5">
              <div>
                <h3 className="text-sm font-semibold text-[var(--text)]">
                  Biểu đồ phân tích từ chuyên gia
                </h3>
                <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                  4 biểu đồ so sánh xác suất gãy, lỗi lệch chia nguyên //, vector dịch chuyển và rủi ro tích lũy.
                </p>
              </div>
              <button
                type="button"
                onClick={() => setChartZoomOpen(true)}
                className="btn-3d btn-3d-neutral shrink-0 px-3 py-1.5 text-xs"
              >
                <Maximize2 className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Phóng to</span>
              </button>
            </div>
            <button
              type="button"
              onClick={() => setChartZoomOpen(true)}
              className="block w-full cursor-zoom-in bg-[#0b1220] p-2 sm:p-3"
              aria-label="Phóng to biểu đồ phân tích benchmark"
            >
              <img
                src="/assets/aistudio/Code_Generated_Image__6__b6101303.png"
                alt="Biểu đồ so sánh MIN_SESSIONS 10 vs 15: bản gốc và bản đã fix điểm yếu tiềm ẩn"
                className="h-auto w-full rounded-lg object-contain"
              />
            </button>
          </section>

          {/* Honest Statistical Disclaimer */}
          <section
            className="flex items-start gap-3 rounded-2xl border p-4"
            style={{
              backgroundColor: 'var(--surface)',
              borderColor: 'var(--border-strong)',
            }}
          >
            <AlertTriangle
              className="mt-0.5 h-4 w-4 shrink-0"
              style={{ color: 'var(--accent)' }}
              aria-hidden="true"
            />
            <div className="space-y-1 text-xs leading-relaxed text-[var(--text-muted)]">
              <p className="font-semibold text-[var(--text)]">
                Lưu ý thống kê quan trọng từ chuyên gia
              </p>
              <p>
                Tất cả 9 cấu hình đều có độ chính xác quanh <strong>48,12% – 50,38%</strong> với{' '}
                <strong>p-value 0,11 – 0,98</strong> so với ngẫu nhiên 50/50. Việc vá lỗi chia
                nguyên <code>//</code> giúp xóa lệch cấu trúc (−5,6% Tài) và giảm nhiễu hòa, không
                tạo ra lợi thế thống kê đảm bảo thắng cược trong dài hạn. Sau 100 lần vào bàn, xác
                suất gặp chuỗi gãy ≥6 vẫn ở mức <strong>68,95% – 90,87%</strong>.
              </p>
            </div>
          </section>

          {/* Zoom Lightbox Modal for Chart */}
          {chartZoomOpen && (
            <div
              role="dialog"
              aria-modal="true"
              aria-label="Xem biểu đồ phóng to"
              className="fixed inset-0 z-50 flex items-center justify-center bg-black/85 p-3 backdrop-blur-sm sm:p-6"
              onClick={() => setChartZoomOpen(false)}
            >
              <div
                className="relative max-h-[92vh] w-full max-w-6xl overflow-auto rounded-2xl border border-[var(--border-strong)] bg-[#0b1220] p-2 sm:p-4"
                onClick={(e) => e.stopPropagation()}
              >
                <button
                  type="button"
                  onClick={() => setChartZoomOpen(false)}
                  aria-label="Đóng biểu đồ"
                  className="absolute right-3 top-3 z-10 flex h-9 w-9 cursor-pointer items-center justify-center rounded-full border border-white/20 bg-black/70 text-white hover:bg-black"
                >
                  <X className="h-4 w-4" />
                </button>
                <img
                  src="/assets/aistudio/Code_Generated_Image__6__b6101303.png"
                  alt="Biểu đồ so sánh MIN_SESSIONS 10 vs 15 phóng to"
                  className="h-auto w-full rounded-lg object-contain"
                />
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
