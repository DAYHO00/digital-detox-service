import React, {useCallback, useState} from 'react';
import {BackHandler, Pressable, ScrollView, StatusBar, Text, View} from 'react-native';
import {SafeAreaProvider, SafeAreaView} from 'react-native-safe-area-context';
import {Login, Session} from './src/api';
import {Competition} from './src/screens/Competition';
import {Groups} from './src/screens/Groups';
import {Home} from './src/screens/Home';
import {DailyReport, FocusTimer, SessionSetup} from './src/screens/Journal';
import {ProfileScreen} from './src/screens/Profile';
import {SignIn} from './src/screens/SignIn';
import {Welcome} from './src/screens/Welcome';
import {Button, styles} from './src/ui';
import {useFocus} from './src/useFocus';

const pages = ['홈', '집중', '그룹', '기록', '프로필'] as const;
const icons = ['⌂', '◷', '♧', '▤', '◎'] as const;
type Page = (typeof pages)[number] | '대항전';

function Dashboard({login, update, logout}: {
  login: Login; update: (login: Login) => void; logout: () => void;
}) {
  const [page, setPage] = useState<Page>('홈');
  const [revision, setRevision] = useState(0);
  const [mood, setMood] = useState<number | null>(null);
  const [completed, setCompleted] = useState<Session | null>(null);
  const onFinished = useCallback((session?: Session) => {
    setRevision(value => value + 1);
    if (session?.status === 'COMPLETED') {
      setCompleted(session);
      setPage('기록');
    }
  }, []);
  const focus = useFocus(login.token, onFinished, logout);

  if (focus.active) {
    return <SafeAreaView style={styles.safe}>
      <StatusBar barStyle="dark-content" />
      <FocusTimer session={focus.active} remaining={focus.remaining} notice={focus.notice} mood={mood} stop={focus.stop} />
    </SafeAreaView>;
  }

  return <SafeAreaView style={styles.safe}>
    <StatusBar barStyle="dark-content" />
    <ScrollView key={page} keyboardShouldPersistTaps="handled" contentContainerStyle={styles.scroll}>
      {page === '홈' && <Home token={login.token} user={login.profile.id} revision={revision} mood={mood}
        openSetup={() => setPage('집중')} openGroups={() => setPage('그룹')} />}
      {page === '집중' && <SessionSetup focus={focus} mood={mood} selectMood={setMood} />}
      {page === '그룹' && <>
        <Button quiet onPress={() => setPage('대항전')}>그룹 대항전 보기</Button>
        <Groups token={login.token} user={login.profile.id} />
      </>}
      {page === '대항전' && <Competition token={login.token} />}
      {page === '기록' && <DailyReport token={login.token} revision={revision} completed={completed}
        openSetup={() => setPage('집중')} />}
      {page === '프로필' && <ProfileScreen token={login.token} profile={login.profile}
        update={profile => update({...login, profile})} logout={logout} focus={focus} revision={revision} />}
    </ScrollView>
    <View style={styles.nav}>
      {pages.map((item, index) => {
        const selected = item === page || (item === '그룹' && page === '대항전');
        return <Pressable key={item} accessibilityRole="tab" accessibilityLabel={item}
          accessibilityState={{selected}} onPress={() => setPage(item)}
          style={({pressed}) => [styles.navItem, selected && styles.navItemSelected, pressed && styles.pressed]}>
          <Text style={[styles.navIcon, selected && styles.navSelected]}>{icons[index]}</Text>
          <Text style={[styles.navText, selected && styles.navSelected]}>{item}</Text>
        </Pressable>;
      })}
    </View>
  </SafeAreaView>;
}

export default function App() {
  const [login, setLogin] = useState<Login>();
  const [started, setStarted] = useState(false);
  const logout = useCallback(() => setLogin(undefined), []);
  React.useEffect(() => {
    if (login || !started) return;
    const listener = BackHandler.addEventListener('hardwareBackPress', () => {
      setStarted(false);
      return true;
    });
    return () => listener.remove();
  }, [login, started]);
  return <SafeAreaProvider>
    {login ? <Dashboard key={login.token} login={login} update={setLogin} logout={logout} />
      : !started ? <Welcome start={() => setStarted(true)} />
      : <SafeAreaView style={styles.safe}>
        <StatusBar barStyle="dark-content" />
        <SignIn onLogin={setLogin} />
      </SafeAreaView>}
  </SafeAreaProvider>;
}
