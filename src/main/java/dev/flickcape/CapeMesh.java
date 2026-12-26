package dev.flickcape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws the cape (10 x 16 x 1 pixels, 64x32 texture). While moving, the middle sits lower than the sides. */
public final class CapeMesh {
    private static final float PX = 1f / 16f, HALF = 5 * PX;
    private static final int COLS = 10;
    private static final float DIP = 1.1f; // depth of the middle, in cape pixels

    public static void draw(PoseStack.Pose pose, VertexConsumer out, int light, float[] back, float[] side) {
        int n = CapeSim.SEGMENTS;
        // {x, y, z, normalX, normalY, normalZ} for every row and column
        float[][][] in = new float[n + 1][COLS + 1][], ou = new float[n + 1][COLS + 1][];
        float x = 0, y = 0, z = 2 * PX;
        for (int j = 0; j <= n; j++) {
            float a = (back[Math.max(0, j - 1)] + back[Math.min(n - 1, j)]) / 2f;
            float roll = (side[Math.max(0, j - 1)] + side[Math.min(n - 1, j)]) / 2f;
            float wx = (float) Math.cos(roll);
            float wy = (float) (-Math.sin(roll) * Math.cos(a));
            float wz = (float) (-Math.sin(roll) * Math.sin(a));
            float ny = (float) -Math.sin(a), nz = (float) Math.cos(a);
            // No dip at the neck or when standing still; it grows toward the bottom as the cape lifts.
            float lifted = Math.max(0f, Math.min(1f, (a - 0.15f) / 0.6f));
            float down = Math.min(1f, j / (n * 0.6f));
            float depth = DIP * PX * lifted * down;

            for (int k = 0; k <= COLS; k++) {
                float u = k / (float) COLS;
                float dx = HALF - 2 * HALF * u;
                float low = depth * 4 * u * (1 - u);
                float tilt = depth * (4 - 8 * u) / (2 * HALF);
                float mx = -wx * tilt, my = ny - wy * tilt, mz = nz - wz * tilt;
                float len = (float) Math.sqrt(mx * mx + my * my + mz * mz);
                mx /= len; my /= len; mz /= len;
                float px = x + wx * dx, py = y + wy * dx - ny * low, pz = z + wz * dx - nz * low;
                in[j][k] = new float[] {px, py, pz, mx, my, mz};
                ou[j][k] = new float[] {px, py + ny * PX, pz + nz * PX, mx, my, mz};
            }
            if (j < n) {
                double b = back[j], s = side[j];
                x += (float) Math.sin(s) * PX;
                y += (float) (Math.cos(b) * Math.cos(s)) * PX;
                z += (float) (Math.sin(b) * Math.cos(s)) * PX;
            }
        }

        for (int j = 0; j < n; j++) {
            float v0 = 1 + j, v1 = 2 + j;
            for (int k = 0; k < COLS; k++) {
                float u0 = 10f * k / COLS, u1 = 10f * (k + 1) / COLS;
                // outside
                vertex(pose, out, light, ou[j + 1][k], 1 + u0, v1, 1);
                vertex(pose, out, light, ou[j + 1][k + 1], 1 + u1, v1, 1);
                vertex(pose, out, light, ou[j][k + 1], 1 + u1, v0, 1);
                vertex(pose, out, light, ou[j][k], 1 + u0, v0, 1);
                // inside (texture runs the other way)
                vertex(pose, out, light, in[j + 1][k + 1], 22 - u1, v1, -1);
                vertex(pose, out, light, in[j + 1][k], 22 - u0, v1, -1);
                vertex(pose, out, light, in[j][k], 22 - u0, v0, -1);
                vertex(pose, out, light, in[j][k + 1], 22 - u1, v0, -1);
            }
            // the two thin side edges
            edge(pose, out, light, in[j][0], ou[j][0], ou[j + 1][0], in[j + 1][0], 0, 1, v0, v1, 1);
            edge(pose, out, light, ou[j][COLS], in[j][COLS], in[j + 1][COLS], ou[j + 1][COLS], 11, 12, v0, v1, -1);
        }
        // top and bottom edges
        for (int k = 0; k < COLS; k++) {
            float u0 = 10f * k / COLS, u1 = 10f * (k + 1) / COLS;
            edge(pose, out, light, in[0][k], in[0][k + 1], ou[0][k + 1], ou[0][k], 1 + u0, 1 + u1, 0, 1, 0);
            edge(pose, out, light, ou[n][k], ou[n][k + 1], in[n][k + 1], in[n][k], 11 + u0, 11 + u1, 0, 1, 0);
        }
    }

    /** Corners go top-left, top-right, bottom-right, bottom-left. xNormal 0 means a top or bottom edge. */
    private static void edge(PoseStack.Pose pose, VertexConsumer out, int light, float[] a, float[] b, float[] c,
            float[] d, float u0, float u1, float v0, float v1, int xNormal) {
        float[][] p = {a, b, c, d};
        float[] u = {u0, u1, u1, u0}, v = {v0, v0, v1, v1};
        for (int i = 3; i >= 0; i--) { // counter-clockwise, so lighting uses the right side
            put(pose, out, light, p[i], u[i], v[i], xNormal, xNormal == 0 ? 1 : 0, 0);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int light, float[] p, float u, float v,
            int sign) {
        put(pose, out, light, p, u, v, p[3] * sign, p[4] * sign, p[5] * sign);
    }

    private static void put(PoseStack.Pose pose, VertexConsumer out, int light, float[] p, float u, float v,
            float nx, float ny, float nz) {
        out.addVertex(pose, p[0], p[1], p[2]).setColor(-1).setUv(u / 64f, v / 32f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
