package net.clasher.menu;

import com.mojang.realmsclient.RealmsMainScreen;
import java.util.function.Supplier;
import net.clasher.menu.mixin.SkinWidgetAccessor;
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

    private static final Identifier PHOTO = Identifier.fromNamespaceAndPath("clasher", "textures/gui/background.png");
    private final Scene scene = new Scene();
    private Supplier<PlayerSkin> playerSkin;

    public HomeScreen() {
        super(Component.literal("Clasher Network"));
    }

    @Override
    protected void init() {
        playerSkin = minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false);

        // Vanilla-style buttons, stacked on the left.
        int w = Math.min(160, width / 3);
        int y = height / 2 - 58;
        addButton(Component.literal("Clasher Network"), 16, y, w, this::joinServer);
        addButton(Component.translatable("menu.singleplayer"), 16, y + 24, w,
                () -> minecraft.setScreen(new SelectWorldScreen(this)));
        addButton(Component.translatable("menu.multiplayer"), 16, y + 48, w,
                () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        addButton(Component.translatable("menu.online"), 16, y + 72, w,
                () -> minecraft.setScreen(new RealmsMainScreen(this)));
        int half = (w - 4) / 2;
        addButton(Component.translatable("menu.options"), 16, y + 108, half,
                () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        addButton(Component.translatable("menu.quit"), 16 + w - half, y + 108, half, minecraft::stop);

        if (hasPhoto()) {
            int h = height * 2 / 5;
            PlayerSkinWidget model = new PlayerSkinWidget(h * 2 / 3, h, minecraft.getEntityModels(), playerSkin);
            model.setPosition(width * 46 / 100 - h / 3, height * 93 / 100 - h);
            faceForward(model);
            addRenderableWidget(model);
        }
    }

    private void addButton(Component label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(label, b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void joinServer() {
        minecraft.setScreen(new JoinScreen(this, playerSkin, () -> {
            ServerData data = new ServerData("Clasher Network", ClasherMenu.SERVER_IP, ServerData.Type.OTHER);
            ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(data.ip), data, false, null);
        }));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Identifier mine = playerSkin.get().body().texturePath();
        Identifier owner = minecraft.getResourceManager().getResource(OWNER).isPresent() ? OWNER : mine;
        if (hasPhoto()) {
            drawPhoto(g);
            drawShadow(g, width * 46 / 100, height * 912 / 1000, height / 14);
            g.drawCenteredString(font, minecraft.getUser().getName(), width * 46 / 100,
                    height * 93 / 100 - height * 2 / 5 - 10, 0xFFFFFFFF);
        } else {
            scene.draw(g, font, width, height, mine, owner, minecraft.getUser().getName());
        }
        drawLogo(g);
        g.drawString(font, "Copyright Mojang AB. Do not distribute!", 4, height - 10, 0xFFFFFFFF);
    }

    /** Holds a slight fixed turn for depth and ignores mouse dragging. */
    static void faceForward(PlayerSkinWidget model) {
        ((SkinWidgetAccessor) model).clasher$setRotationX(-4);
        ((SkinWidgetAccessor) model).clasher$setRotationY(18);
        model.active = false;
    }

    private boolean hasPhoto() {
        return minecraft.getResourceManager().getResource(PHOTO).isPresent();
    }

    /** The 16:9 background picture with a slow zoom and drift, snow and twinkling lights. */
    private void drawPhoto(GuiGraphics g) {
        long t = System.currentTimeMillis();
        float zoom = 1.06f + 0.03f * (float) Math.sin(t / 7000.0);
        int w = (int) (Math.max(width, height * 16 / 9f) * zoom);
        int h = w * 9 / 16;
        float x = (width - w) / 2f + (float) Math.sin(t / 9000.0) * width * 0.012f;
        g.pose().pushMatrix();
        g.pose().translate(x, (height - h) / 2f);
        g.blit(RenderPipelines.GUI_TEXTURED, PHOTO, 0, 0, 0, 0, w, h, w, h, w, h);
        // Drawn in picture coordinates (w by h), so effects stay lined up while it moves.
        for (int i = 0; i < 110; i++) { // snow, only behind the windows
            int sx = (int) (w * 0.14f) + (i * 137) % (int) (w * 0.83f);
            int sy = (int) (h * 0.11f) + (int) ((i * 71 + t / (30 + i % 3 * 12)) % (int) (h * 0.64f));
            if (sx > w * 0.65f && sx < w * 0.89f && sy > h * 0.14f) continue; // keep off the tree
            g.fill(sx, sy, sx + 1 + i % 2, sy + 1 + i % 2, 0x99FFFFFF);
        }
        // Tree lights, as positions on the 1280x720 picture.
        int[][] lights = {{948, 216}, {983, 209}, {1030, 214}, {927, 297}, {977, 292}, {1035, 292},
                {893, 378}, {935, 378}, {1016, 376}, {1083, 378}, {967, 458}, {1076, 458}, {905, 535}, {1030, 540}};
        for (int i = 0; i < lights.length; i++) {
            int alpha = (int) (45 + 45 * Math.sin(t / 350.0 + i * 1.9));
            int lx = lights[i][0] * w / 1280, ly = lights[i][1] * h / 720, r = Math.max(2, w / 160);
            g.fill(lx - r, ly - r, lx + r, ly + r, alpha / 2 << 24 | 0xFFE9A0);
            g.fill(lx - r / 2, ly - r / 2, lx + r / 2, ly + r / 2, alpha << 24 | 0xFFF4C8);
        }
        g.pose().popMatrix();
    }

    /** Soft oval on the floor, built from stacked see-through rows. */
    private void drawShadow(GuiGraphics g, int cx, int cy, int radius) {
        for (int ring = 0; ring < 4; ring++) {
            float rx = radius * (1f - ring * 0.18f), ry = rx * 0.24f;
            for (int dy = (int) -ry; dy <= (int) ry; dy++) {
                int half = (int) (rx * Math.sqrt(Math.max(0, 1 - dy * dy / (ry * ry))));
                g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, 0x24000000);
            }
        }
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
