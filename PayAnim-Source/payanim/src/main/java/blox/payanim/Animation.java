package blox.payanim;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class Animation {
    private static final List<Anim> ACTIVE = new ArrayList<>();
    private static final Random RND = new Random();

    private static class Anim {
        double amount;
        String from;
        long start;
        long dur;
        int tier;
        float[][] parts; // x, speed, size, phase
    }

    public static int tier(double a) {
        if (a < 1_000) return 0;
        if (a < 100_000) return 1;
        if (a < 1_000_000) return 2;
        if (a < 1_000_000_000) return 3;
        return 4;
    }

    public static String fmt(double a) {
        if (a >= 1e9) return trim(a / 1e9) + "B";
        if (a >= 1e6) return trim(a / 1e6) + "M";
        if (a >= 1e3) return trim(a / 1e3) + "K";
        return trim(a);
    }

    private static String trim(double v) {
        String s = String.format(java.util.Locale.US, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    public static void trigger(double amount, String from) {
        if (!Config.enabled || amount < Config.minAmount) return;
        Anim a = new Anim();
        a.amount = amount;
        a.from = from;
        a.start = System.currentTimeMillis();
        a.tier = tier(amount);
        a.dur = 2500 + a.tier * 1000L;
        double mult = Config.intensity == 0 ? 0.5 : Config.intensity == 2 ? 1.6 : 1.0;
        int n = (int) ((6 + a.tier * 22) * mult);
        a.parts = new float[n][4];
        for (float[] p : a.parts) {
            p[0] = RND.nextFloat();
            p[1] = 0.5f + RND.nextFloat();
            p[2] = 2 + RND.nextInt(3 + a.tier);
            p[3] = RND.nextFloat() * 0.4f;
        }
        ACTIVE.add(a);

        if (Config.sound) {
            Minecraft mc = Minecraft.getInstance();
            float pitch = 0.8f + a.tier * 0.15f;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, pitch, 0.35f));
        }
    }

    private static int col(int rgb, float alpha) {
        int a = Mth.clamp((int) (alpha * 255), 0, 255);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static void render(GuiGraphics g, DeltaTracker dt) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        long now = System.currentTimeMillis();

        Iterator<Anim> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Anim a = it.next();
            float t = (now - a.start) / (float) a.dur;
            if (t >= 1f) {
                it.remove();
                continue;
            }
            float alpha = Math.min(1f, t * 10f) * Math.min(1f, (1f - t) * 5f);
            int[] colors = {0xB0B0B0, 0x55FF55, 0xFFD24A, 0xFF55FF, 0xFFFFFF};
            int base = a.tier == 4
                    ? Mth.hsvToRgb((now % 2000) / 2000f, 0.7f, 1f)
                    : colors[a.tier];

            // Blitz bei grossen Betraegen
            if (a.tier >= 3 && t < 0.15f) {
                g.fill(0, 0, w, h, col(0xFFFFFF, (0.15f - t) * 2.5f));
            }

            // Partikel (fallende Muenzen / Konfetti)
            for (float[] p : (Config.style == 1 ? new float[0][] : a.parts)) {
                float pt = (t - p[3]) * p[1];
                if (pt < 0 || pt > 1) continue;
                int x = (int) (p[0] * w + Math.sin(pt * 8 + p[0] * 20) * 8);
                int y = (int) (-10 + pt * (h + 20));
                int size = (int) p[2];
                int c = a.tier >= 3
                        ? Mth.hsvToRgb((p[0] + t) % 1f, 0.6f, 1f)
                        : base;
                g.fill(x, y, x + size, y + size, col(c, alpha));
            }

            // Banner oben in der Mitte
            if (Config.style == 2) continue;
            float pop = 1f + 0.35f * Math.max(0f, 1f - t * 6f);
            float scale = (1.6f + a.tier * 0.35f) * pop;
            int cy = 30 + a.tier * 4;
            String main = "+$" + fmt(a.amount);
            String sub = (a.from != null ? "von " + a.from : "Zahlung erhalten");

            int bw = (int) (Math.max(font.width(main) * scale, font.width(sub) * 1.2f) / 2) + 24;
            int bh = (int) (8 * scale) + 24;
            g.fill(w / 2 - bw, cy - 8, w / 2 + bw, cy - 8 + bh, col(0x101018, 0.75f * alpha));
            g.fill(w / 2 - bw, cy - 8, w / 2 + bw, cy - 6, col(base, alpha));

            g.pose().pushMatrix();
            g.pose().translate(w / 2f, cy + 2f);
            g.pose().scale(scale, scale);
            g.drawString(font, main, -font.width(main) / 2, 0, col(base, alpha), true);
            g.pose().popMatrix();

            g.drawString(font, sub, w / 2 - font.width(sub) / 2,
                    cy + (int) (8 * scale) + 6, col(0xDDDDDD, alpha), true);
        }
    }
}
