import {useCallback, useEffect, useRef, useState} from 'react';
import {AppState, NativeModules} from 'react-native';
import {API_URL, ApiError, message, request, Session, sessionLabels} from './api';

type Permissions = {usage: boolean; accessibility: boolean};
type LocalFocus = {id: string; status: string; elapsedMillis: number};

export const guard = NativeModules.FocusGuard as {
  permissions(): Promise<Permissions>;
  settings(kind: 'usage' | 'accessibility'): void;
  begin(id: string, milliseconds: number, apiUrl: string, token: string): Promise<void>;
  state(): Promise<LocalFocus>;
  clear(id: string): void;
  stop(id: string): Promise<void>;
};

export function useFocus(token: string, onFinished: (session?: Session) => void, onExpired: () => void) {
  const [permissions, setPermissions] = useState<Permissions>({usage: false, accessibility: false});
  const [active, setActive] = useState<Session | null>(null);
  const [remaining, setRemaining] = useState(0);
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState(false);
  const [loaded, setLoaded] = useState(false);
  const current = useRef<Session | null>(null);
  const startedHere = useRef<number | null>(null);
  const lastRemoteCheck = useRef(0);
  const checked = useRef(false);
  const inFlight = useRef(false);

  const sync = useCallback(async () => {
    if (inFlight.current || AppState.currentState === 'background') return;
    inFlight.current = true;
    try {
      setPermissions(await guard.permissions());
      if (!checked.current) {
        current.current = (await request<{session: Session | null}>('/sessions/active', token)).session;
        setActive(current.current);
        checked.current = true;
        setLoaded(true);
      }
      const session = current.current;
      if (!session) return;
      const id = String(session.id);
      const local = await guard.state();
      const matches = id === local.id;
      if (!matches && startedHere.current !== session.id) {
        const time = Date.now();
        setRemaining((Date.parse(session.deadline) - time) / 1000);
        if (time - lastRemoteCheck.current >= 5000) {
          lastRemoteCheck.current = time;
          current.current = (await request<{session: Session | null}>('/sessions/active', token)).session;
          setActive(current.current);
          if (!current.current) onFinished();
        }
        return;
      }
      setRemaining(matches ? session.goalSeconds - local.elapsedMillis / 1000 : 0);
      if (matches && local.status === 'RUNNING') return;

      let finished: Session;
      if (matches && local.status === 'STOPPED') {
        finished = await request('/sessions/' + id + '/stop', token, 'POST');
      } else {
        finished = await request('/sessions/' + id + '/complete', token, 'POST', {
          elapsedMillis: matches ? local.elapsedMillis : 0,
          verified: matches && local.status === 'READY',
        });
      }
      guard.clear(id);
      current.current = null;
      startedHere.current = null;
      setActive(null);
      setNotice('세션 ' + sessionLabels[finished.status]);
      onFinished(finished);
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) onExpired();
      else if (!(error instanceof ApiError && error.status === 409)) setNotice(message(error));
    } finally {
      inFlight.current = false;
    }
  }, [token, onFinished, onExpired]);

  useEffect(() => {
    sync();
    const subscription = AppState.addEventListener('change', state => {
      if (state === 'active') sync();
    });
    const timer = setInterval(sync, 1000);
    return () => {
      clearInterval(timer);
      subscription.remove();
    };
  }, [sync]);

  async function start(minutes: number) {
    if (inFlight.current || !checked.current || current.current) return;
    inFlight.current = true;
    setBusy(true);
    setNotice('');
    try {
      const access = await guard.permissions();
      setPermissions(access);
      if (!access.usage || !access.accessibility) {
        setNotice('사용 정보 접근과 접근성 권한을 켜 주세요.');
        return;
      }
      if (!Number.isInteger(minutes) || minutes < 1 || minutes > 1440) {
        setNotice('1~1440분 사이의 정수를 입력해 주세요.');
        return;
      }
      const session = await request<Session>('/sessions', token, 'POST', {
        minutes, usageAllowed: access.usage, accessibilityAllowed: access.accessibility,
      });
      current.current = session;
      startedHere.current = session.id;
      setRemaining(session.goalSeconds);
      setActive(session);
      await guard.begin(String(session.id), session.goalSeconds * 1000, API_URL, token);
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) onExpired();
      else setNotice(message(error));
      checked.current = false;
    } finally {
      inFlight.current = false;
      setBusy(false);
    }
  }

  async function stop() {
    const session = current.current;
    if (!session) return;
    const id = String(session.id);
    try {
      const local = await guard.state();
      if (id === local.id) {
        await guard.stop(id);
        await sync();
        return;
      }
      const stopped = await request<Session>('/sessions/' + id + '/stop', token, 'POST');
      checked.current = false;
      startedHere.current = null;
      setNotice('세션 ' + sessionLabels[stopped.status]);
      await sync();
      onFinished();
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) onExpired();
      else setNotice(message(error));
    }
  }

  return {permissions, active, remaining, notice, busy, loaded, start, stop};
}
