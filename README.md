# OFF LEAGUE

OFF LEAGUE는 집중하는 동안 다른 앱 사용을 줄이고, 목표를 달성한 시간을 친구들과 비교할 수 있는 **Android용 그룹 디지털 디톡스 앱**입니다. React Native 앱이 타이머와 화면을 제공하고, Android 네이티브 코드가 기기에서 앱 접근을 제한합니다. Spring Boot 서버는 완료 요청을 검증한 뒤 MySQL에 기록하고 통계와 순위를 계산합니다.

| 구분 | 핵심 기술 | 역할 |
| --- | --- | --- |
| 프론트엔드 (Frontend) | TypeScript, React Native | Android 화면, 타이머 UI, 서버 API 호출 |
| Android 네이티브 | Java, Kotlin, Android SDK | 기기에서 경과 시간 측정, 앱 접근 제한, 리포트 이미지 공유 |
| 백엔드 (Backend) | Java 21, Spring Boot | 로그인, 집중 세션 검증, 통계와 순위 집계 |
| 데이터베이스 (DB) | MySQL, SQL | 계정, 성공 세션, 그룹과 주간 순위 저장 |

## 목차

- [프로젝트 개요](#1-프로젝트-개요)
- [주요 기능](#2-주요-기능)
- [사용 흐름](#3-사용-흐름)
- [기술 스택](#4-기술-스택)
- [프로젝트 구조](#5-프로젝트-구조)
- [시스템 동작 방식](#6-시스템-동작-방식)
- [데이터 저장 방식](#7-데이터-저장-방식)
- [로컬 실행](#8-로컬-실행)
- [테스트 및 배포](#9-테스트-및-배포)

## 1. 프로젝트 개요

혼자 집중 목표를 정해 기록할 수도 있고, 초대 코드로 그룹을 만들어 친구들과 이번 주 집중 시간을 비교할 수도 있습니다. 예를 들어 25분 집중을 시작하면 설정한 제한이 기기에서 작동합니다. 목표를 채우고 서버 검증을 통과하면 25분이 기록에 반영됩니다. 도중에 긴급 해제로 종료하면 세션 이력에 중단으로 남습니다.

## 2. 주요 기능

| 기능 | 설명 |
| --- | --- |
| 계정 및 프로필 | 회원가입, 로그인, 닉네임 변경, 그룹원에게 진행 중인 집중 상태를 공개할지 설정 |
| 집중 타이머 | 1~1,440분 목표 설정, 계정당 진행 중인 세션 1개, 완료·중단 처리 |
| 앱 사용 제한 | 사용 정보 접근과 접근성 서비스 권한으로 기기에서 앱 전환을 감지하고 제한 화면 표시 |
| 전화 및 긴급 해제 | 집중 중 전화 화면을 열 수 있고, 긴급 해제 버튼으로 제한을 즉시 종료 |
| 개인 기록 | 오늘·이번 주·전체 성공 시간, 세션 이력, 등급 및 업적 조회 |
| 리포트 공유 | 오늘·이번 주 집중 시간과 현재 등급을 이미지로 만들어 Android 공유 메뉴로 전달 |
| 그룹 | 그룹 생성, 초대 코드 가입, 멤버 조회, 그룹 탈퇴 |
| 주간 순위 | 그룹 내 개인 순위와 전체 그룹 대항전 순위, 확정된 지난 주 결과 조회 |

## 3. 사용 흐름

1. 회원가입하거나 로그인한 뒤 **집중** 화면에서 사용 정보 접근과 접근성 서비스를 허용합니다.
2. 목표 시간을 정하고 시작합니다. 타이머가 진행되는 동안 제한 대상 앱을 열면 제한 화면이 표시됩니다.
3. 목표를 채우면 **기록**에서 성공 시간을 확인합니다. 서버 검증을 통과한 목표 시간만 통계에 포함됩니다.
4. **그룹**에서 그룹을 만들거나 초대 코드로 가입합니다. 그룹에 속해 있던 기간의 성공 시간이 해당 그룹의 개인 순위에 반영됩니다.
5. **대항전**에서 그룹별 평균 집중 시간을 확인합니다. 다음 주 월요일부터 새 주간 집계가 시작됩니다.

## 4. 기술 스택

| 구분 | 언어 및 기술 | 사용한 곳 |
| --- | --- | --- |
| Android 화면 | **TypeScript**, TSX, React 19.2, React Native 0.83 | 로그인, 타이머, 그룹, 대항전과 기록 화면 및 REST API 호출 |
| Android 네이티브 | **Java**, **Kotlin**, Android SDK | Java로 접근 제한·기기 타이머·이미지 공유를 구현하고 Kotlin으로 앱과 액티비티 진입점 구성 |
| 서버 | **Java 21**, Spring Boot 4.2, Spring MVC | 계정, 집중 세션, 통계 및 순위 REST API |
| 인증 | Spring Security, JWT, BCrypt | Bearer 토큰으로 API 요청을 인증하고 비밀번호 해시 저장 |
| 데이터 | **SQL**, MySQL, Spring JDBC의 JdbcTemplate, Spring Data JPA | 세션과 랭킹 집계에 SQL 사용, 계정 엔티티와 저장소에 JPA 사용 |
| 빌드 | Gradle, npm, Metro, Android JDK 17 | 서버·APK 빌드, 모바일 의존성 설치, 개발용 JavaScript 번들 제공 |
| 검증 및 배포 | JUnit, H2, Testcontainers, Jest, ESLint, GitHub Actions, Docker | API 테스트, 모바일 코드 검사, Android CI 빌드, 서버 이미지 패키징 |

## 5. 프로젝트 구조

```text
.
├── mobile/
│   ├── App.tsx                       앱 진입점과 화면 전환
│   ├── src/
│   │   ├── screens/                  집중, 기록, 그룹, 대항전, 프로필 등
│   │   ├── api.ts                    API 기본 주소와 인증 요청
│   │   ├── useFocus.ts               집중 화면과 Android 네이티브 모듈 연동
│   │   └── useData.ts                화면에 필요한 서버 데이터 조회
│   ├── android/app/src/main/java/com/offleague/
│   │   ├── focus/                    권한 확인, 시간 측정, 앱 제한, 완료 요청 전달
│   │   └── ReportShareModule.java    리포트 PNG 생성과 공유
│   └── __tests__/                    모바일 테스트
├── src/
│   ├── main/java/com/example/detox/
│   │   ├── account/                  회원가입, 인증, 프로필
│   │   ├── session/                  세션 시작·종료, 완료 검증, 통계
│   │   ├── group/                    초대, 멤버십, 개인 순위, 대항전 정산
│   │   ├── achievement/              업적 부여와 조회
│   │   └── common/                   시간 경계 계산, SQL 접근, 공통 오류
│   ├── main/resources/              서버 설정과 MySQL 스키마
│   └── test/                         서버 통합 테스트
├── .github/workflows/ci.yml          GitHub Actions 설정
├── Dockerfile                        서버 컨테이너 이미지 설정
└── docs/                             정책 및 검증 기록
```

## 6. 시스템 동작 방식

```mermaid
flowchart LR
    UI["React Native 화면"] <-->|네이티브 모듈 호출| Android["Android 타이머와 접근성 서비스"]
    UI -->|REST API와 JWT| Server["Spring Boot 서버"]
    Android -->|세션 완료·중단 요청| Server
    Server -->|SQL 조회와 저장| DB[(MySQL)]
```

### 집중 세션 시작부터 기록까지

1. **시작** — 앱이 권한 상태와 목표 시간을 `POST /api/sessions`로 전달합니다. 서버는 권한 플래그와 목표 시간 범위를 확인하고, 사용자 행 잠금과 `active_sessions` 테이블로 계정당 하나의 진행 중 세션만 허용합니다.
2. **기기에서 시간 측정** — Android 네이티브 모듈이 기기의 경과시간을 사용해 시간을 측정합니다. 제한 대상 앱을 열면 접근성 서비스가 제한 화면을 표시합니다.
3. **완료 검증** — 서버는 `POST /api/sessions/{id}/complete`에서 세션 소유자, 목표 종료 시각, Android에서 전달한 검증 상태와 경과시간을 확인합니다. 목표 종료 후 완료 요청을 받을 수 있는 유예 시간은 10분입니다.
4. **기록 반영** — 검증을 통과하면 `COMPLETED`로 종료하고 실제 요청 도착 시각과 무관하게 목표 시간만 성공 기록에 저장합니다. 중단은 `STOPPED`, 검증 실패나 유예 시간 만료는 `VERIFICATION_FAILED`로 남습니다. 같은 세션의 종료 요청이 반복되어도 기존 종료 상태를 반환하고 성공 기록은 한 번만 저장합니다.

### 순위와 주간 정산

| 구분 | 계산 방식 |
| --- | --- |
| 개인 통계 | 오늘, 이번 주, 전체의 성공 시간 합계 |
| 그룹 내 개인 순위 | 성공 세션, 이번 주, 해당 그룹 가입 기간이 겹치는 시간만 합산 |
| 그룹 대항전 | 월요일 00:00 기준 그룹 멤버들의 주간 성공 시간 합계 ÷ 기준 시점의 멤버 수 |
| 지난 주 전적 | 화요일 00:10 이후 서버의 정산 작업이 완료되면 확정 순위 제공 |

날짜 경계는 한국 시간(`Asia/Seoul`)으로 계산하고 서버 세션 시각은 UTC로 저장합니다. 예를 들어 일요일 23:50에 시작한 20분 세션을 정상 완료하면 전 주와 새 주에 각각 10분이 포함됩니다. 대항전은 주 시작 시점에 참여자를 정하므로, 주중에 만든 그룹은 다음 주 대항전부터 집계됩니다.

### 주요 API

| 기능 | 메서드와 경로 |
| --- | --- |
| 회원가입·로그인 | `POST /api/auth/register`, `POST /api/auth/login` |
| 내 프로필 조회·수정 | `GET /api/me`, `PUT /api/me` |
| 세션 시작·진행 조회 | `POST /api/sessions`, `GET /api/sessions/active` |
| 세션 완료·중단 | `POST /api/sessions/{id}/complete`, `POST /api/sessions/{id}/stop` |
| 내 통계·업적 | `GET /api/stats`, `GET /api/achievements` |
| 그룹 목록·생성·가입 | `GET /api/groups`, `POST /api/groups`, `POST /api/groups/join` |
| 그룹 멤버·개인 순위 | `GET /api/groups/{group}/members`, `GET /api/groups/{group}/ranking` |
| 주간 전적·대항전 | `GET /api/groups/{group}/seasons`, `GET /api/league`, `GET /api/league/seasons` |

## 7. 데이터 저장 방식

| 데이터 | 저장 위치 | 사용 목적 |
| --- | --- | --- |
| 계정, 비밀번호 해시, 집중 상태 공개 설정 | MySQL `users` | 로그인과 프로필 관리 |
| 세션 목표·상태와 진행 중 세션 | MySQL `detox_sessions`, `active_sessions` | 집중 이력과 계정당 활성 세션 관리 |
| 검증된 성공 시간 구간 | MySQL `session_results` | 개인 통계와 주간 순위 계산 |
| 그룹과 가입·탈퇴 시각 | MySQL `detox_groups`, `group_members` | 초대 코드 및 기간별 멤버십 관리 |
| 주 시작 기준 멤버, 확정 순위, 업적 | MySQL `league_members`, `weekly_results`, `group_weekly_results`, `user_achievements` | 참가자 기준 보존, 지난 시즌 결과 및 업적 조회 |
| 기기 타이머 상태 | Android 앱 전용 저장소 | 앱이 다시 열릴 때 타이머와 완료 전달 상태 복구 |
| 현재 앱과 창 정보 | Android 기기 내부 | 제한 대상 판단에 사용 |
| 공유용 리포트 이미지 | Android 앱 캐시 | 사용자가 선택한 앱에 Android 공유 기능으로 전달 |

그룹 멤버 목록과 개인 순위 API는 해당 그룹 멤버만 조회할 수 있습니다. 그룹원에게 진행 중 집중 상태를 표시하는지는 프로필의 공개 설정을 따릅니다.

## 8. 로컬 실행

### 8.1 MySQL 설정

MySQL 관리자 계정으로 접속한 뒤 아래 SQL을 실행합니다. `YOUR_LOCAL_DB_PASSWORD`를 로컬 개발용 비밀번호로 바꾸고 서버 설정에도 같은 값을 사용하세요.

```sql
CREATE DATABASE IF NOT EXISTS off_league
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'off_league_app'@'%'
  IDENTIFIED BY 'YOUR_LOCAL_DB_PASSWORD';

GRANT CREATE, REFERENCES, SELECT, INSERT, UPDATE, DELETE
  ON off_league.* TO 'off_league_app'@'%';

SHOW GRANTS FOR 'off_league_app'@'%';
USE off_league;
SHOW TABLES;
```

`off_league_app`을 이미 다른 비밀번호로 생성했다면 `ALTER USER 'off_league_app'@'%' IDENTIFIED BY 'YOUR_LOCAL_DB_PASSWORD';`로 맞추세요. `%`는 Docker 포트 포워딩을 쓰는 로컬 개발 예시에 맞춘 값입니다. MySQL을 별도 호스트에 배포할 때는 애플리케이션 접속 호스트로 범위를 좁히세요. 테이블은 서버를 처음 실행할 때 생성됩니다. 그 뒤 MySQL에서 `USE off_league; SHOW TABLES;`로 확인할 수 있습니다.

### 8.2 Spring Boot 서버 실행

JDK 21을 준비한 뒤 프로젝트 루트에 `.env`를 작성합니다. 아래 값 중 DB 비밀번호를 앞 단계에서 설정한 값으로 바꾸고, JWT 서명 키는 32바이트 이상의 임의 문자열을 지정하세요.

```properties
DETOX_DB_URL=jdbc:mysql://localhost:3306/off_league?connectionTimeZone=UTC
DETOX_DB_USER=off_league_app
DETOX_DB_PASSWORD=YOUR_LOCAL_DB_PASSWORD
DETOX_JWT_SECRET=YOUR_RANDOM_JWT_SECRET_AT_LEAST_32_BYTES
```

프로젝트 루트에서 PowerShell로 서버를 실행합니다. Spring Boot가 이 위치의 `.env`를 읽습니다.

```powershell
.\gradlew.bat bootRun
```

기본 접속 주소는 `localhost:3306/off_league`입니다. MySQL 포트나 호스트가 다르면 `.env`의 `DETOX_DB_URL`을 수정하세요. 서버 포트는 `8080`입니다. IntelliJ에서 실행할 때는 `DetoxApplication` 실행 설정의 작업 디렉터리를 프로젝트 루트로 지정하세요.

서버 확인용 명령입니다. 인증 없이 호출하면 HTTP 401이 반환됩니다.

```powershell
curl.exe -i http://localhost:8080/api/me
```

### 8.3 Android 앱 실행

Node.js 22 이상, Android Studio, Android SDK Platform 36, Build-Tools 36.0.0, Platform-Tools, NDK 27.1.12297006 및 CMake 3.22.1을 준비하세요. Android Studio SDK Manager에서 설치할 수 있습니다. Android 빌드에는 JDK 17, 서버에는 JDK 21을 사용하세요. 각 PowerShell 세션에서 해당 JDK 경로를 `JAVA_HOME`으로 지정합니다.

현재 프로젝트 경로에는 한글이 있어 Windows에서 Android의 React Native 모듈 경로가 깨질 수 있습니다. 프로젝트 루트에서 모바일 소스를 복사한 뒤 짧은 가상 드라이브로 연결합니다. `O:`가 사용 중이면 빈 드라이브 문자를 사용하세요. 원본의 모바일 코드를 수정하면 빌드 전에 `robocopy`를 다시 실행합니다.

```powershell
$mobileBuild = Join-Path $env:TEMP 'off-league-mobile'
robocopy .\mobile $mobileBuild /E /XD node_modules build .gradle .cxx .kotlin /XF local.properties
subst O: $mobileBuild
```

USB 디버깅으로 휴대폰을 연결하거나 Android Studio에서 에뮬레이터를 실행합니다. 무선 연결을 사용한다면 아래 무선 디버깅 절의 연결 명령을 실행한 뒤 Metro를 시작합니다. SDK를 다른 곳에 설치했다면 해당 경로를 사용하세요.

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:ANDROID_HOME\platform-tools;$env:Path"
adb devices
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081

Set-Location (Join-Path $env:TEMP 'off-league-mobile')
npm.cmd ci
npm.cmd start
```

Metro가 실행 중인 상태에서 프로젝트 루트에 두 번째 PowerShell을 열어 앱을 설치합니다. 앞서 사용한 `ANDROID_HOME`과 JDK 경로가 새 창에도 적용되어 있는지 확인하세요.

```powershell
# 이 값을 JDK 17을 설치한 경로로 바꿉니다.
$env:JAVA_HOME = 'C:\path\to\jdk-17'
Set-Location O:\
npm.cmd run android -- --active-arch-only --no-packager
```

이 PC에서 검증에 사용한 JDK 17과 Android SDK는 `C:\Users\Public\Documents\ESTsoft\CreatorTemp` 아래의 `off-league-jdk17`, `off-league-android-sdk`에 있습니다. JDK는 `bin\java.exe`가 있는 하위 폴더를 지정합니다.

기기가 여러 대 연결돼 있으면 `adb -s 기기ID reverse tcp:8080 tcp:8080`과 `adb -s 기기ID reverse tcp:8081 tcp:8081`로 대상 기기를 지정하세요. 앱의 기본 API 주소는 [mobile/src/api.ts](mobile/src/api.ts)의 `http://127.0.0.1:8080/api`입니다. `adb reverse`는 기기의 8080 포트를 PC의 Spring Boot API로, 8081 포트를 PC의 Metro로 연결합니다. MySQL에는 Spring Boot 서버가 직접 접속합니다.

#### 무선 디버깅으로 휴대폰 연결

Android 11 이상에서 휴대폰과 PC를 같은 네트워크에 연결하고, 개발자 옵션의 **무선 디버깅**을 켭니다. 처음 연결할 때는 **페어링 코드로 기기 페어링** 화면에 표시되는 주소로 페어링한 다음, 무선 디버깅 기본 화면에 표시되는 주소로 접속합니다. 두 포트는 서로 다를 수 있습니다.

```powershell
adb pair PHONE_IP:PAIRING_PORT
adb connect PHONE_IP:DEBUG_PORT
adb devices -l
adb -s PHONE_IP:DEBUG_PORT reverse tcp:8080 tcp:8080
adb -s PHONE_IP:DEBUG_PORT reverse tcp:8081 tcp:8081
```

`adb devices -l`에서 휴대폰 상태가 `device`이면 위의 Metro 실행 및 APK 설치 명령을 이어서 실행합니다. 여러 기기가 연결돼 있으면 설치 명령에 `--list-devices`를 추가해 목록에서 휴대폰을 선택합니다. 무선 디버깅을 껐다 켠 뒤 연결 주소가 바뀌면 새 주소로 연결하고 포트 포워딩도 다시 설정합니다.

### 8.4 앱에서 확인할 작업

1. 회원가입한 뒤 **집중** 탭의 **사용 정보 접근**, **접근성 서비스** 설정에서 OFF LEAGUE를 각각 켭니다.
2. 집중 시간 직접 설정에 `1`을 입력하고 시작합니다. 다른 앱을 열면 제한 화면이 표시되는지, 전화 열기와 긴급 해제가 작동하는지 확인합니다. 정상 완료한 기록은 **기록** 탭에서 확인할 수 있습니다.
3. 1분 세션을 정상 완료했을 때만 성공 시간이 1분 늘어나는지, 중단이나 권한 해제 시 시간이 반영되지 않는지 확인합니다. Android가 절전 중이었거나 연결이 끊겼다면 목표 종료 후 10분 이내에 앱을 열어 동기화를 확인합니다.
4. 두 계정으로 그룹을 만들고 초대 코드로 가입합니다. 프로필에서 집중 상태 공개를 켠 계정만 다른 그룹원에게 진행 상태가 표시되는지 확인합니다.
5. 주간 순위는 한국 시간 월요일 00:00을 기준으로 바뀝니다. 지난 주 확정 전적은 경계를 넘은 세션의 완료를 반영한 뒤 화요일 00:10 이후에 표시됩니다. 이번 주에 새로 만든 그룹은 다음 주 대항전부터 참여합니다.

추가 실기기 검증 항목은 [검증 기록](docs/ai-workflow.md)에 있습니다. USB 설치에서 접근성 항목에 제한된 설정 메시지가 표시되면 기기 앱 정보의 메뉴에서 제한된 설정 허용 여부를 확인하세요.

## 9. 테스트 및 배포

GitHub Actions는 push와 pull request에서 서버의 MySQL 통합 테스트와 Android 빌드를 실행합니다. Android 작업은 TypeScript 검사, ESLint, Jest를 거친 뒤 필요한 Android SDK를 설치하고 x86_64 디버그 APK를 빌드합니다.

```powershell
.\gradlew.bat test
$env:DETOX_TEST_MYSQL = 'true'
.\gradlew.bat test
Remove-Item Env:DETOX_TEST_MYSQL
```

두 번째 실행에는 Docker가 필요합니다. 테스트는 별도 임시 MySQL 컨테이너를 사용합니다. Android 타입 검사와 테스트는 `mobile`에서 실행합니다.

```powershell
npx.cmd tsc --noEmit
npm.cmd run lint
npm.cmd test -- --runInBand
```

서버 이미지는 프로젝트 루트에서 `docker build -t off-league-server .`로 빌드합니다. EC2에서 실행할 때는 컨테이너의 `DETOX_DB_URL`에 컨테이너에서 접근할 수 있는 MySQL 주소를 사용하고, DB 사용자·비밀번호·JWT 비밀키를 환경변수로 주입하세요. 배포 시에는 HTTPS API 주소를 모바일에 설정하고 릴리스 서명을 구성하세요.
