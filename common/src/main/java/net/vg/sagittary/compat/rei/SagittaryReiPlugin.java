package net.vg.sagittary.compat.rei;

//? if fabric || forge || <26.1 || >=26.1.2 {
import java.util.List;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vg.sagittary.component.ArrowComponent;
import net.vg.sagittary.registry.ObjectRegistry;

/**
 * REI information pages: what each component does, and how the fletching table puts them together.
 * (JEI and EMI also get a fletching recipe category.)
 */
//? if !fabric {
/*@me.shedaniel.rei.forge.REIPluginClient
*///? }
public class SagittaryReiPlugin implements REIClientPlugin {
    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (ArrowComponent component : ArrowComponent.values()) {
            if (component.getCraftingItem() == null || component.getCraftingItem() == Items.AIR) continue;
            String key = component.configName();
            BuiltinClientPlugin.getInstance().registerInformation(EntryIngredients.of(new ItemStack(component.getCraftingItem())),
                    component.getDisplayName(), lines -> {
                        lines.add(Component.translatable("jei.sagittary.type." + component.getType().name().toLowerCase()));
                        lines.add(Component.translatable("jei.sagittary.component." + key + ".desc"));
                        return lines;
                    });
        }
        BuiltinClientPlugin.getInstance().registerInformation(
                EntryIngredients.ofItemStacks(List.of(new ItemStack(Items.FLETCHING_TABLE), new ItemStack(ObjectRegistry.COMPONENT_ARROW_ITEM.get()))),
                Component.translatable("jei.sagittary.fletching_table.title"),
                lines -> { lines.add(Component.translatable("rei.sagittary.fletching")); return lines; });
    }
}
//? } else {
/*/^* REI has no release for this NeoForge version; nothing to register. *^/
public class SagittaryReiPlugin {
}
*///? }
