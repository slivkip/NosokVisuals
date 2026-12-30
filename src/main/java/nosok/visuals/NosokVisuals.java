package nosok.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class NosokVisuals implements ClientModInitializer {
    public static Config cfg;

    @Override
    public void onInitializeClient() {
        cfg = Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nosokvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.nosokvisuals"));
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nosokvisuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.nosokvisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> Features.tick(mc, InputUtil.isKeyPressed(
                mc.getWindow().getHandle(), KeyBindingHelper.getBoundKeyOf(zoom).getCode())));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new MenuScreen());
        });
        KeyBinding add = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nosokvisuals.add", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.nosokvisuals"));
        KeyBinding del = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nosokvisuals.del", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.nosokvisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (add.wasPressed()) {
                if (mc.player == null || cfg.points.size() >= 8) continue;
                Config.Point p = new Config.Point();
                p.x = mc.player.getBlockX(); p.y = mc.player.getBlockY(); p.z = mc.player.getBlockZ();
                p.dim = mc.world.getRegistryKey().getValue().toString();
                cfg.points.add(p);
                cfg.save();
            }
            while (del.wasPressed()) {
                if (!cfg.points.isEmpty()) cfg.points.remove(cfg.points.size() - 1);
                cfg.save();
            }
        });
        HudEditor.register();
        Effects.register();
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            Features.frame(net.minecraft.client.MinecraftClient.getInstance());
            Hud.render(ctx);
        });
    }
}
