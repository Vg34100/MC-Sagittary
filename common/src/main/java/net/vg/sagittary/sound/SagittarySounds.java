package net.vg.sagittary.sound;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.vg.sagittary.Sagittary;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.util.ModIds;

/**
 * Tip impact sounds. Each tip has a block-hit and an entity-hit event (sounds.json layers and
 * pitches vanilla sound files); accents are shared quiet layers with no subtitle of their own.
 */
public final class SagittarySounds {
    private SagittarySounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Sagittary.MOD_ID, Registries.SOUND_EVENT);
    private static final Map<ArrowComponent, RegistrySupplier<SoundEvent>> BLOCK = new EnumMap<>(ArrowComponent.class);
    private static final Map<ArrowComponent, RegistrySupplier<SoundEvent>> ENTITY = new EnumMap<>(ArrowComponent.class);

    public enum Accent {
        SPARK, ZAP, ECHO, EMBER, FROST, RING;
        private RegistrySupplier<SoundEvent> event;
        public SoundEvent sound() { return event.get(); }
    }

    static {
        for (ArrowComponent tip : ArrowComponent.values()) {
            if (tip.getType() != ArrowComponent.ComponentType.TIP) continue;
            BLOCK.put(tip, register("arrow.tip." + tip.getMaterialName() + ".block"));
            ENTITY.put(tip, register("arrow.tip." + tip.getMaterialName() + ".entity"));
        }
        for (Accent accent : Accent.values()) accent.event = register("arrow.accent." + accent.name().toLowerCase(java.util.Locale.ROOT));
    }

    private static RegistrySupplier<SoundEvent> register(String name) {
        return SOUNDS.register(ModIds.of(name), () -> SoundEvent.createVariableRangeEvent(ModIds.of(name)));
    }

    public static SoundEvent tipHit(ArrowComponent tip, boolean entity) {
        var sound = (entity ? ENTITY : BLOCK).get(tip);
        return sound == null ? null : sound.get();
    }

    /** The shared layer played under a tip's own sound, or null. */
    public static Accent accent(ArrowComponent tip, boolean entity) {
        return switch (tip) {
            case FLINT_TIP, IRON_TIP, DIAMOND_TIP, INVAR_TIP -> entity ? null : Accent.SPARK;
            case COPPER_TIP, ELECTRUM_TIP -> entity ? Accent.ZAP : null;
            case ECHO_SHARD_TIP -> Accent.ECHO;
            case RUBY_TIP, MAGMA_CREAM_TIP -> Accent.EMBER;
            case SAPPHIRE_TIP -> Accent.FROST;
            case BRONZE_TIP -> Accent.RING;
            default -> null;
        };
    }

    public static void init() {
        SOUNDS.register();
    }
}
