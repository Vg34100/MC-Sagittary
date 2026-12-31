package net.vg.sagittary.component.effects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.vg.sagittary.entity.ComponentArrowEntity;

/**
 * Magma cream tips fly burning, like a Flame bow's arrows: vanilla then sets the target alight
 * and lights candles, campfires and TNT that the arrow hits.
 */
public class MagmaCreamTipEffect implements ComponentEffect {
    @Override
    public void onTick(ComponentArrowEntity arrow) {
        if (!arrow.level().isClientSide() && !arrow.isInWater() && arrow.getRemainingFireTicks() < 20) {
            arrow.setRemainingFireTicks(100);
        }
    }

    @Override
    public void onEntityHit(EntityHitResult hit, ComponentArrowEntity arrow) {
        if (!arrow.level().isClientSide() && hit.getEntity() instanceof LivingEntity target && !target.fireImmune()) {
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 100));
        }
    }
}
