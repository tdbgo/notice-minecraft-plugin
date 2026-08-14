# Notice

**Notice by PLAYCITY BLOCK**

[English](README.md)

Notice는 Bukkit 계열 Minecraft 서버를 위한 주기 공지 플러그인입니다.

가장 간단하게 시작할 수 있으면서도, 운영에 필요한 기본기를 충실히 제공하고, 필요할 때 웹 관리 방식으로 확장할 수 있도록 설계했습니다.

- **간단한 시작:** JAR 하나를 설치하고 YAML 파일 하나를 수정한 뒤 `/notice reload`를 실행합니다.
- **충실한 기본기:** 순차·무작위 송출, 즉시 송출, legacy·hex 색상, 공지별 prefix, 안전한 검증과 운영 명령을 지원합니다.
- **웹 확장 가능:** 소규모 서버는 YAML을 그대로 사용하고, 필요하면 MariaDB/MySQL 또는 PostgreSQL과 자체 웹 관리 인터페이스를 연결할 수 있습니다.

## 요구 사항

- Paper·Spigot·Purpur `1.16.5`~`26.2`
- Folia `1.19.4`~`26.2`
- 선택한 서버 버전이 요구하는 Java
- DB 저장 방식을 사용할 때만 MariaDB/MySQL 또는 PostgreSQL

정확한 검증 빌드는 [호환성 문서](docs/compatibility.md)를 참고하세요.

## 설치

1. 공식 배포 페이지에서 `Notice-<version>.jar`를 내려받거나 소스에서 빌드합니다.
2. JAR을 서버의 `plugins` 디렉터리에 넣습니다.
3. 서버를 정상적으로 시작합니다.
4. `plugins/Notice/config.yml`을 수정합니다.
5. `/notice reload`를 실행하거나 다음 정상 재시작 때 적용합니다.

`/reload` 또는 플러그인 관리 도구를 이용한 핫 리로드는 지원하지 않습니다.

## 빠른 시작

기본 YAML 모드는 외부 서비스가 필요하지 않습니다.

```yaml
enabled: true
language: ko
shuffle: false
interval: 30
messages:
  - '&e서버 공지 예시입니다.'
  - '&#55FF55건축 전에 규칙을 확인해 주세요.'

storage:
  method: yaml
```

전체 기본 설정은 [`src/main/resources/config.yml`](src/main/resources/config.yml)에 있습니다.

운영자 메시지는 한국어·영어·중국어(간체)·일본어·프랑스어를 지원합니다. 공지 본문은 작성한 문구 그대로 표시됩니다.

## DB와 웹 관리

공지 데이터를 DB에 저장하려면 `storage.method`를 `mariadb` 또는 `postgresql`로 설정합니다. MariaDB/MySQL과 PostgreSQL을 지원하며 기존 명령·권한·데이터 폴더는 바뀌지 않습니다.

웹 개발 스택에 익숙하다면 선택한 DB 위에 인증된 관리 백엔드와 웹 UI를 구축할 수 있습니다. 그러면 운영자는 Minecraft 콘솔이나 RCON 권한 없이 브라우저에서 공지를 관리할 수 있습니다. Notice 자체에 웹 대시보드가 포함되지는 않습니다.

Notice는 매 송출마다 DB를 조회하지 않고 검증된 상태를 메모리에 유지합니다.

- `/notice sync`: DB 상태를 즉시 반영합니다.
- `storage.<database>.sync-interval-minutes`: 자동 동기화 주기입니다.
- 기본 동기화 주기는 `10`분입니다.
- `0`은 주기 동기화를 끕니다.
- `interval`은 별도의 공지 송출 간격이며 초 단위입니다.

DB 작업은 비동기로 처리합니다. 완전하고 유효한 데이터를 읽은 뒤에만 새 상태를 적용하며, 실패하면 마지막 정상 상태를 유지합니다.

DB 비밀번호는 서버 또는 백엔드에만 보관하고 최소 권한 계정을 사용하세요. DB를 브라우저나 공용 인터넷에 직접 노출해서는 안 됩니다.

## 주요 명령

모든 관리 명령에는 `notice.admin` 권한이 필요합니다.

| 명령 | 기능 |
|---|---|
| `/notice status` | 송출·저장소 상태 확인 |
| `/notice reload` | 설정과 저장소 다시 불러오기 |
| `/notice start`, `/notice stop` | 주기 송출 켜기·끄기 |
| `/notice list [페이지]` | 공지 목록 보기 |
| `/notice add`, `/notice set`, `/notice remove` | 공지 추가·수정·삭제 |
| `/notice send <문구>` | 저장하지 않고 즉시 송출 |
| `/notice sync` | DB 상태 즉시 동기화 |
| `/notice syncinterval <분>` | DB 자동 동기화 주기 변경 |
| `/notice migrate` | YAML 공지를 DB에 추가 |
| `/notice migrate replace confirm` | DB 공지를 YAML 내용으로 교체 |
| `/notice language <ko\|en\|zh-cn\|ja\|fr>` | 운영자 메시지 언어 변경 |

전체 명령은 [영문 README](README.md#commands)에 정리되어 있습니다. 삭제와 DB 교체는 확인 단계를 거치며, DB 교체는 실패 시 롤백됩니다.

## 3.3.0에서 업그레이드

Notice 3.4.0은 PostgreSQL 저장 방식을 선택적으로 추가합니다. 기존 YAML과 MariaDB/MySQL 설정·테이블·명령·권한·데이터 경로는 그대로 유지됩니다. JAR을 교체한 뒤 정상적으로 재시작하세요. PostgreSQL을 선택할 때만 `storage.postgresql.*`을 설정하면 됩니다.

## 빌드

빌드에는 JDK 25가 필요합니다. 산출물은 Java 16 바이트코드와 Spigot 1.16.5 API를 호환 기준으로 사용합니다.

```powershell
.\gradlew.bat clean build
```

배포 JAR은 `build/libs/Notice-<version>.jar`에 생성됩니다.

## 라이선스

Notice는 [MIT License](LICENSE)로 배포됩니다. 번들 라이브러리에는 각 라이브러리의 라이선스가 적용됩니다.
