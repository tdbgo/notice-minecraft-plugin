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

public final class MariaDbStorageController implements AutoCloseable {
    private final Logger logger;
    private final ExecutorService executor;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final AtomicLong generation = new AtomicLong(0L);

    private volatile MariaDbMessageStore store;
    private volatile MariaDbSettings activeSettings;

    public MariaDbStorageController(Logger logger) {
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

    public CompletableFuture<MariaDbMessageStore.StoredNoticeState> configure(
            MariaDbSettings requestedSettings,
            NoticeSettings defaults
    ) {
        Objects.requireNonNull(requestedSettings, "requestedSettings");
        Objects.requireNonNull(defaults, "defaults");
        long requestGeneration = generation.incrementAndGet();
        return submit(() -> {
            ensureCurrent(requestGeneration);

            MariaDbMessageStore current = store;
            if (current != null
                    && current.isReady()
                    && requestedSettings.equals(activeSettings)) {
                return current.loadState(defaults);
            }

            MariaDbMessageStore candidate = new MariaDbMessageStore(logger, requestedSettings);
            try {
                candidate.initialize();
                candidate.ensureSettingsRowExists(defaults);
                MariaDbMessageStore.StoredNoticeState loaded = candidate.loadState(defaults);
                ensureCurrent(requestGeneration);

                MariaDbMessageStore previous = store;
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
            MariaDbSettings expectedSettings,
            StorageOperation<T> operation
    ) {
        Objects.requireNonNull(expectedSettings, "expectedSettings");
        Objects.requireNonNull(operation, "operation");
        long requestGeneration = generation.get();
        return submit(() -> {
            ensureCurrent(requestGeneration);
            MariaDbMessageStore current = store;
            if (current == null
                    || !current.isReady()
                    || !expectedSettings.equals(activeSettings)) {
                throw new IllegalStateException("MariaDB 저장소가 준비되지 않았습니다.");
            }
            return operation.execute(current);
        });
    }

    public boolean isReadyFor(MariaDbSettings expectedSettings) {
        MariaDbMessageStore current = store;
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
                MariaDbMessageStore previous = store;
                store = null;
                activeSettings = null;
                if (previous != null) {
                    previous.close();
                }
            });
        } catch (RejectedExecutionException ignored) {
            closeStoreImmediately();
        }
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        generation.incrementAndGet();
        executor.shutdownNow();
        closeStoreImmediately();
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

    private void closeStoreImmediately() {
        MariaDbMessageStore previous = store;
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
        T execute(MariaDbMessageStore store) throws Exception;
    }
}
