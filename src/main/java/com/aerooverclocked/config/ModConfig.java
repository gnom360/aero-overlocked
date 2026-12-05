package com.aerooverclocked.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ModConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue OVERSTRESS_EXPLOSION_TICKS;
    public static final ModConfigSpec.DoubleValue OVERSTRESS_EXPLOSION_POWER;
    public static final ModConfigSpec.IntValue BACKPACK_WATER_CAPACITY_MB;
    public static final ModConfigSpec.IntValue BACKPACK_MAX_RUNTIME_TICKS;
    public static final ModConfigSpec.IntValue ENGINEERING_TABLE_STRESS_IMPACT;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("overstress");
        OVERSTRESS_EXPLOSION_TICKS = builder
                .comment("Ticks an overstressed kinetic network can run before exploding unless reinforced with a Brass Sheet.")
                .defineInRange("overstressExplosionTicks", 100, 20, 1200);
        OVERSTRESS_EXPLOSION_POWER = builder
                .comment("Explosion power when an unreinforced kinetic network overstresses.")
                .defineInRange("overstressExplosionPower", 3.5, 1.0, 10.0);
        builder.pop();

        builder.push("backpack_steam_generator");
        BACKPACK_WATER_CAPACITY_MB = builder
                .comment("Water capacity in millibuckets (62,000 mB = 62 liters/buckets).")
                .defineInRange("waterCapacityMb", 62000, 1000, 500000);
        BACKPACK_MAX_RUNTIME_TICKS = builder
                .comment("Continuous max-speed runtime in ticks (216,000 ticks = 3 hours).")
                .defineInRange("maxRuntimeTicks", 216000, 1200, 1000000);
        builder.pop();

        builder.push("engineering_table");
        ENGINEERING_TABLE_STRESS_IMPACT = builder
                .comment("Base stress impact multiplier for the Engineering Table.")
                .defineInRange("stressImpactMultiplier", 128, 16, 1024);
        builder.pop();

        SPEC = builder.build();
    }
}
