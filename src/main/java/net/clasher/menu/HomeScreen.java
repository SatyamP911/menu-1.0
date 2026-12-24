package net.clasher.menu;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

public class HomeScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("clasher", "textures/gui/logo.png");
    private static final Identifier OWNER = Identifier.fromNamespaceAndPath("clasher", "textures/gui/owner_skin.png");

    private final Scene scene = new Scene();
    private Supplier<PlayerSkin> playerSkin;

    public HomeScreen() {
        super(Component.literal("Clasher Network"));
    }

    @Override
    protected void init() {
        playerSkin = minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false);

        int w = Math.min(130, width / 4);
        int y = height / 2 - 60;
        addButton(Component.literal("Join Clasher"), y, w, this::joinServer);
        addButton(Component.translatable("menu.singleplayer"), y + 24, w,
                () -> minecraft.setScreen(new SelectWorldScreen(this)));
        addButton(Component.translatable("menu.multiplayer"), y + 48, w,
                () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        addButton(Component.translatable("menu.options"), y + 72, w,
                () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        addButton(Component.translatable("menu.quit"), y + 96, w, minecraft::stop);
    }

    private void addButton(Component label, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(label, b -> action.run()).bounds(16, y, w, 20).build());
    }

    private void joinServer() {
        ServerData data = new ServerData("Clasher Network", ClasherMenu.SERVER_IP, ServerData.Type.OTHER);
        ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(data.ip), data, false, null);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Identifier mine = playerSkin.get().body().texturePath();
        Identifier owner = minecraft.getResourceManager().getResource(OWNER).isPresent() ? OWNER : mine;
        scene.draw(g, font, width, height, mine, owner, minecraft.getUser().getName());
        drawLogo(g);
        g.drawString(font, "Copyright Mojang AB. Do not distribute!", 4, height - 10, 0xFFFFFFFF);
    }

    private void drawLogo(GuiGraphics g) {
        // logo.png should be 512x256 with a transparent background.
        if (minecraft.getResourceManager().getResource(LOGO).isPresent()) {
            g.blit(RenderPipelines.GUI_TEXTURED, LOGO, width / 2 - 80, 8, 0, 0, 160, 80, 512, 256, 512, 256);
        } else {
            g.pose().pushMatrix();
            g.pose().translate(width / 2f, 24);
            g.pose().scale(2.5f, 2.5f);
            g.drawCenteredString(font, "CLASHER NETWORK", 0, 0, 0xFFFFD54F);
            g.pose().popMatrix();
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
