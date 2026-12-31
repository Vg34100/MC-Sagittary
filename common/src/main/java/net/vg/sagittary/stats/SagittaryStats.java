package net.vg.sagittary.stats;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.vg.sagittary.Sagittary;
import net.vg.sagittary.util.ModIds;

/**
 * Custom statistics in the style of vanilla's interact_with_* stats. Arrows made at the fletching
 * table count in vanilla's per-item "Crafted" column (see FletchingTableMenu).
 */
public final class SagittaryStats {
    private SagittaryStats() {}

    private static final DeferredRegister<Identifier> CUSTOM_STATS = DeferredRegister.create(Sagittary.MOD_ID, Registries.CUSTOM_STAT);

    public static final RegistrySupplier<Identifier> INTERACT_WITH_FLETCHING_TABLE = register("interact_with_fletching_table");
    public static final RegistrySupplier<Identifier> PRACTICE_TARGET_HITS = register("practice_target_hits");
    public static final RegistrySupplier<Identifier> QUIVER_ARROWS_DRAWN = register("quiver_arrows_drawn");

    private static RegistrySupplier<Identifier> register(String name) {
        return CUSTOM_STATS.register(ModIds.of(name), () -> ModIds.of(name));
    }

    public static void register() {
        CUSTOM_STATS.register();
        LifecycleEvent.SETUP.register(() -> {
            Stats.CUSTOM.get(INTERACT_WITH_FLETCHING_TABLE.get(), StatFormatter.DEFAULT);
            Stats.CUSTOM.get(PRACTICE_TARGET_HITS.get(), StatFormatter.DEFAULT);
            Stats.CUSTOM.get(QUIVER_ARROWS_DRAWN.get(), StatFormatter.DEFAULT);
        });
    }
}
