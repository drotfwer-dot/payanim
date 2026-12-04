package blox.payanim;

import java.io.*;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public static boolean enabled = true;
    public static boolean sound = true;
    public static int intensity = 1; // 0 = leicht, 1 = normal, 2 = stark
    public static double minAmount = 1;
    public static int style = 0; // 0 = voll, 1 = nur Banner, 2 = nur Konfetti

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("payanim.properties");
    }

    public static void load() {
        try (InputStream in = new FileInputStream(file().toFile())) {
            Properties p = new Properties();
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            sound = Boolean.parseBoolean(p.getProperty("sound", "true"));
            intensity = Integer.parseInt(p.getProperty("intensity", "1"));
            minAmount = Double.parseDouble(p.getProperty("minAmount", "1"));
            style = Integer.parseInt(p.getProperty("style", "0"));
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try (OutputStream out = new FileOutputStream(file().toFile())) {
            Properties p = new Properties();
            p.setProperty("enabled", String.valueOf(enabled));
            p.setProperty("sound", String.valueOf(sound));
            p.setProperty("intensity", String.valueOf(intensity));
            p.setProperty("minAmount", String.valueOf(minAmount));
            p.setProperty("style", String.valueOf(style));
            p.store(out, "PayAnim - Made by Blox");
        } catch (Exception ignored) {
        }
    }
}
