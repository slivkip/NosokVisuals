package nosok.visuals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int W = 400, H = 230;
    private static final String[] TABS = {"HUD", "Visuals", "Utilities", "Настройки"};
    private static final String[] COLORS = {"Фиолетовый", "Синий", "Розовый", "Зелёный"};
    private static int tab;
    private final Config cfg = NosokVisuals.cfg;
    private final List<Area> areas = new ArrayList<>();
    private final Map<String, Float> anim = new HashMap<>();
    private Area dragging;
    private int index, mx, my;
    private float scale = 1, ox, oy;
    private long opened = System.currentTimeMillis(), last = opened;
    private float step;

    private interface Action { void run(double x); }
    private record Area(int x, int y, int w, int h, boolean slider, Action action) {
        boolean has(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    public MenuScreen() { super(Text.literal("NosokVisuals")); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        areas.clear();
        long now = System.currentTimeMillis();
        step = cfg.animations ? Math.min(1, (now - last) / 80f) : 1;
        last = now;
        scale = Math.min(1f, Math.min(width / (W + 10f), height / (H + 10f)));
        ox = (width - W * scale) / 2;
        oy = (height - H * scale) / 2;
        float t = cfg.animations ? Math.min(1, (now - opened) / 220f) : 1;
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        mx = (int) ((mouseX - ox) / scale);
        my = (int) ((mouseY - oy) / scale);
        c.fill(0, 0, width, height, (int) (0x90 * ease) << 24);

        c.getMatrices().push();
        c.getMatrices().translate(ox, oy + (1 - ease) * 30, 0);
        c.getMatrices().scale(scale, scale, 1);
        Draw.panel(c, 0, 0, W, H);

        label(c, "NosokVisuals", 10, 12, Draw.accent(0xFF));
        for (int i = 0; i < TABS.length; i++) {
            int y = 34 + i * 24, n = i;
            float p = smooth("tab" + i, i == tab ? 1 : mx >= 6 && mx < 94 && my >= y && my < y + 20 ? 0.3f : 0);
            if (p > 0.02f) Draw.round(c, 6, y, 88, 20, 6, Draw.accent((int) (p * 0xDD)));
            label(c, TABS[i], 14, y + 6, 0xFFFFFFFF);
            areas.add(new Area(6, y, 88, 20, false, x -> tab = n));
        }
        c.fill(100, 8, 101, H - 8, 0x33FFFFFF);

        String name = cfg.streamer ? "Игрок" : client.getSession().getUsername();
        if (client.player != null && !cfg.streamer) PlayerSkinDrawer.draw(c, client.player.getSkinTextures(), 8, H - 26, 18);
        label(c, textRenderer.trimToWidth(name, 66), 30, H - 21, 0xFFFFFFFF);

        label(c, TABS[tab], 110, 12, 0xFFFFFFFF);
        index = 0;
        switch (tab) {
            case 0 -> {
                card(c, "FPS", "Кадры в секунду", () -> cfg.fps, () -> cfg.fps ^= true);
                card(c, "Пинг", "Задержка сервера", () -> cfg.ping, () -> cfg.ping ^= true);
                card(c, "Координаты", "XYZ и сторона", () -> cfg.coords, () -> cfg.coords ^= true);
                card(c, "CPS", "Клики в секунду", () -> cfg.cps, () -> cfg.cps ^= true);
                card(c, "Keystrokes", "WASD на экране", () -> cfg.keys, () -> cfg.keys ^= true);
                card(c, "Броня", "Прочность брони", () -> cfg.armor, () -> cfg.armor ^= true);
                card(c, "Эффекты", "Таймеры зелий", () -> cfg.potions, () -> cfg.potions ^= true);
                card(c, "Скорость", "Блоков в секунду", () -> cfg.speed, () -> cfg.speed ^= true);
                card(c, "Часы", "Реальное время", () -> cfg.clock, () -> cfg.clock ^= true);
                card(c, "Фон HUD", "Плашки под текстом", () -> cfg.niceHud, () -> cfg.niceHud ^= true);
            }
            case 1 -> {
                card(c, "Target HUD", "Здоровье цели", () -> cfg.target, () -> cfg.target ^= true);
                card(c, "Прицел", "Цветные линии", () -> cfg.crosshair, () -> cfg.crosshair ^= true);
                card(c, "Fullbright", "Светло в темноте", () -> cfg.fullbright, () -> cfg.fullbright ^= true);
                card(c, "Анимации", "Плавное меню", () -> cfg.animations, () -> cfg.animations ^= true);
                card(c, "Надпись", "NosokVisuals", () -> cfg.mark, () -> cfg.mark ^= true);
                card(c, "Inventory HUD", "Инвентарь", () -> cfg.inventory, () -> cfg.inventory ^= true);
                card(c, "Streamer", "Скрыть ник и XYZ", () -> cfg.streamer, () -> cfg.streamer ^= true);
                card(c, "Свечение", "Рамка меню", () -> cfg.glow, () -> cfg.glow ^= true);
            }
            case 2 -> {
                card(c, "Zoom", "Держи C", () -> cfg.zoom, () -> cfg.zoom ^= true);
                card(c, "Auto Sprint", "Бег без Ctrl", () -> cfg.sprint, () -> cfg.sprint ^= true);
                card(c, "Armor Alert", "Броня ломается", () -> cfg.armorWarn, () -> cfg.armorWarn ^= true);
                card(c, "Метки", "B - да, N - нет", () -> cfg.waypoints, () -> cfg.waypoints ^= true);
                card(c, "Весь мод", "HUD и функции", () -> cfg.enabled, () -> cfg.enabled ^= true);
            }
            default -> {
                Draw.round(c, 110, 32, 282, 20, 6, Draw.accent(0x77));
                label(c, "Цвет: " + COLORS[Math.floorMod(cfg.accent, 4)] + "  >", 118, 38, 0xFFFFFFFF);
                areas.add(new Area(110, 32, 282, 20, false, x -> cfg.accent = (cfg.accent + 1) % 4));
                slider(c, "Прозрачность фона HUD", 66, cfg.opacity, v -> cfg.opacity = v);
                slider(c, "Скругление", 100, cfg.rounding, v -> cfg.rounding = v);
                for (int i = 0; i < 3; i++) {
                    int n = i + 1, x = 110 + i * 96;
                    button(c, "Сохранить " + n, x, 138, 90, a -> cfg.saveSlot(n));
                    button(c, "Загрузить " + n, x, 162, 90, a -> {
                        Config l = Config.loadSlot(n);
                        if (l == null) return;
                        l.points = cfg.points;
                        NosokVisuals.cfg = l;
                        l.save();
                        client.setScreen(new MenuScreen());
                    });
                }
                button(c, "Сбросить позиции HUD", 110, 192, 282, a -> cfg.pos.clear());
            }
        }
        c.getMatrices().pop();
    }

    private void button(DrawContext c, String s, int x, int y, int w, Action a) {
        Draw.round(c, x, y, w, 20, 6, Draw.accent(0x77));
        label(c, s, x + (w - textRenderer.getWidth(s)) / 2, y + 6, 0xFFFFFFFF);
        areas.add(new Area(x, y, w, 20, false, a));
    }

    private float smooth(String key, float goal) {
        float v = anim.getOrDefault(key, goal);
        v += (goal - v) * step;
        anim.put(key, v);
        return v;
    }

    private void label(DrawContext c, String s, int x, int y, int color) { c.drawText(textRenderer, s, x, y, color, false); }

    private void card(DrawContext c, String title, String info, BooleanSupplier value, Runnable flip) {
        int x = 108 + (index % 2) * 144, y = 30 + (index / 2) * 39;
        index++;
        boolean hover = mx >= x && mx < x + 140 && my >= y && my < y + 35;
        Draw.round(c, x, y, 140, 35, 6, hover ? 0xFF2A1845 : 0xFF1C102E);
        label(c, title, x + 7, y + 7, 0xFFFFFFFF);
        label(c, info, x + 7, y + 22, 0xFF8F7AAE);
        float p = smooth(title, value.getAsBoolean() ? 1 : 0);
        Draw.round(c, x + 112, y + 6, 22, 11, 6, p > 0.5f ? Draw.accent(0xFF) : 0xFF3A2A50);
        Draw.round(c, x + 113 + (int) (11 * p), y + 7, 9, 9, 5, 0xFFFFFFFF);
        areas.add(new Area(x, y, 140, 35, false, a -> flip.run()));
    }

    private void slider(DrawContext c, String s, int y, int value, IntConsumer set) {
        label(c, s + ": " + value + "%", 110, y, 0xFFFFFFFF);
        Draw.round(c, 110, y + 15, 280, 4, 2, 0xFF3A2A50);
        Draw.round(c, 110, y + 15, 280 * value / 100, 4, 2, Draw.accent(0xFF));
        Draw.round(c, 106 + 280 * value / 100, y + 13, 8, 8, 4, 0xFFFFFFFF);
        areas.add(new Area(106, y + 10, 289, 14, true,
                x -> set.accept((int) Math.max(0, Math.min(100, (x - 110) * 100 / 280)))));
    }

    @Override
    public boolean mouseClicked(double px, double py, int b) {
        double x = (px - ox) / scale, y = (py - oy) / scale;
        for (Area a : areas) {
            if (b == 0 && a.has(x, y)) {
                dragging = a.slider() ? a : null;
                a.action().run(x);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double px, double py, int b, double dx, double dy) {
        if (dragging == null) return false;
        dragging.action().run((px - ox) / scale);
        return true;
    }

    @Override
    public boolean mouseReleased(double px, double py, int b) {
        dragging = null;
        return true;
    }

    @Override
    public void close() {
        cfg.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
