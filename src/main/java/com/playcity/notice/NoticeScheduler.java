package com.playcity.notice;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Keeps the plugin's shared state on one scheduler while retaining compatibility
 * with Bukkit implementations that predate the Folia scheduler API.
 */
final class NoticeScheduler {
    private static final String FOLIA_SERVER_CLASS =
            "io.papermc.paper.threadedregions.RegionizedServer";
    private static final String GLOBAL_SCHEDULER_CLASS =
            "io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler";
    private static final String ENTITY_SCHEDULER_CLASS =
            "io.papermc.paper.threadedregions.scheduler.EntityScheduler";
    private static final String SCHEDULED_TASK_CLASS =
            "io.papermc.paper.threadedregions.scheduler.ScheduledTask";

    private final Plugin plugin;
    private final FoliaAccess folia;

    NoticeScheduler(Plugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.folia = detectFolia(plugin.getClass().getClassLoader())
                ? FoliaAccess.create()
                : null;
    }

    boolean isFolia() {
        return folia != null;
    }

    void executeGlobal(Runnable action) {
        Objects.requireNonNull(action, "action");
        if (folia != null) {
            folia.executeGlobal(plugin, action);
            return;
        }
        if (Bukkit.isPrimaryThread()) {
            action.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, action);
        }
    }

    Task runGlobalLater(Runnable action, long delayTicks) {
        Objects.requireNonNull(action, "action");
        if (folia != null) {
            return folia.runGlobalLater(plugin, action, delayTicks);
        }
        return new BukkitTaskHandle(Bukkit.getScheduler().runTaskLater(plugin, action, delayTicks));
    }

    Task runGlobalRepeating(Runnable action, long initialDelayTicks, long periodTicks) {
        Objects.requireNonNull(action, "action");
        if (folia != null) {
            return folia.runGlobalRepeating(plugin, action, initialDelayTicks, periodTicks);
        }
        return new BukkitTaskHandle(Bukkit.getScheduler().runTaskTimer(
                plugin,
                action,
                initialDelayTicks,
                periodTicks
        ));
    }

    void executeEntity(Player player, Runnable action) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(action, "action");
        if (folia != null) {
            folia.executeEntity(plugin, player, action);
            return;
        }
        executeGlobal(action);
    }

    private static boolean detectFolia(ClassLoader classLoader) {
        try {
            Class.forName(FOLIA_SERVER_CLASS, false, classLoader);
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    interface Task {
        void cancel();
    }

    private record BukkitTaskHandle(BukkitTask task) implements Task {
        private BukkitTaskHandle {
            Objects.requireNonNull(task, "task");
        }

        @Override
        public void cancel() {
            task.cancel();
        }
    }

    private static final class FoliaTaskHandle implements Task {
        private final Object task;
        private final Method cancel;

        private FoliaTaskHandle(Object task, Method cancel) {
            this.task = Objects.requireNonNull(task, "task");
            this.cancel = Objects.requireNonNull(cancel, "cancel");
        }

        @Override
        public void cancel() {
            invoke(cancel, task);
        }
    }

    private static final class FoliaAccess {
        private final Object globalScheduler;
        private final Method globalExecute;
        private final Method globalRunDelayed;
        private final Method globalRunAtFixedRate;
        private final Method playerGetScheduler;
        private final Method entityExecute;
        private final Method taskCancel;

        private FoliaAccess(
                Object globalScheduler,
                Method globalExecute,
                Method globalRunDelayed,
                Method globalRunAtFixedRate,
                Method playerGetScheduler,
                Method entityExecute,
                Method taskCancel
        ) {
            this.globalScheduler = globalScheduler;
            this.globalExecute = globalExecute;
            this.globalRunDelayed = globalRunDelayed;
            this.globalRunAtFixedRate = globalRunAtFixedRate;
            this.playerGetScheduler = playerGetScheduler;
            this.entityExecute = entityExecute;
            this.taskCancel = taskCancel;
        }

        static FoliaAccess create() {
            try {
                Class<?> globalType = Class.forName(GLOBAL_SCHEDULER_CLASS);
                Class<?> entityType = Class.forName(ENTITY_SCHEDULER_CLASS);
                Class<?> taskType = Class.forName(SCHEDULED_TASK_CLASS);
                Method serverGetGlobalScheduler = Server.class.getMethod("getGlobalRegionScheduler");
                Object globalScheduler = serverGetGlobalScheduler.invoke(Bukkit.getServer());
                return new FoliaAccess(
                        globalScheduler,
                        globalType.getMethod("execute", Plugin.class, Runnable.class),
                        globalType.getMethod(
                                "runDelayed",
                                Plugin.class,
                                Consumer.class,
                                long.class
                        ),
                        globalType.getMethod(
                                "runAtFixedRate",
                                Plugin.class,
                                Consumer.class,
                                long.class,
                                long.class
                        ),
                        Player.class.getMethod("getScheduler"),
                        entityType.getMethod(
                                "execute",
                                Plugin.class,
                                Runnable.class,
                                Runnable.class,
                                long.class
                        ),
                        taskType.getMethod("cancel")
                );
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(
                        "Folia scheduler API was detected but could not be initialized.",
                        exception
                );
            }
        }

        void executeGlobal(Plugin plugin, Runnable action) {
            invoke(globalExecute, globalScheduler, plugin, action);
        }

        Task runGlobalLater(Plugin plugin, Runnable action, long delayTicks) {
            Consumer<Object> callback = ignored -> action.run();
            Object task = invoke(
                    globalRunDelayed,
                    globalScheduler,
                    plugin,
                    callback,
                    delayTicks
            );
            return new FoliaTaskHandle(task, taskCancel);
        }

        Task runGlobalRepeating(
                Plugin plugin,
                Runnable action,
                long initialDelayTicks,
                long periodTicks
        ) {
            Consumer<Object> callback = ignored -> action.run();
            Object task = invoke(
                    globalRunAtFixedRate,
                    globalScheduler,
                    plugin,
                    callback,
                    initialDelayTicks,
                    periodTicks
            );
            return new FoliaTaskHandle(task, taskCancel);
        }

        void executeEntity(Plugin plugin, Player player, Runnable action) {
            Object scheduler = invoke(playerGetScheduler, player);
            invoke(entityExecute, scheduler, plugin, action, null, 1L);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T invoke(Method method, Object target, Object... arguments) {
        try {
            return (T) method.invoke(target, arguments);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Could not access the server scheduler API.", exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("The server scheduler rejected a task.", cause);
        }
    }
}
