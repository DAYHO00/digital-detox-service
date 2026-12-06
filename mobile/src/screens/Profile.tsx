import React, {useState} from 'react';
import {StyleSheet, Switch, Text, View} from 'react-native';
import {Badge, duration, message, Profile, request, sessionLabels, Stats} from '../api';
import {Body, Button, Card, Field, Line, Mascot, styles, Title, tones} from '../ui';
import {useData} from '../useData';
import {useFocus} from '../useFocus';
import {Permissions} from './Permissions';

export function ProfileScreen({token, profile, update, logout, focus, revision}: {
  token: string; profile: Profile; update: (profile: Profile) => void; logout: () => void;
  focus: ReturnType<typeof useFocus>; revision: number;
}) {
  const [nickname, setNickname] = useState(profile.nickname);
  const [shareFocus, setShare] = useState(profile.shareFocus);
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState(false);
  const stats = useData<Stats>('/stats', token, revision);
  const badges = useData<Badge[]>('/achievements', token, revision);
  async function save() {
    setBusy(true);
    try {
      update(await request('/me', token, 'PUT', {nickname, shareFocus}));
      setNotice('설정을 저장했습니다.');
    } catch (error) {
      setNotice(message(error));
    } finally {
      setBusy(false);
    }
  }
  return <>
    <Card tinted>
      <View style={profileStyles.header}>
        <View style={profileStyles.avatar}><Mascot style={profileStyles.mascot} /></View>
        <View style={profileStyles.identity}>
          <Text style={styles.fieldLabel}>프로필</Text>
          <Title>{profile.nickname}</Title>
        </View>
      </View>
    </Card>
    <Card>
      {stats.error !== '' && <Text style={styles.error}>{stats.error}</Text>}
      {stats.data && <>
        <Line name="오늘" detail={duration(stats.data.todaySeconds)} />
        <Line name="이번 주" detail={duration(stats.data.weekSeconds)} />
        <Line name="전체" detail={duration(stats.data.totalSeconds)} />
        <Line name="등급" detail={stats.data.grade} />
      </>}
    </Card>
    <Title>업적</Title>
    <Card>
      {badges.error !== '' && <Text style={styles.error}>{badges.error}</Text>}
      {badges.data?.map(row => <View key={row.code} style={[profileStyles.badge, row.earned && profileStyles.earned]}>
        <Text style={styles.name}>{row.name}</Text>
        <Text style={styles.fieldLabel}>{row.description}{row.earned ? ' · 획득' : ''}</Text>
      </View>)}
    </Card>
    <Title>세션 이력</Title>
    <Card>
      {stats.data?.history.length === 0 && <Body>아직 세션 이력이 없습니다.</Body>}
      {stats.data?.history.map(row => <Line key={row.id}
        name={new Date(row.startedAt).toLocaleString('ko-KR', {timeZone: 'Asia/Seoul'})}
        detail={sessionLabels[row.status] + ' · 목표 ' + duration(row.goalSeconds)} />)}
    </Card>
    <Title>설정</Title>
    <Card>
      <Field accessibilityLabel="닉네임" placeholder="닉네임" value={nickname} onChangeText={setNickname} />
      <View style={styles.row}><Body>그룹원에게 집중 상태 공개</Body>
        <Switch accessibilityLabel="집중 상태 공개" value={shareFocus} onValueChange={setShare} trackColor={{true: tones.green}} />
      </View>
      {notice !== '' && <Body>{notice}</Body>}
      <Button disabled={busy} onPress={save}>저장</Button>
    </Card>
    <Permissions focus={focus} />
    <Button quiet onPress={logout}>로그아웃</Button>
  </>;
}

const profileStyles = StyleSheet.create({
  header: {flexDirection: 'row', alignItems: 'center', gap: 12},
  avatar: {width: 66, height: 66, borderRadius: 33, backgroundColor: tones.paper,
    justifyContent: 'center', alignItems: 'center'},
  mascot: {width: 51, height: 51},
  identity: {flex: 1},
  badge: {backgroundColor: tones.background, borderRadius: 14, padding: 11, gap: 3},
  earned: {backgroundColor: tones.lime},
});
