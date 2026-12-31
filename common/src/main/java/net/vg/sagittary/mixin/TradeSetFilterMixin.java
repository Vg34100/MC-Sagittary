package net.vg.sagittary.mixin;

//? if >=26.1 {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import net.vg.sagittary.Sagittary;
import net.vg.sagittary.config.SagittarySettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.1+ trades are data-driven, so the config switches act on the generated offers: when a switch is
 * off, offers selling Sagittary items (and the wandering trader's feather purchase) are left out.
 */
@Mixin(AbstractVillager.class)
public abstract class TradeSetFilterMixin {
    @Inject(method = "addOffersFromTradeSet", at = @At("TAIL"))
    private void sagittary$filterOffers(ServerLevel level, MerchantOffers offers, ResourceKey<TradeSet> set, CallbackInfo ci) {
        boolean wandering = (Object) this instanceof WanderingTrader;
        boolean enabled = SagittarySettings.get(wandering ? SagittarySettings.WANDERING_TRADES : SagittarySettings.FLETCHER_TRADES);
        if (enabled) return;
        offers.removeIf(offer -> sagittary$ours(offer, wandering));
    }

    private static boolean sagittary$ours(MerchantOffer offer, boolean wandering) {
        var result = BuiltInRegistries.ITEM.getKey(offer.getResult().getItem());
        if (result != null && result.getNamespace().equals(Sagittary.MOD_ID)) return true;
        return wandering && offer.getBaseCostA().is(Items.FEATHER) && offer.getResult().is(Items.EMERALD);
    }
}
//? } else {
/*/^* Before 26.1 the config switches decide which trades LegacyVillagerTrades registers. *^/
public abstract class TradeSetFilterMixin {}
*///? }
