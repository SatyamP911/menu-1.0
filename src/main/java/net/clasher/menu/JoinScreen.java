package net.clasher.menu;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/** Camera push-in, snow rush, logo and loading bar, then connect. Esc cancels. */
public class JoinScreen extends Screen {
    private static final Identifier PHOTO = Identifier.fromNamespaceAndPath("clasher", "textures/gui/background.png");
    private static final float LENGTH = 4200f;

    private final Screen parent;
    private final Supplier<PlayerSkin> skin;
    private final Runnable connect;
    private PlayerSkinWidget model;
    private long start;
    private boolean done, landed;

    public JoinScreen(Screen parent, Supplier<PlayerSkin> skin, Runnable connect) {
        super(Component.literal("Joining Clasher Network"));
        this.parent = parent;
        this.skin = skin;
        this.connect = connect;
    }

    @Override
    protected void init() {
        model = new PlayerSkinWidget(1, 1, minecraft.getEntityModels(), skin);
        HomeScreen.faceForward(model);
        if (start == 0) {
            start = System.currentTimeMillis();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1f));
        }
    }

    private float progress() {
        return Math.min(1, (System.currentTimeMillis() - start) / LENGTH);
    }

    private static float smooth(float from, float to, float p) {
        float x = Math.max(0, Math.min(1, (p - from) / (to - from)));
        return x * x * (3 - 2 * x);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        float p = progress();
        float push = smooth(0, 0.7f, p);
        float zoom = 1.06f + push * push * 2.2f;
        float px = width * 0.46f, py = height * 0.72f; // zoom toward the player

        int w = (int) Math.max(width, height * 16 / 9f), h = w * 9 / 16;
        g.fill(0, 0, width, height, 0xFF000000);
        g.pose().pushMatrix();
        g.pose().translate(px, py);
        g.pose().scale(zoom, zoom);
        g.pose().translate(-px, -py);
        g.pose().translate((width - w) / 2f, (height - h) / 2f);
        g.blit(RenderPipelines.GUI_TEXTURED, PHOTO, 0, 0, 0, 0, w, h, w, h, w, h);
        g.pose().popMatrix();

        int tall = (int) (height * 2 / 5 * (1 + push * 1.3f));
        int wide = tall * 2 / 3;
        model.setSize(wide, tall);
        model.setPosition((int) px - wide / 2, (int) (height * (0.93f + push * 0.5f)) - tall - (int) (Math.sin(Math.PI * Math.min(1, p / 0.22f)) * height * 0.09f)); // excited hop
        model.render(g, mouseX, mouseY, delta);
        g.nextStratum();

        // Snow streaks flying outward from the centre.
        long t = System.currentTimeMillis();
        int flakes = (int) (220 * smooth(0.15f, 0.5f, p));
        for (int i = 0; i < flakes; i++) {
            double angle = i * 2.39996;
            float d = ((t / 3 + i * 97) % 1000) / 1000f;
            float far = d * d * Math.max(width, height) * 0.8f;
            int x = (int) (width / 2f + Math.cos(angle) * far), y = (int) (height / 2f + Math.sin(angle) * far);
            int size = 1 + (int) (d * 3);
            g.fill(x, y, x + size, y + size, 0xDDFFFFFF);
        }

        // Golden shockwave from the player's feet after the hop.
        float wave = smooth(0.2f, 0.5f, p);
        if (wave > 0 && wave < 1) {
            for (int i = 0; i < 90; i++) {
                double angle = i * Math.PI / 45;
                int x = (int) (px + Math.cos(angle) * wave * width * 0.7f);
                int y = (int) (height * 0.9f + Math.sin(angle) * wave * height * 0.35f);
                g.fill(x, y, x + 4, y + 4, (int) (255 * (1 - wave)) << 24 | 0xFFD54F);
            }
        }

        // Cinema bars, then fade to the logo.
        int bar = (int) (height * 0.11f * smooth(0, 0.2f, p));
        g.fill(0, 0, width, bar, 0xFF000000);
        g.fill(0, height - bar, width, height, 0xFF000000);
        float dark = smooth(0.5f, 0.75f, p);
        g.fill(0, 0, width, height, (int) (dark * 235) << 24 | 0x05070D);

        int alpha = (int) (255 * smooth(0.6f, 0.78f, p));
        if (alpha < 8) return;
        float pop = 3f + (1 - smooth(0.6f, 0.82f, p)) * 2;
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f - 30);
        g.pose().scale(pop, pop);
        String title = "CLASHER NETWORK";
        int x = -font.width(title) / 2;
        for (int i = 0; i < title.length(); i++) { // letters drop in one by one
            String letter = title.substring(i, i + 1);
            float in = smooth(0.6f + i * 0.012f, 0.68f + i * 0.012f, p);
            if (in > 0.05f) {
                g.drawString(font, letter, x, (int) ((in - 1) * 20), (int) (255 * in) << 24 | 0xFFD54F);
            }
            x += font.width(letter);
        }
        g.pose().popMatrix();

        int left = width / 2 - 90, y = height / 2 + 14;
        g.fill(left, y, left + 180, y + 4, alpha << 24 | 0x2A3140);
        g.fill(left, y, left + (int) (180 * smooth(0.65f, 1, p)), y + 4, alpha << 24 | 0x3BCB5C);
        g.drawCenteredString(font, "Joining the server...", width / 2, y + 12, alpha << 24 | 0xFFFFFF);
        float flash = 1 - Math.abs(p - 0.57f) / 0.06f; // white flash as the camera arrives
        if (flash > 0) g.fill(0, 0, width, height, (int) (220 * flash) << 24 | 0xFFFFFF);
    }

    @Override
    public void tick() {
        if (!landed && progress() >= 0.57f) {
            landed = true;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1f));
        }
        if (!done && progress() >= 1) {
            done = true;
            connect.run();
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
