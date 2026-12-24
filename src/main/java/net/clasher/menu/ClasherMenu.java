package net.clasher.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.TitleScreen;

public class ClasherMenu implements ClientModInitializer {
    /** Put your server address here. */
    public static final String SERVER_IP = "play.clashernetwork.fun";

    @Override
    public void onInitializeClient() {
        // Swap the vanilla title screen for ours whenever it appears.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.screen != null && client.screen.getClass() == TitleScreen.class) {
                client.setScreen(new HomeScreen());
            }
        });
    }
}
