package dev.flickcape.mixin;

import dev.flickcape.CapePose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements CapePose {
    @Unique private float[] flickcape$back, flickcape$side;

    @Override public void flickcape$set(float[] back, float[] side) {
        flickcape$back = back;
        flickcape$side = side;
    }
    @Override public float[] flickcape$back() { return flickcape$back; }
    @Override public float[] flickcape$side() { return flickcape$side; }
}
