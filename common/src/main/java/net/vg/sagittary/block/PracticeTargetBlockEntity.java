package net.vg.sagittary.block;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.HolderLookup;
//? }
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//? }
import net.vg.sagittary.registry.ObjectRegistry;

/** Hit count, last and best accuracy of a practice target (synced for Jade). */
public class PracticeTargetBlockEntity extends BlockEntity {
    private int hits;
    private int last;
    private int best;

    public PracticeTargetBlockEntity(BlockPos pos, BlockState state) {
        super(ObjectRegistry.PRACTICE_TARGET_ENTITY.get(), pos, state);
    }

    public static BlockEntityType<PracticeTargetBlockEntity> createType(Block block) {
        //? if >=26.1 {
        return net.vg.sagittary.util.BlockEntityTypes.create(PracticeTargetBlockEntity::new, block);
        //? } else {
        /*return BlockEntityType.Builder.of(PracticeTargetBlockEntity::new, block).build(null);
        *///? }
    }

    public int hits() { return hits; }
    public int last() { return last; }
    public int best() { return best; }

    void record(int accuracy) {
        hits++;
        last = accuracy;
        best = Math.max(best, accuracy);
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    //? if >=26.1 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("hits", hits);
        output.putInt("last", last);
        output.putInt("best", best);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        hits = input.getIntOr("hits", 0);
        last = input.getIntOr("last", 0);
        best = input.getIntOr("best", 0);
    }
    //? } else if >=1.21 {
    /*@Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        write(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(tag);
    }
    *///? } else {
    /*@Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        write(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        read(tag);
    }
    *///? }

    private void write(CompoundTag tag) {
        tag.putInt("hits", hits);
        tag.putInt("last", last);
        tag.putInt("best", best);
    }

    private void read(CompoundTag tag) {
        //? if <26.1 {
        /*hits = tag.getInt("hits");
        last = tag.getInt("last");
        best = tag.getInt("best");
        *///? }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    //? if >=1.21 {
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
    //? } else {
    /*@Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
    *///? }
}
