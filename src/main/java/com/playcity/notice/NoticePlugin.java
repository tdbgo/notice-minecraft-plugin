package com.playcity.notice;

import com.playcity.notice.storage.DatabaseSettings;
import com.playcity.notice.storage.DatabaseStorageController;
import com.playcity.notice.storage.DatabaseStore;
import com.playcity.notice.storage.StorageMethod;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.logging.Level;

public final class NoticePlugin extends JavaPlugin {
    private static final String PERMISSION_ADMIN = "notice.admin";
    // Official Bukkit project: https://bstats.org/plugin/bukkit/playcity-notice/35852
    private static final int BSTATS_PLUGIN_ID = 35852;
    private Metrics metrics;

    private volatile DatabaseStorageController storageController;
    private volatile NoticeScheduler scheduler;
    private volatile NoticeScheduler.Task broadcastTask;
    private volatile NoticeScheduler.Task databaseSyncTask;
    private int nextIndex;
    private long configurationGeneration;
    private long databaseSyncGeneration;
    private boolean databaseSyncInProgress;
    private int pendingDatabaseOperations;
    private boolean hasLoadedState;
    private volatile NoticeLanguage language = NoticeLanguage.KOREAN;
    private volatile NoticeLocalizer localizer = new NoticeLocalizer(NoticeLanguage.KOREAN);

    private volatile boolean enabled;
    private volatile boolean shuffle;
    private volatile boolean consoleOutput;
    private volatile int intervalSeconds = 30;
    private volatile int databaseSyncIntervalMinutes = 10;
    private volatile String prefixRaw = "";
    private volatile List<NoticeEntry> messages = List.of();
    private volatile NoticeSettings currentSettings = new NoticeSettings("", 30, false, false, 10);

    private volatile StorageMethod storageMethod = StorageMethod.YAML;
    private volatile StorageState storageState = StorageState.LOADING;
    private volatile DatabaseSettings databaseSettings;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        scheduler = new NoticeScheduler(this);
        storageController = new DatabaseStorageController(getLogger());

        NoticeCommand commandHandler = new NoticeCommand(this);
        PluginCommand command = Objects.requireNonNull(
                getCommand("notice"),
                "command 'notice' not registered in plugin.yml"
        );
        command.setExecutor((sender, bukkitCommand, label, arguments) -> {
            if (!scheduler.isFolia() || sender instanceof ConsoleCommandSender) {
                return commandHandler.onCommand(sender, bukkitCommand, label, arguments);
            }
            String[] copiedArguments = arguments.clone();
            scheduler.executeGlobal(() -> commandHandler.onCommand(
                    sender,
                    bukkitCommand,
                    label,
                    copiedArguments
            ));
            return true;
        });
        command.setTabCompleter(commandHandler);
        Bukkit.getPluginManager().registerEvents(new NoticePlayerListener(this), this);

        try {
            metrics = startMetrics(this, BSTATS_PLUGIN_ID);
        } catch (RuntimeException exception) {
            getLogger().log(Level.WARNING, "Could not initialize bStats for Notice.", exception);
        }

