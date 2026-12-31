package net.vg.sagittary.feel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.config.SagittarySettings;
import net.vg.sagittary.entity.ComponentArrowEntity;

/**
 * An echo shard arrow stuck in a block listens like a sculk sensor for a while: a mob or player moving
 * (not sneaking) within 8 blocks sends a vibration to it, it clicks, and the block it is stuck in gets
 * a pulse when that block can carry one (a target block or a lightning rod).
 */
public final class EchoListener {
    private EchoListener() {}

    public static final int RANGE = 8;
    private static final int COOLDOWN = 40;

    /** Called every tick while the arrow is stuck. */
    public static void tick(ComponentArrowEntity arrow) {
        if (arrow.getTipComponent() != ArrowComponent.ECHO_SHARD_TIP || !(arrow.level() instanceof ServerLevel level)) return;
        int listening = arrow.echoListenTicks();
        int limit = SagittarySettings.get(SagittarySettings.ECHO_LISTEN_SECONDS) * 20;
        if (listening >= limit) return;
        arrow.setEchoListenTicks(listening + 1);
        if (arrow.echoCooldown() > 0) { arrow.setEchoCooldown(arrow.echoCooldown() - 1); return; }
        if (listening % 2 != 0) return;
        BlockPos stuck = arrow.stuckBlock();
        if (stuck == null) return;
        for (LivingEntity source : level.getEntitiesOfClass(LivingEntity.class, arrow.getBoundingBox().inflate(RANGE),
                e -> e.isAlive() && !e.isSpectator() && !e.isSteppingCarefully() && e.distanceToSqr(e.xo, e.yo, e.zo) > 0.0009)) {
            if (source.distanceToSqr(arrow) > RANGE * RANGE) continue;
            trigger(level, arrow, stuck, source);
            arrow.setEchoCooldown(COOLDOWN);
            return;
        }
    }

    private static void trigger(ServerLevel level, ComponentArrowEntity arrow, BlockPos stuck, LivingEntity source) {
        int travel = Math.max(1, (int) Math.round(Math.sqrt(source.distanceToSqr(arrow))));
        level.sendParticles(new VibrationParticleOption(new BlockPositionSource(arrow.blockPosition()), travel),
                source.getX(), source.getY() + 0.5, source.getZ(), 1, 0, 0, 0, 0);
        level.playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 0.8F,
                1.1F + level.getRandom().nextFloat() * 0.2F);
        BlockState state = level.getBlockState(stuck);
        if (state.getBlock() instanceof TargetBlock && state.hasProperty(BlockStateProperties.POWER)) {
            level.setBlock(stuck, state.setValue(BlockStateProperties.POWER, 15), 3);
            level.scheduleTick(stuck, state.getBlock(), 20);
        } else if (state.getBlock() instanceof LightningRodBlock rod) {
            rod.onLightningStrike(state, level, stuck);
        }
    }
}
