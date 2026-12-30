package nosok.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;

public class Effects {
    private static boolean wasOnGround;
    private static LivingEntity last;
    private static int timer;

    static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            Config cfg = NosokVisuals.cfg;
            if (!world.isClient || !cfg.enabled || !(entity instanceof LivingEntity target)) return ActionResult.PASS;
            last = target;
            timer = 60;
            if (cfg.hitFx) {
                for (int i = 0; i < 8; i++) {
                    MinecraftClient.getInstance().particleManager.addParticle(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.6), target.getZ(),
                            Math.random() - 0.5, Math.random() * 0.5, Math.random() - 0.5);
                }
            }
            if (cfg.hitSound) MinecraftClient.getInstance().getSoundManager().play(
                    net.minecraft.client.sound.PositionedSoundInstance.master(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.6f, 0.7f));
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(Effects::tick);
    }

    private static void tick(MinecraftClient mc) {
        Config cfg = NosokVisuals.cfg;
        var p = mc.player;
        if (p == null || mc.world == null || !cfg.enabled || mc.isPaused()) return;

        if (cfg.jumpFx && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24;
                mc.particleManager.addParticle(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.1, p.getZ(),
                        Math.cos(a) * 0.15, 0, Math.sin(a) * 0.15);
            }
        }
        wasOnGround = p.isOnGround();

        if (cfg.trail && (p.getX() != p.prevX || p.getZ() != p.prevZ))
            mc.particleManager.addParticle(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0, 0);

        if (last != null) {
            if (cfg.killFx && (last.isDead() || last.getHealth() <= 0)) {
                for (int i = 0; i < 30; i++) {
                    mc.particleManager.addParticle(ParticleTypes.TOTEM_OF_UNDYING, last.getX(), last.getBodyY(0.5), last.getZ(),
                            Math.random() - 0.5, Math.random() - 0.2, Math.random() - 0.5);
                }
                last = null;
            } else if (--timer <= 0) last = null;
        }

        if (cfg.autoRespawn && p.isDead()) {
            p.requestRespawn();
            mc.setScreen(null);
        }
    }
}
