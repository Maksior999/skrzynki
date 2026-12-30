package pl.skrzynki;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class SkrzynkiClient implements ClientModInitializer {
    private static final int TICKS_PER_REWARD = 20 * 60 * 5; // 5 minut
    private static final int MAX_REWARD = 10;           // losowo od 1 do 10
    private static final Random RANDOM = new Random();

    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.skrzynki.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) client.setScreen(new CaseScreen());

            ServerData server = client.getCurrentServer();
            if (client.level == null || server == null || server.isLan()) return;

            Data data = Data.INSTANCE;
            if (++data.ticks >= TICKS_PER_REWARD) {
                data.ticks = 0;
                int reward = 1 + RANDOM.nextInt(MAX_REWARD);
                data.points += reward;
                if (client.player != null) {
                    client.player.displayClientMessage(Component.literal("Skrzynki: +" + reward + " pkt"), true);
                }
                data.save();
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("skrzynki", "points"), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.options.hideGui || !Data.INSTANCE.showHud) return;
            graphics.drawString(client.font, "Punkty: " + Data.INSTANCE.points, 6, 6, 0xFFFFCC33);
        });
    }
}
