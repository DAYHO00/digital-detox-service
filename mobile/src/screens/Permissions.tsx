import React from 'react';
import {Body, Button, Card} from '../ui';
import {guard, useFocus} from '../useFocus';

export function Permissions({focus}: {focus: ReturnType<typeof useFocus>}) {
  return (
    <Card>
      <Body>사용 정보 접근과 접근성 권한이 필요합니다. 접근성 서비스는 세션 중 앱 전환을 감지해 제한 화면을 표시합니다. 앱 사용 내역은 서버로 보내지 않습니다.</Body>
      <Button quiet onPress={() => guard.settings('usage')}>
        사용 정보 접근 {focus.permissions.usage ? '켜짐' : '설정'}
      </Button>
      <Button quiet onPress={() => guard.settings('accessibility')}>
        접근성 서비스 {focus.permissions.accessibility ? '켜짐' : '설정'}
      </Button>
    </Card>
  );
}
