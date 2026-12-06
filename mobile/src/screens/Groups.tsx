import React, {useState} from 'react';
import {Alert, Text, View} from 'react-native';
import {duration, Group, Member, message, request, Score, Season} from '../api';
import {Body, Button, Card, Field, Line, RankingLine, styles, Title} from '../ui';
import {useData} from '../useData';

export function Groups({token, user}: {token: string; user: number}) {
  const [revision, bump] = useState(0);
  const groups = useData<Group[]>('/groups', token, revision);
  const [selected, setSelected] = useState<number>();
  const [name, setName] = useState('');
  const [code, setCode] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const group = groups.data?.find(row => row.id === selected) ?? groups.data?.[0];

  async function change(action: 'create' | 'join' | 'leave') {
    setBusy(true);
    setError('');
    try {
      if (action === 'leave' && group) {
        await request('/groups/' + group.id + '/membership', token, 'DELETE');
        setSelected(undefined);
      } else if (action !== 'leave') {
        const result = await request<{id: number}>(action === 'create' ? '/groups' : '/groups/join', token,
          'POST', action === 'create' ? {name} : {inviteCode: code});
        setSelected(result.id);
        setName('');
        setCode('');
      }
      bump(value => value + 1);
    } catch (failure) {
      setError(message(failure));
    } finally {
      setBusy(false);
    }
  }

  return <>
    <Title>그룹</Title>
    <Card>
      <Field accessibilityLabel="새 그룹 이름" placeholder="새 그룹 이름" value={name} onChangeText={setName} />
      <Button disabled={busy || !name.trim()} onPress={() => change('create')}>그룹 만들기</Button>
      <Field accessibilityLabel="초대 코드" placeholder="받은 초대 코드" autoCapitalize="none" value={code} onChangeText={setCode} />
      <Button quiet disabled={busy || !code.trim()} onPress={() => change('join')}>초대 코드로 가입</Button>
      {(error || groups.error) !== '' && <Text style={styles.error}>{error || groups.error}</Text>}
    </Card>
    {groups.data && groups.data.length > 1 && <View style={styles.row}>
      {groups.data.map(row => <Button quiet={row.id !== group?.id} key={row.id} onPress={() => setSelected(row.id)}>{row.name}</Button>)}
    </View>}
    {group && <GroupDetail key={group.id} token={token} group={group} user={user} leave={() => Alert.alert(
      '그룹에서 탈퇴할까요?', '탈퇴하면 같은 그룹에 다시 가입할 수 없습니다.',
      [{text: '취소', style: 'cancel'}, {text: '탈퇴', style: 'destructive', onPress: () => change('leave')}],
    )} busy={busy} />}
  </>;
}

function GroupDetail({token, user, group, leave, busy}: {
  token: string; user: number; group: Group; leave: () => void; busy: boolean;
}) {
  const [tab, setTab] = useState<'members' | 'ranking' | 'seasons'>('members');
  const path = '/groups/' + group.id;
  const members = useData<Member[]>(path + '/members', token, 0, tab === 'members' ? 5000 : 0);
  const ranking = useData<Score[]>(path + '/ranking', token, 0, tab === 'ranking' ? 5000 : 0);
  const seasons = useData<Season[]>(path + '/seasons', token);
  const error = {members: members.error, ranking: ranking.error, seasons: seasons.error}[tab];
  return <Card>
    <Title>{group.name}</Title>
    <Body>초대 코드</Body>
    <Text selectable style={styles.body}>{group.invite_code}</Text>
    <View style={styles.row}>
      <Button quiet={tab !== 'members'} onPress={() => setTab('members')}>멤버</Button>
      <Button quiet={tab !== 'ranking'} onPress={() => setTab('ranking')}>주간 랭킹</Button>
      <Button quiet={tab !== 'seasons'} onPress={() => setTab('seasons')}>시즌 전적</Button>
    </View>
    {error !== '' && <Text style={styles.error}>{error}</Text>}
    {tab === 'members' && members.data?.map(row => <Line key={row.id}
      name={row.nickname + (row.id === group.owner_id ? ' · 방장' : '')}
      detail={row.focus_seconds === null ? '—' : '집중 중 · ' + duration(row.focus_seconds)} />)}
    {tab === 'ranking' && ranking.data?.map(row => <RankingLine key={row.id} rank={row.rank}
      name={row.name + (row.id === user ? ' (나)' : '')} detail={duration(row.seconds)} selected={row.id === user} />)}
    {tab === 'seasons' && seasons.data?.length === 0 && <Body>확정된 시즌 전적이 없습니다.</Body>}
    {tab === 'seasons' && seasons.data?.map(row => <Line key={row.weekStart + ':' + row.userId}
      name={row.weekStart + ' · ' + row.nickname}
      detail={(row.rank === 1 && row.seconds > 0 ? '우승' : row.rank + '위') + ' · ' + duration(row.seconds)} />)}
    <Button quiet disabled={busy} onPress={leave}>그룹 탈퇴</Button>
  </Card>;
}
