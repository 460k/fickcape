package dev.flickcape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws the cape as one bent sheet: 10 x 16 x 1 pixels, standard 64x32 cape texture. */
public final class CapeMesh {
    private static final float PX = 1f / 16f, HALF = 5 * PX;

    public static void draw(PoseStack.Pose pose, VertexConsumer out, int light, float[] back, float[] side) {
        int n = CapeSim.SEGMENTS;
        float[][] in = new float[n + 1][], ou = new float[n + 1][];
        float x = 0, y = 0, z = 2 * PX;
        for (int j = 0; j <= n; j++) {
            float a = (back[Math.max(0, j - 1)] + back[Math.min(n - 1, j)]) / 2f;
            float ny = (float) -Math.sin(a), nz = (float) Math.cos(a);
            float roll = (side[Math.max(0, j - 1)] + side[Math.min(n - 1, j)]) / 2f;
            float wx = (float) Math.cos(roll);
            float wy = (float) (-Math.sin(roll) * Math.cos(a));
            float wz = (float) (-Math.sin(roll) * Math.sin(a));
            in[j] = new float[] {x, y, z, wx, wy, wz};
            ou[j] = new float[] {x, y + ny * PX, z + nz * PX, wx, wy, wz};
            if (j < n) {
                double b = back[j], s = side[j];
                x += (float) Math.sin(s) * PX;
                y += (float) (Math.cos(b) * Math.cos(s)) * PX;
                z += (float) (Math.sin(b) * Math.cos(s)) * PX;
            }
        }
        for (int j = 0; j < n; j++) {
            float ny = (float) -Math.sin(back[j]), nz = (float) Math.cos(back[j]);
            float v0 = 1 + j, v1 = 2 + j;
            // outside, inside, then the two thin edges
            quad(pose, out, light, ou[j], HALF, ou[j], -HALF, ou[j + 1], -HALF, ou[j + 1], HALF, 1, 11, v0, v1, 0, ny, nz);
            quad(pose, out, light, in[j], -HALF, in[j], HALF, in[j + 1], HALF, in[j + 1], -HALF, 12, 22, v0, v1, 0, -ny, -nz);
            quad(pose, out, light, in[j], HALF, ou[j], HALF, ou[j + 1], HALF, in[j + 1], HALF, 0, 1, v0, v1, 1, 0, 0);
            quad(pose, out, light, ou[j], -HALF, in[j], -HALF, in[j + 1], -HALF, ou[j + 1], -HALF, 11, 12, v0, v1, -1, 0, 0);
        }
        float ty = (float) Math.cos(back[0]), tz = (float) Math.sin(back[0]);
        quad(pose, out, light, in[0], HALF, in[0], -HALF, ou[0], -HALF, ou[0], HALF, 1, 11, 0, 1, 0, -ty, -tz);
        float by = (float) Math.cos(back[n - 1]), bz = (float) Math.sin(back[n - 1]);
        quad(pose, out, light, ou[n], HALF, ou[n], -HALF, in[n], -HALF, in[n], HALF, 11, 21, 0, 1, 0, by, bz);
    }

    /** Corners go top-left, top-right, bottom-right, bottom-left in texture space. */
    private static void quad(PoseStack.Pose pose, VertexConsumer out, int light,
            float[] a, float ax, float[] b, float bx, float[] c, float cx, float[] d, float dx,
            float u0, float u1, float v0, float v1, float nx, float ny, float nz) {
        vertex(pose, out, light, a, ax, u0, v0, nx, ny, nz);
        vertex(pose, out, light, b, bx, u1, v0, nx, ny, nz);
        vertex(pose, out, light, c, cx, u1, v1, nx, ny, nz);
        vertex(pose, out, light, d, dx, u0, v1, nx, ny, nz);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int light, float[] p, float dx,
            float u, float v, float nx, float ny, float nz) {
        out.addVertex(pose, p[0] + p[3] * dx, p[1] + p[4] * dx, p[2] + p[5] * dx).setColor(-1).setUv(u / 64f, v / 32f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
