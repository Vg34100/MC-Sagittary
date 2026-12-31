package net.vg.sagittary.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A target that keeps score: it gives the usual accuracy pulse, remembers the hit count, the last and
 * the best accuracy (1-15), tells the shooter on the action bar, and a comparator reads the last hit.
 */
public class PracticeTargetBlock extends TargetBlock implements EntityBlock {
    public PracticeTargetBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PracticeTargetBlockEntity(pos, state);
    }

    @Override
    //? if >=1.21 {
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
    //? } else {
    /*public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
    *///? }
        super.onProjectileHit(level, state, hit, projectile);
        if (level.isClientSide()) return;
        BlockPos pos = hit.getBlockPos();
        BlockState now = level.getBlockState(pos);
        int accuracy = now.hasProperty(BlockStateProperties.POWER) ? now.getValue(BlockStateProperties.POWER) : 0;
        if (accuracy <= 0 || !(level.getBlockEntity(pos) instanceof PracticeTargetBlockEntity target)) return;
        target.record(accuracy);
        if (projectile.getOwner() instanceof ServerPlayer player) {
            player.awardStat(net.vg.sagittary.stats.SagittaryStats.PRACTICE_TARGET_HITS.get());
            if (net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.PRACTICE_SCORE)) player.sendSystemMessage(Component.translatable("block.sagittary.practice_target.score",
                    accuracy, target.best(), target.hits()), true);
        }
    }

    @Override
    //? if >=1.21 {
    protected boolean hasAnalogOutputSignal(BlockState state) {
    //? } else {
    /*public boolean hasAnalogOutputSignal(BlockState state) {
    *///? }
        return true;
    }

    @Override
    //? if >=26.1 {
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
    //? } else if >=1.21 {
    /*protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
    *///? } else {
    /*public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
    *///? }
        return level.getBlockEntity(pos) instanceof PracticeTargetBlockEntity target ? target.last() : 0;
    }
}
