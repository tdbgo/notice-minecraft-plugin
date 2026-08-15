# Notice — Modrinth 소개

[English](modrinth-description.md)

Modrinth 등록 양식에 제출하는 정식 문구는 [영문 문서](modrinth-description.md)에 있습니다. 이 문서는 같은 내용을 한국어로 확인하기 위한 참고용 요약입니다.

## 등록 정보 요약

| 항목 | 값 |
|---|---|
| 제목 | `Notice` |
| 부제 | `Notice by PLAYCITY BLOCK` |
| 배포자 | `PLAYCITY BLOCK` |
| 슬러그 | `block-notice` |
| 종류 | 플러그인 |
| 클라이언트 | 미지원 |
| 서버 | 필수 |
| 로더 | Bukkit, Spigot, Paper, Purpur, Folia |
| 게임 버전 | `1.16.5`~`26.2` (Folia는 `1.19.4`부터) |
| 라이선스 | MIT |
| 버전 | `3.4.0` (Release) |
| 배포 파일 | `Notice-3.4.0.jar` |
| 필수·선택 의존성 | 없음 |

DB는 운영자가 준비하는 외부 인프라이므로 Modrinth 의존성으로 등록하지 않습니다. JDBC 드라이버와 커넥션 풀은 JAR에 포함되어 있어 설치나 실행 중에 내려받는 것이 없습니다.

제출할 때는 소개 문구에 대한 `Contains AI-generated content` 공개 옵션을 켭니다. AI 생성·파생 이미지는 프로젝트 페이지에 올리지 않습니다.

## 소개 문구

**Notice by PLAYCITY BLOCK**

Notice는 Bukkit 계열 서버에서 공지 목록을 주기적으로 송출하는 플러그인입니다. 한 번 설정하면 더 손대지 않아도 되도록 JAR 하나, 설정 파일 하나, 명령 하나로 구성했습니다.

JAR을 `plugins`에 넣고 서버를 시작한 뒤 `plugins/Notice/config.yml`을 수정하고 `/notice reload`를 실행하면 됩니다. 기본 YAML 저장 방식은 외부 서비스가 필요 없습니다.

**주요 기능**

- 순차 또는 무작위 순환 송출, 주기는 1초에서 24시간까지
- legacy 색상 코드와 `&#RRGGBB` hex 지원
- 공통 prefix와 DB 모드의 공지별 prefix
- 접속자가 있을 때만 송출하며 빈 서버에서는 동작하지 않음
- `/notice send`로 저장 없이 즉시 송출
- 콘솔 동시 출력 선택 가능
- 저장 전 값 검증과 전체 목록 삭제·DB 공지 전체 교체 시 확인 단계
- 운영자 메시지 한국어·영어·중국어(간체)·일본어·프랑스어 지원

**저장과 웹 관리**

`storage.method`를 `yaml`, `mariadb`, `postgresql` 중에서 고릅니다. DB 모드에서는 공지 테이블과 설정 행 하나를 사용하며, 매 송출마다 조회하지 않고 검증된 메모리 스냅샷에서 송출합니다.

- `/notice sync`는 스냅샷을 즉시 갱신합니다.
- `storage.<저장방식>.sync-interval-minutes`는 자동 갱신 주기이며 기본값 `10`분, `0`은 끄기입니다.
- `interval`은 이와 별개인 초 단위 송출 주기입니다.
- 설정과 공지는 하나의 `REPEATABLE READ` 트랜잭션에서 함께 읽습니다.

모든 DB 작업은 전용 작업 스레드에서 처리하며 서버 스레드에서는 실행하지 않습니다. 갱신에 실패하면 마지막 정상 스냅샷을 유지하고 송출을 계속합니다.

Notice에는 **웹 대시보드, HTTP 서버, API 엔드포인트가 없고** 동반 플러그인도 필요하지 않습니다. 대신 같은 테이블에 쓰는 인증된 백엔드를 직접 만들면, 운영진이 Minecraft 콘솔이나 RCON 권한 없이 브라우저에서 공지를 관리할 수 있습니다.

Bridge 연동은 선택 사항이며 함께 배포되지 않습니다. Notice는 호환되는 Bridge 공지 어댑터가 호출할 수 있는 비동기 sync와 즉시 send 메서드를 공개하지만, 일반 공지 순환과 주기 DB 동기화에는 Bridge가 필요하지 않습니다.

**호환성**

하나의 JAR로 Paper·Spigot·Purpur `1.16.5`~`26.2`와 Folia `1.19.4`~`26.2`를 지원합니다. Pufferfish와 Leaf는 대표 빌드를 검증했습니다. 사용하는 서버 릴리스가 요구하는 Java를 사용하면 되고 클라이언트 모드는 필요하지 않습니다. 핫 리로드는 지원하지 않으므로 JAR 교체 시 서버를 멈추고 진행하세요.

**개인정보와 네트워크**

텔레메트리, 분석, 업데이트 확인, 크래시 리포트가 없습니다. YAML 모드는 네트워크 연결을 전혀 열지 않고, DB 모드는 설정한 호스트와 포트에만 연결합니다. 플레이어 이름, UUID, IP 주소, 채팅, 통계 등 어떤 플레이어 데이터도 저장하지 않으며 실행 중에 내려받는 것도 없습니다.

**명령**

`/notice`의 `help`, `status`, `reload`, `start`, `stop`, `list`, `add`, `set`, `remove`, `clear`, `send`, `prefix`, `interval`, `shuffle`, `console`, `language`와 DB 전용인 `sync`, `syncinterval`, `msgprefix`, `migrate`를 제공합니다. 권한은 운영자 기본값인 `notice.admin` 하나입니다.

## 3.4.0 릴리스 문구

첫 공개 릴리스입니다.

**추가**

- `storage.method: postgresql`로 PostgreSQL 저장 방식 지원. `postgres`, `pgsql`, `pg`, `pgdb` 별칭 사용 가능
- PostgreSQL 스키마 준비, 트랜잭션 쓰기, 수동·주기 동기화
- PostgreSQL 검증과 실패 경로 테스트, 일회용 DB 통합 테스트

**변경**

- DB 런타임을 MariaDB 전용 구현에서 분리
- DB 상태 및 운영자 메시지를 MariaDB/MySQL과 PostgreSQL 공통으로 일반화
- PostgreSQL JDBC 드라이버 42.7.13 번들

**호환성**

- 기존 YAML과 MariaDB/MySQL 설정·테이블·데이터가 그대로 유지됩니다
- `Notice`, `/notice`, `notice.admin`, `plugins/Notice`, Java 패키지가 변경되지 않았습니다
- PostgreSQL은 별도의 `storage.postgresql.*` 블록을 통한 선택 사항입니다

3.3.0에서 올릴 때는 서버를 멈추고 JAR을 교체한 뒤 다시 시작하면 됩니다.
