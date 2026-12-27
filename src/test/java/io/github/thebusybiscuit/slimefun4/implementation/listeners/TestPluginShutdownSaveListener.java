package io.github.thebusybiscuit.slimefun4.implementation.listeners;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestPluginShutdownSaveListener {

    private static final long SERVER_START = 1_000_000_000_000L;

    @TempDir
    Path folder;

    @Test
    @DisplayName("Test that configs edited while the server runs are not overwritten on shutdown")
    void testEditedConfigIsKept() throws IOException {
        File config = Files.createFile(folder.resolve("config.yml")).toFile();

        Assertions.assertTrue(config.setLastModified(SERVER_START - 60_000));
        Assertions.assertTrue(PluginShutdownSaveListener.shouldSave(config, SERVER_START));

        Assertions.assertTrue(config.setLastModified(SERVER_START + 60_000));
        Assertions.assertFalse(PluginShutdownSaveListener.shouldSave(config, SERVER_START));
    }

    @Test
    @DisplayName("Test that no empty config is created for plugins without one")
    void testMissingConfigIsSkipped() {
        Assertions.assertFalse(PluginShutdownSaveListener.shouldSave(folder.resolve("config.yml").toFile(), SERVER_START));
    }
}
