package fun.lastgrief.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class VisualsScreen extends Screen {
    private static final List<Panel> PANELS = new ArrayList<>();
    private Panel draggingPanel = null;
    private int dragX = 0;
    private int dragY = 0;

    private static final int[] THEMES = {0xFF6C72FF, 0xFF38BDF8, 0xFFF43F5E, 0xFF10B981};
    private static int themeIndex = 0;

    public VisualsScreen() {
        super(Text.literal("LastVisuals ClickGUI"));
    }

    @Override
    protected void init() {
        if (PANELS.isEmpty()) {
            int startX = this.width / 2 - 195;
            int startY = this.height / 2 - 70;

            Panel visuals = new Panel("Visuals", startX, startY);
            visuals.items.add(new ModuleItem(
                () -> "HitParticles",
                () -> HitParticles.enabled,
                () -> HitParticles.enabled = !HitParticles.enabled,
                null
            ));
            visuals.items.add(new ModuleItem(
                () -> "Accent Theme",
                () -> true,
                () -> {
                    themeIndex = (themeIndex + 1) % THEMES.length;
                    LastVisualsClient.accent = THEMES[themeIndex];
                },
                null
            ));

            Panel hud = new Panel("HUD", startX + 135, startY);
            hud.items.add(new ModuleItem(
                () -> "Watermark",
                () -> LastVisualsClient.watermark,
                () -> LastVisualsClient.watermark = !LastVisualsClient.watermark,
                null
            ));
            hud.items.add(new ModuleItem(
                () -> "Show FPS",
                () -> LastVisualsClient.showFps,
                () -> LastVisualsClient.showFps = !LastVisualsClient.showFps,
                null
            ));
            hud.items.add(new ModuleItem(
                () -> "TargetHUD",
                () -> TargetHUD.enabled,
                () -> TargetHUD.enabled = !TargetHUD.enabled,
                () -> {
                    TargetHUD.posX = -1;
                    TargetHUD.posY = -1;
                }
            ));

            Panel misc = new Panel("Misc", startX + 270, startY);
            misc.items.add(new ModuleItem(
                () -> "AutoSprint",
                () -> AutoSprint.enabled,
                () -> AutoSprint.enabled = !AutoSprint.enabled,
                null
            ));
            misc.items.add(new ModuleItem(
                () -> "KeyBinds [" + KeyBinds.keyName() + "]",
                () -> KeyBinds.enabled,
                () -> KeyBinds.enabled = !KeyBinds.enabled,
                () -> {
                    if (this.client != null) {
                        this.client.setScreen(new KeyBinds.BindScreen(this));
                    }
                }
            ));

            PANELS.add(visuals);
            PANELS.add(hud);
            PANELS.add(misc);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x66090A10);

        if (draggingPanel != null) {
            draggingPanel.x = mouseX - dragX;
            draggingPanel.y = mouseY - dragY;
        }

        int accent = LastVisualsClient.accent;
        for (Panel p : PANELS) {
            int w = 124;
            int headerH = 22;

            ctx.fill(p.x, p.y, p.x + w, p.y + headerH, 0xF0151726);
            ctx.fill(p.x, p.y + headerH - 2, p.x + w, p.y + headerH, accent);
            ctx.drawTextWithShadow(this.textRenderer, p.title, p.x + 8, p.y + 7, 0xFFF3F4F8);

            String arrow = p.expanded ? "-" : "+";
            int aw = this.textRenderer.getWidth(arrow);
            ctx.drawTextWithShadow(this.textRenderer, arrow, p.x + w - aw - 8, p.y + 7, 0xFF9AA0BA);

            if (!p.expanded) continue;

            int curY = p.y + headerH;
            for (ModuleItem item : p.items) {
                int rowH = 20;
                boolean hovered = mouseX >= p.x && mouseX <= p.x + w && mouseY >= curY && mouseY < curY + rowH;
                boolean active = item.enabled.getAsBoolean();

                int bg = hovered ? 0xEE1E2136 : 0xE611121C;
                ctx.fill(p.x, curY, p.x + w, curY + rowH, bg);
                if (active) {
                    ctx.fill(p.x, curY, p.x + 2, curY + rowH, accent);
                }

                int textColor = active ? 0xFFFFFFFF : 0xFF8C92AC;
                ctx.drawTextWithShadow(this.textRenderer, item.name.get(), p.x + 8, curY + 6, textColor);
                curY += rowH;
            }
        }

        String hint = "ЛКМ: вкл/выкл | ПКМ по модулю: настройка | Тащи за шапку";
        int hw = this.textRenderer.getWidth(hint);
        ctx.drawTextWithShadow(this.textRenderer, hint, this.width / 2 - hw / 2, this.height - 20, 0xFF9AA0BA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int w = 124;
        int headerH = 22;

        for (int i = PANELS.size() - 1; i >= 0; i--) {
            Panel p = PANELS.get(i);
            if (mouseX >= p.x && mouseX <= p.x + w && mouseY >= p.y && mouseY <= p.y + headerH) {
                if (button == 0) {
                    draggingPanel = p;
                    dragX = (int) mouseX - p.x;
                    dragY = (int) mouseY - p.y;
                    PANELS.remove(i);
                    PANELS.add(p);
                    return true;
                } else if (button == 1) {
                    p.expanded = !p.expanded;
                    return true;
                }
            }

            if (!p.expanded) continue;
            int curY = p.y + headerH;
            for (ModuleItem item : p.items) {
                int rowH = 20;
                if (mouseX >= p.x && mouseX <= p.x + w && mouseY >= curY && mouseY < curY + rowH) {
                    if (button == 0) {
                        item.onLeftClick.run();
                        return true;
                    } else if (button == 1 && item.onRightClick != null) {
                        item.onRightClick.run();
                        return true;
                    }
                }
                curY += rowH;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) draggingPanel = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class Panel {
        final String title;
        int x;
        int y;
        boolean expanded = true;
        final List<ModuleItem> items = new ArrayList<>();

        Panel(String title, int x, int y) {
            this.title = title;
            this.x = x;
            this.y = y;
        }
    }

    private static class ModuleItem {
        final java.util.function.Supplier<String> name;
        final BooleanSupplier enabled;
        final Runnable onLeftClick;
        final Runnable onRightClick;

        ModuleItem(
            java.util.function.Supplier<String> name,
            BooleanSupplier enabled,
            Runnable onLeftClick,
            Runnable onRightClick
        ) {
            this.name = name;
            this.enabled = enabled;
            this.onLeftClick = onLeftClick;
            this.onRightClick = onRightClick;
        }
    }
}

