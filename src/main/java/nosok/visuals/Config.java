package nosok.visuals;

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

    public boolean biome, compass, memory, session, totems, swing, lowHp = true;
    public boolean jumpFx, trail, hitFx, hitSound, killFx, autoRespawn;
    public boolean angle, chunk, gameTime, day, light, block, held, arrows, slots, weather, xp, food;
    public int opacity = 80, rounding = 100, accent = 0;

    private static Path file(String name) { return FabricLoader.getInstance().getConfigDir().resolve(name + ".cfg"); }

    public static Config load() {
        Config c = read(file("nosokvisuals"));
        return c != null ? c : new Config();
    }
    public static Config loadSlot(int n) { return read(file("nosokvisuals-" + n)); }
    public void save() { write(file("nosokvisuals")); }
    public boolean saveSlot(int n) { return write(file("nosokvisuals-" + n)); }

    private boolean write(Path path) {
        StringBuilder out = new StringBuilder();
        try {
            for (var f : Config.class.getFields()) {
                if (f.getType() == boolean.class || f.getType() == int.class)
                    out.append(f.getName()).append('=').append(f.get(this)).append('\n');
            }
            pos.forEach((id, p) -> out.append("pos.").append(id).append('=').append(p[0]).append(',').append(p[1]).append('\n'));
            for (Point p : points)
                out.append("point=").append(p.x).append(',').append(p.y).append(',').append(p.z).append(',').append(p.dim).append('\n');
            Files.writeString(path, out.toString());
            return true;
        } catch (Exception e) {
            System.err.println("[NosokVisuals] не удалось сохранить конфиг: " + e);
            return false;
        }
    }

    private static Config read(Path path) {
        if (!Files.exists(path)) return null;
        Config c = new Config();
        try {
            for (String line : Files.readAllLines(path)) {
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String key = line.substring(0, eq).trim(), val = line.substring(eq + 1).trim();
                try {
                    if (key.startsWith("pos.")) {
                        String[] v = val.split(",");
                        c.pos.put(key.substring(4), new int[]{Integer.parseInt(v[0]), Integer.parseInt(v[1])});
                    } else if (key.equals("point")) {
                        String[] v = val.split(",");
                        Point p = new Point();
                        p.x = Integer.parseInt(v[0]); p.y = Integer.parseInt(v[1]); p.z = Integer.parseInt(v[2]); p.dim = v[3];
                        c.points.add(p);
                    } else {
                        var f = Config.class.getField(key);
                        if (f.getType() == boolean.class) f.setBoolean(c, Boolean.parseBoolean(val));
                        else if (f.getType() == int.class) f.setInt(c, Integer.parseInt(val));
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            System.err.println("[NosokVisuals] не удалось прочитать конфиг: " + e);
            return null;
        }
        return c;
    }
}
