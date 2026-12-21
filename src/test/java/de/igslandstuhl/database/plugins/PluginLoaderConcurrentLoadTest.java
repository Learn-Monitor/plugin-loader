package de.igslandstuhl.database.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import de.igslandstuhl.database.plugins.config.PluginConfig;

public class PluginLoaderConcurrentLoadTest {
    static class FailingPlugin extends Plugin {
        public FailingPlugin() {
            throw new RuntimeException("boom");
        }
        @Override
        public PluginConfig<? extends Plugin> getConfig() { return null; }
        @Override
        protected void onEnable() {}
        @Override
        protected void onDisable() {}
        @Override
        protected void onLoad() {}
    }

    static class WorkingPlugin extends Plugin {
        private PluginConfig<WorkingPlugin> config;
        @Override
        public PluginConfig<? extends Plugin> getConfig() {
            if (config == null) config = new PluginConfig<WorkingPlugin>(this) {};
            return config;
        }
        @Override
        protected void onEnable() {}
        @Override
        protected void onDisable() {}
        @Override
        protected void onLoad() {}
    }

    @AfterEach
    void cleanup() {
        PluginLoader.getInstance().getPluginInfos().clear();
    }

    @Test
    void loadAllPreloadedPluginsRemovesFailedPluginWithoutConcurrentModificationException() {
        PluginLoader loader = PluginLoader.getInstance();
        PreLoadedPlugin broken = new PreLoadedPlugin(
                new PluginDescription("broken", "Broken", "", FailingPlugin.class.getCanonicalName(), List.of()),
                FailingPlugin.class, null, null);
        PreLoadedPlugin working = new PreLoadedPlugin(
                new PluginDescription("working", "Working", "", WorkingPlugin.class.getCanonicalName(), List.of()),
                WorkingPlugin.class, null, null);
        loader.getPluginInfos().add(broken);
        loader.getPluginInfos().add(working);

        assertDoesNotThrow(loader::loadAllPreloadedPlugins);
        assertEquals(List.of(working), loader.getPluginInfos());
    }
}
