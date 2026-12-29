package net.vg.sagittary.playtest;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.vg.playtest.Playtest;
import net.vg.sagittary.entity.ComponentArrowEntity;
import net.vg.sagittary.item.ComponentArrowItem;

/** Find/check hooks for the feel scenario (test only). None of them act for the player. */
public final class FeelHooks {
    private FeelHooks() {}

    private static <T> T onServer(Minecraft mc, Supplier<T> task) {
        try {
            return mc.getSingleplayerServer().submit(task).get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static ServerLevel level(Minecraft mc) {
        return mc.getSingleplayerServer().overworld();
    }

    private static BlockPos pos(String[] a, int from) {
        return new BlockPos(Integer.parseInt(a[from]), Integer.parseInt(a[from + 1]), Integer.parseInt(a[from + 2]));
    }

    /** expect ...#power X Y Z N : the target block at X Y Z outputs exactly N. */
    public static boolean power(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        int power = onServer(mc, () -> level(mc).getBlockState(pos(a, 0)).getValue(BlockStateProperties.POWER));
        Playtest.note("target " + a[0] + " " + a[1] + " " + a[2] + " power " + power);
        return power == Integer.parseInt(a[3]);
    }

    /** expect ...#rod X Y Z : the lightning rod is powered. */
    public static boolean rod(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        boolean on = onServer(mc, () -> level(mc).getBlockState(pos(a, 0)).getValue(LightningRodBlock.POWERED));
        Playtest.note("lightning rod powered: " + on);
        return on;
    }

    /**
     * expect ...#trades X Y Z R : setup + check. Villagers only show 2 random trades of their level, so this re-rolls each
     * fletcher's offers (max 300 times) until one is a Sagittary arrow, proving the trade is in the level's pool.
     */
    public static boolean trades(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        double r = Double.parseDouble(a[3]);
        String result = onServer(mc, () -> {
            StringBuilder out = new StringBuilder();
            boolean all = true;
            // Merchant + the "offers" field by name: the villager classes moved package in 26.1.
            for (Entity e : level(mc).getEntities((Entity) null, new AABB(pos(a, 0)).inflate(r),
                    v -> v instanceof net.minecraft.world.item.trading.Merchant && !(v instanceof net.minecraft.world.entity.player.Player))) {
                var merchant = (net.minecraft.world.item.trading.Merchant) e;
                int rolls = 0;
                String found = null;
                try {
                    java.lang.reflect.Field f = field(e.getClass(), "offers");
                    while (rolls < 300 && found == null) {
                        rolls++;
                        f.set(e, null);
                        for (var offer : merchant.getOffers()) {
                            if (offer.getResult().getItem() instanceof ComponentArrowItem) {
                                var parts = ComponentArrowItem.getArrowPartsFromStack(offer.getResult());
                                found = offer.getCostA().getCount() + " " + BuiltInRegistries.ITEM.getKey(offer.getCostA().getItem()).getPath()
                                        + " + " + offer.getCostB().getCount() + " " + BuiltInRegistries.ITEM.getKey(offer.getCostB().getItem()).getPath()
                                        + " -> " + offer.getResult().getCount() + " " + offer.getResult().getHoverName().getString()
                                        + " (" + parts.tip() + "/" + parts.shaft() + "/" + parts.fletching() + ")";
                            }
                        }
                    }
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
                all &= found != null;
                out.append(" [").append(found == null ? "none" : found).append(" after ").append(rolls).append(" rolls]");
            }
            return (all ? "OK" : "MISSING") + out;
        });
        Playtest.note("fletcher sagittary trades " + args.trim() + ":" + result.substring(result.indexOf(' ')));
        return result.startsWith("OK");
    }

    private static java.lang.reflect.Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static net.minecraft.server.level.ServerPlayer serverPlayer(Minecraft mc) {
        return mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
    }

    /** expect ...#bite : (polled by waitfor) the player's bobber has a fish on it right now (server "nibble" &gt; 0). */
    public static boolean bite(Minecraft mc, String args) {
        return onServer(mc, () -> {
            var hook = serverPlayer(mc).fishing;
            if (hook == null) return false;
            try {
                return field(hook.getClass(), "nibble").getInt(hook) > 0;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    /** expect ...#bobber : the player has a bobber out; logs whether it counts as open water (needed for treasure arrows). */
    public static boolean bobber(Minecraft mc, String args) {
        String line = onServer(mc, () -> {
            var hook = serverPlayer(mc).fishing;
            return hook == null ? null : "bobber in water " + hook.isInWater() + ", open water " + hook.isOpenWaterFishing()
                    + ", player luck " + serverPlayer(mc).getLuck();
        });
        Playtest.note(line == null ? "no bobber out" : line);
        return line != null;
    }

    /** expect ...#treasureOdds N : always true, logs what N rolls of the fishing treasure pick give (both kinds must show). */
    public static boolean treasureOdds(Minecraft mc, String args) {
        int n = Integer.parseInt(args.trim());
        Map<String, Integer> counts = onServer(mc, () -> {
            Map<String, Integer> found = new TreeMap<>();
            var random = level(mc).getRandom();
            for (int i = 0; i < n; i++) {
                var stack = net.vg.sagittary.loot.VanillaSources.fishingTreasure(random);
                var p = ComponentArrowItem.getArrowPartsFromStack(stack);
                found.merge(p.tip() + "/" + p.shaft() + "/" + p.fletching() + " x" + stack.getCount(), 1, Integer::sum);
            }
            return found;
        });
        Playtest.note(n + " treasure rolls: " + counts);
        return true;
    }

    /** expect ...#archerFlags : always true, logs the stray/bogged effect flag on their component arrows (1 slowness, 2 poison). */
    public static boolean archerFlags(Minecraft mc, String args) {
        Map<String, String> flags = onServer(mc, () -> {
            Map<String, String> found = new TreeMap<>();
            for (Entity e : level(mc).getAllEntities()) {
                if (e instanceof ComponentArrowEntity arrow && arrow.getOwner() != null) {
                    try {
                        found.put(BuiltInRegistries.ENTITY_TYPE.getKey(arrow.getOwner().getType()).getPath(),
                                "archerEffect=" + field(ComponentArrowEntity.class, "archerEffect").getInt(arrow));
                    } catch (ReflectiveOperationException ex) {
                        throw new IllegalStateException(ex);
                    }
                }
            }
            return found;
        });
        Playtest.note("archer arrow flags: " + flags);
        return true;
    }

    /** expect ...#effects : always true, logs the player's active effects. */
    public static boolean effects(Minecraft mc, String args) {
        String line = onServer(mc, () -> {
            StringBuilder out = new StringBuilder();
            for (var effect : serverPlayer(mc).getActiveEffects()) out.append(effect.getDescriptionId()).append(' ');
            return out.toString();
        });
        Playtest.note(args.trim() + " player effects: " + line);
        return true;
    }

    /** expect ...#lightning X Y Z R : always true, logs lightning bolts within R blocks. */
    public static boolean lightning(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        double r = Double.parseDouble(a[3]);
        int n = onServer(mc, () -> level(mc).getEntities((Entity) null, new AABB(pos(a, 0)).inflate(r),
                e -> e.getType().toString().contains("lightning")).size());
        Playtest.note("lightning bolts near the rod: " + n);
        return true;
    }

    private static final Map<String, String> SEEN = new TreeMap<>();

    /** expect ...#archers : (polled by waitfor, remembers arrows in flight too) each of skeleton/stray/bogged/pillager has a component arrow in the world. */
    public static boolean archers(Minecraft mc, String args) {
        Map<String, String> seen = onServer(mc, () -> {
            Map<String, String> found = SEEN;
            for (Entity e : level(mc).getAllEntities()) {
                if (e instanceof ComponentArrowEntity arrow && arrow.getOwner() != null) {
                    String owner = BuiltInRegistries.ENTITY_TYPE.getKey(arrow.getOwner().getType()).getPath();
                    int flag;
                    try {
                        flag = field(ComponentArrowEntity.class, "archerEffect").getInt(arrow);
                    } catch (ReflectiveOperationException ex) {
                        throw new IllegalStateException(ex);
                    }
                    if (!found.containsKey(owner)) Playtest.note("first component arrow from " + owner);
                    found.put(owner, arrow.getTipComponent().getMaterialName() + "/" + arrow.getShaftComponent().getMaterialName()
                            + "/" + arrow.getFletchingComponent().getMaterialName() + " archerEffect=" + flag);
                }
            }
            return found;
        });
        var wanted = args.trim().isEmpty() ? java.util.List.of("skeleton", "stray", "bogged", "pillager")
                : java.util.List.of(args.trim().split("\\s+"));
        // Only archers this version has (no bogged before 1.21).
        var known = new java.util.HashSet<String>();
        for (var key : BuiltInRegistries.ENTITY_TYPE.keySet()) known.add(key.toString());
        wanted = wanted.stream().filter(id -> known.contains("minecraft:" + id)).toList();
        boolean all = seen.keySet().containsAll(wanted);
        if (all) Playtest.note("mob component arrows: " + seen);
        return all;
    }

    /** expect ...#report archers : always true, logs every component arrow per shooter type. */
    public static boolean report(Minecraft mc, String args) {
        Map<String, Integer> counts = onServer(mc, () -> {
            Map<String, Integer> found = new TreeMap<>();
            for (Entity e : level(mc).getAllEntities()) {
                if (e instanceof ComponentArrowEntity arrow && arrow.getOwner() != null) {
                    String key = BuiltInRegistries.ENTITY_TYPE.getKey(arrow.getOwner().getType()).getPath() + ":"
                            + arrow.getTipComponent().getMaterialName() + "/" + arrow.getShaftComponent().getMaterialName();
                    found.merge(key, 1, Integer::sum);
                }
            }
            return found;
        });
        Playtest.note("component arrows by shooter: " + counts);
        return true;
    }

    /** expect ...#inv : always true, logs Sagittary arrows carried, by parts. */
    public static boolean inv(Minecraft mc, String args) {
        Map<String, Integer> counts = new TreeMap<>();
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.getItem() instanceof ComponentArrowItem) {
                var p = ComponentArrowItem.getArrowPartsFromStack(stack);
                counts.merge(p.tip() + "/" + p.shaft() + "/" + p.fletching(), stack.getCount(), Integer::sum);
            }
        }
        Playtest.note(args.trim() + " -> component arrows carried: " + counts);
        return true;
    }

    /** expect ...#carries TIP... : the player carries Sagittary arrows with at least one of these tips. */
    public static boolean carries(Minecraft mc, String args) {
        var tips = java.util.List.of(args.trim().split("\\s+"));
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (stack.getItem() instanceof ComponentArrowItem && tips.contains(ComponentArrowItem.getArrowPartsFromStack(stack).tip())) return true;
        }
        return false;
    }

    /** expect ...#barter X Y Z R : always true, logs component arrow item stacks lying within R blocks. */
    public static boolean barter(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        double r = Double.parseDouble(a[3]);
        Map<String, Integer> counts = onServer(mc, () -> {
            Map<String, Integer> found = new TreeMap<>();
            for (ItemEntity item : level(mc).getEntitiesOfClass(ItemEntity.class, new AABB(pos(a, 0)).inflate(r))) {
                var stack = item.getItem();
                String key = stack.getItem() instanceof ComponentArrowItem
                        ? "sagittary arrows " + ComponentArrowItem.getArrowPartsFromStack(stack).tip() + "/" + ComponentArrowItem.getArrowPartsFromStack(stack).shaft()
                        : String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()));
                found.merge(key, stack.getCount(), Integer::sum);
            }
            return found;
        });
        Playtest.note("items around " + a[0] + " " + a[1] + " " + a[2] + ": " + counts);
        return true;
    }

    /** expect ...#state LABEL : always true, logs both range targets' power and the rod. */
    public static boolean state(Minecraft mc, String args) {
        String line = onServer(mc, () -> {
            var l = level(mc);
            return "right target " + l.getBlockState(new BlockPos(3, -60, 9)).getValue(BlockStateProperties.POWER)
                    + ", left target " + l.getBlockState(new BlockPos(-3, -60, 9)).getValue(BlockStateProperties.POWER)
                    + ", rod powered " + l.getBlockState(new BlockPos(0, -59, 6)).getValue(LightningRodBlock.POWERED)
                    + ", lamp lit " + l.getBlockState(new BlockPos(0, -60, 6)).getValue(BlockStateProperties.LIT);
        });
        Playtest.note(args.trim() + ": " + line);
        return true;
    }

    /** expect ...#sprintDone : the server finished a /tick sprint. */
    public static boolean sprintDone(Minecraft mc, String args) {
        //#if >=1.21
        return !onServer(mc, () -> mc.getSingleplayerServer().tickRateManager().isSprinting());
        //#else
        //return true;
        //#endif
    }

    /** expect ...#barterFound X Y Z R : (polled by waitfor) a stack of Sagittary arrows lies within R blocks. */
    public static boolean barterFound(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        double r = Double.parseDouble(a[3]);
        return onServer(mc, () -> !level(mc).getEntitiesOfClass(ItemEntity.class, new AABB(pos(a, 0)).inflate(r),
                item -> item.getItem().getItem() instanceof ComponentArrowItem).isEmpty());
    }
}
