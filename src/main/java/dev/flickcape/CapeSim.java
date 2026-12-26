package dev.flickcape;

/** Cape movement. No Minecraft imports, so it can be tested on its own. */
public final class CapeSim {
    public static final int SEGMENTS = 16;

    private final float[] back = new float[SEGMENTS], side = new float[SEGMENTS];
    private final float[] oldBack = new float[SEGMENTS], oldSide = new float[SEGMENTS];
    private final float[] backVel = new float[SEGMENTS], sideVel = new float[SEGMENTS];

    /** Speeds are in blocks per tick, turn is in degrees per tick. */
    public void tick(float forward, float right, float up, float turn, Settings c) {
        boolean moving = Math.abs(forward) + Math.abs(right) > 0.003f;
        float lift = clamp(Math.max(0, forward) * c.lift + Math.abs(right) * c.lift * 0.3f
                + Math.max(0, -up) * c.fallLift + Math.max(0, up) * c.fallLift * 0.25f, 0, 1.35f);
        float swing = moving ? clamp(right * c.sideSwing + turn * c.turnSwing, -0.7f, 0.7f) : 0;

        for (int i = 0; i < SEGMENTS; i++) {
            float t = i / (SEGMENTS - 1f);
            oldBack[i] = back[i];
            oldSide[i] = side[i];
            // Lower segments are softer, so the tail follows a moment later.
            float k = c.stiffness * (1f - 0.45f * t);
            float f = clamp((t - 0.2f) / 0.6f, 0, 1); // where the soft fold sits
            float backTarget = lift * (0.4f + c.curl * f * f * (3 - 2 * f));
            float sideTarget = swing * (0.2f + 0.8f * t);
            backVel[i] = (backVel[i] + (backTarget - back[i]) * k) * c.damping;
            sideVel[i] = (sideVel[i] + (sideTarget - side[i]) * k) * c.damping;
            back[i] += backVel[i];
            side[i] = clamp(side[i] + sideVel[i], -0.9f, 0.9f);
            if (back[i] < 0) { back[i] = 0; backVel[i] = 0; } // never into the body
            if (back[i] > 2.1f) { back[i] = 2.1f; backVel[i] = 0; }
            // Snap to rest so a standing player's cape is completely still.
            if (backTarget == 0 && back[i] < 0.004f && Math.abs(backVel[i]) < 0.004f) back[i] = backVel[i] = 0;
            if (sideTarget == 0 && Math.abs(side[i]) < 0.004f && Math.abs(sideVel[i]) < 0.004f) side[i] = sideVel[i] = 0;
        }
    }

    public void reset() {
        for (int i = 0; i < SEGMENTS; i++) {
            back[i] = side[i] = oldBack[i] = oldSide[i] = backVel[i] = sideVel[i] = 0;
        }
    }

    public float[] back(float partial) { return mix(oldBack, back, partial); }
    public float[] side(float partial) { return mix(oldSide, side, partial); }

    private static float[] mix(float[] a, float[] b, float p) {
        float[] out = new float[SEGMENTS];
        for (int i = 0; i < SEGMENTS; i++) out[i] = a[i] + (b[i] - a[i]) * p;
        return out;
    }

    private static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

    public static final class Settings {
        public float lift = 3.6f;       // how high it rises when running
        public float fallLift = 1.6f;   // rise when jumping or falling
        public float curl = 0.55f;      // how folded it is while moving
        public float sideSwing = 2.2f;  // swing when strafing
        public float turnSwing = 0.025f;// swing when turning
        public float stiffness = 0.22f; // 0.05 floaty, 0.4 snappy
        public float damping = 0.68f;   // higher = more bounce
    }
}
