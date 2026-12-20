import { LogicMinSessions, LogicMode, LogicWindow } from './types';

export interface Prediction {
  firstPercent: number;
  secondPercent: number;
  firstText: string;
  secondText: string;
  /** Optional diagnostic note describing which branch triggered */
  usedMode?: LogicMode;
  configKey?: string;
}

export interface LogicConfig {
  mode: LogicMode;
  window: LogicWindow;
  minSessions: LogicMinSessions;
  deterministicTie: boolean;
}

export const DEFAULT_LOGIC_CONFIG: LogicConfig = {
  mode: 'legacy',
  window: 'sliding',
  minSessions: 10,
  deterministicTie: true,
};

export const MIN_SESSIONS = 10;

export interface BenchmarkRow {
  id: string;
  label: string;
  tiesPct: string;
  asymBugs: number;
  predLPct: string;
  accPct: string;
  pValue: string;
  winLe5Pct: string;
  fail6Pct: string;
  maxLoseAvg: string;
  bust28Pct: string;
  bust100Pct: string;
  isBaseline?: boolean;
  isRecommended?: boolean;
  isBestFail?: boolean;
  match?: {
    mode: LogicMode;
    window?: LogicWindow;
    minSessions?: LogicMinSessions;
    deterministicTie?: boolean;
  };
}

/** Exact verified 2,000-MC benchmark from taixiu_300k.csv (6 tables × 316 sessions) */
export const BENCHMARK_ROWS: BenchmarkRow[] = [
  {
    id: 'exp-10-orig',
    label: 'Exp-10 (Gốc)',
    tiesPct: '12,15%',
    asymBugs: 143,
    predLPct: '44,69%',
    accPct: '48,77%',
    pValue: '0,29',
    winLe5Pct: '97,83%',
    fail6Pct: '2,17%',
    maxLoseAvg: '8,63',
    bust28Pct: '45,96%',
    bust100Pct: '88,90%',
    isRecommended: true,
    match: { mode: 'legacy' },
  },
  {
    id: 'exp-10-fix-sym',
    label: 'Exp-10 (Fix //)',
    tiesPct: '4,36%',
    asymBugs: 0,
    predLPct: '48,58%',
    accPct: '48,59%',
    pValue: '0,23',
    winLe5Pct: '97,98%',
    fail6Pct: '2,02%',
    maxLoseAvg: '8,45',
    bust28Pct: '43,48%',
    bust100Pct: '86,97%',
    match: { mode: 'fixed', window: 'expanding', minSessions: 10, deterministicTie: false },
  },
  {
    id: 'exp-10-fix-full',
    label: 'Exp-10 (Fix Full)',
    tiesPct: '0,00%',
    asymBugs: 0,
    predLPct: '48,97%',
    accPct: '48,42%',
    pValue: '0,18',
    winLe5Pct: '97,67%',
    fail6Pct: '2,33%',
    maxLoseAvg: '9,00',
    bust28Pct: '48,26%',
    bust100Pct: '90,49%',
    match: { mode: 'fixed', window: 'expanding', minSessions: 10, deterministicTie: true },
  },
  {
    id: 'exp-15-orig',
    label: 'Exp-15 (Gốc)',
    tiesPct: '12,13%',
    asymBugs: 143,
    predLPct: '44,38%',
    accPct: '48,46%',
    pValue: '0,20',
    winLe5Pct: '97,78%',
    fail6Pct: '2,22%',
    maxLoseAvg: '8,63',
    bust28Pct: '46,63%',
    bust100Pct: '89,38%',
  },
  {
    id: 'exp-15-fix-sym',
    label: 'Exp-15 (Fix //)',
    tiesPct: '4,21%',
    asymBugs: 0,
    predLPct: '48,34%',
    accPct: '48,27%',
    pValue: '0,15',
    winLe5Pct: '97,94%',
    fail6Pct: '2,06%',
    maxLoseAvg: '8,46',
    bust28Pct: '44,24%',
    bust100Pct: '87,58%',
    match: { mode: 'fixed', window: 'expanding', minSessions: 15, deterministicTie: false },
  },
  {
    id: 'exp-15-fix-full',
    label: 'Exp-15 (Fix Full)',
    tiesPct: '0,00%',
    asymBugs: 0,
    predLPct: '48,62%',
    accPct: '48,12%',
    pValue: '0,11',
    winLe5Pct: '97,64%',
    fail6Pct: '2,36%',
    maxLoseAvg: '9,00',
    bust28Pct: '48,84%',
    bust100Pct: '90,87%',
    match: { mode: 'fixed', window: 'expanding', minSessions: 15, deterministicTie: true },
  },
  {
    id: 's10-orig',
    label: 'S10 (Gốc = Fix //)',
    tiesPct: '24,56%',
    asymBugs: 0,
    predLPct: '50,68%',
    accPct: '50,03%',
    pValue: '0,98',
    winLe5Pct: '98,59%',
    fail6Pct: '1,41%',
    maxLoseAvg: '7,47',
    bust28Pct: '32,88%',
    bust100Pct: '75,93%',
    match: { mode: 'fixed', window: 'sliding', minSessions: 10, deterministicTie: false },
  },
  {
    id: 's10-fix-full',
    label: 'S10 (Fix Full)',
    tiesPct: '0,00%',
    asymBugs: 0,
    predLPct: '50,49%',
    accPct: '50,38%',
    pValue: '0,76',
    winLe5Pct: '98,84%',
    fail6Pct: '1,16%',
    maxLoseAvg: '7,50',
    bust28Pct: '27,93%',
    bust100Pct: '68,95%',
    isBestFail: true,
    match: { mode: 'fixed', window: 'sliding', minSessions: 10, deterministicTie: true },
  },
  {
    id: 's15-orig-fix',
    label: 'S15 (Gốc = Fix)',
    tiesPct: '0,00%',
    asymBugs: 0,
    predLPct: '49,89%',
    accPct: '50,17%',
    pValue: '0,91',
    winLe5Pct: '98,70%',
    fail6Pct: '1,30%',
    maxLoseAvg: '7,17',
    bust28Pct: '30,58%',
    bust100Pct: '72,84%',
    match: { mode: 'fixed', window: 'sliding', minSessions: 15 },
  },
  {
    id: 'baseline-50-50',
    label: 'Chuẩn lý thuyết 50/50',
    tiesPct: '—',
    asymBugs: 0,
    predLPct: '50,00%',
    accPct: '50,00%',
    pValue: '1,00',
    winLe5Pct: '98,44%',
    fail6Pct: '1,56%',
    maxLoseAvg: '—',
    bust28Pct: '35,66%',
    bust100Pct: '79,30%',
    isBaseline: true,
  },
];

