package net.vg.sagittary.item;

import net.vg.sagittary.config.ConfigSpec;
import net.vg.sagittary.config.SagittarySettings;

/** Storage and progression rules for Sagittary quivers (sizes come from config/sagittary.properties). */
public enum QuiverTier {
    BASIC("quiver", SagittarySettings.QUIVER_CAPACITY, SagittarySettings.QUIVER_TYPES),
    HUNTER("hunter_quiver", SagittarySettings.HUNTER_CAPACITY, SagittarySettings.HUNTER_TYPES),
    RANGER("ranger_quiver", SagittarySettings.RANGER_CAPACITY, SagittarySettings.RANGER_TYPES);

    private final String id;
    private final ConfigSpec.Key<Integer> capacity;
    private final ConfigSpec.Key<Integer> typeLimit;

    QuiverTier(String id, ConfigSpec.Key<Integer> capacity, ConfigSpec.Key<Integer> typeLimit) {
        this.id = id;
        this.capacity = capacity;
        this.typeLimit = typeLimit;
    }

    public String id() { return id; }
    public int capacity() { return SagittarySettings.get(capacity); }
    /** 0 in the config means no limit. */
    public int typeLimit() {
        int limit = SagittarySettings.get(typeLimit);
        return limit <= 0 ? Integer.MAX_VALUE : limit;
    }
    public boolean hasTypeLimit() { return typeLimit() != Integer.MAX_VALUE; }

    /** The largest capacity of any tier (bundle weights are measured against it). */
    public static int maxCapacity() {
        int max = 1;
        for (QuiverTier tier : values()) max = Math.max(max, tier.capacity());
        return max;
    }
}
