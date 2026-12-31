package net.vg.sagittary.playtest;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.vg.playtest.Playtest;
import net.vg.sagittary.block.PracticeTargetBlockEntity;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.item.ComponentArrowItem;

/** Round 4 find/check hooks (test only). Only give() changes anything, as setup. */
public final class R4Hooks {
    private R4Hooks() {}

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

    /** server ...#give TIP SHAFT FLETCHING COUNT : component arrows into the inventory (the /give syntax differs per version). */
    public static void give(ServerPlayer player, String args) { // playtest-allow: setup: arrows of a given make without crafting each one
        String[] a = args.trim().split("\\s+");
        ItemStack stack = ComponentArrowItem.createComponentArrow(ArrowComponent.valueOf(a[0]), ArrowComponent.valueOf(a[1]), ArrowComponent.valueOf(a[2]));
        stack.setCount(Integer.parseInt(a[3]));
        player.getInventory().add(stack);
    }

    /** expect ...#target X Y Z MINHITS : a practice target has at least MINHITS hits; logs hits/last/best and comparator output. */
    public static boolean target(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        String r = onServer(mc, () -> {
            ServerLevel level = level(mc);
            BlockPos p = pos(a, 0);
            if (!(level.getBlockEntity(p) instanceof PracticeTargetBlockEntity t)) return "-1 none";
            //#if >=26.1
            int comparator = level.getBlockState(p).getAnalogOutputSignal(level, p, net.minecraft.core.Direction.NORTH);
            //#else
            //int comparator = level.getBlockState(p).getAnalogOutputSignal(level, p);
            //#endif
            return t.hits() + " hits=" + t.hits() + " last=" + t.last() + " best=" + t.best() + " comparator=" + comparator;
        });
        Playtest.note("practice target " + r);
        return Integer.parseInt(r.split(" ")[0]) >= Integer.parseInt(a[3]);
    }

