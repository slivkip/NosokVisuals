package nosok.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Features {
    private static int oldFov = -1;
    private static boolean sprinting, lit;

    static void tick(MinecraftClient mc, boolean zoomKey) {
        Config cfg = NosokVisuals.cfg;
        boolean zoom = cfg.enabled && cfg.zoom && zoomKey && mc.currentScreen == null;
        if (zoom && oldFov < 0) {
            oldFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        } else if (!zoom && oldFov >= 0) {
            mc.options.getFov().setValue(oldFov);
            oldFov = -1;
        }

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
