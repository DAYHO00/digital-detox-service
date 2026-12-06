import React from 'react';
import {StyleSheet, Text, View} from 'react-native';
import {duration, League, LeagueSeason} from '../api';
import {Body, Card, Line, Mascot, RankingLine, styles, Title} from '../ui';
import {useData} from '../useData';

export function Competition({token}: {token: string}) {
  const live = useData<League[]>('/league', token);
  const past = useData<LeagueSeason[]>('/league/seasons', token);
  return <>
    <Title>그룹 대항전</Title>
    <Card tinted>
      <View style={league.header}>
        <View style={league.copy}>
          <Text style={styles.sectionTitle}>이번 주 순위</Text>
          <Body>주 시작 시점에 소속된 멤버의 평균 성공 시간으로 순위를 매깁니다.</Body>
        </View>
        <Mascot style={league.mascot} />
      </View>
      {live.error !== '' && <Text style={styles.error}>{live.error}</Text>}
      {live.data?.length === 0 && <Body>이번 주 대항전 참가 그룹이 없습니다.</Body>}
      {live.data?.map(row => <RankingLine key={row.id} rank={row.rank} name={row.name}
        detail={duration(row.averageSeconds) + ' · ' + row.participants + '명'} />)}
    </Card>
    <Title>지난 대항전</Title>
    <Card>
      {past.error !== '' && <Text style={styles.error}>{past.error}</Text>}
      {past.data?.length === 0 && <Body>확정된 대항전 전적이 없습니다.</Body>}
      {past.data?.map(row => <Line key={row.weekStart + ':' + row.groupId} name={row.weekStart + ' · ' + row.name}
        detail={row.rank + '위 · ' + duration(row.averageSeconds)} />)}
    </Card>
  </>;
}

const league = StyleSheet.create({
  header: {flexDirection: 'row', alignItems: 'center', gap: 10},
  copy: {flex: 1, gap: 5},
  mascot: {width: 65, height: 65},
});
