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
    private static final int W = 420, H = 270;
    private static final String[] TABS = {"HUD", "Visuals", "Utilities", "Эффекты", "Инфо", "Настройки"};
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
    private long clicked;
    private int clickX, clickY;
    private long closing, switched = System.currentTimeMillis();

    private interface Action { void run(double x); }
    private record Area(int x, int y, int w, int h, boolean slider, Action action) {
        boolean has(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    public MenuScreen() { super(Text.literal("NosokVisuals")); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        areas.clear();
        long now = System.currentTimeMillis();
        step = cfg.animations ? 1 - (float) Math.exp(-(now - last) / 70.0) : 1;
        last = now;
        scale = Math.min(1f, Math.min(width / (W + 10f), height / (H + 10f)));
        ox = (width - W * scale) / 2;
        oy = (height - H * scale) / 2;
        float t = cfg.animations ? Math.min(1, (now - opened) / 280f) : 1;
        if (closing > 0) t = Math.max(0, 1 - (now - closing) / 180f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        // лёгкий «отскок» при открытии
        float u = t - 1;
        float zoom = closing > 0 ? 0.85f + 0.15f * ease : 0.85f + 0.15f * (1 + 2.7f * u * u * u + 1.7f * u * u);
        mx = (int) ((mouseX - ox) / scale);
        my = (int) ((mouseY - oy) / scale);
        c.fill(0, 0, width, height, (int) (0xC0 * ease) << 24 | 0x0A0414);

        if (cfg.animations) {
            for (int i = 0; i < 45; i++) {
                int x = Math.floorMod(i * 97 + (int) (Math.sin(now / 900.0 + i) * 12), Math.max(1, width));
                int y = height - (int) ((now / (25 + i % 7 * 6) + i * 53L) % Math.max(1, height));
                int a = (int) ((90 + 80 * Math.sin(now / 300.0 + i * 2)) * ease);
                int size = i % 6 == 0 ? 2 : 1;
                c.fill(x, y, x + size, y + size, Draw.accent(Math.max(10, a)));
                if (size == 2) {
                    c.fill(x - 2, y, x + 4, y + 1, Draw.accent(Math.max(10, a / 3)));
                    c.fill(x, y - 2, x + 1, y + 4, Draw.accent(Math.max(10, a / 3)));
                }
            }
        }

        c.getMatrices().push();
        c.getMatrices().translate(width / 2f, height / 2f + (1 - ease) * 20, 0);
        c.getMatrices().scale(scale * zoom, scale * zoom, 1);
        c.getMatrices().translate(-W / 2f, -H / 2f, 0);

        float pulse = cfg.animations ? (float) (Math.sin(now / 500.0) + 1) / 2 : 0;
        Draw.panel(c, 2, 4, 36, 36);
        if (cfg.glow) Draw.round(c, 2, 4, 36, 36, 7, Draw.accent((int) (pulse * 0x66)));
        big(c, "N", 12, 12, 3, Draw.accent(0xFF));
        big(c, "nosok", 48, 8, 2, 0xFFFFFFFF);
        int lx = 48 + textRenderer.getWidth("nosok") * 2;
        for (int i = 0; i < 7; i++) {
            String letter = "visuals".substring(i, i + 1);
            float wave = cfg.animations ? (float) Math.max(0, Math.sin(now / 250.0 - i * 0.7)) : 0;
            big(c, letter, lx, 8 - Math.round(wave * 2), 2, Draw.accent(0xFF));
            if (wave > 0.05f) big(c, letter, lx, 8 - Math.round(wave * 2), 2, (int) (wave * 150) << 24 | 0xFFFFFF);
            lx += textRenderer.getWidth(letter) * 2;
        }
        label(c, "Настройки визуального мода", 48, 30, 0xFFA78BCB);
        label(c, "1.21.4 • Fabric", 336, 16, 0xFFD8B8FF);

        Draw.panel(c, 0, 52, 100, 218);
        float sel = smooth("sel", tab);
        Draw.round(c, 4, 58 + Math.round(sel * 24), 92, 21, 6, Draw.accent(0xDD));
        for (int i = 0; i < TABS.length; i++) {
            int y = 58 + i * 24, n = i;
            float h = smooth("tab" + i, mx >= 4 && mx < 96 && my >= y && my < y + 21 ? 1 : 0);
            if (h > 0.02f && i != tab) Draw.round(c, 4, y, 92, 21, 6, Draw.accent((int) (h * 0x55)));
            label(c, TABS[i], 10 + Math.round(h * 3), y + 7, 0xFFFFFFFF);
            areas.add(new Area(4, y, 92, 21, false, x -> {
                if (tab != n) switched = System.currentTimeMillis();
                tab = n;
            }));
        }
        button(c, "← Назад", 6, 218, 88, a -> close());

        String name = cfg.streamer ? "Игрок" : client.getSession().getUsername();
        if (client.player != null && !cfg.streamer) PlayerSkinDrawer.draw(c, client.player.getSkinTextures(), 6, H - 24, 16);
        label(c, textRenderer.trimToWidth(name, 70), 26, H - 20, 0xFFFFFFFF);

        Draw.panel(c, 106, 52, 314, 218);
        label(c, TABS[tab], 114, 62, 0xFFE9D5FF);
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
                card(c, "Биом", "", () -> cfg.biome, () -> cfg.biome ^= true);
                card(c, "Компас", "", () -> cfg.compass, () -> cfg.compass ^= true);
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
                card(c, "Плавный взмах", "", () -> cfg.swing, () -> cfg.swing ^= true);
                card(c, "Мало HP", "", () -> cfg.lowHp, () -> cfg.lowHp ^= true);
                card(c, "Свечение", "Рамка меню", () -> cfg.glow, () -> cfg.glow ^= true);
            }
            case 2 -> {
                card(c, "Zoom", "Держи C", () -> cfg.zoom, () -> cfg.zoom ^= true);
                card(c, "Auto Sprint", "Бег без Ctrl", () -> cfg.sprint, () -> cfg.sprint ^= true);
                card(c, "Armor Alert", "Броня ломается", () -> cfg.armorWarn, () -> cfg.armorWarn ^= true);
                card(c, "Метки", "B - да, N - нет", () -> cfg.waypoints, () -> cfg.waypoints ^= true);
                card(c, "Тотемы", "", () -> cfg.totems, () -> cfg.totems ^= true);
                card(c, "Сессия", "", () -> cfg.session, () -> cfg.session ^= true);
                card(c, "Память", "", () -> cfg.memory, () -> cfg.memory ^= true);
                card(c, "Весь мод", "HUD и функции", () -> cfg.enabled, () -> cfg.enabled ^= true);
            }
            case 3 -> {
                card(c, "Прыжок", "", () -> cfg.jumpFx, () -> cfg.jumpFx ^= true);
                card(c, "След", "", () -> cfg.trail, () -> cfg.trail ^= true);
                card(c, "Частицы удара", "", () -> cfg.hitFx, () -> cfg.hitFx ^= true);
                card(c, "Звук удара", "", () -> cfg.hitSound, () -> cfg.hitSound ^= true);
                card(c, "Эффект убийства", "", () -> cfg.killFx, () -> cfg.killFx ^= true);
                card(c, "Авто-респавн", "", () -> cfg.autoRespawn, () -> cfg.autoRespawn ^= true);
            }
            case 4 -> {
                card(c, "Угол взгляда", "", () -> cfg.angle, () -> cfg.angle ^= true);
                card(c, "Чанк", "", () -> cfg.chunk, () -> cfg.chunk ^= true);
                card(c, "Игровое время", "", () -> cfg.gameTime, () -> cfg.gameTime ^= true);
                card(c, "Номер дня", "", () -> cfg.day, () -> cfg.day ^= true);
                card(c, "Уровень света", "", () -> cfg.light, () -> cfg.light ^= true);
                card(c, "Блок в прицеле", "", () -> cfg.block, () -> cfg.block ^= true);
                card(c, "Предмет в руке", "", () -> cfg.held, () -> cfg.held ^= true);
                card(c, "Стрелы", "", () -> cfg.arrows, () -> cfg.arrows ^= true);
                card(c, "Свободные слоты", "", () -> cfg.slots, () -> cfg.slots ^= true);
                card(c, "Погода", "", () -> cfg.weather, () -> cfg.weather ^= true);
                card(c, "Опыт", "", () -> cfg.xp, () -> cfg.xp ^= true);
                card(c, "Сытость", "", () -> cfg.food, () -> cfg.food ^= true);
            }
            default -> {
                Draw.round(c, 112, 78, 302, 20, 6, Draw.accent(0x77));
                label(c, "Цвет: " + COLORS[Math.floorMod(cfg.accent, 4)] + "  >", 120, 84, 0xFFFFFFFF);
                areas.add(new Area(112, 78, 302, 20, false, x -> cfg.accent = (cfg.accent + 1) % 4));
                slider(c, "Прозрачность фона HUD", 112, cfg.opacity, v -> cfg.opacity = v);
                slider(c, "Скругление", 146, cfg.rounding, v -> cfg.rounding = v);
                for (int i = 0; i < 3; i++) {
                    int n = i + 1, x = 114 + i * 101;
                    button(c, "Сохранить " + n, x, 184, 94, a -> notice(cfg.saveSlot(n) ? "Конфиг " + n + " сохранён" : "Не удалось сохранить конфиг " + n));
                    button(c, "Загрузить " + n, x, 208, 94, a -> {
                        Config l = Config.loadSlot(n);
                        if (l == null) {
                            notice("Слот " + n + " пуст или не читается");
                            return;
                        }
                        l.points = cfg.points;
                        NosokVisuals.cfg = l;
                        l.save();
                        client.setScreen(new MenuScreen());
                        notice("Конфиг " + n + " загружен");
                    });
                }
                button(c, "Сбросить позиции HUD", 114, 236, 298, a -> cfg.pos.clear());
            }
        }
        float r = (now - clicked) / 350f;
        if (cfg.animations && r < 1) {
            int radius = 3 + (int) (r * 18), color = Draw.accent((int) ((1 - r) * 255));
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                int x = clickX + (int) Math.round(Math.cos(a) * radius), y = clickY + (int) Math.round(Math.sin(a) * radius);
                c.fill(x, y, x + 1, y + 1, color);
            }
        }
        c.getMatrices().pop();
        if (closing > 0 && t <= 0) super.close();
    }

    private void big(DrawContext c, String text, int x, int y, float k, int color) {
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(k, k, 1);
        label(c, text, 0, 0, color);
        c.getMatrices().pop();
    }

    private static void notice(String message) {
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        net.minecraft.client.toast.SystemToast.show(mc.getToastManager(),
                net.minecraft.client.toast.SystemToast.Type.PERIODIC_NOTIFICATION,
                Text.literal("NosokVisuals"), Text.literal(message));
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
        int x = 110 + (index % 2) * 154, y = 76 + (index / 2) * 30;
        float in = cfg.animations ? Math.max(0, Math.min(1, (System.currentTimeMillis() - switched - index * 30) / 220f)) : 1;
        index++;
        if (in <= 0) return;
        int dx = Math.round((1 - in) * (1 - in) * 30);
        float h = smooth("h" + title, mx >= x && mx < x + 152 && my >= y && my < y + 26 ? 1 : 0);
        Draw.round(c, x + dx, y, 152, 26, 6, 0xFF1C102E);
        if (h > 0.02f) Draw.round(c, x + dx, y, 152, 26, 6, Draw.accent((int) (h * 0x44)));
        label(c, textRenderer.trimToWidth(title, 116), x + dx + 6, y + 9, 0xFFFFFFFF);
        float p = smooth(title, value.getAsBoolean() ? 1 : 0);
        Draw.round(c, x + dx + 124, y + 7, 23, 12, 6, 0xFF3A2A50);
        if (p > 0.02f) Draw.round(c, x + dx + 124, y + 7, 23, 12, 6, Draw.accent((int) (p * 255)));
        Draw.round(c, x + dx + 125 + Math.round(11 * p), y + 8, 10, 10, 5, 0xFFFFFFFF);
        areas.add(new Area(x, y, 152, 26, false, a -> flip.run()));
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
        if (closing > 0) return true;
        for (Area a : areas) {
            if (b == 0 && a.has(x, y)) {
                clicked = System.currentTimeMillis();
                clickX = (int) x;
                clickY = (int) y;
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
        NosokVisuals.cfg.save();
        if (!NosokVisuals.cfg.animations) super.close();
        else if (closing == 0) closing = System.currentTimeMillis();
    }

    @Override
    public boolean shouldPause() { return false; }
}
