package net.vg.sagittary.config;

import dev.architectury.platform.Platform;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.util.RandomSource;
import net.vg.sagittary.Sagittary;
import net.vg.sagittary.component.ArrowComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Settings in {@code config/sagittary.properties}. Everything here is decided by the side that runs the
 * world: on a server the server's file applies. Defaults are the mod's normal behaviour. A value that
 * cannot be read or is out of range is logged and replaced by its default.
 */
public final class SagittarySettings {
    private SagittarySettings() {}

    public static final Logger LOGGER = LoggerFactory.getLogger("Sagittary");
    private static final ModConfigProvider PROVIDER = new ModConfigProvider(
            "Sagittary settings (server/world side; on a server the server's file applies)\n"
                    + "Out of range or unreadable values are logged and use their default.");

    // Fletching table
    public static final ConfigSpec.Key<Boolean> FLETCHING_TABLE = PROVIDER.bool("fletching.table_screen", true,
            "Right-clicking a fletching table opens the fletching screen (false = vanilla: the table does nothing)\nDefault: true");
    public static final ConfigSpec.Key<Integer> COMPONENT_ARROWS_PER_CRAFT = PROVIDER.integer("fletching.component_arrows_per_craft", 6, 1, 64,
            "Component arrows made per tip + shaft + fletching (1 to 64)\nDefault: 6");
    public static final ConfigSpec.Key<Integer> PLAIN_ARROWS_PER_CRAFT = PROVIDER.integer("fletching.plain_arrows_per_craft", 8, 1, 64,
            "Vanilla arrows made from flint + stick + feather at the fletching table (1 to 64)\nDefault: 8");
    public static final ConfigSpec.Key<Integer> SPECTRAL_ARROWS_PER_CRAFT = PROVIDER.integer("fletching.spectral_arrows_per_craft", 8, 1, 64,
            "Spectral arrows made from glowstone dust + stick + feather (1 to 64)\nDefault: 8");
    public static final ConfigSpec.Key<Integer> TIPPED_ARROWS_PER_CRAFT = PROVIDER.integer("fletching.tipped_arrows_per_craft", 8, 1, 64,
            "Tipped arrows made from a lingering potion + stick + feather (1 to 64)\nDefault: 8");

    // Quivers
    public static final ConfigSpec.Key<Integer> QUIVER_CAPACITY = PROVIDER.integer("quiver.capacity", 64, 1, 1024,
            "Arrows a Quiver holds (1 to 1024)\nDefault: 64");
    public static final ConfigSpec.Key<Integer> QUIVER_TYPES = PROVIDER.integer("quiver.types", 5, 0, 64,
            "Different arrow types a Quiver holds (0 = no limit, up to 64)\nDefault: 5");
    public static final ConfigSpec.Key<Integer> HUNTER_CAPACITY = PROVIDER.integer("quiver.hunter.capacity", 128, 1, 1024,
            "Arrows a Hunter's Quiver holds (1 to 1024)\nDefault: 128");
    public static final ConfigSpec.Key<Integer> HUNTER_TYPES = PROVIDER.integer("quiver.hunter.types", 15, 0, 64,
            "Different arrow types a Hunter's Quiver holds (0 = no limit, up to 64)\nDefault: 15");
    public static final ConfigSpec.Key<Integer> RANGER_CAPACITY = PROVIDER.integer("quiver.ranger.capacity", 256, 1, 1024,
            "Arrows a Ranger's Quiver holds (1 to 1024)\nDefault: 256");
    public static final ConfigSpec.Key<Integer> RANGER_TYPES = PROVIDER.integer("quiver.ranger.types", 0, 0, 64,
            "Different arrow types a Ranger's Quiver holds (0 = no limit, up to 64)\nDefault: 0");
    public static final ConfigSpec.Key<Boolean> QUIVER_ON_BACK = PROVIDER.bool("quiver.render_on_back", true,
            "A quiver in the hotbar or a back slot shows on the player's back (client side: each player's own file)\nDefault: true");

