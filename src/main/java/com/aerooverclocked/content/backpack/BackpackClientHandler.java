package com.aerooverclocked.content.backpack;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.network.BackpackDrivePayload;
import com.aerooverclocked.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AeroOverclockedMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class BackpackClientHandler {
    public static final KeyMapping DRIVE_SHAFT_KEY = new KeyMapping(
            "key.aero_overclocked.drive_shaft",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.aero_overclocked"
    );

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(DRIVE_SHAFT_KEY);
    }

    @EventBusSubscriber(modid = AeroOverclockedMod.MOD_ID, value = Dist.CLIENT)
    public static class ClientTicks {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;
            if (!mc.player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.BACKPACK_STEAM_GENERATOR.get())) return;

            if (DRIVE_SHAFT_KEY.isDown() && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                PacketDistributor.sendToServer(new BackpackDrivePayload(hit.getBlockPos()));
            }
        }
    }
}
