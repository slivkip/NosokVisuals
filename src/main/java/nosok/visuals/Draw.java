package nosok.visuals;

import net.minecraft.client.gui.DrawContext;

public class Draw {
    private static final int[] ACCENTS = {0x8B2CFF, 0x2C8BFF, 0xFF2C8B, 0x22C976};
    public static int accent(int alpha) { return alpha << 24 | ACCENTS[Math.floorMod(NosokVisuals.cfg.accent, ACCENTS.length)]; }

    public static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius * NosokVisuals.cfg.rounding / 100, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int in = r - (int) Math.round(Math.sqrt(r * r - d * d));
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        if (NosokVisuals.cfg.glow) round(c, x - 2, y - 2, w + 4, h + 4, 9, accent(0x33));
        round(c, x - 1, y - 1, w + 2, h + 2, 8, accent(0x99));
        round(c, x, y, w, h, 7, 0xF0120820);
    }
}
