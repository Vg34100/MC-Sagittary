package net.vg.sagittary.compat.jade;

import net.vg.sagittary.entity.ComponentArrowEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Optional Jade look-at tooltip: what an arrow stuck in a block is made of. Never loaded without Jade. */
@WailaPlugin
public final class SagittaryJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(ArrowPartsTooltip.INSTANCE, ComponentArrowEntity.class);
        registration.registerBlockComponent(PracticeTargetTooltip.INSTANCE, net.vg.sagittary.block.PracticeTargetBlock.class);
    }
}
