# Notice

**Notice by PLAYCITY BLOCK**

Notice는 Bukkit 계열 서버에 공지를 주기적으로 송출하는 Java 플러그인입니다. 기본 YAML 저장 방식과 MariaDB/MySQL·PostgreSQL 저장 방식을 지원하며, 관리 명령으로 공지와 송출 설정을 변경할 수 있습니다.

## 주요 기능

- 접속자가 있을 때만 공지를 순차 또는 무작위로 송출
- legacy 색상 코드 지원 (`&a`, `&l`, `&#RRGGBB` 등)
- YAML, MariaDB/MySQL 또는 PostgreSQL 저장
- 공지별 prefix 지정(DB 모드)
- DB 변경 사항의 수동·주기 동기화
- DB 작업을 서버 메인 스레드 밖에서 순차 처리
- 저장 성공 후에만 런타임 상태를 교체하는 실패 안전 동작
- 운영자 명령·상태·오류 안내의 한국어·영어·중국어(간체)·일본어·프랑스어 지원

## 요구 사항

- Paper·Spigot·Purpur 1.16.5~26.2
- Folia 1.19.4~26.2
- 선택한 서버 버전이 요구하는 Java 런타임
- MariaDB/MySQL 또는 PostgreSQL 서버(선택 사항, 해당 DB 저장 방식을 사용할 때만 필요)

Pufferfish 1.21.10과 Leaf 26.2도 실제 기동 검증을 통과했습니다. 이 두 서버는 자체 제공 버전 범위와 안정성 등급을 따릅니다. 세부 빌드와 검증 범위는 [`docs/compatibility.md`](docs/compatibility.md)를 참고하세요.

Paper의 권장 Java 버전은 1.16.5에서 Java 16, 1.17~1.19.4에서 Java 17, 1.20~1.21.11에서 Java 21, 26.1 이상에서 Java 25입니다. Notice 자체는 Java 16 바이트코드로 빌드됩니다. 검증한 정확한 서버 빌드는 [`docs/compatibility.md`](docs/compatibility.md)를 참고하세요.

## 설치

1. Modrinth의 Versions 탭 등 공식 배포 페이지에서 JAR을 내려받거나 아래 빌드 명령으로 직접 빌드합니다.
2. 생성된 `Notice-<version>.jar`를 서버의 `plugins` 디렉터리에 넣습니다.
3. 서버를 정상적으로 시작해 `plugins/Notice/config.yml`을 생성합니다.
4. 설정을 수정한 뒤 `/notice reload`를 실행하거나 다음 정상 재시작 때 적용합니다.

플러그인 관리 도구나 서버 `/reload` 명령을 이용한 핫 리로드는 지원하지 않습니다.

## 빌드

Windows:

```powershell
.\gradlew.bat clean build
```

Linux/macOS:

```bash
./gradlew clean build
```

배포 JAR은 `build/libs/Notice-<version>.jar`에 생성됩니다. 빌드는 JDK 25 toolchain으로 Java 16 호환 바이트코드를 만들고 Spigot 1.16.5 API를 최소 컴파일 기준으로 사용합니다. Folia API는 런타임 호환 계층으로 연결하므로 동일 JAR을 지원 서버에 사용할 수 있습니다.

### 3.3.0에서 업그레이드

Notice 3.4.0은 PostgreSQL 저장 방식을 선택적으로 추가합니다. 기존 `storage.method: yaml|mariadb`, `storage.mariadb.*`, YAML 공지와 MariaDB 테이블은 변경되지 않으므로 설정 마이그레이션 없이 JAR만 교체할 수 있습니다. PostgreSQL을 새로 사용하려는 경우에만 `storage.postgresql.*`을 설정하세요.

### 3.2.0에서 업그레이드

Notice 3.3.0은 Folia와 중국어(간체)·일본어·프랑스어 운영자 UI를 추가합니다. 명령, 권한, 설정 키, YAML 데이터와 MariaDB 스키마는 변경되지 않았습니다. 기존 JAR을 교체한 뒤 정상적으로 재시작하면 됩니다.

### 3.1.0에서 업그레이드

