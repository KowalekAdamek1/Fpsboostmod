package pl.fpsoverdrive;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

import java.lang.reflect.Method;

/** Applies conservative, reversible vanilla option changes. */
public final class Optimizer {
    private Optimizer() {}

    public static HardwareAnalyzer.Specs maxOptimize() {
        HardwareAnalyzer.Specs specs = HardwareAnalyzer.detect();
        apply(specs.suggested());
        return specs;
    }

    public static void apply(HardwareAnalyzer.Tier tier) {
        Minecraft mc = Minecraft.getInstance();
        Options options = mc.options;
        int render = switch (tier) { case LOW -> 6; case BALANCED -> 10; case EXTREME -> 16; };
        int simulation = switch (tier) { case LOW -> 4; case BALANCED -> 6; case EXTREME -> 8; };
        double entityScale = tier == HardwareAnalyzer.Tier.LOW ? 0.5 : tier == HardwareAnalyzer.Tier.BALANCED ? 0.75 : 1.0;
        int blend = tier == HardwareAnalyzer.Tier.LOW ? 0 : tier == HardwareAnalyzer.Tier.BALANCED ? 1 : 2;
        Object clouds = enumValue("net.minecraft.client.CloudStatus", tier == HardwareAnalyzer.Tier.LOW ? "OFF" : "FAST");
        Object particles = enumValue("net.minecraft.client.ParticleStatus", tier == HardwareAnalyzer.Tier.LOW ? "MINIMAL" : "DECREASED");

        setOption(options, "renderDistance", render);
        setOption(options, "simulationDistance", simulation);
        setOption(options, "entityDistanceScaling", entityScale);
        setOption(options, "biomeBlendRadius", blend);
        setOption(options, "clouds", clouds);
        setOption(options, "particles", particles);
        setOption(options, "ambientOcclusion", false);
        setOption(options, "entityShadows", false);
        invoke(options, "save");
    }

    private static Object enumValue(String className, String name) {
        try {
            Class<?> type = Class.forName(className);
            @SuppressWarnings({"rawtypes", "unchecked"}) Object value = Enum.valueOf((Class) type, name);
            return value;
        } catch (Throwable ignored) { return null; }
    }

    private static void setOption(Object options, String getterName, Object value) {
        if (value == null) return;
        try {
            Method getter = options.getClass().getMethod(getterName);
            Object option = getter.invoke(options);
            for (Method method : option.getClass().getMethods()) {
                if (method.getName().equals("set") && method.getParameterCount() == 1
                        && wrap(method.getParameterTypes()[0]).isAssignableFrom(value.getClass())) {
                    method.invoke(option, value);
                    return;
                }
            }
        } catch (Throwable ignored) {
            // Some options are not exposed by every compatible client build; skip safely.
        }
    }

    private static void invoke(Object target, String name, Object... args) {
        try {
            for (Method method : target.getClass().getMethods()) {
                if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
                boolean compatible = true;
                for (int i = 0; i < args.length; i++) {
                    if (args[i] != null && !wrap(method.getParameterTypes()[i]).isAssignableFrom(args[i].getClass())) {
                        compatible = false;
                        break;
                    }
                }
                if (!compatible) continue;
                method.invoke(target, args);
                return;
            }
        } catch (Throwable ignored) { }
    }

    private static Class<?> wrap(Class<?> c) {
        if (!c.isPrimitive()) return c;
        if (c == int.class) return Integer.class;
        if (c == double.class) return Double.class;
        if (c == float.class) return Float.class;
        if (c == boolean.class) return Boolean.class;
        return c;
    }
}
