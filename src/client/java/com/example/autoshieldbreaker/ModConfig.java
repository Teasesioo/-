package com.example.autoshieldbreaker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("autoshieldbreaker.json");

    private static ModConfig instance = new ModConfig();

    public boolean enabled = true;
    public boolean autoReturnSlot = true;
    public int returnDelayTicks = 1;
    public boolean showActionBarMessages = true;

    public static ModConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    instance = loaded;
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        instance = new ModConfig();
        save();
    }

    public static void save() {
        instance.clamp();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public static void reset() {
        instance = new ModConfig();
        save();
    }

    private void clamp() {
        returnDelayTicks = Math.max(0, Math.min(20, returnDelayTicks));
    }
}
