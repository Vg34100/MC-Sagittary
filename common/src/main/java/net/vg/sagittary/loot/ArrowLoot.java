package net.vg.sagittary.loot;

import dev.architectury.event.events.common.LootEvent;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
//? } else {
/*import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;
*///? }
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.component.ArrowParts;
import net.vg.sagittary.item.ComponentArrowItem;
import net.vg.sagittary.registry.ObjectRegistry;

/** Component arrows in vanilla chests and as archer drops. */
public final class ArrowLoot {
    private ArrowLoot() {}

    /** Called for every loot table load with the table's id (namespace:path). */
    public static void modify(String id, LootEvent.LootTableModificationContext context) {
        if (id.startsWith("minecraft:entities/") && !net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.MOB_DROPS)) return;
        if (id.startsWith("minecraft:chests/") && !net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.CHEST_ARROWS)) return;
        switch (id) {
            // Archer drops: only when a player made the kill, like vanilla's rare drops.
            case "minecraft:entities/skeleton" -> drop(context, MobArrows.Archer.SKELETON);
            case "minecraft:entities/stray" -> drop(context, MobArrows.Archer.STRAY);
            case "minecraft:entities/bogged" -> drop(context, MobArrows.Archer.BOGGED);
            case "minecraft:entities/pillager" -> drop(context, MobArrows.Archer.PILLAGER);
            // Chests.
            case "minecraft:chests/pillager_outpost" -> chest(context, 0.5F,
                    arrows(ArrowComponent.IRON_TIP, ArrowComponent.BAMBOO_SHAFT, ArrowComponent.FEATHER_FLETCHING, 4, 8, 3),
                    arrows(ArrowComponent.COPPER_TIP, ArrowComponent.STICK_SHAFT, ArrowComponent.FEATHER_FLETCHING, 4, 8, 1));
            case "minecraft:chests/simple_dungeon" -> chest(context, 0.35F,
                    arrows(ArrowComponent.FLINT_TIP, ArrowComponent.BONE_SHAFT, ArrowComponent.FEATHER_FLETCHING, 4, 8, 2),
                    arrows(ArrowComponent.AMETHYST_TIP, ArrowComponent.BONE_SHAFT, ArrowComponent.FEATHER_FLETCHING, 3, 6, 1));
            case "minecraft:chests/abandoned_mineshaft" -> chest(context, 0.3F,
                    arrows(ArrowComponent.GLOWSTONE_TIP, ArrowComponent.BAMBOO_SHAFT, ArrowComponent.FEATHER_FLETCHING, 4, 8, 1));
            case "minecraft:chests/village/village_fletcher" -> chest(context, 0.5F,
                    arrows(ArrowComponent.FLINT_TIP, ArrowComponent.BAMBOO_SHAFT, ArrowComponent.FEATHER_FLETCHING, 4, 10, 2),
                    arrows(ArrowComponent.COPPER_TIP, ArrowComponent.STICK_SHAFT, ArrowComponent.PAPER_FLETCHING, 4, 10, 1));
            case "minecraft:chests/bastion_other" -> chest(context, 0.3F,
                    arrows(ArrowComponent.GOLD_TIP, ArrowComponent.BLAZE_ROD_SHAFT, ArrowComponent.FEATHER_FLETCHING, 4, 8, 1));
            case "minecraft:chests/trial_chambers/corridor", "minecraft:chests/trial_chambers/supply" -> chest(context, 0.3F,
                    arrows(ArrowComponent.COPPER_TIP, ArrowComponent.BREEZE_ROD_SHAFT, ArrowComponent.FEATHER_FLETCHING, 3, 6, 1));
            default -> {}
        }
    }

    private static void drop(LootEvent.LootTableModificationContext context, MobArrows.Archer archer) {
        context.addPool(LootPool.lootPool()
                .setRolls(SagittaryLootModifier.oneRoll())
                .add(arrows(archer.tip, archer.shaft, archer.fletching, 1, 3, 1))
                .when(LootItemKilledByPlayerCondition.killedByPlayer())
                .when(LootItemRandomChanceCondition.randomChance(net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.MOB_DROP_CHANCE).floatValue())));
    }

    private static void chest(LootEvent.LootTableModificationContext context, float chance, LootPoolEntryContainer.Builder<?>... entries) {
        var pool = LootPool.lootPool().setRolls(SagittaryLootModifier.oneRoll());
        for (var entry : entries) pool.add(entry);
        context.addPool(pool.when(LootItemRandomChanceCondition.randomChance(chance)));
    }

    /** A loot entry for MIN..MAX component arrows with these parts. */
    static LootPoolEntryContainer.Builder<?> arrows(ArrowComponent tip, ArrowComponent shaft, ArrowComponent fletching, int min, int max, int weight) {
        // Loot tables load before item components are bound: never build an ItemStack here.
        ArrowParts parts = ArrowParts.of(tip, shaft, fletching);
        int model = ComponentArrowItem.getModelData(parts);
        var entry = LootItem.lootTableItem(ObjectRegistry.COMPONENT_ARROW_ITEM.get()).setWeight(weight);
        //? if >=1.21 {
        entry.apply(SetComponentsFunction.setComponent(ObjectRegistry.ARROW_PARTS.get(), parts));
        //? }
        //? if >=26.1 {
        entry.apply(SetComponentsFunction.setComponent(DataComponents.CUSTOM_MODEL_DATA,
                new net.minecraft.world.item.component.CustomModelData(java.util.List.of(), java.util.List.of(), java.util.List.of(String.valueOf(model)), java.util.List.of())));
        //? } else if >=1.21 {
        /*entry.apply(SetComponentsFunction.setComponent(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(model)));
        *///? } else {
        /*net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        net.minecraft.nbt.CompoundTag data = new net.minecraft.nbt.CompoundTag();
        data.putString("tip", parts.tip());
        data.putString("shaft", parts.shaft());
        data.putString("fletching", parts.fletching());
        tag.put("sagittary:arrow_parts", data);
        tag.putInt("CustomModelData", model);
        entry.apply(SetNbtFunction.setTag(tag));
        *///? }
        entry.apply(count(min, max));
        return entry;
    }

    private static LootItemFunction.Builder count(int min, int max) {
        //? if >=26.3 {
        /*return SetItemCountFunction.setCount(net.minecraft.core.Holder.direct(
                new net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator(
                        net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(min)),
                        net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(max)))));
        *///? } else {
        return SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(min, max));
        //? }
    }

    /** namespace:path of a loot table key (ResourceKey from 1.21, ResourceLocation on 1.20.1). */
    public static String id(Object key) {
        if (key instanceof net.minecraft.resources.ResourceKey<?> resourceKey) {
            //? if >=26.1 {
            return resourceKey.identifier().toString();
            //? } else {
            /*return resourceKey.location().toString();
            *///? }
        }
        return String.valueOf(key);
    }
}