Notice 3.2.0은 하나의 JAR로 Paper 1.16.5~26.2를 지원합니다. 3.3.0도 이 범위와 기존 데이터 계약을 유지합니다.

### 3.0.0에서 업그레이드

Notice 3.1.0은 기존 설정에 `language` 키만 선택적으로 추가합니다. 키가 없으면 이전과 동일하게 한국어를 사용하므로 설정이나 데이터 마이그레이션이 필요하지 않습니다. 영어 운영자 메시지를 사용하려면 `/notice language en`을 실행하거나 `language: en`으로 설정하세요.

### 2.2.0에서 업그레이드

Notice 3.4.0은 기존 `plugins/Notice/config.yml`, YAML 공지, MariaDB 설정과 테이블을 그대로 사용합니다. 서버 버전에 맞는 Java 런타임을 준비하고 기존 JAR을 교체한 뒤 정상적으로 재시작하세요. 핫 리로드는 지원하지 않습니다.

## 설정

기본 설정은 [`src/main/resources/config.yml`](src/main/resources/config.yml)에 있습니다.

```yaml
enabled: true
language: ko
shuffle: false
console: false
prefix: '&6&l[공지]&r'
interval: 30
messages:
  - '&e서버 공지 예시입니다.'
  - '&a두 번째 공지 예시입니다.'

storage:
  method: yaml
  mariadb:
    host: localhost
    port: 3306
    database: notice
    table: notice_messages
    settings-table: notice_settings
    username: notice
    password: ''
    create-database: false
    ssl-mode: disable
    connect-timeout-ms: 5000
    socket-timeout-ms: 10000
    maximum-pool-size: 4
    sync-interval-minutes: 10
  postgresql:
    host: localhost
    port: 5432
    database: notice
    schema: public
    table: notice_messages
    settings-table: notice_settings
    username: notice
    password: ''
    ssl-mode: prefer
    connect-timeout-ms: 5000
    socket-timeout-ms: 10000
    maximum-pool-size: 4
    sync-interval-minutes: 10
```

`interval`은 1~86,400초, `sync-interval-minutes`는 0~10,080분 범위입니다. 동기화 주기 `0`은 주기 동기화를 끕니다. 공지는 최대 10,000개, 각 문구는 최대 4,096자, prefix는 최대 256자입니다.

`language`는 운영자 명령, 상태, 오류 및 복구 안내의 서버 공용 언어입니다. `ko`, `en`, `zh-cn`, `ja`, `fr`을 지원하며 기본값은 `ko`입니다. 공지 본문과 prefix처럼 사용자가 작성한 내용은 번역하지 않습니다. `/notice language <ko|en|zh-cn|ja|fr>`으로 재시작 없이 변경할 수 있습니다.

### DB 운영 권장 사항

- 전용 최소 권한 계정을 사용하고 비밀번호가 포함된 운영 `config.yml`은 버전 관리에 추가하지 마세요.
- 데이터베이스를 미리 만든 구성을 권장합니다. MariaDB의 `create-database: false`와 PostgreSQL은 데이터베이스 자체가 이미 존재해야 합니다.
- 원격 DB에는 `ssl-mode: verify-full`과 올바른 인증서 구성을 권장합니다.
- 플러그인은 선택한 데이터베이스 안에서 테이블과 누락된 열을 확인·생성합니다. 최초 설치나 업그레이드에는 해당 테이블의 DDL 권한이 필요하며, 이후에는 필요한 권한을 `SELECT`, `INSERT`, `UPDATE`, `DELETE`로 줄일 수 있습니다.

DB 연결에 실패하면 현재 메모리 상태를 임의로 비우거나 일부 결과로 교체하지 않습니다. `/notice status`에서 저장소 상태를 확인하고 설정을 수정한 뒤 `/notice reload`를 다시 실행하세요.

모든 저장 방식은 공지를 최대 10,000개까지 불러옵니다. DB가 이 상한을 넘으면 기존 런타임 상태를 유지한 채 동기화를 거부합니다. 유효하지 않은 공지·설정 값도 적용하지 않으며, 이 경우 문제가 있는 DB 행 ID를 로그에 남깁니다.

### YAML에서 DB로 전환

