package net.vg.sagittary.compat.jade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.vg.sagittary.entity.ComponentArrowEntity;
import net.vg.sagittary.feel.SagittaryFeel;
import net.vg.sagittary.util.ModIds;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Client side: the tip, shaft and fletching (synced entity data) and the target block signal. */
public enum ArrowPartsTooltip implements IEntityComponentProvider {
    INSTANCE;

    static final Identifier UID = ModIds.of("arrow_parts");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (!(accessor.getEntity() instanceof ComponentArrowEntity arrow)) return;
        tooltip.add(Component.translatable("tooltip.sagittary.tip").append(": ").append(arrow.getTipComponent().getDisplayName()));
        tooltip.add(Component.translatable("tooltip.sagittary.shaft").append(": ").append(arrow.getShaftComponent().getDisplayName()));
        tooltip.add(Component.translatable("tooltip.sagittary.fletching").append(": ").append(arrow.getFletchingComponent().getDisplayName()));
        tooltip.add(Component.translatable("tooltip.sagittary.target_signal",
                SagittaryFeel.targetSignal(arrow.getTipComponent())).withStyle(ChatFormatting.GRAY));
    }
}
