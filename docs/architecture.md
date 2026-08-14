# Architecture

## Runtime flow

Notice는 Bukkit 계열 서버 API 접근과 저장소 접근을 분리합니다.

- Bukkit 계열: 서버 메인 스레드에서 명령 처리, 스케줄러 상태, 공지 송출, 메모리 상태 교체
- Folia: global region scheduler에서 공유 상태를 직렬화하고 entity scheduler에서 플레이어 메시지 전송
- `Notice-Storage` 단일 작업 스레드: MariaDB/MySQL 또는 PostgreSQL 연결, 스키마 점검, 조회 및 변경

플러그인은 Spigot 1.16.5 API를 최소 컴파일 경계로 사용합니다. 공지와 명령 출력은 모든 지원 버전에 존재하는 Bukkit 문자열 전송 API를 사용하며, `&#RRGGBB`를 1.16 호환 hex 형식으로 변환합니다. 서버 구현 클래스, NMS, 패킷 API에는 의존하지 않습니다.

DB 작업을 단일 큐에서 처리하므로 한 플러그인 인스턴스에서 발생한 변경 순서가 유지됩니다. DB 작업이 성공하면 결과를 Bukkit 메인 스레드 또는 Folia global region scheduler로 전달하고, 현재 저장소 설정과 동일한 요청인지 확인한 뒤 메모리 상태를 교체합니다.

## Configuration lifecycle

1. 디스크의 `config.yml`을 별도로 파싱하고 타입과 범위를 검증합니다.
2. 검증된 `language`로 운영자 명령·상태·오류 안내의 로케일을 선택합니다. 공지 본문과 prefix는 사용자 작성 내용이므로 번역하지 않습니다.
3. YAML 모드에서는 검증된 설정과 메시지를 즉시 적용합니다.
4. DB 모드에서는 선택한 MariaDB/MySQL 또는 PostgreSQL 연결 풀과 스키마를 준비하고 설정·메시지 스냅샷을 읽습니다.
5. 전체 과정이 성공한 경우에만 새 DB 연결과 런타임 상태를 활성화합니다.
6. 실패 시 마지막으로 정상 적용된 메모리 상태를 유지하고 저장소 상태를 `error`로 표시합니다.

설정을 다시 불러오는 동안 이전 DB 작업 결과가 새 설정에 섞이지 않도록 세대 번호를 사용해 오래된 요청을 취소합니다.

## Persistence behavior

YAML 변경은 `config.yml` 저장이 성공한 뒤 공지 목록과 설정에 반영됩니다. DB 변경은 커밋이 끝난 뒤 메모리에 반영됩니다.

다음 작업은 트랜잭션으로 처리됩니다.

- 번호 기반 공지 수정, prefix 수정, 삭제
- 여러 YAML 공지의 일괄 마이그레이션
- `migrate replace`의 기존 행 삭제와 새 행 삽입

DB 동기화는 설정 행과 공지 목록을 하나의 읽기 트랜잭션에서 가져와 서로 다른 시점의 데이터가 섞이지 않도록 합니다.

읽기와 쓰기 트랜잭션은 서버 기본값과 무관하게 `REPEATABLE READ` 격리 수준을 사용합니다. 공지 조회는 최대 10,001행까지만 요청해 10,000개를 넘는 추가 적재를 차단하며, 스키마 생성·보완 쿼리에도 JDBC 제한 시간을 적용합니다.

## Schema

MariaDB/MySQL 메시지 테이블:

```sql
CREATE TABLE notice_messages (
    id INT NOT NULL AUTO_INCREMENT,
    message TEXT NOT NULL,
    prefix_override TEXT NULL,
    PRIMARY KEY (id)
);
```

설정 테이블은 `id = 1`인 단일 행에 공통 prefix, 송출 주기, 무작위 송출, 콘솔 출력, DB 동기화 주기를 저장합니다. 시작 시 필요한 테이블과 누락된 열을 안전하게 확인합니다.

PostgreSQL은 선택한 `schema` 안에 같은 논리 컬럼을 만들며 `id`에 identity를 사용합니다. 설정 행은 동일하게 `id = 1`이고, upsert는 `ON CONFLICT`로 처리합니다. DB별 SQL 차이는 저장소 구현 내부에 격리됩니다.

## Shutdown

플러그인이 비활성화되면 송출 및 동기화 태스크를 취소하고, 새 저장소 작업을 받지 않으며, 전용 작업기와 HikariCP 연결 풀을 닫습니다. 핫 리로드를 전제로 상태를 유지하지 않습니다.
