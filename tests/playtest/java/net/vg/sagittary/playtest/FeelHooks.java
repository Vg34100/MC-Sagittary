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
            for (Entity e : level(mc).getEntities((Entity) null, new AABB(pos(a, 0)).inflate(r),
                    v -> v instanceof net.minecraft.world.entity.npc.villager.Villager)) {
                var villager = (net.minecraft.world.entity.npc.villager.Villager) e;
                int rolls = 0;
                String found = null;
                try {
                    java.lang.reflect.Field f = net.minecraft.world.entity.npc.villager.AbstractVillager.class.getDeclaredField("offers");
                    f.setAccessible(true);
                    while (rolls < 300 && found == null) {
                        rolls++;
                        f.set(villager, null);
                        for (var offer : villager.getOffers()) {
                            if (offer.getResult().getItem() instanceof ComponentArrowItem) {
                                found = offer.getCostA().getCount() + " " + BuiltInRegistries.ITEM.getKey(offer.getCostA().getItem()).getPath()
                                        + " -> " + offer.getResult().getCount() + " " + offer.getResult().getHoverName().getString();
                            }
                        }
                    }
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
                all &= found != null;
                out.append(" [level ").append(villager.getVillagerData().level()).append(": ")
                        .append(found == null ? "none" : found).append(" after ").append(rolls).append(" rolls]");
            }
            return (all ? "OK" : "MISSING") + out;
        });
        Playtest.note("fletcher sagittary trades:" + result.substring(result.indexOf(' ')));
        return result.startsWith("OK");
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
                    found.put(owner, arrow.getTipComponent().getMaterialName() + "/" + arrow.getShaftComponent().getMaterialName()
                            + "/" + arrow.getFletchingComponent().getMaterialName());
                }
            }
            return found;
        });
        boolean all = seen.keySet().containsAll(java.util.List.of("skeleton", "stray", "bogged", "pillager"));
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
        return !onServer(mc, () -> mc.getSingleplayerServer().tickRateManager().isSprinting());
    }
}
