import React from 'react';
import {StyleSheet, Text, View} from 'react-native';
import {duration, Group, Score, Stats} from '../api';
import {Brand, Button, Card, Line, Mascot, RankingLine, styles, tones} from '../ui';
import {useData} from '../useData';
import {moods} from './Journal';

export function Home({token, revision, mood, user, openSetup, openGroups}: {
  token: string; revision: number; mood: number | null; user: number; openSetup: () => void; openGroups: () => void;
}) {
  const stats = useData<Stats>('/stats', token, revision);
  const groups = useData<Group[]>('/groups', token, revision);
  const first = groups.data?.[0];
  return (
    <>
      <Brand />
      <Card tinted>
        <View style={home.summary}>
          <View style={home.copy}>
            <Text accessibilityRole="header" style={styles.sectionTitle}>오늘의 집중 요약</Text>
            <Text style={home.total}>{stats.data ? duration(stats.data.todaySeconds) : '—'}</Text>
          </View>
          <Mascot style={home.mascot} />
        </View>
        {stats.data && <Line name="이번 주" detail={duration(stats.data.weekSeconds)} />}
      </Card>
      {stats.error !== '' && <Text style={styles.error}>{stats.error}</Text>}
      {mood !== null && <Card>
        <Line name="오늘의 집중 무드" detail={moods[mood].symbol + ' ' + moods[mood].label} />
      </Card>}
      {first && <HomeRank key={first.id} group={first} token={token} user={user} revision={revision} open={openGroups} />}
      <Button onPress={openSetup}>집중 세션 설정</Button>
    </>
  );
}

function HomeRank({group, token, user, revision, open}: {
  group: Group; token: string; user: number; revision: number; open: () => void;
}) {
  const {data} = useData<Score[]>('/groups/' + group.id + '/ranking', token, revision);
  const score = data?.find(row => row.id === user);
  return <Card>
    <Text accessibilityRole="header" style={styles.sectionTitle}>그룹 랭킹</Text>
    <Line name={group.name} detail={score ? '내 순위 ' + score.rank + '위' : '주간 순위'} />
    {data?.slice(0, 3).map(row => <RankingLine key={row.id}
      rank={row.rank} name={row.name} detail={duration(row.seconds)} selected={row.id === user} />)}
    <Button quiet onPress={open}>내 그룹 보기</Button></Card>;
}

const home = StyleSheet.create({
  summary: {flexDirection: 'row', alignItems: 'center', gap: 8},
  copy: {flex: 1, gap: 4},
  mascot: {width: 77, height: 77},
  total: {fontSize: 40, fontWeight: '800', letterSpacing: -1.4, color: tones.ink, fontVariant: ['tabular-nums']},
});
