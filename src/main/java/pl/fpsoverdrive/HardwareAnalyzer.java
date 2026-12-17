package pl.fpsoverdrive;

import java.lang.management.ManagementFactory;
import java.util.Locale;

/** Lightweight local hardware estimate. It does not upload or collect device data. */
public final class HardwareAnalyzer {
    public enum Tier { LOW, BALANCED, EXTREME }
    public record Specs(int logicalCores, long maxMemoryMb, String cpu, String gpu, Tier suggested) {}

    private HardwareAnalyzer() {}

    public static Specs detect() {
        int cores = Runtime.getRuntime().availableProcessors();
        long ram = Runtime.getRuntime().maxMemory() / (1024L * 1024L);
        String cpu = System.getProperty("os.arch", "unknown") + " / " + System.getProperty("java.vm.name", "JVM");
        String gpu = System.getProperty("os.name", "unknown") + " graphics adapter (Minecraft/LWJGL reports details in log)";
        String vendor = System.getProperty("java.vm.vendor", "").toLowerCase(Locale.ROOT);
        Tier tier;
        if (cores <= 4 || ram <= 4096) tier = Tier.LOW;
        else if (cores >= 8 && ram >= 8192) tier = Tier.EXTREME;
        else tier = Tier.BALANCED;
        // Keep a conservative baseline for virtualized or unusual JVM environments.
        if (ManagementFactory.getOperatingSystemMXBean().getAvailableProcessors() <= 2) tier = Tier.LOW;
        return new Specs(cores, ram, cpu + (vendor.isBlank() ? "" : " (" + vendor + ")"), gpu, tier);
    }
}
