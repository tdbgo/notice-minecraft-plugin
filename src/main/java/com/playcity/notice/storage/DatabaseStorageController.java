package com.playcity.notice.storage;

import com.playcity.notice.NoticeSettings;

import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DatabaseStorageController implements AutoCloseable {
    private final Logger logger;
    private final ExecutorService executor;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final AtomicLong generation = new AtomicLong(0L);

    private volatile DatabaseStore store;
    private volatile DatabaseSettings activeSettings;

    public DatabaseStorageController(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
        ThreadFactory threadFactory = runnable -> {
            Thread thread = new Thread(runnable, "Notice-Storage");
            thread.setDaemon(true);
            thread.setUncaughtExceptionHandler((ignored, exception) ->
                    logger.log(Level.SEVERE, "저장소 작업 스레드에서 처리되지 않은 오류가 발생했습니다.", exception));
            return thread;
        };
        this.executor = Executors.newSingleThreadExecutor(threadFactory);
    }

    public CompletableFuture<DatabaseStore.StoredNoticeState> configure(
            DatabaseSettings requestedSettings,
            NoticeSettings defaults
    ) {
        Objects.requireNonNull(requestedSettings, "requestedSettings");
        Objects.requireNonNull(defaults, "defaults");
        long requestGeneration = generation.incrementAndGet();
        return submit(() -> {
            ensureCurrent(requestGeneration);

            DatabaseStore current = store;
            if (current != null && current.isReady() && requestedSettings.equals(activeSettings)) {
                return current.loadState(defaults);
            }

            DatabaseStore candidate = createStore(requestedSettings);
            try {
                candidate.initialize();
                candidate.ensureSettingsRowExists(defaults);
                DatabaseStore.StoredNoticeState loaded = candidate.loadState(defaults);
                ensureCurrent(requestGeneration);

                DatabaseStore previous = store;
                store = candidate;
                activeSettings = requestedSettings;
                if (previous != null && previous != candidate) {
                    previous.close();
                }
                return loaded;
            } catch (Exception exception) {
                candidate.close();
                throw exception;
            }
        });
    }

    public <T> CompletableFuture<T> execute(
            DatabaseSettings expectedSettings,
            StorageOperation<T> operation
    ) {
        Objects.requireNonNull(expectedSettings, "expectedSettings");
        Objects.requireNonNull(operation, "operation");
        long requestGeneration = generation.get();
        return submit(() -> {
            ensureCurrent(requestGeneration);
            DatabaseStore current = store;
            if (current == null || !current.isReady() || !expectedSettings.equals(activeSettings)) {
                throw new IllegalStateException("DB 저장소가 준비되지 않았습니다.");
            }
            return operation.execute(current);
        });
    }

    public boolean isReadyFor(DatabaseSettings expectedSettings) {
        DatabaseStore current = store;
        return !closed.get()
                && current != null
                && current.isReady()
                && expectedSettings != null
                && expectedSettings.equals(activeSettings);
    }

    public void deactivate() {
        long requestGeneration = generation.incrementAndGet();
        try {
            executor.execute(() -> {
                if (requestGeneration != generation.get()) {
                    return;
                }
                closeActiveStore();
            });
        } catch (RejectedExecutionException ignored) {
            closeActiveStore();
        }
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        generation.incrementAndGet();
        executor.shutdownNow();
        closeActiveStore();
    }

    private DatabaseStore createStore(DatabaseSettings settings) {
        if (settings instanceof MariaDbSettings mariaDb) {
            return new MariaDbStoreAdapter(new MariaDbMessageStore(logger, mariaDb));
        }
        if (settings instanceof PostgresSettings postgres) {
            return new PostgresMessageStore(logger, postgres);
        }
        throw new IllegalArgumentException("지원하지 않는 DB 설정입니다: " + settings.getClass().getName());
    }

    private <T> CompletableFuture<T> submit(CheckedSupplier<T> supplier) {
        if (closed.get()) {
            return CompletableFuture.failedFuture(new IllegalStateException("저장소 작업기가 종료되었습니다."));
        }
        try {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return supplier.get();
                } catch (Exception exception) {
                    throw new CompletionException(exception);
                }
            }, executor);
        } catch (RejectedExecutionException exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }

    private void ensureCurrent(long requestGeneration) {
        if (closed.get() || requestGeneration != generation.get()) {
            throw new CancellationException("저장소 설정이 변경되어 작업이 취소되었습니다.");
        }
    }

    private void closeActiveStore() {
        DatabaseStore previous = store;
        store = null;
        activeSettings = null;
        if (previous != null) {
            previous.close();
        }
    }

    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T get() throws Exception;
    }

    @FunctionalInterface
    public interface StorageOperation<T> {
        T execute(DatabaseStore store) throws Exception;
    }
}
