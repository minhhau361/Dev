export type Token = 'L' | 'H';

export type ThemeId =
  | 'atelier'
  | 'codex'
  | 'claude'
  | 'lite'
  | 'arctic'
  | 'tokyo'
  | 'nord'
  | 'forest'
  | 'amber'
  | 'dracula'
  | 'ocean'
  | 'rosewood'
  | 'paper'
  | 'cyber';

export type BoardSize = 'auto' | 'compact' | 'regular' | 'large';
export type ResultStyle =
  | 'hero'
  | 'spotlight'
  | 'dashboard'
  | 'ring'
  | 'editorial'
  | 'cards'
  | 'split'
  | 'compact';
export type ResultHeight = 'compact' | 'normal' | 'tall';
export type ButtonStyle = '3d' | 'flat' | 'outline' | 'pill';
export type ButtonPosition = 'bottom' | 'top';
export type ButtonLayout = 'auto' | 'phone' | 'tablet' | 'reverse';
export type ButtonHeight = 'compact' | 'normal' | 'tall';
export type BoardStyle = 'classic' | 'filled' | 'minimal' | 'bordered';
export type BoardRatio = 'balanced' | 'dragon' | 'bead';
export type AnimationStyle = 'spring' | 'smooth' | 'zoom' | 'instant';
export type ThinkingAnimStyle =
  | 'scanner'
  | 'pulse'
  | 'matrix'
  | 'orbit'
  | 'typewriter'
  | 'shimmer';
export type LaunchAnimStyle = 'ring' | 'pulse' | 'curtain' | 'none';
export type AppIconStyle = 'obsidian' | 'emerald' | 'crimson' | 'mono';
export type SpacingDensity = 'tight' | 'normal' | 'spacious';
export type LogicMode = 'legacy' | 'fixed';
export type LogicWindow = 'expanding' | 'sliding';
export type LogicMinSessions = 10 | 15;

export type TabId = 'board' | 'settings';

export interface AppSettings {
  theme: ThemeId;
  animations: boolean;
  animationStyle: AnimationStyle;
  thinkingAnimStyle: ThinkingAnimStyle;
  showBeadIndex: boolean;
  showBigRoad: boolean;
  showBeadPlate: boolean;
  simulateThinking: boolean;
  boardSize: BoardSize;
  boardStyle: BoardStyle;
  boardRatio: BoardRatio;
  resultStyle: ResultStyle;
  resultHeight: ResultHeight;
  buttonStyle: ButtonStyle;
  buttonPosition: ButtonPosition;
  buttonLayout: ButtonLayout;
  buttonHeight: ButtonHeight;
  uiScale: number; // 0.85 .. 1.15
  spacingDensity: SpacingDensity;
  launchAnimStyle: LaunchAnimStyle;
  appIconStyle: AppIconStyle;
  logicMode: LogicMode;
  logicWindow: LogicWindow;
  logicMinSessions: LogicMinSessions;
  logicDeterministicTie: boolean;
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
  dragonRuns: number;
}

export interface ThemeDefinition {
  id: ThemeId;
  name: string;
  subtitle: string;
  description: string;
  promptLabel?: string;
  forceNoMotion?: boolean;
  isLight?: boolean;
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
