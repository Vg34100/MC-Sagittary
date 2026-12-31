package net.vg.sagittary.compat.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.vg.sagittary.block.PracticeTargetBlockEntity;
import net.vg.sagittary.util.ModIds;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Client side: a practice target's hits, last and best accuracy (the block entity is synced). */
public enum PracticeTargetTooltip implements IBlockComponentProvider {
    INSTANCE;

    static final Identifier UID = ModIds.of("practice_target");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof PracticeTargetBlockEntity target)) return;
        tooltip.add(Component.translatable("block.sagittary.practice_target.hits", target.hits()));
        if (target.hits() > 0) {
            tooltip.add(Component.translatable("block.sagittary.practice_target.last", target.last()));
            tooltip.add(Component.translatable("block.sagittary.practice_target.best", target.best()));
        }
    }
}