    // Mobs
    public static final ConfigSpec.Key<Boolean> MOB_ARROWS = PROVIDER.bool("mobs.component_arrows", true,
            "Skeletons, strays, bogged and pillagers sometimes shoot component arrows\nDefault: true");
    public static final ConfigSpec.Key<Double> MOB_SHOT_CHANCE = PROVIDER.decimal("mobs.shot_chance", 0.3, 0.0, 1.0,
            "Chance per shot that such a mob uses its component arrow (0.0 to 1.0)\nDefault: 0.3");
    public static final ConfigSpec.Key<Boolean> MOB_DROPS = PROVIDER.bool("mobs.drops", true,
            "Those mobs can drop their component arrows when a player kills them\nDefault: true");
    public static final ConfigSpec.Key<Double> MOB_DROP_CHANCE = PROVIDER.decimal("mobs.drop_chance", 0.12, 0.0, 1.0,
            "Chance of that drop per kill (0.0 to 1.0)\nDefault: 0.12");

    // Loot and trades
    public static final ConfigSpec.Key<Boolean> CHEST_ARROWS = PROVIDER.bool("loot.chest_arrows", true,
            "Component arrows in outpost, dungeon, mineshaft, fletcher, bastion and trial chamber chests\nDefault: true");
    public static final ConfigSpec.Key<Boolean> CHEST_WEAPONS = PROVIDER.bool("loot.chest_weapons", true,
            "Compound Bow and Ranger's Quiver Upgrade in trial chamber rewards, Repeater Crossbow in ancient cities\nDefault: true");
    public static final ConfigSpec.Key<Boolean> FISHING = PROVIDER.bool("loot.fishing", true,
            "Open-water fishing sometimes pulls up diamond or echo shard arrows\nDefault: true");
    public static final ConfigSpec.Key<Double> FISHING_CHANCE = PROVIDER.decimal("loot.fishing_chance", 0.02, 0.0, 1.0,
            "Chance per catch, added again for each level of luck (0.0 to 1.0)\nDefault: 0.02");
    public static final ConfigSpec.Key<Boolean> BARTERING = PROVIDER.bool("loot.bartering", true,
            "Piglins sometimes barter gold-tipped blaze rod arrows\nDefault: true");
    public static final ConfigSpec.Key<Double> BARTER_CHANCE = PROVIDER.decimal("loot.barter_chance", 0.025, 0.0, 1.0,
            "Chance per barter (0.0 to 1.0)\nDefault: 0.025");
    public static final ConfigSpec.Key<Boolean> FLETCHER_TRADES = PROVIDER.bool("trades.fletcher", true,
            "Fletchers trade copper, glowstone and amethyst arrows and the Hunter's Quiver Upgrade\nDefault: true");
    public static final ConfigSpec.Key<Boolean> WANDERING_TRADES = PROVIDER.bool("trades.wandering_trader", true,
            "Wandering traders sell a bundle of ender pearl or breeze rod arrows and buy feathers\nDefault: true");

    // Blocks
    public static final ConfigSpec.Key<Boolean> TARGET_SIGNAL = PROVIDER.bool("blocks.target_tip_signal", true,
            "A target block's signal depends on the arrow's tip (flint 1 up to copper 15) instead of accuracy\nDefault: true");
    public static final ConfigSpec.Key<Boolean> PRACTICE_SCORE = PROVIDER.bool("blocks.practice_target_score", true,
            "A practice target shows the shooter their accuracy, best and hit count above the hotbar\nDefault: true");
    public static final ConfigSpec.Key<Boolean> ROD_CONDUCTS = PROVIDER.bool("blocks.lightning_rod_pulse", true,
            "A copper-tipped arrow hitting a lightning rod makes it give a redstone pulse\nDefault: true");
    public static final ConfigSpec.Key<Boolean> ROD_LIGHTNING = PROVIDER.bool("blocks.lightning_rod_storm", true,
            "In a thunderstorm, a copper-tipped arrow hitting a lightning rod under open sky calls lightning\nDefault: true");

