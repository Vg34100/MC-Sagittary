package net.vg.sagittary.mixin;

import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.vg.sagittary.loot.VanillaSources;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** retrieve() returns 1 when the rod pulled in a loot-table catch (2 = ground, 3/5 = hooked entity). */
@Mixin(FishingHook.class)
public abstract class FishingTreasureMixin {
    @Shadow @Final private int luck;
    @Inject(method = "retrieve", at = @At("RETURN"))
    private void sagittary$treasureArrows(ItemStack rod, CallbackInfoReturnable<Integer> ci) {
        if (ci.getReturnValue() != 1) return;
        var hook = (FishingHook) (Object) this;
        var player = hook.getPlayerOwner();
        VanillaSources.fished(hook, luck + (player == null ? 0 : (int) player.getLuck()));
    }
}
