package com.aerooverclocked.content.backpack;

import com.aerooverclocked.config.ModConfig;
import com.aerooverclocked.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Wearable Backpack Portable Steam Generator:
 * - Worn in the chest slot, no durability.
 * - Holds up to 62,000 mB (62 liters) of water, filled by standing near a working Mechanical Pump.
 * - Consumes coal from player inventory to spin any targeted shaft at the configured RPM for up to 3 hours.
 */
public class BackpackSteamGeneratorItem extends ArmorItem {
    public BackpackSteamGeneratorItem(Properties properties) {
        super(ArmorMaterials.IRON, Type.CHESTPLATE, properties.durability(0));
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    public static int getWaterMb(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.WATER_MB.get(), 0);
    }

    public static void setWaterMb(ItemStack stack, int mb) {
        int max = ModConfig.BACKPACK_WATER_CAPACITY_MB.get();
        stack.set(ModDataComponents.WATER_MB.get(), Math.max(0, Math.min(max, mb)));
    }

    public static int getTargetRpm(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.TARGET_RPM.get(), 128);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int water = getWaterMb(stack);
        int max = ModConfig.BACKPACK_WATER_CAPACITY_MB.get();
        int rpm = getTargetRpm(stack);
        tooltip.add(Component.translatable("tooltip.aero_overclocked.water", water, max).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.aero_overclocked.rpm", rpm).withStyle(ChatFormatting.GOLD));
    }
}
