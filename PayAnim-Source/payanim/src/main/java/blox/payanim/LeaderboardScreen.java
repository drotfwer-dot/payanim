package blox.payanim;

import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LeaderboardScreen extends Screen {
    public LeaderboardScreen() {
        super(Component.literal("PayAnim Rangliste"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Einstellungen"), b ->
                Minecraft.getInstance().setScreen(new SettingsScreen(this)))
                .bounds(width / 2 - 90, height / 2 + 98, 88, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Schließen"), b -> onClose())
                .bounds(width / 2 + 2, height / 2 + 98, 88, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float d) {
        super.renderBackground(g, mx, my, d);
        g.fill(width / 2 - 130, height / 2 - 115, width / 2 + 130, height / 2 + 125, 0xE0101018);
        g.fill(width / 2 - 130, height / 2 - 115, width / 2 + 130, height / 2 - 113, 0xFFFFD24A);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        String title = "TOP 10 - Am meisten bezahlt";
        g.drawString(font, title, width / 2 - font.width(title) / 2, height / 2 - 106, 0xFFFFD24A, true);

        List<Map.Entry<String, Double>> top = Stats.top(10);
        if (top.isEmpty()) {
            String s = "Noch keine Zahlungen erhalten";
            g.drawString(font, s, width / 2 - font.width(s) / 2, height / 2, 0xFFAAAAAA, true);
        }
        double max = top.isEmpty() ? 1 : top.get(0).getValue();
        int[] medal = {0xFFFFD24A, 0xFFC8C8D0, 0xFFCD7F32};
        for (int i = 0; i < top.size(); i++) {
            int y = height / 2 - 90 + i * 18;
            int c = i < 3 ? medal[i] : 0xFF8C7CFF;
            int barW = (int) (150 * (top.get(i).getValue() / max));
            g.fill(width / 2 - 100, y - 1, width / 2 - 100 + 200, y + 11, 0x40FFFFFF);
            g.fill(width / 2 - 100, y - 1, width / 2 - 100 + Math.max(2, barW) + 50, y + 11, (0x55 << 24) | (c & 0xFFFFFF));
            g.drawString(font, "#" + (i + 1), width / 2 - 124, y + 1, c, true);
            g.drawString(font, top.get(i).getKey(), width / 2 - 96, y + 1, 0xFFFFFFFF, true);
            String amt = "$" + Animation.fmt(top.get(i).getValue());
            g.drawString(font, amt, width / 2 + 96 - font.width(amt), y + 1, c, true);
        }
        String credit = "Made by Blox";
        g.drawString(font, credit, width / 2 - font.width(credit) / 2, height / 2 + 78, 0xFF9C8CFF, true);
    }
}