    // Arrow behaviour
    public static final ConfigSpec.Key<Boolean> TIP_SOUNDS = PROVIDER.bool("arrows.tip_sounds", true,
            "Each arrow tip plays its own sound when it hits a block or a mob\nDefault: true");
    public static final ConfigSpec.Key<Integer> MAX_BOUNCES = PROVIDER.integer("arrows.slime_bounces", 4, 0, 16,
            "Times a slime-tipped arrow bounces (0 to 16)\nDefault: 4");
    public static final ConfigSpec.Key<Integer> MAX_PIERCES = PROVIDER.integer("arrows.diamond_pierces", 4, 0, 16,
            "Mobs a diamond-tipped arrow passes through (0 to 16)\nDefault: 4");
    public static final ConfigSpec.Key<Integer> HONEY_TICKS = PROVIDER.integer("arrows.honeycomb_ticks", 40, 0, 400,
            "Ticks a honeycomb-tipped arrow holds its target in place (20 ticks = 1 second, 0 to 400)\nDefault: 40");
    public static final ConfigSpec.Key<Integer> ECHO_LISTEN_SECONDS = PROVIDER.integer("arrows.echo_listen_seconds", 30, 0, 300,
            "Seconds an echo shard arrow stuck in a block listens for vibrations like a sculk sensor (0 = off, up to 300)\nDefault: 30");
    public static final ConfigSpec.Key<Boolean> CROSSBOW_SHAFTS = PROVIDER.bool("arrows.crossbow_shafts", true,
            "Shafts change crossbows: bamboo loads the Repeater Crossbow faster, bone adds a level of Piercing,\n"
                    + "blaze rod lights fireworks loaded with it\nDefault: true");

    private static final Map<ArrowComponent, ConfigSpec.Key<Double>> DAMAGE = new EnumMap<>(ArrowComponent.class);
    static {
        for (ArrowComponent component : ArrowComponent.values()) {
            DAMAGE.put(component, PROVIDER.decimal("damage." + component.configName(), component.getDefaultDamageModifier(), 0.0, 10.0,
                    "Damage multiplier of the " + component.configName().replace('_', ' ') + " (0.0 to 10.0; tip x shaft x fletching x 2 = base damage)\n"
                            + "Default: " + component.getDefaultDamageModifier()));
        }
    }

    private static SimpleConfig config;
    private static final Map<ArrowComponent, Float> damageCache = new EnumMap<>(ArrowComponent.class);

    public static synchronized SimpleConfig config() {
        if (config == null) {
            config = SimpleConfig.of(Platform.getConfigFolder().resolve(Sagittary.MOD_ID + ".properties"))
                    .provider(PROVIDER).diagnostic(LOGGER::warn).request();
            cache();
        }
        return config;
    }

    private static void cache() {
        damageCache.clear();
        DAMAGE.forEach((component, key) -> damageCache.put(component, config.get(key).floatValue()));
    }

    public static <T> T get(ConfigSpec.Key<T> key) { return config().get(key); }
    public static synchronized <T> void set(ConfigSpec.Key<T> key, T value) { config().set(key, value); }

    /** Saves edited values; the in-memory copy stays the edited one. */
    public static synchronized void save() throws IOException {
        config().saveChecked();
        cache();
    }

    public static ConfigSpec.Key<Double> damageKey(ArrowComponent component) { return DAMAGE.get(component); }

    public static float damageModifier(ArrowComponent component) {
        config();
        Float value = damageCache.get(component);
        return value == null ? component.getDefaultDamageModifier() : value;
    }

    public static boolean roll(RandomSource random, ConfigSpec.Key<Double> chance) {
        return random.nextDouble() < get(chance);
    }

    /** Load (and on first run write) the file early so a broken value is reported at startup. */
    public static void init() {
        config();
    }
}
