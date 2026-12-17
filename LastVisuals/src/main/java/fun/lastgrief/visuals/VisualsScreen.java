package fun.lastgrief.visuals;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class VisualsScreen extends Screen {
    public VisualsScreen() {
        super(Text.literal("LastVisuals"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2 - 90;
        int cy = this.height / 2 - 40;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Watermark: " + (LastVisualsClient.watermark ? "ON" : "OFF")),
            btn -> {
                LastVisualsClient.watermark = !LastVisualsClient.watermark;
                btn.setMessage(Text.literal("Watermark: " + (LastVisualsClient.watermark ? "ON" : "OFF")));
            }
        ).dimensions(cx, cy, 180, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("FPS: " + (LastVisualsClient.showFps ? "ON" : "OFF")),
            btn -> {
                LastVisualsClient.showFps = !LastVisualsClient.showFps;
                btn.setMessage(Text.literal("FPS: " + (LastVisualsClient.showFps ? "ON" : "OFF")));
            }
        ).dimensions(cx, cy + 28, 180, 22).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("HitParticles: " + (HitParticles.enabled ? "ON" : "OFF")),
            btn -> {
                HitParticles.enabled = !HitParticles.enabled;
                btn.setMessage(Text.literal("HitParticles: " + (HitParticles.enabled ? "ON" : "OFF")));
            }
        ).dimensions(cx, cy + 56, 180, 22).build());
    }
}
