package net.clasher.menu;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;

/** A small 3D block world, projected onto the menu one textured face at a time. */
public final class Scene {
    private record Face(Matrix3x2f m, Identifier tex, int u, int v, int rw, int rh, int tw, int th,
                        int color, int layer, float depth) {}

    private final List<Face> faces = new ArrayList<>();
    private int w, h;
    private long t;
    private float yawCos, yawSin, light[];
    private boolean dark, xmas;
    private static final float FIRE_X = 1.7f, FIRE_Z = 1.2f;

    private static Identifier block(String name) {
        return Identifier.withDefaultNamespace("textures/block/" + name + ".png");
    }

    public void draw(GuiGraphics g, Font font, int width, int height, Identifier player, Identifier owner, String playerName) {
        w = width; h = height; t = System.currentTimeMillis();
        int hour = LocalTime.now().getHour();
        boolean night = hour < 5 || hour >= 19;
        boolean dusk = (hour >= 5 && hour < 8) || (hour >= 17 && hour < 19);
        dark = night || dusk;
        xmas = LocalDate.now().getMonthValue() == 12;
        light = night ? new float[]{0.5f, 0.57f, 0.8f} : dusk ? new float[]{0.8f, 0.62f, 0.6f} : new float[]{1, 1, 1};
        float yaw = (float) Math.sin(t / 6000.0) * 0.09f; // slow camera sway
        yawCos = (float) Math.cos(yaw); yawSin = (float) Math.sin(yaw);
        faces.clear();

        g.fillGradient(0, 0, w, h, night ? 0xFF050817 : dusk ? 0xFF43356B : 0xFF5AA7F0,
                night ? 0xFF1C2850 : dusk ? 0xFFFF8A50 : 0xFFCFE8FF);
        if (night) {
            Random r = new Random(7);
            for (int i = 0; i < 90; i++) {
                int x = r.nextInt(w), y = r.nextInt(h / 2);
                g.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
            }
        }

        buildWorld();
        player(player, -0.3f, 0, 0.2f, 0.15f, false);
        player(owner, 3.2f, 0, 1.1f, 1.1f, true);

        faces.sort(Comparator.comparingInt(Face::layer).thenComparing(Face::depth, Comparator.reverseOrder()));
        for (Face f : faces) {
            g.pose().pushMatrix();
            g.pose().mul(f.m);
            g.blit(RenderPipelines.GUI_TEXTURED, f.tex, 0, 0, f.u, f.v, 16, 16, f.rw, f.rh, f.tw, f.th, f.color);
            g.pose().popMatrix();
        }

        tag(g, font, playerName, -0.3f, 2.4f, 0.2f);
        tag(g, font, "SatyamGamer911", 3.2f, 1.8f, 1.1f);
        particles(g);
    }

    private void buildWorld() {
        Identifier ground = block(xmas ? "snow" : "grass_block_top");
        for (int x = -12; x < 12; x++) {
            for (int z = -9; z < 15; z++) {
                top(x, 0, z, x + 1, z + 1, ground, xmas ? 0xFFFFFF : 0x91BD59, 0);
            }
        }
        int[][] trees = {{-8, 8, 5}, {-3, 12, 6}, {3, 12, 4}, {11, 9, 5}};
        for (int[] tr : trees) tree(tr[0], tr[1], tr[2], false);
        tree(6, 5, 5, xmas); // the decorated one

        // Campfire: two crossed pairs of logs.
        for (float o : new float[]{-0.4f, 0.15f}) {
            cube(FIRE_X + o, 0, FIRE_Z - 0.5f, FIRE_X + o + 0.25f, 0.25f, FIRE_Z + 0.5f, block("oak_log"), 0xFFFFFF, false);
            cube(FIRE_X - 0.5f, 0.2f, FIRE_Z + o, FIRE_X + 0.5f, 0.45f, FIRE_Z + o + 0.25f, block("oak_log"), 0xFFFFFF, false);
        }
        int frame = (int) (t / 90 % 8) * 16;
        face(new float[]{FIRE_X - .5f, 1.35f, FIRE_Z}, new float[]{FIRE_X + .5f, 1.35f, FIRE_Z},
                new float[]{FIRE_X - .5f, .3f, FIRE_Z}, block("campfire_fire"), 0, frame, 16, 16, 16, 128, 0xFFFFFFFF, 1);

        // Log seat behind the owner.
        cube(2.7f, 0, 0.9f, 3.7f, 0.375f, 1.5f, block("oak_log"), 0xFFFFFF, false);

        if (xmas) {
            present(2.6f, 3.0f, 0.8f, "red_wool");
            present(5.0f, 2.6f, 0.6f, "green_wool");
            present(-3.2f, 3.5f, 0.7f, "blue_wool");
        }
    }

