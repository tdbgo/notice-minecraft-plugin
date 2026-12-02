package com.playcity.notice;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class NoticeMetricsTest {
    @Test
    void unregisteredIdsSkipClientInitialization() {
        assertNull(NoticePlugin.startMetrics(null, 0));
        assertNull(NoticePlugin.startMetrics(null, -1));
    }

    @Test
    void registeredPathHonorsGlobalOptOut(@TempDir Path plugins) throws Exception {
        Path config = Files.createDirectories(plugins.resolve("bStats")).resolve("config.yml");
        String optOut = "enabled: false\nserverUuid: 3b596d5c-5ac8-4ba6-b85a-6410095807ca\n";
        Files.writeString(config, optOut);
        Plugin plugin = (Plugin) Proxy.newProxyInstance(Plugin.class.getClassLoader(),
                new Class<?>[]{Plugin.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getDataFolder")) {
                        return plugins.resolve("Notice").toFile();
                    }
                    throw new AssertionError(method.getName());
                });
        // Only exercises the disabled client. No reporting task should exist.
        Metrics client = NoticePlugin.startMetrics(plugin, Integer.MAX_VALUE);
        assertNotNull(client);
        try {
            assertTrue(Thread.getAllStackTraces().keySet().stream()
                    .noneMatch(thread -> thread.getName().equals("bStats-Metrics")));
            assertEquals(optOut, Files.readString(config));
        } finally {
            client.shutdown();
        }
    }
}
