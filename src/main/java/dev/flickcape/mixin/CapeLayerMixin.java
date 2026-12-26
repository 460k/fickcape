package dev.flickcape.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.flickcape.CapeMesh;
import dev.flickcape.CapeSim;
import dev.flickcape.Config;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.Equippable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    // Tuning. Change a number, commit, and GitHub builds a new jar.
    @Unique private static final float LIFT = 1.0F;  // how high the cape rises
    @Unique private static final float FOLD = 0.6F;  // how much the lower half bends further back
    @Unique private static final float SWING = 1.5F; // sideways swing

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void flickcape$submit(PoseStack stack, SubmitNodeCollector collector, int light,
            AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (Config.OTHER_CAPE_MOD) return;
        if (state.isInvisible || !state.showCape || state.skin.cape() == null) return;
        if (state.chestEquipment.has(DataComponents.GLIDER)) return; // vanilla hides the cape for elytra
        ci.cancel();

        // Vanilla already works out lean, step bounce and sideways drag, smoothed every frame.
        float angle = 6.0F + state.capeLean / 2.0F + state.capeFlap;
        float drag = state.capeLean2;
        if (Math.abs(angle - 6.0F) < 0.5F) angle = 6.0F; // fully at rest
        if (Math.abs(drag) < 0.5F) drag = 0.0F;
        float roll = Math.max(-32.0F, Math.min(32.0F, -drag * SWING));
        float[] back = new float[CapeSim.SEGMENTS];
        float[] side = new float[CapeSim.SEGMENTS];
        for (int i = 0; i < CapeSim.SEGMENTS; i++) {
            float t = i / (CapeSim.SEGMENTS - 1.0F);
            float f = Math.max(0.0F, Math.min(1.0F, (t - 0.15F) / 0.75F));
            float bend = 0.75F + FOLD * f * f * (3.0F - 2.0F * f);
            back[i] = (float) Math.toRadians(Math.max(0.0F, Math.min(125.0F, angle * LIFT * bend)));
            side[i] = (float) Math.toRadians(roll * (0.75F + 0.25F * t));
        }

        stack.pushPose();
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) ((RenderLayer<?, ?>) (Object) this).getParentModel();
        model.body.translateAndRotate(stack);
        Equippable worn = state.chestEquipment.get(DataComponents.EQUIPPABLE);
        if (worn != null && worn.slot() == EquipmentSlot.CHEST && worn.assetId().isPresent()) {
            stack.translate(0.0F, -0.053125F, 0.06875F); // sit on top of the chestplate
        }
        collector.submitCustomGeometry(stack, RenderTypes.entityCutoutNoCull(state.skin.cape().texturePath()),
                (pose, out) -> CapeMesh.draw(pose, out, light, back, side));
        stack.popPose();
    }
}
