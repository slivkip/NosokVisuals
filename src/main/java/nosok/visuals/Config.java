package nosok.visuals;

import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public boolean enabled = true, fps = true, ping = true, coords = true, clock, speed, cps = true;
    public boolean keys = true, armor = true, potions = true, target = true, niceHud = true;
    public boolean crosshair, fullbright, armorWarn = true, zoom = true, sprint;
    public boolean animations = true, glow = true;
    public boolean mark = true, inventory, streamer, waypoints = true;
    public java.util.Map<String, int[]> pos = new java.util.HashMap<>();
    public java.util.List<Point> points = new java.util.ArrayList<>();
    public static class Point { public int x, y, z; public String dim; }

    private static Path slot(int n) { return FabricLoader.getInstance().getConfigDir().resolve("nosokvisuals-" + n + ".json"); }
    public void saveSlot(int n) {
        try { Files.writeString(slot(n), new Gson().toJson(this)); } catch (Exception ignored) {}
    }
    public static Config loadSlot(int n) {
        try { return new Gson().fromJson(Files.readString(slot(n)), Config.class); }
        catch (Exception e) { return null; }
    }
    public int opacity = 80, rounding = 100, accent = 0;

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("nosokvisuals.json"); }

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(path()), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try { Files.writeString(path(), new Gson().toJson(this)); } catch (Exception ignored) {}
    }
}
