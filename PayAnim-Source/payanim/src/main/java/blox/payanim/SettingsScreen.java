package blox.payanim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private static final double[] MINS = {1, 100, 1_000, 10_000, 100_000};
    private Button bEnabled, bSound, bIntensity, bMin, bStyle;

    public SettingsScreen(Screen parent) {
        super(Component.literal("PayAnim"));
        this.parent = parent;
    }

    private String onOff(boolean b) {
        return b ? "AN" : "AUS";
    }

    private void refresh() {
        bEnabled.setMessage(Component.literal("Animation: " + onOff(Config.enabled)));
        bSound.setMessage(Component.literal("Sound: " + onOff(Config.sound)));
        bIntensity.setMessage(Component.literal("Stärke: "
                + (Config.intensity == 0 ? "Leicht" : Config.intensity == 2 ? "Stark" : "Normal")));
        bMin.setMessage(Component.literal("Ab Betrag: $" + Animation.fmt(Config.minAmount)));
        bStyle.setMessage(Component.literal("Stil: "
                + (Config.style == 0 ? "Voll" : Config.style == 1 ? "Nur Banner" : "Nur Konfetti")));
    }

    private Button add(int y, Button.OnPress press) {
        return addRenderableWidget(Button.builder(Component.empty(), press)
                .bounds(width / 2 - 90, y, 180, 20).build());
    }

    @Override
    protected void init() {
        int y = height / 2 - 80;
        bEnabled = add(y, b -> { Config.enabled = !Config.enabled; Config.save(); refresh(); });
        bSound = add(y + 24, b -> { Config.sound = !Config.sound; Config.save(); refresh(); });
        bIntensity = add(y + 48, b -> { Config.intensity = (Config.intensity + 1) % 3; Config.save(); refresh(); });
        bStyle = add(y + 72, b -> { Config.style = (Config.style + 1) % 3; Config.save(); refresh(); });
        bMin = add(y + 96, b -> {
            int i = 0;
            for (int k = 0; k < MINS.length; k++) if (MINS[k] == Config.minAmount) i = k;
            Config.minAmount = MINS[(i + 1) % MINS.length];
            Config.save();
            refresh();
        });
        addRenderableWidget(Button.builder(Component.literal("Testen ($250.000)"), b ->
                Animation.trigger(250_000, "Test")).bounds(width / 2 - 90, y + 120, 180, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zurück"), b -> onClose())
                .bounds(width / 2 - 90, y + 144, 180, 20).build());
        refresh();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        super.renderBackground(g, mx, my, d);
        g.fill(width / 2 - 110, height / 2 - 108, width / 2 + 110, height / 2 + 105, 0xE0101018);
        g.fill(width / 2 - 110, height / 2 - 108, width / 2 + 110, height / 2 - 106, 0xFF7C5CFF);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        String t = "PayAnim Einstellungen";
        g.drawString(font, t, width / 2 - font.width(t) / 2, height / 2 - 100, 0xFFFFFFFF, true);
        String credit = "Made by Blox";
        g.drawString(font, credit, width / 2 - font.width(credit) / 2, height / 2 + 92, 0xFF9C8CFF, true);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }
}
