package com.aerooverclocked.content.shaft;

import com.aerooverclocked.config.ModConfig;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks overstressed kinetic networks:
 * - If a network stays overstressed past the grace period, it explodes!
 * - If any shaft in the network is reinforced with a Brass Sheet, it mitigates the stress and safely halts instead.
 */
public class OverstressExplosionHandler {
    private static final Map<KineticNetwork, Integer> OVERSTRESS_TICKS = new WeakHashMap<>();
    private static final Set<BlockPos> REINFORCED_SHAFTS = ConcurrentHashMap.newKeySet();

    public static void markShaftReinforced(BlockPos pos) {
        REINFORCED_SHAFTS.add(pos.immutable());
    }

    public static void removeShaftReinforced(BlockPos pos) {
        REINFORCED_SHAFTS.remove(pos);
    }

    public static boolean isShaftReinforced(BlockPos pos) {
        return REINFORCED_SHAFTS.contains(pos);
    }

    public static void onNetworkTick(KineticNetwork network) {
        if (network.members.isEmpty()) return;

        boolean hasReinforced = network.members.keySet().stream()
                .anyMatch(be -> isShaftReinforced(be.getBlockPos()));

        if (network.calculateStress() > network.calculateCapacity()) {
            if (hasReinforced) {
                // Brass reinforcement absorbs/mitigates shock: stops safely without exploding
                OVERSTRESS_TICKS.remove(network);
                return;
            }
            int ticks = OVERSTRESS_TICKS.getOrDefault(network, 0) + 1;
            if (ticks >= ModConfig.OVERSTRESS_EXPLOSION_TICKS.get()) {
                OVERSTRESS_TICKS.remove(network);
                KineticBlockEntity victim = network.members.keySet().iterator().next();
                Level level = victim.getLevel();
                if (level != null && !level.isClientSide) {
                    BlockPos pos = victim.getBlockPos();
                    level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            ModConfig.OVERSTRESS_EXPLOSION_POWER.get().floatValue(), Level.ExplosionInteraction.BLOCK);
                }
            } else {
                OVERSTRESS_TICKS.put(network, ticks);
            }
        } else {
            OVERSTRESS_TICKS.remove(network);
        }
    }
}
