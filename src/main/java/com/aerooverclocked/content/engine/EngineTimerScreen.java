package com.aerooverclocked.content.engine;

import com.aerooverclocked.network.EngineTimerPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class EngineTimerScreen extends AbstractContainerScreen<EngineTimerMenu> {
    private EditBox rpmBox;
    private EditBox delaySecBox;
    private EditBox runSecBox;
    private EditBox pauseSecBox;
    private boolean timerEnabled;
    private boolean loopEnabled;

    public EngineTimerScreen(EngineTimerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 220;
        this.imageHeight = 185;
        this.timerEnabled = menu.initialData.timerEnabled;
        this.loopEnabled = menu.initialData.loop;
    }

    @Override
    protected void init() {
        super.init();
        int cx = leftPos + 115;

        rpmBox = new EditBox(font, cx, topPos + 24, 80, 16, Component.literal("RPM"));
        rpmBox.setValue(String.valueOf(menu.initialData.targetRpm));
        rpmBox.setEditable(menu.initialData.brassUpgraded);
        addRenderableWidget(rpmBox);

        delaySecBox = new EditBox(font, cx, topPos + 50, 80, 16, Component.literal("Delay"));
        delaySecBox.setValue(String.valueOf(menu.initialData.startDelayTicks / 20));
        addRenderableWidget(delaySecBox);

        runSecBox = new EditBox(font, cx, topPos + 76, 80, 16, Component.literal("Run"));
        runSecBox.setValue(String.valueOf(menu.initialData.runDurationTicks / 20));
        addRenderableWidget(runSecBox);

        pauseSecBox = new EditBox(font, cx, topPos + 102, 80, 16, Component.literal("Pause"));
        pauseSecBox.setValue(String.valueOf(menu.initialData.pauseTicks / 20));
        addRenderableWidget(pauseSecBox);

        addRenderableWidget(Button.builder(
                Component.translatable("gui.aero_overclocked.timer_toggle", timerEnabled ? "ON" : "OFF"),
                btn -> {
                    timerEnabled = !timerEnabled;
                    btn.setMessage(Component.translatable("gui.aero_overclocked.timer_toggle", timerEnabled ? "ON" : "OFF"));
                }).bounds(leftPos + 15, topPos + 128, 90, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable("gui.aero_overclocked.loop_toggle", loopEnabled ? "ON" : "OFF"),
                btn -> {
                    loopEnabled = !loopEnabled;
                    btn.setMessage(Component.translatable("gui.aero_overclocked.loop_toggle", loopEnabled ? "ON" : "OFF"));
                }).bounds(leftPos + 115, topPos + 128, 90, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable("gui.aero_overclocked.apply"),
                btn -> {
                    int rpm = parseOrDefault(rpmBox.getValue(), 64, -256, 256);
                    int delay = parseOrDefault(delaySecBox.getValue(), 120, 0, 36000) * 20;
                    int run = parseOrDefault(runSecBox.getValue(), 60, 1, 36000) * 20;
                    int pause = parseOrDefault(pauseSecBox.getValue(), 10, 0, 36000) * 20;
                    PacketDistributor.sendToServer(new EngineTimerPayload(
                            menu.enginePos, rpm, timerEnabled, delay, run, pause, loopEnabled
                    ));
                    onClose();
                }).bounds(leftPos + 60, topPos + 155, 100, 20).build());
    }

    private int parseOrDefault(String text, int def, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(text.trim())));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        gfx.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xCC181B24);
        gfx.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xFF47C7FF);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, title, 12, 8, 0x47C7FF, false);
        gfx.drawString(font, Component.translatable("gui.aero_overclocked.rpm"), 15, 28, 0xFFFFFF, false);
        gfx.drawString(font, Component.translatable("gui.aero_overclocked.delay_sec"), 15, 54, 0xFFFFFF, false);
        gfx.drawString(font, Component.translatable("gui.aero_overclocked.run_sec"), 15, 80, 0xFFFFFF, false);
        gfx.drawString(font, Component.translatable("gui.aero_overclocked.pause_sec"), 15, 106, 0xFFFFFF, false);
    }
}
