package fun.lastgrief.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KeyBinds {
    public static boolean enabled = true;
    public static int keyCode = GLFW.GLFW_KEY_G;
    public static String command = "/home 1";
    private static boolean wasDown = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!enabled || client.player == null || client.currentScreen != null || keyCode < 0) {
                wasDown = false;
                return;
            }
            boolean down = InputUtil.isKeyPressed(client.getWindow().getHandle(), keyCode);
            if (down && !wasDown) {
                send(client);
            }
            wasDown = down;
        });
    }

    public static void send(MinecraftClient client) {
        if (client.player == null || client.player.networkHandler == null) return;
        String cmd = command.trim();
        if (cmd.isEmpty()) return;
        if (cmd.startsWith("/")) {
            client.player.networkHandler.sendChatCommand(cmd.substring(1));
        } else {
            client.player.networkHandler.sendChatMessage(cmd);
        }
    }

    public static String keyName() {
        if (keyCode < 0) return "NONE";
        return InputUtil.fromKeyCode(keyCode, 0).getLocalizedText().getString().toUpperCase();
    }

    public static class BindScreen extends Screen {
        private final Screen parent;
        private TextFieldWidget cmdField;
        private ButtonWidget keyBtn;
        private boolean listening = false;

        public BindScreen(Screen parent) {
            super(Text.literal("Настройка бинда"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2 - 100;
            int cy = this.height / 2 - 42;

            keyBtn = addDrawableChild(ButtonWidget.builder(
                Text.literal("Клавиша: [" + keyName() + "]"),
                btn -> {
                    listening = true;
                    btn.setMessage(Text.literal("Нажми любую клавишу..."));
                }
            ).dimensions(cx, cy, 200, 22).build());

            cmdField = new TextFieldWidget(this.textRenderer, cx, cy + 28, 200, 20, Text.literal("Команда"));
            cmdField.setMaxLength(100);
            cmdField.setText(command);
            addDrawableChild(cmdField);

            addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить"), btn -> {
                command = cmdField.getText();
                if (this.client != null) this.client.setScreen(parent);
            }).dimensions(cx, cy + 56, 97, 22).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), btn -> {
                if (this.client != null) this.client.setScreen(parent);
            }).dimensions(cx + 103, cy + 56, 97, 22).build());
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (listening) {
                if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                    KeyBinds.keyCode = -1;
                } else {
                    KeyBinds.keyCode = keyCode;
                }
                listening = false;
                keyBtn.setMessage(Text.literal("Клавиша: [" + keyName() + "]"));
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }
}
