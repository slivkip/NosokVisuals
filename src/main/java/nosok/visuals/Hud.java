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
        if (!cfg.enabled || mc.player == null || mc.options.hudHidden) return;
        line = 6;
        if (cfg.fps) text(c, "FPS: " + mc.getCurrentFps());
        if (cfg.ping && mc.getNetworkHandler() != null) {
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) text(c, "Пинг: " + e.getLatency() + " мс");
        }
        if (cfg.coords) text(c, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " "
                + mc.player.getBlockZ() + " (" + mc.player.getHorizontalFacing().asString() + ")");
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
            int y = line + 4;
            key(c, "W", 28, y, 20, o.forwardKey.isPressed());
            key(c, "A", 6, y + 22, 20, o.leftKey.isPressed());
            key(c, "S", 28, y + 22, 20, o.backKey.isPressed());
            key(c, "D", 50, y + 22, 20, o.rightKey.isPressed());
            key(c, "SPACE", 6, y + 44, 64, o.jumpKey.isPressed());
        }
        if (cfg.armor) {
            int y = c.getScaledWindowHeight() - 90;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack item = mc.player.getEquippedStack(s);
                if (!item.isEmpty()) {
                    c.drawItem(item, 6, y);
                    c.drawStackOverlay(mc.textRenderer, item, 6, y);
                    if (item.isDamageable())
                        c.drawText(mc.textRenderer, String.valueOf(item.getMaxDamage() - item.getDamage()), 25, y + 5, 0xFFFFFFFF, true);
                }
                y += 18;
            }
        }
    }

    private static void text(DrawContext c, String s) {
        var tr = MinecraftClient.getInstance().textRenderer;
        if (NosokVisuals.cfg.niceHud) {
            int a = NosokVisuals.cfg.opacity * 255 / 100;
            Draw.round(c, 6, line, tr.getWidth(s) + 12, 15, 5, a << 24 | 0x160A28);
            c.fill(8, line + 4, 10, line + 11, Draw.accent(0xFF));
        }
        c.drawText(tr, s, 13, line + 4, 0xFFFFFFFF, true);
        line += 17;
    }

    private static void key(DrawContext c, String s, int x, int y, int w, boolean on) {
        var tr = MinecraftClient.getInstance().textRenderer;
        Draw.round(c, x, y, w, 20, 5, on ? Draw.accent(0xEE) : 0xAA160A28);
        c.drawText(tr, s, x + (w - tr.getWidth(s)) / 2, y + 6, 0xFFFFFFFF, false);
    }
}
