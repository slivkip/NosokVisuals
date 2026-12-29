package nosok.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int W = 480, H = 270;
    private static final String[] TABS = {"Общие", "Интерфейс", "Эффекты", "Производительность", "О моде"};
    private static final String[] STYLES = {"Modern", "Compact"};
    private static final String[] COLORS = {"Фиолетовый", "Синий", "Розовый", "Зелёный"};
    private final Config cfg = NosokVisuals.cfg;
    private final List<Area> areas = new ArrayList<>();
    private Area dragging;
    private int tab, rowY;
    private float scale = 1, ox, oy;
    private final long opened = System.currentTimeMillis();

    private interface Action { void run(double x); }
    private record Area(int x, int y, int w, int h, Action action) {
        boolean has(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    public MenuScreen() { super(Text.literal("NosokVisuals")); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        areas.clear();
        scale = Math.min(width / (float) W, height / (float) H);
        ox = (width - W * scale) / 2;
        oy = (height - H * scale) / 2;
        float t = cfg.animations && cfg.smooth ? Math.min(1, (System.currentTimeMillis() - opened) / 250f) : 1;
        c.fill(0, 0, width, height, 0xD00A0414);
        c.getMatrices().push();
        c.getMatrices().translate(ox, oy + (1 - t) * 20, 0);
        c.getMatrices().scale(scale, scale, 1);

        Draw.panel(c, 18, 12, 36, 36);
        big(c, "N", 28, 20, 3, Draw.accent(0xFF));
        big(c, "nosok", 64, 16, 2, 0xFFFFFFFF);
        big(c, "visuals", 64 + textRenderer.getWidth("nosok") * 2, 16, 2, Draw.accent(0xFF));
        label(c, "Настройки визуального мода", 64, 38, 0xFFA78BCB);
        label(c, "1.21.4 • Fabric", 380, 22, 0xFFD8B8FF);

        Draw.panel(c, 18, 62, 100, 196);
        for (int i = 0; i < TABS.length; i++) {
            int y = 68 + i * 24, n = i;
            Draw.round(c, 22, y, 92, 21, 6, i == tab ? Draw.accent(0xCC) : 0x44502080);
            label(c, TABS[i], 26, y + 7, 0xFFFFFFFF);
            areas.add(new Area(22, y, 92, 21, x -> tab = n));
        }
        button(c, "← Назад", 26, 230, 84, x -> close());

        Draw.panel(c, 126, 62, 208, 196);
        label(c, TABS[tab], 136, 70, 0xFFE9D5FF);
        rowY = 86;
        switch (tab) {
            case 0 -> {
                toggle(c, "Включить nosokvisuals", () -> cfg.enabled, () -> cfg.enabled ^= true);
                toggle(c, "Показывать FPS", () -> cfg.fps, () -> cfg.fps ^= true);
                toggle(c, "Показывать пинг", () -> cfg.ping, () -> cfg.ping ^= true);
                toggle(c, "Красивый HUD", () -> cfg.niceHud, () -> cfg.niceHud ^= true);
                toggle(c, "Координаты", () -> cfg.coords, () -> cfg.coords ^= true);
                toggle(c, "Keystrokes (WASD)", () -> cfg.keys, () -> cfg.keys ^= true);
                toggle(c, "Счётчик CPS", () -> cfg.cps, () -> cfg.cps ^= true);
                toggle(c, "Прочность брони", () -> cfg.armor, () -> cfg.armor ^= true);
            }
            case 1 -> {
                choice(c, "Стиль: " + STYLES[cfg.style & 1], x -> {
                    cfg.style ^= 1;
                    cfg.rounding = cfg.style == 0 ? 100 : 30;
                });
                choice(c, "Цвет: " + COLORS[Math.floorMod(cfg.accent, 4)], x -> cfg.accent = (cfg.accent + 1) % 4);
                slider(c, "Прозрачность фона HUD", cfg.opacity, v -> cfg.opacity = v);
                slider(c, "Скругление UI", cfg.rounding, v -> cfg.rounding = v);
                toggle(c, "Часы", () -> cfg.clock, () -> cfg.clock ^= true);
            }
            case 2, 3 -> {
                toggle(c, "Анимации в меню", () -> cfg.animations, () -> cfg.animations ^= true);
                toggle(c, "Свечение элементов", () -> cfg.glow, () -> cfg.glow ^= true);
                toggle(c, "Плавные переходы", () -> cfg.smooth, () -> cfg.smooth ^= true);
            }
            default -> {
                label(c, "NosokVisuals v1.0.0", 136, 90, 0xFFFFFFFF);
                label(c, "Меню: правый Shift", 136, 106, 0xFFA78BCB);
            }
        }

        Draw.panel(c, 342, 62, 120, 150);
        label(c, "nosokvisuals", 370, 78, Draw.accent(0xFF));
        button(c, "Возобновить игру", 350, 100, 104, x -> close());
        button(c, "Настройки...", 350, 124, 104, x -> tab = 0);
        button(c, "Отключиться", 350, 148, 104, x -> {});
        label(c, "Пример меню", 370, 188, 0xFFA78BCB);
        c.getMatrices().pop();
    }

    private void label(DrawContext c, String s, int x, int y, int color) { c.drawText(textRenderer, s, x, y, color, false); }

    private void big(DrawContext c, String s, int x, int y, float k, int color) {
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(k, k, 1);
        label(c, s, 0, 0, color);
        c.getMatrices().pop();
    }

    private void button(DrawContext c, String s, int x, int y, int w, Action a) {
        Draw.round(c, x, y, w, 19, 5, Draw.accent(0x66));
        label(c, s, x + (w - textRenderer.getWidth(s)) / 2, y + 6, 0xFFFFFFFF);
        areas.add(new Area(x, y, w, 19, a));
    }

    private void toggle(DrawContext c, String s, BooleanSupplier value, Runnable flip) {
        boolean on = value.getAsBoolean();
        label(c, s, 136, rowY + 4, 0xFFFFFFFF);
        Draw.round(c, 300, rowY + 1, 26, 13, 7, on ? Draw.accent(0xFF) : 0xFF3A2A50);
        Draw.round(c, on ? 314 : 301, rowY + 2, 11, 11, 6, 0xFFFFFFFF);
        areas.add(new Area(130, rowY, 200, 18, x -> flip.run()));
        rowY += 20;
    }

    private void choice(DrawContext c, String s, Action a) {
        button(c, "< " + s + " >", 136, rowY, 188, a);
        rowY += 24;
    }

    private void slider(DrawContext c, String s, int value, java.util.function.IntConsumer set) {
        label(c, s + ": " + value + "%", 136, rowY, 0xFFFFFFFF);
        Draw.round(c, 136, rowY + 13, 188, 4, 2, 0xFF3A2A50);
        Draw.round(c, 136, rowY + 13, 188 * value / 100, 4, 2, Draw.accent(0xFF));
        Draw.round(c, 132 + 188 * value / 100, rowY + 11, 8, 8, 4, 0xFFE9D5FF);
        areas.add(new Area(136, rowY + 9, 189, 12,
                x -> set.accept((int) Math.max(0, Math.min(100, (x - 136) * 100 / 188)))));
        rowY += 28;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        double x = (mx - ox) / scale, y = (my - oy) / scale;
        for (Area a : areas) {
            if (b == 0 && a.has(x, y)) {
                dragging = a.h() == 12 ? a : null;
                a.action().run(x);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragging == null) return false;
        dragging.action().run((mx - ox) / scale);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int b) {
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
