package fun.lastgrief.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public class TargetHUD {
    public static boolean enabled = true;
    public static int posX = -1;
    public static int posY = -1;

    private static float animatedHp = 20f;
    private static boolean dragging = false;
    private static int dragOffsetX = 0;
    private static int dragOffsetY = 0;

    private static final int WIDTH = 150;
    private static final int HEIGHT = 34;

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof ChatScreen)) return;
            dragging = false;

            ScreenMouseEvents.afterMouseClick(screen).register((scr, mouseX, mouseY, button) -> {
                if (!enabled || button != 0) return;
                int x = getX(scaledWidth);
                int y = getY(scaledHeight);
                if (mouseX >= x && mouseX <= x + WIDTH && mouseY >= y && mouseY <= y + HEIGHT) {
                    dragging = true;
                    dragOffsetX = (int) mouseX - x;
                    dragOffsetY = (int) mouseY - y;
                }
            });

            ScreenMouseEvents.afterMouseRelease(screen).register((scr, mouseX, mouseY, button) -> {
                if (button == 0) dragging = false;
            });

            ScreenEvents.afterRender(screen).register((scr, ctx, mouseX, mouseY, tickDelta) -> {
                if (!enabled || client.player == null) return;
                if (dragging) {
                    posX = MathHelper.clamp(mouseX - dragOffsetX, 4, scaledWidth - WIDTH - 4);
                    posY = MathHelper.clamp(mouseY - dragOffsetY, 4, scaledHeight - HEIGHT - 4);
                }
                int x = getX(scaledWidth);
                int y = getY(scaledHeight);
                drawCard(ctx, client, x, y, client.player.getName().getString() + " (HUD)", 20f, 20f);
            });
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!enabled || mc.player == null || mc.options.hudHidden) return;
            if (mc.currentScreen instanceof ChatScreen) return;
            if (!(mc.targetedEntity instanceof LivingEntity target) || !target.isAlive()) return;

            float maxHp = Math.max(1f, target.getMaxHealth());
            float hp = MathHelper.clamp(target.getHealth(), 0f, maxHp);
            animatedHp += (hp - animatedHp) * 0.25f;

            int x = getX(mc.getWindow().getScaledWidth());
            int y = getY(mc.getWindow().getScaledHeight());
            drawCard(ctx, mc, x, y, target.getName().getString(), hp, maxHp);
        });
    }

    private static int getX(int screenW) {
        if (posX < 0) posX = screenW / 2 - WIDTH / 2;
        return posX;
    }

    private static int getY(int screenH) {
        if (posY < 0) posY = screenH - 96;
        return posY;
    }

    private static void drawCard(DrawContext ctx, MinecraftClient mc, int x, int y, String name, float hp, float maxHp) {
        String hpText = String.format("%.1f / %.0f HP", hp, maxHp);

        ctx.fill(x, y, x + WIDTH, y + HEIGHT, 0xCC11121C);
        ctx.fill(x, y, x + 2, y + HEIGHT, LastVisualsClient.accent);

        ctx.drawTextWithShadow(mc.textRenderer, name, x + 8, y + 6, 0xFFF3F4F8);
        int hpW = mc.textRenderer.getWidth(hpText);
        ctx.drawTextWithShadow(mc.textRenderer, hpText, x + WIDTH - hpW - 7, y + 6, 0xFF9AA0BA);

        int barX = x + 8;
        int barY = y + 21;
        int barW = WIDTH - 16;
        float ratio = (mc.currentScreen instanceof ChatScreen) ? 1f : MathHelper.clamp(animatedHp / maxHp, 0f, 1f);
        int fillW = Math.round(barW * ratio);
        ctx.fill(barX, barY, barX + barW, barY + 5, 0xFF26293D);
        ctx.fill(barX, barY, barX + fillW, barY + 5, LastVisualsClient.accent);
    }
}
