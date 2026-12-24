package net.clasher.menu;

import java.time.LocalTime;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;

/** Blocky background that follows the player's clock. */
public final class Scene {
    private Scene() {}

    public static void draw(GuiGraphics g, int w, int h) {
        int hour = LocalTime.now().getHour();
        boolean night = hour < 5 || hour >= 19;
        boolean morning = hour >= 5 && hour < 8;
        boolean evening = hour >= 17 && hour < 19;
        long t = System.currentTimeMillis();
        int ground = h * 3 / 4;

        int top = night ? 0xFF070B1E : morning ? 0xFF6D8FD6 : evening ? 0xFF43356B : 0xFF5AA7F0;
        int low = night ? 0xFF1C2850 : morning ? 0xFFFFC08A : evening ? 0xFFFF8A50 : 0xFFBFE3FF;
        g.fillGradient(0, 0, w, ground, top, low);

        if (night) {
            Random r = new Random(7);
            for (int i = 0; i < 90; i++) {
                square(g, r.nextInt(w), r.nextInt(ground * 2 / 3), 1, 0xFFFFFFFF);
            }
        }
        square(g, w * 2 / 3, h / 8, 20, night ? 0xFFDDE3F0 : 0xFFFFE27A); // moon or sun

        if (!night) {
            for (int i = 0; i < 4; i++) {
                int x = (int) ((t / 120 + i * (w + 80) / 4) % (w + 80)) - 80;
                int y = h / 10 + (i % 2) * 22;
                g.fill(x, y, x + 56, y + 10, 0xCCFFFFFF);
                g.fill(x + 10, y - 6, x + 40, y, 0xCCFFFFFF);
            }
        }

        // Stepped hills, then grass and dirt.
        for (int x = 0; x < w; x += 12) {
            int rise = (int) (20 + 14 * Math.sin(x / 55.0) + 8 * Math.sin(x / 23.0));
            g.fill(x, ground - rise / 4 * 4, x + 12, ground, night ? 0xFF15321F : 0xFF4E8A45);
        }
        g.fill(0, ground, w, ground + 6, night ? 0xFF24492A : 0xFF6DBB45);
        g.fill(0, ground + 6, w, h, night ? 0xFF2E2118 : 0xFF866043);

        drawFire(g, (int) (w * 0.70f), ground, t, night || evening);
    }

    private static void drawFire(GuiGraphics g, int x, int y, long t, boolean dark) {
        if (dark) {
            g.fill(x - 34, y - 34, x + 34, y + 6, 0x18FF9020);
            g.fill(x - 22, y - 24, x + 22, y + 4, 0x22FF9020);
        }
        g.fill(x - 14, y - 4, x + 14, y, 0xFF5A3A1E);
        g.fill(x - 10, y - 7, x + 10, y - 4, 0xFF71492A);
        long frame = t / 120;
        for (int i = 0; i < 5; i++) {
            int tall = 8 + (int) ((frame * 7 + i * 11) % 9) + (i == 2 ? 6 : 0);
            int left = x - 10 + i * 4;
            g.fill(left, y - 7 - tall, left + 4, y - 7, 0xFFFF6A00);
            g.fill(left, y - 7 - tall / 2, left + 4, y - 7, 0xFFFFD83D);
        }
        for (int i = 0; i < 6; i++) { // rising smoke or sparks
            int rise = (int) ((t / 30 + i * 17) % 100);
            int sx = x + (int) (Math.sin((rise + i * 20) / 12.0) * 6);
            square(g, sx, y - 22 - rise / 2, 2, dark ? 0xFFFFB347 : 0x88DDDDDD);
        }
    }

    private static void square(GuiGraphics g, int x, int y, int size, int color) {
        g.fill(x, y, x + size, y + size, color);
    }
}
