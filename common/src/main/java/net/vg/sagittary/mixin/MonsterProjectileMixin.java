package net.vg.sagittary.mixin;

import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.vg.sagittary.loot.MobArrows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skeletons, strays, bogged and pillagers sometimes load a Sagittary arrow (see MobArrows). */
@Mixin(Monster.class)
public abstract class MonsterProjectileMixin {
    @Inject(method = "getProjectile", at = @At("RETURN"), cancellable = true)
    private void sagittary$mobArrow(ItemStack weapon, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack picked = MobArrows.pick((Monster) (Object) this, cir.getReturnValue());
        if (picked != cir.getReturnValue()) cir.setReturnValue(picked);
    }
}
