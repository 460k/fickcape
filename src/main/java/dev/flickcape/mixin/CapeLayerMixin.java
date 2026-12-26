package dev.flickcape.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.flickcape.CapeMesh;
import dev.flickcape.CapePose;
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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void flickcape$submit(PoseStack stack, SubmitNodeCollector collector, int light,
            AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        float[] back = ((CapePose) state).flickcape$back();
        float[] side = ((CapePose) state).flickcape$side();
        if (Config.OTHER_CAPE_MOD || back == null) return;
        if (state.isInvisible || !state.showCape || state.skin.cape() == null) return;
        if (state.chestEquipment.has(DataComponents.GLIDER)) return; // vanilla hides the cape for elytra
        ci.cancel();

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
