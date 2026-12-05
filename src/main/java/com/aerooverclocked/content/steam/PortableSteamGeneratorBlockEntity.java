package com.aerooverclocked.content.steam;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compact 1-block Portable Steam Generator:
 * - Faster warm-up, lower fuel & water usage, higher steam/SU output.
 * - Right-clicking with a Brass Sheet increases rotation speed & sustains high load with minimal water.
 */
public class PortableSteamGeneratorBlockEntity extends GeneratingKineticBlockEntity {
    private int fuelTicks = 0;
    private int waterMb = 0;
    private int heatProgress = 0; // 0..100 (warms up quickly)
    private boolean brassUpgraded = false;

    public PortableSteamGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isBrassUpgraded() {
        return brassUpgraded;
    }

    public void upgradeWithBrass() {
        this.brassUpgraded = true;
        updateGeneratedRotation();
        setChanged();
    }

    public void addFuel(int ticks) {
        this.fuelTicks += ticks * 2; // 2x fuel efficiency vs standard boiler
        setChanged();
    }

    public void addWater(int mb) {
        this.waterMb = Math.min(8000, this.waterMb + mb);
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        boolean hasWater = waterMb >= (brassUpgraded ? 1 : 2);
        if (fuelTicks > 0 && hasWater) {
            fuelTicks--;
            if (level.getGameTime() % (brassUpgraded ? 4 : 2) == 0) {
                waterMb = Math.max(0, waterMb - 1);
            }
            if (heatProgress < 100) {
                heatProgress = Math.min(100, heatProgress + 5); // Fast optimization
                if (heatProgress == 100) updateGeneratedRotation();
            }
        } else if (heatProgress > 0) {
            heatProgress = Math.max(0, heatProgress - 2);
            if (heatProgress == 0) updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (heatProgress < 20 || fuelTicks <= 0 || waterMb <= 0) return 0;
        return brassUpgraded ? 128.0f : 64.0f;
    }

    @Override
    public float calculateAddedStressCapacity() {
        return brassUpgraded ? 16384.0f : 4096.0f;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("FuelTicks", fuelTicks);
        compound.putInt("WaterMb", waterMb);
        compound.putInt("HeatProgress", heatProgress);
        compound.putBoolean("BrassUpgraded", brassUpgraded);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        fuelTicks = compound.getInt("FuelTicks");
        waterMb = compound.getInt("WaterMb");
        heatProgress = compound.getInt("HeatProgress");
        brassUpgraded = compound.getBoolean("BrassUpgraded");
    }
}
