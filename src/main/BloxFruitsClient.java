package com.nexusai.blox_fruits.client;

import com.nexusai.blox_fruits.CastPayload;
import com.nexusai.blox_fruits.SyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class BloxFruitsClient implements ClientModInitializer {
    private static final KeyBinding[] KEYS = new KeyBinding[4];

    @Override
    public void onInitializeClient() {
        int[] codes = {GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V};
        for (int i = 0; i < 4; i++) {
            KEYS[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.blox_fruits.skill" + (i + 1), InputUtil.Type.KEYSYM, codes[i], "category.blox_fruits"));
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (payload, ctx) -> {
            ClientState.fruitId = payload.fruitId();
            ClientState.level = payload.level();
            ClientState.xp = payload.xp();
            ClientState.need = payload.need();
            ClientState.wallet = payload.wallet();
        });

        HudRenderCallback.EVENT.register(FruitHud::render);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.reset());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            for (int i = 0; i < 4; i++) {
                final int slot = i;
                while (KEYS[slot].wasPressed()) {
                    if (client.currentScreen != null) continue;
                    if (ClientState.fruitId.isEmpty()) {
                        client.player.sendMessage(Text.literal("Once bir meyve ye! (Meyveye sag tikla)")
                                .formatted(Formatting.RED), true);
                    } else {
                        ClientPlayNetworking.send(new CastPayload(slot));
                    }
                }
            }
        });
    }
}
