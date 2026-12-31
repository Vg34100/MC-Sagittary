package net.vg.sagittary.loot;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.item.ComponentArrowItem;

/** Sagittary arrows from vanilla systems that are not chests: piglin bartering and open-water fishing. */
public final class VanillaSources {
    private VanillaSources() {}
    // Chances: config loot.barter_chance (1 in 40) and loot.fishing_chance (1 in 50, plus that per point of luck).

    /** Replaces one barter's result, or null to keep vanilla's. */
    public static ItemStack barter(RandomSource random) {
        if (!net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.BARTERING) || random.nextDouble() >= net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.BARTER_CHANCE)) return null;
        ItemStack stack = ComponentArrowItem.createComponentArrow(
                ArrowComponent.GOLD_TIP, ArrowComponent.BLAZE_ROD_SHAFT, ArrowComponent.FEATHER_FLETCHING);
        stack.setCount(4 + random.nextInt(5));
        return stack;
    }

    /** Called after a rod pulled in a catch: now and then a few treasure arrows come up with it. */
    public static void fished(FishingHook hook, int luck) {
        if (!(hook.level() instanceof ServerLevel level) || !hook.isOpenWaterFishing() || !net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.FISHING)) return;
        Player player = hook.getPlayerOwner();
        if (player == null) return;
        if (level.getRandom().nextDouble() >= net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.FISHING_CHANCE) * (1 + Math.max(0, luck))) return;
        ItemStack stack = fishingTreasure(level.getRandom());
        var drop = new ItemEntity(level, hook.getX(), hook.getY(), hook.getZ(), stack);
        double dx = player.getX() - hook.getX(), dy = player.getY() - hook.getY(), dz = player.getZ() - hook.getZ();
        drop.setDeltaMovement(dx * .1, dy * .1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * .08, dz * .1);
        level.addFreshEntity(drop);
    }

    /** Sunken arrows: diamond tips on phantom membrane, or echo shard tips. */
    public static ItemStack fishingTreasure(RandomSource random) {
        ItemStack stack = random.nextBoolean()
                ? ComponentArrowItem.createComponentArrow(ArrowComponent.DIAMOND_TIP, ArrowComponent.STICK_SHAFT, ArrowComponent.PHANTOM_MEMBRANE_FLETCHING)
                : ComponentArrowItem.createComponentArrow(ArrowComponent.ECHO_SHARD_TIP, ArrowComponent.STICK_SHAFT, ArrowComponent.FEATHER_FLETCHING);
        stack.setCount(2 + random.nextInt(3));
        return stack;
    }
}
