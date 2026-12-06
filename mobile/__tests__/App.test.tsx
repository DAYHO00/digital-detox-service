import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import App from '../App';
import {Welcome} from '../src/screens/Welcome';

jest.mock('react-native-safe-area-context', () =>
  jest.requireActual('react-native-safe-area-context/jest/mock').default,
);

test('opens sign-in after starting from the welcome screen', async () => {
  let app!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(async () => { app = ReactTestRenderer.create(<App />); });
  expect(app.root.findAllByProps({placeholder: '아이디'})).toHaveLength(0);
  await ReactTestRenderer.act(async () => app.root.findByType(Welcome).props.start());
  expect(app.root.findAllByProps({placeholder: '아이디'}).length).toBeGreaterThan(0);
  await ReactTestRenderer.act(async () => app.unmount());
});
