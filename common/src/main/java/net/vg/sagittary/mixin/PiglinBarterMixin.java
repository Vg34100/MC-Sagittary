package net.vg.sagittary.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import net.vg.sagittary.loot.VanillaSources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Piglins now and then barter a bundle of gold-tipped blaze rod arrows instead of the vanilla roll. */
@Mixin(PiglinAi.class)
public abstract class PiglinBarterMixin {
    @Inject(method = "getBarterResponseItems", at = @At("RETURN"), cancellable = true)
    private static void sagittary$barter(Piglin piglin, CallbackInfoReturnable<List<ItemStack>> ci) {
        ItemStack arrows = VanillaSources.barter(piglin.getRandom());
        if (arrows != null) {
            var result = new ArrayList<ItemStack>();
            result.add(arrows);
            ci.setReturnValue(result);
        }
    }
}