        reloadNoticeConfig(
                () -> getLogger().info(localize("공지 설정을 불러왔습니다. storage=" + storageMethod.id())),
                exception -> getLogger().log(Level.SEVERE, localize("공지 설정을 불러오지 못했습니다."), exception)
        );
    }

    @Override
    public void onDisable() {
        if (metrics != null) {
            metrics.shutdown();
            metrics = null;
        }
        storageState = StorageState.CLOSED;
        configurationGeneration++;
        invalidateDatabaseSync();
        stopBroadcastTask();
        stopDatabaseSyncTask();
        if (storageController != null) {
            storageController.close();
            storageController = null;
        }
        scheduler = null;
    }

    public String adminPermission() {
        return PERMISSION_ADMIN;
    }

    static Metrics startMetrics(Plugin plugin, int pluginId) {
        return pluginId > 0 ? new Metrics(plugin, pluginId) : null;
    }

    public String pluginVersion() {
        return getDescription().getVersion();
    }

    public String languageId() {
        return language.id();
    }

    public String languageDisplayName() {
        return localizer.displayName();
    }

    public String localize(String message) {
        return localizer.localize(message);
    }

    public void sendMessage(CommandSender sender, String message) {
        if (sender instanceof Player player && scheduler != null) {
            scheduler.executeEntity(player, () -> player.sendMessage(message));
            return;
        }
        sender.sendMessage(message);
    }

    public void executeGlobal(Runnable action) {
        if (scheduler != null && isEnabled()) {
            scheduler.executeGlobal(action);
        }
    }

    public void executeGlobalLater(Runnable action, long delayTicks) {
        if (scheduler != null && isEnabled()) {
            scheduler.runGlobalLater(action, delayTicks);
        }
    }

    public StorageMethod storageMethod() {
        return storageMethod;
    }

    public String storageState() {
        return storageState.id;
    }

    public boolean isDatabaseStoreReady() {
        return storageMethod.isDatabase()
                && storageState == StorageState.READY
                && storageController != null
                && storageController.isReadyFor(databaseSettings);
    }

    public int databaseSyncIntervalMinutes() {
        return databaseSyncIntervalMinutes;
    }

    public boolean isEnabledInConfig() {
        return enabled;
    }

    public boolean isShuffleEnabled() {
        return shuffle;
    }

    public boolean isConsoleOutputEnabled() {
        return consoleOutput;
    }

    public int intervalSeconds() {
        return intervalSeconds;
    }

    public String prefixRaw() {
        return prefixRaw;
    }

    public List<NoticeEntry> messages() {
        return messages;
    }

    public boolean isBroadcastTaskRunning() {
        return broadcastTask != null;
    }

    boolean isDatabaseSyncInProgress() {
        return databaseSyncInProgress;
    }

    int pendingDatabaseOperations() {
        return pendingDatabaseOperations;
    }

    public void reloadNoticeConfig(Runnable onSuccess, Consumer<Throwable> onFailure) {
        if (pendingDatabaseOperations > 0) {
            notifyFailure(onFailure, new IllegalStateException("진행 중인 DB 작업이 끝난 뒤 다시 시도하세요."));
            return;
        }
        NoticeConfiguration requested;
        try {
            requested = loadConfigurationFromDisk();
            reloadConfig();
        } catch (Exception exception) {
            if (!hasLoadedState) {
                storageState = StorageState.ERROR;
            }
            notifyFailure(onFailure, exception);
            return;
        }

        long requestGeneration = ++configurationGeneration;
        invalidateDatabaseSync();
        stopDatabaseSyncTask();
        stopBroadcastTask();
        storageMethod = requested.storageMethod();
        storageState = StorageState.LOADING;
        databaseSettings = requested.databaseSettings();

        if (requested.storageMethod() == StorageMethod.YAML) {
            storageController.deactivate();
            applyLoadedConfiguration(requested, requested.settings(), requested.yamlMessages());
            storageState = StorageState.READY;
            hasLoadedState = true;
            startIfNeeded();
            notifySuccess(onSuccess);
            return;
        }

        CompletableFuture<DatabaseStore.StoredNoticeState> future = storageController.configure(
                requested.databaseSettings(),
                requested.settings()
        );
        completeOnMain(
                future,
                loaded -> {
                    if (requestGeneration != configurationGeneration) {
                        return;
                    }
                    applyLoadedConfiguration(requested, loaded.settings(), loaded.messages());
                    storageState = StorageState.READY;
                    hasLoadedState = true;
                    startDatabaseSyncTaskIfNeeded();
                    startIfNeeded();
                    notifySuccess(onSuccess);
                },
                exception -> {
                    if (requestGeneration != configurationGeneration) {
                        return;
                    }
                    storageState = StorageState.ERROR;
                    if (hasLoadedState) {
                        startIfNeeded();
                    }
                    notifyFailure(onFailure, exception);
                }
        );
    }

    public void setBroadcastEnabled(boolean value, Runnable onSuccess, Consumer<Throwable> onFailure) {
        Object previous = getConfig().get("enabled");
        getConfig().set("enabled", value);
        try {
            saveConfigurationFile();
            enabled = value;
            stopBroadcastTask();
            startIfNeeded();
            notifySuccess(onSuccess);
        } catch (Exception exception) {
            getConfig().set("enabled", previous);
            notifyFailure(onFailure, exception);
        }
    }

    public void updateLanguage(String requestedLanguage, Runnable onSuccess, Consumer<Throwable> onFailure) {
        NoticeLanguage requested;
        try {
            requested = NoticeLanguage.parse(requestedLanguage);
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }

        Object previous = getConfig().get("language");
        getConfig().set("language", requested.id());
        try {
            saveConfigurationFile();
            language = requested;
            localizer = new NoticeLocalizer(requested);
            notifySuccess(onSuccess);
        } catch (Exception exception) {
            getConfig().set("language", previous);
            notifyFailure(onFailure, exception);
        }
    }

    public void addNoticeMessage(
            String message,
            Consumer<Integer> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        try {
            NoticeEntry.requireValidMessage(message);
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }
        if (storageMethod == StorageMethod.YAML) {
            List<NoticeEntry> updated = new ArrayList<>(messages);
            updated.add(new NoticeEntry(message, null));
            persistYamlMessages(updated, () -> onSuccess.accept(updated.size()), onFailure);
            return;
        }
        executeDatabase(
                store -> store.addMessage(message, null),
                updated -> {
                    applyLoadedMessages(updated);
                    onSuccess.accept(updated.size());
                },
                onFailure
        );
    }

    public void setNoticeMessage(
            int index1Based,
            String message,
            Runnable onSuccess,
            Consumer<Throwable> onFailure
    ) {
        try {
            NoticeEntry.requireValidMessage(message);
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }
        if (storageMethod == StorageMethod.YAML) {
            try {
                requireIndex(index1Based, messages.size());
                List<NoticeEntry> updated = new ArrayList<>(messages);
                updated.set(index1Based - 1, new NoticeEntry(message, null));
                persistYamlMessages(updated, onSuccess, onFailure);
            } catch (RuntimeException exception) {
                notifyFailure(onFailure, exception);
            }
            return;
        }
        executeDatabase(
                store -> store.setMessage(index1Based, message),
                updated -> {
                    applyLoadedMessages(updated);
                    onSuccess.run();
                },
                onFailure
        );
    }

    public void setNoticeMessagePrefix(
            int index1Based,
            String prefixOverride,
            Runnable onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (storageMethod == StorageMethod.YAML) {
            notifyFailure(onFailure, new IllegalStateException("YAML 모드에서는 메시지별 prefix를 지원하지 않습니다."));
            return;
        }
        executeDatabase(
                store -> store.setMessagePrefix(index1Based, prefixOverride),
                updated -> {
                    applyLoadedMessages(updated);
                    onSuccess.run();
                },
                onFailure
        );
    }

    public void removeNoticeMessage(
            int index1Based,
            Consumer<String> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (storageMethod == StorageMethod.YAML) {
            try {
                requireIndex(index1Based, messages.size());
                List<NoticeEntry> updated = new ArrayList<>(messages);
                String removed = updated.remove(index1Based - 1).message();
                persistYamlMessages(updated, () -> onSuccess.accept(removed), onFailure);
            } catch (RuntimeException exception) {
                notifyFailure(onFailure, exception);
            }
            return;
        }
        executeDatabase(
                store -> store.removeMessage(index1Based),
                result -> {
                    applyLoadedMessages(result.messages());
                    onSuccess.accept(result.removedMessage());
                },
                onFailure
        );
    }

    public void clearNoticeMessages(
            Consumer<Integer> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (storageMethod == StorageMethod.YAML) {
            int removed = messages.size();
            persistYamlMessages(List.of(), () -> onSuccess.accept(removed), onFailure);
            return;
        }
        executeDatabase(
                DatabaseStore::clearMessages,
                result -> {
                    applyLoadedMessages(result.messages());
                    onSuccess.accept(result.removedCount());
                },
                onFailure
        );
    }

    public void migrateConfigMessagesToDatabase(
            boolean replace,
            Consumer<Integer> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (!storageMethod.isDatabase()) {
            notifyFailure(onFailure, new IllegalStateException("DB 저장 방식을 사용할 때만 사용할 수 있습니다."));
            return;
        }

        List<String> yamlMessages;
        try {
            yamlMessages = readConfiguredMessageTexts();
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }
        if (yamlMessages.isEmpty()) {
            onSuccess.accept(0);
            return;
        }

        executeDatabase(
                store -> store.migrateMessages(yamlMessages, replace),
                result -> {
                    applyLoadedMessages(result.messages());
                    onSuccess.accept(result.migratedCount());
                },
                onFailure
        );
    }

    public void updatePrefix(String prefix, Runnable onSuccess, Consumer<Throwable> onFailure) {
        NoticeSettings updated;
        try {
            updated = new NoticeSettings(
                    prefix,
                    intervalSeconds,
                    shuffle,
                    consoleOutput,
                    databaseSyncIntervalMinutes
            );
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }
        updateSettings("prefix", prefix, updated, onSuccess, onFailure);
    }

    public void updateIntervalSeconds(int seconds, Runnable onSuccess, Consumer<Throwable> onFailure) {
        NoticeSettings updated;
        try {
            updated = new NoticeSettings(
                    prefixRaw,
                    seconds,
                    shuffle,
                    consoleOutput,
                    databaseSyncIntervalMinutes
            );
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }
        updateSettings("interval", seconds, updated, onSuccess, onFailure);
    }

    public void updateShuffle(boolean value, Runnable onSuccess, Consumer<Throwable> onFailure) {
        NoticeSettings updated = new NoticeSettings(
                prefixRaw,
                intervalSeconds,
                value,
                consoleOutput,
                databaseSyncIntervalMinutes
        );
        updateSettings("shuffle", value, updated, onSuccess, onFailure);
    }

    public void updateConsole(boolean value, Runnable onSuccess, Consumer<Throwable> onFailure) {
        NoticeSettings updated = new NoticeSettings(
                prefixRaw,
                intervalSeconds,
                shuffle,
                value,
                databaseSyncIntervalMinutes
        );
        updateSettings("console", value, updated, onSuccess, onFailure);
    }

    public void updateSyncIntervalMinutes(
            int minutes,
            Runnable onSuccess,
            Consumer<Throwable> onFailure
    ) {
        NoticeSettings updated;
        try {
            updated = new NoticeSettings(prefixRaw, intervalSeconds, shuffle, consoleOutput, minutes);
        } catch (RuntimeException exception) {
            notifyFailure(onFailure, exception);
            return;
        }
        updateSettings(
                "storage.mariadb.sync-interval-minutes",
                minutes,
                updated,
                onSuccess,
                onFailure
        );
    }

    public void syncMessagesFromDatabaseAsync(Runnable onSuccess, Consumer<Throwable> onFailure) {
        if (!isDatabaseStoreReady()) {
            notifyFailure(onFailure, new IllegalStateException("DB 저장소가 준비되지 않았습니다."));
            return;
        }
        if (databaseSyncInProgress) {
            notifyFailure(onFailure, new IllegalStateException("DB 동기화가 이미 진행 중입니다."));
            return;
        }

        databaseSyncInProgress = true;
        long syncGeneration = ++databaseSyncGeneration;
        long requestConfigurationGeneration = configurationGeneration;
        NoticeSettings syncDefaults = currentSettings;
        CompletableFuture<DatabaseStore.StoredNoticeState> future = storageController.execute(
                databaseSettings,
                store -> store.loadState(syncDefaults)
        );
        completeOnMain(
                future,
                loaded -> {
                    if (syncGeneration != databaseSyncGeneration) {
                        return;
                    }
                    databaseSyncInProgress = false;
                    if (requestConfigurationGeneration != configurationGeneration) {
                        notifyFailure(onFailure, new IllegalStateException("설정이 변경되어 DB 동기화 결과를 적용하지 않았습니다."));
                        return;
                    }
                    applySettings(loaded.settings());
                    applyLoadedMessages(loaded.messages());
                    notifySuccess(onSuccess);
                },
                exception -> {
                    if (syncGeneration != databaseSyncGeneration) {
                        return;
                    }
                    databaseSyncInProgress = false;
                    notifyFailure(onFailure, exception);
                }
        );
    }

    public void startIfNeeded() {
        if (broadcastTask != null
                || storageState == StorageState.LOADING
                || storageState == StorageState.CLOSED
                || !enabled
                || messages.isEmpty()
                || Bukkit.getOnlinePlayers().isEmpty()) {
            return;
        }
        long periodTicks = (long) intervalSeconds * 20L;
        broadcastTask = scheduler.runGlobalRepeating(
                this::broadcastOnce,
                periodTicks,
                periodTicks
        );
    }

    public void stopBroadcastTask() {
        if (broadcastTask != null) {
            broadcastTask.cancel();
            broadcastTask = null;
        }
    }

    public void broadcastOnce() {
        if (!enabled || messages.isEmpty() || Bukkit.getOnlinePlayers().isEmpty()) {
            stopBroadcastTask();
            return;
        }
        broadcastNoticeEntry(pickNextMessage());
    }

    public void broadcastNoticeMessage(String messageRaw) {
        NoticeEntry.requireValidMessage(messageRaw);
        broadcastText(noticeText(messageRaw, null));
    }

    public String noticeText(String messageRaw, String prefixOverride) {
        String effectivePrefix = new NoticeEntry(messageRaw, prefixOverride).effectivePrefix(prefixRaw);
        return NoticeText.render(effectivePrefix, messageRaw);
    }

    private void broadcastNoticeEntry(NoticeEntry entry) {
        broadcastText(noticeText(entry.message(), entry.prefixOverride()));
    }

    private void broadcastText(String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            scheduler.executeEntity(player, () -> player.sendMessage(message));
        }
        if (consoleOutput) {
            Bukkit.getConsoleSender().sendMessage(message);
        }
    }

    private NoticeEntry pickNextMessage() {
        if (messages.isEmpty()) {
            throw new IllegalStateException("공지 목록이 비어 있습니다.");
        }
        if (shuffle) {
            return messages.get(ThreadLocalRandom.current().nextInt(messages.size()));
        }
        if (nextIndex < 0 || nextIndex >= messages.size()) {
            nextIndex = 0;
        }
        NoticeEntry selected = messages.get(nextIndex);
        nextIndex = (nextIndex + 1) % messages.size();
        return selected;
    }

    private void updateSettings(
            String yamlPath,
            Object yamlValue,
            NoticeSettings updated,
            Runnable onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (storageMethod == StorageMethod.YAML) {
            Object previous = getConfig().get(yamlPath);
            getConfig().set(yamlPath, yamlValue);
            try {
                saveConfigurationFile();
                applySettings(updated);
                notifySuccess(onSuccess);
            } catch (Exception exception) {
                getConfig().set(yamlPath, previous);
                notifyFailure(onFailure, exception);
            }
            return;
        }

        executeDatabase(
                store -> {
                    store.updateSettings(updated);
                    return updated;
                },
                persisted -> {
                    applySettings(persisted);
                    onSuccess.run();
                },
                onFailure
        );
    }

    private void persistYamlMessages(
            List<NoticeEntry> updated,
            Runnable onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (storageState != StorageState.READY) {
            notifyFailure(onFailure, new IllegalStateException("YAML 저장소가 준비되지 않았습니다."));
            return;
        }
        List<String> previous = getConfig().getStringList("messages");
        List<String> values = updated.stream().map(NoticeEntry::message).toList();
        getConfig().set("messages", values);
        try {
            saveConfigurationFile();
            applyLoadedMessages(updated);
            notifySuccess(onSuccess);
        } catch (Exception exception) {
            getConfig().set("messages", previous);
            notifyFailure(onFailure, exception);
        }
    }

    private <T> void executeDatabase(
            DatabaseStorageController.StorageOperation<T> operation,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        if (!isDatabaseStoreReady()) {
            notifyFailure(onFailure, new IllegalStateException("DB 저장소가 준비되지 않았습니다."));
            return;
        }
        long requestGeneration = configurationGeneration;
        DatabaseSettings expectedSettings = databaseSettings;
        pendingDatabaseOperations++;
        CompletableFuture<T> future = storageController.execute(expectedSettings, operation);
        completeOnMain(
                future,
                result -> {
                    pendingDatabaseOperations--;
                    if (requestGeneration != configurationGeneration
                            || !storageMethod.isDatabase()
                            || !expectedSettings.equals(databaseSettings)) {
                        notifyFailure(onFailure, new IllegalStateException("저장소 설정이 변경되어 결과를 적용하지 않았습니다."));
                        return;
                    }
                    onSuccess.accept(result);
                },
                exception -> {
                    pendingDatabaseOperations--;
                    notifyFailure(onFailure, exception);
                }
        );
    }

    private NoticeConfiguration loadConfigurationFromDisk() throws Exception {
        File configFile = new File(getDataFolder(), "config.yml");
        YamlConfiguration loaded = new YamlConfiguration();
        loaded.load(configFile);
        return NoticeConfiguration.fromConfig(loaded);
    }

    private void saveConfigurationFile() throws Exception {
        getConfig().save(new File(getDataFolder(), "config.yml"));
    }

    private List<String> readConfiguredMessageTexts() {
        List<?> configured = getConfig().getList("messages", List.of());
        List<String> result = new ArrayList<>(configured.size());
        for (int index = 0; index < configured.size(); index++) {
            Object value = configured.get(index);
            if (!(value instanceof String message)) {
                throw new IllegalArgumentException("messages[" + index + "] 값은 문자열이어야 합니다.");
            }
            result.add(NoticeEntry.requireValidMessage(message));
        }
        return List.copyOf(result);
    }

    private void applyLoadedConfiguration(
            NoticeConfiguration configuration,
            NoticeSettings settings,
            List<NoticeEntry> loadedMessages
    ) {
        language = configuration.language();
        localizer = new NoticeLocalizer(language);
        enabled = configuration.enabled();
        messages = List.copyOf(loadedMessages);
        normalizeNextIndex();
        applySettings(settings);
    }

    private void applyLoadedMessages(List<NoticeEntry> loadedMessages) {
        messages = List.copyOf(loadedMessages);
        normalizeNextIndex();
        if (messages.isEmpty()) {
            stopBroadcastTask();
        } else {
            startIfNeeded();
        }
    }

    private void applySettings(NoticeSettings settings) {
        boolean intervalChanged = intervalSeconds != settings.intervalSeconds();
        boolean syncIntervalChanged = databaseSyncIntervalMinutes != settings.syncIntervalMinutes();

        prefixRaw = settings.prefix();
        intervalSeconds = settings.intervalSeconds();
        shuffle = settings.shuffle();
        consoleOutput = settings.consoleOutput();
        databaseSyncIntervalMinutes = settings.syncIntervalMinutes();
        currentSettings = settings;

        if (intervalChanged) {
            stopBroadcastTask();
            startIfNeeded();
        }
        if (syncIntervalChanged && storageState == StorageState.READY) {
            stopDatabaseSyncTask();
            startDatabaseSyncTaskIfNeeded();
        }
    }

    private void startDatabaseSyncTaskIfNeeded() {
        stopDatabaseSyncTask();
        if (!isDatabaseStoreReady() || databaseSyncIntervalMinutes <= 0) {
            return;
        }
        long periodTicks = (long) databaseSyncIntervalMinutes * 60L * 20L;
        databaseSyncTask = scheduler.runGlobalRepeating(
                () -> syncMessagesFromDatabaseAsync(
                        null,
                        exception -> getLogger().log(
                                Level.WARNING,
                                localize("DB 주기 동기화에 실패했습니다."),
                                exception
                        )
                ),
                periodTicks,
                periodTicks
        );
    }

    private void stopDatabaseSyncTask() {
        if (databaseSyncTask != null) {
            databaseSyncTask.cancel();
            databaseSyncTask = null;
        }
    }

    private void invalidateDatabaseSync() {
        databaseSyncGeneration++;
        databaseSyncInProgress = false;
    }

    private void normalizeNextIndex() {
        if (nextIndex < 0 || nextIndex >= messages.size()) {
            nextIndex = 0;
        }
    }

    private static void requireIndex(int index1Based, int size) {
        if (index1Based < 1 || index1Based > size) {
            if (size == 0) {
                throw new IllegalArgumentException("공지 목록이 비어 있습니다.");
            }
            throw new IllegalArgumentException("번호 범위: 1 ~ " + size);
        }
    }

    private <T> void completeOnMain(
            CompletableFuture<T> future,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure
    ) {
        future.whenComplete((result, failure) -> runOnMainThread(() -> {
            if (failure == null) {
                onSuccess.accept(result);
            } else {
                notifyFailure(onFailure, unwrap(failure));
            }
        }));
    }

    private void runOnMainThread(Runnable action) {
        if (!isEnabled()) {
            return;
        }
        scheduler.executeGlobal(action);
    }

    private static Throwable unwrap(Throwable throwable) {
        Throwable current = throwable;
        while (current instanceof CompletionException && current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }

    private static void notifySuccess(Runnable callback) {
        if (callback != null) {
            callback.run();
        }
    }

    private static void notifyFailure(Consumer<Throwable> callback, Throwable throwable) {
        if (callback != null) {
            callback.accept(throwable);
        }
    }

    private enum StorageState {
        LOADING("loading"),
        READY("ready"),
        ERROR("error"),
        CLOSED("closed");

        private final String id;

        StorageState(String id) {
            this.id = id;
        }
    }
}
