import React, {useRef, useState} from 'react';
import {Alert, findNodeHandle, NativeModules, Pressable, ScrollView, StyleSheet, Text, View} from 'react-native';
import {clock, duration, Session, Stats} from '../api';
import {Button, Card, Field, Mascot, styles, Title, tones} from '../ui';
import {useData} from '../useData';
import {useFocus} from '../useFocus';
import {Permissions} from './Permissions';

export const moods = [
  {label: '차분하게', symbol: '🌿'},
  {label: '생산적으로', symbol: '✎'},
  {label: '몰입해서', symbol: '◉'},
  {label: '가볍게', symbol: '☺'},
  {label: '시험·공부', symbol: '▤'},
  {label: '나를 위해', symbol: '♡'},
] as const;

type Focus = ReturnType<typeof useFocus>;

export function SessionSetup({focus, mood, selectMood}: {
  focus: Focus; mood: number | null; selectMood: (value: number) => void;
}) {
  const [minutes, setMinutes] = useState('30');
  const needsPermissions = !focus.permissions.usage || !focus.permissions.accessibility;
  const valid = /^\d{1,4}$/.test(minutes) && Number(minutes) >= 1 && Number(minutes) <= 1440;
  return <>
    <Title>집중 세션 설정</Title>
    <View style={journal.note}><Text style={journal.noteText}>지금, 잠시 폰이랑 거리두기</Text></View>
    <Card>
      <Text accessibilityRole="header" style={styles.sectionTitle}>집중 시간</Text>
      <View style={journal.choices}>
        {[15, 30, 45, 60, 120, 180].map(value => (
          <Choice key={value} label={duration(value * 60)} selected={minutes === String(value)}
            onPress={() => setMinutes(String(value))} />
        ))}
      </View>
      <Text style={styles.fieldLabel}>직접 설정 (분)</Text>
      <Field accessibilityLabel="직접 설정할 시간(분)" keyboardType="number-pad"
        maxLength={4} value={minutes} onChangeText={setMinutes} />
      {!valid && <Text style={styles.error}>1~1440분 사이로 입력해 주세요.</Text>}
    </Card>
    <Card>
      <Text accessibilityRole="header" style={styles.sectionTitle}>오늘의 집중 무드</Text>
      <View style={journal.choices}>
        {moods.map((item, index) => <Choice key={item.label} label={item.label} symbol={item.symbol}
          selected={mood === index} onPress={() => selectMood(index)} />)}
      </View>
    </Card>
    {needsPermissions && <Permissions focus={focus} />}
    <Button disabled={!valid || focus.busy || !focus.loaded || needsPermissions}
      onPress={() => focus.start(Number(minutes))}>집중 시작하기</Button>
    {!!focus.notice && <Text style={styles.error} accessibilityLiveRegion="polite">{focus.notice}</Text>}
  </>;
}

function Choice({label, symbol, selected, onPress}: {
  label: string; symbol?: string; selected: boolean; onPress: () => void;
}) {
  return <Pressable accessibilityRole="button" accessibilityLabel={label} accessibilityState={{selected}}
    onPress={onPress} style={({pressed}) => [journal.choice, symbol !== undefined && journal.moodChoice,
      selected && journal.choiceSelected, pressed && styles.pressed]}>
    {symbol !== undefined && <Text style={journal.choiceSymbol}>{symbol}</Text>}
    <Text style={journal.choiceLabel}>{label}</Text>
  </Pressable>;
}

const ticks = Array.from({length: 48}, (_, index) => index);