/** Exact banker's rounding (half-to-even) using integer math to match Python round() */
export function roundHalfToEven(num: number, den: number): number {
  const q = Math.trunc(num / den);
  const r = num % den;
  const twiceR = r * 2;
  if (twiceR < den) return q;
  if (twiceR > den) return q + 1;
  return q % 2 === 0 ? q : q + 1;
}

export function getEffectiveMinSessions(config: LogicConfig): number {
  return config.mode === 'legacy' ? MIN_SESSIONS : config.minSessions;
}

export function getActiveConfigKey(config: LogicConfig): string {
  if (config.mode === 'legacy') return 'Exp-10 (Gốc)';
  if (config.window === 'sliding' && config.minSessions === 15) return 'S15 (Gốc = Fix)';
  const prefix = config.window === 'expanding' ? `Exp-${config.minSessions}` : `S${config.minSessions}`;
  const suffix = config.deterministicTie ? 'Fix Full' : 'Fix //';
  return `${prefix} (${suffix})`;
}

export function findBenchmarkRow(config: LogicConfig): BenchmarkRow | undefined {
  if (config.mode === 'legacy') return BENCHMARK_ROWS.find((r) => r.id === 'exp-10-orig');
  if (config.window === 'sliding' && config.minSessions === 15) {
    return BENCHMARK_ROWS.find((r) => r.id === 's15-orig-fix');
  }
  return BENCHMARK_ROWS.find(
    (r) =>
      r.match?.mode === 'fixed' &&
      r.match.window === config.window &&
      r.match.minSessions === config.minSessions &&
      r.match.deterministicTie === config.deterministicTie
  );
}

/** Legacy original logic (Recommended default) */
export function predict(
  history: string[],
  nextBoolean: () => boolean = () => Math.random() < 0.5
): Prediction | null {
  const total = history.length;
  if (total < MIN_SESSIONS) return null;

  const lowCount = history.filter((item) => item === 'L').length;
  let first = Math.trunc((lowCount * 100) / total);
  if (first === 50) {
    first = nextBoolean() ? 53 : 47;
  }

  const second = 100 - first;
  return {
    firstPercent: first,
    secondPercent: second,
    firstText: `${first}%`,
    secondText: `${second}%`,
    usedMode: 'legacy',
    configKey: 'Exp-10 (Gốc)',
  };
}

/** Expert-fixed logic (Experiment mode): exact integer comparison + optional deterministic tie-break */
export function predictFixed(
  history: string[],
  minSessions: LogicMinSessions = 10,
  windowMode: LogicWindow = 'sliding',
  deterministicTie = true,
  nextBoolean: () => boolean = () => Math.random() < 0.5
): Prediction | null {
  if (history.length < minSessions) return null;

  const sample =
    windowMode === 'sliding' ? history.slice(history.length - minSessions) : history;
  const total = sample.length;
  const lowCount = sample.filter((item) => item === 'L').length;
  const diff = lowCount * 2 - total; // Exact integer comparison (fixes // asymmetry bug)

  let first: number;
  if (diff > 0) {
    first = Math.max(51, roundHalfToEven(lowCount * 100, total));
  } else if (diff < 0) {
    first = Math.min(49, roundHalfToEven(lowCount * 100, total));
  } else {
    // Exact 50/50 tie
    if (deterministicTie) {
      first = sample[total - 1] === 'L' ? 53 : 47;
    } else {
      first = nextBoolean() ? 53 : 47;
    }
  }

  const second = 100 - first;
  const configKey =
    windowMode === 'sliding' && minSessions === 15
      ? 'S15 (Gốc = Fix)'
      : `${windowMode === 'expanding' ? `Exp-${minSessions}` : `S${minSessions}`} (${
          deterministicTie ? 'Fix Full' : 'Fix //'
        })`;

  return {
    firstPercent: first,
    secondPercent: second,
    firstText: `${first}%`,
    secondText: `${second}%`,
    usedMode: 'fixed',
    configKey,
  };
}

export function predictWithConfig(
  history: string[],
  config: LogicConfig,
  nextBoolean: () => boolean = () => Math.random() < 0.5
): Prediction | null {
  if (config.mode === 'legacy') {
    return predict(history, nextBoolean);
  }
  return predictFixed(
    history,
    config.minSessions,
    config.window,
    config.deterministicTie,
    nextBoolean
  );
}
