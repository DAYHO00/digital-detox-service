# OFF LEAGUE

Android용 그룹 디지털 디톡스 앱입니다. 성공한 집중 시간으로 그룹 내 주간 순위와 그룹 대항전 성적을 집계합니다.

## 폴더 구조

| 위치 | 역할 |
| --- | --- |
| `src/main/java/com/example/detox/account` | 회원가입, 로그인, JWT, 프로필과 공개 설정 |
| `src/main/java/com/example/detox/session` | 세션 상태, 목표 시간 검증, 성공 기록, 통계 |
| `src/main/java/com/example/detox/group` | 초대 코드, 멤버, 주간 순위, 시즌 마감, 그룹 대항전 |
| `src/main/java/com/example/detox/achievement` | 누적 시간, 연속 달성, 시즌 우승 업적 |
| `src/main/resources` | MySQL 설정과 테이블 스키마 |
| `src/test` | HTTP API 통합 테스트, H2 기본 및 MySQL Testcontainers 모드 |
| `mobile/src/screens` | 로그인, 홈, 그룹, 대항전, 프로필 화면 |
| `mobile/src` | 공통 UI, API, 타이머 연동 |
| `mobile/android/app/src/main/java/com/offleague/focus` | Android 권한 확인, 경과시간 관리, 접근 제한 서비스 |
| `docs` | 정책과 검증 기록 |

## 1. MySQL 설정

이미 열린 `mysql>` 프롬프트에 관리자 계정으로 아래 SQL을 입력합니다. 로컬 실행용 `.env`의 MySQL 비밀번호는 `1234`입니다.

```sql
CREATE DATABASE IF NOT EXISTS off_league
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'off_league_app'@'%'
  IDENTIFIED BY '1234';

GRANT CREATE, REFERENCES, SELECT, INSERT, UPDATE, DELETE
  ON off_league.* TO 'off_league_app'@'%';

SHOW GRANTS FOR 'off_league_app'@'%';
USE off_league;
SHOW TABLES;
```

`off_league_app`을 이미 다른 비밀번호로 생성했다면 `ALTER USER 'off_league_app'@'%' IDENTIFIED BY '1234';`로 맞추세요. `%`는 Docker 포트 포워딩을 쓰는 로컬 개발 예시에 맞춘 값입니다. MySQL을 별도 호스트에 배포할 때는 애플리케이션 접속 호스트로 범위를 좁히세요. 테이블은 서버를 처음 실행할 때 생성됩니다. 그 뒤 MySQL에서 `USE off_league; SHOW TABLES;`로 확인할 수 있습니다.

## 2. Spring Boot 서버 실행

JDK 21이 필요합니다. 프로젝트 루트에서 PowerShell을 열어 실행하면 Spring Boot가 루트의 `.env`를 읽습니다.

```powershell
.\gradlew.bat bootRun
```

기본 접속 주소는 `localhost:3306/off_league`입니다. MySQL 포트나 호스트가 다르면 `.env`의 `DETOX_DB_URL`을 수정하세요. 서버 포트는 `8080`입니다. IntelliJ에서 실행할 때는 `DetoxApplication` 실행 설정의 작업 디렉터리를 프로젝트 루트로 지정하세요.

서버 확인용 명령입니다. 인증 없이 호출하면 HTTP 401이 반환됩니다.

```powershell
curl.exe -i http://localhost:8080/api/me
```

## 3. Android 앱 실행

Node.js 22 이상, Android Studio, Android SDK Platform 36, Build-Tools 36.0.0, Platform-Tools, NDK 27.1.12297006 및 CMake 3.22.1을 준비하세요. Android Studio SDK Manager에서 설치할 수 있습니다. Android 빌드에는 JDK 17, 서버에는 JDK 21을 사용하세요. 각 PowerShell 세션에서 해당 JDK 경로를 `JAVA_HOME`으로 지정합니다.

현재 프로젝트 경로에는 한글이 있어 Windows에서 Android의 React Native 모듈 경로가 깨질 수 있습니다. 프로젝트 루트에서 모바일 소스를 복사한 뒤 짧은 가상 드라이브로 연결합니다. `O:`가 사용 중이면 빈 드라이브 문자를 사용하세요. 원본의 모바일 코드를 수정하면 빌드 전에 `robocopy`를 다시 실행합니다.

```powershell
$mobileBuild = Join-Path $env:TEMP 'off-league-mobile'
robocopy .\mobile $mobileBuild /E /XD node_modules build .gradle .cxx .kotlin /XF local.properties
subst O: $mobileBuild
```

Android 기기에서 USB 디버깅을 켜고 USB로 연결하거나 Android Studio에서 에뮬레이터를 실행합니다. 아래는 기본 SDK 위치를 쓰는 예시입니다. SDK를 다른 곳에 설치했다면 해당 경로를 사용하세요.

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

기기가 여러 대 연결돼 있으면 `adb -s 기기ID reverse tcp:8080 tcp:8080`과 `adb -s 기기ID reverse tcp:8081 tcp:8081`로 대상 기기를 지정하세요. 앱의 기본 API 주소는 [mobile/src/api.ts](mobile/src/api.ts)의 `http://127.0.0.1:8080/api`입니다. 위 명령으로 기기의 포트가 PC의 서버와 Metro에 연결됩니다.

## 4. 앱에서 확인할 작업

1. 회원가입한 뒤 **집중** 탭의 **사용 정보 접근**, **접근성 서비스** 설정에서 OFF LEAGUE를 각각 켭니다.
2. 집중 시간 직접 설정에 `1`을 입력하고 시작합니다. 다른 앱을 열면 제한 화면이 표시되는지, 전화 열기와 긴급 해제가 작동하는지 확인합니다. 정상 완료한 기록은 **기록** 탭에서 확인할 수 있습니다.
3. 1분 세션을 정상 완료했을 때만 성공 시간이 1분 늘어나는지, 중단이나 권한 해제 시 시간이 반영되지 않는지 확인합니다. Android가 절전 중이었거나 연결이 끊겼다면 목표 종료 후 10분 이내에 앱을 열어 동기화를 확인합니다.
4. 두 계정으로 그룹을 만들고 초대 코드로 가입합니다. 프로필에서 집중 상태 공개를 켠 계정만 다른 그룹원에게 진행 상태가 표시되는지 확인합니다.
5. 주간 순위는 한국 시간 월요일 00:00을 기준으로 바뀝니다. 지난 주 확정 전적은 경계를 넘은 세션의 완료를 반영한 뒤 화요일 00:10 이후에 표시됩니다. 이번 주에 새로 만든 그룹은 다음 주 대항전부터 참여합니다.

추가 실기기 검증 항목은 [검증 기록](docs/ai-workflow.md)에 있습니다. USB 설치에서 접근성 항목에 제한된 설정 메시지가 표시되면 기기 앱 정보의 메뉴에서 제한된 설정 허용 여부를 확인하세요.

## 테스트 및 배포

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
