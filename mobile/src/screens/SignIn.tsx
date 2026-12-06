import React, {useState} from 'react';
import {ScrollView, StyleSheet, Text, View} from 'react-native';
import {Login, message, request} from '../api';
import {Brand, Button, Card, Field, Mascot, styles, tones} from '../ui';

export function SignIn({onLogin}: {onLogin: (login: Login) => void}) {
  const [register, setRegister] = useState(false);
  const [loginId, setLoginId] = useState('');
  const [nickname, setNickname] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const canSubmit = loginId.trim().length > 0 && password.length > 0
    && (!register || nickname.trim().length > 0);

  async function submit() {
    if (busy || !canSubmit) return;
    setBusy(true);
    setError('');
    try {
      onLogin(await request<Login>(register ? '/auth/register' : '/auth/login', undefined, 'POST',
        {loginId, password, nickname}));
    } catch (failure) {
      setError(message(failure));
    } finally {
      setBusy(false);
    }
  }
  return (
    <ScrollView keyboardShouldPersistTaps="handled" contentContainerStyle={[styles.scroll, auth.page]}>
      <Brand />
      <Card>
        <View style={auth.header}>
          <Text accessibilityRole="header" style={auth.heading}>{register ? '회원가입' : '로그인'}</Text>
          <Mascot style={auth.mascot} />
        </View>
        <View style={auth.fields}>
          <View style={auth.field}>
            <Text style={styles.fieldLabel}>아이디</Text>
            <Field accessibilityLabel="아이디" placeholder="아이디" autoCapitalize="none" autoCorrect={false}
              autoComplete="username" value={loginId} onChangeText={setLoginId} />
          </View>
          {register && <View style={auth.field}>
            <Text style={styles.fieldLabel}>닉네임</Text>
            <Field accessibilityLabel="닉네임" placeholder="닉네임" value={nickname} onChangeText={setNickname} />
          </View>}
          <View style={auth.field}>
            <Text style={styles.fieldLabel}>비밀번호</Text>
            <Field accessibilityLabel="비밀번호" placeholder="비밀번호" secureTextEntry
              autoComplete={register ? 'new-password' : 'current-password'}
              returnKeyType="go" onSubmitEditing={submit} value={password} onChangeText={setPassword} />
          </View>
        </View>
        {error !== '' && <Text accessibilityLiveRegion="polite" style={styles.error}>{error}</Text>}
        <Button disabled={busy || !canSubmit} onPress={submit}>
          {busy ? '처리 중…' : register ? '가입하고 시작하기' : '로그인'}
        </Button>
        <Button quiet disabled={busy} onPress={() => { setRegister(!register); setError(''); }}>
          {register ? '로그인 화면으로' : '회원가입'}
        </Button>
      </Card>
    </ScrollView>
  );
}

const auth = StyleSheet.create({
  page: {flexGrow: 1, justifyContent: 'center', gap: 20},
  header: {flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between'},
  mascot: {width: 58, height: 58},
  heading: {fontSize: 27, fontWeight: '800', color: tones.ink, letterSpacing: -0.7, flexShrink: 1},
  fields: {gap: 11},
  field: {gap: 5},
});
