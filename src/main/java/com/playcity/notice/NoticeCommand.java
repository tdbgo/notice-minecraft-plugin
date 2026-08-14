package com.playcity.notice;

import com.playcity.notice.storage.StorageMethod;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.logging.Level;

public final class NoticeCommand implements CommandExecutor, TabCompleter {
    private static final int LIST_PAGE_SIZE = 10;

    private static final List<String> SUBCOMMANDS = List.of(
            "help",
            "reload",
            "start",
            "stop",
            "status",
            "list",
            "add",
            "set",
            "msgprefix",
            "remove",
            "clear",
            "migrate",
            "sync",
            "send",
            "prefix",
            "interval",
            "syncinterval",
            "shuffle",
            "console",
            "language"
    );

    private final NoticePlugin plugin;

    public NoticeCommand(NoticePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender, label);
            return true;
        }
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission(plugin.adminPermission())) {
            send(sender, "권한이 없습니다. (" + plugin.adminPermission() + ")");
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "reload" -> reload(sender);
            case "start" -> setEnabled(sender, true);
            case "stop" -> setEnabled(sender, false);
            case "status" -> sendStatus(sender);
            case "list" -> listMessages(sender, label, args);
            case "add" -> addMessage(sender, label, args);
            case "set" -> setMessage(sender, label, args);
            case "msgprefix" -> setMessagePrefix(sender, label, args);
            case "remove" -> removeMessage(sender, label, args);
            case "clear" -> clearMessages(sender, label, args);
            case "migrate" -> migrate(sender, label, args);
            case "sync" -> sync(sender);
            case "send" -> sendImmediately(sender, label, args);
            case "prefix" -> updatePrefix(sender, label, args);
            case "interval" -> updateInterval(sender, label, args);
            case "syncinterval" -> updateSyncInterval(sender, label, args);
            case "shuffle" -> updateBoolean(sender, label, args, true);
            case "console" -> updateBoolean(sender, label, args, false);
            case "language" -> updateLanguage(sender, label, args);
            default -> {
                send(sender, "알 수 없는 명령입니다: " + args[0]);
                sendHelp(sender, label);
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission(plugin.adminPermission())) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return filterPrefix(SUBCOMMANDS, args[0]);
        }
        String subcommand = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && (subcommand.equals("shuffle") || subcommand.equals("console"))) {
            return filterPrefix(List.of("true", "false"), args[1]);
        }
        if (args.length == 2 && subcommand.equals("language")) {
            return filterPrefix(NoticeLanguage.supportedIds(), args[1]);
        }
        if (args.length == 2 && subcommand.equals("list")) {
            return filterPrefix(pageCandidates(), args[1]);
        }
        if (args.length == 2 && subcommand.equals("clear")) {
            return filterPrefix(List.of("confirm"), args[1]);
        }
        if (args.length == 2 && subcommand.equals("migrate")) {
            return filterPrefix(List.of("replace"), args[1]);
        }
        if (args.length == 3
                && subcommand.equals("migrate")
                && args[1].equalsIgnoreCase("replace")) {
            return filterPrefix(List.of("confirm"), args[2]);
        }
        if (args.length == 2 && subcommand.equals("msgprefix")) {
            return filterPrefix(indexCandidates(), args[1]);
        }
        if (args.length == 2 && (subcommand.equals("set") || subcommand.equals("remove"))) {
            return filterPrefix(indexCandidates(), args[1]);
        }
        return Collections.emptyList();
    }

    private void reload(CommandSender sender) {
        if (plugin.pendingDatabaseOperations() > 0) {
            send(sender,
                    "DB 작업 " + plugin.pendingDatabaseOperations()
                            + "개가 끝난 뒤 /notice reload를 다시 실행하세요."
            );
            return;
        }
        send(sender, "설정과 저장소를 다시 불러오는 중입니다...");
        plugin.reloadNoticeConfig(
                () -> send(sender, "설정을 다시 불러왔습니다."),
                error -> handleFailure(sender, "설정 다시 불러오기", error)
        );
    }

    private void setEnabled(CommandSender sender, boolean value) {
        plugin.setBroadcastEnabled(
                value,
                () -> send(sender, value ? "자동 공지를 시작했습니다." : "자동 공지를 중지했습니다."),
                error -> handleFailure(sender, value ? "자동 공지 시작" : "자동 공지 중지", error)
        );
    }

    private void sendStatus(CommandSender sender) {
        send(sender, "Notice " + plugin.pluginVersion() + " 상태");
        send(sender, "자동 송출: " + broadcastStateDescription());
        send(sender, "저장소: " + storageDescription());
        send(sender,
                "공지: " + plugin.messages().size() + "개 · "
                        + plugin.intervalSeconds() + "초마다 · "
                        + (plugin.isShuffleEnabled() ? "무작위" : "순차")
        );
        send(sender, "콘솔 동시 출력: " + enabledDescription(plugin.isConsoleOutputEnabled()));
        send(sender, "언어: " + plugin.languageDisplayName());

        if (plugin.storageMethod().isDatabase()) {
            send(sender, "DB 연결: " + (plugin.isDatabaseStoreReady() ? "준비됨" : "준비되지 않음"));
            send(sender, "DB 동기화: " + databaseSyncDescription());
            if (plugin.pendingDatabaseOperations() > 0) {
                send(sender, "DB 작업: " + plugin.pendingDatabaseOperations() + "개 처리 중 또는 대기");
            }
        }

        if (plugin.storageState().equals("error")) {
            send(sender, "복구: 서버 콘솔에서 원인을 확인하고 config.yml을 수정한 뒤 /notice reload");
        } else if (plugin.storageState().equals("loading")) {
            send(sender, "안내: 저장소를 불러오는 중입니다. 완료 후 다시 확인하세요.");
        }
        if (!plugin.isEnabledInConfig()) {
            send(sender, "시작: /notice start");
        } else if (plugin.messages().isEmpty()) {
            send(sender, "첫 공지 추가: /notice add <문구>");
        }
    }

    private void listMessages(CommandSender sender, String label, String[] args) {
        if (args.length > 2) {
            send(sender, "사용법: /" + label + " list [페이지]");
            return;
        }
        List<NoticeEntry> messages = plugin.messages();
        if (messages.isEmpty()) {
            send(sender, "등록된 공지가 없습니다.");
            send(sender, "추가: /" + label + " add <문구>");
            return;
        }

        int requestedPage = 1;
        if (args.length == 2) {
            Integer parsed = parsePositiveInt(args[1]);
            if (parsed == null) {
                send(sender, "페이지는 1 이상의 정수여야 합니다.");
                return;
            }
            requestedPage = parsed;
        }

        PageSlice page;
        try {
            page = pageSlice(messages.size(), requestedPage);
        } catch (IllegalArgumentException exception) {
            send(sender, exception.getMessage());
            return;
        }

        send(sender,
                "공지 목록 " + page.page() + "/" + page.totalPages()
                        + " (총 " + messages.size() + "개)"
        );
        for (int index = page.fromIndex(); index < page.toIndex(); index++) {
            NoticeEntry entry = messages.get(index);
            String line = (index + 1) + ") "
                    + plugin.noticeText(entry.message(), entry.prefixOverride());
            sendRendered(sender, line);
        }
        if (page.totalPages() > 1) {
            send(sender,
                    "다른 페이지: /" + label + " list <1~" + page.totalPages() + ">"
            );
        }
    }

    private void addMessage(CommandSender sender, String label, String[] args) {
        String message = joinArgs(args, 1);
        if (message.isBlank()) {
            send(sender, "사용법: /" + label + " add <문구...>");
            return;
        }
        announceDatabaseWork(sender, "공지를 DB에 추가하는 중입니다...");
        plugin.addNoticeMessage(
                message,
                count -> send(sender, "공지를 추가했습니다. (총 " + count + "개)"),
                error -> handleFailure(sender, "공지 추가", error)
        );
    }

    private void setMessage(CommandSender sender, String label, String[] args) {
        if (args.length < 3) {
            send(sender, "사용법: /" + label + " set <번호> <문구...>");
            return;
        }
        Integer index = parsePositiveInt(args[1]);
        if (index == null) {
            send(sender, "번호는 1 이상의 정수여야 합니다.");
            return;
        }
        String message = joinArgs(args, 2);
        announceDatabaseWork(sender, index + "번 공지를 DB에서 수정하는 중입니다...");
        plugin.setNoticeMessage(
                index,
                message,
                () -> send(sender, index + "번 공지를 수정했습니다."),
                error -> handleFailure(sender, "공지 수정", error)
        );
    }

    private void setMessagePrefix(CommandSender sender, String label, String[] args) {
        if (args.length < 3) {
            send(sender, "사용법: /" + label + " msgprefix <번호> <prefix...|clear>");
            return;
        }
        Integer index = parsePositiveInt(args[1]);
        if (index == null) {
            send(sender, "번호는 1 이상의 정수여야 합니다.");
            return;
        }
        String prefix = joinArgs(args, 2);
        if (prefix.isBlank()) {
            send(sender, "prefix를 입력하세요. 삭제하려면 clear를 사용하세요.");
            return;
        }
        String value = prefix.equalsIgnoreCase("clear") ? null : prefix;
        announceDatabaseWork(sender, index + "번 공지의 개별 prefix를 DB에 저장하는 중입니다...");
        plugin.setNoticeMessagePrefix(
                index,
                value,
                () -> send(sender, index + "번 공지의 prefix를 변경했습니다."),
                error -> handleFailure(sender, "메시지 prefix 변경", error)
        );
    }

    private void removeMessage(CommandSender sender, String label, String[] args) {
        if (args.length != 2) {
            send(sender, "사용법: /" + label + " remove <번호>");
            return;
        }
        Integer index = parsePositiveInt(args[1]);
        if (index == null) {
            send(sender, "번호는 1 이상의 정수여야 합니다.");
            return;
        }
        announceDatabaseWork(sender, index + "번 공지를 DB에서 삭제하는 중입니다...");
        plugin.removeNoticeMessage(
                index,
                removed -> send(sender, index + "번 공지를 삭제했습니다: " + removed),
                error -> handleFailure(sender, "공지 삭제", error)
        );
    }

    private void clearMessages(CommandSender sender, String label, String[] args) {
        ConfirmationState confirmation = confirmationState(args, 1);
        if (confirmation == ConfirmationState.INVALID) {
            send(sender, "사용법: /" + label + " clear [confirm]");
            return;
        }
        if (plugin.messages().isEmpty()) {
            send(sender, "삭제할 공지가 없습니다.");
            return;
        }
        if (confirmation == ConfirmationState.PREVIEW) {
            send(sender,
                    "현재 공지 " + plugin.messages().size()
                            + "개를 모두 삭제합니다. 이 작업은 되돌릴 수 없습니다."
            );
            send(sender, "계속하려면 /" + label + " clear confirm");
            return;
        }

        announceDatabaseWork(sender, "DB에서 모든 공지를 삭제하는 중입니다...");
        plugin.clearNoticeMessages(
                removed -> send(sender, "공지 " + removed + "개를 삭제했습니다."),
                error -> handleFailure(sender, "공지 전체 삭제", error)
        );
    }

    private void migrate(CommandSender sender, String label, String[] args) {
        if (!plugin.storageMethod().isDatabase()) {
            send(sender, "DB 저장 방식을 사용할 때만 사용할 수 있습니다.");
            return;
        }
        if (!plugin.isDatabaseStoreReady()) {
            send(sender, "DB 저장소가 준비되지 않았습니다.");
            sendStorageRecoveryHint(sender);
            return;
        }

        boolean replace = args.length >= 2 && args[1].equalsIgnoreCase("replace");
        if (args.length == 1) {
            performMigration(sender, false);
            return;
        }
        if (!replace) {
            send(sender, "사용법: /" + label + " migrate [replace [confirm]]");
            return;
        }

        ConfirmationState confirmation = confirmationState(args, 2);
        if (confirmation == ConfirmationState.INVALID) {
            send(sender, "사용법: /" + label + " migrate replace [confirm]");
            return;
        }
        if (confirmation == ConfirmationState.PREVIEW) {
            send(sender,
                    "현재 DB 공지 " + plugin.messages().size()
                            + "개를 config.yml의 공지로 교체합니다."
            );
            send(sender, "config.yml의 공지가 비어 있으면 DB를 변경하지 않습니다.");
            send(sender, "계속하려면 /" + label + " migrate replace confirm");
            return;
        }
        performMigration(sender, true);
    }

    private void performMigration(CommandSender sender, boolean replace) {
        announceDatabaseWork(
                sender,
                replace
                        ? "config.yml 공지로 DB 내용을 교체하는 중입니다..."
                        : "config.yml 공지를 DB에 추가하는 중입니다..."
        );
        plugin.migrateConfigMessagesToDatabase(
                replace,
                migrated -> {
                    if (migrated == 0) {
                        send(sender, "config.yml에 마이그레이션할 공지가 없습니다.");
                    } else if (replace) {
                        send(sender, "DB 공지를 " + migrated + "개로 교체했습니다.");
                    } else {
                        send(sender, "DB에 공지 " + migrated + "개를 추가했습니다.");
                    }
                },
                error -> handleFailure(sender, "공지 마이그레이션", error)
        );
    }

    private void sync(CommandSender sender) {
        if (!plugin.storageMethod().isDatabase()) {
            send(sender, "DB 저장 방식을 사용할 때만 사용할 수 있습니다.");
            return;
        }
        if (!plugin.isDatabaseStoreReady()) {
            send(sender, "DB 저장소가 준비되지 않았습니다.");
            sendStorageRecoveryHint(sender);
            return;
        }
        if (plugin.isDatabaseSyncInProgress()) {
            send(sender, "DB 동기화가 이미 진행 중입니다. /notice status로 확인하세요.");
            return;
        }
        send(sender, "DB 동기화를 시작합니다...");
        plugin.syncMessagesFromDatabaseAsync(
                () -> send(sender, "DB 동기화를 완료했습니다. (총 " + plugin.messages().size() + "개)"),
                error -> handleFailure(sender, "DB 동기화", error)
        );
    }

    private void sendImmediately(CommandSender sender, String label, String[] args) {
        String message = joinArgs(args, 1);
        if (message.isBlank()) {
            send(sender, "사용법: /" + label + " send <문구...>");
            return;
        }
        try {
            plugin.broadcastNoticeMessage(message);
            send(sender, "공지를 즉시 송출했습니다.");
        } catch (RuntimeException error) {
            handleFailure(sender, "공지 즉시 송출", error);
        }
    }

    private void updatePrefix(CommandSender sender, String label, String[] args) {
        String prefix = joinArgs(args, 1);
        if (prefix.isBlank()) {
            send(sender, "현재 prefix: " + plugin.prefixRaw());
            send(sender, "사용법: /" + label + " prefix <prefix...>");
            return;
        }
        announceDatabaseWork(sender, "공통 prefix를 DB에 저장하는 중입니다...");
        plugin.updatePrefix(
                prefix,
                () -> send(sender, "prefix를 변경했습니다."),
                error -> handleFailure(sender, "prefix 변경", error)
        );
    }

    private void updateInterval(CommandSender sender, String label, String[] args) {
        if (args.length != 2) {
            send(sender, "현재 interval: " + plugin.intervalSeconds() + "초");
            send(sender, "사용법: /" + label + " interval <초>");
            return;
        }
        Integer seconds = parsePositiveInt(args[1]);
        if (seconds == null) {
            send(sender, "초는 1 이상의 정수여야 합니다.");
            return;
        }
        announceDatabaseWork(sender, "송출 주기를 DB에 저장하는 중입니다...");
        plugin.updateIntervalSeconds(
                seconds,
                () -> send(sender, "interval을 " + seconds + "초로 변경했습니다."),
                error -> handleFailure(sender, "interval 변경", error)
        );
    }

    private void updateSyncInterval(CommandSender sender, String label, String[] args) {
        if (args.length != 2) {
            send(sender, "현재 DB sync interval: " + plugin.databaseSyncIntervalMinutes() + "분");
            send(sender, "사용법: /" + label + " syncinterval <분> (0=비활성화)");
            return;
        }
        Integer minutes = parseNonNegativeInt(args[1]);
        if (minutes == null) {
            send(sender, "분은 0 이상의 정수여야 합니다.");
            return;
        }
        announceDatabaseWork(sender, "DB 동기화 주기를 DB에 저장하는 중입니다...");
        plugin.updateSyncIntervalMinutes(
                minutes,
                () -> send(sender, "DB sync interval을 " + minutes + "분으로 변경했습니다."),
                error -> handleFailure(sender, "DB sync interval 변경", error)
        );
    }

    private void updateBoolean(
            CommandSender sender,
            String label,
            String[] args,
            boolean shuffleSetting
    ) {
        String setting = shuffleSetting ? "shuffle" : "console";
        boolean current = shuffleSetting ? plugin.isShuffleEnabled() : plugin.isConsoleOutputEnabled();
        if (args.length != 2) {
            send(sender, "현재 " + setting + ": " + current);
            send(sender, "사용법: /" + label + " " + setting + " <true|false>");
            return;
        }
        Boolean value = parseBoolean(args[1]);
        if (value == null) {
            send(sender, "true 또는 false를 입력하세요.");
            return;
        }
        Runnable onSuccess = () -> send(sender, setting + "을 " + value + "로 변경했습니다.");
        announceDatabaseWork(
                sender,
                (shuffleSetting ? "무작위 송출 설정" : "콘솔 출력 설정")
                        + "을 DB에 저장하는 중입니다..."
        );
        if (shuffleSetting) {
            plugin.updateShuffle(value, onSuccess, error -> handleFailure(sender, "shuffle 변경", error));
        } else {
            plugin.updateConsole(value, onSuccess, error -> handleFailure(sender, "console 변경", error));
        }
    }

    private void updateLanguage(CommandSender sender, String label, String[] args) {
        if (args.length != 2) {
            send(sender, "언어: " + plugin.languageDisplayName());
            send(sender, "사용법: /" + label + " language <ko|en|zh-cn|ja|fr>");
            return;
        }
        plugin.updateLanguage(
                args[1],
                () -> send(sender, "language를 " + plugin.languageId() + "로 변경했습니다."),
                error -> handleFailure(sender, "language 변경", error)
        );
    }

    private void handleFailure(CommandSender sender, String action, Throwable error) {
        if (error instanceof IllegalArgumentException
                || error instanceof IllegalStateException
                || error instanceof CancellationException) {
            String message = error.getMessage();
            send(sender, message == null || message.isBlank() ? action + "에 실패했습니다." : message);
            sendStorageRecoveryHint(sender);
            return;
        }
        plugin.getLogger().log(Level.SEVERE, action + "에 실패했습니다.", error);
        send(sender, action + "에 실패했습니다. 서버 콘솔을 확인하세요.");
        sendStorageRecoveryHint(sender);
    }

    private List<String> indexCandidates() {
        int size = plugin.messages().size();
        if (size == 0 || size > 100) {
            return List.of();
        }
        List<String> candidates = new ArrayList<>(size);
        for (int index = 1; index <= size; index++) {
            candidates.add(Integer.toString(index));
        }
        return candidates;
    }

    private List<String> pageCandidates() {
        int pages = pageSlice(plugin.messages().size(), 1).totalPages();
        if (pages > 100) {
            return List.of();
        }
        List<String> candidates = new ArrayList<>(pages);
        for (int page = 1; page <= pages; page++) {
            candidates.add(Integer.toString(page));
        }
        return candidates;
    }

    private void sendHelp(CommandSender sender, String label) {
        send(sender, "Notice 관리자 도움말");
        send(sender, "상태/실행: /" + label + " status | start | stop | reload");
        send(sender, "목록: /" + label + " list [페이지]");
        send(sender, "편집: /" + label + " add <문구> | set <번호> <문구> | remove <번호>");
        send(sender, "전체 삭제: /" + label + " clear (확인 후 실행)");
        send(sender, "즉시 송출: /" + label + " send <문구>");
        send(sender, "표시: /" + label + " prefix <값> | msgprefix <번호> <값|clear>");
        send(sender, "주기/방식: /" + label + " interval <초> | shuffle <true|false>");
        send(sender, "DB: /" + label + " sync | syncinterval <분> | migrate [replace]");
        send(sender, "콘솔 출력: /" + label + " console <true|false>");
        send(sender, "언어: /" + label + " language <ko|en|zh-cn|ja|fr>");
    }

    private String broadcastStateDescription() {
        if (plugin.storageState().equals("loading")) {
            return "대기 중 (저장소 불러오는 중)";
        }
        if (!plugin.isEnabledInConfig()) {
            return "꺼짐";
        }
        if (plugin.messages().isEmpty()) {
            return "대기 중 (등록된 공지 없음)";
        }
        if (plugin.isBroadcastTaskRunning()) {
            return "실행 중";
        }
        return "대기 중 (접속자가 생기면 시작)";
    }

    private String storageDescription() {
        String method = plugin.storageMethod().displayName();
        String state = switch (plugin.storageState()) {
            case "ready" -> "정상";
            case "loading" -> "불러오는 중";
            case "error" -> "오류";
            case "closed" -> "종료됨";
            default -> plugin.storageState();
        };
        return method + " · " + state;
    }

    private String databaseSyncDescription() {
        if (!plugin.isDatabaseStoreReady()) {
            return plugin.storageState().equals("loading")
                    ? "대기 중 (저장소 불러오는 중)"
                    : "중지됨 (DB 연결 확인 필요)";
        }
        if (plugin.isDatabaseSyncInProgress()) {
            return "지금 동기화 중";
        }
        int minutes = plugin.databaseSyncIntervalMinutes();
        return minutes == 0 ? "자동 동기화 꺼짐" : minutes + "분마다";
    }

    private void announceDatabaseWork(CommandSender sender, String message) {
        if (plugin.storageMethod().isDatabase() && plugin.isDatabaseStoreReady()) {
            send(sender, message);
        }
    }

    private void sendStorageRecoveryHint(CommandSender sender) {
        if (!plugin.storageMethod().isDatabase() || plugin.isDatabaseStoreReady()) {
            return;
        }
        if (plugin.storageState().equals("loading")) {
            send(sender, "저장소를 불러오는 중입니다. 잠시 후 /notice status로 확인하세요.");
            return;
        }
        send(sender, "다음 단계: /notice status 확인 → DB 설정 수정 → /notice reload");
    }

    private void send(CommandSender sender, String message) {
        plugin.sendMessage(sender, plugin.localize(message));
    }

    private void sendRendered(CommandSender sender, String message) {
        plugin.sendMessage(sender, message);
    }

    private static String enabledDescription(boolean value) {
        return value ? "켜짐" : "꺼짐";
    }

    static PageSlice pageSlice(int itemCount, int requestedPage) {
        if (itemCount < 0) {
            throw new IllegalArgumentException("공지 수는 음수일 수 없습니다.");
        }
        int totalPages = Math.max(1, (itemCount + LIST_PAGE_SIZE - 1) / LIST_PAGE_SIZE);
        if (requestedPage < 1 || requestedPage > totalPages) {
            throw new IllegalArgumentException("페이지 범위: 1 ~ " + totalPages);
        }
        int fromIndex = (requestedPage - 1) * LIST_PAGE_SIZE;
        int toIndex = Math.min(itemCount, fromIndex + LIST_PAGE_SIZE);
        return new PageSlice(requestedPage, totalPages, fromIndex, toIndex);
    }

    static ConfirmationState confirmationState(String[] args, int actionLength) {
        if (args.length == actionLength) {
            return ConfirmationState.PREVIEW;
        }
        if (args.length == actionLength + 1 && args[actionLength].equalsIgnoreCase("confirm")) {
            return ConfirmationState.CONFIRMED;
        }
        return ConfirmationState.INVALID;
    }

    private static String joinArgs(String[] args, int startIndex) {
        if (args.length <= startIndex) {
            return "";
        }
        return String.join(" ", Arrays.copyOfRange(args, startIndex, args.length));
    }

    private static Integer parsePositiveInt(String raw) {
        try {
            int value = Integer.parseInt(raw);
            return value >= 1 ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Integer parseNonNegativeInt(String raw) {
        try {
            int value = Integer.parseInt(raw);
            return value >= 0 ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Boolean parseBoolean(String raw) {
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "true", "t", "yes", "y", "on", "1" -> true;
            case "false", "f", "no", "n", "off", "0" -> false;
            default -> null;
        };
    }

    private static List<String> filterPrefix(List<String> candidates, String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return candidates;
        }
        String normalized = prefix.toLowerCase(Locale.ROOT);
        return candidates.stream()
                .filter(candidate -> candidate.toLowerCase(Locale.ROOT).startsWith(normalized))
                .toList();
    }

    record PageSlice(int page, int totalPages, int fromIndex, int toIndex) {
    }

    enum ConfirmationState {
        PREVIEW,
        CONFIRMED,
        INVALID
    }
}
