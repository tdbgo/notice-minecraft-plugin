package com.playcity.notice;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NoticeLocalizer {
    private static final String ENGLISH_FALLBACK =
            "The requested operation could not be completed. Check the server console.";

    private static final Map<String, String> ENGLISH_EXACT = Map.ofEntries(
            Map.entry("설정과 저장소를 다시 불러오는 중입니다...", "Reloading configuration and storage..."),
            Map.entry("설정을 다시 불러왔습니다.", "Configuration reloaded."),
            Map.entry("자동 공지를 시작했습니다.", "Automatic notices started."),
            Map.entry("자동 공지를 중지했습니다.", "Automatic notices stopped."),
            Map.entry("무작위", "random"),
            Map.entry("순차", "sequential"),
            Map.entry("켜짐", "enabled"),
            Map.entry("꺼짐", "disabled"),
            Map.entry("준비됨", "ready"),
            Map.entry("준비되지 않음", "not ready"),
            Map.entry("정상", "ready"),
            Map.entry("불러오는 중", "loading"),
            Map.entry("오류", "error"),
            Map.entry("종료됨", "closed"),
            Map.entry("복구: 서버 콘솔에서 원인을 확인하고 config.yml을 수정한 뒤 /notice reload",
                    "Recovery: check the server console, fix config.yml, then run /notice reload"),
            Map.entry("안내: 저장소를 불러오는 중입니다. 완료 후 다시 확인하세요.",
                    "Storage is loading. Check again when loading is complete."),
            Map.entry("시작: /notice start", "Start: /notice start"),
            Map.entry("첫 공지 추가: /notice add <문구>", "Add the first notice: /notice add <message>"),
            Map.entry("등록된 공지가 없습니다.", "No notices are registered."),
            Map.entry("페이지는 1 이상의 정수여야 합니다.", "The page must be an integer of 1 or greater."),
            Map.entry("번호는 1 이상의 정수여야 합니다.", "The number must be an integer of 1 or greater."),
            Map.entry("prefix를 입력하세요. 삭제하려면 clear를 사용하세요.",
                    "Enter a prefix, or use clear to remove it."),
            Map.entry("삭제할 공지가 없습니다.", "There are no notices to delete."),
            Map.entry("storage.method=mariadb 일 때만 사용할 수 있습니다.",
                    "This command is available only when storage.method=mariadb."),
            Map.entry("DB 저장 방식을 사용할 때만 사용할 수 있습니다.",
                    "This command is available only with a database storage method."),
            Map.entry("MariaDB 저장소가 준비되지 않았습니다.", "The MariaDB storage is not ready."),
            Map.entry("DB 저장소가 준비되지 않았습니다.", "The database storage is not ready."),
            Map.entry("MariaDB 설정이 없습니다.", "MariaDB settings are missing."),
            Map.entry("PostgreSQL 설정이 없습니다.", "PostgreSQL settings are missing."),
            Map.entry("messages 값은 문자열 목록이어야 합니다.", "messages must be a list of strings."),
            Map.entry("config.yml의 공지가 비어 있으면 DB를 변경하지 않습니다.",
                    "If config.yml contains no notices, the database will not be changed."),
            Map.entry("config.yml에 마이그레이션할 공지가 없습니다.",
                    "There are no notices to migrate from config.yml."),
            Map.entry("MariaDB 동기화가 이미 진행 중입니다. /notice status로 확인하세요.",
                    "MariaDB synchronization is already running. Check /notice status."),
            Map.entry("DB 동기화가 이미 진행 중입니다. /notice status로 확인하세요.",
                    "Database synchronization is already running. Check /notice status."),
            Map.entry("MariaDB 동기화를 시작합니다...", "Starting MariaDB synchronization..."),
            Map.entry("DB 동기화를 시작합니다...", "Starting database synchronization..."),
            Map.entry("공지를 MariaDB에 추가하는 중입니다...", "Adding the notice to MariaDB..."),
            Map.entry("공지를 DB에 추가하는 중입니다...", "Adding the notice to the database..."),
            Map.entry("MariaDB에서 모든 공지를 삭제하는 중입니다...", "Deleting all notices from MariaDB..."),
            Map.entry("DB에서 모든 공지를 삭제하는 중입니다...", "Deleting all notices from the database..."),
            Map.entry("config.yml 공지로 MariaDB 내용을 교체하는 중입니다...",
                    "Replacing MariaDB notices with notices from config.yml..."),
            Map.entry("config.yml 공지로 DB 내용을 교체하는 중입니다...",
                    "Replacing database notices with notices from config.yml..."),
            Map.entry("config.yml 공지를 MariaDB에 추가하는 중입니다...",
                    "Adding notices from config.yml to MariaDB..."),
            Map.entry("config.yml 공지를 DB에 추가하는 중입니다...",
                    "Adding notices from config.yml to the database..."),
            Map.entry("공통 prefix를 MariaDB에 저장하는 중입니다...", "Saving the shared prefix to MariaDB..."),
            Map.entry("공통 prefix를 DB에 저장하는 중입니다...", "Saving the shared prefix to the database..."),
            Map.entry("송출 주기를 MariaDB에 저장하는 중입니다...", "Saving the broadcast interval to MariaDB..."),
            Map.entry("송출 주기를 DB에 저장하는 중입니다...", "Saving the broadcast interval to the database..."),
            Map.entry("DB 동기화 주기를 MariaDB에 저장하는 중입니다...",
                    "Saving the database synchronization interval to MariaDB..."),
            Map.entry("DB 동기화 주기를 DB에 저장하는 중입니다...",
                    "Saving the database synchronization interval to the database..."),
            Map.entry("공지를 즉시 송출했습니다.", "The notice was broadcast immediately."),
            Map.entry("prefix를 변경했습니다.", "The prefix was changed."),
            Map.entry("초는 1 이상의 정수여야 합니다.", "Seconds must be an integer of 1 or greater."),
            Map.entry("분은 0 이상의 정수여야 합니다.", "Minutes must be a non-negative integer."),
            Map.entry("true 또는 false를 입력하세요.", "Enter true or false."),
            Map.entry("Notice 관리자 도움말", "Notice administration help"),
            Map.entry("대기 중 (저장소 불러오는 중)", "waiting (storage is loading)"),
            Map.entry("대기 중 (등록된 공지 없음)", "waiting (no notices registered)"),
            Map.entry("실행 중", "running"),
            Map.entry("대기 중 (접속자가 생기면 시작)", "waiting (starts when a player joins)"),
            Map.entry("중지됨 (DB 연결 확인 필요)", "stopped (check the database connection)"),
            Map.entry("지금 동기화 중", "synchronizing now"),
            Map.entry("자동 동기화 꺼짐", "automatic synchronization disabled"),
            Map.entry("저장소를 불러오는 중입니다. 잠시 후 /notice status로 확인하세요.",
                    "Storage is loading. Check /notice status shortly."),
            Map.entry("다음 단계: /notice status 확인 → DB 설정 수정 → /notice reload",
                    "Next: check /notice status, fix the database settings, then run /notice reload"),
            Map.entry("설정 다시 불러오기", "configuration reload"),
            Map.entry("자동 공지 시작", "starting automatic notices"),
            Map.entry("자동 공지 중지", "stopping automatic notices"),
            Map.entry("공지 추가", "adding a notice"),
            Map.entry("공지 수정", "editing a notice"),
            Map.entry("메시지 prefix 변경", "changing a message prefix"),
            Map.entry("공지 삭제", "deleting a notice"),
            Map.entry("공지 전체 삭제", "deleting all notices"),
            Map.entry("공지 마이그레이션", "migrating notices"),
            Map.entry("MariaDB 동기화", "MariaDB synchronization"),
            Map.entry("DB 동기화", "database synchronization"),
            Map.entry("공지 즉시 송출", "immediate notice broadcast"),
            Map.entry("prefix 변경", "prefix change"),
            Map.entry("interval 변경", "interval change"),
            Map.entry("DB sync interval 변경", "database synchronization interval change"),
            Map.entry("shuffle 변경", "shuffle change"),
            Map.entry("console 변경", "console output change"),
            Map.entry("language 변경", "language change"),
            Map.entry("진행 중인 MariaDB 작업이 끝난 뒤 다시 시도하세요.",
                    "Wait for the current MariaDB operation to finish, then try again."),
            Map.entry("진행 중인 DB 작업이 끝난 뒤 다시 시도하세요.",
                    "Wait for the current database operation to finish, then try again."),
            Map.entry("YAML 모드에서는 메시지별 prefix를 지원하지 않습니다.",
                    "Per-notice prefixes are not supported in YAML mode."),
            Map.entry("DB 동기화가 이미 진행 중입니다.", "Database synchronization is already running."),
            Map.entry("설정이 변경되어 DB 동기화 결과를 적용하지 않았습니다.",
                    "The database synchronization result was discarded because the configuration changed."),
            Map.entry("공지 목록이 비어 있습니다.", "The notice list is empty."),
            Map.entry("YAML 저장소가 준비되지 않았습니다.", "The YAML storage is not ready."),
            Map.entry("저장소 설정이 변경되어 결과를 적용하지 않았습니다.",
                    "The result was discarded because the storage configuration changed."),
            Map.entry("공지 수는 음수일 수 없습니다.", "The notice count cannot be negative."),
            Map.entry("메시지 테이블과 설정 테이블은 서로 다른 이름이어야 합니다.",
                    "The message and settings tables must have different names."),
            Map.entry("IPv6 주소는 대괄호로 감싸야 합니다.", "IPv6 addresses must be enclosed in brackets."),
            Map.entry("한국어 (ko)", "Korean (ko)"),
            Map.entry("English (en)", "English (en)"),
            Map.entry("공지 설정을 불러오지 못했습니다.", "Failed to load the Notice configuration."),
            Map.entry("MariaDB 주기 동기화에 실패했습니다.", "Periodic MariaDB synchronization failed."),
            Map.entry("DB 주기 동기화에 실패했습니다.", "Periodic database synchronization failed.")
    );

    private static final List<TranslationRule> ENGLISH_RULES = List.of(
            rule("^권한이 없습니다\\. \\((.+)\\)$", "You do not have permission. ($1)"),
            rule("^알 수 없는 명령입니다: (.+)$", "Unknown command: $1"),
            rule("^MariaDB 작업 (\\d+)개가 끝난 뒤 /notice reload를 다시 실행하세요\\.$",
                    "Wait for $1 MariaDB operation(s) to finish, then run /notice reload again."),
            rule("^DB 작업 (\\d+)개가 끝난 뒤 /notice reload를 다시 실행하세요\\.$",
                    "Wait for $1 database operation(s) to finish, then run /notice reload again."),
            rule("^Notice (.+) 상태$", "Notice $1 status"),
            nested("^자동 송출: (.+)$", "Automatic broadcast: "),
            nested("^저장소: (.+)$", "Storage: "),
            rule("^공지: (\\d+)개 · (\\d+)초마다 · (.+)$", matcher ->
                    "Notices: " + matcher.group(1) + " · every " + matcher.group(2)
                            + " seconds · " + english(matcher.group(3))),
            nested("^콘솔 동시 출력: (.+)$", "Console output: "),
            nested("^DB 연결: (.+)$", "Database connection: "),
            nested("^DB 동기화: (.+)$", "Database synchronization: "),
            rule("^DB 작업: (\\d+)개 처리 중 또는 대기$", "$1 database operation(s) running or queued"),
            rule("^언어: (.+)$", "Language: $1"),
            rule("^사용법: /(.+) list \\[페이지]$", "Usage: /$1 list [page]"),
            rule("^추가: /(.+) add <문구>$", "Add: /$1 add <message>"),
            rule("^페이지 범위: 1 ~ (\\d+)$", "Page range: 1-$1"),
            rule("^공지 목록 (\\d+)/(\\d+) \\(총 (\\d+)개\\)$", "Notice list $1/$2 ($3 total)"),
            rule("^다른 페이지: /(.+) list <1~(\\d+)>$", "Other pages: /$1 list <1-$2>"),
            rule("^사용법: /(.+) add <문구\\.\\.\\.>$", "Usage: /$1 add <message...>"),
            rule("^공지를 추가했습니다\\. \\(총 (\\d+)개\\)$", "Notice added ($1 total)."),
            rule("^사용법: /(.+) set <번호> <문구\\.\\.\\.>$", "Usage: /$1 set <number> <message...>"),
            rule("^(\\d+)번 공지를 수정했습니다\\.$", "Notice $1 was updated."),
            rule("^(\\d+)번 공지를 MariaDB에서 수정하는 중입니다\\.\\.\\.$",
                    "Updating notice $1 in MariaDB..."),
            rule("^(\\d+)번 공지를 DB에서 수정하는 중입니다\\.\\.\\.$",
                    "Updating notice $1 in the database..."),
            rule("^사용법: /(.+) msgprefix <번호> <prefix\\.\\.\\.\\|clear>$",
                    "Usage: /$1 msgprefix <number> <prefix...|clear>"),
            rule("^(\\d+)번 공지의 prefix를 변경했습니다\\.$", "The prefix for notice $1 was changed."),
            rule("^(\\d+)번 공지의 개별 prefix를 MariaDB에 저장하는 중입니다\\.\\.\\.$",
                    "Saving the prefix for notice $1 to MariaDB..."),
            rule("^(\\d+)번 공지의 개별 prefix를 DB에 저장하는 중입니다\\.\\.\\.$",
                    "Saving the prefix for notice $1 to the database..."),
            rule("^사용법: /(.+) remove <번호>$", "Usage: /$1 remove <number>"),
            rule("^(\\d+)번 공지를 삭제했습니다: (.*)$", "Notice $1 was deleted: $2"),
            rule("^(\\d+)번 공지를 MariaDB에서 삭제하는 중입니다\\.\\.\\.$",
                    "Deleting notice $1 from MariaDB..."),
            rule("^(\\d+)번 공지를 DB에서 삭제하는 중입니다\\.\\.\\.$",
                    "Deleting notice $1 from the database..."),
            rule("^사용법: /(.+) clear \\[confirm]$", "Usage: /$1 clear [confirm]"),
            rule("^현재 공지 (\\d+)개를 모두 삭제합니다\\. 이 작업은 되돌릴 수 없습니다\\.$",
                    "All $1 notices will be deleted. This action cannot be undone."),
            rule("^계속하려면 /(.+) clear confirm$", "Continue with /$1 clear confirm"),
            rule("^공지 (\\d+)개를 삭제했습니다\\.$", "Deleted $1 notice(s)."),
            rule("^사용법: /(.+) migrate \\[replace \\[confirm]]$",
                    "Usage: /$1 migrate [replace [confirm]]"),
            rule("^사용법: /(.+) migrate replace \\[confirm]$",
                    "Usage: /$1 migrate replace [confirm]"),
            rule("^현재 MariaDB 공지 (\\d+)개를 config\\.yml의 공지로 교체합니다\\.$",
                    "The $1 current MariaDB notice(s) will be replaced with notices from config.yml."),
            rule("^현재 DB 공지 (\\d+)개를 config\\.yml의 공지로 교체합니다\\.$",
                    "The $1 current database notice(s) will be replaced with notices from config.yml."),
            rule("^계속하려면 /(.+) migrate replace confirm$",
                    "Continue with /$1 migrate replace confirm"),
            rule("^MariaDB 공지를 (\\d+)개로 교체했습니다\\.$",
                    "MariaDB notices were replaced with $1 notice(s)."),
            rule("^DB 공지를 (\\d+)개로 교체했습니다\\.$",
                    "Database notices were replaced with $1 notice(s)."),
            rule("^MariaDB에 공지 (\\d+)개를 추가했습니다\\.$", "Added $1 notice(s) to MariaDB."),
            rule("^DB에 공지 (\\d+)개를 추가했습니다\\.$", "Added $1 notice(s) to the database."),
            rule("^MariaDB 동기화를 완료했습니다\\. \\(총 (\\d+)개\\)$",
                    "MariaDB synchronization completed ($1 total)."),
            rule("^DB 동기화를 완료했습니다\\. \\(총 (\\d+)개\\)$",
                    "Database synchronization completed ($1 total)."),
            rule("^사용법: /(.+) send <문구\\.\\.\\.>$", "Usage: /$1 send <message...>"),
            rule("^현재 prefix: (.*)$", "Current prefix: $1"),
            rule("^사용법: /(.+) prefix <prefix\\.\\.\\.>$", "Usage: /$1 prefix <prefix...>"),
            rule("^현재 interval: (\\d+)초$", "Current interval: $1 seconds"),
            rule("^사용법: /(.+) interval <초>$", "Usage: /$1 interval <seconds>"),
            rule("^interval을 (\\d+)초로 변경했습니다\\.$", "The interval was changed to $1 seconds."),
            rule("^현재 DB sync interval: (\\d+)분$", "Current database synchronization interval: $1 minutes"),
            rule("^사용법: /(.+) syncinterval <분> \\(0=비활성화\\)$",
                    "Usage: /$1 syncinterval <minutes> (0=disabled)"),
            rule("^DB sync interval을 (\\d+)분으로 변경했습니다\\.$",
                    "The database synchronization interval was changed to $1 minutes."),
            rule("^현재 (shuffle|console): (true|false)$", "Current $1: $2"),
            rule("^사용법: /(.+) (shuffle|console) <true\\|false>$", "Usage: /$1 $2 <true|false>"),
            rule("^(shuffle|console)을 (true|false)로 변경했습니다\\.$", "$1 was changed to $2."),
            rule("^(무작위 송출 설정|콘솔 출력 설정)을 MariaDB에 저장하는 중입니다\\.\\.\\.$", matcher ->
                    "Saving " + (matcher.group(1).startsWith("무작위")
                            ? "the random broadcast setting" : "the console output setting") + " to MariaDB..."),
            rule("^(무작위 송출 설정|콘솔 출력 설정)을 DB에 저장하는 중입니다\\.\\.\\.$", matcher ->
                    "Saving " + (matcher.group(1).startsWith("무작위")
                            ? "the random broadcast setting" : "the console output setting") + " to the database..."),
            rule("^상태/실행: /(.+) status \\| start \\| stop \\| reload$",
                    "Status/control: /$1 status | start | stop | reload"),
            rule("^목록: /(.+) list \\[페이지]$", "List: /$1 list [page]"),
            rule("^편집: /(.+) add <문구> \\| set <번호> <문구> \\| remove <번호>$",
                    "Edit: /$1 add <message> | set <number> <message> | remove <number>"),
            rule("^전체 삭제: /(.+) clear \\(확인 후 실행\\)$", "Delete all: /$1 clear (confirmation required)"),
            rule("^즉시 송출: /(.+) send <문구>$", "Broadcast now: /$1 send <message>"),
            rule("^표시: /(.+) prefix <값> \\| msgprefix <번호> <값\\|clear>$",
                    "Display: /$1 prefix <value> | msgprefix <number> <value|clear>"),
            rule("^주기/방식: /(.+) interval <초> \\| shuffle <true\\|false>$",
                    "Timing/mode: /$1 interval <seconds> | shuffle <true|false>"),
            rule("^MariaDB: /(.+) sync \\| syncinterval <분> \\| migrate \\[replace]$",
                    "MariaDB: /$1 sync | syncinterval <minutes> | migrate [replace]"),
            rule("^DB: /(.+) sync \\| syncinterval <분> \\| migrate \\[replace]$",
                    "Database: /$1 sync | syncinterval <minutes> | migrate [replace]"),
            rule("^콘솔 출력: /(.+) console <true\\|false>$", "Console output: /$1 console <true|false>"),
            rule("^언어: /(.+) language <ko\\|en\\|zh-cn\\|ja\\|fr>$",
                    "Language: /$1 language <ko|en|zh-cn|ja|fr>"),
            rule("^language를 (ko|en|zh-cn|ja|fr)로 변경했습니다\\.$", "Language changed to $1."),
            rule("^(YAML|MariaDB|PostgreSQL) · (.+)$", matcher ->
                    matcher.group(1) + " · " + english(matcher.group(2))),
            rule("^(\\d+)분마다$", "every $1 minutes"),
            rule("^(.+)에 실패했습니다\\.$", matcher -> english(matcher.group(1)) + " failed."),
            rule("^(.+)에 실패했습니다\\. 서버 콘솔을 확인하세요\\.$",
                    matcher -> english(matcher.group(1)) + " failed. Check the server console."),
            rule("^공지 문구는 비어 있을 수 없습니다\\.$", "The notice message cannot be blank."),
            rule("^공지 문구는 (\\d+)자를 초과할 수 없습니다\\.$",
                    "The notice message cannot exceed $1 characters."),
            rule("^prefix는 (\\d+)자를 초과할 수 없습니다\\.$", "The prefix cannot exceed $1 characters."),
            rule("^messages는 (\\d+)개를 초과할 수 없습니다\\.$", "messages cannot exceed $1 entries."),
            rule("^(MariaDB|PostgreSQL) 공지는 (\\d+)개를 초과할 수 없습니다\\.$",
                    "$1 notices cannot exceed $2 entries."),
            rule("^(MariaDB|PostgreSQL) 공지 행이 올바르지 않습니다\\. id=(\\d+)$",
                    "$1 notice row is invalid. id=$2"),
            rule("^(MariaDB|PostgreSQL) 설정 행이 올바르지 않습니다\\. id=(\\d+)$",
                    "$1 settings row is invalid. id=$2"),
            rule("^(MariaDB|PostgreSQL) 저장소가 초기화되지 않았습니다\\.$",
                    "$1 storage is not initialized."),
            rule("^(MariaDB|PostgreSQL) JDBC 드라이버를 찾을 수 없습니다\\.$",
                    "$1 JDBC driver was not found."),
            rule("^messages\\[(\\d+)] 값은 문자열이어야 합니다\\.$", "messages[$1] must be a string."),
            rule("^(.+) 값은 문자열이어야 합니다\\.$", "$1 must be a string."),
            rule("^(.+) 값은 정수여야 합니다\\.$", "$1 must be an integer."),
            rule("^(.+) 값은 true 또는 false여야 합니다\\.$", "$1 must be true or false."),
            rule("^(.+) 값은 (\\d+)~(\\d+) 범위여야 합니다\\.$", "$1 must be between $2 and $3."),
            rule("^interval은 1~(\\d+)초여야 합니다\\.$", "interval must be between 1 and $1 seconds."),
            rule("^sync-interval-minutes는 0~(\\d+)분이어야 합니다\\.$",
                    "sync-interval-minutes must be between 0 and $1 minutes."),
            rule("^번호 범위: 1 ~ (\\d+)$", "Number range: 1-$1"),
            rule("^해당 번호의 공지가 없습니다: (\\d+)$", "No notice exists at number $1."),
            rule("^language 값은 (.+) 중 하나여야 합니다\\.$", matcher ->
                    "language must be one of: " + matcher.group(1).replace(" 또는 ", " or ") + "."),
            rule("^storage.mariadb.ssl-mode 값은 disable, trust, verify-ca, verify-full 중 하나여야 합니다\\.$",
                    "storage.mariadb.ssl-mode must be one of: disable, trust, verify-ca, verify-full."),
            rule("^storage.postgresql.ssl-mode 값은 disable, allow, prefer, require, verify-ca, verify-full 중 하나여야 합니다\\.$",
                    "storage.postgresql.ssl-mode must be one of: disable, allow, prefer, require, verify-ca, verify-full."),
            rule("^(.+) 값에는 영문자, 숫자, 밑줄만 사용할 수 있습니다\\.$",
                    "$1 may contain only letters, numbers, and underscores."),
            rule("^(.+) 값은 비어 있을 수 없습니다\\.$", "$1 cannot be blank."),
            rule("^(.+) 값은 (\\d+)자를 초과할 수 없습니다\\.$", "$1 cannot exceed $2 characters."),
            rule("^storage.mariadb.host 값에 허용되지 않는 문자가 있습니다\\.$",
                    "storage.mariadb.host contains unsupported characters."),
            rule("^storage.postgresql.host 값에 허용되지 않는 문자가 있습니다\\.$",
                    "storage.postgresql.host contains unsupported characters."),
            rule("^지원하지 않는 storage\\.method 값입니다: (.+)$", "Unsupported storage.method value: $1"),
            rule("^공지 설정을 불러왔습니다\\. storage=(.+)$", "Notice configuration loaded. storage=$1")
    );

    private final NoticeLanguage language;

    public NoticeLocalizer(NoticeLanguage language) {
        this.language = Objects.requireNonNull(language, "language");
    }

    public NoticeLanguage language() {
        return language;
    }

    public String localize(String message) {
        if (message == null || language == NoticeLanguage.KOREAN) {
            return message;
        }
        String canonicalEnglish = english(message);
        if (language == NoticeLanguage.ENGLISH) {
            return canonicalEnglish;
        }
        return NoticeSecondaryLocalizer.translate(language, canonicalEnglish);
    }

    public String displayName() {
        return switch (language) {
            case KOREAN -> "한국어 (ko)";
            case ENGLISH -> "English (en)";
            case CHINESE_SIMPLIFIED -> "简体中文 (zh-cn)";
            case JAPANESE -> "日本語 (ja)";
            case FRENCH -> "Français (fr)";
        };
    }

    private static String english(String message) {
        String exact = ENGLISH_EXACT.get(message);
        if (exact != null) {
            return exact;
        }
        for (TranslationRule rule : ENGLISH_RULES) {
            Matcher matcher = rule.pattern().matcher(message);
            if (matcher.matches()) {
                return rule.translation().apply(matcher);
            }
        }
        return containsHangul(message) ? ENGLISH_FALLBACK : message;
    }

    private static boolean containsHangul(String value) {
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character >= '\uac00' && character <= '\ud7a3') {
                return true;
            }
        }
        return false;
    }

    private static TranslationRule nested(String regex, String prefix) {
        return rule(regex, matcher -> prefix + english(matcher.group(1)));
    }

    private static TranslationRule rule(String regex, String replacement) {
        return rule(regex, matcher -> matcher.replaceFirst(replacement));
    }

    private static TranslationRule rule(String regex, Function<Matcher, String> translation) {
        return new TranslationRule(Pattern.compile(regex), translation);
    }

    private record TranslationRule(Pattern pattern, Function<Matcher, String> translation) {
    }
}
