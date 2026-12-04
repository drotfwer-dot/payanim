package blox.payanim;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class PayAnim implements ClientModInitializer {
    private static final Pattern MONEY = Pattern.compile(
            "[$€£]\\s?([0-9][0-9.,]*)\\s?([kKmMbB])?|([0-9][0-9.,]*)\\s?([kKmMbB])?\\s?[$€£]");
    private static final Pattern KEYWORDS = Pattern.compile(
            "received|sent you|paid you|gave you|erhalten|bekommen|hat dir|hast .* von", Pattern.CASE_INSENSITIVE);
    private static final Pattern FROM = Pattern.compile(
            "(?:from|von)\\s+([A-Za-z0-9_]{3,16})|^\\W*([A-Za-z0-9_]{3,16})\\s+(?:sent|paid|gave|hat)",
            Pattern.CASE_INSENSITIVE);

    private static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        Stats.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.payanim.open",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("payanim", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new LeaderboardScreen());
            }
        });

        HudRenderCallback.EVENT.register(Animation::render);

        // Nur Server-/Systemnachrichten (kein Spieler-Chat), damit niemand per Chat fake auslösen kann
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) handle(message.getString());
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("payanim")
                        .executes(ctx -> {
                            Minecraft mc = Minecraft.getInstance();
                            mc.schedule(() -> mc.setScreen(new LeaderboardScreen()));
                            return 1;
                        })
                        .then(ClientCommandManager.literal("test")
                                .then(ClientCommandManager.argument("betrag", DoubleArgumentType.doubleArg(0))
                                        .executes(ctx -> {
                                            double v = DoubleArgumentType.getDouble(ctx, "betrag");
                                            Minecraft.getInstance().schedule(() -> Animation.trigger(v, "Test"));
                                            return 1;
                                        })))));
    }

    static void handle(String msg) {
        if (!KEYWORDS.matcher(msg).find()) return;
        Matcher m = MONEY.matcher(msg);
        if (!m.find()) return;
        String num = m.group(1) != null ? m.group(1) : m.group(3);
        String suf = m.group(1) != null ? m.group(2) : m.group(4);
        double amount;
        try {
            amount = Double.parseDouble(num.replace(",", ""));
        } catch (NumberFormatException e) {
            return;
        }
        if (suf != null) {
            switch (suf.toLowerCase(Locale.ROOT)) {
                case "k" -> amount *= 1e3;
                case "m" -> amount *= 1e6;
                case "b" -> amount *= 1e9;
            }
        }
        String from = null;
        Matcher f = FROM.matcher(msg);
        if (f.find()) from = f.group(1) != null ? f.group(1) : f.group(2);
        final double a = amount;
        final String fr = from;
        Minecraft.getInstance().execute(() -> {
            Stats.add(fr, a);
            Animation.trigger(a, fr);
        });
    }
}
