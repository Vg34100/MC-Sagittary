package net.vg.sagittary.forge;

import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.vg.sagittary.Sagittary;
import net.vg.sagittary.registry.ObjectRegistry;

@Mod(Sagittary.MOD_ID)
public final class SagittaryForge {
    public SagittaryForge() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        EventBuses.registerModEventBus(Sagittary.MOD_ID, bus);
        Sagittary.init();
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ObjectRegistry::registerDispenserBehaviors));
        if (FMLEnvironment.dist == Dist.CLIENT) SagittaryForgeClient.init(bus);
    }
}
