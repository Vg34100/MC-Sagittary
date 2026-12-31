package net.vg.sagittary.feel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.entity.ComponentArrowEntity;
import net.vg.sagittary.config.SagittarySettings;
import net.vg.sagittary.sound.SagittarySounds;

//? if >=26.2 {
/*import static net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT;
*///? } else {
import static net.minecraft.world.entity.EntityType.LIGHTNING_BOLT;
//? }

/** Sounds and block reactions that make arrows, quivers and the fletching table feel physical. */
public final class SagittaryFeel {
    private SagittaryFeel() {}

    private static long lastDrawTick = -1;
    private static int lastDrawPlayer = -1;
    private static long lastCraftTick = -1;

    /** Redstone signal a target block gives when an arrow with this tip hits it. Copper conducts: always 15. */
    public static int targetSignal(ArrowComponent tip) {
        return switch (tip) {
            case FLINT_TIP -> 1;
            case SLIME_TIP -> 2;
            case GLOWSTONE_TIP -> 3;
            case IRON_TIP -> 4;
            case GOLD_TIP -> 5;
            case AMETHYST_TIP -> 6;
            case ENDER_PEARL_TIP -> 7;
            case ECHO_SHARD_TIP -> 8;
            case DIAMOND_TIP -> 9;
            case RUBY_TIP -> 10;
            case SAPPHIRE_TIP -> 11;
            case TOPAZ_TIP -> 12;
            case BRONZE_TIP -> 13;
            case INVAR_TIP -> 13;
            case ELECTRUM_TIP -> 14;
            case HONEYCOMB_TIP -> 2;
            case MAGMA_CREAM_TIP -> 10;
            case COPPER_TIP -> 15;
            default -> 1;
        };
    }

    /** An arrow left a quiver to be fired: a soft leather rustle (once per player per tick). */
    public static void quiverDraw(Player player) {
        Level level = player.level();
        if (level.isClientSide()) return;
        player.awardStat(net.vg.sagittary.stats.SagittaryStats.QUIVER_ARROWS_DRAWN.get());
        long now = level.getGameTime();
        if (now == lastDrawTick && player.getId() == lastDrawPlayer) return;
        lastDrawTick = now;
        lastDrawPlayer = player.getId();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_REMOVE_ONE,
                SoundSource.PLAYERS, 0.5F, 0.6F + level.getRandom().nextFloat() * 0.15F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), leather(),
                SoundSource.PLAYERS, 0.35F, 1.3F);
    }

    /** Arrows went into a quiver: the leather rustle on top of the bundle sound. */
    public static void quiverInsert(Entity entity) {
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), leather(),
                SoundSource.PLAYERS, 0.45F, 1.1F + entity.level().getRandom().nextFloat() * 0.2F);
    }

    /** The fletching table made arrows: the fletcher's own feather-and-wood tap. */
    public static void fletchCraft(Level level, BlockPos pos) {
        if (level.isClientSide() || level.getGameTime() == lastCraftTick) return;
        lastCraftTick = level.getGameTime();
        level.playSound(null, pos, SoundEvents.VILLAGER_WORK_FLETCHER, SoundSource.BLOCKS, 0.9F,
                0.95F + level.getRandom().nextFloat() * 0.15F);
    }

    /**
     * Impact sound of the arrow's tip: its own block or mob hit sound, a shared accent layer for some
     * materials, and a flame whoosh for blaze rod shafts.
     */
    public static void impact(ComponentArrowEntity arrow, boolean hitEntity) {
        Level level = arrow.level();
        if (level.isClientSide()) return;
        float jitter = level.getRandom().nextFloat() * 0.2F;
        ArrowComponent tip = arrow.getTipComponent();
        if (SagittarySettings.get(SagittarySettings.TIP_SOUNDS)) {
            SoundEvent own = SagittarySounds.tipHit(tip, hitEntity);
            if (own != null) play(arrow, own, 1.0F, 0.9F + jitter);
            SagittarySounds.Accent accent = SagittarySounds.accent(tip, hitEntity);
            if (accent != null) play(arrow, accent.sound(), 1.0F, 0.9F + jitter);
        }
        if (arrow.getShaftComponent() == ArrowComponent.BLAZE_ROD_SHAFT) {
            play(arrow, SoundEvents.FIRECHARGE_USE, 0.5F, 1.2F + jitter);
        }
        // Hard tips throw a few sparks where they bite into a block.
        if (!hitEntity && level instanceof ServerLevel server) {
            switch (tip) {
                case FLINT_TIP, IRON_TIP, DIAMOND_TIP, INVAR_TIP, BRONZE_TIP ->
                        server.sendParticles(ParticleTypes.CRIT, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.05, 0.05, 0.05, 0.25);
                default -> {}
            }
        }
    }

    /**
     * Block reactions after vanilla handled the hit: target blocks read the tip, and a
     * copper tip stuck in a lightning rod conducts (a redstone pulse), or calls lightning in a storm.
     */
    public static void blockHit(ComponentArrowEntity arrow, BlockHitResult hit) {
        if (!(arrow.level() instanceof ServerLevel level)) return;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        ArrowComponent tip = arrow.getTipComponent();
        if (state.getBlock() instanceof TargetBlock && !(state.getBlock() instanceof net.vg.sagittary.block.PracticeTargetBlock) && state.hasProperty(BlockStateProperties.POWER)
                && SagittarySettings.get(SagittarySettings.TARGET_SIGNAL)) {
            int signal = targetSignal(tip);
            // Vanilla already set its accuracy-based power and scheduled the reset tick.
            level.setBlock(pos, state.setValue(BlockStateProperties.POWER, signal), 3);
            float pitch = (float) Math.pow(2.0, (signal - 12) / 12.0);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.8F, pitch);
        } else if (tip == ArrowComponent.COPPER_TIP && state.getBlock() instanceof LightningRodBlock rod) {
            Vec3 top = Vec3.atBottomCenterOf(pos.above());
            if (level.isThundering() && level.canSeeSky(pos.above()) && SagittarySettings.get(SagittarySettings.ROD_LIGHTNING)) {
                LightningBolt bolt = LIGHTNING_BOLT.create(
                        level,
                        //? if <1.21 {
                        /*null,
                        *///? }
                        null,
                        pos.above(),
                        //? if >=26.1 {
                        net.minecraft.world.entity.EntitySpawnReason.EVENT,
                        //? } else {
                        /*net.minecraft.world.entity.MobSpawnType.EVENT,
                        *///? }
                        false,
                        false);
                if (bolt != null) {
                    bolt.setPos(top.x, top.y, top.z);
                    level.addFreshEntity(bolt);
                }
            } else if (SagittarySettings.get(SagittarySettings.ROD_CONDUCTS)) {
                rod.onLightningStrike(state, level, pos);
                level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.4F, 2.0F);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, top.x, top.y - 0.4, top.z, 18, 0.15, 0.5, 0.15, 0.2);
            }
        }
    }

    private static void play(Entity at, SoundEvent sound, float volume, float pitch) {
        at.level().playSound(null, at.getX(), at.getY(), at.getZ(), sound, SoundSource.NEUTRAL, volume, pitch);
    }

    private static SoundEvent leather() {
        //? if >=1.21 {
        return SoundEvents.ARMOR_EQUIP_LEATHER.value();
        //? } else {
        /*return SoundEvents.ARMOR_EQUIP_LEATHER;
        *///? }
    }
}
