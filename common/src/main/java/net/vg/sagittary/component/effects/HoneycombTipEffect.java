package net.vg.sagittary.component.effects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.vg.sagittary.config.SagittarySettings;
import net.vg.sagittary.entity.ComponentArrowEntity;

/** Honeycomb tips glue the target in place for a moment, like walking on a honey block, and drip honey. */
public class HoneycombTipEffect implements ComponentEffect {
    @Override
    public void onEntityHit(EntityHitResult hit, ComponentArrowEntity arrow) {
        if (!(arrow.level() instanceof ServerLevel level) || !(hit.getEntity() instanceof LivingEntity target)) return;
        int ticks = SagittarySettings.get(SagittarySettings.HONEY_TICKS);
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, 6), arrow.getOwner());
        level.sendParticles(ParticleTypes.FALLING_HONEY, target.getX(), target.getY() + target.getBbHeight() * 0.7, target.getZ(),
                12, target.getBbWidth() * 0.4, target.getBbHeight() * 0.3, target.getBbWidth() * 0.4, 0.0);
    }

    @Override
    public void onTick(ComponentArrowEntity arrow) {
        if (arrow.level().isClientSide() && arrow.getRandom().nextInt(4) == 0) {
            arrow.level().addParticle(ParticleTypes.DRIPPING_HONEY, arrow.getX(), arrow.getY(), arrow.getZ(), 0, 0, 0);
        }
    }
}
