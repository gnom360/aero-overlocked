package com.aerooverclocked.content.engine;

import com.aerooverclocked.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class EngineTimerMenu extends AbstractContainerMenu {
    public final BlockPos enginePos;
    public final PortableEngineUpgradeData initialData;

    public EngineTimerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, extraData.readBlockPos(), readData(extraData));
    }

    public EngineTimerMenu(int containerId, Inventory inv, BlockPos pos, PortableEngineUpgradeData data) {
        super(ModMenuTypes.ENGINE_TIMER.get(), containerId);
        this.enginePos = pos;
        this.initialData = data;
    }

    private static PortableEngineUpgradeData readData(FriendlyByteBuf buf) {
        PortableEngineUpgradeData data = new PortableEngineUpgradeData();
        data.brassUpgraded = buf.readBoolean();
        data.precisionUpgraded = buf.readBoolean();
        data.targetRpm = buf.readInt();
        data.timerEnabled = buf.readBoolean();
        data.startDelayTicks = buf.readInt();
        data.runDurationTicks = buf.readInt();
        data.pauseTicks = buf.readInt();
        data.loop = buf.readBoolean();
        return data;
    }

    public static void writeData(FriendlyByteBuf buf, BlockPos pos, PortableEngineUpgradeData data) {
        buf.writeBlockPos(pos);
        buf.writeBoolean(data.brassUpgraded);
        buf.writeBoolean(data.precisionUpgraded);
        buf.writeInt(data.targetRpm);
        buf.writeBoolean(data.timerEnabled);
        buf.writeInt(data.startDelayTicks);
        buf.writeInt(data.runDurationTicks);
        buf.writeInt(data.pauseTicks);
        buf.writeBoolean(data.loop);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(enginePos.getCenter()) <= 64.0;
    }
}
