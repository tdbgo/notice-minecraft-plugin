# Notice — Modrinth 소개

[English](modrinth-description.md)

**Notice by PLAYCITY BLOCK**

Notice는 가장 간단한 사용 경험, 안정적인 기본기, 웹 관리로의 확장 가능성을 함께 제공하는 서버 공지 플러그인입니다.

JAR 하나를 설치하고 서버를 시작한 뒤 `plugins/Notice/config.yml`을 수정하고 `/notice reload`를 실행하면 됩니다. 기본 YAML 저장 방식은 별도 서비스가 필요 없습니다. 순차·무작위 송출, 접속자가 있을 때만 송출, legacy·hex 색상, `/notice send` 즉시 송출을 지원합니다.

웹 관리가 필요하면 MariaDB/MySQL 또는 PostgreSQL을 선택하고 인증된 백엔드와 관리 UI를 연결할 수 있습니다. 운영자는 Minecraft 콘솔이나 RCON 권한 없이 브라우저에서 공지를 관리할 수 있습니다. Notice 자체에 웹 대시보드가 포함되지는 않습니다.

Notice는 검증된 DB 상태를 메모리에 유지합니다.

- `/notice sync`는 DB 상태를 즉시 반영합니다.
- `storage.<database>.sync-interval-minutes`는 자동 동기화 주기입니다.
- 기본값은 `10`분이며 `0`은 주기 동기화를 끕니다.
- `interval`은 별도의 공지 송출 간격이며 초 단위입니다.

DB 작업은 비동기로 처리하며, 동기화에 실패하면 마지막 정상 상태를 유지합니다.

하나의 JAR로 Paper·Spigot·Purpur `1.16.5`~`26.2`와 Folia `1.19.4`~`26.2`를 지원합니다. 운영자 메시지는 한국어·영어·중국어(간체)·일본어·프랑스어를 지원합니다.

핫 리로드는 지원하지 않습니다. JAR 교체 후 서버를 정상적으로 재시작하세요.