1. `plugins/Notice/config.yml`을 백업하고 MariaDB/MySQL 또는 PostgreSQL 데이터베이스와 전용 계정을 준비합니다.
2. `storage.method`를 `mariadb` 또는 `postgresql`로 바꾸고 해당 연결 정보를 입력합니다.
3. `/notice reload`를 실행한 뒤 `/notice status`에서 선택한 DB 저장소가 `정상`, DB 연결이 `준비됨`인지 확인합니다.
4. 기존 DB 공지를 유지하며 YAML 공지를 추가하려면 `/notice migrate`를 실행합니다.
5. DB 공지를 YAML 내용으로 교체하려면 `/notice migrate replace`로 대상을 확인한 뒤 안내되는 `/notice migrate replace confirm`을 실행합니다.
6. `/notice list`와 `/notice sync`로 결과를 확인합니다.

연결 또는 스키마 준비에 실패하면 마지막 정상 런타임 상태를 유지합니다. 서버 콘솔에서 원인을 확인하고 설정을 고친 뒤 `/notice reload`를 다시 실행하세요. DB에서 변경한 공지는 YAML의 `messages`에 자동으로 역동기화되지 않으므로, YAML로 되돌리기 전에는 별도 백업이 필요합니다.

## 명령어

모든 관리 명령에는 `notice.admin` 권한이 필요하며 콘솔에서도 실행할 수 있습니다.

| 명령어 | 설명 |
|---|---|
| `/notice status` | 송출 및 저장소 상태 확인 |
| `/notice reload` | 설정과 저장소 다시 불러오기 |
| `/notice start`, `/notice stop` | 자동 송출 켜기/끄기 |
| `/notice list [페이지]` | 현재 공지를 10개씩 보기 |
| `/notice add <문구>` | 공지 추가 |
| `/notice set <번호> <문구>` | 공지 수정 |
| `/notice remove <번호>` | 공지 삭제 |
| `/notice clear`, `/notice clear confirm` | 삭제 대상 확인 후 모든 공지 삭제 |
| `/notice send <문구>` | 저장하지 않고 즉시 송출 |
| `/notice prefix <prefix>` | 공통 prefix 변경 |
| `/notice msgprefix <번호> <prefix\|clear>` | 공지별 prefix 변경(DB 모드) |
| `/notice interval <초>` | 송출 주기 변경 |
| `/notice shuffle <true\|false>` | 무작위 송출 설정 |
| `/notice console <true\|false>` | 콘솔 동시 출력 설정 |
| `/notice sync` | DB 상태 즉시 다시 읽기 |
| `/notice syncinterval <분>` | DB 주기 동기화 간격 변경 |
| `/notice migrate` | YAML 공지를 DB에 추가 |
| `/notice migrate replace confirm` | 확인 후 DB 공지를 YAML 내용으로 교체 |
| `/notice language <ko\|en\|zh-cn\|ja\|fr>` | 운영자 메시지 언어 변경 |

`/notice clear`와 `/notice migrate replace`는 먼저 대상과 후속 확인 명령을 보여주며, 확인 전에는 데이터를 변경하지 않습니다. DB 교체는 기존 공지를 지우고 YAML 공지를 넣는 작업을 하나의 트랜잭션으로 처리합니다. 실패하면 기존 DB 내용이 롤백됩니다.

## 개발 및 검증

- 구조와 스레딩 경계: [`docs/architecture.md`](docs/architecture.md)
- 버전 호환성 매트릭스: [`docs/compatibility.md`](docs/compatibility.md)
- 기여 방법: [`CONTRIBUTING.md`](CONTRIBUTING.md)
- 보안 정책: [`SECURITY.md`](SECURITY.md)
- 제3자 고지: [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)
- Modrinth 공개 설명: [`docs/modrinth-description.md`](docs/modrinth-description.md)

환경 변수 기반 통합 테스트는 disposable MariaDB와 PostgreSQL에서 실제 스키마·트랜잭션·복구 경로를 검증할 수 있습니다.

## 라이선스

이 프로젝트는 [MIT License](LICENSE)로 배포됩니다. 번들된 라이브러리에는 각 라이브러리의 별도 라이선스가 적용됩니다.
