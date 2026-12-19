package com.example.hitbox;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class HitboxConfig {
    public enum Target {
        PLAYERS("Players only"), LIVING("All living entities"), ALL("All entities");

        public final String label;
        Target(String label) { this.label = label; }
        public Target next() { return values()[(ordinal() + 1) % values().length]; }
    }

    public static final float MAX_SIZE = 1000f; // sanity cap, raise if you want

    public static boolean enabled = true;
    public static float size = 0.5f; // 0 = vanilla
    public static Target target = Target.PLAYERS;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("hitbox.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (Reader r = Files.newBufferedReader(f)) {
            Properties p = new Properties();
            p.load(r);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            size = Math.max(0f, Math.min(MAX_SIZE, Float.parseFloat(p.getProperty("size", "0.5"))));
            target = Target.valueOf(p.getProperty("target", "PLAYERS"));
        } catch (IOException | IllegalArgumentException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("size", Float.toString(size));
        p.setProperty("target", target.name());
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Hitbox Expander");
        } catch (IOException ignored) {
        }
    }

    private HitboxConfig() {}
}
