package fun.lastgrief.visuals;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class VisualsScreen extends Screen {
    private ButtonWidget bindBtn;

    public VisualsScreen() {
        super(Text.literal("LastVisuals"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2 - 95;
        int cy = this.height / 2 - 54;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Watermark: " + (LastVisualsClient.watermark ? "ON" : "OFF")),
            btn -> {
                LastVisualsClient.watermark = !LastVisualsClient.watermark;
                btn.setMessage(Text.literal("Watermark: " + (LastVisualsClient.watermark ? "ON" : "OFF")));
            }
        ).dimensions(cx, cy, 190, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("FPS: " + (LastVisualsClient.showFps ? "ON" : "OFF")),
            btn -> {
                LastVisualsClient.showFps = !LastVisualsClient.showFps;
                btn.setMessage(Text.literal("FPS: " + (LastVisualsClient.showFps ? "ON" : "OFF")));
            }
        ).dimensions(cx, cy + 28, 190, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("HitParticles: " + (HitParticles.enabled ? "ON" : "OFF")),
            btn -> {
                HitParticles.enabled = !HitParticles.enabled;
                btn.setMessage(Text.literal("HitParticles: " + (HitParticles.enabled ? "ON" : "OFF")));
            }
        ).dimensions(cx, cy + 56, 190, 22).build());

        bindBtn = addDrawableChild(ButtonWidget.builder(
            Text.literal("KeyBinds: " + (KeyBinds.enabled ? "ON" : "OFF") + " [" + KeyBinds.keyName() + "] (ПКМ)"),
            btn -> {
                KeyBinds.enabled = !KeyBinds.enabled;
                btn.setMessage(Text.literal("KeyBinds: " + (KeyBinds.enabled ? "ON" : "OFF") + " [" + KeyBinds.keyName() + "] (ПКМ)"));
            }
        ).dimensions(cx, cy + 84, 190, 22).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && bindBtn != null && bindBtn.isMouseOver(mouseX, mouseY) && this.client != null) {
            this.client.setScreen(new KeyBinds.BindScreen(this));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
