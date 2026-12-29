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
        ClientTickEvents.END_CLIENT_TICK.register(mc -> Features.tick(mc, zoom.isPressed()));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new MenuScreen());
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> Hud.render(ctx));
    }
}
