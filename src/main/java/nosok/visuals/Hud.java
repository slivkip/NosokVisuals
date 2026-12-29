package nosok.visuals;

import java.time.LocalTime;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class Hud {
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;
    private static int line;

    static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config cfg = NosokVisuals.cfg;
        boxes.clear();
        if (!cfg.enabled || mc.player == null || mc.options.hudHidden) return;
        line = 6;
        if (cfg.mark) {
            int[] p = place("mark", 6, line, 90, 17);
            Draw.round(c, p[0], p[1], 90, 17, 6, 0xDD160A28);
            c.drawText(mc.textRenderer, "NosokVisuals", p[0] + 10, p[1] + 5, Draw.accent(0xFF), true);
            line += 20;
        }
        if (cfg.fps) text(c, "FPS: " + mc.getCurrentFps());
        if (cfg.ping && mc.getNetworkHandler() != null) {
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) text(c, "Пинг: " + e.getLatency() + " мс");
        }
        if (cfg.coords && !cfg.streamer) text(c, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " "
                + mc.player.getBlockZ() + " (" + mc.player.getHorizontalFacing().asString() + ")");
        if (cfg.speed) {
            double dx = mc.player.getX() - mc.player.prevX, dz = mc.player.getZ() - mc.player.prevZ;
            text(c, String.format("Скорость: %.1f бл/с", Math.sqrt(dx * dx + dz * dz) * 20));
        }
        if (cfg.potions) {
            for (var fx : mc.player.getStatusEffects()) {
                if (fx.isInfinite()) continue;
                int sec = fx.getDuration() / 20;
                text(c, fx.getEffectType().value().getName().getString() + " " + (fx.getAmplifier() + 1)
                        + " - " + sec / 60 + ":" + String.format("%02d", sec % 60));
            }
        }
        if (cfg.clock) text(c, LocalTime.now().toString().substring(0, 5));

        long now = System.currentTimeMillis();
        boolean down = mc.currentScreen == null
                && GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        if (cfg.cps) text(c, "CPS: " + clicks.size());

        if (cfg.keys) {
            var o = mc.options;
            int[] p = place("keys", 6, line + 4, 64, 64);
            int x = p[0], y = p[1];
            key(c, "W", x + 22, y, 20, o.forwardKey.isPressed());
            key(c, "A", x, y + 22, 20, o.leftKey.isPressed());
            key(c, "S", x + 22, y + 22, 20, o.backKey.isPressed());
            key(c, "D", x + 44, y + 22, 20, o.rightKey.isPressed());
            key(c, "SPACE", x, y + 44, 64, o.jumpKey.isPressed());
        }
        int cx = c.getScaledWindowWidth() / 2, cy = c.getScaledWindowHeight() / 2;
        if (cfg.crosshair) {
            int col = Draw.accent(0xFF);
            c.fill(cx - 8, cy, cx - 3, cy + 1, col);
            c.fill(cx + 4, cy, cx + 9, cy + 1, col);
            c.fill(cx, cy - 8, cx + 1, cy - 3, col);
            c.fill(cx, cy + 4, cx + 1, cy + 9, col);
        }
        if (cfg.target && mc.targetedEntity instanceof net.minecraft.entity.LivingEntity e) {
            Draw.round(c, cx + 14, cy + 8, 120, 30, 6, 0xDD160A28);
            c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(e.getName().getString(), 108), cx + 20, cy + 13, 0xFFFFFFFF, false);
            c.fill(cx + 20, cy + 27, cx + 128, cy + 31, 0xFF3A2A50);
            int hp = (int) (108 * Math.min(1, e.getHealth() / e.getMaxHealth()));
            c.fill(cx + 20, cy + 27, cx + 20 + hp, cy + 31, Draw.accent(0xFF));
        }
        if (cfg.armorWarn) {
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack item = mc.player.getEquippedStack(s);
                if (item.isDamageable() && item.getMaxDamage() - item.getDamage() < item.getMaxDamage() / 10) {
                    c.drawCenteredTextWithShadow(mc.textRenderer, "Броня почти сломана!", cx, cy - 40, 0xFFFF5555);
                    break;
                }
            }
        }
        if (cfg.inventory) {
            int[] p = place("inv", c.getScaledWindowWidth() - 170, 6, 164, 56);
            Draw.round(c, p[0], p[1], 164, 56, 6, cfg.opacity * 255 / 100 << 24 | 0x160A28);
            for (int i = 0; i < 27; i++) {
                ItemStack item = mc.player.getInventory().getStack(9 + i);
                int ix = p[0] + 2 + i % 9 * 18, iy = p[1] + 2 + i / 9 * 18;
                c.drawItem(item, ix, iy);
                c.drawStackOverlay(mc.textRenderer, item, ix, iy);
            }
        }
        if (cfg.waypoints && !cfg.streamer) {
            String dim = mc.world.getRegistryKey().getValue().toString();
            int n = 0;
            for (var w : cfg.points) {
                n++;
                if (!dim.equals(w.dim)) continue;
                double dx = w.x - mc.player.getX(), dz = w.z - mc.player.getZ();
                String s = "Метка " + n + ": " + w.x + " " + w.y + " " + w.z + " (" + (int) Math.sqrt(dx * dx + dz * dz) + " м)";
                int[] p = place("way" + n, c.getScaledWindowWidth() - mc.textRenderer.getWidth(s) - 8, 70 + n * 12, mc.textRenderer.getWidth(s), 10);
                c.drawText(mc.textRenderer, s, p[0], p[1], Draw.accent(0xFF), true);
            }
        }
        if (cfg.armor) {
            int[] p = place("armor", 6, c.getScaledWindowHeight() - 90, 40, 72);
            int y = p[1];
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack item = mc.player.getEquippedStack(s);
                if (!item.isEmpty()) {
                    c.drawItem(item, p[0], y);
                    c.drawStackOverlay(mc.textRenderer, item, p[0], y);
                    if (item.isDamageable())
                        c.drawText(mc.textRenderer, String.valueOf(item.getMaxDamage() - item.getDamage()), p[0] + 19, y + 5, 0xFFFFFFFF, true);
                }
                y += 18;
            }
        }
    }

    static final java.util.Map<String, int[]> boxes = new java.util.LinkedHashMap<>();

    static int[] place(String id, int x, int y, int w, int h) {
        int[] p = NosokVisuals.cfg.pos.getOrDefault(id, new int[]{x, y});
        boxes.put(id, new int[]{p[0], p[1], w, h});
        return p;
    }

    private static void text(DrawContext c, String s) {
        var tr = MinecraftClient.getInstance().textRenderer;
        String id = s.split("[: ]")[0];
        if (Character.isDigit(s.charAt(0))) id = "clock";
        else if (s.contains(" - ")) id = "fx" + line;
        int[] p = place(id, 6, line, tr.getWidth(s) + 12, 15);
        if (NosokVisuals.cfg.niceHud) {
            int a = NosokVisuals.cfg.opacity * 255 / 100;
            Draw.round(c, p[0], p[1], tr.getWidth(s) + 12, 15, 5, a << 24 | 0x160A28);
            c.fill(p[0] + 2, p[1] + 4, p[0] + 4, p[1] + 11, Draw.accent(0xFF));
        }
        c.drawText(tr, s, p[0] + 7, p[1] + 4, 0xFFFFFFFF, true);
        line += 17;
    }

    private static void key(DrawContext c, String s, int x, int y, int w, boolean on) {
        var tr = MinecraftClient.getInstance().textRenderer;
        Draw.round(c, x, y, w, 20, 5, on ? Draw.accent(0xEE) : 0xAA160A28);
        c.drawText(tr, s, x + (w - tr.getWidth(s)) / 2, y + 6, 0xFFFFFFFF, false);
    }
}
