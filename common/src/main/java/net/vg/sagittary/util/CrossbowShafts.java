package net.vg.sagittary.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.config.SagittarySettings;
import net.vg.sagittary.item.ComponentArrowItem;
import net.vg.sagittary.item.QuiverItem;

/** Shaft effects that depend on the crossbow (the rest are in ComponentArrowEntity). */
public final class CrossbowShafts {
    private CrossbowShafts() {}

    /** Bamboo shafts are light: the Repeater Crossbow loads its magazine in 60% of the time. */
    public static float reloadFactor(LivingEntity shooter, ItemStack crossbow) {
        if (!(shooter instanceof Player player) || !SagittarySettings.get(SagittarySettings.CROSSBOW_SHAFTS)) return 1.0F;
        ItemStack next = QuiverItem.getArrowFromInventory(player, crossbow);
        return next.getItem() instanceof ComponentArrowItem && ComponentArrowItem.getShaftFromStack(next) == ArrowComponent.BAMBOO_SHAFT
                ? 0.6F : 1.0F;
    }
}
