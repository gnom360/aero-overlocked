package com.aerooverclocked.content.steam;

import com.aerooverclocked.registry.ModBlockEntities;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PortableSteamGeneratorBlock extends DirectionalKineticBlock implements IBE<PortableSteamGeneratorBlockEntity> {

    public PortableSteamGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                            Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof PortableSteamGeneratorBlockEntity be) {
            if (stack.is(AllItems.BRASS_SHEET.get()) && !be.isBrassUpgraded()) {
                if (!level.isClientSide) {
                    be.upgradeWithBrass();
                    if (!player.isCreative()) stack.shrink(1);
                    player.displayClientMessage(Component.translatable("msg.aero_overclocked.steam_upgraded"), true);
                }
                return ItemInteractionResult.SUCCESS;
            }
            if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL) || stack.is(Items.BLAZE_POWDER)) {
                if (!level.isClientSide) {
                    be.addFuel(1600);
                    if (!player.isCreative()) stack.shrink(1);
                    player.displayClientMessage(Component.translatable("msg.aero_overclocked.fuel_added"), true);
                }
                return ItemInteractionResult.SUCCESS;
            }
            if (stack.is(Items.WATER_BUCKET)) {
                if (!level.isClientSide) {
                    be.addWater(1000);
                    if (!player.isCreative()) {
                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    }
                }
                return ItemInteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Class<PortableSteamGeneratorBlockEntity> getBlockEntityClass() {
        return PortableSteamGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PortableSteamGeneratorBlockEntity> getBlockEntityType() {
        return ModBlockEntities.PORTABLE_STEAM_GENERATOR.get();
    }
}