    private void present(float x, float z, float s, String wool) {
        cube(x, 0, z, x + s, s, z + s, block(wool), 0xFFFFFF, false);
        float m = x + s * 0.4f;
        cube(m, 0, z - 0.02f, m + s * 0.2f, s + 0.02f, z, block("yellow_wool"), 0xFFFFFF, false);
    }

    private void tree(int x, int z, int height, boolean lights) {
        cube(x, 0, z, x + 1, 1, z + 1, block("spruce_log"), 0xFFFFFF, false);
        Random r = new Random(x * 31L + z);
        for (int layer = 0; layer < height; layer++) {
            int radius = layer == height - 1 ? 0 : (height - layer) / 3 + (layer % 2 == 0 ? 1 : 0);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int bx = x + dx, by = layer + 1, bz = z + dz;
                    cube(bx, by, bz, bx + 1, by + 1, bz + 1, block("spruce_leaves"), 0x619961, false);
                    if (lights && dz == -radius && r.nextBoolean()) {
                        boolean on = (t / 500 + bx + by) % 3 != 0;
                        String c = new String[]{"red_wool", "yellow_wool", "light_blue_wool"}[r.nextInt(3)];
                        cube(bx + .4f, by + .4f, bz - .12f, bx + .6f, by + .6f, bz, block(c), on ? 0xFFFFFF : 0x666666, true);
                    }
                }
            }
        }
    }

    /** A player model. One skin pixel is 1/16 of a block. */
    private void player(Identifier skin, float x, float y, float z, float turn, boolean sitting) {
        float breathe = (float) Math.sin(t / 700.0) * 0.15f;
        float hip = sitting ? 6 : 12;
        float[] at = {x, y, z, turn};
        if (sitting) {
            for (int side = 0; side < 2; side++) {
                int lx = side == 0 ? -4 : 0, u = side == 0 ? 0 : 16, v = side == 0 ? 16 : 48;
                int ou = 0, ov = side == 0 ? 32 : 48;
                part(skin, at, lx, 6, -8, 4, 4, 8, u, v, ou, ov, true);                  // thigh
                part(skin, at, lx, 0, -10, 4, 8, 4, u, v + 4, ou, ov + 4, false);        // shin
            }
        } else {
            part(skin, at, -4, 0, -2, 4, 12, 4, 0, 16, 0, 32, false);
            part(skin, at, 0, 0, -2, 4, 12, 4, 16, 48, 0, 48, false);
        }
        float b = hip + breathe;
        part(skin, at, -4, b, -2, 8, 12, 4, 16, 16, 16, 32, false);
        part(skin, at, -8, b, -2, 4, 12, 4, 40, 16, 40, 32, false);
        part(skin, at, 4, b, -2, 4, 12, 4, 32, 48, 48, 48, false);
        part(skin, at, -4, b + 12, -4, 8, 8, 8, 0, 0, 32, 0, false);
    }

    /** Draws one body part (base layer, then outer layer). Sizes are in skin pixels. */
    private void part(Identifier skin, float[] at, float x, float y, float z, int pw, int ph, int pd,
                      int u, int v, int ou, int ov, boolean lying) {
        for (int pass = 0; pass < 2; pass++) {
            float e = pass * 0.3f;
            int a = pass == 0 ? u : ou, c = pass == 0 ? v : ov;
            float x0 = x - e, x1 = x + pw + e, y0 = y - e, y1 = y + ph + e, z0 = z - e, z1 = z + pd + e;
            if (lying) {
                // pd is the leg length here; the texture is 4 wide, 12 long.
                skinFace(skin, at, x0, y1, z1, x1, y1, z1, x0, y1, z0, a + 4, c + 4, 4, pd, pass);
                skinFace(skin, at, x0, y1, z0, x1, y1, z0, x0, y0, z0, a + 8, c, 4, 4, pass);
                skinFace(skin, at, x0, y1, z1, x0, y1, z0, x0, y0, z1, a, c + 4, pd, 4, pass);
                skinFace(skin, at, x1, y1, z0, x1, y1, z1, x1, y0, z0, a + 8, c + 4, pd, 4, pass);
            } else {
                skinFace(skin, at, x0, y1, z0, x1, y1, z0, x0, y0, z0, a + pd, c + pd, pw, ph, pass);
                skinFace(skin, at, x1, y1, z1, x0, y1, z1, x1, y0, z1, a + 2 * pd + pw, c + pd, pw, ph, pass);
                skinFace(skin, at, x0, y1, z1, x0, y1, z0, x0, y0, z1, a, c + pd, pd, ph, pass);
                skinFace(skin, at, x1, y1, z0, x1, y1, z1, x1, y0, z0, a + pd + pw, c + pd, pd, ph, pass);
                skinFace(skin, at, x0, y1, z1, x1, y1, z1, x0, y1, z0, a + pd, c, pw, pd, pass);
            }
        }
    }

    private void skinFace(Identifier skin, float[] at, float ax, float ay, float az, float bx, float by, float bz,
                          float cx, float cy, float cz, int u, int v, int rw, int rh, int pass) {
        face(model(at, ax, ay, az), model(at, bx, by, bz), model(at, cx, cy, cz),
                skin, u, v, rw, rh, 64, 64, 0xFFFFFFFF, 1);
    }

    private float[] model(float[] at, float x, float y, float z) {
        float cos = (float) Math.cos(at[3]), sin = (float) Math.sin(at[3]);
        return new float[]{at[0] + (x * cos + z * sin) / 16, at[1] + y / 16, at[2] + (-x * sin + z * cos) / 16};
    }

    private void top(float x0, float y, float z0, float x1, float z1, Identifier tex, int tint, int layer) {
        face(new float[]{x0, y, z1}, new float[]{x1, y, z1}, new float[]{x0, y, z0},
                tex, 0, 0, 16, 16, 16, 16, 0xFF000000 | tint, layer);
    }

    private void cube(float x0, float y0, float z0, float x1, float y1, float z1, Identifier tex, int tint, boolean glow) {
        int c = (glow ? 0xFE000000 : 0xFF000000) | tint;
        face(new float[]{x0, y1, z0}, new float[]{x1, y1, z0}, new float[]{x0, y0, z0}, tex, 0, 0, 16, 16, 16, 16, c, 1);
        face(new float[]{x0, y1, z1}, new float[]{x0, y1, z0}, new float[]{x0, y0, z1}, tex, 0, 0, 16, 16, 16, 16, shade(c, .7f), 1);
        face(new float[]{x1, y1, z0}, new float[]{x1, y1, z1}, new float[]{x1, y0, z0}, tex, 0, 0, 16, 16, 16, 16, shade(c, .7f), 1);
        top(x0, y1, z0, x1, z1, tex, c & 0xFFFFFF, 1);
    }

    private static int shade(int c, float s) {
        return (c & 0xFF000000) | (int) ((c >> 16 & 255) * s) << 16 | (int) ((c >> 8 & 255) * s) << 8 | (int) ((c & 255) * s);
    }

    /** World position to screen x, screen y and depth. */
    private float[] project(float x, float y, float z) {
        float rx = x - 0.4f, rz = z - 1.5f, ry = y - 1;
        float qx = rx * yawCos + rz * yawSin, qz = -rx * yawSin + rz * yawCos;
        float cos = 0.972f, sin = 0.235f; // camera looks slightly down
        float depth = -ry * sin + qz * cos + 30;
        float f = h * 3.95f;
        return new float[]{w * 0.55f + f * qx / depth, h * 0.57f - f * (ry * cos + qz * sin) / depth, depth};
    }

    /** a = top left, b = top right, c = bottom left. */
    private void face(float[] a, float[] b, float[] c, Identifier tex, int u, int v, int rw, int rh,
                      int tw, int th, int color, int layer) {
        float[] p = project(a[0], a[1], a[2]), q = project(b[0], b[1], b[2]), r = project(c[0], c[1], c[2]);
        if (p[2] < 2 || q[2] < 2 || r[2] < 2) return;
        float[] d = project(b[0] + c[0] - a[0], b[1] + c[1] - a[1], b[2] + c[2] - a[2]);
        float ux = (q[0] - p[0] + d[0] - r[0]) / 2, uy = (q[1] - p[1] + d[1] - r[1]) / 2;
        float vx = (r[0] - p[0] + d[0] - q[0]) / 2, vy = (r[1] - p[1] + d[1] - q[1]) / 2;
        if (ux * vy - uy * vx <= 0) return; // facing away

        // Light by time of day, plus a flickering warm glow near the fire.
        float cx = (b[0] + c[0]) / 2 - FIRE_X, cy = (b[1] + c[1]) / 2 - 0.6f, cz = (b[2] + c[2]) / 2 - FIRE_Z;
        float near = Math.max(0, 1 - (float) Math.sqrt(cx * cx + cy * cy + cz * cz) / 5);
        float warm = dark ? near * (0.85f + 0.1f * (float) Math.sin(t / 90.0)) : 0;
        boolean glow = (color >>> 24) == 0xFE || layer == 1 && th == 128;
        int lit = color | 0xFF000000;
        if (!glow) {
            int red = (int) ((color >> 16 & 255) * Math.min(1, light[0] + warm));
            int green = (int) ((color >> 8 & 255) * Math.min(1, light[1] + warm * 0.6f));
            int blue = (int) ((color & 255) * Math.min(1, light[2] + warm * 0.15f));
            lit = 0xFF000000 | red << 16 | green << 8 | blue;
        }
        float su = 1 + 1.2f / Math.max(1, (float) Math.hypot(ux, uy));
        float sv = 1 + 1.2f / Math.max(1, (float) Math.hypot(vx, vy));
        float ax = ux * su, ay = uy * su, bx = vx * sv, by = vy * sv;
        float ox = (p[0] + q[0] + r[0] + d[0]) / 4 - (ax + bx) / 2;
        float oy = (p[1] + q[1] + r[1] + d[1]) / 4 - (ay + by) / 2;
        Matrix3x2f m = new Matrix3x2f(ax / 16, ay / 16, bx / 16, by / 16, ox, oy);
        faces.add(new Face(m, tex, u, v, rw, rh, tw, th, lit, layer, (q[2] + r[2]) / 2));
    }

    private void tag(GuiGraphics g, Font font, String text, float x, float y, float z) {
        float[] p = project(x, y, z);
        int half = font.width(text) / 2 + 2;
        g.fill((int) p[0] - half, (int) p[1] - 2, (int) p[0] + half, (int) p[1] + 10, 0x66000000);
        g.drawCenteredString(font, text, (int) p[0], (int) p[1], 0xFFFFFFFF);
    }

    private void particles(GuiGraphics g) {
        for (int i = 0; i < 14; i++) { // sparks
            float rise = ((t / 20 + i * 37) % 200) / 100f;
            float[] p = project(FIRE_X + (float) Math.sin(rise * 4 + i) * 0.25f, 1 + rise, FIRE_Z);
            g.fill((int) p[0], (int) p[1], (int) p[0] + 2, (int) p[1] + 2, 0xFFFFB347);
        }
        if (!xmas) return;
        Random r = new Random(3);
        for (int i = 0; i < 150; i++) { // snowfall
            int size = 1 + r.nextInt(2);
            int x = (int) ((r.nextInt(w) + Math.sin(t / 900.0 + i) * 8));
            int y = (int) ((r.nextInt(h) + t / (size == 1 ? 45 : 28)) % h);
            g.fill(x, y, x + size, y + size, 0xCCFFFFFF);
        }
    }
}
