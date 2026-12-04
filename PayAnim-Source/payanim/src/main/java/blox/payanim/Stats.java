package blox.payanim;

import java.io.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public class Stats {
    private static final Map<String, Double> TOTALS = new HashMap<>();

    private static File file() {
        return FabricLoader.getInstance().getConfigDir().resolve("payanim-stats.properties").toFile();
    }

    public static void load() {
        try (InputStream in = new FileInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            for (String k : p.stringPropertyNames()) TOTALS.put(k, Double.parseDouble(p.getProperty(k)));
        } catch (Exception ignored) {
        }
    }

    public static void add(String name, double amount) {
        if (name == null) name = "Unbekannt";
        TOTALS.merge(name, amount, Double::sum);
        try (OutputStream out = new FileOutputStream(file())) {
            Properties p = new Properties();
            TOTALS.forEach((k, v) -> p.setProperty(k, String.valueOf(v)));
            p.store(out, "PayAnim Rangliste - Made by Blox");
        } catch (Exception ignored) {
        }
    }

    public static List<Map.Entry<String, Double>> top(int n) {
        List<Map.Entry<String, Double>> l = new ArrayList<>(TOTALS.entrySet());
        l.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return l.subList(0, Math.min(n, l.size()));
    }
}
