package dev.flickcape.mixin;

import dev.flickcape.CapeOwner;
import dev.flickcape.CapeSim;
import dev.flickcape.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin implements CapeOwner {
    @Unique private final CapeSim flickcape$sim = new CapeSim();
    @Unique private float flickcape$lastYaw;

    @Override public CapeSim flickcape$sim() { return flickcape$sim; }

    @Inject(method = "tick", at = @At("TAIL"))
    private void flickcape$tick(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        double dx = self.getX() - self.xo, dy = self.getY() - self.yo, dz = self.getZ() - self.zo;
        float yaw = player.yBodyRot;
        float turn = ((yaw - flickcape$lastYaw) % 360 + 540) % 360 - 180;
        flickcape$lastYaw = yaw;
        if (dx * dx + dy * dy + dz * dz > 16) { flickcape$sim.reset(); return; } // teleport
        double r = Math.toRadians(yaw), sin = Math.sin(r), cos = Math.cos(r);
        float forward = (float) (-dx * sin + dz * cos);
        float right = (float) (-dx * cos - dz * sin);
        flickcape$sim.tick(forward, right, (float) dy, turn, Config.VALUES);
    }
}