export function FocusTimer({session, remaining, notice, mood, stop}: {
  session: Session; remaining: number; notice: string; mood: number | null; stop: () => void;
}) {
  const progress = Math.min(1, Math.max(0, remaining / session.goalSeconds));
  return <ScrollView style={journal.timerBackground} contentContainerStyle={journal.timerOverlay}>
      <Text accessibilityRole="header" style={styles.title}>집중 세션 진행 중</Text>
      <Mascot style={journal.timerMascot} />
      <View style={journal.timerRing} accessibilityLabel="남은 집중 시간 비율" accessibilityRole="progressbar"
        accessibilityValue={{min: 0, max: 100, now: Math.round(progress * 100)}}>
        {ticks.map(tick => <View pointerEvents="none" key={tick}
          style={[journal.tickPosition, {transform: [{rotate: `${tick * 7.5}deg`}]}]}>
          <View style={[journal.tick, tick < Math.ceil(progress * ticks.length) && journal.tickLit]} />
        </View>)}
        <View style={journal.timerCenter}>
          <Text style={journal.timerMood}>{mood === null ? '🌿' : moods[mood].symbol}</Text>
          <Text style={journal.timerCaption}>집중 중</Text>
          <Text adjustsFontSizeToFit numberOfLines={1} style={journal.timerDigits}
            accessibilityLabel={'남은 시간 ' + clock(remaining)}>{clock(remaining)}</Text>
          <Text style={journal.timerCaption}>목표 {duration(session.goalSeconds)}</Text>
        </View>
      </View>
      {mood !== null && <View style={journal.note}><Text style={journal.noteText}>{moods[mood].label} 집중하는 중</Text></View>}
      {!!notice && <Text style={styles.error} accessibilityLiveRegion="polite">{notice}</Text>}
      <View style={journal.timerActions}>
        <Button peach onPress={() => Alert.alert('집중을 중단할까요?', '중단한 세션의 시간은 기록되지 않습니다.',
          [{text: '계속 집중', style: 'cancel'}, {text: '중단', style: 'destructive', onPress: stop}])}>세션 중단</Button>
      </View>
  </ScrollView>;
}

export function DailyReport({token, revision, completed, openSetup}: {
  token: string; revision: number; completed: Session | null; openSetup: () => void;
}) {
  const {data, error} = useData<Stats>('/stats', token, revision);
  const report = useRef<View>(null);
  const [sharing, setSharing] = useState(false);
  const [shareError, setShareError] = useState('');
  const day = new Date().toLocaleDateString('ko-KR', {timeZone: 'Asia/Seoul', dateStyle: 'long'});
  async function share() {
    if (!data || sharing) return;
    setSharing(true);
    setShareError('');
    try {
      const tag = findNodeHandle(report.current);
      if (tag === null) throw new Error('Report view is unavailable');
      await NativeModules.ReportShare.share(tag);
    } catch {
      setShareError('리포트를 공유할 수 없어요. 다시 시도해 주세요.');
    } finally {
      setSharing(false);
    }
  }
  return <>
    <Title>오늘의 집중 리포트</Title>
    {data && <View ref={report} collapsable={false} style={journal.report}>
      <View style={journal.reportHeader}>
        <Text style={journal.reportBrand}>OFF LEAGUE</Text>
        <Text style={journal.reportLabel}>{day}</Text>
      </View>
      <View style={journal.reportHighlight}>
        <Text style={journal.reportLabel}>오늘의 집중</Text>
        <Text style={journal.reportTime}>{duration(data.todaySeconds)}</Text>
      </View>
      <View style={journal.reportFooter}>
        <View style={journal.reportStat}>
          <Text style={journal.reportLabel}>이번 주 집중</Text>
          <Text style={journal.reportValue}>{duration(data.weekSeconds)}</Text>
        </View>
        <View style={journal.reportStat}>
          <Text style={journal.reportLabel}>현재 등급</Text>
          <Text style={journal.reportValue}>{data.grade}</Text>
        </View>
      </View>
    </View>}
    {!!completed && <Text style={styles.body}>집중 완료 · {duration(completed.goalSeconds)}</Text>}
    {!!error && <Text style={styles.error}>{error}</Text>}
    {!!data?.history.length && <Card>
        <Text accessibilityRole="header" style={styles.sectionTitle}>최근 완료 기록</Text>
        <RecentRecords history={data.history} />
    </Card>}
    <Button disabled={!data || sharing} onPress={share}>{sharing ? '이미지 준비 중…' : '리포트 이미지 공유하기'}</Button>
    {!!shareError && <Text accessibilityLiveRegion="polite" style={styles.error}>{shareError}</Text>}
    <Button quiet onPress={openSetup}>다음 집중 설정</Button>
  </>;
}

