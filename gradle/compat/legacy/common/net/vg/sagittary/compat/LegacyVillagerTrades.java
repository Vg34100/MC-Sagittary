package net.vg.sagittary.compat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.architectury.registry.level.entity.trade.TradeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21 {
import net.minecraft.world.item.trading.ItemCost;
//? }
import net.minecraft.world.item.trading.MerchantOffer;
import net.vg.sagittary.component.ArrowParts;
import net.vg.sagittary.item.ComponentArrowItem;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/** 1.21 has no data-driven villager trades. Keep offer values in the canonical JSON. */
public final class LegacyVillagerTrades {
    private LegacyVillagerTrades() {}

    /** Trades are added once at startup here, so the config switches need a restart before 26.1. */
    public static void register() {
        if (net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.FLETCHER_TRADES)) {
            register("copper_arrows", 2);
            register("glowstone_arrows", 3);
            register("amethyst_arrows", 4);
            register("hunter_quiver_upgrade", 5);
        }
        if (net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.WANDERING_TRADES)) {
            //? if >=1.21 {
            TradeRegistry.registerTradeForWanderingTrader(true, listing("wandering_ender_pearl_arrows"), listing("wandering_breeze_rod_arrows"));
            //? } else {
            /*TradeRegistry.registerTradeForWanderingTrader(true, listing("wandering_ender_pearl_arrows"));
            *///? }
            TradeRegistry.registerTradeForWanderingTrader(false, listing("wandering_feathers"));
        }
    }

    private static void register(String name, int level) {
        TradeRegistry.registerVillagerTrade(VillagerProfession.FLETCHER, level, listing(name));
    }

    private static net.minecraft.world.entity.npc.VillagerTrades.ItemListing listing(String name) {
        try (var input = Objects.requireNonNull(LegacyVillagerTrades.class.getResourceAsStream(
                "/data/sagittary/villager_trade/" + name + ".json"));
             var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            var trade = JsonParser.parseReader(reader).getAsJsonObject();
            return (entity, random) -> {
                var wants = trade.getAsJsonObject("wants");
                var additional = trade.getAsJsonObject("additional_wants");
                var gives = trade.getAsJsonObject("gives");
                int xp = trade.has("xp") ? trade.get("xp").getAsInt() : 1;
                //? if >=1.21 {
                return new MerchantOffer(new ItemCost(item(wants), wants.get("count").getAsInt()),
                        additional == null ? Optional.empty() : Optional.of(new ItemCost(item(additional), additional.get("count").getAsInt())),
                //? } else {
                /*return new MerchantOffer(new ItemStack(item(wants), wants.get("count").getAsInt()),
                        additional == null ? ItemStack.EMPTY : new ItemStack(item(additional), additional.get("count").getAsInt()),
                *///? }
                        result(gives),
                        trade.get("max_uses").getAsInt(), xp,
                        trade.get("reputation_discount").getAsFloat());
            };
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Cannot load Sagittary's legacy trade " + name, exception);
        }
    }

    /** The given stack; Sagittary arrow parts are applied through the item so 1.20.1 NBT matches too. */
    private static ItemStack result(JsonObject gives) {
        ItemStack stack = new ItemStack(item(gives), gives.has("count") ? gives.get("count").getAsInt() : 1);
        var components = gives.getAsJsonObject("components");
        if (components != null && components.has("sagittary:arrow_parts")) {
            var parts = components.getAsJsonObject("sagittary:arrow_parts");
            ComponentArrowItem.setArrowPartsOnStack(stack, new ArrowParts(parts.get("tip").getAsString(),
                    parts.get("shaft").getAsString(), parts.get("fletching").getAsString()));
        }
        return stack;
    }

    private static Item item(JsonObject cost) {
        return BuiltInRegistries.ITEM.get(net.vg.sagittary.util.ModIds.parse(cost.get("id").getAsString()));
    }
}
