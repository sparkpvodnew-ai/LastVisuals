package fun.lastgrief.visuals;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.session.Session;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class LastVisualsClient implements ClientModInitializer {
    public static boolean watermark = true;
    public static boolean showFps = true;
    public static int accent = 0xFF6C72FF;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        HitParticles.register();
        KeyBinds.register();
        TargetHUD.register();

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                Screens.getButtons(screen).add(
                    ButtonWidget.builder(
                        Text.literal("Ник: " + client.getSession().getUsername()),
                        btn -> client.setScreen(new NickScreen(screen))
                    ).dimensions(8, 8, 150, 20).build()
                );
            }
        });

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.lastvisuals.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.lastvisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                client.setScreen(new VisualsScreen());
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!watermark || mc.player == null || mc.options.hudHidden) return;
            String text = "LastVisuals | lastgrief.play.hosting"
                + (showFps ? " | " + mc.getCurrentFps() + " FPS" : "");
            int w = mc.textRenderer.getWidth(text) + 14;
            ctx.fill(8, 8, 8 + w, 26, 0xCC11121C);
            ctx.fill(8, 8, 10, 26, accent);
            ctx.drawTextWithShadow(mc.textRenderer, text, 15, 13, 0xFFF3F4F8);
        });
    }

    private static void setSession(MinecraftClient client, Session next) throws Exception {
        for (Field f : MinecraftClient.class.getDeclaredFields()) {
            if (f.getType() == Session.class) {
                f.setAccessible(true);
                f.set(client, next);
                return;
            }
        }
    }

    private static class NickScreen extends Screen {
        private final Screen parent;
        private TextFieldWidget field;

        NickScreen(Screen parent) {
            super(Text.literal("Смена ника"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2 - 90;
            int cy = this.height / 2 - 28;
            field = new TextFieldWidget(this.textRenderer, cx, cy, 180, 20, Text.literal("Ник"));
            field.setMaxLength(16);
            if (this.client != null) {
                field.setText(this.client.getSession().getUsername());
            }
            addDrawableChild(field);

            addDrawableChild(ButtonWidget.builder(Text.literal("Применить"), btn -> {
                if (this.client != null) {
                    String nick = field.getText().trim();
                    if (nick.matches("[A-Za-z0-9_]{3,16}")) {
                        UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + nick).getBytes(StandardCharsets.UTF_8));
                        Session next = new Session(nick, id, "", Optional.empty(), Optional.empty(), Session.AccountType.LEGACY);
                        try {
                            setSession(this.client, next);
                        } catch (Exception ignored) {
                        }
                    }
                    this.client.setScreen(parent);
                }
            }).dimensions(cx, cy + 26, 180, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), btn -> {
                if (this.client != null) this.client.setScreen(parent);
            }).dimensions(cx, cy + 52, 180, 20).build());
        }
    }
}