function RecentRecords({history}: {history: Session[]}) {
  const sessions = history.filter(item => item.status === 'COMPLETED').slice(0, 5).reverse();
  if (sessions.length === 0) return <Text style={styles.body}>완료된 집중 기록이 없어요.</Text>;
  const longest = Math.max(...sessions.map(item => item.goalSeconds), 1);
  return <View style={journal.records}>
    {sessions.map((item, index) => <View key={item.id} style={journal.record}
      accessible accessibilityLabel={'집중 ' + duration(item.goalSeconds)}>
      <Text style={styles.fieldLabel}>{duration(item.goalSeconds)}</Text>
      <View style={journal.barSlot}>
        <View style={[journal.bar, {height: Math.max(5, item.goalSeconds / longest * 58)},
          index === sessions.length - 1 && journal.latestBar]} />
      </View>
    </View>)}
  </View>;
}

export const journal = StyleSheet.create({
  note: {alignSelf: 'flex-start', backgroundColor: tones.lime, borderRadius: 20, paddingHorizontal: 14, paddingVertical: 9},
  noteText: {fontSize: 15, color: tones.ink, fontWeight: '800'},
  choices: {flexDirection: 'row', flexWrap: 'wrap', gap: 8},
  choice: {width: '30%', flexGrow: 1, alignItems: 'center', justifyContent: 'center', minHeight: 44,
    padding: 7, borderRadius: 16, borderWidth: 1, borderColor: tones.line, backgroundColor: tones.background},
  moodChoice: {minHeight: 62, gap: 3},
  choiceSelected: {backgroundColor: tones.lime, borderColor: tones.green},
  choiceSymbol: {fontSize: 18, color: tones.green},
  choiceLabel: {fontSize: 13, textAlign: 'center', fontWeight: '700', color: tones.ink},
  timerBackground: {flex: 1, backgroundColor: tones.mint},
  timerOverlay: {flexGrow: 1, alignItems: 'center', justifyContent: 'center', gap: 16, padding: 20},
  timerMascot: {width: 125, height: 125, marginBottom: -22},
  timerRing: {width: 254, maxWidth: '100%', aspectRatio: 1, borderRadius: 127, borderWidth: 1,
    borderColor: tones.line, backgroundColor: tones.paper, alignItems: 'center', justifyContent: 'center'},
  tickPosition: {position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, alignItems: 'center'},
  tick: {marginTop: 4, width: 5, height: 9, borderRadius: 3, backgroundColor: tones.line},
  tickLit: {backgroundColor: tones.green},
  timerCenter: {width: '82%', alignItems: 'center'},
  timerMood: {fontSize: 28, color: tones.green},
  timerDigits: {color: tones.ink, fontSize: 58, fontWeight: '800', letterSpacing: -2, fontVariant: ['tabular-nums']},
  timerCaption: {color: tones.ink, fontSize: 14, fontWeight: '700'},
  timerActions: {alignSelf: 'stretch'},
  report: {borderRadius: 24, backgroundColor: tones.paper, borderWidth: 1, borderColor: tones.line, padding: 18, gap: 14},
  reportHeader: {flexDirection: 'row', flexWrap: 'wrap', alignItems: 'center',
    justifyContent: 'space-between', gap: 8},
  reportBrand: {color: tones.forest, fontSize: 13, fontWeight: '900', letterSpacing: 2},
  reportHighlight: {padding: 14, borderRadius: 16, backgroundColor: tones.mint, gap: 3},
  reportLabel: {color: tones.muted, fontSize: 13, fontWeight: '700'},
  reportTime: {color: tones.forest, fontSize: 40, fontWeight: '800', letterSpacing: -1, fontVariant: ['tabular-nums']},
  reportFooter: {flexDirection: 'row', gap: 12},
  reportStat: {flex: 1, gap: 4},
  reportValue: {color: tones.ink, fontSize: 19, fontWeight: '800'},
  records: {flexDirection: 'row', justifyContent: 'space-around', alignItems: 'flex-end', gap: 4},
  record: {flex: 1, alignItems: 'center', gap: 4},
  barSlot: {height: 58, justifyContent: 'flex-end', alignItems: 'center', width: '100%'},
  bar: {width: '65%', borderTopLeftRadius: 4, borderTopRightRadius: 4, backgroundColor: tones.line},
  latestBar: {backgroundColor: tones.green},
});
