package nosok.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.ChatScreen;

public class HudEditor {
    private static String held;
    private static int offX, offY;

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof ChatScreen)) return;
            held = null;
            ScreenMouseEvents.allowMouseClick(screen).register((s, x, y, button) -> {
                if (button != 0) return true;
                for (var e : Hud.boxes.entrySet()) {
                    int[] b = e.getValue();
                    if (x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3]) {
                        held = e.getKey();
                        offX = (int) x - b[0];
                        offY = (int) y - b[1];
                        return false;
                    }
                }
                return true;
            });
            ScreenMouseEvents.afterMouseRelease(screen).register((s, x, y, button) -> {
                if (held == null) return;
                NosokVisuals.cfg.pos.put(held, new int[]{(int) x - offX, (int) y - offY});
                held = null;
                NosokVisuals.cfg.save();
            });
            ScreenEvents.remove(screen).register(s -> {
                held = null;
                NosokVisuals.cfg.save();
            });
            ScreenEvents.afterRender(screen).register((s, c, mx, my, delta) -> {
                if (held != null) NosokVisuals.cfg.pos.put(held, new int[]{mx - offX, my - offY});
                for (int[] b : Hud.boxes.values()) c.drawBorder(b[0], b[1], b[2], b[3], Draw.accent(0xFF));
            });
        });
    }
}
