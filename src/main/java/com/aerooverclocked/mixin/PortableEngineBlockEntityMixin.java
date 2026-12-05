package com.aerooverclocked.mixin;

import com.aerooverclocked.content.engine.IUpgradablePortableEngine;
import com.aerooverclocked.content.engine.PortableEngineUpgradeData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin targeting Create Aeronautics' PortableEngineBlockEntity.
 * Marked @Pseudo so the project compiles cleanly even if package names shift between Aeronautics releases.
 */
@Pseudo
@Mixin(targets = "com.creators_of_aeronautics.aeronautics.content.engine.PortableEngineBlockEntity", remap = false)
public class PortableEngineBlockEntityMixin implements IUpgradablePortableEngine {
    @Unique
    private final PortableEngineUpgradeData aeroOverclocked$upgradeData = new PortableEngineUpgradeData();

    @Override
    public PortableEngineUpgradeData aeroOverclocked$getUpgradeData() {
        return aeroOverclocked$upgradeData;
    }

    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void aeroOverclocked$tickTimer(CallbackInfo ci) {
        aeroOverclocked$upgradeData.tickAlgorithm();
    }

    @Inject(method = "getGeneratedSpeed", at = @At("RETURN"), cancellable = true, require = 0)
    private void aeroOverclocked$modifySpeed(CallbackInfoReturnable<Float> cir) {
        if (!aeroOverclocked$upgradeData.shouldSpinNow()) {
            cir.setReturnValue(0.0f);
            return;
        }
        if (aeroOverclocked$upgradeData.brassUpgraded && cir.getReturnValue() != 0.0f) {
            float sign = Math.signum(cir.getReturnValue());
            cir.setReturnValue(sign * Math.abs(aeroOverclocked$upgradeData.targetRpm));
        }
    }

    @Inject(method = "calculateAddedStressCapacity", at = @At("RETURN"), cancellable = true, require = 0)
    private void aeroOverclocked$boostCapacity(CallbackInfoReturnable<Float> cir) {
        if (aeroOverclocked$upgradeData.precisionUpgraded) {
            cir.setReturnValue(cir.getReturnValue() * 2.0f);
        }
    }

    @Inject(method = "write", at = @At("TAIL"), require = 0)
    private void aeroOverclocked$writeNbt(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        tag.put("AeroOverclockedUpgrade", aeroOverclocked$upgradeData.save());
    }

    @Inject(method = "read", at = @At("TAIL"), require = 0)
    private void aeroOverclocked$readNbt(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (tag.contains("AeroOverclockedUpgrade")) {
            aeroOverclocked$upgradeData.load(tag.getCompound("AeroOverclockedUpgrade"));
        }
    }
}
