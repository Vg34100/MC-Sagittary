package net.vg.sagittary.client;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;

/** Vanilla option controls; no config backend or loader dependency. */
public final class SettingsOptions {
    private SettingsOptions() {}

    public static OptionInstance<Boolean> bool(String translation, Component tooltip, boolean value,
                                               Consumer<Boolean> changed) {
        return OptionInstance.createBoolean(translation, OptionInstance.cachedConstantTooltip(tooltip), value, changed::accept);
    }

    public static OptionInstance<Integer> integer(String translation, Component tooltip, int value,
                                                  int min, int max, IntConsumer changed) {
        // Vanilla's IntRange codec computes max+1. Leave room for that operation.
        if (min >= max || max == Integer.MAX_VALUE || value < min || value > max)
            throw new IllegalArgumentException("Invalid option integer range/default");
        return new OptionInstance<>(translation, OptionInstance.cachedConstantTooltip(tooltip),
                (label, selected) -> valueText(label, selected), new OptionInstance.IntRange(min, max), value, changed::accept);
    }

    public static OptionInstance<Double> decimal(String translation, Component tooltip, double value,
                                                 double min, double max, DoubleConsumer changed) {
        if (!Double.isFinite(min) || !Double.isFinite(max) || !Double.isFinite(max - min)
                || min >= max || !Double.isFinite(value) || value < min || value > max)
            throw new IllegalArgumentException("Invalid option decimal range/default");
        // UnitDouble.xmap is shared by all 16 targets; no custom slider needed.
        return new OptionInstance<>(translation, OptionInstance.cachedConstantTooltip(tooltip),
                (label, selected) -> valueText(label, String.format(java.util.Locale.ROOT, "%.2f", selected)),
                OptionInstance.UnitDouble.INSTANCE.xmap(fraction -> min + fraction * (max - min),
                        selected -> (selected - min) / (max - min)), value, changed::accept);
    }

    private static Component valueText(Component label, Object value) {
        return Component.translatable("options.generic_value", label, Component.literal(value.toString()));
    }
}
