package net.clasher.menu;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerSkinWidget;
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

        int h = Math.min(140, height / 2);
        PlayerSkinWidget model = new PlayerSkinWidget(h * 2 / 3, h, minecraft.getEntityModels(), playerSkin);
        model.setPosition(width / 2 - h / 3, height * 3 / 4 - h);
        addRenderableWidget(model);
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
        Scene.draw(g, width, height);
        drawLogo(g);
        drawOwner(g);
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

    /** Sitting figure built from the flat parts of a 64x64 skin. */
    private void drawOwner(GuiGraphics g) {
        Identifier skin = minecraft.getResourceManager().getResource(OWNER).isPresent()
                ? OWNER : playerSkin.get().body().texturePath();
        float scale = Math.max(2, height / 90);
        float breathe = (float) Math.sin(System.currentTimeMillis() / 700.0) * 0.3f;

        g.pose().pushMatrix();
        g.pose().translate(width * 0.82f, height * 3 / 4f);
        g.pose().scale(scale, scale);

        // Legs, turned to stretch toward the fire.
        g.pose().pushMatrix();
        g.pose().translate(2, -4);
        g.pose().rotate((float) Math.PI / 2);
        part(g, skin, 0, 0, 4, 20, 4, 12);
        part(g, skin, 0, 0, 4, 36, 4, 12);     // trouser layer
        g.pose().popMatrix();

        g.pose().translate(0, breathe);
        part(g, skin, -4, -14, 20, 20, 8, 12);   // body
        part(g, skin, -8, -14, 44, 20, 4, 12);   // right arm
        part(g, skin, 4, -14, 36, 52, 4, 12);    // left arm
        part(g, skin, -4, -14, 20, 36, 8, 12);   // jacket layer
        part(g, skin, -8, -14, 44, 36, 4, 12);   // right sleeve
        part(g, skin, 4, -14, 52, 52, 4, 12);    // left sleeve
        part(g, skin, -4, -22, 8, 8, 8, 8);      // head
        part(g, skin, -4, -22, 40, 8, 8, 8);     // hat layer
        g.pose().popMatrix();

        g.drawCenteredString(font, "SatyamGamer911", (int) (width * 0.82f),
                (int) (height * 3 / 4f - 25 * scale) - 8, 0xFFFFFFFF);
    }

    private void part(GuiGraphics g, Identifier skin, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, skin, x, y, u, v, w, h, w, h, 64, 64);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
