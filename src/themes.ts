import { AppSettings, ThemeDefinition } from './types';

export const DEFAULT_SETTINGS: AppSettings = {
  theme: 'atelier',
  animations: true,
  showBeadIndex: true,
  showBigRoad: true,
  showBeadPlate: true,
  simulateThinking: false,
  boardSize: 'auto',
};

export const THEMES: ThemeDefinition[] = [
  {
    id: 'atelier',
    name: 'Atelier Obsidian',
    subtitle: 'Theme đề xuất',
    description:
      'Tối sâu obsidian kết hợp ngọc lục bảo (L), đỏ hồng ngọc (H) và điểm nhấn vàng hổ phách.',
    preview: {
      bg: '#0b0e14',
      surface: '#131822',
      border: 'rgba(255,255,255,0.12)',
      text: '#f3f6fb',
      muted: '#93a0b8',
      accent: '#f59e0b',
      accentLip: '#b45309',
      low: '#10b981',
      lowLip: '#047857',
      high: '#f43f5e',
      highLip: '#be123c',
      isMono: false,
    },
  },
  {
    id: 'codex',
    name: 'Codex CLI',
    subtitle: 'Vibe OpenAI Codex terminal',
    description:
      'Phong cách dòng lệnh sắc nét với font JetBrains Mono, nền đen xanh slate, sắc xanh cyan và mint.',
    promptLabel: 'codex>',
    preview: {
      bg: '#0a0d12',
      surface: '#11161d',
      border: '#263142',
      text: '#e6edf3',
      muted: '#8b9bb0',
      accent: '#38bdf8',
      accentLip: '#0369a1',
      low: '#38bdf8',
      lowLip: '#0284c7',
      high: '#4ade80',
      highLip: '#15803d',
      isMono: true,
    },
  },
  {
    id: 'claude',
    name: 'Claude Code CLI',
    subtitle: 'Vibe Anthropic Claude Code',
    description:
      'Than ấm dịu mắt đặc trưng với điểm nhấn đất nung terracotta (L) và xanh sage kem (H).',
    promptLabel: 'claude>',
    preview: {
      bg: '#151210',
      surface: '#1d1916',
      border: 'rgba(245,226,206,0.16)',
      text: '#f6efe6',
      muted: '#b5a697',
      accent: '#d97757',
      accentLip: '#96452b',
      low: '#d97757',
      lowLip: '#9c492e',
      high: '#7eb2a1',
      highLip: '#487568',
      isMono: false,
    },
  },
  {
    id: 'lite',
    name: 'Lite 60fps',
    subtitle: 'Siêu nhẹ · Không animation',
    description:
      'Giao diện phẳng siêu nhẹ tối ưu 60fps: tắt hoàn toàn blur, glow và animation, giữ nguyên nút 3D rõ nét.',
    forceNoMotion: true,
    preview: {
      bg: '#101418',
      surface: '#181e24',
      border: '#2c3642',
      text: '#f1f5f9',
      muted: '#94a3b8',
      accent: '#eab308',
      accentLip: '#a16207',
      low: '#22c55e',
      lowLip: '#15803d',
      high: '#ef4444',
      highLip: '#b91c1c',
      isMono: false,
    },
  },
];

export const BOARD_CELL_PX = {
  auto: 32,
  compact: 24,
  regular: 32,
  large: 40,
} as const;
