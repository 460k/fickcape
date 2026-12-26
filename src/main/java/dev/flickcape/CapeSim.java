package dev.flickcape;

/** Cape movement: a few soft springs, updated every tick and blended every frame. */
public final class CapeSim {
    public static final int SEGMENTS = 16;
    private static final float REST = 6f;

    // current value, previous value, velocity (all in degrees)
    private final Spring lift = new Spring(REST), tail = new Spring(0), roll = new Spring(0), trail = new Spring(0);
    private float phase, bob, oldBob;

    /** Speeds are in blocks per tick, turn is in degrees per tick. */
    public void tick(float forward, float right, float up, float turn, Settings c) {
        float speed = Math.abs(forward) + Math.abs(right);
        boolean airborne = Math.abs(up) > 0.01f;
        boolean moving = speed > 0.003f;

        float run = clamp(forward / 0.28f, 0, 1.1f) * c.runAngle + clamp(Math.abs(right) / 0.2f, 0, 1) * 6f;
        // Taking off presses the cape down; coming down flicks it up.
        float air = up < 0 ? Math.min(-up, 0.5f) * c.jumpKick : -Math.min(up, 0.42f) * 45f;
        float side = moving ? clamp(right / 0.12f * c.swingAngle + turn * 0.3f, -c.swingAngle, c.swingAngle) : 0;

        lift.step(clamp(REST + run, 3, 80), 0.114f, 0.66f);
        tail.step(air, 0.24f, 0.70f); // quick, so the flick peaks at landing
        roll.step(side, 0.16f, 0.68f);
        trail.step(side, 0.10f, 0.74f); // the bottom follows a little later

        oldBob = bob;
        if (moving && !airborne) {
            phase += Math.min(speed, 0.3f) * 3.6f;
            bob = (float) Math.sin(phase) * c.bob * Math.min(1, speed * 5);
        } else {
            bob *= 0.6f;
            if (Math.abs(bob) < 0.05f) bob = 0;
        }
    }

    public void reset() {
        lift.reset(REST);
        tail.reset(0);
        roll.reset(0);
        trail.reset(0);
        bob = oldBob = 0;
    }

    public float[] back(float partial) {
        float base = lift.at(partial) + oldBob + (bob - oldBob) * partial;
        float jump = tail.at(partial);
        float[] out = new float[SEGMENTS];
        for (int i = 0; i < SEGMENTS; i++) {
            float t = i / (SEGMENTS - 1f);
            // almost flat along its length; only jumping bends the tip
            out[i] = (float) Math.toRadians(clamp(base * (0.95f + 0.1f * t) + jump * (0.55f + 0.65f * t * t), 2, 115));
        }
        return out;
    }

    public float[] side(float partial) {
        float[] out = new float[SEGMENTS];
        for (int i = 0; i < SEGMENTS; i++) {
            float t = i / (SEGMENTS - 1f);
            // tilts a little at the neck and more toward the bottom
            float degrees = roll.at(partial) + (trail.at(partial) - roll.at(partial)) * t;
            out[i] = (float) Math.toRadians(degrees * (0.4f + 0.6f * t));
        }
        return out;
    }

    private static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

    private static final class Spring {
        float value, old, velocity;

        Spring(float start) { value = old = start; }

        void step(float target, float stiffness, float damping) {
            old = value;
            velocity = (velocity + (target - value) * stiffness) * damping;
            value += velocity;
            if (Math.abs(target - value) < 0.2f && Math.abs(velocity) < 0.1f) { // fully at rest
                value = target;
                velocity = 0;
            }
        }

        void reset(float to) { value = old = to; velocity = 0; }

        float at(float partial) { return old + (value - old) * partial; }
    }

    public static final class Settings {
        public float runAngle = 53f;  // degrees added at sprint speed
        public float jumpKick = 130f; // how hard it flicks up when landing
        public float swingAngle = 38f; // degrees the bottom swings when strafing
        public float bob = 2f;        // small step movement, 0 turns it off
    }
}
