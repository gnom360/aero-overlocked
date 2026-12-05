package com.aerooverclocked.content.engine;

import net.minecraft.nbt.CompoundTag;

/**
 * Stores upgrade & timer/algorithm state attached to Create Aeronautics Portable Engines.
 */
public class PortableEngineUpgradeData {
    public boolean brassUpgraded = false;
    public boolean precisionUpgraded = false;

    // Configurable rotation speed (when brassUpgraded == true)
    public int targetRpm = 64;

    // Timer / Algorithm (when precisionUpgraded == true)
    public boolean timerEnabled = false;
    public int startDelayTicks = 2400; // Default 2 minutes (2400 ticks)
    public int runDurationTicks = 1200; // Default 1 minute (1200 ticks)
    public int pauseTicks = 200; // Pause before looping
    public boolean loop = true;

    // Runtime state
    public int currentTick = 0;
    public int phase = 0; // 0 = delay, 1 = running, 2 = pause

    public boolean shouldSpinNow() {
        if (!precisionUpgraded || !timerEnabled) {
            return true;
        }
        return phase == 1;
    }

    public void tickAlgorithm() {
        if (!precisionUpgraded || !timerEnabled) {
            return;
        }
        currentTick++;
        if (phase == 0 && currentTick >= startDelayTicks) {
            currentTick = 0;
            phase = 1;
        } else if (phase == 1 && currentTick >= runDurationTicks) {
            currentTick = 0;
            phase = 2;
        } else if (phase == 2 && currentTick >= pauseTicks) {
            currentTick = 0;
            phase = loop ? 0 : 2;
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("BrassUpgraded", brassUpgraded);
        tag.putBoolean("PrecisionUpgraded", precisionUpgraded);
        tag.putInt("TargetRpm", targetRpm);
        tag.putBoolean("TimerEnabled", timerEnabled);
        tag.putInt("StartDelayTicks", startDelayTicks);
        tag.putInt("RunDurationTicks", runDurationTicks);
        tag.putInt("PauseTicks", pauseTicks);
        tag.putBoolean("Loop", loop);
        tag.putInt("CurrentTick", currentTick);
        tag.putInt("Phase", phase);
        return tag;
    }

    public void load(CompoundTag tag) {
        brassUpgraded = tag.getBoolean("BrassUpgraded");
        precisionUpgraded = tag.getBoolean("PrecisionUpgraded");
        if (tag.contains("TargetRpm")) targetRpm = tag.getInt("TargetRpm");
        timerEnabled = tag.getBoolean("TimerEnabled");
        if (tag.contains("StartDelayTicks")) startDelayTicks = tag.getInt("StartDelayTicks");
        if (tag.contains("RunDurationTicks")) runDurationTicks = tag.getInt("RunDurationTicks");
        if (tag.contains("PauseTicks")) pauseTicks = tag.getInt("PauseTicks");
        loop = !tag.contains("Loop") || tag.getBoolean("Loop");
        currentTick = tag.getInt("CurrentTick");
        phase = tag.getInt("Phase");
    }
}
