export const API_URL = 'http://127.0.0.1:8080/api';

export class ApiError extends Error {
  constructor(readonly status: number, reason: string) {
    super(reason);
  }
}

export async function request<T>(
  path: string, token?: string, method = 'GET', body?: object,
): Promise<T> {
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 8000);
  try {
    const response = await fetch(API_URL + path, {
      method,
      signal: controller.signal,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? {Authorization: 'Bearer ' + token} : {}),
      },
      ...(body ? {body: JSON.stringify(body)} : {}),
    });
    const raw = await response.text();
    const data = raw && response.headers.get('content-type')?.includes('json') ? JSON.parse(raw) : undefined;
    if (!response.ok) {
      throw new ApiError(response.status, data?.message || '요청을 처리할 수 없습니다.');
    }
    return data as T;
  } finally {
    clearTimeout(timeout);
  }
}

export function message(error: unknown) {
  return error instanceof ApiError ? error.message : '서버 연결을 확인해 주세요.';
}

export type Profile = {id: number; nickname: string; shareFocus: boolean};
export type Login = {token: string; profile: Profile};
export type Session = {id: number; startedAt: string; deadline: string; goalSeconds: number; status: string};
export type Stats = {todaySeconds: number; weekSeconds: number; totalSeconds: number; grade: string; history: Session[]};
export type Group = {id: number; name: string; invite_code: string; owner_id: number};
export type Member = {id: number; nickname: string; focus_seconds: number | null};
export type Score = {id: number; name: string; seconds: number; rank: number};
export type Season = {weekStart: string; userId: number; nickname: string; seconds: number; rank: number};
export type League = {id: number; name: string; averageSeconds: number; participants: number; rank: number};
export type LeagueSeason = {weekStart: string; groupId: number; name: string; averageSeconds: number; rank: number};
export type Badge = {code: string; name: string; description: string; earned: boolean};

export const sessionLabels: Record<string, string> = {
  ACTIVE: '진행 중',
  COMPLETED: '완료',
  STOPPED: '중단',
  VERIFICATION_FAILED: '검증 실패',
};

export function duration(seconds: number) {
  const rounded = Math.max(0, Math.floor(seconds));
  const h = Math.floor(rounded / 3600);
  const m = Math.floor(rounded / 60) % 60;
  const s = rounded % 60;
  return [h && h + '시간', m && m + '분', s && s + '초'].filter(Boolean).join(' ') || '0분';
}

export function clock(seconds: number) {
  const value = Math.max(0, Math.ceil(seconds));
  return [Math.floor(value / 60), value % 60].map(n => String(n).padStart(2, '0')).join(':');
}
