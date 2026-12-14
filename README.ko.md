# Notice

**Notice by PLAYCITY BLOCK**

[English documentation](README.md) · [Modrinth에서 Notice 배포 버전 보기](https://modrinth.com/plugin/block-notice/versions)

Notice는 Bukkit 계열 Minecraft 서버에서 공지 목록을 주기적으로 송출하는 플러그인입니다. 한 번 설정한 뒤에는 신경 쓸 일이 없도록, JAR 하나·설정 파일 하나·명령 하나로 구성했습니다.

잘하는 일은 많지 않고 분명합니다. 공지는 정해진 주기마다 순서대로 또는 무작위로 송출되고, legacy·hex 색상 코드는 작성한 그대로 표시됩니다. 모든 운영 작업은 `/notice` 하위 명령으로 처리하며 탭 완성을 지원합니다. 전체 목록 삭제와 DB 공지 전체 교체에는 확인 단계가 있습니다. 값은 저장 전에 범위를 검사하므로, 잘못된 값은 송출을 망가뜨리는 대신 메시지와 함께 거부됩니다.

확장은 저장 방식에서 이루어집니다. 기본값인 YAML은 외부 서비스가 필요 없습니다. 브라우저에서 공지를 관리하고 싶다면 MariaDB/MySQL 또는 PostgreSQL을 지정하면 되고, Notice는 그 DB에서 공지를 읽습니다. 같은 테이블에 쓰는 인증된 백엔드는 직접 만들면 됩니다. Notice 자체에는 웹 대시보드가 없으며, 이 방식의 서버 측 절반만 담당합니다.

Notice는 서버 전체에서 bStats가 활성화된 경우 `playcity-notice`(ID `35852`)로 표준 사용 통계를 보고합니다. [공식 대시보드](https://bstats.org/plugin/bukkit/playcity-notice/35852)

---

## 1. 요구 사항

| | |
|---|---|
| Paper·Purpur | `1.16.5`~`26.3` 및 아래에서 검증한 `26.4` 사전 빌드 |
| Spigot | `1.16.5`~`26.4` |
| Folia | `1.19.4`~`26.3` |
| Java | 사용하는 서버 릴리스가 요구하는 버전 (플러그인 바이트코드는 Java 16 기준) |
| 클라이언트 | 불필요. 클라이언트 모드나 리소스팩이 필요 없습니다 |
| DB | DB 저장 방식을 사용할 때만 MariaDB/MySQL 또는 PostgreSQL |

플러그인은 `api-version: '1.16'`과 `folia-supported: true`를 선언하고, Spigot 1.16.5 API로 컴파일하며, 빌드 단계에서 검증되는 Java 16 바이트코드로 배포됩니다. Folia에는 1.16.5 계열이 없기 때문에 Folia 지원은 1.19.4부터 시작합니다.

Notice 3.5.1은 Java 25에서 Paper 26.4 빌드 67(알파)과 Purpur 26.4 빌드 2665(실험판)를 검증했습니다. 사전 빌드 지원은 이 두 빌드에 한정됩니다. Pufferfish와 Leaf의 지원 빌드 및 전체 검증 결과는 [호환성 문서](docs/compatibility.md)에서 확인할 수 있습니다.

## 2. 설치

1. `Notice-<version>.jar`를 내려받거나 소스에서 빌드합니다([기여 문서](CONTRIBUTING.md) 참고).
2. JAR을 서버의 `plugins` 디렉터리에 넣습니다.
3. 서버를 정상적으로 시작합니다. 첫 시작 때 `plugins/Notice/config.yml`이 생성됩니다.
4. `plugins/Notice/config.yml`을 수정합니다.
5. `/notice reload`를 실행하거나, 다음 정상 재시작 때 적용합니다.

JAR을 교체할 때는 서버를 완전히 재시작해야 합니다. `/reload`나 플러그인 관리 플러그인을 이용한 핫 리로드는 지원하지 않습니다. [제한 사항](#9-제한-사항)을 참고하세요.

## 3. 5분 만에 시작하기

기본 YAML 모드는 DB가 필요 없습니다. `plugins/Notice/config.yml`을 열고 다음과 같이 설정합니다.

```yaml
enabled: true
language: ko
shuffle: false
console: false
prefix: '&6&l[공지]&r'
interval: 60

messages:
  - '&e서버에 오신 것을 환영합니다. /help로 명령을 확인하세요.'
  - '&#55FF55건축 전에 규칙을 확인해 주세요.'

storage:
  method: yaml
```

이어서 게임 안이나 콘솔에서 실행합니다.

```
/notice reload
/notice status
/notice send &a테스트 송출입니다.
```

`/notice status`는 송출 상태, 저장소 상태(`YAML · 정상`), 공지 개수, 주기, 송출 순서를 보여 줍니다. 접속자가 한 명이라도 있으면 위 두 공지가 60초마다 번갈아 송출됩니다.

설정 파일을 건드리지 않고 콘솔에서 목록을 만들 수도 있습니다.

```
/notice add &e서버에 오신 것을 환영합니다.
/notice add &#55FF55건축 전에 규칙을 확인해 주세요.
/notice interval 60
/notice prefix &6&l[공지]&r
/notice start
```

## 4. 공지 송출 방식

**순환.** Notice는 공지 목록을 메모리에 유지하고 `interval`초마다 한 개씩 송출합니다. `shuffle: false`이면 목록을 순서대로 돌면서 끝에서 처음으로 돌아가고, `shuffle: true`이면 매번 무작위로 고르므로 같은 공지가 연달아 나올 수 있습니다.

**접속자가 있을 때만.** 송출 작업은 플레이어가 접속하면 시작하고 마지막 플레이어가 나가면 멈춥니다. 빈 서버에서는 공지도, 예약된 송출 작업도 발생하지 않습니다. `enabled`가 `false`이거나, 공지 목록이 비어 있거나, 저장소를 불러오는 중일 때도 시작하지 않습니다.

**prefix.** `prefix` 값은 모든 공지 앞에 붙습니다. prefix가 이미 공백으로 끝나면(색상 코드는 검사에서 제외) 그대로 이어 붙이고, 그렇지 않으면 공백 하나를 넣습니다. DB 모드에서는 공지마다 개별 prefix를 지정해 공통 prefix를 덮어쓸 수 있습니다. `/notice msgprefix`를 참고하세요.

**색상.** legacy 코드(`&0`~`&f`, `&k`~`&o`, `&r`)는 모든 버전에서 동작합니다. hex 색상은 `&#RRGGBB` 형식으로 쓰며 송출 전에 1.16 호환 형식으로 변환합니다. Notice는 공지 본문을 번역하지 않으며, prefix 삽입과 색상 코드 변환을 제외하면 입력한 내용을 그대로 유지합니다.

**콘솔 출력.** `console: true`이면 송출 내용이 서버 콘솔에도 출력됩니다.

**즉시 송출.** `/notice send <문구>`는 저장하지 않고 한 번만 송출하며, 자동 송출이 꺼져 있어도 동작합니다.

**운영자 언어.** 명령 응답과 상태 메시지는 한국어·영어·중국어(간체)·일본어·프랑스어를 지원하며 `language` 또는 `/notice language`로 선택합니다. 이는 운영자용 문구에만 적용되고 공지 본문에는 영향을 주지 않습니다.

## 5. 명령과 권한

권한은 하나입니다.

| 권한 | 기본값 | 범위 |
|---|---|---|
| `notice.admin` | `op` | 모든 `/notice` 하위 명령 |

이 권한은 `plugin.yml`에서 `/notice` 명령에 부여되며, 콘솔이 아닌 발신자에 대해서는 플러그인 내부에서 한 번 더 확인합니다. 콘솔은 항상 허용됩니다.

### 모든 저장 방식에서 사용

| 명령 | 기능 |
|---|---|
| `/notice help` | 명령 요약 보기 |
| `/notice status` | 송출·저장소 상태, 개수, 주기, 순서, 언어 확인 |
| `/notice reload` | `config.yml`을 다시 읽고 저장소를 다시 연결 |
| `/notice start`, `/notice stop` | 주기 송출 켜기·끄기 (`enabled`에 기록) |
| `/notice list [페이지]` | 공지 목록 보기. 색상 적용, 페이지당 10개 |
| `/notice add <문구>` | 공지 추가 |
| `/notice set <번호> <문구>` | 해당 번호의 공지 수정 |
| `/notice remove <번호>` | 해당 번호의 공지 삭제 |
| `/notice clear` → `/notice clear confirm` | 미리 보기 후 전체 삭제 |
| `/notice send <문구>` | 저장하지 않고 즉시 송출 |
| `/notice prefix <prefix>` | 공통 prefix 설정 (인수 없이 실행하면 현재 값 표시) |
| `/notice interval <초>` | 송출 주기 설정, `1`~`86400` |
| `/notice shuffle <true\|false>` | 순차 송출과 무작위 송출 전환 |
| `/notice console <true\|false>` | 콘솔 동시 출력 전환 |
| `/notice language <ko\|en\|zh-cn\|ja\|fr>` | 운영자 메시지 언어 변경 (`config.yml`에 기록) |

### DB 모드 전용

| 명령 | 기능 |
|---|---|
| `/notice sync` | 설정과 공지를 DB에서 즉시 다시 읽기 |
| `/notice syncinterval <분>` | 자동 재조회 주기, `0`~`10080`. `0`은 끄기 |
| `/notice msgprefix <번호> <prefix\|clear>` | 공지별 prefix 지정 또는 해제 |
| `/notice migrate` | `config.yml`의 `messages`를 DB에 추가 |
| `/notice migrate replace` → `... replace confirm` | DB 공지를 `config.yml` 목록으로 교체 |

YAML 모드에서는 위 명령이 DB 저장 방식이 필요하다고 안내합니다. 번호는 1부터 시작하며 `/notice list`에 표시된 순서를 따릅니다.

전체 목록 삭제와 DB 공지 전체 교체는 두 단계입니다. 처음 실행하면 무엇이 일어날지 미리 보여 주고, `confirm`을 붙였을 때만 실행합니다. 개별 `set`과 `remove`는 즉시 적용됩니다. DB 교체는 단일 트랜잭션으로 처리하며 실패 시 롤백합니다. `config.yml`에 `messages`가 없으면 `migrate replace confirm`은 DB를 비우지 않고 그대로 둡니다.

## 6. 저장소

`storage.method`로 저장 방식을 선택합니다. 사용할 수 있는 값과 별칭은 `yaml`[`yml`, `config`], `mariadb`[`mysql`], `postgresql`[`postgres`, `pgsql`, `pg`, `pgdb`]입니다.

### 저장하는 데이터

**디스크**에는 `plugins/Notice/` 아래 `config.yml` 파일 하나만 만듭니다. 다른 파일은 생성하지 않습니다.

**DB 방식**을 선택하면 다음 두 테이블을 사용하며, 없으면 생성합니다.

| 테이블(기본 이름) | 내용 |
|---|---|
| `notice_messages` | 공지 한 건당 한 행: `id`, `message`, `prefix_override` |
| `notice_settings` | `id = 1` 한 행: `prefix`, `interval_seconds`, `shuffle`, `console`, `sync_interval_minutes` |

PostgreSQL은 설정한 스키마 안에서 동일한 논리 컬럼을 사용하며 `id`는 identity 컬럼입니다. 없는 컬럼은 시작할 때 추가하며, 이 과정에서 기존 행을 다시 쓰지는 않습니다.

두 방식 모두 플레이어 이름, UUID, IP 주소, 채팅, 통계 등 어떤 플레이어 데이터도 저장하지 않습니다.

### 읽고 쓰는 시점

| 시점 | 동작 |
|---|---|
| 서버 시작, `/notice reload` | `config.yml`을 읽습니다. DB 모드에서는 스키마를 준비하고 설정·공지 스냅샷을 한 번 읽습니다 |
| `/notice start`, `/notice stop`, `/notice language` | `config.yml`에 기록(두 방식 공통) |
| `/notice add`, `set`, `remove`, `clear`, `prefix`, `interval`, `shuffle`, `console` | YAML 모드는 `config.yml`에, DB 모드는 DB에 기록 |
| `/notice msgprefix`, `/notice migrate` | DB에 기록 |
| `/notice sync`, 주기 동기화 | DB에서 읽기 |
| 송출 | 메모리만 읽습니다. 디스크나 DB를 조회하지 않습니다 |

### 설정이 저장되는 위치

YAML 모드에서는 모든 값이 `config.yml`에 있습니다. DB 모드에서는 `prefix`, `interval`, `shuffle`, `console`, `sync-interval-minutes`가 `notice_settings` 행에 저장되고, 해당 컬럼이 null이면 `config.yml`의 값이 기본값으로 쓰입니다. `enabled`, `language`, 모든 연결 설정은 항상 `config.yml`에 남습니다.

### 동기화

Notice는 송출할 때마다 DB를 조회하지 않고, 검증된 메모리 스냅샷에서 송출합니다.

- `/notice sync`는 스냅샷을 즉시 갱신합니다.
- `storage.<저장방식>.sync-interval-minutes`는 자동 갱신 주기입니다. 기본값은 `10`분이고 `0`은 끕니다.
- `interval`은 이와 무관한 값으로, 초 단위 송출 주기입니다.
- 설정과 공지는 하나의 `REPEATABLE READ` 트랜잭션에서 함께 읽으므로, 서로 다른 시점의 데이터가 섞이지 않습니다.

연결, 스키마 준비, 읽기, 쓰기 등 모든 DB 작업은 전용 작업 스레드(`Notice-Storage`) 하나에서 처리하며 서버 스레드에서는 실행하지 않습니다. 결과는 서버 스레드 또는 Folia 전역 리전으로 돌아오고, 그사이 저장소 설정이 바뀌지 않았을 때만 적용됩니다.

갱신에 실패하면 마지막 정상 스냅샷을 유지하고 송출을 계속합니다. 시작 시 저장소를 준비하지 못하면 `/notice status`가 `오류`를 표시하고 `config.yml` 수정 후 `/notice reload`를 안내합니다.

### 웹 관리

Notice에는 웹 대시보드, HTTP 서버, API 엔드포인트가 없으며, 어떤 동반 플러그인이나 서비스도 필요로 하지 않습니다.

대신 직접 만들 수 있게 지원합니다. Notice를 DB에 연결한 뒤 인증된 자체 백엔드에서 `notice_messages`와 `notice_settings`에 쓰면, 운영진은 Minecraft 콘솔이나 RCON 권한 없이 브라우저에서 공지를 관리할 수 있습니다. `/notice sync` 또는 주기 동기화가 그 변경 사항을 서버로 가져옵니다.

인증 정보는 서버나 백엔드에만 보관하고, 최소 권한 DB 계정을 사용하세요. `create-database`는 꼭 필요한 경우가 아니면 `false`로 두고, DB를 브라우저나 공용 인터넷에 직접 노출하지 마세요.

### 선택적 Bridge 연동

Notice는 Bridge에 의존하지 않으며 Bridge를 함께 배포하지도 않습니다. Notice는 플러그인 인스턴스에 `syncMessagesFromDatabaseAsync(Runnable, Consumer<Throwable>)`와 `broadcastNoticeMessage(String)`을 공개합니다. 호환되는 Bridge 공지 어댑터는 Bukkit 플러그인 매니저에서 Notice 인스턴스를 찾아 이 메서드로 typed sync/send 작업을 실행할 수 있습니다.

Notice는 이 연동을 위해 Bukkit 서비스를 등록하거나 네트워크 엔드포인트를 열지 않습니다. 일반 공지 순환과 주기 DB 동기화는 Bridge 없이 Notice 내부에서 직접 실행됩니다. 인증, 작업 활성화, 전송 방식은 Bridge에서 설정합니다.

## 7. 설정

전체 기본값은 [`src/main/resources/config.yml`](src/main/resources/config.yml)에 있습니다.

### 일반

| 키 | 기본값 | 허용 값 |
|---|---|---|
| `enabled` | `true` | `true`, `false` |
| `language` | `ko` | `ko`, `en`, `zh-cn`, `ja`, `fr` |
| `shuffle` | `false` | `true`, `false` |
| `console` | `false` | `true`, `false` |
| `prefix` | `'&6&l[공지]&r'` | 최대 256자 |
| `interval` | `30` | `1`~`86400`초 |
| `messages` | 예시 2개 | 문자열 목록. 최대 10,000개, 각 4,096자, 빈 문자열 불가 |
| `storage.method` | `yaml` | `yaml`, `mariadb`, `postgresql` 및 위의 별칭 |

### `storage.mariadb`

| 키 | 기본값 | 허용 값 |
|---|---|---|
| `host` | `localhost` | 영숫자와 `.`, `-`, `_`. IPv6은 대괄호로 감싸야 함 |
| `port` | `3306` | `1`~`65535` |
| `database` | `notice` | 영문자·숫자·`_`, 최대 64자 |
| `table` | `notice_messages` | 같은 규칙. `settings-table`과 달라야 함 |
| `settings-table` | `notice_settings` | 같은 규칙 |
| `username` | `notice` | 비어 있지 않은 값, 최대 128자 |
| `password` | `""` | 임의 문자열 |
| `create-database` | `false` | `true`, `false` |
| `ssl-mode` | `disable` | `disable`, `trust`, `verify-ca`, `verify-full` |
| `connect-timeout-ms` | `5000` | `250`~`60000` |
| `socket-timeout-ms` | `10000` | `1000`~`300000` |
| `maximum-pool-size` | `4` | `1`~`10` |
| `sync-interval-minutes` | `10` | `0`~`10080` |

### `storage.postgresql`

MariaDB 블록과 같은 키를 사용하며 다음만 다릅니다.

| 키 | 기본값 | 허용 값 |
|---|---|---|
| `port` | `5432` | `1`~`65535` |
| `schema` | `public` | 영문자·숫자·`_`, 최대 63자. 없으면 생성 |
| `ssl-mode` | `prefer` | `disable`, `allow`, `prefer`, `require`, `verify-ca`, `verify-full` |

식별자 길이 상한은 63자이며 `create-database` 키는 없습니다. Notice를 연결하기 전에 데이터베이스를 먼저 만들어 두세요.

잘못된 값은 파일을 읽는 시점에 거부됩니다. `/notice reload`가 문제가 된 키와 허용 범위를 알려 주며 실패하고, 이전에 불러온 상태가 그대로 유지됩니다.

### 사용 통계

Notice 대시보드에서 보고에 참여한 서버 수, 동시 접속자 수, 플러그인 및 서버 버전 분포를 볼 수 있습니다. 여러 서버를 합산한 공개 통계이며, 서버 이름이나 주소 목록은 제공하지 않습니다. Notice는 커스텀 차트를 추가하지 않으며 공지 본문과 플레이어 식별자를 보내지 않습니다.

서버 운영자는 `plugins/bStats/config.yml`에 `enabled: false`를 설정하고 서버를 재시작하면 전체 플러그인의 bStats 전송을 끌 수 있습니다.

Bukkit 프로젝트 소유자는 `tdb`입니다. [공식 대시보드](https://bstats.org/plugin/bukkit/playcity-notice/35852) · [서버 운영자 안내](https://bstats.org/docs/server-owners)

### 네트워크 동작

- YAML 저장은 로컬에서 처리하고 DB 저장은 설정한 호스트와 포트에 연결합니다.
- Notice는 서버 전체 설정에 따라 bStats에 표준 지표를 HTTPS로 전송합니다.
- 실행 중에 의존성을 내려받지 않습니다. JDBC 드라이버와 커넥션 풀은 JAR 안에 포함되어 있습니다.
- 연결 문자열에는 설정한 연결·소켓 타임아웃과 SSL 모드가 반영됩니다. MariaDB URL에는 `allowLocalInfile=false`, PostgreSQL URL에는 `tcpKeepAlive=true`와 `ApplicationName=Notice`가 적용되며, 모든 구문에 10초 쿼리 타임아웃이 걸립니다.

## 8. 업그레이드

**3.4.0 또는 3.5.0 → 3.5.1.** 서버를 종료한 상태에서 JAR을 교체하세요. 기존 설정과 DB 스키마를 그대로 사용할 수 있습니다.

**3.3.0 → 3.4.0.** 서버를 멈추고 JAR을 교체한 뒤 다시 시작하면 됩니다. 이름이 바뀐 항목은 없습니다. 플러그인 이름, JAR 기본 이름, Java 패키지, `/notice`, `notice.admin`, `plugins/Notice`, 모든 설정 키, MariaDB/MySQL 테이블·컬럼 이름이 그대로이며 기존 YAML과 MariaDB/MySQL 데이터를 그대로 읽습니다. PostgreSQL은 완전한 선택 사항이므로, 사용할 때만 `storage.postgresql.*`을 설정하면 됩니다.

**일반 지침.** JAR 교체는 항상 서버를 멈춘 상태에서 하세요. 업그레이드 전에 `plugins/Notice/config.yml`과, DB를 사용한다면 DB도 백업하세요. 설정 파일에 없는 키는 오류 대신 기본값으로 처리됩니다.

## 9. 제한 사항

설치 전에 알아 둘 내용입니다.

- **핫 리로드 미지원.** `/reload`와 플러그인 관리 플러그인은 지원하지 않습니다. `/notice reload`는 설정과 저장소를 다시 읽고, JAR 교체에는 재시작이 필요합니다. 런타임 상태는 핫 리로드 후 유지되지 않습니다.
- **빈 서버에서는 송출이 멈춥니다.** 결함이 아니라 의도된 동작입니다.
- **전역 순환 하나만 지원합니다.** 월드별·권한별·플레이어별 대상 지정이나 공지별 개별 일정은 없으며, 모든 공지가 하나의 주기와 하나의 대상 범위를 공유합니다.
- **공지별 prefix는 DB 모드 전용입니다.** YAML 모드에서는 `/notice msgprefix`를 사용할 수 없습니다.
- **채팅 문구만 지원합니다.** 공지는 채팅 메시지이며 title, 액션바, 보스바, 소리, 인게임 GUI는 지원하지 않습니다.
- **legacy와 `&#RRGGBB` 색상만 지원합니다.** MiniMessage, JSON 컴포넌트, 클릭·호버 텍스트는 지원하지 않으며 플레이스홀더도 지원하지 않습니다.
- **상한이 있습니다.** 공지 10,000개, 공지당 4,096자, prefix 256자, 커넥션 풀 최대 10입니다.
- **탭 완성에 상한이 있습니다.** 공지 번호는 100개 이하일 때만, 페이지 번호는 100페이지까지만 제안합니다.
- **포크 검증 범위가 좁습니다.** Pufferfish와 Leaf는 [호환성 문서](docs/compatibility.md)에 적힌 단일 빌드에서만 검증했습니다.
- **저장 방식은 세 가지입니다.** YAML, MariaDB/MySQL, PostgreSQL이며 SQLite, MongoDB, 별도 파일 DB는 지원하지 않습니다.

## 10. 문제 해결

**공지가 송출되지 않습니다.** `/notice status`를 실행하세요. 이유를 그대로 알려 줍니다. 꺼져 있으면 `/notice start`, 등록된 공지가 없으면 공지를 추가하고, 접속자를 기다리는 상태면 서버가 비어 있는 것입니다. 저장소 줄이 `정상`인지도 확인하세요.

**저장소가 `오류`로 표시됩니다.** 원인은 서버 콘솔에 남습니다. 잘못된 호스트, 거부된 로그인, 없는 데이터베이스, 허용되지 않는 SSL 모드 등입니다. `config.yml`을 고치고 `/notice reload`를 실행하세요. 그동안에는 마지막 정상 상태로 계속 동작합니다.

**DB 명령이 저장소가 준비되지 않았다고 합니다.** 시작이 아직 진행 중이거나(`불러오는 중` — 잠시 후 `/notice status` 재확인) 준비에 실패한 경우입니다. 복구 절차는 같습니다. `/notice status` 확인 → 연결 설정 수정 → `/notice reload`.

**`/notice reload`가 실행되지 않습니다.** 진행 중인 DB 작업 개수를 알려 줍니다. 작업이 끝난 뒤 다시 실행하세요. 쓰기와 그 결과 사이에 리로드가 끼어드는 것을 막기 위한 동작입니다.

**값이 거부되었습니다.** 오류 메시지가 키와 허용 범위를 알려 줍니다. `interval`이 `1`~`86400`을 벗어난 경우, `sync-interval-minutes`가 `10080`을 넘은 경우, 테이블 이름에 하이픈이나 점이 들어간 경우(영문자·숫자·`_`만 허용), `table`과 `settings-table`을 같은 이름으로 둔 경우가 흔합니다.

**색상이 적용되지 않습니다.** `§`가 아니라 `&` 코드를 사용하세요. hex는 축약 없이 정확히 `&#RRGGBB` 형식이어야 합니다.

**DB에서 바꾼 내용이 반영되지 않습니다.** `/notice sync`를 실행하거나 `sync-interval-minutes`를 줄이세요. Notice는 스냅샷에서 송출하며 매 송출마다 DB를 조회하지 않습니다.

**`/notice migrate replace confirm`이 아무 일도 하지 않았습니다.** `config.yml`에 `messages`가 없으면, 빈 파일이 DB를 지우는 일이 없도록 의도적으로 DB를 그대로 둡니다.

**업그레이드 후 플러그인이 로드되지 않습니다.** 서버 릴리스가 요구하는 Java 버전을 확인하고, 서버 구현과 버전이 [1번 항목](#1-요구-사항)의 지원 범위에 있는지 확인하세요.

## 11. 지원과 라이선스

- [호환성](docs/compatibility.md) — 검증한 서버·Java·DB 매트릭스
- [아키텍처](docs/architecture.md) — 런타임 흐름, 수명 주기, 스키마
- [변경 이력](CHANGELOG.md)
- [기여 안내](CONTRIBUTING.md) — 빌드 요구 사항과 PR 기준
- [보안 정책](SECURITY.md) — 취약점 비공개 신고 방법
- [서드파티 고지](THIRD_PARTY_NOTICES.md) — 번들 라이브러리와 라이선스
- [Modrinth 등록 문구](docs/modrinth-description.ko.md)

버그 신고와 기능 제안은 [GitHub 이슈 트래커](https://github.com/tdbgo/notice-minecraft-plugin/issues)를 이용하세요. 취약점은 공개 이슈 대신 [SECURITY.md](SECURITY.md)의 절차를 따라 주세요. `plugin.yml`에 선언된 프로젝트 웹사이트는 <https://wiki.playcity.kr>입니다.

Notice는 PLAYCITY BLOCK이 [MIT License](LICENSE)로 배포하며 저작권은 Copyright (c) 2025-2026 PLAYCITY입니다. 번들 라이브러리에는 각 라이브러리의 라이선스가 적용됩니다. [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)를 참고하세요.
