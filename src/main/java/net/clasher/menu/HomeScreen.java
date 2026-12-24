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

    private static final Identifier PHOTO = Identifier.fromNamespaceAndPath("clasher", "textures/gui/background.png");
    private final java.util.List<Button> menu = new java.util.ArrayList<>();
    private final float[] slide = new float[5];
    private final Scene scene = new Scene();
    private Supplier<PlayerSkin> playerSkin;

    public HomeScreen() {
        super(Component.literal("Clasher Network"));
    }

    @Override
    protected void init() {
        playerSkin = minecraft.getSkinManager().createLookup(minecraft.getGameProfile(), false);

        menu.clear();
        int w = Math.min(140, width / 4);
        int y = height / 2 - 60;
        addButton(Component.literal("Join Clasher"), y, w, this::joinServer);
        addButton(Component.translatable("menu.singleplayer"), y + 26, w,
                () -> minecraft.setScreen(new SelectWorldScreen(this)));
        addButton(Component.translatable("menu.multiplayer"), y + 52, w,
                () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        addButton(Component.translatable("menu.options"), y + 78, w,
                () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        addButton(Component.translatable("menu.quit"), y + 104, w, minecraft::stop);

        if (hasPhoto()) {
            int h = height * 2 / 5;
            PlayerSkinWidget model = new PlayerSkinWidget(h * 2 / 3, h, minecraft.getEntityModels(), playerSkin);
            model.setPosition(width * 46 / 100 - h / 3, height * 93 / 100 - h);
            addRenderableWidget(model);
        }
    }

    private void addButton(Component label, int y, int w, Runnable action) {
        menu.add(addWidget(Button.builder(label, b -> action.run()).bounds(16, y, w, 22).build()));
    }

    private void joinServer() {
        minecraft.setScreen(new JoinScreen(this, playerSkin, () -> {
            ServerData data = new ServerData("Clasher Network", ClasherMenu.SERVER_IP, ServerData.Type.OTHER);
            ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(data.ip), data, false, null);
        }));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        for (int i = 0; i < menu.size(); i++) {
            Button b = menu.get(i);
            boolean hover = b.isMouseOver(mouseX, mouseY) || b.isFocused();
            slide[i] += ((hover ? 1 : 0) - slide[i]) * Math.min(1, delta * 0.5f);
            int x = b.getX() + (int) (slide[i] * 6), y = b.getY(), r = x + b.getWidth(), bottom = y + b.getHeight();
            int fill = i == 0 ? (hover ? 0xF02FA04A : 0xD0237A39) : (hover ? 0xE02A3140 : 0xA80C0F16);
            g.fill(x + 2, y + 2, r + 2, bottom + 2, 0x55000000);       // shadow
            g.fill(x + 1, y, r - 1, bottom, fill);                     // body with cut corners
            g.fill(x, y + 1, x + 1, bottom - 1, fill);
            g.fill(r - 1, y + 1, r, bottom - 1, fill);
            g.fill(x + 1, y, r - 1, y + 1, 0x40FFFFFF);                // top shine
            g.fill(x, y + 1, x + 2 + (int) (slide[i] * 2), bottom - 1, 0xFFFFC94D);
            g.drawCenteredString(font, b.getMessage(), (x + r) / 2, y + 7, hover ? 0xFFFFE9A8 : 0xFFFFFFFF);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Identifier mine = playerSkin.get().body().texturePath();
        Identifier owner = minecraft.getResourceManager().getResource(OWNER).isPresent() ? OWNER : mine;
        if (hasPhoto()) {
            drawPhoto(g);
            g.drawCenteredString(font, minecraft.getUser().getName(), width * 46 / 100,
                    height * 93 / 100 - height * 2 / 5 - 10, 0xFFFFFFFF);
        } else {
            scene.draw(g, font, width, height, mine, owner, minecraft.getUser().getName());
        }
        drawLogo(g);
        g.drawString(font, "Copyright Mojang AB. Do not distribute!", 4, height - 10, 0xFFFFFFFF);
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
