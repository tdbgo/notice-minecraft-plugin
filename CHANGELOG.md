# Changelog

## [3.4.0] - 2026-08-14

### Added

- `storage.method: postgresql` 저장 방식과 `postgres`, `pgsql`, `pg`, `pgdb` 별칭
- PostgreSQL 스키마·테이블 자동 준비, 트랜잭션 기반 공지/설정 변경 및 수동·주기 동기화
- PostgreSQL 설정 검증, 실패 경로 단위 테스트와 환경 변수 기반 disposable DB 통합 테스트

### Changed

- MariaDB에 결합되어 있던 런타임 저장소를 공통 DB 계약으로 분리
- DB 관리자 안내를 MariaDB 전용 문구에서 MariaDB·PostgreSQL 공통 문구로 변경하고 5개 언어 번역 보강
- PostgreSQL JDBC 42.7.13을 배포 JAR에 포함

### Compatibility

- 기존 `storage.method: mariadb`와 모든 `storage.mariadb.*` 키, 테이블·데이터를 그대로 유지
- `Notice`, `/notice`, `notice.admin`, `plugins/Notice`, Java 패키지와 기존 YAML 동작을 변경하지 않음
- PostgreSQL은 별도 `storage.postgresql.*` 설정을 사용하므로 기존 서버는 설정 변경 없이 업그레이드 가능

## [3.3.0] - 2026-08-13

### Added

- Folia 전역·entity scheduler 호환 계층과 `folia-supported: true` 선언
- 운영자 메시지용 간체 중국어(`zh-cn`), 일본어(`ja`), 프랑스어(`fr`) 로케일
- Spigot·Purpur·Pufferfish·Leaf·Folia 격리 런타임 호환성 검증

### Changed

- Folia에서 공유 플러그인 상태를 global region scheduler로 직렬화하고 플레이어 메시지를 entity scheduler에서 전송
- `/notice language` 자동 완성과 검증 범위를 `ko`, `en`, `zh-cn`, `ja`, `fr`로 확장
- 제공 의존성 고지를 실제 컴파일 경계인 Spigot API 1.16.5로 정정

### Compatibility

- 기존 `plugins/Notice`, 명령, 권한, 설정 키, YAML 데이터와 MariaDB 스키마는 변경하지 않음
- 기존 설정에 `language`가 없거나 `ko`/`en`이면 이전 동작을 그대로 유지

이 프로젝트는 [Semantic Versioning](https://semver.org/)을 따릅니다.

## [3.2.0] - 2026-08-13

### Added

- Paper 1.16.5, 1.17.1, 1.18.2, 1.19.4, 1.20.6, 1.21.11, 26.1.2, 26.2 격리 기동 호환성 매트릭스
- 빌드 시 Java class major가 60을 넘지 않는지 검사하는 호환성 게이트
- compact hex(`&#RRGGBB`)와 반복형 hex(`&x&R&R&G&G&B&B`) 문자열 출력 회귀 테스트

### Changed

- 최소 컴파일 API를 Spigot 1.16.5로, 플러그인 `api-version`을 1.16으로 변경
- Java 25 toolchain에서 Java 16 호환 바이트코드를 생성하도록 변경
- 버전별 메시지 API 차이를 피하도록 공지 출력을 안정적인 Bukkit 문자열 경계로 변경
- JUnit을 Java 16 호환 5.11.4 계열로 조정

### Compatibility

- 동일한 `Notice-3.2.0.jar`로 Paper 1.16.5~26.2 지원
- 기존 명령, 권한, 설정 키, 데이터 폴더, YAML 데이터와 MariaDB 스키마를 변경하지 않음
- 운영 Java 버전은 각 Paper 릴리스의 요구 사항을 따름

## [3.1.0] - 2026-08-13

### Added

- 운영자 명령, 상태, 오류 및 복구 안내의 한국어·영어 출력 지원
- `language: ko|en` 설정과 즉시 저장·적용되는 `/notice language <ko|en>` 명령
- 언어 파싱, 동적 번역 및 미번역 시스템 문구 차단 회귀 테스트

### Changed

- 기여 문서의 개발 JDK를 실제 빌드 기준인 Java 25로 정정
- 보안 지원 계열을 최신 3.x 및 현재 3.1.x로 명시
- 영문·국문 Modrinth 프로젝트 설명과 공개 메타데이터 안내 추가

### Compatibility

- 기존 설정에 `language`가 없으면 한국어를 사용하므로 3.0.0 및 이전 동작을 유지
- 플러그인 이름, 데이터 폴더, 명령, 권한, Java 패키지, YAML/MariaDB 설정 및 스키마를 변경하지 않음

## [3.0.0] - 2026-08-09

### Added

- 실제 disposable MariaDB에서 잘못된 공지 행과 설정 행, 10,000개 초과 공지를 거부하는 통합 테스트
- DB 읽기 실패 뒤 저장 데이터가 훼손되지 않고 정상 값으로 복구되는 실패 경로 검증

### Changed

- 단일 지원 기준을 Paper 26.2 build 111과 Java 25로 변경
- Java 컴파일 대상과 GitHub Actions 런타임을 Java 25로 변경
- 공개 버전을 3.0.0으로 올리고 JAR 파일명을 `Notice-3.0.0.jar`로 유지

### Compatibility

- `Notice` 플러그인 이름, 메인 클래스, `/notice`, `notice.admin`, `plugins/Notice` 데이터 폴더를 유지
- 기존 YAML 설정 키, MariaDB 설정, 데이터베이스·테이블 이름과 저장 스키마를 변경하지 않음
- 2.2.0의 설정과 저장 데이터를 별도 마이그레이션 없이 재사용

## [2.2.0] - 2026-07-22

### Added

- MariaDB TLS, 연결 제한 시간, 소켓 제한 시간, 연결 풀 크기 설정
- 저장소 상태를 포함한 `/notice status` 출력
- 공지 목록 페이지와 전체 삭제·DB 교체 확인 단계
- 단위 테스트, GitHub Actions, Dependabot 구성
- 설치·운영·기여·보안 문서

### Changed

- Paper 1.21.11, Java 21, Gradle 9.6.1 기준으로 빌드 환경 갱신
- MariaDB 작업을 전용 단일 작업 스레드에서 실행하도록 변경
- 설정과 메시지를 영구 저장 성공 후에만 런타임에 반영하도록 변경
- 설정 값과 DB 식별자에 명시적인 검증 및 상한 추가
- `migrate replace`를 원자적 트랜잭션으로 변경
- 공개 제작팀 메타데이터를 PLAYCITY BLOCK으로 통일하고 기존 `Notice` 내부 식별자 유지
- MariaDB 트랜잭션 격리 수준과 스키마 쿼리 제한 시간을 명시적으로 적용
- 도움말과 상태 출력을 운영자 중심의 한국어 안내로 정리하고 DB 작업 진행·복구 안내 추가

### Fixed

- DB 지연이 서버 메인 스레드를 멈출 수 있던 문제
- DB 교체 마이그레이션 중간 실패 시 기존 공지가 손실될 수 있던 문제
- 설정/메시지 동기화가 서로 다른 DB 시점의 값을 섞을 수 있던 문제
- MariaDB 공지 행 수가 YAML 상한을 넘어도 제한 없이 메모리에 적재될 수 있던 문제
- 최초 설정 로딩 실패가 상태 화면에서 계속 `loading`으로 표시되던 문제

## [2.1.0]

- YAML 및 MariaDB 저장, 공지별 prefix, 주기 동기화 지원
