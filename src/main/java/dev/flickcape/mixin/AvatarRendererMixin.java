package dev.flickcape.mixin;

import dev.flickcape.CapeOwner;
import dev.flickcape.CapePose;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void flickcape$extract(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
        CapePose pose = (CapePose) state;
        if ((Object) avatar instanceof CapeOwner owner) {
            pose.flickcape$set(owner.flickcape$sim().back(partial), owner.flickcape$sim().side(partial));
        } else {
            pose.flickcape$set(null, null); // e.g. mannequins keep the vanilla cape
        }
    }
}