    /** expect ...#slowed R : a living non-player within R of the player has slowness (honeycomb tip). */
    public static boolean slowed(Minecraft mc, String args) {
        double r = Double.parseDouble(args.trim());
        return onServer(mc, () -> {
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            for (LivingEntity e : level(mc).getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(r), e -> e != p)) {
                //#if >=26.1
                boolean slow = e.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS);
                //#else
                //boolean slow = e.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
                //#endif
                Playtest.note(e.getType().toShortString() + " slowed=" + slow + " fire=" + e.getRemainingFireTicks());
                if (slow) return true;
            }
            return false;
        });
    }

    /** expect ...#burning R : a living non-player within R of the player is on fire (magma cream tip). */
    public static boolean burning(Minecraft mc, String args) {
        double r = Double.parseDouble(args.trim());
        return onServer(mc, () -> {
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            for (LivingEntity e : level(mc).getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(r), e -> e != p))
                if (e.getRemainingFireTicks() > 0) return true;
            return false;
        });
    }

    /** expect ...#lit X Y Z : the block at X Y Z (candle or campfire) is lit. */
    public static boolean lit(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        boolean lit = onServer(mc, () -> {
            var s = level(mc).getBlockState(pos(a, 0));
            return s.hasProperty(BlockStateProperties.LIT) && s.getValue(BlockStateProperties.LIT);
        });
        Playtest.note("lit " + args.trim() + " = " + lit);
        return lit;
    }

    /** expect ...#powered X Y Z : the block at X Y Z has redstone POWER > 0 (target under an echo arrow). */
    public static boolean powered(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        int power = onServer(mc, () -> {
            var s = level(mc).getBlockState(pos(a, 0));
            return s.hasProperty(BlockStateProperties.POWER) ? s.getValue(BlockStateProperties.POWER) : -1;
        });
        Playtest.note("power " + args.trim() + " = " + power);
        return power > 0;
    }

    /**
     * expect ...#wandering R : odds + check. A wandering trader shows a few random offers per pool, so this re-rolls its
     * offers (max 300 times) until one sells a Sagittary arrow bundle and one buys feathers, then logs that set.
     */
    public static boolean wandering(Minecraft mc, String args) { // playtest-allow: odds: re-roll random wandering trader offers
        double r = Double.parseDouble(args.trim());
        return onServer(mc, () -> {
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            for (var e : level(mc).getEntities((net.minecraft.world.entity.Entity) null, new AABB(p.blockPosition()).inflate(r),
                    v -> v instanceof net.minecraft.world.item.trading.Merchant && !(v instanceof net.minecraft.world.entity.player.Player))) {
                var merchant = (net.minecraft.world.item.trading.Merchant) e;
                try {
                    java.lang.reflect.Field f = null;
                    for (Class<?> c = e.getClass(); c != null && f == null; c = c.getSuperclass())
                        for (var field : c.getDeclaredFields()) if (field.getName().equals("offers")) f = field;
                    f.setAccessible(true);
                    for (int roll = 1; roll <= 300; roll++) {
                        f.set(e, null);
                        boolean bundle = false, feathers = false;
                        for (var offer : merchant.getOffers()) {
                            bundle |= offer.getResult().getItem() instanceof ComponentArrowItem;
                            feathers |= offer.getCostA().getItem() == net.minecraft.world.item.Items.FEATHER;
                        }
                        if (bundle && feathers) {
                            for (var offer : merchant.getOffers())
                                Playtest.note("wandering offer: " + offer.getCostA().getCount() + " " + offer.getCostA().getHoverName().getString()
                                        + " -> " + offer.getResult().getCount() + " " + offer.getResult().getHoverName().getString());
                            Playtest.note("wandering rolls: " + roll);
                            return true;
                        }
                    }
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
            }
            return false;
        });
    }

    /** expect ...#stat NAME MIN : the player's sagittary custom stat NAME is at least MIN. */
    public static boolean stat(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        int v = onServer(mc, () -> {
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            var wanted = net.vg.sagittary.util.ModIds.of(a[0]);
            // The stat is keyed by the registered Identifier instance, not an equal copy.
            for (var id : net.minecraft.core.registries.BuiltInRegistries.CUSTOM_STAT)
                if (id.equals(wanted)) return p.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(id));
            return -1;
        });
        Playtest.note("stat sagittary:" + a[0] + " = " + v);
        return v >= Integer.parseInt(a[1]);
    }

    /** expect ...#echo : logs every echo arrow's state (always true). */
    public static boolean echo(Minecraft mc, String args) {
        return onServer(mc, () -> {
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            for (var a : level(mc).getEntitiesOfClass(net.vg.sagittary.entity.ComponentArrowEntity.class, new AABB(p.blockPosition()).inflate(32), x -> true))
                Playtest.note("arrow " + a.getTipComponent() + " at " + a.position() + " ticks=" + a.echoListenTicks() + " stuck=" + a.stuckBlock()
                        + " cooldown=" + a.echoCooldown() + " player=" + p.position() + " dist=" + Math.sqrt(p.distanceToSqr(a)));
            return true;
        });
    }

    /**
     * click left @...#configButton : ModMenu's configure button for the selected mod. 26.3's ModMenu
     * labels it with modmenu.configure ("Configure..."); older ones draw an unlabelled icon button at the top right of the
     * details pane. Returns its centre in gui pixels.
     */
    public static int[] configButton(Minecraft mc, String args) {
        net.minecraft.client.gui.screens.Screen screen = Playtest.screen(mc);
        net.minecraft.client.gui.components.AbstractWidget icon = null;
        String configure = net.minecraft.client.resources.language.I18n.get("modmenu.configure");
        for (Object o : screen.children()) {
            if (!(o instanceof net.minecraft.client.gui.components.AbstractWidget w) || !w.visible) continue;
            String label = w.getMessage().getString();
            if (label.equals(configure)) return new int[]{w.getX() + w.getWidth() / 2, w.getY() + w.getHeight() / 2};
            if (label.isEmpty() && w.getX() > screen.width / 2 && w.getY() < screen.height / 3
                    && w.getWidth() <= 24 && (icon == null || w.getX() > icon.getX())) icon = w;
        }
        if (icon == null) throw new IllegalStateException("no ModMenu configure button");
        return new int[]{icon.getX() + icon.getWidth() / 2, icon.getY() + icon.getHeight() / 2};
    }
}
