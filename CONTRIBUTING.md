# Contributing

## 개발 환경

- JDK 25
- Git

Gradle은 저장소에 포함된 Wrapper를 사용합니다. 별도 Gradle 설치는 필요하지 않습니다.

JDK 25로 빌드하지만 산출물은 Java 16 바이트코드와 Spigot 1.16.5 API를 호환 기준으로 사용합니다. 새 코드는 Java 16 이후 문법이나 1.16.5에 없는 Bukkit/Paper API를 직접 호출하지 않아야 합니다. 버전별 기능이 필요하면 명시적인 호환 계층과 런타임 검증을 추가하세요.

## 변경 절차

1. 별도 브랜치에서 변경합니다.
2. 공용 명령, 권한, 설정 키의 하위 호환성을 유지합니다.
3. DB나 서버 API와 무관한 로직은 가능한 한 순수 Java 코드로 분리하고 회귀 테스트를 추가합니다.
4. DB, 네트워크, 대용량 파일 작업을 서버 메인 스레드에서 실행하지 않습니다.
5. 아래 명령이 성공하는지 확인합니다.

```bash
./gradlew clean build
```

Windows에서는 `./gradlew` 대신 `.\gradlew.bat`을 사용할 수 있습니다.

## 공개 배포 메타데이터

GitHub와 플러그인 마켓에서는 다음 표기를 사용합니다.

- 프로젝트 제목: `Notice`
- 제작자 표기: `Notice by PLAYCITY BLOCK`
- 제작팀/퍼블리셔: `PLAYCITY BLOCK`
- 한 줄 설명: `Configurable periodic notices for Bukkit-compatible servers with YAML and MariaDB storage.`
- 현재 Modrinth slug: `block-notice`

공개 브랜딩을 변경하더라도 내부 플러그인 이름과 JAR 파일명은 `Notice`를 유지하고, 명령·권한·설정·저장소 식별자는 변경하지 않습니다.

## Pull request

Pull request 설명에는 변경 목적, 사용자에게 보이는 동작 변화, 설정/스키마 호환성, 실행한 테스트를 적어 주세요. 운영 서버의 비밀번호, 접속 문자열, 로그, 월드 데이터는 첨부하지 마세요.
