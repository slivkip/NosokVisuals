package nosok.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Features {
    private static int oldFov = -1;
    private static float fov;
    private static long last;
    static boolean zoomKey;

    static void frame(MinecraftClient mc) {
        Config cfg = NosokVisuals.cfg;
        long now = System.currentTimeMillis();
        float step = cfg.animations ? 1 - (float) Math.exp(-(now - last) / 60.0) : 1;
        last = now;
        boolean zoom = cfg.enabled && cfg.zoom && zoomKey && mc.currentScreen == null;
        if (!zoom && oldFov < 0) return;
        if (oldFov < 0) {
            oldFov = mc.options.getFov().getValue();
            fov = oldFov;
        }
        float goal = zoom ? 30 : oldFov;
        fov += (goal - fov) * step;
        mc.options.getFov().setValue(Math.round(fov));
        if (!zoom && Math.abs(fov - oldFov) < 0.5f) {
            mc.options.getFov().setValue(oldFov);
            oldFov = -1;
        }
    }
    private static boolean sprinting, lit;

    static void tick(MinecraftClient mc, boolean key) {
        Config cfg = NosokVisuals.cfg;
        zoomKey = key;
        if (mc.player == null) return;

        boolean sprint = cfg.enabled && cfg.sprint && mc.currentScreen == null;
        if (sprint) mc.options.sprintKey.setPressed(true);
        else if (sprinting) mc.options.sprintKey.setPressed(false);
        sprinting = sprint;

        if (cfg.enabled && cfg.fullbright) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
                lit = true;
            }
        } else if (lit) {
            var fx = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (fx != null && fx.isInfinite()) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            lit = false;
        }
    }
}
