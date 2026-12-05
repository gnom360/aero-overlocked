package com.aerooverclocked.content.engineering;

import com.aerooverclocked.network.BackpackConfigPayload;
import com.aerooverclocked.network.EngineeringTableActionPayload;
import com.aerooverclocked.registry.ModDataComponents;
import com.aerooverclocked.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/**
 * Holographic Engineering Table GUI:
 * - Disassembles any item into Matter
 * - Synthesizes any registered item from any mod using Matter
 * - Configures Backpack Portable Steam Generator RPM & auto-drive
 */
public class EngineeringTableScreen extends AbstractContainerScreen<EngineeringTableMenu> {
    private EditBox searchBox;
    private EditBox backpackRpmBox;
    private List<Item> filteredItems = List.of();

    public EngineeringTableScreen(EngineeringTableMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 256;
        this.imageHeight = 216;
    }

    @Override
    protected void init() {
        super.init();
        searchBox = new EditBox(font, leftPos + 64, topPos + 22, 176, 16, Component.literal("Search"));
        searchBox.setResponder(this::updateFilter);
        addRenderableWidget(searchBox);
        updateFilter("");

        addRenderableWidget(Button.builder(
                Component.translatable("gui.aero_overclocked.disassemble"),
                btn -> PacketDistributor.sendToServer(
                        new EngineeringTableActionPayload(menu.blockEntity.getBlockPos(), true, ResourceLocation.withDefaultNamespace("air"))
                )).bounds(leftPos + 12, topPos + 100, 74, 18).build());

        backpackRpmBox = new EditBox(font, leftPos + 92, topPos + 100, 62, 18, Component.literal("RPM"));
        backpackRpmBox.setValue("128");
        addRenderableWidget(backpackRpmBox);

        addRenderableWidget(Button.builder(
                Component.translatable("gui.aero_overclocked.configure_backpack"),
                btn -> {
                    int rpm = 128;
                    try {
                        rpm = Math.max(-256, Math.min(256, Integer.parseInt(backpackRpmBox.getValue().trim())));
                    } catch (NumberFormatException ignored) {}
                    PacketDistributor.sendToServer(new BackpackConfigPayload(menu.blockEntity.getBlockPos(), rpm));
                }).bounds(leftPos + 160, topPos + 100, 84, 18).build());
    }

    private void updateFilter(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        filteredItems = BuiltInRegistries.ITEM.stream()
                .filter(item -> q.isEmpty() || item.getDescription().getString().toLowerCase(Locale.ROOT).contains(q))
                .limit(18)
                .toList();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && menu.blockEntity.inventory.getStackInSlot(0).is(ModItems.MATTER.get())) {
            int startX = leftPos + 64;
            int startY = topPos + 44;
            for (int i = 0; i < filteredItems.size(); i++) {
                int col = i % 9;
                int row = i / 9;
                int x = startX + col * 20;
                int y = startY + row * 20;
                if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(filteredItems.get(i));
                    PacketDistributor.sendToServer(new EngineeringTableActionPayload(
                            menu.blockEntity.getBlockPos(), false, id));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        // Holographic translucent cyan frame
        gfx.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xCC0D1B2A);
        gfx.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xFF33E1FF);
        gfx.fill(leftPos + 62, topPos + 42, leftPos + 242, topPos + 88, 0x551B4965);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, Component.translatable("gui.aero_overclocked.hologram_title"), 10, 8, 0x33E1FF, false);
        ItemStack input = menu.blockEntity.inventory.getStackInSlot(0);
        if (input.is(ModItems.MATTER.get())) {
            for (int i = 0; i < filteredItems.size(); i++) {
                int col = i % 9;
                int row = i / 9;
                gfx.renderItem(new ItemStack(filteredItems.get(i)), 64 + col * 20, 44 + row * 20);
            }
        } else if (input.is(ModItems.BACKPACK_STEAM_GENERATOR.get())) {
            int rpm = input.getOrDefault(ModDataComponents.TARGET_RPM.get(), 128);
            gfx.drawString(font, Component.translatable("gui.aero_overclocked.backpack_rpm", rpm), 66, 52, 0x99F3FF, false);
        } else {
            gfx.drawString(font, Component.translatable("gui.aero_overclocked.hologram_hint"), 66, 56, 0x99F3FF, false);
        }
    }
}
