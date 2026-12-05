package com.aerooverclocked.mixin;

import com.aerooverclocked.content.shaft.OverstressExplosionHandler;
import com.simibubi.create.content.kinetics.KineticNetwork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KineticNetwork.class, remap = false)
public class KineticNetworkMixin {
    @Inject(method = "updateStress", at = @At("TAIL"))
    private void aeroOverclocked$onStressUpdate(CallbackInfo ci) {
        OverstressExplosionHandler.onNetworkTick((KineticNetwork) (Object) this);
    }
}
