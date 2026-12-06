import React from 'react';
import {ScrollView, StatusBar, StyleSheet, Text, View} from 'react-native';
import {SafeAreaView} from 'react-native-safe-area-context';
import {Brand, Button, Mascot, styles, tones} from '../ui';

export function Welcome({start}: {start: () => void}) {
  return <SafeAreaView style={styles.safe}>
    <StatusBar barStyle="dark-content" />
    <ScrollView contentContainerStyle={[styles.scroll, welcome.page]}>
      <View style={welcome.journal}>
        <Brand />
        <View style={welcome.scene}>
          <View style={welcome.halo} />
          <Mascot style={welcome.mascot} />
        </View>
        <View style={welcome.copy}>
          <Text accessibilityRole="header" style={welcome.heading}>오늘, 내 일에{'\n'}집중하는 시간</Text>
          <Text style={styles.body}>목표 시간을 정하고, 하루의 집중을 기록해요.</Text>
        </View>
      </View>
      <Button onPress={start}>시작하기</Button>
    </ScrollView>
  </SafeAreaView>;
}

const welcome = StyleSheet.create({
  page: {flexGrow: 1, justifyContent: 'center', gap: 20},
  journal: {backgroundColor: tones.paper, borderWidth: 1, borderColor: tones.line,
    borderRadius: 28, padding: 22, gap: 18},
  copy: {gap: 8},
  heading: {color: tones.forest, fontSize: 34, fontWeight: '800', letterSpacing: -1.2},
  scene: {minHeight: 190, justifyContent: 'center', alignItems: 'center'},
  halo: {position: 'absolute', width: 168, height: 168, borderRadius: 84, backgroundColor: tones.mint},
  mascot: {width: 190, height: 190},
});
