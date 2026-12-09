package com.coolerpromc.skippingstone.client.hud;

import com.coolerpromc.skippingstone.config.ModCommonConfig;
import com.coolerpromc.skippingstone.item.custom.SkippingStoneItem;
import com.coolerpromc.skippingstone.throwing.logic.PowerMeter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

public class PowerMeterHud implements ContextualBar {
    private static final Identifier BAR_FRAME_SPRITE = Identifier.withDefaultNamespace("hud/experience_bar_background");
    private static final int RED = 0xFFD8403A;
    private static final int YELLOW = 0xFFE8C547;
    private static final int GREEN = 0xFF5ACF4A;
    private static final int MARKER = 0xFFFFFFFF;
    private static final int MARKER_OUTLINE = 0xFF000000;

    private static final PowerMeterHud INSTANCE = new PowerMeterHud();

    private static float lastRenderedCharge;
    private static int lastRenderedTicks = -1;

    @FunctionalInterface
    public interface HudLayer {
        void extract(GuiGraphicsExtractor graphics);
    }

    public static boolean isActive() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.isUsingItem() && player.getUseItem().getItem() instanceof SkippingStoneItem;
    }

    public static void extractInfoBar(GuiGraphicsExtractor graphics, HudLayer vanilla) {
        if (isActive()) {
            INSTANCE.extractBackground(graphics);
        } else {
            vanilla.extract(graphics);
        }
    }

    public static void extractHiddenWhileActive(GuiGraphicsExtractor graphics, HudLayer vanilla) {
        if (!isActive()) {
            vanilla.extract(graphics);
        }
    }

    public static float consumeRenderedCharge(int ticksUsed) {
        float charge = lastRenderedTicks == ticksUsed ? lastRenderedCharge : ticksUsed;
        lastRenderedTicks = -1;
        return charge;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        PowerMeter meter = ModCommonConfig.meterForTier(SkippingStoneItem.getTier(player.getUseItem()));
        float charge = player.getTicksUsingItem(minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        lastRenderedCharge = charge;
        lastRenderedTicks = player.getTicksUsingItem();

        int left = this.left(minecraft.getWindow());
        int top = this.top(minecraft.getWindow());
        int yellowStart = toPixels(meter.yellowStart());
        int greenStart = toPixels(meter.greenStart());

        graphics.blitSprite(GuiPipeline.TEXTURED, BAR_FRAME_SPRITE, left, top, WIDTH, HEIGHT);
        fillZone(graphics, left, top, 0, yellowStart, RED);
        fillZone(graphics, left, top, yellowStart, greenStart, YELLOW);
        fillZone(graphics, left, top, greenStart, WIDTH - greenStart, GREEN);
        fillZone(graphics, left, top, WIDTH - greenStart, WIDTH - yellowStart, YELLOW);
        fillZone(graphics, left, top, WIDTH - yellowStart, WIDTH, RED);

        double position = PowerMeter.position(charge, ModCommonConfig.METER_PERIOD_TICKS.get());
        int markerX = left + (int) Math.round(position * (WIDTH - 1));
        graphics.fill(markerX - 1, top - 2, markerX + 2, top + HEIGHT + 2, MARKER_OUTLINE);
        graphics.fill(markerX, top - 1, markerX + 1, top + HEIGHT + 1, MARKER);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
    }

    private static int toPixels(double fraction) {
        return (int) Math.round(fraction * WIDTH);
    }

    private static void fillZone(GuiGraphicsExtractor graphics, int left, int top, int start, int end, int color) {
        int from = Math.max(start, 1);
        int to = Math.min(end, WIDTH - 1);
        if (to > from) {
            graphics.fill(left + from, top + 1, left + to, top + HEIGHT - 1, color);
        }
    }
}
