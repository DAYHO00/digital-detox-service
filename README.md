# OFF LEAGUE

> 집중 시간을 기록하고, 친구들과 함께 경쟁하는 Android 그룹 디지털 디톡스 앱

OFF LEAGUE는 집중하는 동안 다른 앱 사용을 제한하고, 목표를 달성한 시간을 친구들과 비교할 수 있는 디지털 디톡스 서비스입니다.

React Native와 Android 네이티브 기술을 활용하여 앱 사용을 제한하고, Spring Boot 서버에서 집중 세션을 검증하여 개인 통계 및 그룹 순위를 제공합니다.

| 구분 | 핵심 기술 | 역할 |
| --- | --- | --- |
| Frontend | TypeScript, React Native | 사용자 화면, 타이머 UI, API 연동 |
| Android Native | Java, Kotlin, Android SDK | 앱 사용 제한, 시간 측정, 리포트 공유 |
| Backend | Java 21, Spring Boot | 인증, 세션 검증, 통계 및 순위 집계 |
| Database | MySQL, SQL | 사용자, 집중 기록, 그룹 및 순위 관리 |

---

## 목차

1. [프로젝트 개요](#1-프로젝트-개요)
2. [주요 기능](#2-주요-기능)
3. [사용 흐름](#3-사용-흐름)
4. [기술 스택](#4-기술-스택)
5. [프로젝트 구조](#5-프로젝트-구조)
6. [시스템 동작 방식](#6-시스템-동작-방식)
7. [데이터 저장 방식](#7-데이터-저장-방식)
8. [로컬 실행](#8-로컬-실행)
9. [테스트 및 배포](#9-테스트-및-배포)

---

## 1. 프로젝트 개요

### 서비스 소개

혼자 집중 목표를 설정하고 기록하거나, 초대 코드를 통해 친구들과 그룹을 구성하여 집중 시간을 비교할 수 있습니다.

### 핵심 특징

- Android 네이티브 기반의 실제 앱 사용 제한
- 서버 검증 기반의 신뢰성 있는 집중 시간 기록
- 그룹 내 개인 순위 및 그룹 간 경쟁
- 개인 통계와 등급 및 업적 시스템
- 집중 성과 리포트 이미지 공유

예를 들어 25분 집중을 시작하면 기기에서 앱 사용 제한이 작동합니다. 목표 시간을 달성하고 서버 검증을 통과하면 25분이 성공 기록에 반영됩니다. 도중에 긴급 해제를 사용하면 중단으로 기록됩니다.

---

## 2. 주요 기능

| 기능 | 상세 설명 |
| --- | --- |
| 계정 및 프로필 | 회원가입, 로그인, 닉네임 변경, 집중 상태 공개 설정 |
| 집중 타이머 | 1~1,440분 목표 설정, 계정당 활성 세션 1개 관리 |
| 앱 사용 제한 | 접근성 서비스 및 사용 정보 접근 권한을 활용한 앱 전환 감지 |
| 전화 및 긴급 해제 | 집중 중 전화 화면 접근 및 긴급 제한 해제 |
| 개인 기록 | 오늘·이번 주·전체 집중 시간 및 세션 이력 |
| 등급 및 업적 | 집중 기록에 따른 등급과 업적 조회 |
| 리포트 공유 | 집중 성과를 이미지로 생성하여 외부 앱으로 공유 |
| 그룹 관리 | 그룹 생성, 초대 코드 가입, 멤버 조회 및 탈퇴 |
| 주간 랭킹 | 그룹 내 개인 순위 및 그룹 대항전 |
| 시즌 기록 | 지난 주 확정 순위 및 경쟁 결과 조회 |

---

## 3. 사용 흐름

```text
회원가입 및 로그인
        ↓
Android 접근 권한 설정
        ↓
집중 목표 시간 설정
        ↓
집중 시작 및 앱 사용 제한
        ↓
집중 완료 및 서버 검증
        ↓
개인 기록 및 통계 반영
        ↓
그룹 랭킹 및 대항전 참여
```

1. 회원가입 또는 로그인합니다.
2. 사용 정보 접근 및 접근성 서비스 권한을 허용합니다.
3. 목표 시간을 설정하고 집중을 시작합니다.
4. 집중 중 제한 대상 앱에 접근하면 제한 화면이 표시됩니다.
5. 목표를 달성하면 서버 검증을 거쳐 기록이 저장됩니다.
6. 그룹을 생성하거나 초대 코드로 가입합니다.
7. 개인 순위 및 그룹별 주간 평균 집중 시간을 확인합니다.

---

## 4. 기술 스택

### Frontend

- TypeScript
- React 19.2
- React Native 0.83
- TSX
- Metro

### Android Native

- Java
- Kotlin
- Android SDK
- Accessibility Service
- Usage Access
- Android JDK 17

### Backend

- Java 21
- Spring Boot 4.2
- Spring MVC
- Spring Security
- Spring Data JPA
- Spring JDBC / JdbcTemplate
- JWT
- BCrypt

### Database

- MySQL
- SQL
- H2 (Test)

### Test & Infrastructure

- Gradle
- npm
- JUnit
- Testcontainers
- Jest
- ESLint
- GitHub Actions
- Docker

---

## 5. 프로젝트 구조

```text
.
├── mobile/
│   ├── App.tsx
│   ├── src/
│   │   ├── screens/          # 주요 사용자 화면
│   │   ├── assets/           # 이미지 리소스
│   │   ├── api.ts            # REST API 및 인증 요청
│   │   ├── useFocus.ts       # 네이티브 집중 기능 연동
│   │   └── useData.ts        # 서버 데이터 조회
│   │
│   ├── android/
│   │   └── app/src/main/java/com/offleague/
│   │       ├── focus/        # 앱 제한 및 시간 측정
│   │       └── ReportShareModule.java
│   │
│   └── __tests__/            # 모바일 테스트
│
├── src/
│   ├── main/
│   │   ├── java/com/example/detox/
│   │   │   ├── account/      # 회원 및 인증
│   │   │   ├── session/      # 집중 세션 관리
│   │   │   ├── group/        # 그룹 및 랭킹
│   │   │   ├── achievement/  # 업적 관리
│   │   │   └── common/       # 공통 로직 및 예외 처리
│   │   │
│   │   └── resources/       # 서버 설정 및 DB 스키마
│   │
│   └── test/                # 서버 통합 테스트
│
├── .github/workflows/       # CI 설정
├── docs/                    # 정책 및 검증 문서
├── Dockerfile
├── build.gradle
└── README.md
```

---

## 6. 시스템 동작 방식

### 6.1 시스템 아키텍처

```mermaid
flowchart LR
    A[React Native App] <--> B[Android Native Module]
    A <-->|REST API / JWT| C[Spring Boot Server]
    C <-->|JPA / JDBC| D[(MySQL)]
    B --> E[Accessibility Service]
    B --> F[Device Timer]
```

| 구성 요소 | 주요 역할 |
| --- | --- |
| React Native | 사용자 인터페이스 및 API 요청 |
| Android Native | 기기 시간 측정 및 앱 접근 제한 |
| Spring Boot | 인증, 세션 검증 및 비즈니스 로직 |
| MySQL | 사용자 및 집중 기록 영속화 |

### 6.2 집중 세션 처리

#### ① 세션 시작

- `POST /api/sessions` 호출
- Android 권한 상태 확인
- 목표 시간 범위 검증
- 사용자 행 잠금 및 `active_sessions` 테이블 활용
- 계정당 하나의 활성 세션만 허용

#### ② 기기 기반 시간 측정

- Android 네이티브 모듈을 통한 경과 시간 측정
- 접근성 서비스를 통한 앱 전환 감지
- 제한 대상 앱 접근 시 제한 화면 표시

#### ③ 서버 완료 검증

- `POST /api/sessions/{id}/complete` 호출
- 세션 소유자 검증
- 목표 종료 시각 검증
- Android 검증 상태 및 경과 시간 확인
- 목표 종료 후 최대 10분의 완료 요청 유예 시간 적용

#### ④ 집중 기록 반영

| 상태 | 설명 |
| --- | --- |
| `COMPLETED` | 정상적으로 목표 시간을 달성 |
| `STOPPED` | 사용자가 집중을 중단 |
| `VERIFICATION_FAILED` | 검증 실패 또는 유예 시간 초과 |

정상 완료된 세션의 목표 시간만 성공 기록에 반영합니다.

동일한 세션에 대한 종료 요청이 반복되더라도 기존 종료 상태를 반환하여 집중 시간이 중복 저장되지 않도록 합니다.

### 6.3 순위 및 주간 정산

| 구분 | 계산 방식 |
| --- | --- |
| 개인 통계 | 오늘, 이번 주, 전체 성공 시간 합계 |
| 그룹 내 개인 순위 | 성공 세션과 그룹 가입 기간이 겹치는 이번 주의 집중 시간 합계 |
| 그룹 대항전 | 주간 성공 시간 합계 ÷ 주 시작 기준 그룹 멤버 수 |
| 지난 주 전적 | 정산 작업 완료 후 확정된 주간 순위 제공 |

#### 시간 및 정산 정책

- 날짜 계산 기준: `Asia/Seoul`
- 서버 데이터 저장 기준: `UTC`
- 주간 시작: 월요일 00:00
- 주간 결과 확정: 화요일 00:10 이후
- 주 시작 시점의 그룹 멤버를 대항전 참가자로 지정
- 주중에 생성한 그룹은 다음 주 대항전부터 참여

일요일 23:50에 시작한 20분 집중 세션의 경우 정상 완료 시 이전 주와 새로운 주에 각각 10분씩 반영합니다.

### 6.4 주요 API

#### 인증 및 계정

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/auth/register` | 회원가입 |
| POST | `/api/auth/login` | 로그인 |
| GET | `/api/me` | 내 프로필 조회 |
| PUT | `/api/me` | 프로필 수정 |

#### 집중 세션 및 통계

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/sessions` | 집중 시작 |
| GET | `/api/sessions/active` | 활성 세션 조회 |
| POST | `/api/sessions/{id}/complete` | 집중 완료 |
| POST | `/api/sessions/{id}/stop` | 집중 중단 |
| GET | `/api/stats` | 개인 통계 조회 |
| GET | `/api/achievements` | 업적 조회 |

#### 그룹 및 랭킹

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/groups` | 그룹 목록 조회 |
| POST | `/api/groups` | 그룹 생성 |
| POST | `/api/groups/join` | 초대 코드 가입 |
| GET | `/api/groups/{group}/members` | 그룹 멤버 조회 |
| GET | `/api/groups/{group}/ranking` | 그룹 내 개인 순위 |
| GET | `/api/groups/{group}/seasons` | 그룹 시즌 기록 |
| GET | `/api/league` | 그룹 대항전 순위 |
| GET | `/api/league/seasons` | 지난 시즌 결과 |

---

## 7. 데이터 저장 방식

### 7.1 주요 데이터베이스 테이블

| Table | Description |
| --- | --- |
| `users` | 사용자 계정 및 프로필 |
| `detox_sessions` | 집중 세션 목표 및 상태 |
| `active_sessions` | 계정별 진행 중인 세션 |
| `session_results` | 검증된 성공 시간 |
| `detox_groups` | 그룹 정보 |
| `group_members` | 그룹 멤버십 및 가입·탈퇴 시각 |
| `league_members` | 주간 대항전 기준 참가자 |
| `weekly_results` | 주간 결과 |
| `group_weekly_results` | 그룹별 주간 결과 |
| `user_achievements` | 사용자 업적 |

### 7.2 Android 기기 내부 저장

| 데이터 | 저장 위치 | 목적 |
| --- | --- | --- |
| 타이머 상태 | 앱 전용 저장소 | 앱 재실행 시 상태 복구 |
| 현재 앱 및 창 정보 | Android 기기 내부 | 제한 대상 앱 판단 |
| 리포트 이미지 | 앱 캐시 | 외부 앱 공유 |

### 7.3 인증 및 접근 제어

- Spring Security 및 JWT 기반 API 인증
- BCrypt를 활용한 비밀번호 해시 저장
- 그룹 멤버만 해당 그룹의 멤버 및 개인 순위 조회 가능
- 사용자 공개 설정에 따른 실시간 집중 상태 제공

---

## 8. 로컬 실행

### 8.1 실행 환경

| 항목 | 요구사항 |
| --- | --- |
| Backend JDK | Java 21 |
| Android JDK | Java 17 |
| Node.js | 22 이상 |
| Database | MySQL |
| Android SDK | Platform 36 |
| Build Tools | 36.0.0 |
| NDK | 27.1.12297006 |
| CMake | 3.22.1 |
| IDE | IntelliJ IDEA, Android Studio |

### 8.2 MySQL 설정

MySQL 관리자 계정으로 접속한 뒤 다음 SQL을 실행합니다.

```sql
CREATE DATABASE IF NOT EXISTS off_league
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'off_league_app'@'%'
    IDENTIFIED BY 'YOUR_LOCAL_DB_PASSWORD';

GRANT CREATE, REFERENCES, SELECT, INSERT, UPDATE, DELETE
    ON off_league.* TO 'off_league_app'@'%';

SHOW GRANTS FOR 'off_league_app'@'%';

USE off_league;
SHOW TABLES;
```

기존 사용자의 비밀번호를 변경하려면 다음 명령어를 실행합니다.

```sql
ALTER USER 'off_league_app'@'%'
IDENTIFIED BY 'YOUR_LOCAL_DB_PASSWORD';
```

테이블은 서버 최초 실행 시 생성됩니다.

`%`는 로컬 Docker 개발 환경을 위한 설정이며, 실제 배포 시에는 애플리케이션 접속 호스트로 범위를 제한합니다.

### 8.3 환경 변수 설정

프로젝트 루트에 `.env` 파일을 생성합니다.

```dotenv
DETOX_DB_URL=jdbc:mysql://localhost:3306/off_league?connectionTimeZone=UTC
DETOX_DB_USER=off_league_app
DETOX_DB_PASSWORD=YOUR_LOCAL_DB_PASSWORD
DETOX_JWT_SECRET=YOUR_RANDOM_JWT_SECRET_AT_LEAST_32_BYTES
```

- DB 비밀번호는 MySQL에서 설정한 값과 동일하게 지정합니다.
- JWT 서명 키는 32바이트 이상의 임의 문자열을 사용합니다.
- 실제 비밀번호 및 JWT 비밀키는 GitHub에 업로드하지 않습니다.

### 8.4 Spring Boot 서버 실행

프로젝트 루트에서 PowerShell을 실행합니다.

```powershell
.\gradlew.bat bootRun
```

서버 실행 확인:

```powershell
curl.exe -i http://localhost:8080/api/me
```

인증 없이 호출할 경우 HTTP 401이 반환됩니다.

| 항목 | 주소 |
| --- | --- |
| Spring Boot | localhost:8080 |
| MySQL | localhost:3306 |
| Database | off_league |

IntelliJ에서 실행할 경우 `DetoxApplication` 실행 설정의 작업 디렉터리를 프로젝트 루트로 지정합니다.

### 8.5 Android 앱 실행

Windows에서 프로젝트 경로에 한글이 포함된 경우 React Native 빌드 오류를 방지하기 위해 임시 경로를 사용합니다.

#### Step 1. 모바일 소스 복사

```powershell
$mobileBuild = Join-Path $env:TEMP 'off-league-mobile'

robocopy .\mobile $mobileBuild /E /XD node_modules build .gradle .cxx .kotlin /XF local.properties

subst O: $mobileBuild
```

O: 드라이브가 사용 중이면 다른 드라이브 문자를 사용합니다.

원본 모바일 코드를 수정한 경우 빌드 전에 다시 복사합니다.

#### Step 2. Android SDK 및 ADB 설정

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

$env:Path = "$env:ANDROID_HOME\platform-tools;$env:Path"

adb devices

adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
```

#### Step 3. Metro 실행

```powershell
Set-Location (Join-Path $env:TEMP 'off-league-mobile')

npm.cmd ci
npm.cmd start
```

#### Step 4. Android 앱 설치

Metro가 실행 중인 상태에서 새로운 PowerShell을 실행합니다.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-17'

Set-Location O:\

npm.cmd run android -- --active-arch-only --no-packager
```

새 PowerShell에도 Android SDK 경로를 설정해야 합니다.

JDK 경로는 실제 설치 위치에 맞게 변경합니다.

기존 검증 환경의 JDK 및 SDK는 다음 경로 아래에 있습니다.

```text
C:\Users\Public\Documents\ESTsoft\CreatorTemp
├── off-league-jdk17
└── off-league-android-sdk
```

#### 포트 연결 구조

| Port | Description |
| --- | --- |
| 8080 | Spring Boot REST API |
| 8081 | React Native Metro |
| 3306 | MySQL |

모바일 앱의 기본 API 주소는 `mobile/src/api.ts`에서 관리합니다.

```text
http://127.0.0.1:8080/api
```

### 8.6 Android 무선 디버깅

Android 11 이상에서 PC와 휴대폰을 동일한 네트워크에 연결합니다.

개발자 옵션에서 무선 디버깅을 활성화한 후 실행합니다.

```powershell
adb pair PHONE_IP:PAIRING_PORT

adb connect PHONE_IP:DEBUG_PORT

adb devices -l

adb -s PHONE_IP:DEBUG_PORT reverse tcp:8080 tcp:8080

adb -s PHONE_IP:DEBUG_PORT reverse tcp:8081 tcp:8081
```

- 페어링 포트와 디버깅 포트는 서로 다를 수 있습니다.
- 기기 상태가 `device`이면 앱 설치를 진행합니다.
- 여러 기기가 연결된 경우 `adb -s` 옵션으로 대상을 지정합니다.
- 앱 설치 시 `--list-devices` 옵션으로 기기를 선택할 수 있습니다.
- 무선 디버깅 주소가 변경되면 재연결 및 포트 포워딩을 수행합니다.

### 8.7 주요 기능 검증

- [ ] 회원가입 및 로그인
- [ ] 사용 정보 접근 권한 설정
- [ ] 접근성 서비스 권한 설정
- [ ] 1분 집중 세션 시작
- [ ] 다른 앱 접근 시 제한 화면 표시
- [ ] 집중 중 전화 화면 접근
- [ ] 긴급 해제 기능
- [ ] 정상 완료 시 집중 시간 반영
- [ ] 중단 및 검증 실패 시 성공 시간 미반영
- [ ] 그룹 생성 및 초대 코드 가입
- [ ] 그룹원 집중 상태 공개 설정
- [ ] 개인 및 그룹 랭킹 조회
- [ ] 리포트 이미지 공유

Android 절전 또는 연결 문제로 완료 요청이 지연된 경우 목표 종료 후 10분 이내에 앱을 열어 동기화를 확인합니다.

접근성 서비스 설정에 제한된 설정 메시지가 표시되면 기기 앱 정보 메뉴에서 제한된 설정 허용 여부를 확인합니다.

---

## 9. 테스트 및 배포

### 9.1 Backend Test

기본 테스트:

```powershell
.\gradlew.bat test
```

MySQL 통합 테스트:

```powershell
$env:DETOX_TEST_MYSQL = 'true'

.\gradlew.bat test

Remove-Item Env:DETOX_TEST_MYSQL
```

MySQL 통합 테스트는 Docker 및 Testcontainers를 활용하여 별도의 임시 MySQL 컨테이너에서 수행합니다.

### 9.2 Mobile Test

`mobile` 디렉터리에서 실행합니다.

```powershell
npx.cmd tsc --noEmit

npm.cmd run lint

npm.cmd test -- --runInBand
```

### 9.3 CI/CD

GitHub Actions를 활용하여 push 및 pull request 발생 시 자동 검증을 수행합니다.

```text
Git Push / Pull Request
          ↓
GitHub Actions
          ↓
 ┌────────┴────────┐
 │                 │
Backend          Android
 │                 │
MySQL Test       TypeScript
JUnit            ESLint
 │               Jest
 │               APK Build
 └────────┬────────┘
          ↓
   Validation Result
```

Android CI에서는 필요한 SDK를 설치하고 x86_64 디버그 APK를 빌드합니다.

### 9.4 Docker Build

프로젝트 루트에서 서버 이미지를 빌드합니다.

```bash
docker build -t off-league-server .
```

### 9.5 배포 시 고려사항

- 컨테이너에서 접근 가능한 MySQL 주소 설정
- DB 계정 및 비밀번호 환경 변수 관리
- JWT 비밀키 환경 변수 관리
- HTTPS 기반 API 통신
- Android 릴리스 서명 설정

---