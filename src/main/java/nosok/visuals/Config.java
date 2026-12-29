package nosok.visuals;

import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public boolean enabled = true, fps = true, ping = true, niceHud = true;
    public boolean coords = true, keys = true, cps = true, armor = true, clock = false;
    public boolean animations = true, glow = true, smooth = true;
    public int style = 0, opacity = 80, rounding = 100, accent = 0;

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
