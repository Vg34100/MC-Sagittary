package net.vg.sagittary.compat.emi;

//? if <26.1 {
/*import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.item.ComponentArrowItem;
import net.vg.sagittary.util.ModIds;

/^*
 * EMI: a Fletching Table category (tip + shaft + fletching = arrows, with the fletching table as its
 * workstation) and an information page per component. EMI has no release after 1.21.1.
 ^/
@EmiEntrypoint
public class SagittaryEmiPlugin implements EmiPlugin {
    private static final EmiRecipeCategory FLETCHING = new EmiRecipeCategory(ModIds.of("fletching_table"), EmiStack.of(Items.FLETCHING_TABLE));

    private static List<ArrowComponent> available(ArrowComponent.ComponentType type) {
        return java.util.Arrays.stream(ArrowComponent.values())
                .filter(c -> c.getType() == type && c.getCraftingItem() != null && c.getCraftingItem() != Items.AIR).toList();
    }

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(FLETCHING);
        registry.addWorkstation(FLETCHING, EmiStack.of(Items.FLETCHING_TABLE));
        for (ArrowComponent tip : available(ArrowComponent.ComponentType.TIP))
            for (ArrowComponent shaft : available(ArrowComponent.ComponentType.SHAFT))
                for (ArrowComponent fletching : available(ArrowComponent.ComponentType.FLETCHING))
                    registry.addRecipe(new Fletch(tip, shaft, fletching));
        for (ArrowComponent component : ArrowComponent.values()) {
            if (component.getCraftingItem() == null || component.getCraftingItem() == Items.AIR) continue;
            String key = component.configName();
            registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(component.getCraftingItem())),
                    List.of(Component.translatable("jei.sagittary.type." + component.getType().name().toLowerCase()),
                            Component.translatable("jei.sagittary.component." + key + ".desc")),
                    ModIds.of("/info/" + key)));
        }
    }

    private static final class Fletch extends BasicEmiRecipe {
        Fletch(ArrowComponent tip, ArrowComponent shaft, ArrowComponent fletching) {
            super(FLETCHING, ModIds.of("/fletching/" + tip.getMaterialName() + "/" + shaft.getMaterialName() + "/" + fletching.getMaterialName()), 118, 18);
            inputs.add(EmiStack.of(tip.getCraftingItem()));
            inputs.add(EmiStack.of(shaft.getCraftingItem()));
            inputs.add(EmiStack.of(fletching.getCraftingItem()));
            outputs.add(EmiStack.of(ComponentArrowItem.createComponentArrow(tip, shaft, fletching)));
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.get(0), 0, 0);
            widgets.addSlot(inputs.get(1), 20, 0);
            widgets.addSlot(inputs.get(2), 40, 0);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 66, 1);
            widgets.addSlot(outputs.get(0), 96, 0).recipeContext(this);
        }
    }
}
*///? } else {
/** EMI has no 26.x release; nothing to register. */
public class SagittaryEmiPlugin {
}
//? }
