package com.aerooverclocked.content.engineering;

import com.aerooverclocked.config.ModConfig;
import com.aerooverclocked.registry.ModItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class EngineeringTableBlockEntity extends KineticBlockEntity implements MenuProvider {
    public final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public EngineeringTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float calculateStressApplied() {
        return ModConfig.ENGINEERING_TABLE_STRESS_IMPACT.get();
    }

    public boolean isPoweredEnough() {
        return Math.abs(getSpeed()) >= 32.0f && !isOverStressed();
    }

    public void disassembleInputToMatter() {
        if (!isPoweredEnough()) return;
        ItemStack input = inventory.getStackInSlot(0);
        if (input.isEmpty() || input.is(ModItems.MATTER.get())) return;

        int matterYield = Math.max(1, input.getRarity().ordinal() + 1);
        ItemStack out = inventory.getStackInSlot(1);
        if (out.isEmpty()) {
            inventory.setStackInSlot(1, new ItemStack(ModItems.MATTER.get(), matterYield));
            input.shrink(1);
        } else if (out.is(ModItems.MATTER.get()) && out.getCount() + matterYield <= out.getMaxStackSize()) {
            out.grow(matterYield);
            input.shrink(1);
        }
    }

    public void synthesizeItemFromMatter(ResourceLocation targetItemId) {
        if (!isPoweredEnough()) return;
        ItemStack input = inventory.getStackInSlot(0);
        if (!input.is(ModItems.MATTER.get())) return;

        Item target = BuiltInRegistries.ITEM.get(targetItemId);
        if (target == null) return;

        ItemStack result = new ItemStack(target, 1);
        if (inventory.getStackInSlot(1).isEmpty()) {
            inventory.setStackInSlot(1, result);
            input.shrink(1);
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Inv", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("Inv")) inventory.deserializeNBT(registries, compound.getCompound("Inv"));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.aero_overclocked.engineering_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new EngineeringTableMenu(containerId, playerInv, this);
    }
}
