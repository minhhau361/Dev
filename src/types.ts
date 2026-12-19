export type Token = 'L' | 'H';

export type ThemeId = 'atelier' | 'codex' | 'claude';

export type BoardSize = 'auto' | 'compact' | 'regular' | 'large';

export type TabId = 'board' | 'settings';

export interface AppSettings {
  theme: ThemeId;
  animations: boolean;
  showBeadIndex: boolean;
  showBigRoad: boolean;
  showBeadPlate: boolean;
  simulateThinking: boolean;
  boardSize: BoardSize;
}

export interface BigRoadCell {
  col: number;
  row: number;
  token: Token;
  sessionIndex: number; // 1-based
  streakLength: number;
  isTurn: boolean;
  isLatest: boolean;
}

export interface BeadCell {
  col: number;
  row: number;
  token: Token;
  sessionIndex: number; // 1-based
  isLatest: boolean;
}

export interface HistoryStats {
  total: number;
  lowCount: number;
  highCount: number;
  currentStreakToken: Token | null;
  currentStreakLength: number;
  maxLowStreak: number;
  maxHighStreak: number;
  dragonRuns: number; // Number of streaks >= 4
}

export interface ThemeDefinition {
  id: ThemeId;
  name: string;
  subtitle: string;
  description: string;
  promptLabel?: string;
  preview: {
    bg: string;
    surface: string;
    border: string;
    text: string;
    muted: string;
    accent: string;
    accentLip: string;
    low: string;
    lowLip: string;
    high: string;
    highLip: string;
    isMono: boolean;
  };
}
