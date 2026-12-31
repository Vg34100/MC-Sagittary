package net.vg.sagittary.mixin.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.vg.sagittary.client.QuiverBackLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

@Mixin(AvatarRenderer.class)
public abstract class QuiverBackRendererMixin extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {
//? } else {
/*import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

@Mixin(PlayerRenderer.class)
public abstract class QuiverBackRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
*///? }
    protected QuiverBackRendererMixin(EntityRendererProvider.Context context) { super(context, null, 0); }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sagittary$quiverLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        addLayer(new QuiverBackLayer(this));
    }

    //? if >=26.1 {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void sagittary$extractQuiver(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        ((net.vg.sagittary.client.QuiverBackState) state).sagittary$quiverArrows(
                entity instanceof net.minecraft.world.entity.player.Player player ? QuiverBackLayer.arrowsShowing(player) : -1);
    }
    //? }
}
