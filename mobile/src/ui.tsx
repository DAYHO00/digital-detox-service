import React, {ReactNode} from 'react';
import {Image, ImageStyle, Pressable, StyleProp, StyleSheet, Text, TextInput, TextInputProps, View} from 'react-native';

export const tones = {
  background: '#f1f8ee', paper: '#fffdf5', forest: '#173e2f', ink: '#234335',
  green: '#28714e', lime: '#e0f3c8', mint: '#dff2df', muted: '#506558',
  line: '#d5e6d6', alert: '#953f34', peach: '#ffcfb9', yellow: '#f8e5a3',
};

export function Mascot({style}: {style?: StyleProp<ImageStyle>}) {
  return <Image accessible={false} source={require('./assets/focus-mascot.png')} resizeMode="contain"
    style={[styles.mascot, style]} />;
}

export function Brand() {
  return <View style={styles.brandRow}>
    <View style={styles.brandMark}>
      <View style={styles.brandBar} />
      <View style={styles.brandBar} />
    </View>
    <Text style={styles.brand}>OFF LEAGUE</Text>
  </View>;
}

export function Title({children}: {children: ReactNode}) {
  return <Text accessibilityRole="header" style={styles.title}>{children}</Text>;
}

export function Card({children, tinted}: {children: ReactNode; tinted?: boolean}) {
  return <View style={[styles.card, tinted && styles.tintedCard]}>{children}</View>;
}

export function Body({children}: {children: ReactNode}) {
  return <Text style={styles.body}>{children}</Text>;
}

export function Button({children, onPress, quiet, disabled, peach}: {
  children: ReactNode; onPress: () => void; quiet?: boolean; disabled?: boolean; peach?: boolean;
}) {
  return (
    <Pressable accessibilityRole="button" disabled={disabled} onPress={onPress}
      accessibilityState={{disabled}}
      style={({pressed}) => [styles.button, quiet && styles.quiet, peach && styles.peach,
        disabled && styles.disabled, pressed && styles.pressed]}>
      <Text style={[styles.buttonText, (quiet || peach) && styles.quietText]}>{children}</Text>
    </Pressable>
  );
}

export function Field(props: TextInputProps) {
  return <TextInput placeholderTextColor={tones.muted} style={styles.field} {...props} />;
}

export function Line({name, detail}: {name: string; detail: string}) {
  return (
    <View style={styles.line}>
      <Text style={styles.name}>{name}</Text>
      <Text style={styles.detail}>{detail}</Text>
    </View>
  );
}

export function RankingLine({rank, name, detail, selected}: {
  rank: number; name: string; detail: string; selected?: boolean;
}) {
  return <View style={[styles.rankingLine, selected && styles.rankingSelected]}>
    <Text accessibilityLabel={rank + '위'} style={[styles.rank, rank === 1 && styles.firstRank,
      rank === 2 && styles.secondRank, rank === 3 && styles.thirdRank]}>{rank}</Text>
    <Text style={styles.name}>{name}</Text>
    <Text style={styles.detail}>{detail}</Text>
  </View>;
}

export const styles = StyleSheet.create({
  safe: {flex: 1, backgroundColor: tones.background},
  scroll: {paddingHorizontal: 18, paddingTop: 18, gap: 14, paddingBottom: 24},
  title: {color: tones.forest, fontSize: 29, fontWeight: '900', letterSpacing: -0.8, marginTop: 4},
  card: {backgroundColor: tones.paper, borderRadius: 24, padding: 16, gap: 12, borderWidth: 1, borderColor: tones.line},
  tintedCard: {backgroundColor: tones.mint},
  mascot: {width: 100, height: 100},
  body: {color: tones.ink, fontSize: 15, lineHeight: 23},
  button: {backgroundColor: tones.green, borderRadius: 30, padding: 14, alignItems: 'center', justifyContent: 'center', minHeight: 48},
  quiet: {backgroundColor: tones.mint},
  peach: {backgroundColor: tones.peach},
  disabled: {opacity: 0.5},
  pressed: {opacity: 0.78},
  buttonText: {fontWeight: '700', color: 'white', fontSize: 15},
  quietText: {color: tones.forest},
  field: {backgroundColor: tones.background, borderWidth: 1, borderColor: tones.line, color: tones.forest, padding: 12, borderRadius: 15, fontSize: 16},
  error: {color: tones.alert, fontSize: 14, paddingVertical: 4},
  line: {paddingVertical: 9, borderBottomWidth: 1, borderBottomColor: tones.line, flexDirection: 'row', gap: 12, alignItems: 'center'},
  name: {color: tones.ink, fontSize: 15, fontWeight: '600', flex: 1},
  detail: {color: tones.muted, fontSize: 14, flexShrink: 1, textAlign: 'right'},
  row: {flexDirection: 'row', flexWrap: 'wrap', gap: 8, alignItems: 'center'},
  brandRow: {flexDirection: 'row', alignItems: 'center', gap: 10, alignSelf: 'flex-start'},
  brandMark: {width: 32, height: 32, borderRadius: 12, backgroundColor: tones.lime, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 4},
  brandBar: {height: 12, width: 3, borderRadius: 2, backgroundColor: tones.forest},
  brand: {fontSize: 17, fontWeight: '900', color: tones.forest, letterSpacing: 2},
  sectionTitle: {color: tones.ink, fontSize: 20, fontWeight: '800'},
  fieldLabel: {color: tones.muted, fontSize: 13, fontWeight: '700'},
  nav: {flexDirection: 'row', backgroundColor: tones.paper, marginHorizontal: 14, marginBottom: 5, borderRadius: 22, borderWidth: 1, borderColor: tones.line, gap: 4, padding: 5},
  navItem: {minHeight: 46, flex: 1, justifyContent: 'center', alignItems: 'center', borderRadius: 16},
  navItemSelected: {backgroundColor: tones.lime},
  navIcon: {color: tones.muted, fontSize: 17, fontWeight: '700'},
  navText: {color: tones.muted, fontSize: 13, fontWeight: '700'},
  navSelected: {color: tones.forest, fontWeight: '800'},
  rankingLine: {minHeight: 44, flexDirection: 'row', alignItems: 'center', gap: 8, padding: 8, borderRadius: 14, backgroundColor: tones.background},
  rankingSelected: {backgroundColor: tones.lime},
  rank: {minWidth: 26, minHeight: 24, textAlign: 'center', textAlignVertical: 'center',
    borderRadius: 13, overflow: 'hidden', color: tones.forest, fontSize: 12, fontWeight: '900', backgroundColor: tones.mint},
  firstRank: {backgroundColor: tones.yellow},
  secondRank: {backgroundColor: tones.lime},
  thirdRank: {backgroundColor: tones.peach},
});
