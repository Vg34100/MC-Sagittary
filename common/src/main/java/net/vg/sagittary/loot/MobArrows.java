package net.vg.sagittary.loot;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.item.ComponentArrowItem;

/**
 * Vanilla archers that sometimes load Sagittary arrows instead of plain ones:
 * skeletons fire flint on bone, strays amethyst (with their usual slowness), bogged slime tips
 * (with their usual poison), pillagers iron tips on fast bamboo shafts.
 */
public final class MobArrows {
    private MobArrows() {}

    /** Chance per shot that a supported archer uses its component arrow: config mobs.shot_chance (0.3). */

    public enum Archer {
        SKELETON("skeleton", ArrowComponent.FLINT_TIP, ArrowComponent.BONE_SHAFT, ArrowComponent.FEATHER_FLETCHING),
        STRAY("stray", ArrowComponent.AMETHYST_TIP, ArrowComponent.BONE_SHAFT, ArrowComponent.FEATHER_FLETCHING),
        BOGGED("bogged", ArrowComponent.SLIME_TIP, ArrowComponent.BONE_SHAFT, ArrowComponent.FEATHER_FLETCHING),
        PILLAGER("pillager", ArrowComponent.IRON_TIP, ArrowComponent.BAMBOO_SHAFT, ArrowComponent.FEATHER_FLETCHING);

        public final String id;
        public final ArrowComponent tip, shaft, fletching;

        Archer(String id, ArrowComponent tip, ArrowComponent shaft, ArrowComponent fletching) {
            this.id = id;
            this.tip = tip;
            this.shaft = shaft;
            this.fletching = fletching;
        }

        public ItemStack arrow() {
            return ComponentArrowItem.createComponentArrow(tip, shaft, fletching);
        }
    }

    /** Which archer an entity is, by its vanilla id (class names moved between versions). */
    public static Archer of(Entity entity) {
        return entity == null ? null : of(entity.getType());
    }

    public static Archer of(EntityType<?> type) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (key == null || !key.getNamespace().equals("minecraft")) return null;
        for (Archer archer : Archer.values()) if (archer.id.equals(key.getPath())) return archer;
        return null;
    }

    /** Monster.getProjectile result: swap a plain arrow for the archer's component arrow now and then. */
    public static ItemStack pick(Entity shooter, ItemStack vanilla) {
        if (shooter.level().isClientSide() || !vanilla.is(Items.ARROW)) return vanilla;
        if (!net.vg.sagittary.config.SagittarySettings.get(net.vg.sagittary.config.SagittarySettings.MOB_ARROWS)) return vanilla;
        Archer archer = of(shooter);
        if (archer == null || !net.vg.sagittary.config.SagittarySettings.roll(shooter.level().getRandom(), net.vg.sagittary.config.SagittarySettings.MOB_SHOT_CHANCE)) return vanilla;
        return archer.arrow();
    }
}
