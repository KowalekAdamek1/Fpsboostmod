package pl.fpsoverdrive;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class OverdriveScreen extends Screen {
    private String status = "Ready. Hardware analysis is local.";
    private HardwareAnalyzer.Specs specs;

    public OverdriveScreen() { super(Component.literal("FPS OVERDRIVE")); }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 2 - 72;
        addRenderableWidget(Button.builder(Component.literal("MAX. OPTIMIZE"), b -> {
            specs = Optimizer.maxOptimize();
            status = "Applied " + specs.suggested() + " profile. " + specs.logicalCores() + " threads / " + specs.maxMemoryMb() + " MB JVM RAM";
            FpsOverdriveClient.notify("MAX. OPTIMIZE: " + specs.suggested() + " profile applied");
        }).bounds(center - 105, top, 210, 26).build());
        addRenderableWidget(Button.builder(Component.literal("LOW"), b -> setProfile(HardwareAnalyzer.Tier.LOW)).bounds(center - 105, top + 34, 64, 22).build());
        addRenderableWidget(Button.builder(Component.literal("BALANCED"), b -> setProfile(HardwareAnalyzer.Tier.BALANCED)).bounds(center - 32, top + 34, 96, 22).build());
        addRenderableWidget(Button.builder(Component.literal("EXTREME"), b -> setProfile(HardwareAnalyzer.Tier.EXTREME)).bounds(center + 73, top + 34, 64, 22).build());
        addRenderableWidget(Button.builder(Component.literal("SCAN DEVICE"), b -> {
            specs = HardwareAnalyzer.detect();
            status = "Detected: " + specs.logicalCores() + " threads, " + specs.maxMemoryMb() + " MB allocated RAM. Suggested: " + specs.suggested();
        }).bounds(center - 105, top + 64, 210, 22).build());
        addRenderableWidget(Button.builder(Component.literal("DONE"), b -> onClose()).bounds(center - 50, top + 96, 100, 20).build());
    }

    private void setProfile(HardwareAnalyzer.Tier tier) {
        Optimizer.apply(tier);
        status = tier + " profile applied.";
        FpsOverdriveClient.notify(tier + " profile applied");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int center = width / 2;
        graphics.fill(center - 145, height / 2 - 105, center + 145, height / 2 + 132, 0xE8171420);
        graphics.fill(center - 145, height / 2 - 105, center + 145, height / 2 - 102, 0xFF9B55FF);
        graphics.drawCenteredString(font, "FPS OVERDRIVE", center, height / 2 - 94, 0xFFE7D5FF);
        graphics.drawCenteredString(font, "HARDWARE-AWARE PERFORMANCE CONTROL", center, height / 2 - 81, 0xFFBBA6D6);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, status, center, height / 2 + 60, 0xFFE0D6EA);
        graphics.drawCenteredString(font, "Right Shift: open menu", center, height / 2 + 114, 0xFF9B8AAE);
    }

    @Override
    public void onClose() { Minecraft.getInstance().setScreen(null); }
}
