package dev.flickcape;

/** Added to the player render state by a mixin. */
public interface CapePose {
    void flickcape$set(float[] back, float[] side);
    float[] flickcape$back();
    float[] flickcape$side();
}
